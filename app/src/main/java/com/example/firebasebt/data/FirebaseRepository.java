package com.example.firebasebt.data;

import androidx.annotation.NonNull;

import com.example.firebasebt.models.Movie;
import com.example.firebasebt.models.Showtime;
import com.example.firebasebt.models.Ticket;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirebaseRepository {

    public interface DataCallback<T> {
        void onSuccess(T data);

        void onError(Exception e);
    }

    public interface OperationCallback {
        void onSuccess(String id);

        void onError(Exception e);
    }

    private static FirebaseRepository instance;

    private final FirebaseAuth auth;
    private final FirebaseFirestore firestore;

    private FirebaseRepository() {
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
    }

    public static synchronized FirebaseRepository getInstance() {
        if (instance == null) {
            instance = new FirebaseRepository();
        }
        return instance;
    }

    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    public void login(String email, String password, OperationCallback callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    syncCurrentUser();
                    callback.onSuccess(result.getUser().getUid());
                })
                .addOnFailureListener(callback::onError);
    }

    public void register(String email, String password, OperationCallback callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    syncCurrentUser();
                    callback.onSuccess(result.getUser().getUid());
                })
                .addOnFailureListener(callback::onError);
    }

    public void signOut() {
        auth.signOut();
    }

    public void syncCurrentUser() {
        FirebaseUser user = getCurrentUser();
        if (user == null) {
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("uid", user.getUid());
        data.put("email", user.getEmail());
        data.put("updatedAt", System.currentTimeMillis());

        firestore.collection("users")
                .document(user.getUid())
                .set(data, SetOptions.merge());
    }

    public void ensureDemoSeed(Runnable onDone) {
        firestore.collection("movies")
                .limit(1)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (!snapshot.isEmpty()) {
                        onDone.run();
                        return;
                    }
                    seedDemoData(onDone);
                })
                .addOnFailureListener(e -> onDone.run());
    }

    private void seedDemoData(@NonNull Runnable onDone) {
        WriteBatch batch = firestore.batch();

        DocumentReference m1 = firestore.collection("movies").document("movie_1");
        DocumentReference m2 = firestore.collection("movies").document("movie_2");
        DocumentReference m3 = firestore.collection("movies").document("movie_3");

        batch.set(m1, movieMap("Interstellar Return", "Sci-Fi", 169, 9.2,
                "Chuyến du hành vũ trụ với hình ảnh IMAX đầy ấn tượng.", 120000));
        batch.set(m2, movieMap("Red Cipher", "Action", 128, 8.5,
                "Phim hành động đối đầu trong thành phố không ngủ.", 98000));
        batch.set(m3, movieMap("Moonlight Melody", "Romance", 112, 8.0,
                "Câu chuyện tình yêu với nhạc phim đầy cảm xúc.", 90000));

        DocumentReference t1 = firestore.collection("theaters").document("theater_a");
        DocumentReference t2 = firestore.collection("theaters").document("theater_b");
        batch.set(t1, theaterMap("Galaxy Center", "Quan 1, TP.HCM"));
        batch.set(t2, theaterMap("Starlight Mall", "Thu Duc, TP.HCM"));

        long now = System.currentTimeMillis();
        long twoHours = 2L * 60L * 60L * 1000L;

        batch.set(firestore.collection("showtimes").document("show_1"),
                showtimeMap("movie_1", "theater_a", "Galaxy Center", now + twoHours, 130000));
        batch.set(firestore.collection("showtimes").document("show_2"),
                showtimeMap("movie_1", "theater_b", "Starlight Mall", now + twoHours * 3, 125000));

        batch.set(firestore.collection("showtimes").document("show_3"),
                showtimeMap("movie_2", "theater_a", "Galaxy Center", now + twoHours * 2, 105000));
        batch.set(firestore.collection("showtimes").document("show_4"),
                showtimeMap("movie_2", "theater_b", "Starlight Mall", now + twoHours * 4, 110000));

        batch.set(firestore.collection("showtimes").document("show_5"),
                showtimeMap("movie_3", "theater_a", "Galaxy Center", now + twoHours * 5, 95000));
        batch.set(firestore.collection("showtimes").document("show_6"),
                showtimeMap("movie_3", "theater_b", "Starlight Mall", now + twoHours * 6, 99000));

        batch.commit()
                .addOnSuccessListener(unused -> onDone.run())
                .addOnFailureListener(e -> onDone.run());
    }

    private Map<String, Object> movieMap(String title, String genre, int durationMinutes,
                                         double rating, String description, long basePrice) {
        Map<String, Object> map = new HashMap<>();
        map.put("title", title);
        map.put("genre", genre);
        map.put("durationMinutes", durationMinutes);
        map.put("rating", rating);
        map.put("description", description);
        map.put("basePrice", basePrice);
        map.put("posterUrl", "");
        return map;
    }

    private Map<String, Object> theaterMap(String name, String address) {
        Map<String, Object> map = new HashMap<>();
        map.put("name", name);
        map.put("address", address);
        return map;
    }

    private Map<String, Object> showtimeMap(String movieId, String theaterId, String theaterName,
                                            long startTimeMillis, long price) {
        Map<String, Object> map = new HashMap<>();
        map.put("movieId", movieId);
        map.put("theaterId", theaterId);
        map.put("theaterName", theaterName);
        map.put("startTimeMillis", startTimeMillis);
        map.put("price", price);
        return map;
    }

    public void fetchMovies(DataCallback<List<Movie>> callback) {
        firestore.collection("movies")
                .orderBy("title")
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Movie> list = new ArrayList<>();
                    snapshot.getDocuments().forEach(doc -> list.add(Movie.fromDoc(doc)));
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onError);
    }

    public void fetchShowtimes(String movieId, DataCallback<List<Showtime>> callback) {
        firestore.collection("showtimes")
                .whereEqualTo("movieId", movieId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Showtime> list = new ArrayList<>();
                    snapshot.getDocuments().forEach(doc -> list.add(Showtime.fromDoc(doc)));
                    Collections.sort(list, Comparator.comparingLong(showtime -> showtime.startTimeMillis));
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onError);
    }

    public void fetchBookedSeats(String showtimeId, DataCallback<List<String>> callback) {
        firestore.collection("tickets")
                .whereEqualTo("showtimeId", showtimeId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<String> booked = new ArrayList<>();
                    snapshot.getDocuments().forEach(doc -> {
                        List<String> seats = (List<String>) doc.get("seats");
                        if (seats != null) booked.addAll(seats);
                    });
                    callback.onSuccess(booked);
                })
                .addOnFailureListener(callback::onError);
    }

    public void bookTicket(Movie movie, Showtime showtime, List<String> seats, OperationCallback callback) {
        FirebaseUser user = getCurrentUser();
        if (user == null) {
            callback.onError(new IllegalStateException("User chua dang nhap."));
            return;
        }

        long totalPrice = showtime.price * seats.size();
        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getUid());
        data.put("showtimeId", showtime.id); // Quan trọng để lọc ghế đã đặt
        data.put("movieId", movie.id);
        data.put("movieTitle", movie.title);
        data.put("theaterName", showtime.theaterName);
        data.put("startTimeMillis", showtime.startTimeMillis);
        data.put("quantity", seats.size());
        data.put("seats", seats);
        data.put("totalPrice", totalPrice);
        data.put("status", "BOOKED");
        data.put("createdAt", System.currentTimeMillis());

        firestore.collection("tickets")
                .add(data)
                .addOnSuccessListener(ref -> callback.onSuccess(ref.getId()))
                .addOnFailureListener(callback::onError);
    }

    public void fetchMyTickets(DataCallback<List<Ticket>> callback) {
        FirebaseUser user = getCurrentUser();
        if (user == null) {
            callback.onError(new IllegalStateException("User chua dang nhap."));
            return;
        }

        firestore.collection("tickets")
                .whereEqualTo("userId", user.getUid())
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Ticket> list = new ArrayList<>();
                    snapshot.getDocuments().forEach(doc -> list.add(Ticket.fromDoc(doc)));
                    Collections.sort(list, Comparator.comparingLong(ticket -> ticket.startTimeMillis));
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onError);
    }
}
