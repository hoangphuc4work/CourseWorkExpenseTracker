package com.example.courseworkexpensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.FirebaseApp;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ProjectListActivity displays all saved projects and handles Global Cloud Sync (Push/Pull All).
 */
public class ProjectListActivity extends AppCompatActivity {
    private static final String TAG = "FirebaseGlobalSync";
    private RecyclerView recyclerView;
    private ProjectAdapter adapter;
    private ProjectDatabaseHelper dbHelper;
    private ExpenseDatabaseHelper expenseDbHelper;
    private SearchView searchView;
    private MaterialCardView cardFilterActive;
    private TextView tvFilterStatus;
    private FloatingActionButton fabAddProject;

    private FirebaseFirestore mFirestore;

    // Filter state
    private String filterStatus = "";
    private String filterManager = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_list);

        dbHelper = new ProjectDatabaseHelper(this);
        expenseDbHelper = new ExpenseDatabaseHelper(this);
        
        initializeFirebase();
        initializeViews();
        setupSearchView();
        loadProjects();
    }

    private void initializeFirebase() {
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this);
            }
            mFirestore = FirebaseFirestore.getInstance();
            FirebaseFirestoreSettings settings = new FirebaseFirestoreSettings.Builder()
                    .setPersistenceEnabled(true)
                    .build();
            mFirestore.setFirestoreSettings(settings);
        } catch (Exception e) {
            Log.e(TAG, "Firebase initialization error", e);
        }
    }

    private void initializeViews() {
        recyclerView = findViewById(R.id.recyclerViewProjects);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        searchView = findViewById(R.id.searchViewProjects);
        cardFilterActive = findViewById(R.id.cardFilterActive);
        tvFilterStatus = findViewById(R.id.tvFilterStatus);
        fabAddProject = findViewById(R.id.fabAddProject);
        
        findViewById(R.id.btnFilter).setOnClickListener(v -> showFilterDialog());
        
        fabAddProject.setOnClickListener(v -> {
            Intent intent = new Intent(ProjectListActivity.this, MainActivity.class);
            startActivity(intent);
        });

        // Pull All Button
        findViewById(R.id.btnPullAll).setOnClickListener(v -> pullAllFromCloud());

        // Push All Button
        findViewById(R.id.btnPushAll).setOnClickListener(v -> pushAllToCloud());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProjects();
    }

    private void loadProjects() {
        List<Project> projects = dbHelper.getAllProjects();
        updateAdapter(projects);
        updateFilterBanner("", projects.size());
    }

    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String query) { performSearch(query); return true; }
            @Override public boolean onQueryTextChange(String newText) { performSearch(newText); return true; }
        });
    }

    private void performSearch(String query) {
        List<Project> results = dbHelper.searchProjects(query, filterStatus, filterManager);
        updateAdapter(results);
        updateFilterBanner(query, results.size());
    }

    private void updateAdapter(List<Project> projects) {
        adapter = new ProjectAdapter(projects, new ProjectAdapter.OnProjectClickListener() {
            @Override public void onEditClick(Project project) {
                Intent intent = new Intent(ProjectListActivity.this, MainActivity.class);
                intent.putExtra("edit_project", project);
                startActivity(intent);
            }
            @Override public void onDeleteClick(String projectId) {
                dbHelper.deleteProject(projectId);
                Toast.makeText(ProjectListActivity.this, "Project deleted", Toast.LENGTH_SHORT).show();
                loadProjects();
            }
        });
        
        adapter.setOnProjectItemClickListener(project -> {
            Intent intent = new Intent(ProjectListActivity.this, ConfirmationActivity.class);
            intent.putExtra("project_data", project);
            startActivity(intent);
        });
        
        recyclerView.setAdapter(adapter);
    }

    /**
     * GLOBAL PULL: Downloads all projects and all expenses from Firestore.
     * Only adds items that don't exist locally to avoid duplicates.
     */
    private void pullAllFromCloud() {
        if (mFirestore == null) return;
        Toast.makeText(this, "Restoring data from cloud...", Toast.LENGTH_SHORT).show();

        // Use AtomicInteger to track new items found inside the lambda
        final AtomicInteger newProjectsCount = new AtomicInteger(0);
        final AtomicInteger newExpensesCount = new AtomicInteger(0);

        // Get local IDs to prevent duplicates
        Set<String> localProjectIds = new HashSet<>();
        for (Project p : dbHelper.getAllProjects()) localProjectIds.add(p.getProjectId());

        mFirestore.collection("projects").get().addOnSuccessListener(projectSnaps -> {
            for (DocumentSnapshot doc : projectSnaps) {
                String id = doc.getString("projectId");
                if (!localProjectIds.contains(id)) {
                    dbHelper.insertProject(docToProject(doc));
                    newProjectsCount.incrementAndGet();
                }
            }

            mFirestore.collection("expenses").get().addOnSuccessListener(expenseSnaps -> {
                // Get all local expenses across all projects
                Set<String> localExpenseKeys = new HashSet<>();
                List<Project> allProjects = dbHelper.getAllProjects();
                for (Project p : allProjects) {
                    List<Expense> exps = expenseDbHelper.getExpensesByProject(p.getProjectId());
                    for (Expense e : exps) localExpenseKeys.add(p.getProjectId() + "_" + e.getExpenseId());
                }

                for (DocumentSnapshot doc : expenseSnaps) {
                    String pid = doc.getString("projectId");
                    String eid = doc.getString("expenseId");
                    if (!localExpenseKeys.contains(pid + "_" + eid)) {
                        expenseDbHelper.insertExpense(docToExpense(doc));
                        newExpensesCount.incrementAndGet();
                    }
                }

                loadProjects();
                
                int finalProjects = newProjectsCount.get();
                int finalExpenses = newExpensesCount.get();

                if (finalProjects == 0 && finalExpenses == 0) {
                    Toast.makeText(ProjectListActivity.this, "Everything is already up to date.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ProjectListActivity.this, "Restored " + finalProjects + " projects and " + finalExpenses + " expenses.", Toast.LENGTH_LONG).show();
                }
            });
        }).addOnFailureListener(e -> Toast.makeText(this, "Pull failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    /**
     * GLOBAL PUSH: Makes Firestore match your local phone database exactly.
     * 1. Deletes cloud records that were deleted locally.
     * 2. Adds/Updates cloud records with local data.
     */
    private void pushAllToCloud() {
        if (mFirestore == null) return;
        Toast.makeText(this, "Syncing local state to cloud...", Toast.LENGTH_SHORT).show();

        List<Project> localProjects = dbHelper.getAllProjects();
        Set<String> localProjectIds = new HashSet<>();
        Set<String> localExpenseKeys = new HashSet<>();

        for (Project p : localProjects) {
            localProjectIds.add(p.getProjectId());
            List<Expense> exps = expenseDbHelper.getExpensesByProject(p.getProjectId());
            for (Expense e : exps) localExpenseKeys.add(p.getProjectId() + "_" + e.getExpenseId());
        }

        // We first need to check what's in the cloud to find what needs deleting
        mFirestore.collection("projects").get().addOnSuccessListener(cloudProjectSnaps -> {
            WriteBatch batch = mFirestore.batch();

            // 1. Mark for deletion any project in cloud that's not local
            for (DocumentSnapshot doc : cloudProjectSnaps) {
                if (!localProjectIds.contains(doc.getId())) {
                    batch.delete(doc.getReference());
                }
            }

            mFirestore.collection("expenses").get().addOnSuccessListener(cloudExpenseSnaps -> {
                // 2. Mark for deletion any expense in cloud that's not local
                for (DocumentSnapshot doc : cloudExpenseSnaps) {
                    if (!localExpenseKeys.contains(doc.getId())) {
                        batch.delete(doc.getReference());
                    }
                }

                // 3. Add/Update all local data
                for (Project p : localProjects) {
                    batch.set(mFirestore.collection("projects").document(p.getProjectId()), projectToMap(p));
                    List<Expense> exps = expenseDbHelper.getExpensesByProject(p.getProjectId());
                    for (Expense e : exps) {
                        batch.set(mFirestore.collection("expenses").document(p.getProjectId() + "_" + e.getExpenseId()), expenseToMap(e));
                    }
                }

                // 4. Final Commit
                batch.commit()
                    .addOnSuccessListener(v -> Toast.makeText(this, "Successfully pushed!", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(this, "Push failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
            });
        });
    }

    // --- Helpers for Data Conversion ---

    private Project docToProject(DocumentSnapshot doc) {
        Project p = new Project();
        p.setProjectId(doc.getString("projectId"));
        p.setProjectName(doc.getString("projectName"));
        p.setProjectDescription(doc.getString("description"));
        p.setStartDate(doc.getString("startDate"));
        p.setEndDate(doc.getString("endDate"));
        p.setProjectManager(doc.getString("projectManager"));
        p.setProjectStatus(doc.getString("projectStatus"));
        p.setProjectBudget(doc.getDouble("projectBudget") != null ? doc.getDouble("projectBudget") : 0.0);
        p.setProjectLocation(doc.getString("projectLocation"));
        p.setContactEmail(doc.getString("contactEmail"));
        return p;
    }

    private Expense docToExpense(DocumentSnapshot doc) {
        Expense e = new Expense();
        e.setExpenseId(doc.getString("expenseId"));
        e.setProjectId(doc.getString("projectId"));
        e.setDate(doc.getString("date"));
        e.setAmount(doc.getDouble("amount") != null ? doc.getDouble("amount") : 0.0);
        e.setCurrency(doc.getString("currency"));
        e.setExpenseType(doc.getString("expenseType"));
        e.setPaymentMethod(doc.getString("paymentMethod"));
        e.setClaimant(doc.getString("claimant"));
        e.setPaymentStatus(doc.getString("paymentStatus"));
        e.setDescription(doc.getString("description"));
        e.setLocation(doc.getString("location"));
        return e;
    }

    private Map<String, Object> projectToMap(Project p) {
        Map<String, Object> map = new HashMap<>();
        map.put("projectId", p.getProjectId());
        map.put("projectName", p.getProjectName());
        map.put("description", p.getProjectDescription());
        map.put("startDate", p.getStartDate());
        map.put("endDate", p.getEndDate());
        map.put("projectManager", p.getProjectManager());
        map.put("projectStatus", p.getProjectStatus());
        map.put("projectBudget", p.getProjectBudget());
        map.put("projectLocation", p.getProjectLocation());
        map.put("contactEmail", p.getContactEmail());
        map.put("lastSynced", Timestamp.now());
        return map;
    }

    private Map<String, Object> expenseToMap(Expense e) {
        Map<String, Object> map = new HashMap<>();
        map.put("expenseId", e.getExpenseId());
        map.put("projectId", e.getProjectId());
        map.put("date", e.getDate());
        map.put("amount", e.getAmount());
        map.put("currency", e.getCurrency());
        map.put("expenseType", e.getExpenseType());
        map.put("paymentMethod", e.getPaymentMethod());
        map.put("claimant", e.getClaimant());
        map.put("paymentStatus", e.getPaymentStatus());
        map.put("description", e.getDescription());
        map.put("location", e.getLocation());
        return map;
    }

    private void updateFilterBanner(String query, int count) {
        boolean hasFilters = !TextUtils.isEmpty(query) || !TextUtils.isEmpty(filterStatus) || !TextUtils.isEmpty(filterManager);
        cardFilterActive.setVisibility(hasFilters ? View.VISIBLE : View.GONE);
        if (hasFilters) {
            String filterDesc = "Showing " + count + " projects";
            if (!TextUtils.isEmpty(query)) filterDesc += " matching '" + query + "'";
            if (!TextUtils.isEmpty(filterStatus)) filterDesc += " | Status: " + filterStatus;
            if (!TextUtils.isEmpty(filterManager)) filterDesc += " | Manager: " + filterManager;
            tvFilterStatus.setText(filterDesc);
        }
    }

    private void showFilterDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_filter, null);
        AutoCompleteTextView actvStatus = dialogView.findViewById(R.id.actvFilterStatus);
        TextInputEditText etManager = dialogView.findViewById(R.id.etFilterManager);
        String[] statuses = {"Active", "Completed", "On Hold", "All"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, statuses);
        actvStatus.setAdapter(statusAdapter);
        actvStatus.setText(filterStatus.isEmpty() ? "All" : filterStatus, false);
        etManager.setText(filterManager);
        new AlertDialog.Builder(this).setTitle("Filter Projects").setView(dialogView).setPositiveButton("Apply", (dialog, which) -> {
            String selectedStatus = actvStatus.getText().toString();
            filterStatus = selectedStatus.equals("All") ? "" : selectedStatus;
            filterManager = etManager.getText().toString().trim();
            performSearch(searchView.getQuery().toString());
        }).setNegativeButton("Clear All", (dialog, which) -> {
            filterStatus = ""; filterManager = ""; searchView.setQuery("", false); loadProjects();
        }).setNeutralButton("Cancel", null).show();
    }
}