package com.example.expensetrackeradmin;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // Khai báo các View nhập liệu
    private TextInputEditText etId, etName, etDesc, etStart, etEnd, etManager, etBudget, etSpecial, etPriority;
    private Spinner spinnerStatus;
    private Button btnSave, btnViewAll;

    // Khai báo Database và Firebase
    private DatabaseHelper dbHelper;
    private DatabaseReference mDatabase;

    // Biến kiểm tra đang ở chế độ Thêm mới hay Chỉnh sửa
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Khởi tạo Database Helper
        dbHelper = new DatabaseHelper(this);

        // 2. KHỞI TẠO FIREBASE (Dùng link trực tiếp của Đạt để tránh lỗi null)
        String firebaseVnUrl = "https://expensetracker-3a9fc-default-rtdb.asia-southeast1.firebasedatabase.app";
        mDatabase = FirebaseDatabase.getInstance(firebaseVnUrl).getReference("projects_cloud");

        // 3. Ánh xạ các View từ XML
        initViews();

        // 4. Thiết lập Spinner cho trạng thái
        setupStatusSpinner();

        // 5. Kiểm tra dữ liệu từ Intent (Dành cho chức năng Edit)
        checkIntentData();

        // 6. Xử lý chọn ngày cho Start Date và End Date
        etStart.setOnClickListener(v -> showDatePicker(etStart));
        etEnd.setOnClickListener(v -> showDatePicker(etEnd));

        // 7. Xử lý nút SAVE / UPDATE
        btnSave.setOnClickListener(v -> {
            if (validateInputs()) {
                showConfirmationDialog();
            }
        });

        // 8. Nút chuyển sang màn hình danh sách
        btnViewAll.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ViewProjectsActivity.class);
            startActivity(intent);
        });
    }

    private void initViews() {
        etId = findViewById(R.id.edit_project_id);
        etName = findViewById(R.id.edit_project_name);
        etDesc = findViewById(R.id.edit_description);
        etStart = findViewById(R.id.edit_start_date);
        etEnd = findViewById(R.id.edit_end_date);
        etManager = findViewById(R.id.edit_manager);
        etBudget = findViewById(R.id.edit_budget);
        etSpecial = findViewById(R.id.edit_special_requirements);
        etPriority = findViewById(R.id.edit_priority);
        spinnerStatus = findViewById(R.id.spinner_status);
        btnSave = findViewById(R.id.btn_save_project);
        btnViewAll = findViewById(R.id.btn_view_all);
    }

    private void setupStatusSpinner() {
        String[] statuses = {"Active", "Completed", "On Hold"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statuses);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapter);
    }

    private void checkIntentData() {
        if (getIntent().hasExtra("IS_EDIT")) {
            isEditMode = true;
            btnSave.setText("UPDATE PROJECT");
            etId.setEnabled(false); // ID là khóa chính, không cho sửa

            // Đổ dữ liệu từ Intent vào các ô nhập
            etId.setText(getIntent().getStringExtra("P_ID"));
            etName.setText(getIntent().getStringExtra("P_NAME"));
            etBudget.setText(getIntent().getStringExtra("P_BUDGET"));
            // (Bạn có thể truyền thêm desc, manager... qua Intent nếu cần)
        }
    }

    private void showDatePicker(TextInputEditText targetField) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String selectedDate = String.format(Locale.getDefault(), "%d/%d/%d", dayOfMonth, (month + 1), year);
            targetField.setText(selectedDate);
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private boolean validateInputs() {
        if (isFieldEmpty(etId, "Project ID")) return false;
        if (isFieldEmpty(etName, "Project Name")) return false;
        if (isFieldEmpty(etBudget, "Budget")) return false;
        return true;
    }

    private boolean isFieldEmpty(TextInputEditText et, String fieldName) {
        if (et.getText() == null || et.getText().toString().trim().isEmpty()) {
            et.setError("Please enter " + fieldName);
            return true;
        }
        return false;
    }

    private void showConfirmationDialog() {
        String title = isEditMode ? "Confirm Update" : "Confirm Save";
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage("Do you want to proceed with this data?")
                .setPositiveButton("Yes", (dialog, which) -> saveProjectData())
                .setNegativeButton("No", null)
                .show();
    }

    // --- LOGIC LƯU DỮ LIỆU ---
    private void saveProjectData() {
        String id = etId.getText().toString().trim();
        String name = etName.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();
        String start = etStart.getText().toString().trim();
        String end = etEnd.getText().toString().trim();
        String manager = etManager.getText().toString().trim();
        String status = spinnerStatus.getSelectedItem().toString();
        String budget = etBudget.getText().toString().trim();
        String special = etSpecial.getText().toString().trim();
        String priority = etPriority.getText().toString().trim();

        if (isEditMode) {
            // 1. Cập nhật SQLite
            int rows = dbHelper.updateProject(id, name, desc, start, end, manager, status, budget, special, priority);
            if (rows > 0) {
                Toast.makeText(this, "Local Update Success!", Toast.LENGTH_SHORT).show();
                syncToCloud(); // 🟢 MỤC E: Đồng bộ lên Cloud ngay lập tức
                finish(); // Quay lại trang danh sách
            }
        } else {
            // 2. Thêm mới SQLite
            long result = dbHelper.insertProject(id, name, desc, start, end, manager, status, budget, special, priority);
            if (result != -1) {
                Toast.makeText(this, "Local Save Success!", Toast.LENGTH_SHORT).show();
                syncToCloud(); // 🟢 MỤC E: Đồng bộ lên Cloud ngay lập tức
                clearForm();
            } else {
                Toast.makeText(this, "Error: Project ID already exists!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // --- 🟢 MỤC E: ĐỒNG BỘ DỮ LIỆU LÊN CLOUD ---
    private void syncToCloud() {
        // 1. Kiểm tra trạng thái mạng (Yêu cầu mục e)
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo ni = cm.getActiveNetworkInfo();

        if (ni == null || !ni.isConnected()) {
            Toast.makeText(this, "No Network! Sync will resume later.", Toast.LENGTH_LONG).show();
            return;
        }

        // 2. Lấy toàn bộ Project từ máy để upload (At once)
        List<Project> list = new ArrayList<>();
        Cursor cursor = dbHelper.getAllProjects();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(new Project(
                        cursor.getString(0), cursor.getString(1), cursor.getString(2),
                        cursor.getString(3), cursor.getString(4), cursor.getString(5),
                        cursor.getString(6), cursor.getString(7), cursor.getString(8), cursor.getString(9)
                ));
            } while (cursor.moveToNext());
            cursor.close();
        }

        // 3. Đẩy dữ liệu lên Firebase
        mDatabase.setValue(list)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(MainActivity.this, "Cloud Synced Successfully! ✅", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MainActivity.this, "Cloud Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void clearForm() {
        etId.setText(""); etName.setText(""); etDesc.setText("");
        etStart.setText(""); etEnd.setText(""); etManager.setText("");
        etBudget.setText(""); etSpecial.setText(""); etPriority.setText("");
        spinnerStatus.setSelection(0);
        etId.requestFocus();
    }
}