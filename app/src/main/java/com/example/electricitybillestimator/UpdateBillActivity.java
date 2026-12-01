package com.example.electricitybillestimator;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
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

public class UpdateBillActivity extends AppCompatActivity {

    protected Cursor cursor;
    DataHelper dbHelper;
    Spinner spinnerMonth;
    EditText editTextUnits;
    SeekBar seekBarRebate;
    TextView textViewRebate;
    Button buttonUpdate, buttonBack;
    String billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update_bill);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Update Bill");
        }

        dbHelper = new DataHelper(this);
        billId = getIntent().getStringExtra("id");

        // Initialize components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        editTextUnits = findViewById(R.id.editTextUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        textViewRebate = findViewById(R.id.textViewRebate);
        buttonUpdate = findViewById(R.id.buttonUpdate);
        buttonBack = findViewById(R.id.buttonBack);

        // Month list (same as MainActivity)
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.months, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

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

        // Retrieve data from database based on selected id
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        cursor = db.rawQuery("SELECT * FROM bill WHERE id = '" + billId + "'", null);
        cursor.moveToFirst();
        if (cursor.getCount() > 0) {
            cursor.moveToPosition(0);
            spinnerMonth.setSelection(cursor.getInt(2));
            editTextUnits.setText(cursor.getString(3));
            seekBarRebate.setProgress(cursor.getInt(5));
            textViewRebate.setText("Rebate: " + cursor.getInt(5) + "%");
        }
        cursor.close();

        // Update Button Logic
        buttonUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                if (spinnerMonth.getSelectedItemPosition() == 0) {
                    Toast.makeText(getApplicationContext(), "Please select a month", Toast.LENGTH_SHORT).show();
                    return;
                }

                String unitsText = editTextUnits.getText().toString();
                if (unitsText.isEmpty()) {
                    editTextUnits.setError("Please enter the units used");
                    return;
                }

                int units = Integer.parseInt(unitsText);
                if (units < 1 || units > 1000) {
                    editTextUnits.setError("Units must be between 1 and 1000 kWh");
                    return;
                }

                String month = spinnerMonth.getSelectedItem().toString();
                int monthNo = spinnerMonth.getSelectedItemPosition();
                int rebate = seekBarRebate.getProgress();
                double total = BillCalculator.calculateCharges(units);
                double finalCost = BillCalculator.calculateFinalCost(total, rebate);

                SQLiteDatabase db = dbHelper.getWritableDatabase();
                db.execSQL("UPDATE bill SET " +
                        "month='" + month + "', " +
                        "month_no='" + monthNo + "', " +
                        "units='" + units + "', " +
                        "total_charges='" + total + "', " +
                        "rebate='" + rebate + "', " +
                        "final_cost='" + finalCost + "' " +
                        "WHERE id='" + billId + "'");
                Toast.makeText(getApplicationContext(), "Data Successfully Updated", Toast.LENGTH_SHORT).show();
                HistoryActivity.ha.RefreshList();
                finish();
            }
        });

        // Back Button Logic
        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                finish();
            }
        });
    }
}