package com.example.firebasebt;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firebasebt.adapters.TicketAdapter;
import com.example.firebasebt.data.FirebaseRepository;
import com.example.firebasebt.models.Ticket;

import java.util.List;

public class MyTicketsActivity extends AppCompatActivity {

    private FirebaseRepository repository;
    private TicketAdapter ticketAdapter;
    private ProgressBar progressBar;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_tickets);

        repository = FirebaseRepository.getInstance();

        progressBar = findViewById(R.id.progressTickets);
        emptyView = findViewById(R.id.tvEmptyTickets);
        RecyclerView recyclerView = findViewById(R.id.recyclerTickets);

        ticketAdapter = new TicketAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(ticketAdapter);

        findViewById(R.id.btnBackToMovies).setOnClickListener(v -> finish());

        loadTickets();
    }

    private void loadTickets() {
        progressBar.setVisibility(View.VISIBLE);
        repository.fetchMyTickets(new FirebaseRepository.DataCallback<List<Ticket>>() {
            @Override
            public void onSuccess(List<Ticket> data) {
                progressBar.setVisibility(View.GONE);
                ticketAdapter.submit(data);
                emptyView.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(Exception e) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MyTicketsActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
