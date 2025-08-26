package com.example.expensetracker;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    public interface OnTransactionClickListener {
        void onEdit(Transaction transaction, int position);
        void onDelete(Transaction transaction, int position);
    }

    private Context context;
    private ArrayList<Transaction> transactionList;
    private OnTransactionClickListener listener;

    public TransactionAdapter(Context context, ArrayList<Transaction> transactionList, OnTransactionClickListener listener) {
        this.context = context;
        this.transactionList = transactionList;
        this.listener = listener;
        // enable stable ids for smoother animations
        setHasStableIds(true);
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        Transaction t = transactionList.get(position);

        holder.title.setText(t.getNote());
        holder.amount.setText("₹ " + String.format("%.2f", t.getAmount()));
        holder.type.setText(t.getType());
        holder.dateTime.setText(t.getDateTime());
        holder.category.setText(t.getCategory());

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(t, position);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(t, position);
        });
    }

    @Override
    public int getItemCount() {
        return transactionList.size();
    }

    @Override
    public long getItemId(int position) {
        // stable id for animations
        return transactionList.get(position).getId();
    }

    class TransactionViewHolder extends RecyclerView.ViewHolder {
        TextView title, amount, type, dateTime, category;
        ImageButton btnEdit, btnDelete;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvNote);
            amount = itemView.findViewById(R.id.tvAmount);
            type = itemView.findViewById(R.id.tvType);
            dateTime = itemView.findViewById(R.id.tvDateTime);
            category = itemView.findViewById(R.id.tvCategory);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
