package com.example.a221184ariatnashrileriarruan.model;

import androidx.annotation.NonNull;

import java.io.Serializable;

public class Book implements Serializable {
    private int id;
    private String judul;
    private String pengarang;
    private String penerbit;
    private int tahunTerbit;
    private String isbn;
    private String kategori;
    private int stok;
    private String deskripsi;
    private String createdAt;
    private String updatedAt;

    // Constructor kosong
    public Book() {
    }

    // Constructor untuk create buku baru (tanpa ID)
    public Book(String judul, String pengarang, String penerbit, int tahunTerbit,
                String isbn, String kategori, int stok, String deskripsi) {
        this.judul = judul;
        this.pengarang = pengarang;
        this.penerbit = penerbit;
        this.tahunTerbit = tahunTerbit;
        this.isbn = isbn;
        this.kategori = kategori;
        this.stok = stok;
        this.deskripsi = deskripsi;
    }

    // Constructor lengkap dengan ID (untuk data dari database)
    public Book(int id, String judul, String pengarang, String penerbit, int tahunTerbit,
                String isbn, String kategori, int stok, String deskripsi, String createdAt, String updatedAt) {
        this.id = id;
        this.judul = judul;
        this.pengarang = pengarang;
        this.penerbit = penerbit;
        this.tahunTerbit = tahunTerbit;
        this.isbn = isbn;
        this.kategori = kategori;
        this.stok = stok;
        this.deskripsi = deskripsi;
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

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getPengarang() {
        return pengarang;
    }

    public void setPengarang(String pengarang) {
        this.pengarang = pengarang;
    }

    public String getPenerbit() {
        return penerbit;
    }

    public void setPenerbit(String penerbit) {
        this.penerbit = penerbit;
    }

    public int getTahunTerbit() {
        return tahunTerbit;
    }

    public void setTahunTerbit(int tahunTerbit) {
        this.tahunTerbit = tahunTerbit;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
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

    // Method untuk mengecek apakah buku tersedia untuk dipinjam
    public boolean isAvailable() {
        return stok > 0;
    }

    // Method untuk mengurangi stok ketika buku dipinjam
    public void borrowBook() {
        if (stok > 0) {
            stok--;
        }
    }

    // Method untuk menambah stok ketika buku dikembalikan
    public void returnBook() {
        stok++;
    }

    @NonNull
    @Override
    public String toString() {
        return "Book{" +
                "id=" + id +
                ", judul='" + judul + '\'' +
                ", pengarang='" + pengarang + '\'' +
                ", penerbit='" + penerbit + '\'' +
                ", tahunTerbit=" + tahunTerbit +
                ", isbn='" + isbn + '\'' +
                ", kategori='" + kategori + '\'' +
                ", stok=" + stok +
                ", createdAt='" + createdAt + '\'' +
                ", updatedAt='" + updatedAt + '\'' +
                '}';
    }
}