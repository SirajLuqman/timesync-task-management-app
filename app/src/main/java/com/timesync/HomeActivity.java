package com.timesync;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.timesync.adapters.TaskAdapter;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private EditText searchEditText;
    private ImageView profileIcon, notificationsIcon;
    private BottomNavigationView bottomNavigationView;

    private TextView totalTasksView, completedTasksView, pendingTasksView;
    private Button addTaskButton;

    private FirebaseAuth mAuth;
    private DatabaseReference tasksRef;

    private List<Task> taskList = new ArrayList<>();
    private TaskAdapter taskAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Initialize UI elements
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        searchEditText = findViewById(R.id.searchEditText);
        profileIcon = findViewById(R.id.profileIcon);
        notificationsIcon = findViewById(R.id.notificationsIcon);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        addTaskButton = findViewById(R.id.btnAddTask);

        totalTasksView = findViewById(R.id.total_tasks);
        completedTasksView = findViewById(R.id.completed_tasks);
        pendingTasksView = findViewById(R.id.pending_tasks);

        // Set up RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Firebase initialization
        mAuth = FirebaseAuth.getInstance();
        String uid = mAuth.getCurrentUser().getUid();
        tasksRef = FirebaseDatabase.getInstance().getReference("tasks").child(uid);

        // Set up the adapter for RecyclerView
        taskAdapter = new TaskAdapter(HomeActivity.this, new ArrayList<>(), task -> {
            Intent intent = new Intent(HomeActivity.this, TaskDetailsActivity.class);
            intent.putExtra("TASK_DATA", task);
            startActivity(intent);
        });

        recyclerView.setAdapter(taskAdapter);

        // Attach real-time listener for tasks
        attachTasksListener();

        // Add text change listener to search bar
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                taskAdapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        profileIcon.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            startActivity(intent);
        });

        notificationsIcon.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, NotificationActivity.class);
            startActivity(intent);
        });

        addTaskButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, AddTaskActivity.class);
            startActivity(intent);
        });

        setupBottomNavigation();
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_home) {
                return true;
            } else if (item.getItemId() == R.id.nav_focus) {
                Intent intent = new Intent(HomeActivity.this, FocusModeActivity.class);
                startActivity(intent);
                return true;
            } else if (item.getItemId() == R.id.nav_settings) {
                Intent intent = new Intent(HomeActivity.this, SettingsActivity.class);
                startActivity(intent);
                return true;
            } else if (item.getItemId() == R.id.nav_logout) {
                logoutUser();
                return true;
            }
            return false;
        });
    }

    private void logoutUser() {
        mAuth.signOut();
        Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    private void attachTasksListener() {
        progressBar.setVisibility(ProgressBar.VISIBLE);

        tasksRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                taskList.clear();
                for (DataSnapshot taskSnapshot : snapshot.getChildren()) {
                    Task task = taskSnapshot.getValue(Task.class);
                    if (task != null) {
                        taskList.add(task);
                    }
                }
                progressBar.setVisibility(ProgressBar.GONE);
                taskAdapter.updateTaskList(taskList);

                // Update task summary
                updateTaskSummary();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(ProgressBar.GONE);
                Log.e("Firebase", "Failed to load tasks: " + error.getMessage());
            }
        });
    }

    private void updateTaskSummary() {
        int totalTasks = taskList.size();
        int completedTasks = 0;
        int pendingTasks = 0;

        for (Task task : taskList) {
            if ("Completed".equalsIgnoreCase(task.getStatus())) {
                completedTasks++;
            } else {
                pendingTasks++;
            }
        }

        totalTasksView.setText(String.valueOf(totalTasks));
        completedTasksView.setText(String.valueOf(completedTasks));
        pendingTasksView.setText(String.valueOf(pendingTasks));
    }
}