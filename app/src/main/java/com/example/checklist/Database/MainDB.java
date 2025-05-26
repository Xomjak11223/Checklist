package com.example.checklist.Database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class MainDB extends SQLiteOpenHelper {
    public static final int DATABASE_VERSION = 1;
    public static final String DATABASE_NAME = "Checklist.db";

    private static MainDB database;


    /**
     * TODO:
     *  - INSERT
     *  - SELECT
     */

    public MainDB(Context context){
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public void onCreate(SQLiteDatabase db){
        db.execSQL(TableChecklist.CREATE_TABLE_QUERY);
        db.execSQL(TableCustomers.CREATE_TABLE_QUERY);

        db.execSQL(TableCustomers.INIT_VALUES);
    }

    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion){
        //TODO was soll bei einer Datenbank migration gemacht werden?
        db.execSQL(TableChecklist.DELETE_TABLE_QUERY);
        db.execSQL(TableCustomers.DELETE_TABLE_QUERY);
        onCreate(db);
    }

    public static Cursor selectAll(String tableName, Context context){
        return selectQuery(tableName, context, null, null, null);
        /* String[] returnColumns = {
                ChecklistKeyEntries.COLUMN_TITLE,
                ChecklistKeyEntries.COLUMN_DESCRIPTION,
        }; */
    }

    public static Cursor selectSpecifiedColumns(String tableName, Context context, String[] columns){
        return selectQuery(tableName, context, columns, null, null);
    }

    private static Cursor selectQuery(String tableName, Context context, String[] columns, String whereClause, String[] whereArguments){
        database = new MainDB(context);
        SQLiteDatabase readableDatabase = database.getReadableDatabase();

        Cursor cursor = readableDatabase.query(
                tableName,
                columns,
                null,
                null,
                null,
                null,
                null
        );

        database = null;
        return cursor;
    }

    public static long insertInto(String tableName, Context context, ContentValues values){
        database = new MainDB(context);
        SQLiteDatabase writableDatabase = database.getWritableDatabase();
        database = null;
        return writableDatabase.insert(tableName, null, values);
    }
}
