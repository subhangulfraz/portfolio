package com.example.project1;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class FavoritesActivity extends AppCompatActivity {

    private RecyclerView artworksRecyclerView;
    private ProgressBar progressBar;
    private ArtworkAdapter adapter;
    private AppDatabase db;
    private Executor backgroundExecutor;
    private Toolbar toolbar;
    private BottomNavigationView bottomNavigationView;
    private static final String BASE_URL = "https://api.artic.edu/api/v1/";
    private static final String TAG = "FavoritesActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        artworksRecyclerView = findViewById(R.id.artworks_recycler_view);
        progressBar = findViewById(R.id.progress_bar);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        db = AppDatabase.getDatabase(this);
        backgroundExecutor = Executors.newSingleThreadExecutor();

        setupRecyclerView();
        setupBottomNavigation();
        loadFavoriteArtworks();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFavoriteArtworks();
    }

    private void setupRecyclerView() {
        adapter = new ArtworkAdapter(this, new ArrayList<Artwork>());
        artworksRecyclerView.setAdapter(adapter);
        artworksRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setSelectedItemId(R.id.nav_favorites);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                // Finish this activity to go back to the main gallery
                finish();
                return true;
            } else if (itemId == R.id.nav_favorites) {
                // Already here
                return true;
            }
            return false;
        });
    }

    private void loadFavoriteArtworks() {
        progressBar.setVisibility(View.VISIBLE);
        backgroundExecutor.execute(() -> {
            List<Favorite> favorites = db.favoriteDao().getAllFavorites();
            runOnUiThread(() -> {
                if (favorites.isEmpty()) {
                    progressBar.setVisibility(View.GONE);
                    adapter.updateArtworks(new ArrayList<>()); // Clear the list if no favorites
                } else {
                    List<Integer> artworkIds = new ArrayList<>();
                    for (Favorite favorite : favorites) {
                        artworkIds.add(favorite.artworkId);
                    }
                    fetchArtworksDetails(artworkIds);
                }
            });
        });
    }

    private void fetchArtworksDetails(List<Integer> artworkIds) {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        AicApiService apiService = retrofit.create(AicApiService.class);

        final List<Artwork> fetchedArtworks = Collections.synchronizedList(new ArrayList<>());
        final AtomicInteger responseCounter = new AtomicInteger(0);
        final int totalRequests = artworkIds.size();

        if (totalRequests == 0) {
            progressBar.setVisibility(View.GONE);
            return;
        }

        for (Integer artworkId : artworkIds) {
            apiService.getArtworkById(artworkId).enqueue(new Callback<SingleArtworkResponse>() {
                @Override
                public void onResponse(Call<SingleArtworkResponse> call, Response<SingleArtworkResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                        fetchedArtworks.add(response.body().data);
                    } else {
                        Log.e(TAG, "Failed to fetch favorite artwork. ID: " + artworkId + ", Response code: " + response.code());
                    }
                    checkIfAllRequestsFinished(totalRequests, responseCounter, fetchedArtworks);
                }

                @Override
                public void onFailure(Call<SingleArtworkResponse> call, Throwable t) {
                    Log.e(TAG, "API call failed for artwork ID: " + artworkId, t);
                    checkIfAllRequestsFinished(totalRequests, responseCounter, fetchedArtworks);
                }
            });
        }
    }

    private void checkIfAllRequestsFinished(int totalRequests, AtomicInteger counter, List<Artwork> artworks) {
        if (counter.incrementAndGet() == totalRequests) {
            runOnUiThread(() -> {
                progressBar.setVisibility(View.GONE);
                adapter.updateArtworks(artworks);
            });
        }
    }
}
