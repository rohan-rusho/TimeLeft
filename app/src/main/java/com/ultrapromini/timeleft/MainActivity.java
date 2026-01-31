package com.ultrapromini.timeleft;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextTimeUsed, editTextTimeTotal;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textTimeLeftResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTimeUsed = findViewById(R.id.editTextTimeUsed);
        editTextTimeTotal = findViewById(R.id.editTextTimeTotal);
        btnCalculate = findViewById(R.id.btnCalculateTimeLeft);
        btnCopy = findViewById(R.id.btnCopyTimeLeft);
        btnShare = findViewById(R.id.btnShareTimeLeft);
        btnReset = findViewById(R.id.btnResetTimeLeft);
        resultCard = findViewById(R.id.resultCardTimeLeft);
        textTimeLeftResult = findViewById(R.id.textTimeLeftResult);

        resultCard.setVisibility(View.VISIBLE);
        textTimeLeftResult.setText("Remaining time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateTimeLeft();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateTimeLeft() {
        String usedStr = editTextTimeUsed.getText().toString().trim();
        String totalStr = editTextTimeTotal.getText().toString().trim();

        if (usedStr.isEmpty() || totalStr.isEmpty()) {
            Toast.makeText(this, "Enter used and total time.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double used = Double.parseDouble(usedStr);
            double total = Double.parseDouble(totalStr);

            if (used < 0 || total <= 0) {
                resultText = "Used time must be non-negative, total time must be positive.";
            } else if (used > total) {
                resultText = "Used time can't exceed total time.";
            } else {
                double left = total - used;
                resultText = String.format("Remaining time: %.2f\nUsed: %.2f\nTotal: %.2f", left, used, total);
            }
            textTimeLeftResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("TimeLeft Result", resultText);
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
        editTextTimeUsed.setText("");
        editTextTimeTotal.setText("");
        resultText = "";
        textTimeLeftResult.setText("Remaining time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}