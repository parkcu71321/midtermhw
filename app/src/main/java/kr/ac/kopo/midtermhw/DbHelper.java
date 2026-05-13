package kr.ac.kopo.midtermhw;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DbHelper extends SQLiteOpenHelper {
    public DbHelper(Context context) {
        super(context, "FocusDB", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE focus_report (date TEXT PRIMARY KEY, count INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS focus_report");
        onCreate(db);
    }

    public void addCount() {
        SQLiteDatabase db = getWritableDatabase();
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        db.execSQL("INSERT OR REPLACE INTO focus_report (date, count) VALUES ('" + date +
                "', COALESCE((SELECT count FROM focus_report WHERE date='" + date + "'), 0) + 1)");
    }

    public int getTodayCount() {
        SQLiteDatabase db = getReadableDatabase();
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        Cursor c = db.rawQuery("SELECT count FROM focus_report WHERE date=?", new String[]{date});
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }
}