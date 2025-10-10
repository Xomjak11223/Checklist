package com.example.checklist;

import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Pair;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.checklist.Database.TableNotes;

public class MainActivity extends AppCompatActivity {
    TableNotes database;
    View.OnClickListener displayNotesModal;
    LinearLayout activitList;
    Button addButton;
    ImageView backButton;
    TextView folderTitle;
    int folderID = -1;

    View.OnClickListener displayFolderModal = new View.OnClickListener(){
        @Override
        public void onClick(View view){
            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
            LayoutInflater inflater = getLayoutInflater();
            LinearLayout modal = (LinearLayout) inflater.inflate(R.layout.input_folder_modal, null);
            builder.setView(modal);
            builder.setMessage("Neuer Ordnername")
                    .setPositiveButton("Confirm", new DialogInterface.OnClickListener(){
                        public void onClick(DialogInterface dialog, int id){
                            //TODO Fehlermeldung ausgeben, wenn confirm geklickt wurde, aber kein Text eingegeben wurde
                            String folderName = ((EditText) modal.findViewById(R.id.userInput)).getEditableText().toString();
                            appendFolder(folderName, database.newFolder(folderName));
                        }
                    })
                    .setNegativeButton("Abort", null);
            builder.show();
        }
    };

    View.OnClickListener displayNoteModal = new View.OnClickListener(){
        @Override
        public void onClick(View view){
            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
            LayoutInflater inflater = getLayoutInflater();
            LinearLayout modal = (LinearLayout) inflater.inflate(R.layout.input_notes_modal, null);
            builder.setView(modal);
            builder.setMessage("Neue Notiz")
                    .setPositiveButton("Confirm", new DialogInterface.OnClickListener(){
                        public void onClick(DialogInterface dialog, int id){
                            if(folderID == -1){ throw new IllegalStateException("folderID of -1 is not allowed while creating new notes"); }

                            //TODO Fehlermeldung ausgeben, wenn confirm geklickt wurde, aber kein Text eingegeben wurde
                            String notesTitle = ((EditText) modal.findViewById(R.id.noteTitle)).getEditableText().toString();
                            String notesDescription = ((EditText) modal.findViewById(R.id.noteDesciption)).getEditableText().toString();

                            database.newNote(notesTitle, notesDescription, folderID);
                            appendNote(notesTitle, notesDescription);
                        }
                    })
                    .setNegativeButton("Abort", null);
            builder.show();
        }
    };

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

        //Initialiert alle View componenten, welche dynamisch angepasst werden mussen
        activitList = MainActivity.this.findViewById(R.id.listElements);
        addButton = MainActivity.this.findViewById(R.id.add);
        backButton = MainActivity.this.findViewById(R.id.backButton);
        folderTitle = MainActivity.this.findViewById(R.id.activityTitle);

        //Initialisiert die Datenbank und stellt alle Ordner aus
        database = new TableNotes(MainActivity.this);
        addButton.setOnClickListener(displayFolderModal);
        //drawAllFolders();
    }

    public void appendFolder(String folderName, int folderID){
        LayoutInflater inflater = getLayoutInflater();

        LinearLayout folderRoot = (LinearLayout) inflater.inflate(R.layout.folder_card, null);
        ((TextView) folderRoot.findViewById(R.id.folderText)).setText(folderName);

        folderRoot.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                backButton.setVisibility(View.VISIBLE);

                folderTitle.setText(folderName);
                folderTitle.setVisibility(View.VISIBLE);

                activitList.removeAllViews();
                drawAllNotesFromFolder(folderID);

                //addButton.setOnClickListener();
            }
        });
    }

    public void drawAllFolders(){
        Pair<Integer, String>[] folders = database.getAllFolders();
        for (Pair<Integer, String> folder : folders) { appendFolder(folder.second, folder.first); }
    }

    public void appendNote(String noteTitle, String noteDescription){
        LayoutInflater inflater = getLayoutInflater();

        LinearLayout noteRoot = (LinearLayout) inflater.inflate(R.layout.note_card, null);
        ((TextView) noteRoot.findViewById(R.id.noteTitle)).setText(noteTitle);

        noteRoot.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //TODO consoleLog durch Toast ersetzen
                System.out.print(noteDescription);
            }
        });
    }

    public void drawAllNotesFromFolder(int folderID){

    }
}