package com.example.q1_currencyconverter;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class MainActivity extends AppCompatActivity {

    // Global variables for UI elements
    private EditText userInputAmount;
    private Spinner currencySelector;
    private TextView finalResultView;
    private Button btnCalculate, btnThemeSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Linking UI components with Java code
        userInputAmount = findViewById(R.id.userInputAmount);
        currencySelector = findViewById(R.id.currencySelector);
        finalResultView = findViewById(R.id.finalResultView);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnThemeSwitch = findViewById(R.id.btnThemeSwitch);

        // Setting up the Spinner with currency options
        String[] myCurrencies = {"USD (Dollar)", "EUR (Euro)", "JPY (Yen)"};
        ArrayAdapter<String> myAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, myCurrencies);
        currencySelector.setAdapter(myAdapter);

        // Conversion logic on button click
        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String inputStr = userInputAmount.getText().toString();

                if (!inputStr.isEmpty()) {
                    double inrValue = Double.parseDouble(inputStr);
                    double output = 0;
                    String choice = currencySelector.getSelectedItem().toString();

                    if (choice.contains("USD")) {
                        output = inrValue * 0.012;
                    } else if (choice.contains("EUR")) {
                        output = inrValue * 0.011;
                    } else if (choice.contains("JPY")) {
                        output = inrValue * 1.83;
                    }
                    // Displaying the final result
                    finalResultView.setText("Converted: " + String.format("%.2f", output));
                } else {
                    Toast.makeText(MainActivity.this, "Please enter an amount", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Theme toggle feature
        btnThemeSwitch.setOnClickListener(v -> {
            if (AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            }
        });
    }
}