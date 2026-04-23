package com.example.courseworkexpensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

/**
 * ConfirmationActivity displays the project details for user review or viewing.
 */
public class ConfirmationActivity extends AppCompatActivity {

    private TextView tvConfirmProjectId, tvConfirmProjectName, tvConfirmProjectDescription, tvConfirmStartDate, tvConfirmEndDate, tvConfirmProjectManager, tvConfirmProjectStatus, tvConfirmProjectBudget, tvConfirmPriorityLevel;
    private TextView tvConfirmSpecialRequirements, tvConfirmClientDepartment, tvConfirmProjectLocation, tvConfirmContactEmail;
    private Button btnCancel, btnConfirm;
    
    private Project project;
    private ProjectDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirmation);
        
        dbHelper = new ProjectDatabaseHelper(this);
        initializeViews();
        loadProjectData();
        displayProjectDetails();
        setupButtonListeners();
        setupBackPressedCallback();
    }
    
    private void setupBackPressedCallback() {
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
    }
    
    private void initializeViews() {
        tvConfirmProjectId = findViewById(R.id.tvConfirmProjectId);
        tvConfirmProjectName = findViewById(R.id.tvConfirmProjectName);
        tvConfirmProjectDescription = findViewById(R.id.tvConfirmProjectDescription);
        tvConfirmStartDate = findViewById(R.id.tvConfirmStartDate);
        tvConfirmEndDate = findViewById(R.id.tvConfirmEndDate);
        tvConfirmProjectManager = findViewById(R.id.tvConfirmProjectManager);
        tvConfirmProjectStatus = findViewById(R.id.tvConfirmProjectStatus);
        tvConfirmProjectBudget = findViewById(R.id.tvConfirmProjectBudget);
        tvConfirmPriorityLevel = findViewById(R.id.tvConfirmPriorityLevel);
        tvConfirmSpecialRequirements = findViewById(R.id.tvConfirmSpecialRequirements);
        tvConfirmClientDepartment = findViewById(R.id.tvConfirmClientDepartment);
        tvConfirmProjectLocation = findViewById(R.id.tvConfirmProjectLocation);
        tvConfirmContactEmail = findViewById(R.id.tvConfirmContactEmail);
        
        btnCancel = findViewById(R.id.btnEdit); // Using existing ID
        btnConfirm = findViewById(R.id.btnConfirm);
    }
    
    private void loadProjectData() {
        Intent intent = getIntent();
        if (intent.hasExtra("project_id")) {
            // FIX: Load from DB to avoid TransactionTooLargeException
            String id = intent.getStringExtra("project_id");
            project = dbHelper.getProjectById(id);
            btnConfirm.setVisibility(View.GONE); // Hide save button if just viewing
            btnCancel.setText("Back");
        } else if (intent.hasExtra("project_data")) {
            // New project review
            project = (Project) intent.getSerializableExtra("project_data");
        }

        if (project == null) {
            Toast.makeText(this, "No project data found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
    
    private void displayProjectDetails() {
        if (project == null) return;
        
        tvConfirmProjectId.setText(project.getProjectId());
        tvConfirmProjectName.setText(project.getProjectName());
        tvConfirmProjectDescription.setText(project.getProjectDescription());
        tvConfirmStartDate.setText(project.getStartDate());
        tvConfirmEndDate.setText(project.getEndDate());
        tvConfirmProjectManager.setText(project.getProjectManager());
        tvConfirmProjectStatus.setText(project.getProjectStatus());
        
        String budgetText = String.format(Locale.US, getString(R.string.currency_format), project.getProjectBudget());
        tvConfirmProjectBudget.setText(budgetText);
        
        String priorityText = project.getPriorityLevelDisplay();
        tvConfirmPriorityLevel.setText(priorityText);
        setPriorityColor(priorityText);
        
        String notProvided = getString(R.string.label_not_provided);
        tvConfirmSpecialRequirements.setText(isEmpty(project.getSpecialRequirements()) ? notProvided : project.getSpecialRequirements());
        tvConfirmClientDepartment.setText(isEmpty(project.getClientDepartmentInfo()) ? notProvided : project.getClientDepartmentInfo());
        tvConfirmProjectLocation.setText(isEmpty(project.getProjectLocation()) ? notProvided : project.getProjectLocation());
        tvConfirmContactEmail.setText(isEmpty(project.getContactEmail()) ? notProvided : project.getContactEmail());
    }
    
    private void setPriorityColor(String priority) {
        int color;
        switch (priority) {
            case "High": color = getResources().getColor(R.color.priority_high, getTheme()); break;
            case "Medium": color = getResources().getColor(R.color.priority_medium, getTheme()); break;
            default: color = getResources().getColor(R.color.priority_low, getTheme()); break;
        }
        tvConfirmPriorityLevel.setTextColor(color);
    }
    
    private boolean isEmpty(String str) { return str == null || str.trim().isEmpty(); }
    
    private void setupButtonListeners() {
        btnCancel.setOnClickListener(v -> finish());
        btnConfirm.setOnClickListener(v -> saveProject());
    }
    
    private void saveProject() {
        long result = dbHelper.insertProject(project);
        if (result != -1) {
            Toast.makeText(this, R.string.message_project_saved, Toast.LENGTH_LONG).show();
            Intent i = new Intent(this, ProjectListActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            finish();
        } else {
            Toast.makeText(this, "Failed to save project", Toast.LENGTH_SHORT).show();
        }
    }
}