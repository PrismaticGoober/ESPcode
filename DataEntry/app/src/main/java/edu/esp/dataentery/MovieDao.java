package edu.esp.dataentery;

import java.util.List;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

/**
 * This is the Dao for the Movie "db" It provides the accessor methods to the database.
 * In this example, the return value is LiveData, so an observer can be added else to see when
 * the data changes.
 *
 */
@Dao
public interface MovieDao {

    /**
     * Select all Movies.
     *
     * @return A {@link LiveData <List<Movie>>>} of all the name and Movies in the table.
     */
    @Query("SELECT * FROM " + Movie.TABLE_NAME)
    List<Movie> selectAll();


    @Query("SELECT * FROM "+Movie.TABLE_NAME +  " ORDER BY " +Movie.COLUMN_TITLE+" ASC")
    List<Movie> selectByName();

    /**
     * Select a Movie by the ID.
     *
     * @param id The row ID.
     * @return A {@link LiveData <List<Movie>>>} of the selected Movie.
     */
    @Query("SELECT * FROM " + Movie.TABLE_NAME + " WHERE " + Movie.COLUMN_ID + " = :id")
    List<Movie> selectById(long id);


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Movie> Movies);


    @Query("SELECT COUNT(*) FROM " + Movie.TABLE_NAME)
    int count();

    /**
     * Inserts a Movie into the table.
     *
     * @param MovieData A new person and Movie.
     * @return The row ID of the newly inserted data.
     */
    @Insert
    long insert(Movie MovieData);

    /**
     * Inserts multiple Movies into the database
     *
     * @param MovieDatas An array of new Movie data.
     * @return The row IDs of the newly inserted Movies.
     */
    @Insert
    long[] insertAll(Movie[] MovieDatas);


    /**
     * Delete a Movie by the ID.
     *
     * @param id The row ID.
     * @return A number of Movies deleted. This should always be {@code 1}.
     */
    @Query("DELETE FROM " + Movie.TABLE_NAME + " WHERE " + Movie.COLUMN_ID + " = :id")
    int deleteById(long id);

    /**
     * Delete all Movies.
     */
    @Query("DELETE FROM " + Movie.TABLE_NAME)
    void deleteAllMovies();


    /**
     * Update the Movie. The Movie is identified by the row ID.
     *
     * @param MovieData The Movie to update.
     * @return A number of Movies updated. This should always be {@code 1}.
     */
    @Update
    int update(Movie MovieData);



}
