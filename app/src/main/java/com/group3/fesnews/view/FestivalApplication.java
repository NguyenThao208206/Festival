import android.app.Application;

public class FestivalApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        DatabaseClient.initialize(this);
    }
}
