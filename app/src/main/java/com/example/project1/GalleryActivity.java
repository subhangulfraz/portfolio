package com.example.project1;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.widget.SearchView;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class GalleryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ArtworkAdapter adapter;
    private List<Artwork> artworkList; // This will be the list that is displayed
    private List<Artwork> allArtworks; // This will hold the master list of all artworks
    private ProgressBar progressBar;
    private BottomNavigationView bottomNavigationView;
    private Toolbar toolbar;

    private static final String TAG = "GalleryActivity";
    private static final String BASE_URL = "https://api.artic.edu/api/v1/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        // Initialize views
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        recyclerView = findViewById(R.id.artworks_recycler_view);
        progressBar = findViewById(R.id.progress_bar);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        artworkList = new ArrayList<>();
        allArtworks = new ArrayList<>();

        // Set up the RecyclerView
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new ArtworkAdapter(this, artworkList);
        recyclerView.setAdapter(adapter);

        // Set up the Bottom Navigation
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                return true; // Already here
            } else if (itemId == R.id.nav_favorites) {
                startActivity(new Intent(GalleryActivity.this, FavoritesActivity.class));
                return true;
            }
            return false;
        });

        fetchArtworks();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.gallery_toolbar_menu, menu);
        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                // The user pressed the search button
                filterArtworks(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // The user is typing
                filterArtworks(newText);
                return true;
            }
        });

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_about) {
            Toast.makeText(this, "About Us: This app showcases artworks from the Art Institute of Chicago.", Toast.LENGTH_LONG).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void filterArtworks(String query) {
        List<Artwork> filteredList = new ArrayList<>();
        for (Artwork artwork : allArtworks) {
            if (artwork.title.toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(artwork);
            }
        }
        adapter.updateArtworks(filteredList);
    }

    private void fetchArtworks() {
        progressBar.setVisibility(View.VISIBLE);
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        AicApiService apiService = retrofit.create(AicApiService.class);
        Call<ArtworkResponse> call = apiService.getArtworks();

        call.enqueue(new Callback<ArtworkResponse>() {
            @Override
            public void onResponse(Call<ArtworkResponse> call, Response<ArtworkResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    List<Artwork> artworksWithImages = response.body().data.stream()
                            .filter(artwork -> artwork.imageId != null)
                            .collect(Collectors.toList());

                    allArtworks.clear();
                    allArtworks.addAll(artworksWithImages);
                    artworkList.clear();
                    artworkList.addAll(allArtworks);
                    adapter.notifyDataSetChanged();
                    Log.d(TAG, "Number of artworks fetched: " + artworksWithImages.size());
                } else {
                    Toast.makeText(GalleryActivity.this, "Failed to fetch artworks", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Response was not successful. Code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ArtworkResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(GalleryActivity.this, "An error occurred: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e(TAG, "API call failed.", t);
            }
        });
    }
}
