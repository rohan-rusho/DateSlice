package com.garbage.app.garbage;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.app.DatePickerDialog;
import java.util.Calendar;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeParseException;

public class MainActivity extends AppCompatActivity {

    private EditText inputStartDate, inputEndDate;
    private AppCompatButton btnCalculateMiddle, btnCopyMiddle, btnShareMiddle, btnResetMiddle;
    private CardView resultCardMiddleDate;
    private TextView textMiddleResult;
    private String middleResultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputStartDate = findViewById(R.id.inputStartDate);
        inputEndDate = findViewById(R.id.inputEndDate);
        btnCalculateMiddle = findViewById(R.id.btnCalculateMiddle);
        btnCopyMiddle = findViewById(R.id.btnCopyMiddle);
        btnShareMiddle = findViewById(R.id.btnShareMiddle);
        btnResetMiddle = findViewById(R.id.btnResetMiddle);
        resultCardMiddleDate = findViewById(R.id.resultCardMiddleDate);
        textMiddleResult = findViewById(R.id.textMiddleResult);

        inputStartDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker(inputStartDate);
            }
        });

        inputEndDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker(inputEndDate);
            }
        });

        btnCalculateMiddle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateMiddleDate();
            }
        });

        btnCopyMiddle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyMiddleResult();
            }
        });

        btnShareMiddle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareMiddleResult();
            }
        });

        btnResetMiddle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetAll();
            }
        });
    }

    private void showDatePicker(final EditText targetField) {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(android.widget.DatePicker view, int year, int month, int dayOfMonth) {
                        String pickedDate = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
                        targetField.setText(pickedDate);
                    }
                }, year, month, day);

        datePickerDialog.show();
    }

    private void calculateMiddleDate() {
        String startDateStr = inputStartDate.getText().toString().trim();
        String endDateStr = inputEndDate.getText().toString().trim();

        if (TextUtils.isEmpty(startDateStr) || TextUtils.isEmpty(endDateStr)) {
            Toast.makeText(this, "Please pick both start and end dates", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate startDate = LocalDate.parse(startDateStr, formatter);
            LocalDate endDate = LocalDate.parse(endDateStr, formatter);

            if (endDate.isBefore(startDate)) {
                Toast.makeText(this, "End date cannot be before start date", Toast.LENGTH_SHORT).show();
                return;
            }

            long daysBetween = ChronoUnit.DAYS.between(startDate, endDate);
            LocalDate middleDate = startDate.plusDays(daysBetween / 2);

            middleResultText = String.format(
                    "Middle date between %s and %s is:\n%s",
                    startDate.toString(), endDate.toString(), middleDate.toString()
            );
            textMiddleResult.setText(middleResultText);
            resultCardMiddleDate.setVisibility(View.VISIBLE);
            btnCopyMiddle.setVisibility(View.VISIBLE);
            btnShareMiddle.setVisibility(View.VISIBLE);
        } catch (DateTimeParseException e) {
            Toast.makeText(this, "Invalid date format. Use YYYY-MM-DD.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyMiddleResult() {
        if (!TextUtils.isEmpty(middleResultText)) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Middle Date Result", middleResultText);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Result copied to clipboard", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareMiddleResult() {
        if (!TextUtils.isEmpty(middleResultText)) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, middleResultText);
            startActivity(Intent.createChooser(shareIntent, "Share Middle Date Result"));
        }
    }

    private void resetAll() {
        inputStartDate.setText("");
        inputEndDate.setText("");
        resultCardMiddleDate.setVisibility(View.GONE);
        btnCopyMiddle.setVisibility(View.GONE);
        btnShareMiddle.setVisibility(View.GONE);
        middleResultText = "";
    }
}