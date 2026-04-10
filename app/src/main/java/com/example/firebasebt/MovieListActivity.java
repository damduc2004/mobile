package com.example.firebasebt;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firebasebt.adapters.MovieAdapter;
import com.example.firebasebt.data.FirebaseRepository;
import com.example.firebasebt.models.Movie;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;

public class MovieListActivity extends AppCompatActivity {

    private FirebaseRepository repository;
    private MovieAdapter movieAdapter;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_list);

        repository = FirebaseRepository.getInstance();
        if (repository.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        TextView greeting = findViewById(R.id.tvGreeting);
        MaterialButton myTicketsButton = findViewById(R.id.btnMyTickets);
        MaterialButton logoutButton = findViewById(R.id.btnLogout);
        MaterialButton refreshButton = findViewById(R.id.btnRefreshMovies);
        RecyclerView recyclerView = findViewById(R.id.recyclerMovies);
        progressBar = findViewById(R.id.progressMovies);

        FirebaseUser user = repository.getCurrentUser();
        greeting.setText("Xin chào, " + (user.getEmail() == null ? "bạn" : user.getEmail()));

        movieAdapter = new MovieAdapter(this::openBooking);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(movieAdapter);

        myTicketsButton.setOnClickListener(v -> startActivity(new Intent(this, MyTicketsActivity.class)));
        logoutButton.setOnClickListener(v -> {
            repository.signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
        refreshButton.setOnClickListener(v -> loadMovies());

        loadMovies();
    }

    private void loadMovies() {
        progressBar.setVisibility(View.VISIBLE);
        repository.ensureDemoSeed(() -> repository.fetchMovies(new FirebaseRepository.DataCallback<List<Movie>>() {
            @Override
            public void onSuccess(List<Movie> data) {
                progressBar.setVisibility(View.GONE);
                movieAdapter.submit(data);
            }

            @Override
            public void onError(Exception e) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MovieListActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }));
    }

    private void openBooking(Movie movie) {
        Intent intent = new Intent(this, BookingActivity.class);
        intent.putExtra("movie_id", movie.id);
        intent.putExtra("movie_title", movie.title);
        intent.putExtra("movie_genre", movie.genre);
        intent.putExtra("movie_duration", movie.durationMinutes);
        intent.putExtra("movie_rating", movie.rating);
        intent.putExtra("movie_desc", movie.description);
        intent.putExtra("movie_price", movie.basePrice);
        startActivity(intent);
    }
}
