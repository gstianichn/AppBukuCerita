package com.example.bukucerita2;

import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.bukucerita2.model.Story;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

public class DetailStoryActivity extends AppCompatActivity {

    private TextView tvTitle, tvStory;
    private ImageButton btnPlay;
    private ImageView imgStory;
    private MediaPlayer mediaPlayer;
    private TextToSpeech tts;
    private boolean isPlaying = false;
    private Story story;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_story);

        tvTitle = findViewById(R.id.tvTitle);
        tvStory = findViewById(R.id.tvStory);
        imgStory = findViewById(R.id.imgStory);
        btnPlay = findViewById(R.id.btnPlay);

        story = (Story) getIntent().getSerializableExtra("story");

        if (story != null) {
            tvTitle.setText(story.getTitle());
            tvStory.setText(story.getStory_text());
            loadImage(story.getImage());
        }

        btnPlay.setOnClickListener(v -> {
            if (story == null) return;
            String audio = story.getAudio();
            if (audio.equalsIgnoreCase("GT")) {
                handleTTS();
            } else {
                handleAudio(audio);
            }
        });
    }

    private void loadImage(String imagePath) {
        try {
            if (imagePath.startsWith("file:///android_asset/")) {
                String assetPath = imagePath.replace("file:///android_asset/", "");
                InputStream is = getAssets().open(assetPath);
                Bitmap bitmap = BitmapFactory.decodeStream(is);
                imgStory.setImageBitmap(bitmap);
                is.close();
            } else if (imagePath.startsWith("http")) {
                Glide.with(this)
                        .load(imagePath)
                        .placeholder(R.drawable.ic_launcher_foreground)
                        .into(imgStory);
            } else {
                imgStory.setImageResource(R.drawable.ic_launcher_foreground);
            }
        } catch (IOException e) {
            e.printStackTrace();
            imgStory.setImageResource(R.drawable.ic_launcher_foreground);
        }
    }

    // ---- TEXT TO SPEECH ----
    private void handleTTS() {
        if (tts == null) {
            tts = new TextToSpeech(this, status -> {
                if (status == TextToSpeech.SUCCESS) {
                    tts.setLanguage(new Locale("id", "ID"));
                    tts.setPitch(1.0f);
                    tts.setSpeechRate(1.0f);
                    startTTS();
                } else {
                    Toast.makeText(this, "TTS tidak tersedia", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            if (isPlaying) {
                tts.stop();
                btnPlay.setImageResource(android.R.drawable.ic_media_play);
                isPlaying = false;
            } else {
                startTTS();
            }
        }
    }

    private void startTTS() {
        if (story != null && tts != null) {
            tts.speak(story.getStory_text(), TextToSpeech.QUEUE_FLUSH, null, "ttsStory");
            btnPlay.setImageResource(android.R.drawable.ic_media_pause);
            isPlaying = true;
        }
    }

    // ---- MEDIA PLAYER ----
    private void handleAudio(String audioPath) {
        try {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
                mediaPlayer.release();
                mediaPlayer = null;
                btnPlay.setImageResource(android.R.drawable.ic_media_play);
                isPlaying = false;
                return;
            }

            mediaPlayer = new MediaPlayer();
            if (audioPath.startsWith("http")) {
                mediaPlayer.setDataSource(audioPath);
                mediaPlayer.setOnPreparedListener(mp -> {
                    mp.start();
                    btnPlay.setImageResource(android.R.drawable.ic_media_pause);
                    isPlaying = true;
                });
                mediaPlayer.prepareAsync();
            } else {
                AssetFileDescriptor afd = getAssets().openFd(audioPath);
                mediaPlayer.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
                afd.close();
                mediaPlayer.prepare();
                mediaPlayer.start();
                btnPlay.setImageResource(android.R.drawable.ic_media_pause);
                isPlaying = true;
            }

            mediaPlayer.setOnCompletionListener(mp -> {
                btnPlay.setImageResource(android.R.drawable.ic_media_play);
                isPlaying = false;
            });

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Gagal memutar audio", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) mediaPlayer.stop();
            mediaPlayer.release();
        }
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }
}
