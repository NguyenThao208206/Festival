import android.content.Context;

import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

public class WorkScheduler {

    private final WorkManager workManager;

    public WorkScheduler(Context context) {

        workManager = WorkManager.getInstance(
                context.getApplicationContext()
        );
    }

    // 1. Lên lịch nhắc lễ hội
    public void scheduleReminder(
            String accountId,
            String festivalId,
            String festivalName,
            long festivalStartDate,
            int daysBefore
    ) {

        if (daysBefore < 1 || daysBefore > 2) {
            throw new IllegalArgumentException(
                    "daysBefore chỉ nhận giá trị 1 hoặc 2"
            );
        }

        if (festivalStartDate <= 0) {
            throw new IllegalArgumentException(
                    "Ngày tổ chức lễ hội không hợp lệ"
            );
        }

        // Tính thời điểm nhắc
        long reminderTime =
                festivalStartDate -
                TimeUnit.DAYS.toMillis(daysBefore);

        long currentTime = System.currentTimeMillis();

        long delay = reminderTime - currentTime;

        // Không lên lịch nếu thời điểm nhắc đã qua
        if (delay <= 0) {
            return;
        }

        // Dữ liệu truyền vào Worker
        Data inputData = new Data.Builder()
                .putString("accountId", accountId)
                .putString("festivalId", festivalId)
                .putString("festivalName", festivalName)
                .putLong("festivalStartDate", festivalStartDate)
                .putInt("daysBefore", daysBefore)
                .build();

        // Tạo công việc
        OneTimeWorkRequest request =
        new OneTimeWorkRequest.Builder(ReminderWorker.class)
                .setInputData(inputData)
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .addTag("account_" + accountId)
                .build();

        // Tên công việc duy nhất
        String uniqueWorkName =
                "reminder_" + accountId + "_" +
                festivalId + "_" + daysBefore;

        // Đăng ký công việc
        workManager.enqueueUniqueWork(
                uniqueWorkName,
                ExistingWorkPolicy.KEEP,
                request
        );
    }

    // 2. Đặt lịch nhắc trước cả 2 ngày và 1 ngày
    public void scheduleAllReminders(
            String accountId,
            String festivalId,
            String festivalName,
            long festivalStartDate
    ) {

        scheduleReminder(
                accountId,
                festivalId,
                festivalName,
                festivalStartDate,
                2
        );

        scheduleReminder(
                accountId,
                festivalId,
                festivalName,
                festivalStartDate,
                1
        );
    }

    // 3. Hủy lịch nhắc của một lễ hội
    public void cancelReminder(
            String accountId,
            String festivalId
    ) {

        for (int days = 1; days <= 2; days++) {

            String uniqueWorkName =
                    "reminder_" + accountId + "_" +
                    festivalId + "_" + days;

            workManager.cancelUniqueWork(uniqueWorkName);
        }
    }

    // 4. Hủy tất cả lịch nhắc của tài khoản
    public void cancelAllReminders(String accountId) {

        workManager.cancelAllWorkByTag(
                "account_" + accountId
        );
    }
}
