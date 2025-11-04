package com.eduno.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.eduno.R;

import java.util.List;

public class RecentActivityAdapter extends RecyclerView.Adapter<RecentActivityAdapter.ViewHolder> {

    private List<RecentActivity> recentActivities;

    public RecentActivityAdapter(List<RecentActivity> recentActivities) {
        this.recentActivities = recentActivities;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recent_activity, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RecentActivity activity = recentActivities.get(position);
        holder.activityText.setText(activity.getText());
        holder.activityTime.setText(activity.getTime());
    }

    @Override
    public int getItemCount() {
        return recentActivities.size();
    }

    public void updateData(List<RecentActivity> newActivities) {
        this.recentActivities.clear();
        this.recentActivities.addAll(newActivities);
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public final TextView activityText;
        public final TextView activityTime;

        public ViewHolder(View view) {
            super(view);
            activityText = view.findViewById(R.id.activityText);
            activityTime = view.findViewById(R.id.activityTime);
        }
    }
}
