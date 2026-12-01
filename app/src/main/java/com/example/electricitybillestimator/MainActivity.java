package com.example.electricitybillestimator;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    // 1. Declare class-level View objects
    Spinner spinnerMonth;
    EditText editTextUnits;
    SeekBar seekBarRebate;
    TextView textViewRebate, textViewTotal, textViewFinal;
    Button buttonCalculate, buttonSave, buttonClear, buttonHistory;
    DataHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DataHelper(this);

        // 2. Assign View objects using findViewById
        spinnerMonth = findViewById(R.id.spinnerMonth);
        editTextUnits = findViewById(R.id.editTextUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        textViewRebate = findViewById(R.id.textViewRebate);
        textViewTotal = findViewById(R.id.textViewTotal);
        textViewFinal = findViewById(R.id.textViewFinal);
        buttonCalculate = findViewById(R.id.buttonCalculate);
        buttonSave = findViewById(R.id.buttonSave);
        buttonClear = findViewById(R.id.buttonClear);
        buttonHistory = findViewById(R.id.buttonHistory);

        // Month list (January - December) using ArrayAdapter
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.months, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        // Rebate slider (0% - 5%)
        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textViewRebate.setText("Rebate: " + progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        // 3. Use the View objects
        buttonCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateBill();
            }
        });

        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveBill();
            }
        });

        buttonClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                spinnerMonth.setSelection(0);
                editTextUnits.setText("");
                seekBarRebate.setProgress(0);
                textViewTotal.setText("Total Charges: RM 0.00");
                textViewFinal.setText("Final Cost: RM 0.00");
                Toast.makeText(getApplicationContext(), "Form cleared", Toast.LENGTH_SHORT).show();
            }
        });

        buttonHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
                startActivity(intent);
            }
        });
    }

    // Show the round (i) About icon in the title bar
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    // Open the About page when the (i) icon is tapped
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_about) {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Check input, calculate and display the result on the same page
    public boolean calculateBill() {
        if (spinnerMonth.getSelectedItemPosition() == 0) {
            Toast.makeText(getApplicationContext(), "Please select a month", Toast.LENGTH_SHORT).show();
            return false;
        }

        String unitsText = editTextUnits.getText().toString();
        if (unitsText.isEmpty()) {
            editTextUnits.setError("Please enter the units used");
            return false;
        }

        int units = Integer.parseInt(unitsText);
        if (units < 1 || units > 1000) {
            editTextUnits.setError("Units must be between 1 and 1000 kWh");
            return false;
        }

        int rebate = seekBarRebate.getProgress();
        double total = BillCalculator.calculateCharges(units);
        double finalCost = BillCalculator.calculateFinalCost(total, rebate);

        textViewTotal.setText("Total Charges: RM " + String.format("%.2f", total));
        textViewFinal.setText("Final Cost: RM " + String.format("%.2f", finalCost));
        return true;
    }

    // Save the bill into the SQLite database
    public void saveBill() {
        if (!calculateBill()) {
            return;   // input is not valid, so nothing is saved
        }

        String month = spinnerMonth.getSelectedItem().toString();
        int monthNo = spinnerMonth.getSelectedItemPosition();
        int units = Integer.parseInt(editTextUnits.getText().toString());
        int rebate = seekBarRebate.getProgress();
        double total = BillCalculator.calculateCharges(units);
        double finalCost = BillCalculator.calculateFinalCost(total, rebate);

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL("INSERT INTO bill(month, month_no, units, total_charges, rebate, final_cost) VALUES('" +
                month + "','" +
                monthNo + "','" +
                units + "','" +
                total + "','" +
                rebate + "','" +
                finalCost + "')");
        Toast.makeText(getApplicationContext(), "Data Successfully Added", Toast.LENGTH_SHORT).show();
    }
}