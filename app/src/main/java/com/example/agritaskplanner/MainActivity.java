package com.example.agritaskplanner;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // --- UI Components ---
    private EditText editTextTaskName;
    private Spinner spinnerPriority;
    private TextView textViewScheduledDate;
    private Button buttonPickDate;
    private Button buttonAddTask;
    private ListView listViewTasks;

    // --- App State and Persistence ---
    private DatabaseHelper dbHelper; // New: Reference to the SQLite Helper
    private List<AgriTask> taskList; // Now holds data loaded from DB
    private ArrayAdapter<AgriTask> taskAdapter;
    private String selectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Database Helper
        dbHelper = new DatabaseHelper(this);

        // 1. Initialize UI components
        editTextTaskName = findViewById(R.id.edit_text_task_name);
        spinnerPriority = findViewById(R.id.spinner_priority);
        textViewScheduledDate = findViewById(R.id.text_view_scheduled_date);
        buttonPickDate = findViewById(R.id.button_pick_date);
        buttonAddTask = findViewById(R.id.button_add_task);
        listViewTasks = findViewById(R.id.list_view_tasks);

        // 2. Load Tasks from SQLite and setup Adapter
        loadTasksFromDatabase();
        taskAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, taskList);
        listViewTasks.setAdapter(taskAdapter);

        // 3. Setup Priority Spinner (Same as before)
        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(this,
                R.array.priority_options, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(priorityAdapter);

        // 4. Setup Listeners
        buttonAddTask.setOnClickListener(v -> addTask());
        buttonPickDate.setOnClickListener(v -> showDatePicker());

        // Enhanced interactivity for the list
        listViewTasks.setOnItemClickListener((parent, view, position, id) -> showTaskDetails(taskList.get(position)));

        // Set initial date display to today's date
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);
        selectedDate = String.format(Locale.getDefault(), "%d-%02d-%02d", year, month + 1, day);
        textViewScheduledDate.setText("Scheduled Date: " + selectedDate);
    }

    // --- Persistence Methods ---

    /**
     * Loads the tasks from the SQLite database and updates the taskList.
     */
    private void loadTasksFromDatabase() {
        if (dbHelper != null) {
            // Fetch all tasks from the DatabaseHelper
            taskList = dbHelper.getAllTasks();
        } else {
            taskList = new ArrayList<>();
        }
    }

    /**
     * Updates the ListView display by reloading the current data from the database.
     */
    private void refreshTaskList() {
        loadTasksFromDatabase();
        taskAdapter.clear();
        taskAdapter.addAll(taskList);
        taskAdapter.notifyDataSetChanged();
    }

    // --- Date Picker Logic (Unchanged) ---

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, y, m, d) -> {
                    selectedDate = String.format(Locale.getDefault(), "%d-%02d-%02d", y, m + 1, d);
                    textViewScheduledDate.setText("Scheduled Date: " + selectedDate);
                }, year, month, day);
        datePickerDialog.show();
    }

    // --- App Logic Methods ---

    /**
     * Handles adding a new task (now saved to DB).
     */
    private void addTask() {
        String name = editTextTaskName.getText().toString().trim();
        String priority = spinnerPriority.getSelectedItem().toString();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(selectedDate)) {
            Toast.makeText(this, "Please enter a task name and select a scheduled date.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1. Create task object
        AgriTask newTask = new AgriTask(name, priority, selectedDate);

        // 2. Save to SQLite database
        long newId = dbHelper.createTask(newTask);

        if (newId > 0) {
            Toast.makeText(this, "Activity Scheduled: " + name, Toast.LENGTH_SHORT).show();
            editTextTaskName.setText(""); // Clear input
            refreshTaskList(); // Refresh the list view from the database
        } else {
            Toast.makeText(this, "Error saving task.", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Shows a dialog for the selected task with options (now deletes from DB).
     */
    private void showTaskDetails(final AgriTask task) {
        new AlertDialog.Builder(this)
                .setTitle("Activity Details")
                .setMessage("Task: " + task.getName() +
                        "\nPriority: " + task.getPriority() +
                        "\nScheduled: " + task.getScheduleDate())
                .setPositiveButton("Mark Complete", (dialog, which) -> {
                    // Delete the task from SQLite
                    dbHelper.deleteTask(task);
                    refreshTaskList();
                    Toast.makeText(MainActivity.this, task.getName() + " marked as complete!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Delete", (dialog, which) -> {
                    // Delete the task from SQLite
                    dbHelper.deleteTask(task);
                    refreshTaskList();
                    Toast.makeText(MainActivity.this, task.getName() + " deleted.", Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton("Close", null)
                .show();
    }
}