package com.example.electricitybillestimator;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class HistoryActivity extends AppCompatActivity {

    ListView listView;
    String[] billId, month, finalCost;
    Integer[] imageID;
    //access Database
    protected Cursor cursor;
    DataHelper dbcenter;
    //to access RefreshList() from UpdateBillActivity
    public static HistoryActivity ha;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Saved Bills");
        }

        ha = this;
        dbcenter = new DataHelper(this);
        RefreshList();
    }

    // Retrieve data from database and show in list
    public void RefreshList() {
        SQLiteDatabase db = dbcenter.getReadableDatabase();
        cursor = db.rawQuery("SELECT * FROM bill ORDER BY month_no", null);
        billId = new String[cursor.getCount()];
        month = new String[cursor.getCount()];
        finalCost = new String[cursor.getCount()];
        imageID = new Integer[cursor.getCount()];
        cursor.moveToFirst();
        for (int cc = 0; cc < cursor.getCount(); cc++) {
            cursor.moveToPosition(cc);
            billId[cc] = cursor.getString(0);
            month[cc] = cursor.getString(1);
            finalCost[cc] = "Final Cost: RM " + String.format("%.2f", cursor.getDouble(6));
            imageID[cc] = R.drawable.app_logo;
        }
        cursor.close();

        if (billId.length == 0) {
            Toast.makeText(getApplicationContext(), "No saved bills yet. Calculate a bill and tap SAVE.", Toast.LENGTH_SHORT).show();
        }

        listView = findViewById(R.id.listView_id);
        MyListAdapter adapter = new MyListAdapter(HistoryActivity.this, month, finalCost, imageID);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long l) {
                final String selection = billId[position];
                final CharSequence[] dialogitem = {"View Bill", "Update Bill", "Delete Bill"};
                AlertDialog.Builder builder = new AlertDialog.Builder(HistoryActivity.this);
                builder.setTitle(month[position]);
                builder.setItems(dialogitem, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int item) {
                        switch (item) {
                            case 0:
                                Intent i = new Intent(getApplicationContext(), ViewBillActivity.class);
                                i.putExtra("id", selection);
                                startActivity(i);
                                break;
                            case 1:
                                Intent in = new Intent(getApplicationContext(), UpdateBillActivity.class);
                                in.putExtra("id", selection);
                                startActivity(in);
                                break;
                            case 2:
                                // Confirm before delete so the user does not delete by mistake
                                AlertDialog.Builder confirm = new AlertDialog.Builder(HistoryActivity.this);
                                confirm.setTitle("Delete bill?");
                                confirm.setMessage("This bill will be deleted permanently.");
                                confirm.setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialogInterface, int which) {
                                        SQLiteDatabase db = dbcenter.getWritableDatabase();
                                        db.execSQL("DELETE FROM bill WHERE id = '" + selection + "'");
                                        Toast.makeText(getApplicationContext(), "Bill deleted", Toast.LENGTH_SHORT).show();
                                        RefreshList();
                                    }
                                });
                                confirm.setNegativeButton("Cancel", null);
                                confirm.create().show();
                                break;
                        }
                    }
                });
                builder.create().show();
            }
        });
    }
}