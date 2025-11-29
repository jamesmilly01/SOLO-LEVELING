package com.example.solo_leveling.models;

import java.util.Collections;
import java.util.List;

public class GeminiRequest {
    public List<Content> content;
    public GeminiRequest(String prompt) {
        this.content = Collections.singletonList(new Content(prompt));
    }
    public static class Content {
        public List<Parts> parts;
        public Content(String prompt) {
            this.parts = Collections.singletonList(new Parts(prompt));
        }
    }
    public static class Parts {
        public String text;
        public Parts(String text) { this.text = text; }
    }
}
