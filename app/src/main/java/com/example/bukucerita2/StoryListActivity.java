package com.example.bukucerita2;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import com.example.bukucerita2.adapter.StoryAdapter;
import com.example.bukucerita2.model.Story;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class StoryListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private StoryAdapter adapter;
    private List<Story> storyList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_story_list);

        // Setup toolbar dengan tombol kembali
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Daftar Cerita");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadStoriesFromJSON();
        adapter = new StoryAdapter(this, storyList);
        recyclerView.setAdapter(adapter);
    }

    // Tombol back di toolbar
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void loadStoriesFromJSON() {
        try {
            String jsonStr = loadJSONFromAsset("data/story.json");
            if (jsonStr == null) {
                Toast.makeText(this, "Gagal memuat data cerita", Toast.LENGTH_SHORT).show();
                return;
            }

            JSONObject obj = new JSONObject(jsonStr);
            JSONArray arr = obj.getJSONArray("Data");

            for (int i = 0; i < arr.length(); i++) {
                JSONObject s = arr.getJSONObject(i);
                storyList.add(new Story(
                        s.getString("title"),
                        s.getString("story_text"),
                        s.getString("audio"),
                        s.getString("image")
                ));
            }

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Kesalahan parsing JSON", Toast.LENGTH_SHORT).show();
        }
    }

    private String loadJSONFromAsset(String filename) {
        try {
            InputStream is = getAssets().open(filename);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            return new String(buffer, "UTF-8");
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
    }
}
