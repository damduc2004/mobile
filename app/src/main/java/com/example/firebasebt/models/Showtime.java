package com.example.firebasebt.models;

import com.google.firebase.firestore.DocumentSnapshot;

public class Showtime {
    public String id;
    public String movieId;
    public String theaterId;
    public String theaterName;
    public long startTimeMillis;
    public long price;

    public static Showtime fromDoc(DocumentSnapshot doc) {
        Showtime showtime = new Showtime();
        showtime.id = doc.getId();
        showtime.movieId = doc.getString("movieId");
        showtime.theaterId = doc.getString("theaterId");
        showtime.theaterName = doc.getString("theaterName");
        Long time = doc.getLong("startTimeMillis");
        showtime.startTimeMillis = time == null ? 0L : time;
        Long priceValue = doc.getLong("price");
        showtime.price = priceValue == null ? 0L : priceValue;
        return showtime;
    }
}
