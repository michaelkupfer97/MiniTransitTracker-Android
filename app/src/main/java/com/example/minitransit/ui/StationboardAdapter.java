package com.example.minitransit.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.minitransit.R;
import com.example.minitransit.model.StationBoardEntry;
import com.example.minitransit.model.Stop;
import com.example.minitransit.util.TimeUtils;

import java.util.ArrayList;
import java.util.List;

public class StationboardAdapter extends RecyclerView.Adapter<StationboardAdapter.ViewHolder> {

    private List<StationBoardEntry> items = new ArrayList<>();

    public void setItems(List<StationBoardEntry> newItems) {
        items = newItems != null ? newItems : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StationboardAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_stationboard, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StationboardAdapter.ViewHolder holder, int position) {
        StationBoardEntry entry = items.get(position);

        String lineText = entry.getCategory() + " " + entry.getNumber();
        holder.tvLine.setText(lineText);

        String destText = "To " + entry.getTo();
        holder.tvDestination.setText(destText);

        Stop stop = entry.getStop();
        String time = "-";
        if (stop != null) {
            String base = stop.getDeparture();
            if (stop.getPrognosis() != null && stop.getPrognosis().getDeparture() != null) {
                base = stop.getPrognosis().getDeparture();
            }
            time = TimeUtils.formatDepartureTime(base);
        }
        holder.tvTime.setText(time);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvLine;
        TextView tvDestination;
        TextView tvTime;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvLine = itemView.findViewById(R.id.tvLine);
            tvDestination = itemView.findViewById(R.id.tvDestination);
            tvTime = itemView.findViewById(R.id.tvTime);
        }
    }
}
