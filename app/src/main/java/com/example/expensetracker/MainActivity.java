package com.example.expensetracker;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements TransactionAdapter.OnTransactionClickListener {

    RecyclerView recyclerView;
    TransactionAdapter adapter;
    ArrayList<Transaction> transactionList;
    DBHelper dbHelper;

    TextView tvTotalIncome, tvTotalExpense;
    Button btnAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        tvTotalIncome = findViewById(R.id.tvTotalIncome);
        tvTotalExpense = findViewById(R.id.tvTotalExpense);
        btnAdd = findViewById(R.id.btnAdd);

        dbHelper = new DBHelper(this);
        transactionList = new ArrayList<>();

        adapter = new TransactionAdapter(this, transactionList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setItemAnimator(new DefaultItemAnimator()); // Enable animation
        recyclerView.setAdapter(adapter);

        loadTransactions();

        // Add transaction button
        btnAdd.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AddTransactionActivity.class)));

        // Swipe to delete
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder,
                                  RecyclerView.ViewHolder target) {
                return false; // No move
            }

            @Override
            public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Transaction transaction = transactionList.get(position);

                // Delete from DB
                dbHelper.deleteTransaction(transaction.getId());

                // Remove from list with animation
                transactionList.remove(position);
                adapter.notifyItemRemoved(position);

                // Update totals
                calculateTotals();
            }
        });
        itemTouchHelper.attachToRecyclerView(recyclerView);
    }

    // Load transactions from DB
    private void loadTransactions() {
        transactionList.clear();

        Cursor cursor = dbHelper.getAllTransactions();
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    long id = cursor.getLong(cursor.getColumnIndexOrThrow("_id"));
                    String type = cursor.getString(cursor.getColumnIndexOrThrow("type"));
                    double amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"));
                    String category = cursor.getString(cursor.getColumnIndexOrThrow("category"));
                    String note = cursor.getString(cursor.getColumnIndexOrThrow("note"));
                    String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));

                    Transaction transaction = new Transaction(id, type, amount, category, note, date);
                    transactionList.add(transaction);
                } while (cursor.moveToNext());
            }
            cursor.close();
        }

        adapter.notifyDataSetChanged();
        calculateTotals();
    }

    // Calculate totals
    private void calculateTotals() {
        double income = 0, expense = 0;

        for (Transaction t : transactionList) {
            if (t.getType().equalsIgnoreCase("Income")) {
                income += t.getAmount();
            } else if (t.getType().equalsIgnoreCase("Expense")) {
                expense += t.getAmount();
            }
        }

        tvTotalIncome.setText("Income: ₹" + String.format("%.2f", income));
        tvTotalExpense.setText("Expense: ₹" + String.format("%.2f", expense));
    }

    // Edit button clicked
    @Override
    public void onEdit(Transaction transaction, int position) {
        Intent intent = new Intent(MainActivity.this, EditTransactionActivity.class);
        intent.putExtra("id", transaction.getId());
        startActivity(intent);
    }

    // Delete button clicked
    @Override
    public void onDelete(Transaction transaction, int position) {
        dbHelper.deleteTransaction(transaction.getId());
        transactionList.remove(position);
        adapter.notifyItemRemoved(position);
        calculateTotals();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTransactions();
    }
}
