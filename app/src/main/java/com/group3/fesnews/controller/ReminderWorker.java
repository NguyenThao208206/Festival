import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public class ReminderWorker extends Worker {
    
    private final AppDatabase database;

    public ReminderWorker(
            @NonNull Context context,
            @NonNull WorkerParameters params
    ) {
        super(context, params);

        database = DatabaseClient.getDatabase();
    }

    @NonNull
    @Override
    public Result doWork() {

        // 1. Nhận dữ liệu từ WorkScheduler
        String accountId = getInputData()
                .getString("accountId");

        String festivalId = getInputData()
                .getString("festivalId");

        String festivalName = getInputData()
                .getString("festivalName");

        int daysBefore = getInputData()
                .getInt("daysBefore", 1);

        long festivalStartDate = getInputData()
                .getLong("festivalStartDate", 0L);

        // 2. Kiểm tra dữ liệu đầu vào
        if (accountId == null ||
                festivalId == null ||
                festivalName == null ||
                festivalStartDate <= 0 ||
                daysBefore < 1 ||
                daysBefore > 2) {

            return Result.failure();
        }

        try {

            // 3. Tạo ID cố định để tránh gửi trùng
            String notificationId =
                    "reminder_" + accountId + "_" +
                    festivalId + "_" + daysBefore;

            NotificationDao dao =
                    database.notificationDao();

            // Kiểm tra thông báo đã tồn tại chưa
            Notification existing =
                    dao.getById(notificationId);

            if (existing == null) {

                Notification notification =
                        new Notification(
                                notificationId,
                                accountId,
                                festivalId,
                                "Nhắc lịch lễ hội",
                                "Lễ hội " + festivalName +
                                " sẽ diễn ra sau " +
                                daysBefore + " ngày.",
                                System.currentTimeMillis(),
                                false,
                                false
                        );

                long inserted = dao.insertIfAbsent(
                        notification
                );

                if (inserted == -1) {
                    existing = dao.getById(notificationId);
                }
            }

            // Nếu đã gửi trước đó thì không gửi lại
            if (existing != null && existing.isSent()) {
                return Result.success();
            }

            // 4. Hiển thị thông báo Android
            boolean sent = NotificationHelper.showNotification(
                    getApplicationContext(),
                    notificationId,
                    "Nhắc lịch lễ hội",
                    "Lễ hội " + festivalName +
                    " sẽ diễn ra sau " +
                    daysBefore + " ngày.",
                    festivalId
            );

            if (!sent) {
                return Result.retry();
            }

            // 5. Đánh dấu thông báo đã gửi
            dao.markAsSent(notificationId);

            return Result.success();

        } catch (Exception e) {

            // Cho phép WorkManager thử lại khi gặp lỗi
            return Result.retry();
        }
    }

}
