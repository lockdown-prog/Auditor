package com.example.auditor;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link AddProductFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class AddProductFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    MaterialButton clearBtn, addProductBtn;
    TextInputEditText productName, unitsPerBale, numberOfBales, looseUnits, costPerUnit, unitSellingPrice
            , baleSellingPrice, wholesalePrice;
    TextView summary, header1, textView2, textView3, textView4, textView5, textView6
            , textView7, textView8, textView9;
    FrameLayout frameLayout;

    public AddProductFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment AddProductFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static AddProductFragment newInstance(String param1, String param2) {
        AddProductFragment fragment = new AddProductFragment();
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

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View rootView = inflater.inflate(R.layout.fragment_add_product, container, false);
        //Buttons initialization
        clearBtn = rootView.findViewById(R.id.clearBtn);
        addProductBtn = rootView.findViewById(R.id.addBtn);
        frameLayout = rootView.findViewById(R.id.frameLayout);
        //Input Fields initialization
        productName = rootView.findViewById(R.id.productName);
        unitsPerBale =rootView.findViewById(R.id.unitsPerBale);
        numberOfBales = rootView.findViewById(R.id.noOfBale);
        looseUnits = rootView.findViewById(R.id.looseUnits);
        costPerUnit = rootView.findViewById(R.id.costPerUnit);
        unitSellingPrice = rootView.findViewById(R.id.unitSP);
        baleSellingPrice = rootView.findViewById(R.id.baleSP);
        wholesalePrice = rootView.findViewById(R.id.wholesalePrice);
        summary = rootView.findViewById(R.id.summary);
        //TextView initialization
        textView2 = rootView.findViewById(R.id.textView2);
        textView3 = rootView.findViewById(R.id.textView3);
        textView4 = rootView.findViewById(R.id.textView4);
        textView5 = rootView.findViewById(R.id.textView5);
        textView6 = rootView.findViewById(R.id.textView6);
        textView7 = rootView.findViewById(R.id.textView700);
        textView8 = rootView.findViewById(R.id.textView8);
        textView9 = rootView.findViewById(R.id.textView9);
        header1 = rootView.findViewById(R.id.header1);

        TextInputEditText[] inputs = { unitsPerBale, numberOfBales, looseUnits};
        //Auto Update the Summary box After every Input text change
        for(TextInputEditText input: inputs){
            input.addTextChangedListener(new TextWatcher() {
                @Override
                public void afterTextChanged(Editable editable) {

                }

                @Override
                public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                }

                @SuppressLint("NewApi")
                @Override
                public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                    int total;
                    int upb;
                    int nob;
                    int lu;
                    if(unitsPerBale.getText().isEmpty() || unitsPerBale.getText().equals("0")){
                        upb = 1;
                    } else{
                        upb = Integer.parseInt(String.valueOf(unitsPerBale.getText()));
                    }
                    if(numberOfBales.getText().isEmpty() || numberOfBales.getText().equals("0")){
                        nob = 0;
                    } else{
                        nob = Integer.parseInt(String.valueOf(numberOfBales.getText()));
                    }
                    if(looseUnits.getText().isEmpty()){
                        lu = 0;
                    } else{
                        lu = Integer.parseInt(String.valueOf(looseUnits.getText()));
                    }
                    total = (upb * nob) + lu;
                    System.out.println("This is the total: " + total + " Units per bale: " + upb + " Loose Unit: " + lu + " Number of bales: " + nob);
                    summary.setText(total + " Units(" + nob + " Bales + " + looseUnits.getText() + " Units)");
                }
            });
        }
        //Clear The Input Field
        clearBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                resetFields();
            }
        });

        //Add Products To Database
        addProductBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Getting the string Values
                String dbProductName = productName.getText().toString();
                double dbUnitPerBale = Double.parseDouble(unitsPerBale.getText().toString());
                double dbNoOfBale = Double.parseDouble((numberOfBales.getText().toString()));
                double dbLooseUnit = Double.parseDouble((looseUnits.getText().toString()));
                double dbCostPerUnit = Double.parseDouble((costPerUnit.getText().toString()));
                double dbUnitSP = Double.parseDouble((unitSellingPrice.getText().toString()));
                double dbBaleSP = Double.parseDouble((baleSellingPrice.getText().toString()));
                double dbWholesalePrice = Double.parseDouble((wholesalePrice.getText().toString()));

                // Remember to check if the Price input fields are empty

                DBHelper dbHelper = new DBHelper(getContext(), DBHelper.dbName, null, DBHelper.dbVersion);
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                //Input Filtering
                if(dbProductName == null || dbUnitPerBale <= 0 || dbCostPerUnit <= 0  || dbUnitSP <= 0
                        || dbBaleSP <= 0 || dbWholesalePrice <= 0){
                    final AlertDialog.Builder errorDiag = new AlertDialog.Builder(getContext());
                    errorDiag.setTitle("Input Error!");
                    errorDiag.setIcon(R.drawable.error);
                    errorDiag.setMessage("Empty Input Fields Or Price Inputs is 0");
                    errorDiag.setNeutralButton("Close", ((dialogInterface, i)
                            -> errorDiag.setCancelable(true)));
                    errorDiag.create();
                    errorDiag.show();
                } else{
                    if(dbNoOfBale == 0 && dbLooseUnit == 0){
                        final AlertDialog.Builder errorDiag = new AlertDialog.Builder(getContext());
                        errorDiag.setTitle("Quantity Error!");
                        errorDiag.setIcon(R.drawable.error);
                        errorDiag.setMessage("Either Bales or Loose units Value Should be greater Than 0 ");
                        errorDiag.setNeutralButton("Close", ((dialogInterface, i)
                                -> errorDiag.setCancelable(true)));
                        errorDiag.create();
                        errorDiag.show();
                    } else{
                        ContentValues contentValues = new ContentValues();
                        contentValues.put("product_name", dbProductName);
                        contentValues.put("units_per_bale", dbUnitPerBale);
                        contentValues.put("number_of_bales", dbNoOfBale);
                        contentValues.put("loose_units", dbLooseUnit);
                        contentValues.put("cost_per_unit", dbCostPerUnit);
                        contentValues.put("unit_selling_price", dbUnitSP);
                        contentValues.put("bale_selling_price", dbBaleSP);
                        contentValues.put("wholesale_price", dbWholesalePrice);
                        //Check if fields are null

                        long newRecordID = db.insert("stock_items", null, contentValues);

                        if( newRecordID != -1){
                            Toast.makeText(getContext(),  dbProductName +" Added to database",
                                    Toast.LENGTH_SHORT).show();
                            resetFields();
                        } else{
                            //Failed to add data to database
                            final AlertDialog.Builder errorDiag = new AlertDialog.Builder(getContext());
                            errorDiag.setTitle("Database Error!");
                            errorDiag.setIcon(R.drawable.error);
                            errorDiag.setMessage("Failed to add Data To The Database");
                            errorDiag.setNeutralButton("Close", ((dialogInterface, i)
                                    -> errorDiag.setCancelable(true)));
                            errorDiag.create();
                            errorDiag.show();
                        }

                        db.close();
                    }
                }

            }
        });
        return rootView;
    }

    public void resetFields(){
        productName.setText("");
        unitsPerBale.setText("20");
        numberOfBales.setText("0");
        looseUnits.setText("0");
        costPerUnit.setText("0");
        unitSellingPrice.setText("0");
        baleSellingPrice.setText("0");
        wholesalePrice.setText("0");
    }

}