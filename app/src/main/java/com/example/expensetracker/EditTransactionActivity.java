package com.example.expensetracker;

import android.content.DialogInterface;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.database.Cursor;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EditTransactionActivity extends AppCompatActivity {

    Spinner spinnerType;
    EditText etAmount, etCategory, etNote;
    Button btnUpdate, btnDelete;
    DBHelper dbHelper;
    long id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_transaction);

        spinnerType = findViewById(R.id.spinnerType);
        etAmount = findViewById(R.id.etAmount);
        etCategory = findViewById(R.id.etCategory);
        etNote = findViewById(R.id.etNote);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        dbHelper = new DBHelper(this);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new String[]{"Expense", "Income"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(adapter);

        // Get data from Intent
        id = getIntent().getLongExtra("id", -1);
        if (id == -1) {
            Toast.makeText(this, "Invalid transaction", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load from DB (more reliable)
        Cursor c = dbHelper.getTransactionById(id);
        if (c != null && c.moveToFirst()) {
            String type = c.getString(c.getColumnIndexOrThrow("type"));
            double amount = c.getDouble(c.getColumnIndexOrThrow("amount"));
            String category = c.getString(c.getColumnIndexOrThrow("category"));
            String note = c.getString(c.getColumnIndexOrThrow("note"));
            // date can be shown but not editable in this example
            String date = c.getString(c.getColumnIndexOrThrow("date"));

            // set values
            spinnerType.setSelection(type.equalsIgnoreCase("Income") ? 1 : 0);
            etAmount.setText(String.valueOf(amount));
            etCategory.setText(category);
            etNote.setText(note);

            c.close();
        }

        btnUpdate.setOnClickListener(v -> {
            String type = spinnerType.getSelectedItem().toString();
            String amountStr = etAmount.getText().toString().trim();
            String category = etCategory.getText().toString().trim();
            String note = etNote.getText().toString().trim();

            if (amountStr.isEmpty()) {
                etAmount.setError("Enter amount");
                return;
            }
            double amount = Double.parseDouble(amountStr);
            String dateTime = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

            boolean ok = dbHelper.updateTransaction(id, type, amount, category, note, dateTime);
            if (ok) {
                Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
            }
        });

        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete")
                    .setMessage("Delete this transaction?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        boolean ok = dbHelper.deleteTransaction(id);
                        if (ok) {
                            Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }
}
