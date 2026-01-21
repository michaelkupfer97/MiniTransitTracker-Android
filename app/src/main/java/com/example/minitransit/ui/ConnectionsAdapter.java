package com.example.minitransit.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.minitransit.R;
import com.example.minitransit.model.Connection;
import com.example.minitransit.model.Stop;
import com.example.minitransit.util.TimeUtils;

import java.util.ArrayList;
import java.util.List;

public class ConnectionsAdapter extends RecyclerView.Adapter<ConnectionsAdapter.ViewHolder> {

    private final List<Connection> items = new ArrayList<>();

    public void setItems (List<Connection> newItems){
        items.clear();
        if(newItems != null){
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ){
        View view = LayoutInflater.from((parent.getContext()))
                .inflate(R.layout.item_connection,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ){
        Connection connection = items.get(position);

        Stop from = connection.getFrom();
        Stop to = connection.getTo();

        String fromName = (from != null && from.getStation() != null) ? from.getStation().getName() : "From ?";
        String toName   = (to != null && to.getStation() != null) ? to.getStation().getName() : "To ?";


        holder.tvRouteTitle.setText(fromName + " → " + toName);

        String depTime = from != null ? TimeUtils.formatDepartureTime(from.getDeparture()) : "-";
        String arrTime = to != null ? TimeUtils.formatDepartureTime(to.getArrival()) : "-";


        String duration = connection.getDuration();
        if (duration != null && duration.contains(":")) {
            // "00d00:43:00" → "00:43"
            String[] parts = duration.split("d");
            if (parts.length == 2) {
                String timePart = parts[1]; // 00:43:00
                String[] t = timePart.split(":");
                if (t.length >= 2) {
                    duration = t[0] + ":" + t[1];
                }
            }
        }

        String timesText = "Dep " + depTime + "  •  Arr " + arrTime;
        if (duration != null) {
            timesText += "  •  " + duration;
        }
        holder.tvRouteTimes.setText(timesText);

        if (connection.getProducts() != null && !connection.getProducts().isEmpty()) {
            holder.tvRouteProducts.setText("Lines: " + String.join(", ", connection.getProducts()));
        } else {
            holder.tvRouteProducts.setText("Lines: n/a");
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRouteTitle;
        TextView tvRouteTimes;
        TextView tvRouteProducts;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRouteTitle = itemView.findViewById(R.id.tvRouteTitle);
            tvRouteTimes = itemView.findViewById(R.id.tvRouteTimes);
            tvRouteProducts = itemView.findViewById(R.id.tvRouteProducts);
        }
    }
}

