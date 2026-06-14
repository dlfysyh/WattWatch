package com.example.individualass;

import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class DetailActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnits;
    private SeekBar seekbarRebate;
    private TextView tvRebateVal;
    private Button btnUpdate, btnDelete, btnBack;

    private DatabaseHelper dbHelper;
    private int recordId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        dbHelper = new DatabaseHelper(this);

        // Bind layouts
        spinnerMonth = findViewById(R.id.detail_spinner_month);
        etUnits = findViewById(R.id.detail_et_units);
        seekbarRebate = findViewById(R.id.detail_seekbar_rebate);
        tvRebateVal = findViewById(R.id.detail_tv_rebate_val);
        btnUpdate = findViewById(R.id.btn_update);
        btnDelete = findViewById(R.id.btn_delete);
        btnBack = findViewById(R.id.btn_detail_back);

        // --- DYNAMIC GLOBAL THEME SYNC INTEGRATION ---
        ThemeHelper.applyThemeToButton(this, btnUpdate, true);   // Primary Accent
        ThemeHelper.applyThemeToButton(this, btnDelete, false);  // Secondary Neutral
        ThemeHelper.applyThemeToButton(this, btnBack, false);    // Secondary Neutral

        // Get transmitted ID from selection list
        recordId = getIntent().getIntExtra("RECORD_ID", -1);

        // Load item features from database file and set up spinner
        loadRecordDetails();

        seekbarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvRebateVal.setText(progress + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Update Record Database Action
        btnUpdate.setOnClickListener(v -> modifyRecord());

        // Delete Record Database Action
        btnDelete.setOnClickListener(v -> {
            if (dbHelper.deleteData(recordId)) {
                Toast.makeText(this, "Record successfully purged.", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadRecordDetails() {
        Cursor cursor = dbHelper.getDataById(recordId);
        if (cursor != null && cursor.moveToFirst()) {
            String month = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MONTH));
            double units = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_UNITS));
            int rebate = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REBATE));

            etUnits.setText(String.valueOf(units));
            seekbarRebate.setProgress(rebate);
            tvRebateVal.setText(rebate + "%");

            // --- Dynamic Month Filtering Engine ---
            Calendar calendar = Calendar.getInstance();
            final int currentMonthIndex = calendar.get(Calendar.MONTH);

            final String[] allMonths = {"January", "February", "March", "April", "May", "June",
                    "July", "August", "September", "October", "November", "December"};

            // Find the index of the month stored inside this specific database record
            int savedMonthIndex = -1;
            for (int i = 0; i < allMonths.length; i++) {
                if (allMonths[i].equalsIgnoreCase(month)) {
                    savedMonthIndex = i;
                    break;
                }
            }
            final int finalSavedMonthIndex = savedMonthIndex;

            // Create custom dropdown view to flag invalid selections
            ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, allMonths) {
                @Override
                public boolean isEnabled(int position) {
                    // Allow selection if it's the current/future month, OR if it matches the record's originally saved past month
                    return position >= currentMonthIndex || position == finalSavedMonthIndex;
                }

                @Override
                public View getDropDownView(int position, View convertView, ViewGroup parent) {
                    View view = super.getDropDownView(position, convertView, parent);
                    TextView tv = (TextView) view;

                    if (position < currentMonthIndex && position != finalSavedMonthIndex) {
                        tv.setTextColor(Color.GRAY);
                    } else {
                        tv.setTextColor(Color.parseColor("#0F172A"));
                    }
                    return view;
                }
            };

            spinnerMonth.setAdapter(adapter);

            // Match and highlight selected month index
            for (int i = 0; i < spinnerMonth.getCount(); i++) {
                if (spinnerMonth.getItemAtPosition(i).toString().equalsIgnoreCase(month)) {
                    spinnerMonth.setSelection(i);
                    break;
                }
            }
            cursor.close();
        }
    }

    private void modifyRecord() {
        if (spinnerMonth.getSelectedItem() == null) {
            Toast.makeText(this, "No valid selection month available.", Toast.LENGTH_SHORT).show();
            return;
        }

        String unitsStr = etUnits.getText().toString().trim();
        if (unitsStr.isEmpty()) {
            etUnits.setError("Field cannot be empty");
            return;
        }

        double units = Double.parseDouble(unitsStr);
        if (units < 1 || units > 1000) {
            etUnits.setError("Range must be 1 - 1000 kWh");
            return;
        }

        // Run full formula computation engine re-run
        double totalCharges = 0.0;
        if (units <= 200) {
            totalCharges = units * 0.218;
        } else if (units <= 300) {
            totalCharges = (200 * 0.218) + ((units - 200) * 0.334);
        } else if (units <= 600) {
            totalCharges = (200 * 0.218) + (100 * 0.334) + ((units - 300) * 0.516);
        } else {
            totalCharges = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((units - 600) * 0.546);
        }

        int rebatePercent = seekbarRebate.getProgress();
        double finalCost = totalCharges - (totalCharges * (rebatePercent / 100.0));
        String selectedMonth = spinnerMonth.getSelectedItem().toString();

        if (dbHelper.updateData(recordId, selectedMonth, units, totalCharges, rebatePercent, finalCost)) {
            Toast.makeText(this, "Modifications successfully updated!", Toast.LENGTH_SHORT).show();
            finish(); // Returns cleanly to updating history viewport sheet
        }
    }
}