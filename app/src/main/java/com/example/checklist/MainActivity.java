package com.example.checklist;

import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Pair;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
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

import com.example.checklist.Folder.Folder;
import com.example.checklist.Folder.FolderView;
import com.example.checklist.Note.Note;
import com.example.checklist.Database.TableNotes;

public class MainActivity extends AppCompatActivity {
    LayoutInflater inflater;
    LinearLayout activityList;
    Button addButton;
    ImageView backButton;
    TextView folderTitle;
    int globalFolderID = -1;

    View.OnClickListener displayFolderModal = new View.OnClickListener(){
        @Override
        public void onClick(View view){
            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
            LinearLayout modal = (LinearLayout) inflater.inflate(R.layout.input_folder_modal, null);
            builder.setView(modal);
            builder.setMessage("Neuer Ordnername")
                    .setPositiveButton("Confirm", new DialogInterface.OnClickListener(){
                        public void onClick(DialogInterface dialog, int id){
                            //TODO Fehlermeldung ausgeben, wenn confirm geklickt wurde, aber kein Text eingegeben wurde
                            String folderName = ((EditText) modal.findViewById(R.id.userInput)).getEditableText().toString();
                            Folder folder = new Folder(TableNotes.newFolder(folderName), folderName);
                            activityList.addView(new FolderView(getApplicationContext(), folder));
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
            LinearLayout modal = (LinearLayout) inflater.inflate(R.layout.input_notes_modal, null);
            builder.setView(modal);
            builder.setMessage("Neue Notiz")
                    .setPositiveButton("Confirm", new DialogInterface.OnClickListener(){
                        public void onClick(DialogInterface dialog, int id){
                            if(globalFolderID == -1){ throw new IllegalStateException("folderID of -1 is not allowed while creating new notes"); }

                            //TODO Fehlermeldung ausgeben, wenn confirm geklickt wurde, aber kein Text eingegeben wurde
                            String notesTitle = ((EditText) modal.findViewById(R.id.noteTitle)).getEditableText().toString();
                            String notesDescription = ((EditText) modal.findViewById(R.id.noteDesciption)).getEditableText().toString();

                            TableNotes.newNote(notesTitle, notesDescription, globalFolderID);
                            appendNote(notesTitle, notesDescription);
                        }
                    })
                    .setNegativeButton("Abort", null);
            builder.show();
        }
    };

    View.OnClickListener backButtonOnClick = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            if(globalFolderID == -1){  return; } //TODO konsolenwarnung ausgeben

            activityList.removeAllViews();
            drawAllFolders();
            folderTitle.setText("Notizen");
            backButton.setVisibility(View.GONE);
            addButton.setOnClickListener(displayFolderModal);
            addButton.setText("New Folder");
            globalFolderID = -1;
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

        new TableNotes(MainActivity.this);

        //Initialisiert den geheimen Ordner, wenn er noch nicht erstellt wurde
        Folder[] folders = TableNotes.getAllFolders();
        if(folders.length == 0) TableNotes.newFolder("Hidden Folder");

        //Initialiert alle View componenten, welche dynamisch angepasst werden mussen
        inflater = getLayoutInflater();
        activityList = this.findViewById(R.id.listElements);
        addButton = this.findViewById(R.id.add);
        backButton = this.findViewById(R.id.backButton);
        folderTitle = this.findViewById(R.id.activityTitle);

        addButton.setOnClickListener(displayFolderModal);
        backButton.setOnClickListener(backButtonOnClick);
        drawAllFolders();
    }

    public void drawAllFolders(){
        Folder[] folders = TableNotes.getAllFolders();

        // Initialisiert die onClick funktion für den versteckten Ordner
        if (folders.length != 0) {
            this.findViewById(R.id.hiddenFolder).setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {
                    backButton.setVisibility(View.VISIBLE);

                    folderTitle.setText(folders[0].name);
                    folderTitle.setVisibility(View.VISIBLE);

                    activityList.removeAllViews();
                    drawAllNotesFromFolder(folders[0].id);
                    globalFolderID = folders[0].id;

                    addButton.setOnClickListener(displayNoteModal);
                    return true;
                }
            });
        }

        // Initialisiert alle sichtbaren Ordner
        for(int i = 1; i < folders.length; i++) {
            FolderView folder = new FolderView(this, folders[i]);
            activityList.addView(folder);
        }
    }

    public void appendNote(String noteTitle, String noteDescription){
        LinearLayout noteRoot = (LinearLayout) inflater.inflate(R.layout.note_card, null);
        ((CheckBox) noteRoot.findViewById(R.id.Checkbox)).setText(noteTitle);

        noteRoot.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //TODO consoleLog durch Toast ersetzen
                System.out.print(noteDescription);
            }
        });

        activityList.addView(noteRoot);
    }

    public void drawAllNotesFromFolder(int folderID){
        Note[] notes = TableNotes.getAllNotesInFolder(folderID);
        for(Note note : notes) appendNote(note.title, note.description);
    }
}