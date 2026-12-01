package com.example.electricitybillestimator;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ViewBillActivity extends AppCompatActivity {

    protected Cursor cursor;
    DataHelper dbHelper;
    TextView textViewMonth, textViewUnits, textViewTotal, textViewRebate, textViewFinal;
    Button buttonBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_bill);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Bill Details");
        }

        dbHelper = new DataHelper(this);
        textViewMonth = findViewById(R.id.textViewMonth);
        textViewUnits = findViewById(R.id.textViewUnits);
        textViewTotal = findViewById(R.id.textViewTotal);
        textViewRebate = findViewById(R.id.textViewRebate);
        textViewFinal = findViewById(R.id.textViewFinal);
        buttonBack = findViewById(R.id.buttonBack);

        // Retrieve data from database
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        cursor = db.rawQuery("SELECT * FROM bill WHERE id = '" + getIntent().getStringExtra("id") + "'", null);
        if (cursor.moveToFirst()) {
            textViewMonth.setText(cursor.getString(1));
            textViewUnits.setText(cursor.getString(3) + " kWh");
            textViewTotal.setText("RM " + String.format("%.2f", cursor.getDouble(4)));
            textViewRebate.setText(cursor.getString(5) + "%");
            textViewFinal.setText("RM " + String.format("%.2f", cursor.getDouble(6)));
        }
        cursor.close();

        // Back button action
        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}