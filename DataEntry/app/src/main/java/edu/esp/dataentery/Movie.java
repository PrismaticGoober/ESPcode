package edu.esp.dataentery;

import android.content.ContentValues;
import android.provider.BaseColumns;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = Movie.TABLE_NAME)
public class Movie {


    /** The name of the Score table. */
    public static final String TABLE_NAME = "movie_db";

    /** The name of the ID column. */
    public static final String COLUMN_ID = BaseColumns._ID;

    /** The name of the title column. */
    public static final String COLUMN_TITLE = "title";

    /** The name of the description column. */
    public static final String COLUMN_DESC = "desc";

    /** The name of the score column. */
    public static final String COLUMN_SCORE = "score";

    /** The unique ID each score data pair. */
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(index = true, name = COLUMN_ID)
    public long id;

    /** The title of the movie. */
    @ColumnInfo(name = COLUMN_TITLE)
    public String title;

    /** The movies description. */
    @ColumnInfo(name = COLUMN_DESC)
    public String desc;

    /** The movies's score. */
    @ColumnInfo(name = COLUMN_SCORE)
    public int score;


    public long getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    // blank constructor, the ignore is for database, so it doesn't choose this one.
    @Ignore
    public Movie() {
    }

    // constructor for the 2 data points.
    public Movie( String title, String desc, int score) {
        this.title = title;
        this.desc = desc;
        this.score = score;
    }

    //static method to get the data from ContentValues (for content provider data)
    public static Movie fromContentValues(ContentValues values) {
        final Movie movieData = new Movie();
        if (values.containsKey(COLUMN_ID)) {
            movieData.id = values.getAsLong(COLUMN_ID);
        }
        if (values.containsKey(COLUMN_TITLE)) {
            movieData.title = values.getAsString(COLUMN_TITLE);
        }
        if (values.containsKey(COLUMN_DESC)) {
            movieData.desc = values.getAsString(COLUMN_DESC);
        }
        if (values.containsKey(COLUMN_SCORE)) {
            movieData.score = values.getAsInteger(COLUMN_SCORE);
        }
        return movieData;
    }

}
