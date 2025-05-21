package com.example.checklist.Database;

import android.provider.BaseColumns;

public class ChecklistKeyEntries implements BaseColumns {
    public static final String TABLE_NAME = "notes";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_DESCRIPTION = "description";

    public static final String DELETE_TABLE_QUERY = "DROP TABLE IF EXISTS " + TABLE_NAME;

    public static final String SELECT_ENTIRE_TABLE_QUERY = "SELECT * FROM " + TABLE_NAME;

    public static final String CREATE_TABLE_QUERY =
            "CREATE TABLE " + TABLE_NAME + " (" +
                    _ID + " INTEGER PRIMARY KEY," +
                    COLUMN_TITLE + " TEXT," +
                    COLUMN_DESCRIPTION + " TEXT" +
            ")";


    public static String INSERT_INTO_QUERY(){
        return "";
    }



    /**
     * TODO:
     *  - INSERT
     *  - SELECT
     */

    /**
     * privater Konstruktor, damit diese Klasse nicht initialisiert werden kann
     * Aus dieser Klasse sollen nur die vordefinierten Strings heraus gelesen werden
     */
    private ChecklistKeyEntries(){}
}
