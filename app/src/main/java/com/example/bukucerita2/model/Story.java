package com.example.bukucerita2.model;

import java.io.Serializable;

public class Story implements Serializable {
    private String title;
    private String story_text;
    private String audio;
    private String image;

    public Story(String title, String story_text, String audio, String image) {
        this.title = title;
        this.story_text = story_text;
        this.audio = audio;
        this.image = image;
    }

    public String getTitle() { return title; }
    public String getStory_text() { return story_text; }
    public String getAudio() { return audio; }
    public String getImage() { return image; }
}
