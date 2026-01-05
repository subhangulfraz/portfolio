package com.example.project1;

import com.google.gson.annotations.SerializedName;

/**
 * This class is used by Gson to parse the response for a SINGLE artwork.
 * The API wraps the artwork object within a "data" object.
 */
public class SingleArtworkResponse {
    @SerializedName("data")
    public Artwork data;
}
