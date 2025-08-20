package com.example.a221184ariatnashrileriarruan.DB;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Info
    private static final String DATABASE_NAME = "perpustakaan.db";
    private static final int DATABASE_VERSION = 3; // Updated version

    // Table Names
    public static final String TABLE_USERS = "users";
    public static final String TABLE_BOOKS = "buku";
    public static final String TABLE_LOANS = "pinjaman_buku";

    // User Table Columns
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USER_FULL_NAME = "full_name";
    public static final String COLUMN_USER_USERNAME = "username";
    public static final String COLUMN_USER_PASSWORD = "password";
    public static final String COLUMN_USER_CREATED_AT = "created_at";
    public static final String COLUMN_USER_UPDATED_AT = "updated_at";

    // Book Table Columns
    public static final String COLUMN_BOOK_ID = "id";
    public static final String COLUMN_BOOK_TITLE = "judul";
    public static final String COLUMN_BOOK_AUTHOR = "pengarang";
    public static final String COLUMN_BOOK_PUBLISHER = "penerbit";
    public static final String COLUMN_BOOK_YEAR = "tahun_terbit";
    public static final String COLUMN_BOOK_ISBN = "isbn";
    public static final String COLUMN_BOOK_CATEGORY = "kategori";
    public static final String COLUMN_BOOK_STOCK = "stok";
    public static final String COLUMN_BOOK_DESCRIPTION = "deskripsi";
    public static final String COLUMN_BOOK_CREATED_AT = "created_at";
    public static final String COLUMN_BOOK_UPDATED_AT = "updated_at";

    // Loan Table Columns
    public static final String COLUMN_LOAN_ID = "id";
    public static final String COLUMN_LOAN_USER_ID = "user_id";
    public static final String COLUMN_LOAN_BOOK_ID = "book_id";
    public static final String COLUMN_LOAN_DATE = "tanggal_pinjam";
    public static final String COLUMN_LOAN_DUE_DATE = "tanggal_kembali";
    public static final String COLUMN_LOAN_RETURN_DATE = "tanggal_dikembalikan";
    public static final String COLUMN_LOAN_STATUS = "status"; // 'dipinjam', 'dikembalikan', 'terlambat'
    public static final String COLUMN_LOAN_FINE = "denda";
    public static final String COLUMN_LOAN_NOTES = "catatan";
    public static final String COLUMN_LOAN_CREATED_AT = "created_at";
    public static final String COLUMN_LOAN_UPDATED_AT = "updated_at";

    // Create User Table SQL
    private static final String CREATE_USER_TABLE = "CREATE TABLE " + TABLE_USERS + "("
            + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_USER_FULL_NAME + " TEXT NOT NULL,"
            + COLUMN_USER_USERNAME + " TEXT NOT NULL UNIQUE,"
            + COLUMN_USER_PASSWORD + " TEXT NOT NULL,"
            + COLUMN_USER_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP,"
            + COLUMN_USER_UPDATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP"
            + ")";

    // Create Book Table SQL
    private static final String CREATE_BOOK_TABLE = "CREATE TABLE " + TABLE_BOOKS + "("
            + COLUMN_BOOK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_BOOK_TITLE + " TEXT NOT NULL,"
            + COLUMN_BOOK_AUTHOR + " TEXT NOT NULL,"
            + COLUMN_BOOK_PUBLISHER + " TEXT,"
            + COLUMN_BOOK_YEAR + " INTEGER,"
            + COLUMN_BOOK_ISBN + " TEXT UNIQUE,"
            + COLUMN_BOOK_CATEGORY + " TEXT,"
            + COLUMN_BOOK_STOCK + " INTEGER DEFAULT 0,"
            + COLUMN_BOOK_DESCRIPTION + " TEXT,"
            + COLUMN_BOOK_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP,"
            + COLUMN_BOOK_UPDATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP"
            + ")";

    // Create Loan Table SQL with Foreign Key Constraints
    private static final String CREATE_LOAN_TABLE = "CREATE TABLE " + TABLE_LOANS + "("
            + COLUMN_LOAN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_LOAN_USER_ID + " INTEGER NOT NULL,"
            + COLUMN_LOAN_BOOK_ID + " INTEGER NOT NULL,"
            + COLUMN_LOAN_DATE + " DATE NOT NULL,"
            + COLUMN_LOAN_DUE_DATE + " DATE NOT NULL,"
            + COLUMN_LOAN_RETURN_DATE + " DATE,"
            + COLUMN_LOAN_STATUS + " TEXT NOT NULL DEFAULT 'dipinjam',"
            + COLUMN_LOAN_FINE + " DECIMAL(10,2) DEFAULT 0,"
            + COLUMN_LOAN_NOTES + " TEXT,"
            + COLUMN_LOAN_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP,"
            + COLUMN_LOAN_UPDATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP,"
            + "FOREIGN KEY(" + COLUMN_LOAN_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ") ON DELETE CASCADE,"
            + "FOREIGN KEY(" + COLUMN_LOAN_BOOK_ID + ") REFERENCES " + TABLE_BOOKS + "(" + COLUMN_BOOK_ID + ") ON DELETE CASCADE"
            + ")";

    // Drop Table SQL
    private static final String DROP_USER_TABLE = "DROP TABLE IF EXISTS " + TABLE_USERS;
    private static final String DROP_BOOK_TABLE = "DROP TABLE IF EXISTS " + TABLE_BOOKS;
    private static final String DROP_LOAN_TABLE = "DROP TABLE IF EXISTS " + TABLE_LOANS;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Enable foreign key constraints
        db.execSQL("PRAGMA foreign_keys=ON");

        // Create tables
        db.execSQL(CREATE_USER_TABLE);
        db.execSQL(CREATE_BOOK_TABLE);
        db.execSQL(CREATE_LOAN_TABLE);

        // Insert initial books
        db.execSQL("INSERT INTO " + TABLE_BOOKS + " (" +
                COLUMN_BOOK_TITLE + ", " +
                COLUMN_BOOK_AUTHOR + ", " +
                COLUMN_BOOK_PUBLISHER + ", " +
                COLUMN_BOOK_YEAR + ", " +
                COLUMN_BOOK_ISBN + ", " +
                COLUMN_BOOK_CATEGORY + ", " +
                COLUMN_BOOK_STOCK + ", " +
                COLUMN_BOOK_DESCRIPTION +
                ") VALUES " +
                "('Laskar Pelangi', 'Andrea Hirata', 'Bentang Pustaka', 2005, '9789793062790', 'Novel', 10, 'Kisah inspiratif anak-anak Belitung')," +
                "('Bumi Manusia', 'Pramoedya Ananta Toer', 'Hasta Mitra', 1980, '9786020313420', 'Sejarah', 7, 'Novel sejarah perjuangan')," +
                "('Negeri 5 Menara', 'Ahmad Fuadi', 'Gramedia Pustaka Utama', 2009, '9789792252383', 'Novel', 8, 'Kisah kehidupan santri di pesantren')," +
                "('Ayat-Ayat Cinta', 'Habiburrahman El Shirazy', 'Republika', 2004, '9789793210238', 'Romantis', 12, 'Novel islami romantis')," +
                "('Sang Pemimpi', 'Andrea Hirata', 'Bentang Pustaka', 2006, '9789793062783', 'Novel', 9, 'Lanjutan kisah Laskar Pelangi')," +
                "('Ketika Cinta Bertasbih', 'Habiburrahman El Shirazy', 'Republika', 2007, '9789793210245', 'Romantis', 10, 'Novel islami populer')," +
                "('Ronggeng Dukuh Paruk', 'Ahmad Tohari', 'Gramedia Pustaka Utama', 1982, '9789792271216', 'Budaya', 5, 'Novel tentang kehidupan pedesaan')," +
                "('Anak Semua Bangsa', 'Pramoedya Ananta Toer', 'Hasta Mitra', 1981, '9786020313437', 'Sejarah', 6, 'Lanjutan dari Bumi Manusia')," +
                "('Padang Bulan', 'Andrea Hirata', 'Bentang Pustaka', 2010, '9789791227283', 'Novel', 8, 'Novel tentang persahabatan dan perjuangan')," +
                "('Pulang', 'Leila S. Chudori', 'Gramedia Pustaka Utama', 2012, '9789792292716', 'Sejarah', 7, 'Novel tentang eksil politik Indonesia')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Enable foreign key constraints
        db.execSQL("PRAGMA foreign_keys=OFF");

        // Drop older tables if existed
        db.execSQL(DROP_LOAN_TABLE);
        db.execSQL(DROP_BOOK_TABLE);
        db.execSQL(DROP_USER_TABLE);

        // Create tables again
        onCreate(db);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        // Enable foreign key constraints when database is opened
        db.execSQL("PRAGMA foreign_keys=ON");
    }
}