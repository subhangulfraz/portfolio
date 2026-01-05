package com.example.project1;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ArtworkResponse {
    @SerializedName("data")
    public List<Artwork> data;
}
