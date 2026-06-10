package pfe.smarthive.Notif;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

import pfe.smarthive.R;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {
    private List<Notification> notifications;
    private List<HistoryViewHolder> holders = new ArrayList<>();

    public HistoryAdapter(List<Notification> notifications) {
        this.notifications = notifications;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification2, parent, false);
        HistoryViewHolder holder = new HistoryViewHolder(view);
        holders.add(holder);
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        Notification notification = notifications.get(position);
        holder.bind(notification);
    }

    @Override
    public int getItemCount() {
        return notifications.size();
    }

    public static class HistoryViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private TextView notificationText;
        private TextView notificationDate;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            notificationText = itemView.findViewById(R.id.notification_text);
            notificationDate = itemView.findViewById(R.id.notification_date);
            itemView.setOnClickListener(this);
        }



        @Override
        public void onClick(View v) {

        }

        public void bind(Notification notification) {
            notificationText.setText(notification.getMessage());
            notificationDate.setText(notification.getDate());
        }
    }
    
}
