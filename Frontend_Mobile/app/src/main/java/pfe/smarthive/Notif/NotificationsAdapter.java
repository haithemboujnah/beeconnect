package pfe.smarthive.Notif;

import android.graphics.Color;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import pfe.smarthive.R;

public class NotificationsAdapter extends RecyclerView.Adapter<NotificationsAdapter.NotificationViewHolder>  {
    private List<Notification> notifications;
    private List<NotificationViewHolder> holders = new ArrayList<>();

    public NotificationsAdapter(List<Notification> notifications) {
        this.notifications = notifications;
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        NotificationViewHolder holder = new NotificationViewHolder(view);
        holders.add(holder);
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        Notification notification = notifications.get(position);
        holder.bind(notification);
    }

    public void changeItems() {
        for (NotificationViewHolder holder : holders) {
            holder.changeItem();
        }
    }

    @Override
    public int getItemCount() {
        return notifications.size();
    }

    public static class NotificationViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private TextView notificationText;
        private TextView notificationDate;
        private boolean isItemSelected = false;

        public NotificationViewHolder(@NonNull View itemView) {
            super(itemView);
            notificationText = itemView.findViewById(R.id.notification_text);
            notificationDate = itemView.findViewById(R.id.notification_date);
            itemView.setOnClickListener(this);
        }

        public void changeItem() {
            isItemSelected = false;
            notificationText.setTextColor(Color.BLACK);
            notificationText.setTypeface(Typeface.SERIF, Typeface.ITALIC);
            notificationDate.setTextColor(Color.BLACK);
            notificationDate.setTypeface(Typeface.SERIF, Typeface.ITALIC);
        }

        @Override
        public void onClick(View v) {
            isItemSelected = !isItemSelected;

            if (isItemSelected) {
                notificationText.setTextColor(Color.BLACK);
                notificationText.setTypeface(Typeface.SERIF, Typeface.ITALIC);
                notificationDate.setTextColor(Color.BLACK);
                notificationDate.setTypeface(Typeface.SERIF, Typeface.ITALIC);
            }
        }

        public void bind(Notification notification) {
            notificationText.setText(notification.getMessage());
            String dateString = notification.getDate();
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm");
            SimpleDateFormat outputFormat = new SimpleDateFormat("HH:mm");

            try {
                Date date = inputFormat.parse(dateString);
                String timeString = outputFormat.format(date);
                notificationDate.setText(timeString);
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
    }

    public void attachSwipeToDismiss(RecyclerView recyclerView) {
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(
                0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();

                notifications.remove(position);
                notifyDataSetChanged();
            }
        }).attachToRecyclerView(recyclerView);
    }
}
