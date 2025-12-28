package com.timesync;

import android.os.Parcel;
import android.os.Parcelable;

public class Task implements Parcelable {
    private String category;
    private boolean completed;
    private String deadline; // Human-readable deadline
    private long deadlineTimestamp; // Timestamp in milliseconds
    private String description;
    private String priority;
    private String status;
    private String taskId;
    private int taskProgress;
    private String title;
    private String userId;

    // Default constructor required for Firebase
    public Task() {
    }

    // Constructor with parameters
    public Task(String userId, String taskId, String title, String category, String description,
                String deadline, long deadlineTimestamp, String priority, String status,
                boolean completed, int taskProgress) {
        this.userId = userId;
        this.taskId = taskId;
        this.title = title;
        this.category = category;
        this.description = description;
        this.deadline = deadline;
        this.deadlineTimestamp = deadlineTimestamp;
        this.priority = priority;
        this.status = status;
        this.completed = completed;
        this.taskProgress = taskProgress;
    }

    // Parcelable implementation
    protected Task(Parcel in) {
        category = in.readString();
        completed = in.readByte() != 0;
        deadline = in.readString();
        deadlineTimestamp = in.readLong();
        description = in.readString();
        priority = in.readString();
        status = in.readString();
        taskId = in.readString();
        taskProgress = in.readInt();
        title = in.readString();
        userId = in.readString();
    }

    public static final Creator<Task> CREATOR = new Creator<Task>() {
        @Override
        public Task createFromParcel(Parcel in) {
            return new Task(in);
        }

        @Override
        public Task[] newArray(int size) {
            return new Task[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(category);
        dest.writeByte((byte) (completed ? 1 : 0));
        dest.writeString(deadline);
        dest.writeLong(deadlineTimestamp);
        dest.writeString(description);
        dest.writeString(priority);
        dest.writeString(status);
        dest.writeString(taskId);
        dest.writeInt(taskProgress);
        dest.writeString(title);
        dest.writeString(userId);
    }

    // Getters and Setters (keep all existing getters and setters)

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDeadline() {
        return deadline;
    }

    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }

    public long getDeadlineTimestamp() {
        return deadlineTimestamp;
    }

    public void setDeadlineTimestamp(long deadlineTimestamp) {
        this.deadlineTimestamp = deadlineTimestamp;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public int getTaskProgress() {
        return taskProgress;
    }

    public void setTaskProgress(int taskProgress) {
        this.taskProgress = taskProgress;
    }
}