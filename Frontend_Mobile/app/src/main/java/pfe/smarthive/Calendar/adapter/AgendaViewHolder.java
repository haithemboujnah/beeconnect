package pfe.smarthive.Calendar.adapter;

import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import pfe.smarthive.R;

public class AgendaViewHolder extends RecyclerView.ViewHolder implements View.OnLongClickListener {

    private TextView dateTextView;
    private AgendaAdapter.OnItemClickListener listener;

    public AgendaViewHolder(View itemView, AgendaAdapter.OnItemClickListener listener) {
        super(itemView);
        dateTextView = itemView.findViewById(R.id.dateTextView);
        this.listener = listener;

        itemView.setOnClickListener(v -> {
            if (listener != null) {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onItemClick(dateTextView.getText().toString());
                }
            }
        });

        itemView.setOnLongClickListener(this);
    }

    public void bind(String date) {
        dateTextView.setText(date);
    }

    @Override
    public boolean onLongClick(View v) {
        showContext();
        return true;
    }

    private void showContext() {

        View contextMenuView = LayoutInflater.from(itemView.getContext()).inflate(R.layout.custom_menu_item, null);
        final PopupWindow popupWindow = new PopupWindow(
                contextMenuView,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );

        ImageView deleteIcon = contextMenuView.findViewById(R.id.icon);
        TextView deleteText = contextMenuView.findViewById(R.id.title);

        View.OnClickListener deleteClickListener = v -> {
            if (listener != null) {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onItemLongPress(dateTextView.getText().toString());
                }
            }
            popupWindow.dismiss();
        };
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                popupWindow.dismiss();
            }
        }, 3000);

        deleteIcon.setOnClickListener(deleteClickListener);
        deleteText.setOnClickListener(deleteClickListener);

        popupWindow.showAsDropDown(itemView, 580, -50);
    }
}
