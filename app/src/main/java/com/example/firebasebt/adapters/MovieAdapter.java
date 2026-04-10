package com.example.firebasebt.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firebasebt.R;
import com.example.firebasebt.models.Movie;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    public interface OnMovieClickListener {
        void onMovieClick(Movie movie);
    }

    private final List<Movie> movies = new ArrayList<>();
    private final OnMovieClickListener listener;

    public MovieAdapter(OnMovieClickListener listener) {
        this.listener = listener;
    }

    public void submit(List<Movie> newMovies) {
        movies.clear();
        movies.addAll(newMovies);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movies.get(position);
        holder.bind(movie);
    }

    @Override
    public int getItemCount() {
        return movies.size();
    }

    class MovieViewHolder extends RecyclerView.ViewHolder {
        private final TextView title;
        private final TextView meta;
        private final TextView description;
        private final TextView price;

        MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvMovieTitle);
            meta = itemView.findViewById(R.id.tvMovieMeta);
            description = itemView.findViewById(R.id.tvMovieDescription);
            price = itemView.findViewById(R.id.tvMoviePrice);
        }

        void bind(Movie movie) {
            title.setText(movie.title);
            meta.setText(String.format(Locale.getDefault(), "%s • %d phút • %.1f/10",
                    movie.genre,
                    movie.durationMinutes,
                    movie.rating));
            description.setText(movie.description);
            price.setText(String.format(Locale.getDefault(), "Từ %,d VND", movie.basePrice));
            itemView.setOnClickListener(v -> listener.onMovieClick(movie));
            itemView.findViewById(R.id.btnBookMovie).setOnClickListener(v -> listener.onMovieClick(movie));
        }
    }
}
