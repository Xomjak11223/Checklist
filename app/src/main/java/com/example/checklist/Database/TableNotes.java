package com.example.checklist.Database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Pair;

import java.util.ArrayList;

public class TableNotes {
    public static DBOpenHelper database = null;
    public TableNotes(Context context){ database = new DBOpenHelper(context); }

    public int newFolder(String folderName){
        SQLiteDatabase db = database.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(DBOpenHelper.COLUMN_FOLDER_TITLE, folderName);
        return (int) db.insert(DBOpenHelper.TABLE_FOLDERS_NAME, null, values);
    }

    public long newNote(String noteTitle, String noteDescription, int folderID){
        //TODO prüfe, ob entsprechender Ordner existiert
        SQLiteDatabase db = database.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(DBOpenHelper.COLUMN_NOTE_TEXT, noteTitle);
        values.put(DBOpenHelper.COLUMN_FOLDER_ID, folderID);

        return db.insert(DBOpenHelper.TABLE_NOTES_NAME, null, values);
    }

    public Note[] getAllNotesInFolder(int folderID){
        ArrayList<Note> notes = new ArrayList<>();
        SQLiteDatabase db = database.getReadableDatabase();
        Cursor cursor = db.query(
                DBOpenHelper.TABLE_NOTES_NAME,
                null,
                (DBOpenHelper.COLUMN_FOLDER_ID + " = ?"),
                new String[]{ Integer.toString(folderID) },
                null,
                null,
                null
        );

        while(cursor.moveToNext()){
            Note note = new Note(
                    cursor.getInt(cursor.getColumnIndexOrThrow(DBOpenHelper.COLUMN_NOTE_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DBOpenHelper.COLUMN_NOTE_TEXT))
            );

            notes.add(note);
        }

        return notes.toArray(new Note[notes.size()]);
    }

    public Pair<Integer, String>[] getAllFolders(){
        ArrayList<Pair<Integer, String>> folders = new ArrayList<>();
        SQLiteDatabase db = database.getReadableDatabase();
        Cursor cursor = db.query(
                DBOpenHelper.TABLE_FOLDERS_NAME,
                null,
                null,
                null,
                null,
                null,
                null
        );

        while(cursor.moveToNext()){
            Pair<Integer, String> pair = new Pair<>(cursor.getInt(cursor.getColumnIndexOrThrow(DBOpenHelper.COLUMN_FOLDER_ID)), cursor.getString(cursor.getColumnIndexOrThrow(DBOpenHelper.COLUMN_FOLDER_TITLE)));
            folders.add(pair);
        }

        return folders.toArray(new Pair[folders.size()]);
    }

    public int deleteNote(int noteID){
        SQLiteDatabase db = database.getWritableDatabase();
        return db.delete(DBOpenHelper.TABLE_NOTES_NAME, (DBOpenHelper.COLUMN_NOTE_ID + " = ?"), new String[]{ Integer.toString(noteID) });
    }

    public int updateFolderName(int folderID, String newFolderName){
        SQLiteDatabase db = database.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DBOpenHelper.COLUMN_FOLDER_TITLE, newFolderName);
        String where = DBOpenHelper.COLUMN_FOLDER_ID + " = " + folderID;

        return db.update(
                DBOpenHelper.TABLE_FOLDERS_NAME,
                values,
                where,
                null
        );
    }
}
