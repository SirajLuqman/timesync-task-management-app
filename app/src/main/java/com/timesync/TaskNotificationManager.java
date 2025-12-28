package com.timesync;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

public class TaskNotificationManager {

    private static final String TAG = "TaskNotificationManager";
    private static final String CHANNEL_ID = "TASK_CHANNEL_ID";
    private static final String DATE_FORMAT = "dd/MM/yyyy HH:mm";

    private final DatabaseReference mDatabase;
    private final Context context;

    public TaskNotificationManager(Context context) {
        this.context = context;
        this.mDatabase = FirebaseDatabase.getInstance().getReference();
        createNotificationChannel();
    }

    // 1. Enhanced Notification Channel Setup
    public void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Task Deadline Alerts",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifications for upcoming task deadlines");
            channel.enableLights(true);
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0, 500, 200, 500});
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);

            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
                Log.d(TAG, "Notification channel created successfully");
            }
        }
    }

    // 2. Task Checking with Proper Task Initialization
    public void checkPendingTasks() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        if (userId == null) {
            Log.w(TAG, "User not logged in, cannot check tasks");
            return;
        }

        Log.d(TAG, "Checking tasks for user: " + userId);
        mDatabase.child("tasks").child(userId).addListenerForSingleValueEvent(
                new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        Log.d(TAG, "Processing " + dataSnapshot.getChildrenCount() + " tasks");
                        for (DataSnapshot taskSnapshot : dataSnapshot.getChildren()) {
                            Task task = taskSnapshot.getValue(Task.class);
                            if (task != null) {
                                task.setTaskId(taskSnapshot.getKey());
                                checkAndNotifyTask(task);
                            }
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Log.e(TAG, "Database error: " + error.getMessage());
                    }
                }
        );
    }

    private void checkAndNotifyTask(Task task) {
        if (task.getDeadline() == null) {
            Log.w(TAG, "Skipping task with null deadline: " + task.getTitle());
            return;
        }

        Log.d(TAG, "Checking task: " + task.getTitle() +
                " | Deadline: " + task.getDeadline());

        if (isTaskNearDeadline(task.getDeadline())) {
            Log.d(TAG, "Deadline approaching for: " + task.getTitle());
            triggerNotification(task);
        }
    }

    // 3. Fixed Deadline Parsing with Timezone Handling
    private boolean isTaskNearDeadline(String taskDeadline) {
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
            dateFormat.setTimeZone(TimeZone.getDefault());

            Date deadlineDate = dateFormat.parse(taskDeadline);
            Date currentDate = new Date();

            long diffInMillis = deadlineDate.getTime() - currentDate.getTime();
            long diffInHours = TimeUnit.MILLISECONDS.toHours(diffInMillis);

            Log.d(TAG, String.format(Locale.US,
                    "Deadline: %s | Current: %s | Hours left: %d",
                    deadlineDate,
                    currentDate,
                    diffInHours
            ));

            return diffInHours <= 24 && diffInHours >= 0;
        } catch (Exception e) {
            Log.e(TAG, "Failed to parse deadline: " + taskDeadline, e);
            return false;
        }
    }

    // 4. Notification Trigger with Complete Task Support
    private void triggerNotification(Task task) {
        if (!checkNotificationPermission()) {
            Log.w(TAG, "Notification permission not granted");
            Toast.makeText(context, "Please enable notifications", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show system notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification_alert)
                .setContentTitle("⚠️ " + task.getTitle())
                .setContentText("Due: " + task.getDeadline())
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setAutoCancel(true)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC);

        try {
            int notificationId = (task.getTaskId() + task.getDeadline()).hashCode();
            NotificationManagerCompat.from(context).notify(notificationId, builder.build());
            Log.d(TAG, "System notification displayed for: " + task.getTitle());

            // Save to Firebase for NotificationActivity
            saveNotificationToFirebase(task);
        } catch (Exception e) {
            Log.e(TAG, "Failed to show notification", e);
        }
    }

    // 5. Enhanced Save Notification to Firebase with Detailed Logging
    private void saveNotificationToFirebase(Task task) {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        if (userId == null) {
            Log.e(TAG, "🔥 Cannot save notification - user not logged in");
            return;
        }

        DatabaseReference notificationRef = mDatabase.child("notifications").child(userId).push();
        String notificationPath = notificationRef.toString();

        NotificationItem notification = new NotificationItem(
                "Task Deadline: " + task.getTitle(),
                "Due: " + task.getDeadline(),
                System.currentTimeMillis()
        );

        Log.d(TAG, "🔄 Attempting to save notification to Firebase...");
        Log.d(TAG, "📌 Path: " + notificationPath);
        Log.d(TAG, "📝 Content: " + notification.getTitle() + " | " + notification.getMessage());

        notificationRef.setValue(notification)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "✅ Notification saved successfully to Firebase");
                    Log.d(TAG, "🔗 Path: " + notificationPath);
                    Log.d(TAG, "🕒 Timestamp: " + notification.getTimestamp());
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Failed to save notification to Firebase", e);
                    Log.e(TAG, "🚨 Error details: " + e.getMessage());
                    e.printStackTrace();
                });
    }

    // 6. Comprehensive Permission Check
    private boolean checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            boolean hasPermission = ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED;

            Log.d(TAG, "Notification permission granted: " + hasPermission);
            return hasPermission;
        }
        return true;
    }

    // 7. Enhanced Debugging Tools
    public void debugNotificationSystem() {
        Log.d(TAG, "=== 🚀 NOTIFICATION SYSTEM DEBUG ===");

        // Test channel
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            NotificationChannel channel = manager.getNotificationChannel(CHANNEL_ID);
            Log.d(TAG, "Channel exists: " + (channel != null));
            if (channel != null) {
                Log.d(TAG, "Channel importance: " + channel.getImportance());
            }
        }

        // Test permission
        Log.d(TAG, "Notification permission: " + checkNotificationPermission());

        // Create test task
        Task testTask = createTestTask("12/04/2025 07:30");
        Log.d(TAG, "🛠 Created test task with deadline: " + testTask.getDeadline());

        // Test deadline parsing
        Log.d(TAG, "⏳ Testing deadline parsing...");
        boolean shouldNotify = isTaskNearDeadline(testTask.getDeadline());
        Log.d(TAG, "🔔 Should notify for this deadline: " + shouldNotify);

        // Trigger test notification
        Log.d(TAG, "🎯 Attempting to show test notification...");
        triggerNotification(testTask);
    }

    private Task createTestTask(String deadline) {
        Task task = new Task();
        task.setTaskId("test_" + System.currentTimeMillis());
        task.setUserId(FirebaseAuth.getInstance().getCurrentUser().getUid());
        task.setTitle("Test Notification");
        task.setDescription("This is a test notification");
        task.setDeadline(deadline);
        task.setPriority("High");
        task.setCategory("Debug");
        task.setStatus("Pending");
        task.setCompleted(false);
        task.setTaskProgress(0);
        return task;
    }
}