package pfe.smarthive.Grpmsgs;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import pfe.smarthive.R;

public class GpMessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_MESSAGE = 0;
    private static final int VIEW_TYPE_DATE_HEADER = 1;

    private List<GpMessage> messages;
    private Context context;
    private SharedPreferences sharedPreferences;
    private long apiculteurId;

    public GpMessageAdapter(Context context, List<GpMessage> messages) {
        this.context = context;

        Collections.sort(messages, new Comparator<GpMessage>() {
            @Override
            public int compare(GpMessage msg1, GpMessage msg2) {
                return msg2.getDate().compareTo(msg1.getDate());
            }
        });

        this.messages = messages;

        sharedPreferences = context.getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        apiculteurId = sharedPreferences.getLong("apiculteur_Id", 0);
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());

        if (viewType == VIEW_TYPE_DATE_HEADER) {
            View dateHeaderView = inflater.inflate(R.layout.item_date_header, parent, false);
            return new DateHeaderViewHolder(dateHeaderView);
        }

        View chatView = inflater.inflate(R.layout.item_messagegrp, parent, false);
        return new MessageViewHolder(chatView);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        GpMessage message = messages.get(position);

        if (holder instanceof MessageViewHolder) {
            bindMessageViewHolder((MessageViewHolder) holder, message);
            Log.d("msg", "" + position);
        } else if (holder instanceof DateHeaderViewHolder) {
            bindDateHeaderViewHolder((DateHeaderViewHolder) holder, message);
            Log.d("date", "" + position);
        }
    }

    private void bindMessageViewHolder(MessageViewHolder holder, GpMessage message) {
        if (message.getUserId() == apiculteurId) {
            holder.rightChatView.setVisibility(View.VISIBLE);
            holder.leftChatView.setVisibility(View.GONE);

            if (message.getText() != null) {
                holder.left_chat_user.setVisibility(View.GONE);
                holder.rightTextView.setText(message.getText());
                holder.rightTextView.setVisibility(View.VISIBLE);
                holder.rightImageView.setVisibility(View.GONE);
            } else if (message.getImageUrl() != null) {
                holder.left_chat_user.setVisibility(View.GONE);
                holder.rightTextView.setVisibility(View.GONE);
                holder.rightImageView.setVisibility(View.VISIBLE);
                holder.rightChatView.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
                Glide.with(context).load("/data/user/0/pfe.smarthive/cache/" + message.getImageUrl()).into(holder.rightImageView);
            }
        } else {
            holder.leftChatView.setVisibility(View.VISIBLE);
            holder.rightChatView.setVisibility(View.GONE);

            if (message.getText() != null) {
                holder.left_chat_user.setText(message.getUsername());
                holder.leftTextView.setText(message.getText());
                holder.leftTextView.setVisibility(View.VISIBLE);
                holder.leftImageView.setVisibility(View.GONE);
            } else if (message.getImageUrl() != null) {
                holder.left_chat_user.setText(message.getUsername());
                holder.leftTextView.setVisibility(View.GONE);
                holder.leftImageView.setVisibility(View.VISIBLE);
                holder.leftChatView.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
                Glide.with(context).load("/data/user/0/pfe.smarthive/cache/" + message.getImageUrl()).into(holder.leftImageView);
            }
        }
    }

    private void bindDateHeaderViewHolder(DateHeaderViewHolder holder, GpMessage message) {
        holder.dateHeader.setText(message.getDate());
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    @Override
    public int getItemViewType(int position) {
        return messages.get(position).isDateHeader() ? VIEW_TYPE_DATE_HEADER : VIEW_TYPE_MESSAGE;
    }

    private void showContextMenu(View view, int position) {
        View contextMenuView = LayoutInflater.from(context).inflate(R.layout.custom_menu_item, null);

        final PopupWindow popupWindow = new PopupWindow(
                contextMenuView,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true // This line ensures that the PopupWindow is focusable
        );

        TextView deleteTextView = contextMenuView.findViewById(R.id.title);
        ImageView deleteIcon = contextMenuView.findViewById(R.id.icon);

        View.OnClickListener deleteClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                popupWindow.dismiss();
                deletingMessage(position);
            }
        };

        deleteTextView.setOnClickListener(deleteClickListener);
        deleteIcon.setOnClickListener(deleteClickListener);

        popupWindow.showAsDropDown(view, 820, -30);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                popupWindow.dismiss();
            }
        }, 3000);

    }

    private void deletingMessage(int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_delete_confirmation, null);
        builder.setView(dialogView);

        TextView titleTextView = dialogView.findViewById(R.id.dialogTitle);
        TextView messageTextView = dialogView.findViewById(R.id.dialogMessage);
        Button btnYes = dialogView.findViewById(R.id.btnYes);
        Button btnNo = dialogView.findViewById(R.id.btnNo);

        titleTextView.setText("Confirm Deletion");
        messageTextView.setText("Are you sure you want to delete this message ?");

        final AlertDialog alertDialog = builder.create();

        btnYes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteMessage(position);
                alertDialog.dismiss();
            }
        });

        btnNo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();
            }
        });

        alertDialog.show();
    }

    private void deleteMessage(int position) {
        GpMessage message = messages.get(position);
        Log.d("Delete", "Attempting to delete message at position: " + position);

        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("messages");

        databaseReference.child(String.valueOf(message.getTimestamp())).removeValue()
                .addOnSuccessListener(aVoid -> {
                    messages.remove(position);
                    notifyItemRemoved(position);
                    notifyItemRangeChanged(position, messages.size());
                    Log.d("Delete", "Message deleted successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e("Delete", "Failed to delete message", e);
                });
    }


    public class MessageViewHolder extends RecyclerView.ViewHolder implements View.OnLongClickListener {
        LinearLayout leftChatView, rightChatView;
        TextView leftTextView, rightTextView, left_chat_user;
        ImageView leftImageView, rightImageView;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            leftChatView = itemView.findViewById(R.id.left_chat_view);
            rightChatView = itemView.findViewById(R.id.right_chat_view);
            leftTextView = itemView.findViewById(R.id.left_chat_text_view);
            rightTextView = itemView.findViewById(R.id.right_chat_text_view);
            left_chat_user = itemView.findViewById(R.id.left_chat_user);
            leftImageView = itemView.findViewById(R.id.left_chat_image_view);
            rightImageView = itemView.findViewById(R.id.right_chat_image_view);

            itemView.setOnLongClickListener(this);
        }

        @Override
        public boolean onLongClick(View v) {
            int position = getAdapterPosition();
            GpMessage message = messages.get(position);
            if (message.getUserId() == apiculteurId) {
                showContextMenu(v, position);
            }
            return true;
        }
    }

    public class DateHeaderViewHolder extends RecyclerView.ViewHolder {
        TextView dateHeader;

        public DateHeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            dateHeader = itemView.findViewById(R.id.dateHeader);
            dateHeader.setPaintFlags(dateHeader.getPaintFlags() | android.graphics.Paint.UNDERLINE_TEXT_FLAG);
        }
    }
}
