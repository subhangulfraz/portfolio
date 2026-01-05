package com.example.project1;

import com.google.gson.annotations.SerializedName;

public class Artwork {
    @SerializedName("id")
    public int id;

    @SerializedName("title")
    public String title;

    @SerializedName("image_id")
    public String imageId;

    @SerializedName("artist_title")
    public String artistTitle;
   public String getImageUrl() {
        if (imageId == null) {
            return null;
        }
        return "https://www.artic.edu/iiif/2/" + imageId + "/full/843,/0/default.jpg";
    }
}
