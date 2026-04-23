package com.example.expensetrackeradmin;

import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class ViewProjectsActivity extends AppCompatActivity {

    // Khai báo các biến thành viên
    private DatabaseHelper dbHelper;
    private List<Project> projectList;
    private ProjectAdapter adapter;
    private RecyclerView recyclerView;
    private EditText etSearch;
    private ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_projects);


        dbHelper = new DatabaseHelper(this);
        projectList = new ArrayList<>();


        recyclerView = findViewById(R.id.recycler_projects);
        etSearch = findViewById(R.id.et_search_project);
        btnBack = findViewById(R.id.btn_back_to_main);


        recyclerView.setLayoutManager(new LinearLayoutManager(this));


        btnBack.setOnClickListener(v -> {
            finish();
        });


        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                filterProjects(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });


        loadProjects();
    }


    @Override
    protected void onResume() {
        super.onResume();
        loadProjects();
    }

    public void loadProjects() {
        projectList.clear();
        Cursor cursor = dbHelper.getAllProjects();
        fetchDataFromCursor(cursor);
        updateUI();
    }


    private void filterProjects(String query) {
        projectList.clear();

        Cursor cursor = dbHelper.searchProjects(query);
        fetchDataFromCursor(cursor);
        updateUI();
    }


    private void fetchDataFromCursor(Cursor cursor) {
        if (cursor != null && cursor.moveToFirst()) {
            do {

                projectList.add(new Project(
                        cursor.getString(0), // ID
                        cursor.getString(1), // Name
                        cursor.getString(2), // Description
                        cursor.getString(3), // Start Date
                        cursor.getString(4), // End Date
                        cursor.getString(5), // Manager
                        cursor.getString(6), // Status
                        cursor.getString(7), // Budget
                        cursor.getString(8), // Special Requirements
                        cursor.getString(9)  // Priority
                ));
            } while (cursor.moveToNext());
            cursor.close();
        }
    }


    private void updateUI() {
        if (adapter == null) {

            adapter = new ProjectAdapter(projectList, dbHelper, this);
            recyclerView.setAdapter(adapter);
        } else {

            adapter.notifyDataSetChanged();
        }
    }
}