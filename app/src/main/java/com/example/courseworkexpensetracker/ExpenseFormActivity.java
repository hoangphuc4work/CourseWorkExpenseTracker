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

import java.io.IOException;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ExpenseFormActivity extends AppCompatActivity {
    // UI Components - Text Fields
    private TextInputEditText etId, etDate, etAmount, etClaimant, etDesc, etLocation;
    // UI Components - Dropdowns
    private AutoCompleteTextView actvCurrency, actvType, actvPayment, actvStatus;
    // UI Components - Buttons
    private Button btnSelectDate, btnSave;
    private ImageButton btnGetLocation;

    // Data & State
    private String projectId;
    private boolean isEditMode = false;
    private Expense editExpense;
    private ExpenseDatabaseHelper dbHelper;
    private Calendar cal;

    // Location components
    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1002;

    // Dropdown Options
    private static final String[] CURRENCIES = {"USD", "EUR", "GBP", "JPY", "AUD", "CAD", "INR", "CNY"};
    private static final String[] TYPES = {"Travel", "Equipment", "Materials", "Services", "Software/Licenses", "Labour costs", "Utilities", "Miscellaneous"};
    private static final String[] PAYMENTS = {"Cash", "Credit Card", "Bank Transfer", "Cheque"};
    private static final String[] STATUSES = {"Paid", "Pending", "Reimbursed"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_form);

        dbHelper = new ExpenseDatabaseHelper(this);
        projectId = getIntent().getStringExtra("project_id");
        cal = Calendar.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        initViews();
        setupDropdowns();
        setupDatePicker();
        setupLocationButton();
        checkEditMode();
        setupSaveButton();
    }

    private void initViews() {
        etId = findViewById(R.id.etExpenseId);
        etDate = findViewById(R.id.etExpenseDate);
        etAmount = findViewById(R.id.etAmount);
        etClaimant = findViewById(R.id.etClaimant);
        etDesc = findViewById(R.id.etDescription);
        etLocation = findViewById(R.id.etLocation);
        actvCurrency = findViewById(R.id.actvCurrency);
        actvType = findViewById(R.id.actvType);
        actvPayment = findViewById(R.id.actvPaymentMethod);
        actvStatus = findViewById(R.id.actvStatus);
        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnSave = findViewById(R.id.btnSaveExpense);
        btnGetLocation = findViewById(R.id.btnGetExpenseLocation);
    }

    private void setupDropdowns() {
        setAdapter(actvCurrency, CURRENCIES);
        setAdapter(actvType, TYPES);
        setAdapter(actvPayment, PAYMENTS);
        setAdapter(actvStatus, STATUSES);
    }

    private void setAdapter(AutoCompleteTextView tv, String[] data) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, data);
        tv.setAdapter(adapter);
        tv.setOnClickListener(v -> tv.showDropDown());
    }

    private void setupDatePicker() {
        View.OnClickListener dateListener = v -> showPicker();
        btnSelectDate.setOnClickListener(dateListener);
        etDate.setOnClickListener(dateListener);
    }

    private void showPicker() {
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            cal.set(year, month, dayOfMonth);
            etDate.setText(String.format(Locale.US, "%02d/%02d/%04d", dayOfMonth, month + 1, year));
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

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
                    etLocation.setText(city);
                    Toast.makeText(this, "Location updated to " + city, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "City name not found", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (IOException e) {
            Toast.makeText(this, "Service unavailable", Toast.LENGTH_SHORT).show();
        }
    }

    private void checkEditMode() {
        if (getIntent().hasExtra("edit_expense")) {
            isEditMode = true;
            editExpense = (Expense) getIntent().getSerializableExtra("edit_expense");
            etId.setText(editExpense.getExpenseId());
            etId.setEnabled(false);
            etDate.setText(editExpense.getDate());
            etAmount.setText(String.valueOf(editExpense.getAmount()));
            actvCurrency.setText(editExpense.getCurrency(), false);
            actvType.setText(editExpense.getExpenseType(), false);
            actvPayment.setText(editExpense.getPaymentMethod(), false);
            etClaimant.setText(editExpense.getClaimant());
            actvStatus.setText(editExpense.getPaymentStatus(), false);
            etDesc.setText(editExpense.getDescription());
            etLocation.setText(editExpense.getLocation());
            btnSave.setText("Update Expense");
        }
    }

    private void setupSaveButton() {
        btnSave.setOnClickListener(v -> {
            if (validate()) {
                Expense e = new Expense();
                e.setProjectId(projectId);
                e.setExpenseId(getSafeText(etId));
                e.setDate(getSafeText(etDate));
                e.setAmount(Double.parseDouble(getSafeText(etAmount)));
                e.setCurrency(getSafeDropdownText(actvCurrency));
                e.setExpenseType(getSafeDropdownText(actvType));
                e.setPaymentMethod(getSafeDropdownText(actvPayment));
                e.setClaimant(getSafeText(etClaimant));
                e.setPaymentStatus(getSafeDropdownText(actvStatus));
                e.setDescription(getSafeText(etDesc));
                e.setLocation(getSafeText(etLocation));
                if (isEditMode) {
                    dbHelper.updateExpense(e);
                    Toast.makeText(this, "Expense updated", Toast.LENGTH_SHORT).show();
                } else {
                    dbHelper.insertExpense(e);
                    Toast.makeText(this, "Expense saved", Toast.LENGTH_SHORT).show();
                }
                finish();
            }
        });
    }

    private boolean validate() {
        if (TextUtils.isEmpty(getSafeText(etId))) { toast("ID required"); return false; }
        if (TextUtils.isEmpty(getSafeText(etDate))) { toast("Date required"); return false; }
        if (TextUtils.isEmpty(getSafeText(etAmount))) { toast("Amount required"); return false; }
        return true;
    }

    private String getSafeText(TextInputEditText et) { return et.getText() != null ? et.getText().toString().trim() : ""; }
    private String getSafeDropdownText(AutoCompleteTextView tv) { return tv.getText() != null ? tv.getText().toString().trim() : ""; }
    private void toast(String msg) { Toast.makeText(this, msg, Toast.LENGTH_SHORT).show(); }
}