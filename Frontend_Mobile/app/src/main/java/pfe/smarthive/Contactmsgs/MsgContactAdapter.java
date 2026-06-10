package pfe.smarthive.Contactmsgs;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import pfe.smarthive.R;

public class MsgContactAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private List<MsgContact> messages;
    private Context context;
    private SharedPreferences sharedPreferences;
    private long apiculteurId,agriculteurId;

    public MsgContactAdapter(Context context, List<MsgContact> messages) {
        this.context = context;
        this.messages = messages;

        sharedPreferences = context.getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        apiculteurId = sharedPreferences.getLong("apiculteur_Id", 0);
        agriculteurId = sharedPreferences.getLong("agriculteur_Id", 0);
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());

        if (viewType == 0) {
            View chatView = inflater.inflate(R.layout.item_contact, parent, false);
            return new MessageViewHolder(chatView);
        } else {
            View dateHeaderView = inflater.inflate(R.layout.item_date_header, parent, false);
            return new DateHeaderViewHolder(dateHeaderView);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        MsgContact message = messages.get(position);

        if (holder instanceof MessageViewHolder) {
            bindMessageViewHolder((MessageViewHolder) holder, message);
        } else if (holder instanceof DateHeaderViewHolder) {
            bindDateHeaderViewHolder((DateHeaderViewHolder) holder, message);
        }
    }

    private void bindMessageViewHolder(MessageViewHolder holder, MsgContact message) {
        Log.d("",""+apiculteurId);
        Log.d("",""+agriculteurId);
        if (apiculteurId != 0) {
            if (message.getRecepientid() == agriculteurId || message.getSenderId() == apiculteurId) {
                holder.rightChatView.setVisibility(View.VISIBLE);
                holder.leftChatView.setVisibility(View.GONE);
                holder.rightTextView.setText(message.getText());
            } else {
                holder.leftChatView.setVisibility(View.VISIBLE);
                holder.rightChatView.setVisibility(View.GONE);
                holder.leftTextView.setText(message.getText());
            }
        } else if (agriculteurId != 0) {
            if (message.getSenderId() == agriculteurId) {

                holder.rightChatView.setVisibility(View.VISIBLE);
                holder.leftChatView.setVisibility(View.GONE);
                holder.rightTextView.setText(message.getText());
            } else {
                holder.leftChatView.setVisibility(View.VISIBLE);
                holder.rightChatView.setVisibility(View.GONE);
                holder.leftTextView.setText(message.getText());
            }
        }

    }

    private void bindDateHeaderViewHolder(DateHeaderViewHolder holder, MsgContact message) {
        holder.dateHeader.setText(message.getDate());
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    @Override
    public int getItemViewType(int position) {
        return messages.get(position).isDateHeader() ? 1 : 0;
    }

    public class MessageViewHolder extends RecyclerView.ViewHolder {
        LinearLayout leftChatView, rightChatView;
        TextView leftTextView, rightTextView;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            leftChatView = itemView.findViewById(R.id.left_chat_view);
            rightChatView = itemView.findViewById(R.id.right_chat_view);
            leftTextView = itemView.findViewById(R.id.left_chat_text_view);
            rightTextView = itemView.findViewById(R.id.right_chat_text_view);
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
