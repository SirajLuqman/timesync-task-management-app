package com.timesync.adapters;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.timesync.R;
import com.timesync.Task;

import java.util.ArrayList;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private static final String TAG = "TaskAdapter";

    private final Context context;
    private final List<Task> taskList; // List of tasks to display
    private final List<Task> fullTaskList; // Full list of tasks for filtering
    private final OnTaskClickListener clickListener; // Click listener for tasks

    // Interface for item click handling
    public interface OnTaskClickListener {
        void onTaskClick(Task task);
    }

    // Constructor
    public TaskAdapter(Context context, List<Task> taskList, OnTaskClickListener clickListener) {
        this.context = context;
        this.taskList = new ArrayList<>(taskList);
        this.fullTaskList = new ArrayList<>(taskList);
        this.clickListener = clickListener;
        Log.d(TAG, "TaskAdapter initialized with " + taskList.size() + " tasks.");
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);

// Set task title, deadline, and status
        holder.taskTitle.setText(task.getTitle() != null ? task.getTitle() : "Untitled Task");
        holder.taskDeadline.setText(task.getDeadline() != null ? task.getDeadline() : "No deadline");
        holder.taskStatus.setText(task.getStatus() != null ? task.getStatus() : "No status");

        // Dynamically set the priority indicator circle
        if (task.getPriority() != null) {
            switch (task.getPriority().toLowerCase()) { // Case-insensitive handling
                case "high":
                    holder.taskPriority.setBackgroundResource(R.drawable.circle_high); // Red circle for High
                    break;
                case "medium":
                    holder.taskPriority.setBackgroundResource(R.drawable.circle_medium); // Orange circle for Medium
                    break;
                case "low":
                    holder.taskPriority.setBackgroundResource(R.drawable.circle_low); // Green circle for Low
                    break;
                default:
                    holder.taskPriority.setBackgroundResource(android.R.color.darker_gray); // Default gray circle
                    break;
            }
        } else {
            holder.taskPriority.setBackgroundResource(android.R.color.darker_gray); // Default gray circle for null priority
        }

        // Set task click listener
        holder.itemView.setOnClickListener(v -> {
            Log.d(TAG, "Task clicked: " + task.getTitle() + ", taskId: " + task.getTaskId());
            if (clickListener != null) {
                clickListener.onTaskClick(task); // Handle task click event
            }
        });

        Log.d(TAG, "Task bound to ViewHolder: " + task.getTitle());
    }

    @Override
    public int getItemCount() {
        return taskList.size(); // Return the number of tasks in the filtered list
    }

    // Filter the task list based on a query
    public void filter(String query) {
        if (query.isEmpty()) {
            taskList.clear();
            taskList.addAll(fullTaskList); // Restore full list on empty query
        } else {
            List<Task> filteredList = new ArrayList<>();
            for (Task task : fullTaskList) {
                if (task.getTitle() != null && task.getTitle().toLowerCase().contains(query.toLowerCase())) {
                    filteredList.add(task); // Add matching tasks to the filtered list
                }
            }
            taskList.clear();
            taskList.addAll(filteredList); // Update filtered list
        }
        notifyDataSetChanged(); // Notify RecyclerView of the changes
        Log.d(TAG, "TaskAdapter filtered. Filtered size: " + taskList.size());
    }

    // Update the task list with a new list
    public void updateTaskList(List<Task> updatedList) {
        taskList.clear();
        taskList.addAll(updatedList);

        fullTaskList.clear();
        fullTaskList.addAll(updatedList);

        notifyDataSetChanged(); // Notify RecyclerView of the changes
        Log.d(TAG, "TaskAdapter updated with " + updatedList.size() + " tasks.");
    }

    // ViewHolder for tasks
    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView taskTitle, taskDeadline, taskStatus; // Title, deadline, and status of the task
        View taskPriority; // Circular priority indicator

        public TaskViewHolder(View itemView) {
            super(itemView);
            taskTitle = itemView.findViewById(R.id.taskTitle); // Link to XML ID for task title
            taskPriority = itemView.findViewById(R.id.taskPriority); // Link to XML ID for priority circle
            taskDeadline = itemView.findViewById(R.id.taskDeadline); // Link to XML ID for task deadline
            taskStatus = itemView.findViewById(R.id.taskStatus); // Link to XML ID for task status
        }
    }
}