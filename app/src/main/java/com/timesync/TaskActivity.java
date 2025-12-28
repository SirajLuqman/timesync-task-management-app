package com.timesync;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class TaskActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task);

        // Add your logic here
        // For example, show a Toast or load a list of tasks
        Toast.makeText(this, "Welcome to Task Activity", Toast.LENGTH_SHORT).show();
    }
}
