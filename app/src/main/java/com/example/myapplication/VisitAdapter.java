package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class VisitAdapter extends RecyclerView.Adapter<VisitAdapter.VisitViewHolder> {

    private final List<Visit> visits;
    private final OnVisitClickListener listener;

    public interface OnVisitClickListener {
        void onVisitClick(Visit visit);
        void onVisitLongClick(Visit visit);
    }

    public VisitAdapter(List<Visit> visits, OnVisitClickListener listener) {
        this.visits = visits;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VisitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_visit, parent, false);
        return new VisitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VisitViewHolder holder, int position) {
        Visit visit = visits.get(position);
        holder.bind(visit, listener);
    }

    @Override
    public int getItemCount() {
        return visits.size();
    }

    static class VisitViewHolder extends RecyclerView.ViewHolder {
        TextView title, dateCategory, weather, location;
        ImageView favorite;

        public VisitViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textViewTitle);
            dateCategory = itemView.findViewById(R.id.textViewDateCategory);
            weather = itemView.findViewById(R.id.textViewWeather);
            location = itemView.findViewById(R.id.textViewLocation);
            favorite = itemView.findViewById(R.id.imageViewFavorite);
        }

        public void bind(Visit visit, OnVisitClickListener listener) {
            title.setText(visit.title);
            dateCategory.setText(String.format("%s | %s", visit.date, visit.category));
            weather.setText(String.format(Locale.getDefault(), "%.1f°C - %s", visit.temperature, visit.weatherCondition));
            location.setText(String.format(Locale.getDefault(), "Lat: %.4f, Lon: %.4f", visit.latitude, visit.longitude));
            favorite.setImageResource(visit.favorite ? android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off);

            itemView.setOnClickListener(v -> listener.onVisitClick(visit));
            itemView.setOnLongClickListener(v -> {
                listener.onVisitLongClick(visit);
                return true;
            });
        }
    }
}
