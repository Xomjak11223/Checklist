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

import com.example.checklist.Database.Note;
import com.example.checklist.Database.TableNotes;

public class MainActivity extends AppCompatActivity {
    LayoutInflater inflater;
    TableNotes database;
    LinearLayout activityList;
    Button addButton;
    ImageView backButton;
    TextView folderTitle;
    int globalFolderID = -1;

    //Änder des Ordnernamens, wenn der Ordnername lange gedrückt wird
    View.OnLongClickListener changeFolderTitle = new View.OnLongClickListener(){
        @Override
        public boolean onLongClick(View view){
            if(globalFolderID == -1) throw new IllegalStateException("Folder name cant be changed in root directory");

            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
            LinearLayout modal = (LinearLayout) inflater.inflate(R.layout.input_folder_modal, null);
            ((EditText) modal.findViewById(R.id.userInput)).setText(folderTitle.getText());

            builder.setView(modal);
            builder.setMessage("Ordnername bearbeiten")
                    .setPositiveButton("Confirm", new DialogInterface.OnClickListener(){
                        public void onClick(DialogInterface dialog, int id){
                            //TODO Fehlermeldung ausgeben, wenn confirm geklickt wurde, aber kein Text eingegeben wurde
                            String folderName = ((EditText) modal.findViewById(R.id.userInput)).getEditableText().toString();

                            if(folderName.equals(folderTitle.getText())) return; //TODO wenn der Ordnername sich nicht geandert hat, toast mit warnung ausgeben
                            if(database.updateFolderName(globalFolderID, folderName) == 0) return; //TODO wenn der Ordnername nicht aktualisiert werden konnte, toast mit fehlerwarnung ausgeben

                            folderTitle.setText(folderName);
                        }
                    })
                    .setNegativeButton("Abort", null);
            builder.show();
            return true;
        }
    };

    //Drag to delete Eigenschaft
    View.OnTouchListener dragToDelete = new View.OnTouchListener(){
        float offsetX = 0f;

        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {

            switch (motionEvent.getAction()){
                case MotionEvent.ACTION_DOWN:
                    offsetX = view.getX() - motionEvent.getRawX();
                    break;
                case MotionEvent.ACTION_MOVE:
                    float newX = motionEvent.getRawX() + offsetX;

                    view.animate().x(newX).setDuration(0).start();
            }

            return false;
        }
    };

    //Modal beim erstellen eines neuen Ordners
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
                            appendFolder(folderName, database.newFolder(folderName));
                        }
                    })
                    .setNegativeButton("Abort", null);
            builder.show();
        }
    };

    //Modal beim erstellen einer neuen Notiz in einem Ordner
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

                            database.newNote(notesTitle, notesDescription, globalFolderID);
                            appendNote(notesTitle, notesDescription);
                        }
                    })
                    .setNegativeButton("Abort", null);
            builder.show();
        }
    };

    //Onclick Listener für den Knopf, der einem aus einem Ordner Leitet
    View.OnClickListener backButtonOnClick = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            if(globalFolderID == -1){ return; } //TODO konsolenwarnung ausgeben

            activityList.removeAllViews();
            drawAllFolders();
            folderTitle.setText("Notizen");
            backButton.setVisibility(View.GONE);
            addButton.setOnClickListener(displayFolderModal);
            addButton.setText("New Folder");
            folderTitle.setOnLongClickListener(null);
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

        database = new TableNotes(MainActivity.this);

        //Initialisiert den geheimen Ordner, wenn er noch nicht erstellt wurde
        Pair<Integer, String>[] folders = database.getAllFolders();
        if(folders.length == 0) database.newFolder("Hidden Folder");

        //Initialiert alle View componenten, welche dynamisch angepasst werden müssen
        inflater = getLayoutInflater();
        activityList = MainActivity.this.findViewById(R.id.listElements);
        folderTitle = MainActivity.this.findViewById(R.id.activityTitle);

        addButton = MainActivity.this.findViewById(R.id.add);
        addButton.setOnClickListener(displayFolderModal);
        backButton = MainActivity.this.findViewById(R.id.backButton);
        backButton.setOnClickListener(backButtonOnClick);

        drawAllFolders();
    }

    public void appendFolder(String folderName, int folderID){
        LinearLayout folderRoot = (LinearLayout) inflater.inflate(R.layout.folder_card, null);
        ((TextView) folderRoot.findViewById(R.id.folderText)).setText(folderName);

        //OnClick funktion beim betreten eines Ordners
        folderRoot.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                backButton.setVisibility(View.VISIBLE);

                folderTitle.setText(folderName);
                folderTitle.setOnLongClickListener(changeFolderTitle);
                folderTitle.setVisibility(View.VISIBLE);

                activityList.removeAllViews();
                drawAllNotesFromFolder(folderID);
                globalFolderID = folderID;

                addButton.setOnClickListener(displayNoteModal);
                addButton.setText("New Note");
            }
        });

        folderRoot.setOnTouchListener(dragToDelete);

        activityList.addView(folderRoot);
    }

    public void drawAllFolders(){
        Pair<Integer, String>[] folders = database.getAllFolders();

        for(int i = 0; i < folders.length; i++) {
            Pair<Integer, String> folder = folders[i];
            if (i == 0) {
                this.findViewById(R.id.hiddenFolder).setOnLongClickListener(new View.OnLongClickListener() {
                    //OnClick funktion beim betreten des geheimen Ordners
                    @Override
                    public boolean onLongClick(View view) {
                        backButton.setVisibility(View.VISIBLE);

                        folderTitle.setText(folder.second);
                        folderTitle.setOnLongClickListener(changeFolderTitle);
                        folderTitle.setVisibility(View.VISIBLE);

                        activityList.removeAllViews();
                        drawAllNotesFromFolder(folder.first);
                        globalFolderID = folder.first;

                        addButton.setOnClickListener(displayNoteModal);
                        addButton.setText("New Note");
                        return true;
                    }
                });
                continue;
            }

            appendFolder(folder.second, folder.first);
        }
    }

    public void appendNote(String noteTitle, String noteDescription){
        LinearLayout noteRoot = (LinearLayout) inflater.inflate(R.layout.note_card, null);
        ((CheckBox) noteRoot.findViewById(R.id.Checkbox)).setText(noteTitle);
        noteRoot.setOnTouchListener(dragToDelete);

        noteRoot.setOnClickListener(new View.OnClickListener() {
            //OnClick Funktion beim Klicken auf eine Notiz
            @Override
            public void onClick(View view) {
                //TODO consoleLog durch Toast ersetzen
                System.out.print(noteDescription);
            }
        });

        activityList.addView(noteRoot);
    }

    public void drawAllNotesFromFolder(int folderID){
        Note[] notes = database.getAllNotesInFolder(folderID);
        for(Note note : notes) appendNote(note.text, note.description);
    }
}