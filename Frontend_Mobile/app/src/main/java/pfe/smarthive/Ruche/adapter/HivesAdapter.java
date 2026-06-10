package pfe.smarthive.Ruche.adapter;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import pfe.smarthive.MainActivity;
import pfe.smarthive.R;
import pfe.smarthive.model.Ruche;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class HivesAdapter extends RecyclerView.Adapter<HivesViewHolder> {
    private List<Ruche> list;
    private MainActivity activity;

    public HivesAdapter(List<Ruche> list, MainActivity activity) {
        this.list = list;
        this.activity = activity;
    }

    @NonNull
    @Override
    public HivesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_hives, parent, false);
        return new HivesViewHolder(view, list, parent.getContext(),this, activity);
    }

    @Override
    public void onBindViewHolder(@NonNull HivesViewHolder holder, int position) {
        Ruche hive = list.get(position);
        holder.bind(hive);

    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }
}