package com.example.checklist.Note;

import android.content.Context;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.appcompat.widget.AppCompatTextView;

import com.example.checklist.Database.TableNotes;

public class NoteView extends AppCompatTextView {
    public Note note;

    public NoteView(Context context){
        super(context);
        throw new IllegalStateException("this Function can not be called, because a Note always has to have its attributes parsed");
    }

    public NoteView(Context context, Note note){
        super(context);
        this.note = note;
    }

    // When a note is clicked once for a short time, its inner text should be displayed more readable
    //TODO bei einem dopperlklick soll der innere Text bearbeitet werden\\
    @Override
    public boolean performClick(){
        super.performClick();
        Toast.makeText(this.getContext(), note.title, Toast.LENGTH_LONG).show();
        return true;
    }

    @Override
    // When a note is clicked for a long time, the note should be deleted
    public boolean performLongClick(){
        super.performLongClick();
        TableNotes.deleteNote(note.id);
        ((ViewGroup) this.getParent()).removeView(this);
        Toast.makeText(this.getContext(), "A Note has been deleted", Toast.LENGTH_SHORT).show();
        return true;
    }
}
