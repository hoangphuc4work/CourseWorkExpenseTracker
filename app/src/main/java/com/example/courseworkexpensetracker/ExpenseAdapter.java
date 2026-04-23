package com.example.courseworkexpensetracker;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Locale;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ViewHolder> {
    private List<Expense> expenses;
    private OnExpenseActionListener listener;

    public interface OnExpenseActionListener {
        void onEdit(Expense e);
        void onDelete(Expense e);
    }

    public ExpenseAdapter(List<Expense> expenses, OnExpenseActionListener listener) {
        this.expenses = expenses;
        this.listener = listener;
    }

    @NonNull @Override public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_expense, parent, false);
        return new ViewHolder(v);
    }

    @Override public void onBindViewHolder(@NonNull ViewHolder holder, int pos) {
        Expense e = expenses.get(pos);
        holder.tvType.setText(e.getExpenseType());
        holder.tvAmount.setText(String.format(Locale.US, "%s %.2f", e.getCurrency(), e.getAmount()));
        holder.tvDate.setText(e.getDate());
        holder.tvStatus.setText(e.getPaymentStatus());
        holder.tvClaimant.setText("By: " + e.getClaimant());

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(e));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(e));
    }

    @Override public int getItemCount() { return expenses.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvAmount, tvDate, tvStatus, tvClaimant;
        Button btnEdit, btnDelete;
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.tvExpenseType);
            tvAmount = itemView.findViewById(R.id.tvExpenseAmount);
            tvDate = itemView.findViewById(R.id.tvExpenseDate);
            tvStatus = itemView.findViewById(R.id.tvExpenseStatus);
            tvClaimant = itemView.findViewById(R.id.tvExpenseClaimant);
            btnEdit = itemView.findViewById(R.id.btnEditExpense);
            btnDelete = itemView.findViewById(R.id.btnDeleteExpense);
        }
    }
}