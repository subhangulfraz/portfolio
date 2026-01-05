package com.example.project1;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "favorites")
public class Favorite {

    @PrimaryKey
    public int artworkId;

    // Constructor
    public Favorite(int artworkId) {
        this.artworkId = artworkId;
    }
}
