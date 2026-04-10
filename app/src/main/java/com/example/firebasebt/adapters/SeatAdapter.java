package com.example.firebasebt.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.firebasebt.R;
import com.google.android.material.card.MaterialCardView;
import java.util.ArrayList;
import java.util.List;

public class SeatAdapter extends RecyclerView.Adapter<SeatAdapter.SeatViewHolder> {

    private final List<String> seats;
    private final List<String> selectedSeats = new ArrayList<>();
    private final List<String> bookedSeats;
    private final OnSeatSelectedListener listener;

    public interface OnSeatSelectedListener {
        void onSeatChanged(List<String> selectedSeats);
    }

    public SeatAdapter(List<String> bookedSeats, OnSeatSelectedListener listener) {
        this.bookedSeats = bookedSeats != null ? bookedSeats : new ArrayList<>();
        this.listener = listener;
        this.seats = generateSeats();
    }

    private List<String> generateSeats() {
        List<String> list = new ArrayList<>();
        String[] rows = {"A", "B", "C", "D", "E"};
        for (String row : rows) {
            for (int i = 1; i <= 8; i++) {
                list.add(row + i);
            }
        }
        return list;
    }

    @NonNull
    @Override
    public SeatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new SeatViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_seat, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull SeatViewHolder holder, int position) {
        String seat = seats.get(position);
        holder.tvSeat.setText(seat);

        if (bookedSeats.contains(seat)) {
            holder.card.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.cinema_accent));
            holder.card.setEnabled(false);
        } else if (selectedSeats.contains(seat)) {
            holder.card.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.cinema_primary));
            holder.card.setStrokeWidth(0);
        } else {
            holder.card.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.cinema_surface_soft));
            int strokePx = (int) (2 * holder.itemView.getContext().getResources().getDisplayMetrics().density);
            holder.card.setStrokeWidth(strokePx);
            holder.card.setEnabled(true);
        }

        holder.itemView.setOnClickListener(v -> {
            if (bookedSeats.contains(seat)) return;
            if (selectedSeats.contains(seat)) {
                selectedSeats.remove(seat);
            } else {
                selectedSeats.add(seat);
            }
            notifyItemChanged(position);
            listener.onSeatChanged(selectedSeats);
        });
    }

    @Override
    public int getItemCount() {
        return seats.size();
    }

    static class SeatViewHolder extends RecyclerView.ViewHolder {
        TextView tvSeat;
        MaterialCardView card;
        SeatViewHolder(View itemView) {
            super(itemView);
            tvSeat = itemView.findViewById(R.id.tvSeatNumber);
            card = itemView.findViewById(R.id.cardSeat);
        }
    }
}