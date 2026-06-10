package pfe.smarthive.Favorite;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import pfe.smarthive.R;
import pfe.smarthive.model.AnnonceFav;

public class FavoriteAdapter extends RecyclerView.Adapter<FavoriteViewHolder> {
    private List<AnnonceFav> favoriteList;

    public FavoriteAdapter(List<AnnonceFav> favoriteList) {
        this.favoriteList = favoriteList;
    }

    @NonNull
    @Override
    public FavoriteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_annoncefav, parent, false);
        return new FavoriteViewHolder(view, favoriteList,parent.getContext());
    }

    @Override
    public void onBindViewHolder(@NonNull FavoriteViewHolder holder, int position) {
        AnnonceFav annonce = favoriteList.get(position);
        holder.bind(annonce);
    }

    @Override
    public int getItemCount() {
        return favoriteList.size();
    }
}
