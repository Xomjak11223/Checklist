package com.example.checklist.Database;

import android.provider.BaseColumns;

public class TableCustomers implements BaseColumns {
    public static final String TABLE_NAME = "customers";
    public static final String COLUMN_FORENAME = "forename";
    public static final String COLUMN_SURNAME = "surname";
    public static final String COLUMN_AGE = "age";

    public static final String DELETE_TABLE_QUERY = "DROP TABLE IF EXISTS " + TABLE_NAME + ";";

    public static final String CREATE_TABLE_QUERY =
            "CREATE TABLE " + TABLE_NAME + " (" +
                    _ID + " INTEGER AUTO_INCREMENT," +
                    COLUMN_FORENAME + " TEXT," +
                    COLUMN_SURNAME + " TEXT," +
                    COLUMN_AGE + " INTEGER," +
                    "PRIMARY KEY (" + _ID + ")" +
                    ");";

    public static final String INIT_VALUES =
            "INSERT INTO " + TableCustomers.TABLE_NAME +
                    "(" + TableCustomers.COLUMN_FORENAME + "," + TableCustomers.COLUMN_SURNAME + "," + TableCustomers.COLUMN_AGE + ") VALUES" +
                    "('Robert', 'NoNameGiven', '20')," +
                    "('Daniel', 'NoNameGiven', '404')," +
                    "('Johannes', 'NoNameGiven', '21')";

    private TableCustomers(){}
}
