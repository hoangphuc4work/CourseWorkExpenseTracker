package com.example.courseworkexpensetracker;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Locale;

public class ProjectAdapter extends RecyclerView.Adapter<ProjectAdapter.ProjectViewHolder> {
    private List<Project> projectList;
    private OnProjectClickListener listener;
    private OnProjectItemClickListener itemClickListener;

    public interface OnProjectClickListener {
        void onEditClick(Project project);
        void onDeleteClick(String projectId);
    }
    public interface OnProjectItemClickListener {
        void onItemClick(Project project);
    }

    public ProjectAdapter(List<Project> projectList, OnProjectClickListener listener) {
        this.projectList = projectList;
        this.listener = listener;
    }

    public void setOnProjectItemClickListener(OnProjectItemClickListener l) { this.itemClickListener = l; }
    public void updateData(List<Project> newProjects) { this.projectList = newProjects; notifyDataSetChanged(); }

    @NonNull @Override public ProjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_project, parent, false);
        return new ProjectViewHolder(v);
    }

    @Override public void onBindViewHolder(@NonNull ProjectViewHolder holder, int position) {
        Project p = projectList.get(position);
        holder.tvName.setText(p.getProjectName());
        holder.tvId.setText("ID: " + p.getProjectId());
        holder.tvStatus.setText(p.getProjectStatus());
        holder.tvBudget.setText(String.format(Locale.US, "Budget: $%.2f", p.getProjectBudget()));
        holder.tvPriority.setText("Priority: " + p.getPriorityLevelDisplay());

        holder.itemView.setOnClickListener(v -> { if(itemClickListener!=null) itemClickListener.onItemClick(p); });
        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(p));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(p.getProjectId()));
        holder.btnViewExpenses.setOnClickListener(v -> {
            Intent i = new Intent(holder.itemView.getContext(), ExpenseListActivity.class);
            i.putExtra("project_id", p.getProjectId());
            i.putExtra("project_name", p.getProjectName());
            holder.itemView.getContext().startActivity(i);
        });
    }

    @Override public int getItemCount() { return projectList.size(); }

    static class ProjectViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvId, tvStatus, tvBudget, tvPriority;
        Button btnEdit, btnDelete, btnViewExpenses;
        ProjectViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvProjectName);
            tvId = itemView.findViewById(R.id.tvProjectId);
            tvStatus = itemView.findViewById(R.id.tvProjectStatus);
            tvBudget = itemView.findViewById(R.id.tvProjectBudget);
            tvPriority = itemView.findViewById(R.id.tvPriorityLevel);
            btnEdit = itemView.findViewById(R.id.btnEditProject);
            btnDelete = itemView.findViewById(R.id.btnDeleteProject);
            btnViewExpenses = itemView.findViewById(R.id.btnViewExpenses);
        }
    }
}