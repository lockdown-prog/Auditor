package com.example.auditor;

import static com.example.auditor.R.*;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.divider.MaterialDivider;

import java.util.Date;
import java.util.zip.Inflater;

public class SoldStockActivity extends AppCompatActivity {
    TableLayout items;
    MaterialButton backBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sold_stock);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        DBHelper dbHelper = new DBHelper(SoldStockActivity.this, DBHelper.dbName, null, DBHelper.dbVersion);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        backBtn = findViewById(id.backBtn);

        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
               onBackPressed();
            }
        });

        Cursor soldItems = dbHelper.soldStock(db);
        if (soldItems != null && soldItems.moveToFirst()) {

            do{
                View rowView = getLayoutInflater().inflate(layout.sold_stock__row_design, null);
                TextView productName = rowView.findViewById(R.id.soldStockPN);
                TextView quantity = rowView.findViewById(R.id.soldStockQuantity);
                TextView date = rowView.findViewById(R.id.soldStockDate);
                TextView time = rowView.findViewById(R.id.soldStockTime);
                items = findViewById(R.id.items);
                String dbProductName = soldItems.getString(soldItems.getColumnIndexOrThrow("product_name"));
                String dbQuantity = soldItems.getString(soldItems.getColumnIndexOrThrow("quantity"));
                String dbDate =  soldItems.getString(soldItems.getColumnIndexOrThrow("date_sold"));
                String dbTime =  soldItems.getString(soldItems.getColumnIndexOrThrow("time"));

                productName.setText(dbProductName);
                quantity.setText(dbQuantity);
                date.setText(dbDate);
                time.setText(dbTime);
                MaterialDivider md = new MaterialDivider(this);
                items.addView(rowView);
                items.addView(md);
                MaterialButton del = rowView.findViewById(id.delSoldItem);
                //Delete Recode from sold Items
                del.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        String name = productName.getText().toString();
                        String units = quantity.getText().toString();
                        String timeCK = time.getText().toString();
                        int result = dbHelper.soldItemDelete(db, name, units, timeCK);
                        if(result > 0){
                            items.removeView(rowView);
                            items.removeView(md);
                        } else{
                            Toast.makeText(SoldStockActivity.this, "Error Deleting Item " + result, Toast.LENGTH_SHORT).show();
                        }
                    }
                });


            } while(soldItems.moveToNext());
        }

    }
}