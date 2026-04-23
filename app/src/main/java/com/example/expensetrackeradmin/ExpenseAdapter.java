package com.example.expensetrackeradmin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {
    private List<Expense> expenseList;
    private DatabaseHelper db;
    private ExpenseListActivity activity;

    public ExpenseAdapter(List<Expense> list, DatabaseHelper db, ExpenseListActivity activity) {
        this.expenseList = list;
        this.db = db;
        this.activity = activity;
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense exp = expenseList.get(position);
        holder.txtType.setText(exp.getType());
        holder.txtAmount.setText("$" + exp.getAmount());
        holder.txtDate.setText(exp.getDate());

        // 🟢 NHẤN VÀO CARD ĐỂ EDIT
        holder.itemView.setOnClickListener(v -> activity.showExpenseDialog(exp));

        // NÚT XÓA
        holder.btnDelete.setOnClickListener(v -> {
            db.deleteExpense(exp.getId());
            activity.loadData();
        });
    }

    @Override
    public int getItemCount() { return expenseList.size(); }

    public static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        TextView txtType, txtAmount, txtDate;
        ImageButton btnDelete;
        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            txtType = itemView.findViewById(R.id.txt_exp_type);
            txtAmount = itemView.findViewById(R.id.txt_exp_amount);
            txtDate = itemView.findViewById(R.id.txt_exp_date);
            btnDelete = itemView.findViewById(R.id.btn_delete_exp);
        }
    }
}