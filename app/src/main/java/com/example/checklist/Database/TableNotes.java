package com.example.checklist.Database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Pair;

import com.example.checklist.Folder.Folder;
import com.example.checklist.Note.Note;

import java.util.ArrayList;

public class TableNotes {
    public static DBOpenHelper database = null;
    public TableNotes(Context context){
        if(database != null) throw new IllegalStateException("The Database has already been initialized but was tried to be initialized again");
        database = new DBOpenHelper(context);
    }

    private static void databaseAvailable(){ if(database == null) throw new IllegalStateException("A database call has been tried but the database is not initialized"); }

    public static int newFolder(String folderName){
        databaseAvailable();
        SQLiteDatabase db = database.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(DBOpenHelper.COLUMN_FOLDER_TITLE, folderName);
        return (int) db.insert(DBOpenHelper.TABLE_FOLDERS_NAME, null, values);
    }

    public static long newNote(String noteTitle, String noteDescription, int folderID){
        //TODO prüfe, ob entsprechender Ordner existiert
        databaseAvailable();
        SQLiteDatabase db = database.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(DBOpenHelper.COLUMN_NOTE_TITLE, noteTitle);
        values.put(DBOpenHelper.COLUMN_NOTE_DESCRIPTION, noteDescription);
        values.put(DBOpenHelper.COLUMN_FOLDER_ID, folderID);

        return db.insert(DBOpenHelper.TABLE_NOTES_NAME, null, values);
    }

    public static Note[] getAllNotesInFolder(int folderID){
        databaseAvailable();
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
                    cursor.getString(cursor.getColumnIndexOrThrow(DBOpenHelper.COLUMN_NOTE_TITLE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DBOpenHelper.COLUMN_NOTE_DESCRIPTION))
            );

            notes.add(note);
        }

        return notes.toArray(new Note[notes.size()]);
    }

    public static Folder[] getAllFolders(){
        databaseAvailable();
        ArrayList<Folder> folders = new ArrayList<>();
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
            folders.add(new Folder(
                    cursor.getInt(cursor.getColumnIndexOrThrow(DBOpenHelper.COLUMN_FOLDER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DBOpenHelper.COLUMN_FOLDER_TITLE))
            ));
        }

        return folders.toArray(new Folder[0]);
    }

    public static int deleteNote(int noteID){
        databaseAvailable();
        SQLiteDatabase db = database.getWritableDatabase();
        return db.delete(DBOpenHelper.TABLE_NOTES_NAME, (DBOpenHelper.COLUMN_NOTE_ID + " = ?"), new String[]{ Integer.toString(noteID) });
    }

    public static int deleteFolder(int folderID){
        databaseAvailable();
        SQLiteDatabase db = database.getWritableDatabase();
        int notes = db.delete(DBOpenHelper.TABLE_NOTES_NAME, (DBOpenHelper.COLUMN_FOLDER_ID + " = ?"), new String[]{ Integer.toString(folderID) });
        return notes + (db.delete(DBOpenHelper.TABLE_FOLDERS_NAME, (DBOpenHelper.COLUMN_FOLDER_ID + " = ?"), new String[]{ Integer.toString(folderID) }));
    }
}
