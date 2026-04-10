package com.example.firebasebt.models;

import com.google.firebase.firestore.DocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class Ticket {
    public String id;
    public String userId;
    public String movieId;
    public String movieTitle;
    public String theaterName;
    public long startTimeMillis;
    public int quantity;
    public List<String> seats; // Thêm danh sách ghế
    public long totalPrice;
    public String status;

    public static Ticket fromDoc(DocumentSnapshot doc) {
        Ticket ticket = new Ticket();
        ticket.id = doc.getId();
        ticket.userId = doc.getString("userId");
        ticket.movieId = doc.getString("movieId");
        ticket.movieTitle = doc.getString("movieTitle");
        ticket.theaterName = doc.getString("theaterName");
        Long time = doc.getLong("startTimeMillis");
        ticket.startTimeMillis = time == null ? 0L : time;
        Long qty = doc.getLong("quantity");
        ticket.quantity = qty == null ? 0 : qty.intValue();
        
        ticket.seats = (List<String>) doc.get("seats");
        if (ticket.seats == null) ticket.seats = new ArrayList<>();
        
        Long total = doc.getLong("totalPrice");
        ticket.totalPrice = total == null ? 0L : total;
        ticket.status = doc.getString("status");
        return ticket;
    }
}