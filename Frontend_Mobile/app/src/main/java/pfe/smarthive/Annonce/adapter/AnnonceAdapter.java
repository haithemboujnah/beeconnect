package pfe.smarthive.Annonce.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import pfe.smarthive.Favorite.FavoriteAdapter;
import pfe.smarthive.R;
import pfe.smarthive.model.Annonce;

public class AnnonceAdapter extends RecyclerView.Adapter<AnnonceViewHolder> {
    private List<Annonce> list;
    public AnnonceAdapter(List<Annonce> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public AnnonceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_annonces, parent, false);
        Context context = parent.getContext();
        return new AnnonceViewHolder(view, list, context, this);
    }



    @Override
    public void onBindViewHolder(@NonNull AnnonceViewHolder holder, int position) {
        Annonce ann = list.get(position);
        holder.bind(ann);
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }
}