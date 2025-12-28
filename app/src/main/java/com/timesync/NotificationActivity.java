package com.timesync;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import com.timesync.adapters.NotificationAdapter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NotificationActivity extends AppCompatActivity {

    private static final String TAG = "NotificationActivity";
    private RecyclerView notificationsRecyclerView;
    private NotificationAdapter adapter;
    private final List<Task> notificationList = new ArrayList<>();
    private DatabaseReference tasksRef;
    private final Handler deadlineCheckHandler = new Handler();
    private final Runnable deadlineCheckRunnable = new Runnable() {
        @Override
        public void run() {
            checkDeadlines();
            deadlineCheckHandler.postDelayed(this, 60000); // Check every minute
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        setupToolbar();
        setupRecyclerView();
        attachTasksListener();
    }

    @Override
    protected void onResume() {
        super.onResume();
        deadlineCheckHandler.post(deadlineCheckRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        deadlineCheckHandler.removeCallbacks(deadlineCheckRunnable);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Notifications");
        }
    }

    private void setupRecyclerView() {
        notificationsRecyclerView = findViewById(R.id.notificationsRecyclerView);
        notificationsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotificationAdapter(new ArrayList<>());
        notificationsRecyclerView.setAdapter(adapter);
    }

    private void checkDeadlines() {
        long currentTime = System.currentTimeMillis();
        long twentyFourHoursInMillis = 24 * 60 * 60 * 1000;

        List<Task> validTasks = new ArrayList<>();
        for (Task task : notificationList) {
            long timeLeft = task.getDeadlineTimestamp() - currentTime;
            if (timeLeft > 0 && timeLeft <= twentyFourHoursInMillis) {
                validTasks.add(task);
            }
        }

        if (validTasks.size() != notificationList.size()) {
            notificationList.clear();
            notificationList.addAll(validTasks);
            runOnUiThread(() -> {
                adapter.updateNotifications(new ArrayList<>(notificationList));
                if (notificationList.isEmpty()) {
                    Toast.makeText(NotificationActivity.this,
                            "No upcoming deadlines within 24 hours",
                            Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void attachTasksListener() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        if (userId == null) {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tasksRef = FirebaseDatabase.getInstance().getReference("tasks").child(userId);
        tasksRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                long currentTime = System.currentTimeMillis();
                long twentyFourHoursInMillis = 24 * 60 * 60 * 1000;

                List<Task> newNotifications = new ArrayList<>();

                for (DataSnapshot taskSnapshot : snapshot.getChildren()) {
                    Task task = taskSnapshot.getValue(Task.class);
                    if (task != null) {
                        long timeLeft = task.getDeadlineTimestamp() - currentTime;
                        if (timeLeft > 0 && timeLeft <= twentyFourHoursInMillis) {
                            newNotifications.add(task);
                        }
                    }
                }

                Collections.sort(newNotifications, (t1, t2) ->
                        Long.compare(t1.getDeadlineTimestamp(), t2.getDeadlineTimestamp()));

                runOnUiThread(() -> {
                    notificationList.clear();
                    notificationList.addAll(newNotifications);
                    adapter.updateNotifications(new ArrayList<>(notificationList));

                    if (notificationList.isEmpty()) {
                        Toast.makeText(NotificationActivity.this,
                                "No upcoming deadlines within 24 hours",
                                Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to fetch tasks: " + error.getMessage());
                Toast.makeText(NotificationActivity.this,
                        "Failed to load notifications",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}