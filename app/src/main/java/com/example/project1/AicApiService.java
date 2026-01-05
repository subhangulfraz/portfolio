package com.example.project1;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface AicApiService {
    // This gets a list of all artworks
    @GET("artworks")
    Call<ArtworkResponse> getArtworks();

    /**
     * This defines a GET request to fetch a single artwork by its ID.
     * The {id} part is a placeholder that will be replaced by the value
     * passed into the method.
     * Example URL: https://api.artic.edu/api/v1/artworks/12345
     */
    @GET("artworks/{id}")
    Call<SingleArtworkResponse> getArtworkById(@Path("id") int artworkId);
}
