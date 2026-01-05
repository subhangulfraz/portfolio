package com.example.project1;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;@Dao
public interface FavoriteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Favorite favorite);

    @Delete
    void delete(Favorite favorite);

    @Query("SELECT * FROM favorites")
    List<Favorite> getAllFavorites();

    @Query("SELECT * FROM favorites WHERE artworkId = :artworkId LIMIT 1")
    Favorite getFavoriteById(int artworkId);
}
