package com.eduno.chat;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.eduno.R;
import com.google.firebase.auth.FirebaseAuth;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    // =================================================================
    // NEW: Interface for handling actions in the Activity (like deletion)
    // =================================================================
    public interface OnMessageActionListener {
        /**
         * Called when a message needs to be acted upon (e.g., deleted).
         * @param message The message object to be deleted.
         */
        void onDeleteAction(Message message);
    }

    private static final int VIEW_TYPE_MESSAGE_SENT = 1;
    private static final int VIEW_TYPE_MESSAGE_RECEIVED = 2;

    private List<Message> messageList;
    private String currentUserId;
    private final OnMessageActionListener listener; // NEW: Store the listener

    // MODIFIED CONSTRUCTOR: Accept the listener and simplify currentUserId retrieval
    public MessageAdapter(List<Message> messageList, OnMessageActionListener listener, String currentUserId) {
        this.messageList = messageList;
        this.listener = listener;
        // Use the ID passed from the Activity for reliable check
        this.currentUserId = currentUserId;
    }

    @Override
    public int getItemViewType(int position) {
        Message message = messageList.get(position);
        if (message.getSenderId().equals(currentUserId)) {
            return VIEW_TYPE_MESSAGE_SENT;
        } else {
            return VIEW_TYPE_MESSAGE_RECEIVED;
        }
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Message message = messageList.get(position);
        holder.bind(message, getItemViewType(position));

        // =================================================================
        // NEW: Long Press Listener for Deletion
        // =================================================================
        if (message.getSenderId().equals(currentUserId)) {
            // Only allow long press for messages sent by the current user
            holder.itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteAction(message);
                    return true; // Consume the long click event
                }
                return false;
            });
        } else {
            // Disable long press on messages sent by others
            holder.itemView.setOnLongClickListener(null);
        }
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    // Call this method to update the data set and scroll to the bottom
    public void updateMessages(List<Message> newMessages) {
        this.messageList = newMessages;
        notifyDataSetChanged();
    }

    public static class MessageViewHolder extends RecyclerView.ViewHolder {
        // ... (existing MessageViewHolder implementation)
        TextView senderText, bodyText, timeText;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            senderText = itemView.findViewById(R.id.text_message_sender);
            bodyText = itemView.findViewById(R.id.text_message_body);
            timeText = itemView.findViewById(R.id.text_message_time);
        }

        void bind(Message message, int viewType) {
            bodyText.setText(message.getText());
            senderText.setText(message.getSenderName());

            // Format timestamp
            if (message.getTimestamp() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
                timeText.setText(sdf.format(new Date(message.getTimestamp())));
            }
        }
    }
}