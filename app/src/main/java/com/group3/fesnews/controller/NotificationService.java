public class NotificationService {
    private final NotificationDao notificationDao;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    public NotificationService(NotificationDao notificationDao) {
        this.notificationDao = notificationDao;
    }

    public void createNotification(
            String accountId,
            String fesId,
            String title,
            String message,
            long scheduledAt,
            Callback<Boolean> callback
    ) {
        executor.execute(() -> {
            try {
                Notification notification = new Notification(
                        UUID.randomUUID().toString(),
                        accountId,
                        fesId,
                        title,
                        message,
                        scheduledAt,
                        false,
                        false
                );

                notificationDao.insert(notification);

                mainHandler.post(() ->
                        callback.onSuccess(true)
                );

            } catch (Exception e) {
                mainHandler.post(() ->
                        callback.onError(e)
                );
            }
        });
    }

    public void getNotifications(
            String accountId,
            Callback<List<Notification>> callback
    ) {
        executor.execute(() -> {
            try {
                List<Notification> result =
                        notificationDao.getByAccount(accountId);

                mainHandler.post(() ->
                        callback.onSuccess(result)
                );

            } catch (Exception e) {
                mainHandler.post(() ->
                        callback.onError(e)
                );
            }
        });
    }

    public void markAsRead(
            String notificationId,
            Callback<Boolean> callback
    ) {
        executor.execute(() -> {
            try {
                notificationDao.updateStatus(notificationId);

                mainHandler.post(() ->
                        callback.onSuccess(true)
                );

            } catch (Exception e) {
                mainHandler.post(() ->
                        callback.onError(e)
                );
            }
        });
    }

    public void deleteNotification(
            String notificationId,
            Callback<Boolean> callback
    ) {
        executor.execute(() -> {
            try {
                notificationDao.delete(notificationId);

                mainHandler.post(() ->
                        callback.onSuccess(true)
                );

            } catch (Exception e) {
                mainHandler.post(() ->
                        callback.onError(e)
                );
            }
        });
    }

    public void markAsSent(
            String notificationId,
            Callback<Boolean> callback
    ) {
        executor.execute(() -> {
            try {
                notificationDao.markAsSent(notificationId);

                mainHandler.post(() ->
                        callback.onSuccess(true)
                );

            } catch (Exception e) {
                mainHandler.post(() ->
                        callback.onError(e)
                );
            }
        });
    }

    public void shutdown() {
        executor.shutdown();
    }
}
