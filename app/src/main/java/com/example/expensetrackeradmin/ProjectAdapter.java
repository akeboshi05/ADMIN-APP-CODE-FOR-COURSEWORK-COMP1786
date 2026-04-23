package com.example.expensetrackeradmin;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ProjectAdapter extends RecyclerView.Adapter<ProjectAdapter.ProjectViewHolder> {

    private final List<Project> projectList;
    private final DatabaseHelper db;
    private final ViewProjectsActivity activity;

    public ProjectAdapter(List<Project> projectList, DatabaseHelper db, ViewProjectsActivity activity) {
        this.projectList = projectList;
        this.db = db;
        this.activity = activity;
    }

    @NonNull
    @Override
    public ProjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_project, parent, false);
        return new ProjectViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProjectViewHolder holder, int position) {
        Project p = projectList.get(position);
        Context context = holder.itemView.getContext();

        holder.txtName.setText(p.getName());
        holder.txtId.setText(context.getString(R.string.display_id, p.getId()));
        holder.txtStatus.setText(p.getStatus());
        holder.txtBudget.setText(context.getString(R.string.display_budget, p.getBudget()));

        // 1. NHẤN VÀO DÒNG: Xem chi phí
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ExpenseListActivity.class);
            intent.putExtra("PROJECT_ID", p.getId());
            context.startActivity(intent);
        });


        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, MainActivity.class);
            intent.putExtra("IS_EDIT", true);
            intent.putExtra("P_ID", p.getId());
            intent.putExtra("P_NAME", p.getName());
            intent.putExtra("P_BUDGET", p.getBudget());

            context.startActivity(intent);
        });


        holder.btnDelete.setOnClickListener(v -> showDeleteDialog(context, p));
    }

    private void showDeleteDialog(Context context, Project p) {
        new AlertDialog.Builder(context)
                .setTitle("Confirm Delete")
                .setMessage("Delete this project and all its expenses?")
                .setPositiveButton("Delete", (d, w) -> {
                    db.deleteProject(p.getId());
                    activity.loadProjects(); // Load lại danh sách ở Activity
                    Toast.makeText(context, "Project deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() { return projectList.size(); }

    public static class ProjectViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtId, txtStatus, txtBudget;
        ImageButton btnDelete, btnEdit;

        public ProjectViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txt_item_name);
            txtId = itemView.findViewById(R.id.txt_item_id);
            txtStatus = itemView.findViewById(R.id.txt_item_status);
            txtBudget = itemView.findViewById(R.id.txt_item_budget);
            btnDelete = itemView.findViewById(R.id.btn_delete_project);
            btnEdit = itemView.findViewById(R.id.btn_edit_project);
        }
    }
}