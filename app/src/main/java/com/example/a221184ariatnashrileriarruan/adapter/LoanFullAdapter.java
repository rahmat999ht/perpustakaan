package com.example.a221184ariatnashrileriarruan.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a221184ariatnashrileriarruan.R;
import com.example.a221184ariatnashrileriarruan.model.Loan;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LoanFullAdapter extends RecyclerView.Adapter<LoanFullAdapter.LoanViewHolder> {

    private List<Loan> loans = new ArrayList<>();
    private SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

    // Method ini yang dibutuhkan di Activity
    public void updateLoans(List<Loan> newLoans) {
        this.loans.clear();
        this.loans.addAll(newLoans);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LoanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recent_loan, parent, false);
        return new LoanViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LoanViewHolder holder, int position) {
        Loan loan = loans.get(position);
        holder.bind(loan);
    }

    @Override
    public int getItemCount() {
        return loans.size();
    }

    class LoanViewHolder extends RecyclerView.ViewHolder {
        private TextView tvBookTitle;
        private TextView tvUserName;
        private TextView tvLoanDate;
        private TextView tvStatus;
        private TextView tvDueDate;

        public LoanViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBookTitle = itemView.findViewById(R.id.tv_book_title);
            tvUserName = itemView.findViewById(R.id.tv_user_name);
            tvLoanDate = itemView.findViewById(R.id.tv_loan_date);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvDueDate = itemView.findViewById(R.id.tv_due_date);
        }

        public void bind(Loan loan) {
            // Set book title and author
            String bookInfo = "";
            if (loan.getBookTitle() != null && !loan.getBookTitle().isEmpty()) {
                bookInfo = loan.getBookTitle();
                if (loan.getBookAuthor() != null && !loan.getBookAuthor().isEmpty()) {
                    bookInfo += " - " + loan.getBookAuthor();
                }
            } else {
                bookInfo = "Buku ID: " + loan.getBookId();
            }
            tvBookTitle.setText(bookInfo);

            // Set user name
            if (loan.getUserFullName() != null && !loan.getUserFullName().isEmpty()) {
                tvUserName.setText(loan.getUserFullName());
            } else {
                tvUserName.setText("User ID: " + loan.getUserId());
            }

            // Set loan date
            String loanDate = formatDate(loan.getTanggalPinjam());
            tvLoanDate.setText("Dipinjam: " + loanDate);

            // Set status with color
            String status = loan.getStatus();
            tvStatus.setText(getStatusText(status));
            tvStatus.setTextColor(getStatusColor(status));

            // Set due date info
            if (loan.isBorrowed()) {
                String dueDate = formatDate(loan.getTanggalKembali());
                tvDueDate.setText("Jatuh tempo: " + dueDate);
                tvDueDate.setVisibility(View.VISIBLE);

                if (isOverdue(loan.getTanggalKembali())) {
                    tvDueDate.setTextColor(Color.parseColor("#E74C3C"));
                } else {
                    tvDueDate.setTextColor(Color.parseColor("#7F8C8D")); // Reset color
                }
            } else if (loan.isReturned() && loan.getTanggalDikembalikan() != null) {
                String returnDate = formatDate(loan.getTanggalDikembalikan());
                tvDueDate.setText("Dikembalikan: " + returnDate);
                tvDueDate.setVisibility(View.VISIBLE);
                tvDueDate.setTextColor(Color.parseColor("#27AE60"));
            } else {
                tvDueDate.setVisibility(View.GONE);
            }
        }

        private String formatDate(String dateString) {
            if (dateString == null || dateString.isEmpty()) {
                return "-";
            }

            try {
                Date date = inputFormat.parse(dateString);
                return outputFormat.format(date);
            } catch (ParseException e) {
                return dateString;
            }
        }

        private String getStatusText(String status) {
            switch (status) {
                case Loan.STATUS_DIPINJAM:
                    return "Dipinjam";
                case Loan.STATUS_DIKEMBALIKAN:
                    return "Dikembalikan";
                case Loan.STATUS_TERLAMBAT:
                    return "Terlambat";
                default:
                    return status;
            }
        }

        private int getStatusColor(String status) {
            switch (status) {
                case Loan.STATUS_DIPINJAM:
                    return Color.parseColor("#F39C12");
                case Loan.STATUS_DIKEMBALIKAN:
                    return Color.parseColor("#27AE60");
                case Loan.STATUS_TERLAMBAT:
                    return Color.parseColor("#E74C3C");
                default:
                    return Color.parseColor("#7F8C8D");
            }
        }

        private boolean isOverdue(String dueDateString) {
            if (dueDateString == null || dueDateString.isEmpty()) {
                return false;
            }

            try {
                Date dueDate = inputFormat.parse(dueDateString);
                Date currentDate = new Date();
                return currentDate.after(dueDate);
            } catch (ParseException e) {
                return false;
            }
        }
    }
}