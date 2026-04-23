package com.example.courseworkexpensetracker;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.IOException;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private TextInputEditText etProjectId, etProjectName, etProjectDescription, etStartDate, etEndDate, etProjectManager, etProjectBudget;
    private AutoCompleteTextView actvProjectStatus, actvPriorityLevel;
    private TextInputEditText etSpecialRequirements, etClientDepartment, etProjectLocation, etContactEmail;
    private Button btnSelectStartDate, btnSelectEndDate, btnSubmit;
    private ImageButton btnGetLocation;
    private TextInputLayout tilProjectId, tilProjectName, tilProjectDescription, tilStartDate, tilEndDate, tilProjectManager, tilProjectStatus, tilProjectBudget, tilPriorityLevel, tilContactEmail;
    
    private Calendar startCalendar, endCalendar;
    private static final String[] PROJECT_STATUSES = {"Active", "Completed", "On Hold"};
    private static final String[] PRIORITY_LEVELS = {"Low", "Medium", "High"};
    
    private boolean isEditMode = false;
    private ProjectDatabaseHelper dbHelper;

    // Location components
    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        dbHelper = new ProjectDatabaseHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        initializeViews();
        setupDropdowns();
        setupDatePickerListeners();
        setupSubmitButton();
        setupLocationButton();
        checkEditMode();
    }

    private void initializeViews() {
        etProjectId = findViewById(R.id.etProjectId);
        etProjectName = findViewById(R.id.etProjectName);
        etProjectDescription = findViewById(R.id.etProjectDescription);
        etStartDate = findViewById(R.id.etStartDate);
        etEndDate = findViewById(R.id.etEndDate);
        etProjectManager = findViewById(R.id.etProjectManager);
        actvProjectStatus = findViewById(R.id.actvProjectStatus);
        etProjectBudget = findViewById(R.id.etProjectBudget);
        actvPriorityLevel = findViewById(R.id.actvPriorityLevel);
        etSpecialRequirements = findViewById(R.id.etSpecialRequirements);
        etClientDepartment = findViewById(R.id.etClientDepartment);
        etProjectLocation = findViewById(R.id.etProjectLocation);
        etContactEmail = findViewById(R.id.etContactEmail);
        btnSelectStartDate = findViewById(R.id.btnSelectStartDate);
        btnSelectEndDate = findViewById(R.id.btnSelectEndDate);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnGetLocation = findViewById(R.id.btnGetProjectLocation);

        tilProjectId = (TextInputLayout) etProjectId.getParent().getParent();
        tilProjectName = (TextInputLayout) etProjectName.getParent().getParent();
        tilProjectDescription = (TextInputLayout) etProjectDescription.getParent().getParent();
        tilStartDate = (TextInputLayout) etStartDate.getParent().getParent();
        tilEndDate = (TextInputLayout) etEndDate.getParent().getParent();
        tilProjectManager = (TextInputLayout) etProjectManager.getParent().getParent();
        tilProjectStatus = (TextInputLayout) actvProjectStatus.getParent().getParent();
        tilProjectBudget = (TextInputLayout) etProjectBudget.getParent().getParent();
        tilPriorityLevel = (TextInputLayout) actvPriorityLevel.getParent().getParent();
        tilContactEmail = (TextInputLayout) etContactEmail.getParent().getParent();
                
        startCalendar = Calendar.getInstance();
        endCalendar = Calendar.getInstance();
    }

    private void setupDropdowns() {
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, PROJECT_STATUSES);
        actvProjectStatus.setAdapter(statusAdapter);
        actvProjectStatus.setOnClickListener(v -> actvProjectStatus.showDropDown());

        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, PRIORITY_LEVELS);
        actvPriorityLevel.setAdapter(priorityAdapter);
        actvPriorityLevel.setOnClickListener(v -> actvPriorityLevel.showDropDown());
    }

    private void setupDatePickerListeners() {
        btnSelectStartDate.setOnClickListener(v -> showDatePicker(true));
        btnSelectEndDate.setOnClickListener(v -> showDatePicker(false));
        etStartDate.setOnClickListener(v -> showDatePicker(true));
        etEndDate.setOnClickListener(v -> showDatePicker(false));
    }

    private void showDatePicker(boolean isStartDate) {
        Calendar cal = isStartDate ? startCalendar : endCalendar;
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            Calendar selected = Calendar.getInstance();
            selected.set(year, month, dayOfMonth);
            if (isStartDate) {
                startCalendar.set(year, month, dayOfMonth);
                etStartDate.setText(formatDate(selected));
            } else {
                endCalendar.set(year, month, dayOfMonth);
                etEndDate.setText(formatDate(selected));
            }
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private String formatDate(Calendar c) { return String.format(Locale.US, "%02d/%02d/%04d", c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH) + 1, c.get(Calendar.YEAR)); }

    private void setupLocationButton() {
        btnGetLocation.setOnClickListener(v -> {
            if (checkLocationPermission()) {
                getLastLocation();
            } else {
                requestLocationPermission();
            }
        });
    }

    private boolean checkLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestLocationPermission() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLastLocation();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void getLastLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) return;
        
        Toast.makeText(this, "Detecting city...", Toast.LENGTH_SHORT).show();
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                setCityFromLocation(location);
            } else {
                Toast.makeText(this, "Could not detect location. Is GPS on?", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setCityFromLocation(Location location) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
            if (addresses != null && !addresses.isEmpty()) {
                String city = addresses.get(0).getLocality();
                if (city != null) {
                    etProjectLocation.setText(city);
                    Toast.makeText(this, "Location updated to " + city, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "City name not found", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (IOException e) {
            Toast.makeText(this, "Service unavailable", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupSubmitButton() {
        btnSubmit.setOnClickListener(v -> {
            if (validateForm()) {
                Project p = createProjectFromFields();
                if (isEditMode) {
                    dbHelper.updateProject(p);
                    Toast.makeText(this, "Project updated", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Intent intent = new Intent(this, ConfirmationActivity.class);
                    intent.putExtra("project_data", p);
                    startActivity(intent);
                }
            }
        });
    }

    private boolean validateForm() {
        boolean valid = true;
        clearErrors();
        if (TextUtils.isEmpty(etProjectId.getText())) { tilProjectId.setError("Required"); valid = false; }
        if (TextUtils.isEmpty(etProjectName.getText())) { tilProjectName.setError("Required"); valid = false; }
        if (TextUtils.isEmpty(etStartDate.getText())) { tilStartDate.setError("Required"); valid = false; }
        if (TextUtils.isEmpty(etEndDate.getText())) { tilEndDate.setError("Required"); valid = false; }
        else if (endCalendar.before(startCalendar)) { tilEndDate.setError("End date must be after start date"); valid = false; }
        if (TextUtils.isEmpty(etProjectBudget.getText())) { tilProjectBudget.setError("Required"); valid = false; }
        return valid;
    }

    private void clearErrors() {
        tilProjectId.setError(null); tilProjectName.setError(null); tilStartDate.setError(null); tilEndDate.setError(null); tilProjectBudget.setError(null);
    }

    private Project createProjectFromFields() {
        Project p = new Project();
        p.setProjectId(etProjectId.getText().toString());
        p.setProjectName(etProjectName.getText().toString());
        p.setProjectDescription(etProjectDescription.getText().toString());
        p.setStartDate(etStartDate.getText().toString());
        p.setEndDate(etEndDate.getText().toString());
        p.setProjectManager(etProjectManager.getText().toString());
        p.setProjectStatus(actvProjectStatus.getText().toString());
        p.setProjectBudget(Double.parseDouble(etProjectBudget.getText().toString()));
        p.setPriorityLevel("High".equals(actvPriorityLevel.getText().toString()) ? 3 : "Medium".equals(actvPriorityLevel.getText().toString()) ? 2 : 1);
        p.setSpecialRequirements(etSpecialRequirements.getText().toString());
        p.setClientDepartmentInfo(etClientDepartment.getText().toString());
        p.setProjectLocation(etProjectLocation.getText().toString());
        p.setContactEmail(etContactEmail.getText().toString());
        return p;
    }

    private void checkEditMode() {
        if (getIntent().hasExtra("edit_project")) {
            isEditMode = true;
            Project p = (Project) getIntent().getSerializableExtra("edit_project");
            if (p != null) populateFields(p);
            btnSubmit.setText("Update Project");
            etProjectId.setEnabled(false);
        } else if (getIntent().hasExtra("edit_project_id")) {
            isEditMode = true;
            String id = getIntent().getStringExtra("edit_project_id");
            Project p = dbHelper.getProjectById(id);
            if (p != null) populateFields(p);
            btnSubmit.setText("Update Project");
            etProjectId.setEnabled(false);
        }
    }

    private void populateFields(Project p) {
        etProjectId.setText(p.getProjectId());
        etProjectName.setText(p.getProjectName());
        etProjectDescription.setText(p.getProjectDescription());
        etStartDate.setText(p.getStartDate());
        etEndDate.setText(p.getEndDate());
        etProjectManager.setText(p.getProjectManager());
        actvProjectStatus.setText(p.getProjectStatus(), false);
        etProjectBudget.setText(String.valueOf(p.getProjectBudget()));
        actvPriorityLevel.setText(p.getPriorityLevelDisplay(), false);
        etSpecialRequirements.setText(p.getSpecialRequirements());
        etClientDepartment.setText(p.getClientDepartmentInfo());
        etProjectLocation.setText(p.getProjectLocation());
        etContactEmail.setText(p.getContactEmail());
    }
}