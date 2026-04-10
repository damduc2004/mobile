package com.example.firebasebt.models;

import com.google.firebase.firestore.DocumentSnapshot;

public class Movie {
    public String id;
    public String title;
    public String genre;
    public int durationMinutes;
    public double rating;
    public String description;
    public String posterUrl;
    public long basePrice;

    public static Movie fromDoc(DocumentSnapshot doc) {
        Movie movie = new Movie();
        movie.id = doc.getId();
        movie.title = doc.getString("title");
        movie.genre = doc.getString("genre");
        Long duration = doc.getLong("durationMinutes");
        movie.durationMinutes = duration == null ? 0 : duration.intValue();
        Double point = doc.getDouble("rating");
        movie.rating = point == null ? 0.0 : point;
        movie.description = doc.getString("description");
        movie.posterUrl = doc.getString("posterUrl");
        Long price = doc.getLong("basePrice");
        movie.basePrice = price == null ? 0L : price;
        return movie;
    }
}
