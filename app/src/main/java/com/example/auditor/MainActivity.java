package com.example.auditor;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;

public class MainActivity extends AppCompatActivity {

    MaterialButton more;
    FrameLayout frameLayout;
    TabLayout tabLayout;
    Switch mode;
    TextView header, header1;
    LinearLayout main, headerBar, appContainer;

    @SuppressLint("MissingInflatedId")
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

        main = findViewById(R.id.main);
        headerBar = findViewById(R.id.headerBar);
        header = findViewById(R.id.header);
        appContainer = findViewById(R.id.appContainer);
        LayoutInflater inflater = LayoutInflater.from(MainActivity.this);
        View addProductView = inflater.inflate(R.layout.fragment_add_product, frameLayout, false);
        header1 = addProductView.findViewById(R.id.header1);
        

        more = findViewById(R.id.more);
        frameLayout = findViewById(R.id.frameLayout);
        tabLayout = findViewById(R.id.tabLayout);
        mode = findViewById(R.id.mode);

        getSupportFragmentManager().beginTransaction().replace(R.id.frameLayout, new AddProductFragment())
                        .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN)
                                .commit();

        // More Button Action
        more.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PopupMenu popupMenu = new PopupMenu(MainActivity.this, more);
                popupMenu.getMenuInflater().inflate(R.menu.menu_item, popupMenu.getMenu());
                popupMenu.show();
                popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(MenuItem menuItem) {
                        int id = menuItem.getItemId();
                        if(id == R.id.soldStock){
                            //Open new INtent Where a list of all sold items is displayed
                            Intent intent = new Intent(MainActivity.this, SoldStockActivity.class);
                            startActivity(intent);
                        } else{
                            Toast.makeText(MainActivity.this, "Unknown Item ID", Toast.LENGTH_SHORT).show();
                        }
                        return false;
                    }
                });
            }
        });

        //Action for switching tabsnightLightMode
        tabLayout.setOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                Fragment fragment = null;
                switch (tab.getPosition()){
                    case 0:
                        fragment= new AddProductFragment();
                        break;
                    case 1:
                       fragment = new ViewStockFragment();
                       break;
                    default:
                        Toast.makeText(MainActivity.this, "Unknown Tab Command", Toast.LENGTH_SHORT).show();
                }

                getSupportFragmentManager().beginTransaction().replace(R.id.frameLayout, fragment)
                        .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN)
                        .commit();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });

        //Database Functionality
        DBHelper dbHelper = new DBHelper(this, DBHelper.dbName, null, DBHelper.dbVersion);
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        //Dark and Light Mode Implementation
        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);

        boolean darkMode = prefs.getBoolean("dark_mode", false);
        if(darkMode){
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            mode.setChecked(true);
        } else{
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            mode.setChecked(false);
        }
        mode.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(@NonNull CompoundButton compoundButton, boolean b) {
                if(mode.isChecked()){
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                    prefs.edit().putBoolean("dark_mode", true).apply();
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                    prefs.edit().putBoolean("dark_mode", false).apply();
                }
                //getDelegate().applyDayNight();
            }
        });
        getWindow().setNavigationBarColor(ContextCompat.getColor(MainActivity.this, R.color.main));
    }
}