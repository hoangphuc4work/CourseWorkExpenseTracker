package com.example.courseworkexpensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * ExpenseListActivity displays the list of expenses for a specific project.
 * All cloud synchronization (Push All/Pull All) is handled in ProjectListActivity.
 */
public class ExpenseListActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private ExpenseAdapter adapter;
    private ExpenseDatabaseHelper dbHelper;
    private String projectId;
    private String projectName;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_list);
        
        // Get project details from Intent
        projectId = getIntent().getStringExtra("project_id");
        projectName = getIntent().getStringExtra("project_name");
        
        TextView tvTitle = findViewById(R.id.tvProjectTitle);
        tvTitle.setText("Expenses for: " + (projectName != null ? projectName : "Unknown Project"));
        
        dbHelper = new ExpenseDatabaseHelper(this);
        
        // Initialize RecyclerView
        recyclerView = findViewById(R.id.recyclerViewExpenses);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        // Setup FloatingActionButton to add new expenses
        findViewById(R.id.fabAddExpense).setOnClickListener(v -> {
            Intent i = new Intent(this, ExpenseFormActivity.class);
            i.putExtra("project_id", projectId);
            startActivity(i);
        });
    }

    @Override protected void onResume() {
        super.onResume();
        loadExpenses();
    }

    /**
     * Load expenses from the local SQLite database.
     */
    private void loadExpenses() {
        List<Expense> list = dbHelper.getExpensesByProject(projectId);
        adapter = new ExpenseAdapter(list, new ExpenseAdapter.OnExpenseActionListener() {
            @Override public void onEdit(Expense e) {
                Intent i = new Intent(ExpenseListActivity.this, ExpenseFormActivity.class);
                i.putExtra("project_id", projectId);
                i.putExtra("edit_expense", e);
                startActivity(i);
            }
            @Override public void onDelete(Expense e) {
                dbHelper.deleteExpense(e.getExpenseId(), projectId);
                Toast.makeText(ExpenseListActivity.this, "Expense deleted", Toast.LENGTH_SHORT).show();
                loadExpenses();
            }
        });
        recyclerView.setAdapter(adapter);
    }
}
