package com.timesync;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class TaskDetailsActivity extends AppCompatActivity {

    private static final String TAG = "TaskDetailsActivity";

    // UI Components
    private Toolbar toolbar;
    private EditText taskTitleInput, taskDescriptionInput;
    private Spinner spinnerPriority, spinnerCategory;
    private SeekBar taskProgressSeekBar;
    private TextView taskProgressPercentage, tvDeadline;
    private RadioGroup radioGroupStatus;
    private RadioButton radioNotStarted, radioInProgress, radioCompleted;
    private Button saveButton, deleteButton;

    // Data
    private Task task; // Explicitly using your Task class
    private DatabaseReference taskRef;
    private Calendar selectedDateTime = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_details);
        Log.d(TAG, "Activity created");

        initializeViews();
        setupToolbar();
        retrieveTaskData();
        initializeFirebaseReference();
        setupUIComponents();
        setupEventListeners();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        taskTitleInput = findViewById(R.id.taskTitleInput);
        taskDescriptionInput = findViewById(R.id.taskDescriptionInput);
        spinnerPriority = findViewById(R.id.spinner_priority);
        spinnerCategory = findViewById(R.id.spinner_category);
        taskProgressSeekBar = findViewById(R.id.taskProgressSeekBar);
        taskProgressPercentage = findViewById(R.id.taskProgressPercentage);
        radioGroupStatus = findViewById(R.id.radio_group_status);
        radioNotStarted = findViewById(R.id.radio_not_started);
        radioInProgress = findViewById(R.id.radio_in_progress);
        radioCompleted = findViewById(R.id.radio_completed);
        tvDeadline = findViewById(R.id.tv_deadline);
        saveButton = findViewById(R.id.saveButton);
        deleteButton = findViewById(R.id.deleteButton);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Task Details");
        }

        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void retrieveTaskData() {
        task = getIntent().getParcelableExtra("TASK_DATA");
        if (task == null) {
            Log.e(TAG, "No task data received in intent");
            showErrorAndFinish("Task data is missing");
            return;
        }

        Log.d(TAG, String.format("Received task - ID: %s, Title: %s, UserID: %s",
                task.getTaskId(), task.getTitle(), task.getUserId()));

        if (task.getTaskId() == null || task.getUserId() == null) {
            Log.e(TAG, "Task is missing critical data (ID or UserID)");
            showErrorAndFinish("Invalid task data");
            return;
        }
    }

    private void initializeFirebaseReference() {
        if (task == null) {
            Log.e(TAG, "Cannot initialize Firebase reference: Task object is null");
            showErrorAndFinish("Failed to initialize Firebase reference");
            return;
        }

        taskRef = FirebaseDatabase.getInstance().getReference()
                .child("tasks")
                .child(task.getUserId())
                .child(task.getTaskId());

        Log.d(TAG, "Firebase reference initialized: " + taskRef);
    }

    private void setupUIComponents() {
        populateSpinners();
        displayTaskDetails();
    }

    private void populateSpinners() {
        // Priority Spinner
        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(this,
                R.array.priority_options, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(priorityAdapter);

        // Category Spinner
        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(this,
                R.array.category_options, android.R.layout.simple_spinner_item);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);
    }

    private void displayTaskDetails() {
        // Basic Task Info
        taskTitleInput.setText(task.getTitle() != null ? task.getTitle() : "");
        taskDescriptionInput.setText(task.getDescription() != null ? task.getDescription() : "");

        // Progress
        int progress = task.getTaskProgress();
        taskProgressSeekBar.setProgress(progress);
        taskProgressPercentage.setText(progress + "%");

        // Deadline
        if (task.getDeadline() != null) {
            tvDeadline.setText(task.getDeadline());
        }

        // Priority and Category
        setSpinnerSelection(spinnerPriority, task.getPriority());
        setSpinnerSelection(spinnerCategory, task.getCategory());

        // Status
        setStatusRadioButton(task.getStatus());
    }

    private void setSpinnerSelection(Spinner spinner, String value) {
        if (value == null || spinner.getAdapter() == null) return;

        ArrayAdapter<?> adapter = (ArrayAdapter<?>) spinner.getAdapter();
        for (int i = 0; i < adapter.getCount(); i++) {
            if (value.equalsIgnoreCase(adapter.getItem(i).toString())) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void setStatusRadioButton(String status) {
        if (status == null) return;

        switch (status) {
            case "Not Started":
                radioNotStarted.setChecked(true);
                break;
            case "In Progress":
                radioInProgress.setChecked(true);
                break;
            case "Completed":
                radioCompleted.setChecked(true);
                break;
            default:
                radioNotStarted.setChecked(true);
        }
    }

    private void setupEventListeners() {
        // Save Button Click Listener
        saveButton.setOnClickListener(v -> {
            Log.d(TAG, "Save button clicked");

            // Collect updated task data
            String updatedTitle = taskTitleInput.getText().toString().trim();
            String updatedDescription = taskDescriptionInput.getText().toString().trim();
            String updatedPriority = spinnerPriority.getSelectedItem().toString();
            String updatedCategory = spinnerCategory.getSelectedItem().toString();
            int updatedProgress = taskProgressSeekBar.getProgress();
            String updatedDeadline = tvDeadline.getText().toString();
            String updatedStatus = getSelectedStatus();

            // Validate required fields
            if (updatedTitle.isEmpty()) {
                showToast("Task title cannot be empty");
                return;
            }

            // Update the task object
            task.setTitle(updatedTitle);
            task.setDescription(updatedDescription);
            task.setPriority(updatedPriority);
            task.setCategory(updatedCategory);
            task.setTaskProgress(updatedProgress);
            task.setDeadline(updatedDeadline);
            task.setStatus(updatedStatus);

            // Save the task to Firebase
            taskRef.setValue(task).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Log.d(TAG, "Task saved successfully");
                    showToast("Task saved successfully");
                    navigateToHomePage();
                } else {
                    Log.e(TAG, "Failed to save task", task.getException());
                    showToast("Failed to save task. Please try again.");
                }
            });
        });

        // Delete Button Click Listener
        deleteButton.setOnClickListener(v -> {
            Log.d(TAG, "Delete button clicked");

            // Confirm before deleting
            new AlertDialog.Builder(this)
                    .setTitle("Delete Task")
                    .setMessage("Are you sure you want to delete this task?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        taskRef.removeValue().addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Log.d(TAG, "Task deleted successfully");
                                showToast("Task deleted successfully");
                                navigateToHomePage();
                            } else {
                                Log.e(TAG, "Failed to delete task", task.getException());
                                showToast("Failed to delete task. Please try again.");
                            }
                        });
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        // Progress Bar Listener
        taskProgressSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                taskProgressPercentage.setText(progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Deadline Click Listener
        tvDeadline.setOnClickListener(v -> showDatePickerDialog());
    }

    private void showDatePickerDialog() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    selectedDateTime.set(Calendar.YEAR, year);
                    selectedDateTime.set(Calendar.MONTH, month);
                    selectedDateTime.set(Calendar.DAY_OF_MONTH, dayOfMonth);

                    SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                    String formattedDate = sdf.format(selectedDateTime.getTime());
                    tvDeadline.setText(formattedDate);
                },
                selectedDateTime.get(Calendar.YEAR),
                selectedDateTime.get(Calendar.MONTH),
                selectedDateTime.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private String getSelectedStatus() {
        int selectedId = radioGroupStatus.getCheckedRadioButtonId();
        if (selectedId == radioNotStarted.getId()) {
            return "Not Started";
        } else if (selectedId == radioInProgress.getId()) {
            return "In Progress";
        } else if (selectedId == radioCompleted.getId()) {
            return "Completed";
        }
        return "Not Started";
    }

    private void navigateToHomePage() {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void showErrorAndFinish(String message) {
        showToast(message);
        finish();
    }
}