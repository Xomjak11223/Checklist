package com.example.checklist.Database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBOpenHelper extends SQLiteOpenHelper {
    public static final String TABLE_NOTES_NAME = "Notes";
    public static final String TABLE_FOLDERS_NAME = "Folders";

    public static final String COLUMN_FOLDER_ID = "FolderID";
    public static final String COLUMN_FOLDER_TITLE = "FolderTitle";


    public static final String COLUMN_NOTE_ID = "NoteID";
    public static final String COLUMN_NOTE_DESCRIPTION = "Description";
    public static final String COLUMN_NOTE_TITLE = "NoteTitle";

    public static final String DELETE_TABLE_FOLDERS_QUERY = "DROP TABLE IF EXISTS " + TABLE_FOLDERS_NAME + ";";
    public static final String DELETE_TABLE_NOTES_QUERY = "DROP TABLE IF EXISTS " + TABLE_NOTES_NAME + ";";

    public static final String CREATE_TABLE_FOLDERS_QUERY =
            "CREATE TABLE " + TABLE_FOLDERS_NAME + " (" +
                    COLUMN_FOLDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COLUMN_FOLDER_TITLE + "  TEXT);";


    public static final String CREATE_TABLE_NOTES_QUERY =
            "CREATE TABLE " + TABLE_NOTES_NAME + "(" +
                    COLUMN_NOTE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COLUMN_FOLDER_ID + " INTEGER," +
                    COLUMN_NOTE_TITLE + " TEXT," +
                    COLUMN_NOTE_DESCRIPTION + " TEXT," +
                    "FOREIGN KEY (" + COLUMN_FOLDER_ID + ") REFERENCES " + TABLE_FOLDERS_NAME + "(" + COLUMN_FOLDER_ID +  "));";

    public static final int DATABASE_VERSION = 1;
    public static final String DATABASE_NAME = "Notes.db";

    public DBOpenHelper(Context context){ super(context, DATABASE_NAME, null, DATABASE_VERSION); }

    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion){ /*No implementation*/ }
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion){ /*No implementation*/ }
    public void onCreate(SQLiteDatabase db){ db.execSQL(CREATE_TABLE_FOLDERS_QUERY); db.execSQL(CREATE_TABLE_NOTES_QUERY); }

    public String deleteFolderById(int id){ return "DELETE FROM " + TABLE_FOLDERS_NAME + " WHERE " + COLUMN_FOLDER_ID + " = " + id + ";"; }
    public String deleteNoteById(int id){ return "DELETE FROM " + TABLE_NOTES_NAME + " WHERE " + COLUMN_NOTE_ID + " = " + id + ";"; }
    public String deleteNoteByFolderId(int folderID){ return "DELETE FROM " + TABLE_NOTES_NAME + " WHERE " + COLUMN_FOLDER_ID + " = " + folderID + ";"; }
}
