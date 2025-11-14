package com.eduno.chat;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.eduno.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    // 1. DEFINE THE INTERFACE
    public interface OnNoteClickListener {
        void onNoteClick(Note note);
    }

    private List<Note> noteList;
    private final SimpleDateFormat dateFormat;
    private final OnNoteClickListener listener; // 2. NEW FIELD FOR LISTENER

    // 3. UPDATE CONSTRUCTOR TO ACCEPT LISTENER
    public NoteAdapter(List<Note> noteList, OnNoteClickListener listener) {
        this.noteList = noteList;
        this.listener = listener; // Assign the listener
        // Format for showing time and date
        this.dateFormat = new SimpleDateFormat("MMM dd, yyyy | hh:mm a", Locale.getDefault());
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note_chat, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = noteList.get(position);
        holder.bind(note);
    }

    @Override
    public int getItemCount() {
        return noteList.size();
    }

    public void updateNotes(List<Note> newNotes) {
        this.noteList = newNotes;
        notifyDataSetChanged();
    }

    // Inner class for the ViewHolder
    public class NoteViewHolder extends RecyclerView.ViewHolder {

        private TextView titleTextView;
        private TextView contentPreviewTextView;
        private TextView authorTextView;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.text_note_title);
            contentPreviewTextView = itemView.findViewById(R.id.text_note_content_preview);
            authorTextView = itemView.findViewById(R.id.text_note_author);

            // 4. IMPLEMENT THE CLICK LISTENER
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                // Check if position is valid and listener is set
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    // Call the onNoteClick method in the activity, passing the Note object
                    listener.onNoteClick(noteList.get(position));
                }
            });
        }

        public void bind(Note note) {
            titleTextView.setText(note.getTitle());
            // Note: The content preview is truncated in item_note.xml via maxLines="2"
            contentPreviewTextView.setText(note.getContent());

            String formattedTime = "";
            if (note.getTimestamp() != null) {
                // Convert timestamp (Long) to formatted String
                formattedTime = dateFormat.format(new Date(note.getTimestamp()));
            }

            // Combine author and timestamp for the footer text
            String footerText = "By: " + note.getAuthorName() + " | " + formattedTime;
            authorTextView.setText(footerText);
        }
    }
}
