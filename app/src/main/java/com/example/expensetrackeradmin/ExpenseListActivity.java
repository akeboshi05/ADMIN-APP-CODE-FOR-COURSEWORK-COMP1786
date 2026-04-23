package com.example.expensetrackeradmin;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ExpenseListActivity extends AppCompatActivity {
    private String projectId, projectBudget;
    private DatabaseHelper db;
    private RecyclerView rv;
    private ExpenseAdapter adapter;
    private List<Expense> expenseList;

    // View của Mục F
    private TextView txtTotalSpent, txtBudgetInfo, txtBudgetWarning;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_list);


        projectId = getIntent().getStringExtra("PROJECT_ID");
        projectBudget = getIntent().getStringExtra("PROJECT_BUDGET");

        db = new DatabaseHelper(this);

        // Ánh xạ View
        rv = findViewById(R.id.rv_expenses);
        txtTotalSpent = findViewById(R.id.txt_total_spent);
        txtBudgetInfo = findViewById(R.id.txt_budget_info);
        txtBudgetWarning = findViewById(R.id.txt_budget_warning);
        ImageButton btnBack = findViewById(R.id.btn_back_to_projects);
        Button btnAdd = findViewById(R.id.btn_add_expense_dialog);

        btnBack.setOnClickListener(v -> finish());
        btnAdd.setOnClickListener(v -> showExpenseDialog(null));

        loadData();
    }

    public void loadData() {
        expenseList = new ArrayList<>();
        Cursor c = db.getExpensesByProject(projectId);
        if (c != null) {
            while (c.moveToNext()) {
                expenseList.add(new Expense(
                        c.getInt(0), c.getString(1), c.getDouble(2),
                        c.getString(3), c.getString(4), c.getString(5), c.getString(6)
                ));
            }
            c.close();
        }

        // 🟢 MỤC F: LOGIC TÍNH TỔNG VÀ CẢNH BÁO
        double totalSpent = db.getTotalSpentByProject(projectId);
        double budgetLimit = 0;
        try {
            budgetLimit = Double.parseDouble(projectBudget);
        } catch (Exception e) { budgetLimit = 0; }

        txtTotalSpent.setText("Total Spent: $" + String.format("%.2f", totalSpent));
        txtBudgetInfo.setText("Project Budget: $" + budgetLimit);

        if (totalSpent > budgetLimit) {
            txtBudgetWarning.setText("WARNING: Budget Exceeded! ⚠️");
            txtBudgetWarning.setTextColor(Color.RED);
            txtTotalSpent.setTextColor(Color.RED);
        } else {
            txtBudgetWarning.setText("Status: Within Budget ✅");
            txtBudgetWarning.setTextColor(Color.parseColor("#4CAF50"));
            txtTotalSpent.setTextColor(Color.BLACK);
        }

        // Đổ dữ liệu vào RecyclerView
        adapter = new ExpenseAdapter(expenseList, db, this);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);
    }

    public void showExpenseDialog(Expense expense) {
        boolean isEdit = (expense != null);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(isEdit ? "Edit Expense" : "Add New Expense");

        View v = getLayoutInflater().inflate(R.layout.dialog_add_expense, null);
        EditText etType = v.findViewById(R.id.et_type);
        EditText etAmount = v.findViewById(R.id.et_amount);
        EditText etDate = v.findViewById(R.id.et_date);
        EditText etClaimant = v.findViewById(R.id.et_claimant);
        Spinner spMethod = v.findViewById(R.id.spinner_method);
        Spinner spStatus = v.findViewById(R.id.spinner_exp_status);

        // Spinners Setup
        String[] methods = {"Cash", "Credit Card", "Transfer"};
        spMethod.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, methods));
        String[] statuses = {"Paid", "Pending"};
        spStatus.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statuses));

        if (isEdit) {
            etType.setText(expense.getType());
            etAmount.setText(String.valueOf(expense.getAmount()));
            etDate.setText(expense.getDate());
            etClaimant.setText(expense.getClaimant());
        }

        etDate.setOnClickListener(view -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (d, y, m, day) -> etDate.setText(day + "/" + (m+1) + "/" + y),
                    c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        builder.setView(v);
        builder.setPositiveButton(isEdit ? "Update" : "Add", (dialog, which) -> {
            try {
                String type = etType.getText().toString();
                double amount = Double.parseDouble(etAmount.getText().toString());
                String date = etDate.getText().toString();
                String claimant = etClaimant.getText().toString();
                String method = spMethod.getSelectedItem().toString();
                String status = spStatus.getSelectedItem().toString();

                if (isEdit) {
                    db.updateExpense(expense.getId(), type, amount, date, method, claimant, status);
                } else {
                    db.insertExpense(type, amount, date, method, claimant, status, projectId);
                }
                loadData();
            } catch (Exception e) {
                Toast.makeText(this, "Invalid input!", Toast.LENGTH_SHORT).show();
            }
        });
        builder.show();
    }
}