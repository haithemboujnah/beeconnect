package pfe.smarthive.Calendar.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import pfe.smarthive.R;

public class AgendaAdapter extends RecyclerView.Adapter<AgendaViewHolder> {

    private List<String> selectedDatesList;
    private OnItemClickListener listener;

    public AgendaAdapter(List<String> selectedDatesList, OnItemClickListener listener) {
        this.selectedDatesList = selectedDatesList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AgendaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_agenda, parent, false);
        return new AgendaViewHolder(view, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull AgendaViewHolder holder, int position) {
        String selectedDate = selectedDatesList.get(position);
        holder.bind(selectedDate);
    }

    @Override
    public int getItemCount() {
        return selectedDatesList.size();
    }

    public void updateData(List<String> newSelectedDatesList) {
        this.selectedDatesList = newSelectedDatesList;
        notifyDataSetChanged();
    }

    public interface OnItemClickListener {
        void onItemClick(String selectedDate);
        void onItemLongPress(String selectedDate);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }
}
