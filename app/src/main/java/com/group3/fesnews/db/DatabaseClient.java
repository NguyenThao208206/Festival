import android.content.Context;
import androidx.room.Room;
import com.group3.fesnews.db.AppDatabase;
import com.group3.fesnews.controller.BookmarkService;   

public class DatabaseClient {

    private static AppDatabase db;
    private static BookmarkService bookmarkService;

    public static void initialize(Context context) {

        db = Room.databaseBuilder(
                context.getApplicationContext(),
                AppDatabase.class,
                "festival_database"
        ).build();

        bookmarkService = new BookmarkService(
                db.bookmarkDao()
        );
    }

    public static BookmarkService getBookmarkService() {
        return bookmarkService;
    }

    public static AppDatabase getDatabase() {
        return db;
    }
}
