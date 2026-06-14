package com.example.individualass;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    private ListView lvHistory;
    private TextView tvEmptyHistory;
    private Button btnHistoryBack;
    private DatabaseHelper dbHelper;

    // Arrays to store database strings and corresponding IDs
    private ArrayList<String> displayList;
    private ArrayList<Integer> idList;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // 1. Initialize views and backend references
        lvHistory = findViewById(R.id.lv_history);
        tvEmptyHistory = findViewById(R.id.tv_empty_history);
        btnHistoryBack = findViewById(R.id.btn_history_back);
        dbHelper = new DatabaseHelper(this);

        displayList = new ArrayList<>();
        idList = new ArrayList<>();

        // 2. Fetch records from SQLite database
        loadHistoryData();

        // 3. Setup click listener for individual items to trigger updates/deletions
        lvHistory.setOnItemClickListener((parent, view, position, id) -> {
            int selectedDbId = idList.get(position);

            // Redirect to a specialized Detail/Edit Activity (we'll make this next!)
            Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
            intent.putExtra("RECORD_ID", selectedDbId);
            startActivity(intent);
        });

        // 4. Back navigation trigger
        btnHistoryBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh the list view automatically if coming back from an edit/delete action
        loadHistoryData();
    }

    private void loadHistoryData() {
        displayList.clear();
        idList.clear();

        Cursor cursor = dbHelper.getAllData();

        if (cursor != null && cursor.getCount() > 0) {
            tvEmptyHistory.setVisibility(View.GONE);
            lvHistory.setVisibility(View.VISIBLE);

            // Iterate over every row inside the SQLite database cursor
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID));
                String month = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MONTH));
                double units = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_UNITS));
                double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FINAL_COST));

                // Create a concise list overview label
                String rowLabel = month + " Usage Summary:\n" + units + " kWh → Total Cost: RM " + String.format("%.2f", finalCost);

                displayList.add(rowLabel);
                idList.add(id);
            }
            cursor.close();
        } else {
            // Display empty notice state
            lvHistory.setVisibility(View.GONE);
            tvEmptyHistory.setVisibility(View.VISIBLE);
        }

        // Initialize and bind custom layout presentation wrapper
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        lvHistory.setAdapter(adapter);
    }
}