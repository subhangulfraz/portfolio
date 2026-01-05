package com.example.project1;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import java.util.List;

public class ArtworkAdapter extends RecyclerView.Adapter<ArtworkAdapter.ArtworkViewHolder> {

    private Context context;
    private List<Artwork> artworkList;
    private static final String TAG = "ArtworkAdapter"; // Tag for logging

    public ArtworkAdapter(Context context, List<Artwork> artworkList) {
        this.context = context;
        this.artworkList = artworkList;
    }

    @NonNull
    @Override
    public ArtworkViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_item_artwork, parent, false);
        return new ArtworkViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ArtworkViewHolder holder, int position) {
        Artwork artwork = artworkList.get(position);
        holder.artworkTitle.setText(artwork.title);

        String imageUrl = artwork.getImageUrl();

        // Use Glide to load the image, now with a listener to catch errors.
        Glide.with(context)
                .load(imageUrl)
                .placeholder(R.drawable.rounded_corner)
                .error(R.drawable.ic_error_placeholder) // A different placeholder for errors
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
                .into(holder.artworkImage);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetailActivity.class);
            intent.putExtra("ARTWORK_ID", artwork.id);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return artworkList.size();
    }

    public void updateArtworks(List<Artwork> newArtworks) {
        artworkList.clear();
        artworkList.addAll(newArtworks);
        notifyDataSetChanged();
    }

    public static class ArtworkViewHolder extends RecyclerView.ViewHolder {
        ImageView artworkImage;
        TextView artworkTitle;

        public ArtworkViewHolder(@NonNull View itemView) {
            super(itemView);
            artworkImage = itemView.findViewById(R.id.artwork_image);
            artworkTitle = itemView.findViewById(R.id.artwork_title);
        }
    }
}
