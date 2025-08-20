package com.example.a221184ariatnashrileriarruan.model;

import androidx.annotation.NonNull;
import java.util.Objects;

public class Loan {
    // Status constants
    public static final String STATUS_DIPINJAM = "dipinjam";
    public static final String STATUS_DIKEMBALIKAN = "dikembalikan";
    public static final String STATUS_TERLAMBAT = "terlambat";

    private int id;
    private int userId;
    private int bookId;
    private String tanggalPinjam;
    private String tanggalKembali; // Due date
    private String tanggalDikembalikan; // Actual return date
    private String status;
    private double denda;
    private String catatan;
    private String createdAt;
    private String updatedAt;

    // Additional fields for detailed information (JOIN results)
    private String userFullName;
    private String bookTitle;
    private String bookAuthor;

    // Constructor kosong
    public Loan() {
    }

    // Constructor untuk create loan baru (tanpa ID)
    public Loan(int userId, int bookId, String tanggalPinjam, String tanggalKembali, String status) {
        this.userId = userId;
        this.bookId = bookId;
        this.tanggalPinjam = tanggalPinjam;
        this.tanggalKembali = tanggalKembali;
        this.status = status;
        this.denda = 0.0;
    }

    // Constructor lengkap dengan ID (untuk data dari database)
    public Loan(int id, int userId, int bookId, String tanggalPinjam, String tanggalKembali,
                String tanggalDikembalikan, String status, double denda, String catatan,
                String createdAt, String updatedAt) {
        this.id = id;
        this.userId = userId;
        this.bookId = bookId;
        this.tanggalPinjam = tanggalPinjam;
        this.tanggalKembali = tanggalKembali;
        this.tanggalDikembalikan = tanggalDikembalikan;
        this.status = status;
        this.denda = denda;
        this.catatan = catatan;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getter dan Setter
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public String getTanggalPinjam() {
        return tanggalPinjam;
    }

    public void setTanggalPinjam(String tanggalPinjam) {
        this.tanggalPinjam = tanggalPinjam;
    }

    public String getTanggalKembali() {
        return tanggalKembali;
    }

    public void setTanggalKembali(String tanggalKembali) {
        this.tanggalKembali = tanggalKembali;
    }

    public String getTanggalDikembalikan() {
        return tanggalDikembalikan;
    }

    public void setTanggalDikembalikan(String tanggalDikembalikan) {
        this.tanggalDikembalikan = tanggalDikembalikan;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getDenda() {
        return denda;
    }

    public void setDenda(double denda) {
        this.denda = denda;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Additional fields getter dan setter
    public String getUserFullName() {
        return userFullName;
    }

    public void setUserFullName(String userFullName) {
        this.userFullName = userFullName;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public String getBookAuthor() {
        return bookAuthor;
    }

    public void setBookAuthor(String bookAuthor) {
        this.bookAuthor = bookAuthor;
    }

    // Utility methods
    public boolean isBorrowed() {
        return STATUS_DIPINJAM.equals(status);
    }

    public boolean isReturned() {
        return STATUS_DIKEMBALIKAN.equals(status) || STATUS_TERLAMBAT.equals(status);
    }

    public boolean isOverdue() {
        return STATUS_TERLAMBAT.equals(status);
    }

    public boolean hasFine() {
        return denda > 0;
    }

    // equals() method - PENTING untuk DiffUtil
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Loan loan = (Loan) obj;

        return id == loan.id &&
                userId == loan.userId &&
                bookId == loan.bookId &&
                Double.compare(loan.denda, denda) == 0 &&
                Objects.equals(tanggalPinjam, loan.tanggalPinjam) &&
                Objects.equals(tanggalKembali, loan.tanggalKembali) &&
                Objects.equals(tanggalDikembalikan, loan.tanggalDikembalikan) &&
                Objects.equals(status, loan.status) &&
                Objects.equals(catatan, loan.catatan) &&
                Objects.equals(createdAt, loan.createdAt) &&
                Objects.equals(updatedAt, loan.updatedAt) &&
                Objects.equals(userFullName, loan.userFullName) &&
                Objects.equals(bookTitle, loan.bookTitle) &&
                Objects.equals(bookAuthor, loan.bookAuthor);
    }

    // hashCode() method - PENTING untuk equals() contract
    @Override
    public int hashCode() {
        return Objects.hash(id, userId, bookId, tanggalPinjam, tanggalKembali,
                tanggalDikembalikan, status, denda, catatan, createdAt, updatedAt,
                userFullName, bookTitle, bookAuthor);
    }

    @NonNull
    @Override
    public String toString() {
        return "Loan{" +
                "id=" + id +
                ", userId=" + userId +
                ", bookId=" + bookId +
                ", tanggalPinjam='" + tanggalPinjam + '\'' +
                ", tanggalKembali='" + tanggalKembali + '\'' +
                ", tanggalDikembalikan='" + tanggalDikembalikan + '\'' +
                ", status='" + status + '\'' +
                ", denda=" + denda +
                ", catatan='" + catatan + '\'' +
                ", createdAt='" + createdAt + '\'' +
                ", updatedAt='" + updatedAt + '\'' +
                ", userFullName='" + userFullName + '\'' +
                ", bookTitle='" + bookTitle + '\'' +
                ", bookAuthor='" + bookAuthor + '\'' +
                '}';
    }
}