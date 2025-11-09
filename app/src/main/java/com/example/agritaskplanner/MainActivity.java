package com.example.agritaskplanner;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // --- Data Model Class ---
    private class AgriTask {
        String name;
        String priority;
        int estimatedMinutes;

        public AgriTask(String name, String priority, int estimatedMinutes) {
            this.name = name;
            this.priority = priority;
            this.estimatedMinutes = estimatedMinutes;
        }

        @Override
        public String toString() {
            // Used for ArrayAdapter display in the ListView
            return name + " - Est: " + estimatedMinutes + " min (" + priority + ")";
        }
    }

    // --- UI Components ---
    private EditText editTextTaskName;
    private EditText editTextTime;
    private Spinner spinnerPriority;
    private Button buttonAddTask;
    private ListView listViewTasks;
    private TextView textViewTimer;
    private TextView textViewCurrentTask;
    private Button buttonStartPause;
    private Button buttonFinish;

    // --- App State and Logic Variables ---
    private ArrayList<AgriTask> taskList;
    private ArrayAdapter<AgriTask> taskAdapter;
    private AgriTask selectedTask = null;
    private CountDownTimer focusTimer;

    private long timeRemainingInMillis = 0;
    private boolean isTimerRunning = false;
    private long TIMER_STEP = 1000; // 1 second

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Initialize UI components
        editTextTaskName = findViewById(R.id.edit_text_task_name);
        editTextTime = findViewById(R.id.edit_text_time);
        spinnerPriority = findViewById(R.id.spinner_priority);
        buttonAddTask = findViewById(R.id.button_add_task);
        listViewTasks = findViewById(R.id.list_view_tasks);
        textViewTimer = findViewById(R.id.text_view_timer);
        textViewCurrentTask = findViewById(R.id.text_view_current_task);
        buttonStartPause = findViewById(R.id.button_start_pause);
        buttonFinish = findViewById(R.id.button_finish);

        // 2. Initialize Task List and Adapter
        taskList = new ArrayList<>();
        // Simple adapter to display the tasks
        taskAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, taskList);
        listViewTasks.setAdapter(taskAdapter);

        // 3. Setup Priority Spinner
        // NOTE: You must define 'priority_options' in res/values/strings.xml for this to work.
        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(this,
                R.array.priority_options, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(priorityAdapter);

        /* Required strings.xml entry:
        <string-array name="priority_options">
           <item>Critical (Pest/Watering)</item>
           <item>Routine (Fertilizing/Weeding)</item>
           <item>Planning (Research/Ordering)</item>
        </string-array>
        */

        // 4. Setup Listeners
        buttonAddTask.setOnClickListener(v -> addTask());
        buttonStartPause.setOnClickListener(v -> startPauseTimer());
        buttonFinish.setOnClickListener(v -> finishAndLogTask());
        listViewTasks.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                selectTaskForTimer(taskList.get(position));
            }
        });

        // Initial state update
        updateTimerDisplay();
    }

    // --- App Logic Methods ---

    /**
     * Handles adding a new task to the list.
     */
    private void addTask() {
        String name = editTextTaskName.getText().toString().trim();
        String priority = spinnerPriority.getSelectedItem().toString();
        String timeStr = editTextTime.getText().toString();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(timeStr)) {
            Toast.makeText(this, "Please enter a task name and estimated time.", Toast.LENGTH_SHORT).show();
            return;
        }

        int minutes = Integer.parseInt(timeStr);
        if (minutes <= 0) {
            Toast.makeText(this, "Time must be greater than zero.", Toast.LENGTH_SHORT).show();
            return;
        }

        AgriTask newTask = new AgriTask(name, priority, minutes);
        taskList.add(newTask);
        taskAdapter.notifyDataSetChanged();
        editTextTaskName.setText(""); // Clear input

        Toast.makeText(this, "Activity added: " + name, Toast.LENGTH_SHORT).show();
    }

    /**
     * Selects a task from the list and prepares the timer.
     */
    private void selectTaskForTimer(AgriTask task) {
        if (isTimerRunning) {
            Toast.makeText(this, "Timer is running. Please pause or finish first.", Toast.LENGTH_SHORT).show();
            return;
        }

        selectedTask = task;
        // Convert estimated minutes to milliseconds
        timeRemainingInMillis = (long) task.estimatedMinutes * 60 * 1000;

        // Reset and update UI
        if (focusTimer != null) {
            focusTimer.cancel();
        }
        isTimerRunning = false;
        textViewCurrentTask.setText("Focusing on: " + task.name);
        buttonStartPause.setText("START");
        buttonStartPause.setEnabled(true);
        buttonFinish.setEnabled(false);
        updateTimerDisplay();
    }

    /**
     * Starts or pauses the focus timer.
     */
    private void startPauseTimer() {
        if (selectedTask == null) {
            Toast.makeText(this, "Select an activity from the list first!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isTimerRunning) {
            pauseTimer();
        } else {
            startTimer();
        }
    }

    private void startTimer() {
        // Create a new timer with the current remaining time
        focusTimer = new CountDownTimer(timeRemainingInMillis, TIMER_STEP) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeRemainingInMillis = millisUntilFinished;
                updateTimerDisplay();
            }

            @Override
            public void onFinish() {
                isTimerRunning = false;
                textViewTimer.setText("00:00");
                buttonStartPause.setText("START");
                buttonStartPause.setEnabled(false);
                buttonFinish.setEnabled(true);
                Toast.makeText(MainActivity.this, "Time block complete!", Toast.LENGTH_LONG).show();
                // We'll treat completion as automatic log, or user can hit Finish
            }
        }.start();

        isTimerRunning = true;
        buttonStartPause.setText("PAUSE");
        buttonFinish.setEnabled(false);
    }

    private void pauseTimer() {
        if (focusTimer != null) {
            focusTimer.cancel();
        }
        isTimerRunning = false;
        buttonStartPause.setText("RESUME");
        buttonFinish.setEnabled(true);
    }

    /**
     * Updates the time TextView with remaining minutes and seconds.
     */
    private void updateTimerDisplay() {
        long minutes = (timeRemainingInMillis / 1000) / 60;
        long seconds = (timeRemainingInMillis / 1000) % 60;

        String timeLeftFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        textViewTimer.setText(timeLeftFormatted);
    }

    /**
     * Logs the session (simplified to an AlertDialog, replacing Firestore history).
     */
    private void finishAndLogTask() {
        if (selectedTask == null) return;

        long durationMs = (long) selectedTask.estimatedMinutes * 60 * 1000 - timeRemainingInMillis;
        long durationMin = durationMs / 60000;

        // Simulate logging the task to a history collection
        new AlertDialog.Builder(this)
                .setTitle("Session Logged!")
                .setMessage("Task: " + selectedTask.name +
                        "\nLogged Time: " + durationMin + " minutes.")
                .setPositiveButton("OK", (dialog, which) -> {
                    // Remove task from the list and reset timer state
                    taskList.remove(selectedTask);
                    taskAdapter.notifyDataSetChanged();
                    selectedTask = null;
                    timeRemainingInMillis = 0;
                    textViewCurrentTask.setText("Select an activity to begin.");
                    buttonFinish.setEnabled(false);
                    buttonStartPause.setEnabled(false);
                    updateTimerDisplay();

                })
                .show();
    }
}