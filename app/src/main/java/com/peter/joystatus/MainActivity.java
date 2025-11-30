package com.peter.joystatus;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextOldPrice, editTextInflation;
    private AppCompatButton btnCalc, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textMoneyPastResult;
    private String resultText = "";

    DecimalFormat format = new DecimalFormat("#,##0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextOldPrice = findViewById(R.id.editTextOldPrice);
        editTextInflation = findViewById(R.id.editTextInflation);
        btnCalc = findViewById(R.id.btnCalculateMoneyPast);
        btnCopy = findViewById(R.id.btnCopyMoneyPast);
        btnShare = findViewById(R.id.btnShareMoneyPast);
        btnReset = findViewById(R.id.btnResetMoneyPast);
        resultCard = findViewById(R.id.resultCardMoneyPast);
        textMoneyPastResult = findViewById(R.id.textMoneyPastResult);

        resultCard.setVisibility(View.VISIBLE);
        textMoneyPastResult.setText("Today's equivalent value will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateTodayValue();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void calculateTodayValue() {
        String oldStr = editTextOldPrice.getText().toString().trim();
        String rateStr = editTextInflation.getText().toString().trim();

        if (oldStr.isEmpty() || rateStr.isEmpty()) {
            Toast.makeText(this, "Enter both old price and inflation rate.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            double oldPrice = Double.parseDouble(oldStr);
            double rate = Double.parseDouble(rateStr);

            if (oldPrice <= 0) {
                Toast.makeText(this, "Old price must be positive.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Assume rate is in percent and effect is for one period/year: Value_today = old * (1 + rate/100)
            double today = oldPrice * (1 + rate / 100.0);
            resultText = "Today's equivalent: " + format.format(today);

            textMoneyPastResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
            // Do not clear input!
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("MoneyPast Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextOldPrice.setText("");
        editTextInflation.setText("");
        resultText = "";
        textMoneyPastResult.setText("Today's equivalent value will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}