package com.example.project1;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class DetailActivity extends AppCompatActivity {

    // --- Declare UI elements ---
    private ImageView artworkImageView;
    private TextView artworkTitleView;
    private TextView artistTitleView;
    private ProgressBar progressBar;
    private FloatingActionButton fabFavorite;

    private AppDatabase db;
    private Executor backgroundExecutor;
    private boolean isFavorite = false;
    private int artworkId = -1;
    private static final String TAG = "DetailActivity";
    private static final String BASE_URL = "https://api.artic.edu/api/v1/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        // --- Initialize UI elements ---
        artworkImageView = findViewById(R.id.detail_artwork_image);
        artworkTitleView = findViewById(R.id.detail_artwork_title);
        artistTitleView = findViewById(R.id.detail_artist_title);
        progressBar = findViewById(R.id.detail_progress_bar);
        fabFavorite = findViewById(R.id.fab_favorite);

        db = AppDatabase.getDatabase(this);
        backgroundExecutor = Executors.newSingleThreadExecutor();


        // 1. Receive the Artwork ID sent from GalleryActivity
         artworkId = getIntent().getIntExtra("ARTWORK_ID", -1);

        // Check if a valid ID was received
        if (artworkId != -1) {
            // 2. Fetch the full details for this specific artwork
            fetchArtworkDetails(artworkId);
            checkIfFavorite();
        } else {
            // If no ID was found, show an error and finish the activity
            Toast.makeText(this, "Error: Artwork ID not found", Toast.LENGTH_SHORT).show();
            finish();
        }
        fabFavorite.setOnClickListener(v -> {
            if (isFavorite) {
                removeFromFavorites();
            } else {
                addToFavorites();
            }
        });
    }
    private void checkIfFavorite() {
        backgroundExecutor.execute(() -> {
            Favorite favorite = db.favoriteDao().getFavoriteById(artworkId);
            isFavorite = (favorite != null);
            // Update the UI on the main thread
            runOnUiThread(this::updateFabIcon);
        });
    }
    private void addToFavorites() {
        backgroundExecutor.execute(() -> {
            db.favoriteDao().insert(new Favorite(artworkId));
            isFavorite = true;
            // Show a toast and update the icon on the main thread
            runOnUiThread(() -> {
                updateFabIcon();
                Toast.makeText(DetailActivity.this, "Added to favorites", Toast.LENGTH_SHORT).show();
            });
        });
    }

    // --- NEW METHOD: Removes the artwork from the database ---
    private void removeFromFavorites() {
        backgroundExecutor.execute(() -> {
            db.favoriteDao().delete(new Favorite(artworkId));
            isFavorite = false;
            // Show a toast and update the icon on the main thread
            runOnUiThread(() -> {
                updateFabIcon();
                Toast.makeText(DetailActivity.this, "Removed from favorites", Toast.LENGTH_SHORT).show();
            });
        });
    }

    // --- NEW METHOD: Updates the FAB icon based on favorite status ---
    private void updateFabIcon() {
        if (isFavorite) {
            fabFavorite.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_favorite_filled));
        } else {
            fabFavorite.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_favorite_border));
        }
    }
    private void fetchArtworkDetails(int artworkId) {
        progressBar.setVisibility(View.VISIBLE); // Show loading indicator

        // Create Retrofit instance
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        // Create API service instance
        AicApiService apiService = retrofit.create(AicApiService.class);

        // Make the specific API call to get an artwork by its ID
        Call<SingleArtworkResponse> call = apiService.getArtworkById(artworkId);

        call.enqueue(new Callback<SingleArtworkResponse>() {
            @Override
            public void onResponse(Call<SingleArtworkResponse> call, Response<SingleArtworkResponse> response) {
                progressBar.setVisibility(View.GONE); // Hide loading indicator

                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    // The API returns a single artwork object.
                    Artwork artwork = response.body().data;

                    // 3. Display the fetched details
                    updateUi(artwork);

                } else {
                    Toast.makeText(DetailActivity.this, "Failed to fetch details for this artwork.", Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Response not successful or data is null. Code: " + response.code());
                    finish(); // Close the activity as we can't display anything
                }
            }

            @Override
            public void onFailure(Call<SingleArtworkResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE); // Hide loading indicator
                Toast.makeText(DetailActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e(TAG, "API call failed.", t);
            }
        });
    }

    /**
     * Updates the UI elements with the artwork's data.
     * @param artwork The artwork object containing the details.
     */
    private void updateUi(Artwork artwork) {
        artworkTitleView.setText(artwork.title);

        // Display artist name if available, otherwise show "Artist not available"
        if (artwork.artistTitle != null) {
            artistTitleView.setText("By " + artwork.artistTitle);
        } else {
            artistTitleView.setText("Artist not available");
        }

        String imageUrl = artwork.getImageUrl();
        
        // Load the large image using Glide, now with a listener to catch errors.
        Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.rounded_corner) // A placeholder while loading
                .error(R.drawable.ic_error_placeholder)       // An image to show if loading fails
                .listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                        // Log the specific error from Glide.
                        Log.e(TAG, "Glide failed to load image: " + imageUrl, e);
                        return false; // Important: return false to allow the error placeholder to be shown.
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                        return false; // Let Glide handle the successful load.
                    }
                })
                .into(artworkImageView);
    }
}
