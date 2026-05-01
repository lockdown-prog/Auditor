package com.example.auditor;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.SearchView;
import android.widget.TableLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.divider.MaterialDivider;
import com.google.android.material.textfield.TextInputEditText;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link ViewStockFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class ViewStockFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    TableLayout datatable;
    MaterialButton addBtn;
    MaterialButton sellBtn;
    MaterialButton delRowBtn;
    private DBHelper dbHelper;
    private SQLiteDatabase db;
    private View rootView;
    SearchView searchView;

    // Add these lists for search functionality
    private List<ProductItem> allProducts = new ArrayList<>();
    private List<ProductItem> filteredProducts = new ArrayList<>();

    // Add this inner class for product data
    private static class ProductItem {
        String productName;
        int unitsPerBale;
        int numberOfBales;
        int looseUnits;
        double unitSellingPrice;
        double baleSellingPrice;

        ProductItem(String productName, int unitsPerBale, int numberOfBales,
                    int looseUnits, double unitSellingPrice, double baleSellingPrice) {
            this.productName = productName;
            this.unitsPerBale = unitsPerBale;
            this.numberOfBales = numberOfBales;
            this.looseUnits = looseUnits;
            this.unitSellingPrice = unitSellingPrice;
            this.baleSellingPrice = baleSellingPrice;
        }
    }

    public ViewStockFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment ViewStockFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static ViewStockFragment newInstance(String param1, String param2) {
        ViewStockFragment fragment = new ViewStockFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    // Add this method to load all products into memory
    private void loadAllProducts() {
        allProducts.clear();
        Cursor allRecords = null;

        try {
            allRecords = dbHelper.dataRetrival(db);
            if (allRecords != null && allRecords.moveToFirst()) {
                do {
                    String productName = allRecords.getString(allRecords.getColumnIndexOrThrow("product_name"));
                    int unitsPerBale = allRecords.getInt(allRecords.getColumnIndexOrThrow("units_per_bale"));
                    int numberOfBales = allRecords.getInt(allRecords.getColumnIndexOrThrow("number_of_bales"));
                    int looseUnits = allRecords.getInt(allRecords.getColumnIndexOrThrow("loose_units"));
                    double unitSellingPrice = allRecords.getDouble(allRecords.getColumnIndexOrThrow("unit_selling_price"));
                    double baleSellingPrice = allRecords.getDouble(allRecords.getColumnIndexOrThrow("bale_selling_price"));

                    allProducts.add(new ProductItem(productName, unitsPerBale, numberOfBales,
                            looseUnits, unitSellingPrice, baleSellingPrice));
                } while (allRecords.moveToNext());
            }
        } finally {
            if (allRecords != null) allRecords.close();
        }

        filteredProducts.clear();
        filteredProducts.addAll(allProducts);
    }

    // Add this method to filter products
    private void filterProducts(String query) {
        filteredProducts.clear();

        if (TextUtils.isEmpty(query)) {
            filteredProducts.addAll(allProducts);
        } else {
            String lowerCaseQuery = query.toLowerCase().trim();
            for (ProductItem product : allProducts) {
                if (product.productName.toLowerCase().contains(lowerCaseQuery)) {
                    filteredProducts.add(product);
                }
            }
        }

        refreshDataTable();

        if (filteredProducts.isEmpty() && !TextUtils.isEmpty(query)) {
            Toast.makeText(getContext(), "No products found matching: " + query,
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void refreshTotals( ) {
        // Re-query totals
        Cursor balesSum = dbHelper.totalBales(db);
        Cursor looseUnitSum = dbHelper.looseUnitsTotal(db);
        Cursor inventorySum = dbHelper.inventoryTotal(db);
        Cursor allRecords = dbHelper.dataRetrival(db);
        LayoutInflater inflater = getLayoutInflater();
        View view = inflater.inflate(R.layout.fragment_view_stock, null);

        if (balesSum != null && balesSum.moveToFirst() && looseUnitSum != null
                && looseUnitSum.moveToFirst() && inventorySum != null && inventorySum.moveToFirst()) {
            TextView productsTotal = rootView.findViewById(R.id.totalProducts);
            productsTotal.setText(String.valueOf(allRecords.getCount()));

            int baleSum = balesSum.getInt(0);
            TextView balesTotal = rootView.findViewById(R.id.totalBales);
            balesTotal.setText(String.valueOf(baleSum));

            int looseUnit = looseUnitSum.getInt(0);
            TextView looseUnitsTotal = rootView.findViewById(R.id.looseUnitsTotal);
            looseUnitsTotal.setText(String.valueOf(looseUnit));

            double inventoryValue = inventorySum.getDouble(0);
            TextView inventoryTotal = rootView.findViewById(R.id.inventoryTotal);
            inventoryTotal.setText("ksh " + String.valueOf(inventoryValue));
        }
        /*

        if (balesSum != null) balesSum.close();
        if (looseUnitSum != null) looseUnitSum.close();
        if (inventorySum != null) inventorySum.close();
        if (allRecords != null) allRecords.close();

         */
    }

    // Modify refreshDataTable to use filteredProducts
    private void refreshDataTable() {
        // Clear the table but keep the header
        datatable.removeViews(2, datatable.getChildCount() - 2);

        // Populate the table with filtered products
        LayoutInflater inflater = getLayoutInflater();
        ViewGroup container = (ViewGroup) getView();

        for (ProductItem product : filteredProducts) {
            MaterialDivider md = new MaterialDivider(getContext());

            View rowLayout = inflater.inflate(R.layout.rows_design, container, false);

            TextView productName = rowLayout.findViewById(R.id.productName);
            TextView unitsPerBale = rowLayout.findViewById(R.id.unitsPerBale);
            TextView numberOfBales = rowLayout.findViewById(R.id.numberOfBales);
            TextView pricePerUnit = rowLayout.findViewById(R.id.pricePerUnit);
            TextView pricePerBale = rowLayout.findViewById(R.id.pricePerBale);
            TextView totalUnits = rowLayout.findViewById(R.id.totalUnits);

            productName.setText(product.productName);
            unitsPerBale.setText(product.unitsPerBale + " Units/Bale");

            if(product.numberOfBales == 0 && product.looseUnits == 0){
                numberOfBales.setText("Out Of Stock");
                numberOfBales.setTextColor(Color.RED);
            } else{
                if(product.numberOfBales == 0){
                    numberOfBales.setText(product.looseUnits + "u");
                } else{
                    if(product.looseUnits == 0){
                        numberOfBales.setText(product.numberOfBales + "b ");
                    } else{
                        numberOfBales.setText(product.numberOfBales + "b " + product.looseUnits + "u");
                    }
                }
            }

            pricePerUnit.setText("ksh " + product.unitSellingPrice);
            pricePerBale.setText("Bale: ksh " + product.baleSellingPrice);

            int total = (product.numberOfBales * product.unitsPerBale) + product.looseUnits;
            totalUnits.setText(total + " Total");

            setupRowButtons(rowLayout, product.productName, product.unitsPerBale,
                    product.numberOfBales, product.looseUnits);

            datatable.addView(rowLayout);
            datatable.addView(md);
        }
    }

    private void setupRowButtons(View rowLayout, String productName, int unitsPerBale,
                                 int currentBales, int currentLooseUnits) {
        addBtn = rowLayout.findViewById(R.id.addItems);
        sellBtn = rowLayout.findViewById(R.id.sellItems);
        delRowBtn = rowLayout.findViewById(R.id.deleteRowBtn);

        // Add button functionality
        addBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showAddDialog(productName, unitsPerBale, currentBales);
            }
        });

        // Sell button functionality
        sellBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showSellDialog(productName, unitsPerBale, currentBales, currentLooseUnits);
            }
        });

        // Delete button functionality
        delRowBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new AlertDialog.Builder(getContext())
                        .setTitle("Delete Product")
                        .setMessage("Are you sure you want to delete " + productName + "?")
                        .setIcon(R.drawable.error)
                        .setPositiveButton("Yes", (dialog, which) -> {
                            int results = dbHelper.recordDelete(db, productName, unitsPerBale);
                            if (results > 0) {
                                Toast.makeText(getContext(), productName + " Deleted", Toast.LENGTH_SHORT).show();
                                // Reload products and refresh
                                loadAllProducts();
                                filterProducts(searchView.getQuery().toString());
                                refreshTotals();
                            } else {
                                Toast.makeText(getContext(), "Failed to Delete Record", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("No", null)
                        .show();
            }
        });
    }

    private void showAddDialog(String productName, int unitsPerBale, int currentBales) {
        LayoutInflater inflater = getLayoutInflater();
        View alertDiag = inflater.inflate(R.layout.add_dialog_box, null);

        MaterialButton cancelBtn = alertDiag.findViewById(R.id.restockCancelBtn);
        MaterialButton confirmBtn = alertDiag.findViewById(R.id.confirmRestockBtn);
        TextInputEditText quantity = alertDiag.findViewById(R.id.quantity);
        TextView alertPName = alertDiag.findViewById(R.id.addDiagPName);
        TextView alertBalesCount = alertDiag.findViewById(R.id.alertBalesCount);

        alertPName.setText(productName);
        alertBalesCount.setText("Current: " + currentBales + " Bales");

        AlertDialog.Builder alert_builder = new AlertDialog.Builder(getActivity());
        alert_builder.setView(alertDiag);
        AlertDialog alertDialog = alert_builder.create();
        alertDialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        alertDialog.show();

        cancelBtn.setOnClickListener(v -> alertDialog.dismiss());

        confirmBtn.setOnClickListener(v -> {
            String qtyStr = quantity.getText().toString();
            if (!qtyStr.isEmpty()) {
                int balesToAdd = Integer.parseInt(qtyStr);
                if (balesToAdd > 0) {
                    int newBales = currentBales + balesToAdd;
                    boolean success = dbHelper.addBales(productName, unitsPerBale, newBales);

                    if (success) {
                        Toast.makeText(getContext(), balesToAdd + " bales added to " + productName,
                                Toast.LENGTH_SHORT).show();
                        // Reload products and refresh
                        loadAllProducts();
                        filterProducts(searchView.getQuery().toString());
                        refreshTotals();
                        alertDialog.dismiss();
                    } else {
                        Toast.makeText(getContext(), "Failed to update database",
                                Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getContext(), "Please enter a valid quantity",
                            Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(getContext(), "Please enter quantity", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Enhanced sell method that automatically converts bales to units when needed
     */
    private void sellUnitsWithBaleConversion(String productName, int unitsPerBale,
                                             int currentBales, int currentLooseUnits,
                                             int unitsToSell) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        try {
            int totalAvailableUnits = (currentBales * unitsPerBale) + currentLooseUnits;

            if (unitsToSell > totalAvailableUnits) {
                Toast.makeText(getContext(), "Not enough stock! Available: " + totalAvailableUnits + " units",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            int newLooseUnits = currentLooseUnits;
            int newBales = currentBales;

            if (unitsToSell <= currentLooseUnits) {
                // Case 1: Enough loose units - just deduct from loose units
                newLooseUnits = currentLooseUnits - unitsToSell;
            } else {
                // Case 2: Need to take from bales
                int unitsNeededFromBales = unitsToSell - currentLooseUnits;
                int balesToBreak = (int) Math.ceil((double) unitsNeededFromBales / unitsPerBale);

                if (balesToBreak > currentBales) {
                    Toast.makeText(getContext(), "Not enough bales to fulfill order!",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                // Calculate new values
                int unitsFromBrokenBales = balesToBreak * unitsPerBale;
                newBales = currentBales - balesToBreak;
                newLooseUnits = (currentLooseUnits + unitsFromBrokenBales) - unitsToSell;
            }

            // Update database
            ContentValues values = new ContentValues();
            values.put("number_of_bales", newBales);
            values.put("loose_units", newLooseUnits);

            String whereClause = "product_name = ? AND units_per_bale = ?";
            String[] whereArgs = new String[]{productName, String.valueOf(unitsPerBale)};

            int rowsAffected = db.update("stock_items", values, whereClause, whereArgs);
            @SuppressLint({"NewApi", "LocalSuppress"}) String date = LocalDate.now().toString();
            ContentValues contentValues = new ContentValues();
            contentValues.put("product_name", productName);
            contentValues.put("quantity", newLooseUnits + " Units");
            contentValues.put("date_sold", date);

            long insertion = db.insert("sold_stock", null, contentValues);
            if(insertion > 0){
                Toast.makeText(getContext(), "Added to Sold Items", Toast.LENGTH_SHORT).show();
            } else{
                Toast.makeText(getContext(), "Failed to Add Sold Items", Toast.LENGTH_SHORT).show();
            }

            if (rowsAffected > 0) {
                String message;
                if (unitsToSell <= currentLooseUnits) {
                    message = unitsToSell + " units sold from " + productName;
                } else {
                    int balesUsed = (int) Math.ceil((double)(unitsToSell - currentLooseUnits) / unitsPerBale);
                    message = unitsToSell + " units sold from " + productName +
                            " (used " + balesUsed + " bale" + (balesUsed > 1 ? "s" : "") + ")";
                }
                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();

                // Refresh data
                loadAllProducts();
                filterProducts(searchView.getQuery().toString());
                refreshTotals();
            } else {
                Toast.makeText(getContext(), "Failed to update database", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Error processing sale", Toast.LENGTH_SHORT).show();
        } finally {
        }
    }

    private void showSellDialog(String productName, int unitsPerBale, int currentBales, int currentLooseUnits) {
        LayoutInflater inflater = getLayoutInflater();
        View sellDiag = inflater.inflate(R.layout.sell_dialog_box, null);

        LinearLayout unitBtn = sellDiag.findViewById(R.id.sellByUnit);
        LinearLayout baleBtn = sellDiag.findViewById(R.id.sellByBale);
        TextView alertPName = sellDiag.findViewById(R.id.alertPName);
        TextView alertStockCount = sellDiag.findViewById(R.id.alertStockCount);
        TextInputEditText quantity = sellDiag.findViewById(R.id.quantity);
        MaterialButton cancelBtn = sellDiag.findViewById(R.id.restockCancelBtn);
        MaterialButton confirmBtn = sellDiag.findViewById(R.id.confirmRestockBtn);

        alertPName.setText(productName);
        alertStockCount.setText("Bales: " + currentBales + " | Units: " + currentLooseUnits +
                "\nTotal Units: " + ((currentBales * unitsPerBale) + currentLooseUnits));

        final boolean[] isSellByBale = {true}; // Default to sell by bale

        // Set initial active state
        baleBtn.setBackground(getContext().getDrawable(R.drawable.sell_product_background_active));
        unitBtn.setBackground(getContext().getDrawable(R.drawable.sell_product_background));

        unitBtn.setOnClickListener(v -> {
            isSellByBale[0] = false;
            unitBtn.setBackground(getContext().getDrawable(R.drawable.sell_product_background_active));
            baleBtn.setBackground(getContext().getDrawable(R.drawable.sell_product_background));
        });

        baleBtn.setOnClickListener(v -> {
            isSellByBale[0] = true;
            baleBtn.setBackground(getContext().getDrawable(R.drawable.sell_product_background_active));
            unitBtn.setBackground(getContext().getDrawable(R.drawable.sell_product_background));
        });

        AlertDialog.Builder alert_builder = new AlertDialog.Builder(getContext());
        alert_builder.setView(sellDiag);
        AlertDialog alertDialog = alert_builder.create();
        alertDialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        alertDialog.show();

        cancelBtn.setOnClickListener(v -> alertDialog.dismiss());

        confirmBtn.setOnClickListener(v -> {
            String qtyStr = quantity.getText().toString();
            if (!qtyStr.isEmpty()) {
                int qty = Integer.parseInt(qtyStr);
                if (qty > 0) {
                    if (isSellByBale[0]) {
                        // Sell by bale - original logic
                        if (qty <= currentBales) {
                            boolean success = dbHelper.sellBales(productName, unitsPerBale, qty);
                            if (success) {
                                Toast.makeText(getContext(), qty + " bales sold from " + productName,
                                        Toast.LENGTH_SHORT).show();
                                loadAllProducts();
                                filterProducts(searchView.getQuery().toString());
                                //Inset data To the sold stock table
                                String pName = alertPName.getText().toString();
                                @SuppressLint({"NewApi", "LocalSuppress"}) String date = LocalDate.now().toString();
                                @SuppressLint({"NewApi", "LocalSuppress"}) String time = LocalTime.now().toString();
                                ContentValues contentValues = new ContentValues();
                                contentValues.put("product_name", pName);
                                contentValues.put("quantity", quantity.getText() + " Bales");
                                contentValues.put("date_sold", date);
                                contentValues.put("time", time);

                                long insertion = db.insert("sold_stock", null, contentValues);
                                if(insertion > 0){
                                    Toast.makeText(getContext(), "Added to Sold Items", Toast.LENGTH_SHORT).show();
                                } else{
                                    Toast.makeText(getContext(), "Failed to Add Sold Items", Toast.LENGTH_SHORT).show();
                                }
                                refreshTotals();
                                alertDialog.dismiss();
                            } else {
                                Toast.makeText(getContext(), "Failed to update database",
                                        Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(getContext(), "Not enough bales in stock!",
                                    Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        // Sell by unit - WITH BALE CONVERSION
                        alertDialog.dismiss(); // Close dialog first
                        sellUnitsWithBaleConversion(productName, unitsPerBale,
                                currentBales, currentLooseUnits, qty);
                    }
                } else {
                    Toast.makeText(getContext(), "Please enter a valid quantity",
                            Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(getContext(), "Please enter quantity", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        rootView = inflater.inflate(R.layout.fragment_view_stock, container, false);
        datatable = rootView.findViewById(R.id.dataTable);

        dbHelper = new DBHelper(getContext(), DBHelper.dbName, null, DBHelper.dbVersion);
        db = dbHelper.getWritableDatabase();

        // Load all products into memory
        loadAllProducts();

        // Set initial totals
        refreshTotals();

        // Populate the table
        refreshDataTable();

        // Setup search view
        searchView = rootView.findViewById(R.id.searchView);
        searchView.setQueryHint("Search by product name...");
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextChange(String s) {
                filterProducts(s);
                return true;
            }

            @Override
            public boolean onQueryTextSubmit(String s) {
                filterProducts(s);
                return false;
            }
        });
        return rootView;
    }
}