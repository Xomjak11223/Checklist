package com.example.checklist.Database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class ChecklistQuery extends SQLiteOpenHelper {
    public static final int DATABASE_VERSION = 1;
    public static final String DATABASE_NAME = "Checklist.db";

    public ChecklistQuery(Context context){
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public void onCreate(SQLiteDatabase db){
        db.execSQL(ChecklistKeyEntries.CREATE_TABLE_QUERY);
    }

    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion){
        //TODO was soll bei einer Datenbank migration gemacht werden?

        db.execSQL(ChecklistKeyEntries.DELETE_TABLE_QUERY);
        onCreate(db);
    }
}
