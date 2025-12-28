package com.timesync;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class AddTaskActivity extends AppCompatActivity {

    private EditText taskTitleInput, taskDescriptionInput;
    private Spinner spinnerPriority, spinnerCategory;
    private SeekBar taskProgressSeekBar;
    private TextView taskProgressPercentage, tvDeadline;
    private RadioGroup radioGroupStatus;
    private RadioButton radioNotStarted, radioInProgress, radioCompleted;
    private Button saveButton, btnCancel;

    private String userId;
    private String taskId;

    private String selectedDate = "";
    private String selectedTime = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        // Initialize Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Enable back arrow
            getSupportActionBar().setTitle("Add Task"); // Set toolbar title
        }

        // Handle back arrow click
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Initialize Views
        taskTitleInput = findViewById(R.id.taskTitleInput);
        taskDescriptionInput = findViewById(R.id.taskDescriptionInput);
        spinnerPriority = findViewById(R.id.spinner_priority);
        spinnerCategory = findViewById(R.id.spinner_category);
        taskProgressSeekBar = findViewById(R.id.taskProgressSeekBar);
        taskProgressPercentage = findViewById(R.id.taskProgressPercentage);
        tvDeadline = findViewById(R.id.tv_deadline);
        radioGroupStatus = findViewById(R.id.radio_group_status);
        radioNotStarted = findViewById(R.id.radio_not_started);
        radioInProgress = findViewById(R.id.radio_in_progress);
        radioCompleted = findViewById(R.id.radio_completed);
        saveButton = findViewById(R.id.saveButton);
        btnCancel = findViewById(R.id.btnCancel);

        // Cancel button click
        btnCancel.setOnClickListener(v -> {
            Intent intent = new Intent(AddTaskActivity.this, HomeActivity.class);
            startActivity(intent);
            finish(); // Finish the current activity to prevent the user from going back to it
        });

        // Get current user
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            userId = user.getUid();
        } else {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Spinner Adapters
        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(
                this, R.array.priority_options, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(priorityAdapter);

        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(
                this, R.array.category_options, android.R.layout.simple_spinner_item);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        // SeekBar Progress
        taskProgressSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                taskProgressPercentage.setText(progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        // Set deadline click to show Date & Time Picker
        tvDeadline.setOnClickListener(v -> showDateTimePicker());

        // Save button click
        saveButton.setOnClickListener(v -> saveTask());
    }

    private void showDateTimePicker() {
        final Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year);

                    // After date is picked, show time picker
                    TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                            (timeView, hourOfDay, minute) -> {
                                selectedTime = String.format("%02d:%02d", hourOfDay, minute);
                                tvDeadline.setText(selectedDate + " " + selectedTime);
                            },
                            calendar.get(Calendar.HOUR_OF_DAY),
                            calendar.get(Calendar.MINUTE),
                            true);
                    timePickerDialog.show();

                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void saveTask() {
        String title = taskTitleInput.getText().toString().trim();
        String description = taskDescriptionInput.getText().toString().trim();
        String priority = spinnerPriority.getSelectedItem().toString();
        String category = spinnerCategory.getSelectedItem().toString();
        int progress = taskProgressSeekBar.getProgress();
        String status = getSelectedStatus();
        String deadline = tvDeadline.getText().toString();

        if (title.isEmpty() || description.isEmpty() || status.isEmpty() || deadline.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Convert deadline to timestamp
        long deadlineTimestamp = convertDeadlineToTimestamp(deadline);
        if (deadlineTimestamp == -1) {
            Toast.makeText(this, "Invalid deadline format", Toast.LENGTH_SHORT).show();
            return;
        }

        taskId = generateTaskId();

        Task newTask = new Task(userId, taskId, title, category, description, deadline, deadlineTimestamp, priority, status, false, progress);

        // Save to Firebase Realtime Database
        FirebaseDatabase.getInstance().getReference()
                .child("tasks")
                .child(userId)
                .child(taskId)
                .setValue(newTask)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Task saved to Firebase!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to save task: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private long convertDeadlineToTimestamp(String deadline) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        try {
            Date date = sdf.parse(deadline);
            return date.getTime();
        } catch (ParseException e) {
            e.printStackTrace();
            return -1;
        }
    }

    private String generateTaskId() {
        return "task_" + System.currentTimeMillis();
    }

    private String getSelectedStatus() {
        int selectedStatusId = radioGroupStatus.getCheckedRadioButtonId();
        if (selectedStatusId == radioNotStarted.getId()) {
            return "Not Started";
        } else if (selectedStatusId == radioInProgress.getId()) {
            return "In Progress";
        } else if (selectedStatusId == radioCompleted.getId()) {
            return "Completed";
        }
        return "";
    }
}