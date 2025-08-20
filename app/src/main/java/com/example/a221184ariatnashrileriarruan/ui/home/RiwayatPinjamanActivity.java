package com.example.a221184ariatnashrileriarruan.ui.home;

import android.os.Bundle;
import androidx.appcompat.widget.SearchView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a221184ariatnashrileriarruan.R;
import com.example.a221184ariatnashrileriarruan.adapter.LoanFullAdapter;
import com.example.a221184ariatnashrileriarruan.model.Loan;
import com.example.a221184ariatnashrileriarruan.service.LoanService;

import java.util.ArrayList;
import java.util.List;

public class RiwayatPinjamanActivity extends AppCompatActivity {

    private LoanFullAdapter adapter;
    private final List<Loan> allLoans = new ArrayList<>(); // simpan semua data untuk search

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_riwayat_pinjaman);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        SearchView searchView = findViewById(R.id.searchView);

        adapter = new LoanFullAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // TODO: ambil data dari API / database
        loadRealData();

        // fitur search
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filter(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText);
                return true;
            }
        });
    }

    private void loadRealData() {
        LoanService loanService = new LoanService(this);
        loanService.open();

        // PENTING: Gunakan getLoansWithDetails() agar data book title dan user name ter-load
        List<Loan> loans = loanService.getLoansWithDetails(); // Bukan getAllLoans()

        allLoans.clear(); // Clear dulu sebelum add
        allLoans.addAll(loans);

        // Gunakan updateLoans() karena menggunakan RecyclerView.Adapter biasa
        adapter.updateLoans(new ArrayList<>(allLoans));

        loanService.close();
    }

    private void filter(String text) {
        List<Loan> filtered = new ArrayList<>();

        // Tambahkan null check untuk menghindari crash
        for (Loan loan : allLoans) {
            String bookTitle = loan.getBookTitle() != null ? loan.getBookTitle() : "";
            String bookAuthor = loan.getBookAuthor() != null ? loan.getBookAuthor() : "";
            String userName = loan.getUserFullName() != null ? loan.getUserFullName() : "";

            if (bookTitle.toLowerCase().contains(text.toLowerCase())
                    || bookAuthor.toLowerCase().contains(text.toLowerCase())
                    || userName.toLowerCase().contains(text.toLowerCase())) {
                filtered.add(loan);
            }
        }

        // Gunakan updateLoans() karena menggunakan RecyclerView.Adapter biasa
        adapter.updateLoans(filtered);
    }
}