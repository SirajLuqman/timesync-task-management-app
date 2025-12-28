package com.timesync.adapters;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.timesync.R;
import com.timesync.Task;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {

    private static final String TAG = "NotificationAdapter";
    private List<Task> taskList;

    public NotificationAdapter(List<Task> taskList) {
        this.taskList = new ArrayList<>(taskList != null ? taskList : new ArrayList<>());
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.activity_item_notification, parent, false);
        return new NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        Task task = taskList.get(position);
        Log.d(TAG, "Binding Task: " + task.getTitle() + " at position " + position);

        holder.title.setText(task.getTitle());
        holder.message.setText(task.getDescription());

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
        String formattedTime = sdf.format(task.getDeadlineTimestamp());
        holder.time.setText(formattedTime);
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public void updateNotifications(List<Task> newNotifications) {
        List<Task> newList = newNotifications != null ? newNotifications : new ArrayList<>();
        if (!new ArrayList<>(taskList).equals(newList)) {
            taskList.clear();
            taskList.addAll(newList);
            notifyDataSetChanged();
            Log.d(TAG, "Notifications updated. New count: " + taskList.size());
        }
    }

    public static class NotificationViewHolder extends RecyclerView.ViewHolder {
        TextView title, message, time;

        public NotificationViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.notificationTitle);
            message = itemView.findViewById(R.id.notificationMessage);
            time = itemView.findViewById(R.id.notificationTime);
        }
    }
}