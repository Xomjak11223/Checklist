package com.example.checklist;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.Layout;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.checklist.Database.ChecklistKeyEntries;
import com.example.checklist.Database.ChecklistQuery;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        clearChecklist();
        insertDBContentToChecklist();

        findViewById(R.id.addCheckCard).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                insertValuesToDB();
                clearChecklist();
                insertDBContentToChecklist();
            }
        });
    }

    public void insertValuesToDB(){
        //Database initialization
        ChecklistQuery database = new ChecklistQuery(this);

        //Database actions
        SQLiteDatabase writableDatabase = database.getWritableDatabase();

        //Creates input values
        ContentValues values = new ContentValues();
        values.put(ChecklistKeyEntries.COLUMN_TITLE, "Einkauf");
        values.put(ChecklistKeyEntries.COLUMN_DESCRIPTION, "Milch, Eier, Joguhrt und Brot einkaufen");

        //Actual db-query
        writableDatabase.insert(ChecklistKeyEntries.TABLE_NAME, null, values);
    }

    public void insertDBContentToChecklist(){
        ChecklistQuery database = new ChecklistQuery(this);
        SQLiteDatabase readableDatabase = database.getReadableDatabase();
        ViewGroup checklistContainer = (ViewGroup) findViewById(R.id.listElements);
        LayoutInflater inflater = getLayoutInflater();

        String[] returnColumns = {
                ChecklistKeyEntries.COLUMN_TITLE,
                ChecklistKeyEntries.COLUMN_DESCRIPTION,
        };

        Cursor cursor = readableDatabase.query(
                ChecklistKeyEntries.TABLE_NAME,
                returnColumns,
                null,
                null,
                null,
                null,
                null
        );

        while(cursor.moveToNext()){
            View newListElemente = inflater.inflate(R.layout.check_card, null, false);
            String title = cursor.getString(cursor.getColumnIndexOrThrow(ChecklistKeyEntries.COLUMN_TITLE));
            String description = cursor.getString(cursor.getColumnIndexOrThrow(ChecklistKeyEntries.COLUMN_DESCRIPTION));

            ((TextView) newListElemente.findViewById(R.id.Title)).setText(title);
            ((TextView) newListElemente.findViewById(R.id.Description)).setText(description);
            checklistContainer.addView(newListElemente);
        }

        cursor.close();
    }

    public void clearChecklist(){
        ViewGroup checklistContainer = (ViewGroup) findViewById(R.id.listElements);
        checklistContainer.removeAllViews();
    }
}