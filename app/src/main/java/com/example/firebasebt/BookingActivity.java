package com.example.firebasebt;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firebasebt.adapters.SeatAdapter;
import com.example.firebasebt.data.FirebaseRepository;
import com.example.firebasebt.models.Movie;
import com.example.firebasebt.models.Showtime;
import com.example.firebasebt.notifications.ReminderScheduler;
import com.example.firebasebt.utils.TimeFormatter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BookingActivity extends AppCompatActivity {

    private FirebaseRepository repository;
    private Movie movie;
    private List<Showtime> showtimes = new ArrayList<>();

    private MaterialAutoCompleteTextView showtimeDropdown;
    private TextView totalText;
    private TextView selectedSeatsText;
    private ProgressBar progressBar;
    private RecyclerView rvSeats;
    private SeatAdapter seatAdapter;

    private List<String> selectedSeats = new ArrayList<>();
    private Showtime selectedShowtime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        repository = FirebaseRepository.getInstance();

        bindViews();
        parseMovieFromIntent();
        setupActions();
        loadShowtimes();
    }

    private void bindViews() {
        showtimeDropdown = findViewById(R.id.dropdownShowtime);
        totalText = findViewById(R.id.tvTotalPrice);
        selectedSeatsText = findViewById(R.id.tvSelectedSeats);
        progressBar = findViewById(R.id.progressBooking);
        rvSeats = findViewById(R.id.rvSeats);
        
        rvSeats.setLayoutManager(new GridLayoutManager(this, 8));
    }

    private void parseMovieFromIntent() {
        movie = new Movie();
        Intent intent = getIntent();
        movie.id = intent.getStringExtra("movie_id");
        movie.title = intent.getStringExtra("movie_title");
        movie.genre = intent.getStringExtra("movie_genre");
        movie.durationMinutes = intent.getIntExtra("movie_duration", 0);
        movie.rating = intent.getDoubleExtra("movie_rating", 0.0);
        movie.description = intent.getStringExtra("movie_desc");
        movie.basePrice = intent.getLongExtra("movie_price", 0L);

        TextView title = findViewById(R.id.tvBookingMovieTitle);
        TextView meta = findViewById(R.id.tvBookingMovieMeta);

        title.setText(movie.title);
        meta.setText(String.format(Locale.getDefault(), "%s • %d phút • %.1f/10",
                movie.genre,
                movie.durationMinutes,
                movie.rating));
    }

    private void setupActions() {
        MaterialButton confirmButton = findViewById(R.id.btnConfirmBooking);
        MaterialButton backButton = findViewById(R.id.btnBookingBack);

        backButton.setOnClickListener(v -> finish());

        showtimeDropdown.setOnItemClickListener((parent, view, position, id) -> {
            selectedShowtime = showtimes.get(position);
            loadBookedSeats();
        });

        confirmButton.setOnClickListener(v -> confirmBooking());
    }

    private void loadShowtimes() {
        progressBar.setVisibility(View.VISIBLE);
        repository.fetchShowtimes(movie.id, new FirebaseRepository.DataCallback<List<Showtime>>() {
            @Override
            public void onSuccess(List<Showtime> data) {
                progressBar.setVisibility(View.GONE);
                showtimes = data;
                List<String> labels = new ArrayList<>();
                for (Showtime showtime : data) {
                    labels.add(showtime.theaterName + " - " + TimeFormatter.formatDateTime(showtime.startTimeMillis));
                }
                showtimeDropdown.setSimpleItems(labels.toArray(new String[0]));
                if (!showtimes.isEmpty()) {
                    selectedShowtime = showtimes.get(0);
                    showtimeDropdown.setText(labels.get(0), false);
                    loadBookedSeats();
                }
            }

            @Override
            public void onError(Exception e) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(BookingActivity.this, "Lỗi tải suất chiếu", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadBookedSeats() {
        if (selectedShowtime == null) return;
        
        progressBar.setVisibility(View.VISIBLE);
        repository.fetchBookedSeats(selectedShowtime.id, new FirebaseRepository.DataCallback<List<String>>() {
            @Override
            public void onSuccess(List<String> bookedSeats) {
                progressBar.setVisibility(View.GONE);
                setupSeatGrid(bookedSeats);
            }

            @Override
            public void onError(Exception e) {
                progressBar.setVisibility(View.GONE);
                setupSeatGrid(new ArrayList<>());
            }
        });
    }

    private void setupSeatGrid(List<String> bookedSeats) {
        selectedSeats.clear();
        updateUI();
        
        seatAdapter = new SeatAdapter(bookedSeats, seats -> {
            selectedSeats = seats;
            updateUI();
        });
        rvSeats.setAdapter(seatAdapter);
    }

    private void updateUI() {
        if (selectedSeats.isEmpty()) {
            selectedSeatsText.setText("Ghế: chưa chọn");
            totalText.setText("Tổng: 0 VND");
        } else {
            StringBuilder sb = new StringBuilder("Ghế: ");
            for (int i = 0; i < selectedSeats.size(); i++) {
                sb.append(selectedSeats.get(i));
                if (i < selectedSeats.size() - 1) sb.append(", ");
            }
            selectedSeatsText.setText(sb.toString());
            
            long pricePerSeat = selectedShowtime != null ? selectedShowtime.price : movie.basePrice;
            totalText.setText(String.format(Locale.getDefault(), "Tổng: %,d VND", pricePerSeat * selectedSeats.size()));
        }
    }

    private void confirmBooking() {
        if (selectedShowtime == null) {
            Toast.makeText(this, "Vui lòng chọn suất chiếu", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedSeats.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn ít nhất một ghế", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        repository.bookTicket(movie, selectedShowtime, selectedSeats, new FirebaseRepository.OperationCallback() {
            @Override
            public void onSuccess(String id) {
                progressBar.setVisibility(View.GONE);

                // 1. Thông báo đặt vé thành công ngay lập tức
                ReminderScheduler.showInstantNotification(BookingActivity.this,
                        movie.title,
                        selectedShowtime.theaterName);

                // 2. Lên lịch nhắc trước giờ chiếu 30 phút
                ReminderScheduler.schedule(BookingActivity.this,
                        id,
                        movie.title,
                        selectedShowtime.theaterName,
                        selectedShowtime.startTimeMillis);

                // 3. Nếu chưa cấp quyền exact alarm → nhắc người dùng cấp
                if (!ReminderScheduler.canScheduleExactAlarms(BookingActivity.this)) {
                    new AlertDialog.Builder(BookingActivity.this)
                            .setTitle("Cấp quyền báo thức")
                            .setMessage("Để nhận thông báo đúng giờ trước suất chiếu, hãy cấp quyền \"Lên lịch báo thức chính xác\" cho ứng dụng.")
                            .setPositiveButton("Mở cài đặt", (d, w) ->
                                    ReminderScheduler.openExactAlarmSettings(BookingActivity.this))
                            .setNegativeButton("Bỏ qua", null)
                            .show();
                } else {
                    Toast.makeText(BookingActivity.this,
                            "Đặt vé thành công! Bạn sẽ nhận thông báo trước giờ chiếu.",
                            Toast.LENGTH_LONG).show();
                }

                startActivity(new Intent(BookingActivity.this, MyTicketsActivity.class));
                finish();
            }

            @Override
            public void onError(Exception e) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(BookingActivity.this, "Lỗi đặt vé: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}