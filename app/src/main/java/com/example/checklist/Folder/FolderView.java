package com.example.checklist.Folder;

import android.content.Context;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.appcompat.widget.AppCompatTextView;

import com.example.checklist.Database.TableNotes;

public class FolderView extends AppCompatTextView {
    public Folder folder;

    public FolderView(Context context){
        super(context);
        throw new IllegalStateException("this Function can not be called, because a Note always has to have its attributes parsed");
    }

    public FolderView(Context context, Folder folder){
        super(context);
        this.folder = folder;
    }

    /** When a folder is clicked, the following tasks should happen:
        * Every folder in the ViewGroup Should be removed
        * Every note in the folder should be displayed
        * The main page title should be replaced by the folder Name
        * A return button should be added
        * TODO !On a double click, the Folder can be renamed!
     **/
    public boolean performClick(){
        super.performClick();
        return true;
    }

    // When a folder is clicked for a long time, it should be deleted
    public boolean performLongClick(){
        super.performLongClick();
        TableNotes.deleteFolder(folder.id);
        ((ViewGroup) this.getParent()).removeView(this);
        Toast.makeText(this.getContext(), "A Folder and its notes have been deleted", Toast.LENGTH_SHORT).show();
        return true;
    }
}
