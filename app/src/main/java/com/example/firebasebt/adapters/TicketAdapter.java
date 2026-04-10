package com.example.firebasebt.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firebasebt.R;
import com.example.firebasebt.models.Ticket;
import com.example.firebasebt.utils.TimeFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TicketAdapter extends RecyclerView.Adapter<TicketAdapter.TicketViewHolder> {

    private final List<Ticket> tickets = new ArrayList<>();

    public void submit(List<Ticket> data) {
        tickets.clear();
        tickets.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TicketViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ticket, parent, false);
        return new TicketViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TicketViewHolder holder, int position) {
        holder.bind(tickets.get(position));
    }

    @Override
    public int getItemCount() {
        return tickets.size();
    }

    static class TicketViewHolder extends RecyclerView.ViewHolder {
        private final TextView movieTitle;
        private final TextView theaterName;
        private final TextView dateTime;
        private final TextView ticketMeta;
        private final TextView totalPrice;

        TicketViewHolder(@NonNull View itemView) {
            super(itemView);
            movieTitle = itemView.findViewById(R.id.tvTicketMovieTitle);
            theaterName = itemView.findViewById(R.id.tvTicketTheater);
            dateTime = itemView.findViewById(R.id.tvTicketTime);
            ticketMeta = itemView.findViewById(R.id.tvTicketMeta);
            totalPrice = itemView.findViewById(R.id.tvTicketTotal);
        }

        void bind(Ticket ticket) {
            movieTitle.setText(ticket.movieTitle);
            theaterName.setText(ticket.theaterName);
            dateTime.setText(TimeFormatter.formatDateTime(ticket.startTimeMillis));
            ticketMeta.setText(String.format(Locale.getDefault(), "Số lượng: %d • %s",
                    ticket.quantity,
                    ticket.status == null ? "BOOKED" : ticket.status));
            totalPrice.setText(String.format(Locale.getDefault(), "%,d VND", ticket.totalPrice));
        }
    }
}
