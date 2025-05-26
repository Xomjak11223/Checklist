package com.example.checklist;

import android.content.ContentValues;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.checklist.Database.MainDB;
import com.example.checklist.Database.TableCustomers;

import java.util.Random;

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
        //Creates input values
        ContentValues values = new ContentValues();
        values.put(TableCustomers.COLUMN_FORENAME, "Louis");
        values.put(TableCustomers.COLUMN_SURNAME, "Baldewein");
        values.put(TableCustomers.COLUMN_AGE, new Random().nextInt(30));

        //Actual db-query
        MainDB.insertInto(TableCustomers.TABLE_NAME, this, values);
    }

    public void insertDBContentToChecklist(){
        ViewGroup checklistContainer = (ViewGroup) findViewById(R.id.listElements);
        LayoutInflater inflater = getLayoutInflater();

        Cursor cursor = MainDB.selectAll(TableCustomers.TABLE_NAME, this);

        while(cursor.moveToNext()){
            View newListElemente = inflater.inflate(R.layout.check_card, null, false);
            String title = cursor.getString(cursor.getColumnIndexOrThrow(TableCustomers.COLUMN_FORENAME));
            String description = cursor.getString(cursor.getColumnIndexOrThrow(TableCustomers.COLUMN_SURNAME));
            int age = cursor.getInt(cursor.getColumnIndexOrThrow(TableCustomers.COLUMN_AGE));

            ((TextView) newListElemente.findViewById(R.id.Title)).setText(title);
            ((TextView) newListElemente.findViewById(R.id.Description)).setText(description);
            System.out.println(age);

            checklistContainer.addView(newListElemente);
        }

        cursor.close();
    }

    public void clearChecklist(){
        ViewGroup checklistContainer = (ViewGroup) findViewById(R.id.listElements);
        checklistContainer.removeAllViews();
    }
}