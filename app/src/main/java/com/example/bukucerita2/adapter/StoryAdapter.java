package com.example.bukucerita2.adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.bukucerita2.DetailStoryActivity;
import com.example.bukucerita2.R;
import com.example.bukucerita2.model.Story;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class StoryAdapter extends RecyclerView.Adapter<StoryAdapter.StoryViewHolder> {

    private Context context;
    private List<Story> storyList;

    public StoryAdapter(Context context, List<Story> storyList) {
        this.context = context;
        this.storyList = storyList;
    }

    @NonNull
    @Override
    public StoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_story, parent, false);
        return new StoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StoryViewHolder holder, int position) {
        Story story = storyList.get(position);
        holder.tvTitle.setText(story.getTitle());

        String imagePath = story.getImage();
        if (imagePath != null && !imagePath.isEmpty()) {
            try {
                if (imagePath.startsWith("file:///android_asset/")) {
                    // Load dari folder assets
                    String assetPath = imagePath.replace("file:///android_asset/", "");
                    InputStream is = context.getAssets().open(assetPath);
                    Bitmap bitmap = BitmapFactory.decodeStream(is);
                    holder.imgStory.setImageBitmap(bitmap);
                    is.close();
                } else if (imagePath.startsWith("http")) {
                    // Jika URL online
                    Glide.with(context)
                            .load(imagePath)
                            .placeholder(R.drawable.ic_launcher_foreground)
                            .into(holder.imgStory);
                } else {
                    // fallback jika format tidak dikenali
                    holder.imgStory.setImageResource(R.drawable.ic_launcher_foreground);
                }
            } catch (IOException e) {
                e.printStackTrace();
                holder.imgStory.setImageResource(R.drawable.ic_launcher_foreground);
            }
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetailStoryActivity.class);
            intent.putExtra("story", story);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return storyList.size();
    }

    public static class StoryViewHolder extends RecyclerView.ViewHolder {
        ImageView imgStory;
        TextView tvTitle;

        public StoryViewHolder(@NonNull View itemView) {
            super(itemView);
            imgStory = itemView.findViewById(R.id.imgStory);
            tvTitle = itemView.findViewById(R.id.tvTitle);
        }
    }
}