package com.example.individualass;

import android.content.Intent;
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

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnits;
    private SeekBar seekbarRebate;
    private TextView tvRebateVal, tvOutTotalCharges, tvOutFinalCost;
    private Button btnCalculate, btnNavHistory, btnNavAbout;

    // Declare the local offline database handler
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Link UI view bindings precisely
        spinnerMonth = findViewById(R.id.spinner_month);
        etUnits = findViewById(R.id.et_units);
        seekbarRebate = findViewById(R.id.seekbar_rebate);
        tvRebateVal = findViewById(R.id.tv_rebate_val);
        tvOutTotalCharges = findViewById(R.id.tv_out_total_charges);
        tvOutFinalCost = findViewById(R.id.tv_out_final_cost);
        btnCalculate = findViewById(R.id.btn_calculate);
        btnNavHistory = findViewById(R.id.btn_nav_history);
        btnNavAbout = findViewById(R.id.btn_nav_about);

        // Initialize database reference instance
        dbHelper = new DatabaseHelper(this);

        // 2. Dynamic Month Filtering: Show past months but make them unselectable
        Calendar calendar = Calendar.getInstance();
        final int currentMonthIndex = calendar.get(Calendar.MONTH); // 0 = Jan, 5 = June, etc.

        final String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};

        // Custom adapter to gray out past months dynamically
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, months) {
            @Override
            public boolean isEnabled(int position) {
                // Disable items that are before the current calendar month index
                return position >= currentMonthIndex;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView tv = (TextView) view;

                if (position < currentMonthIndex) {
                    // Gray out the text color for past months to visually signal they are disabled
                    tv.setTextColor(Color.GRAY);
                } else {
                    // Set normal dark color for valid months
                    tv.setTextColor(Color.parseColor("#0F172A"));
                }
                return view;
            }
        };

        spinnerMonth.setAdapter(adapter);

        // Pre-select the current valid month automatically
        spinnerMonth.setSelection(currentMonthIndex);

        // 3. Keep the seekbar numeric display fully responsive
        seekbarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvRebateVal.setText(progress + "%");
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // 4. Calculate button trigger
        btnCalculate.setOnClickListener(v -> {
            performCalculation();
        });

        // 5. Navigation: Move to History Screen
        btnNavHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        // 6. Navigation: Move to About Screen
        btnNavAbout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });
    }

    // --- NEW: THEME SWITCHING LIFECYCLE INTERCEPTOR ---
    @Override
    protected void onResume() {
        super.onResume();
        // Automatically checks preferences and tints buttons when this dashboard gains focus
        ThemeHelper.applyThemeToButton(this, btnCalculate, true);     // Primary Color
        ThemeHelper.applyThemeToButton(this, btnNavHistory, false);   // Secondary Color
        ThemeHelper.applyThemeToButton(this, btnNavAbout, false);     // Secondary Color
    }

    private void performCalculation() {
        if (spinnerMonth.getSelectedItem() == null) {
            Toast.makeText(this, "No valid billing month available.", Toast.LENGTH_SHORT).show();
            return;
        }

        String selectedMonth = spinnerMonth.getSelectedItem().toString();
        String unitsStr = etUnits.getText().toString().trim();

        // 1. Validation: Check for empty text input
        if (unitsStr.isEmpty()) {
            etUnits.setError("Please enter electricity units used");
            return;
        }

        double units = Double.parseDouble(unitsStr);

        // 2. Validation: Ensure units stay strictly within 1 to 1000 kWh limit
        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000 kWh");
            return;
        }

        // 3. Mathematical Block Calculation Engine (Rates converted from sen to RM)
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

        // 4. Calculate Rebate Discount
        int rebatePercent = seekbarRebate.getProgress();
        double rebateAmount = totalCharges * (rebatePercent / 100.0);
        double finalCost = totalCharges - rebateAmount;

        // 5. Update UI Outputs formatted appropriately to 2 decimal places
        tvOutTotalCharges.setText(String.format("RM %.2f", totalCharges));
        tvOutFinalCost.setText(String.format("RM %.2f", finalCost));

        // 6. DATABASE SAVING: Write record to local database storage
        boolean isSaved = dbHelper.insertData(selectedMonth, units, totalCharges, rebatePercent, finalCost);

        if (isSaved) {
            Toast.makeText(this, "Calculation saved to history successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Database storage failure occurred.", Toast.LENGTH_LONG).show();
        }
    }
}