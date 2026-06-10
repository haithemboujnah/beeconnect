package pfe.smarthive.Annonce.adapter;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.text.format.DateUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import pfe.smarthive.Api.Apis;
import pfe.smarthive.Api.Service;
import pfe.smarthive.Favorite.FavoriteAdapter;
import pfe.smarthive.DescActivity;
import pfe.smarthive.R;
import pfe.smarthive.model.Agriculteur;
import pfe.smarthive.model.Annonce;
import pfe.smarthive.model.AnnonceFav;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.POST;
import retrofit2.http.Path;

public class AnnonceViewHolder extends RecyclerView.ViewHolder {
    ImageView imageView,fav;
    TextView t2, t3,tm;
    private AnnonceAdapter adapter;
    private Context context;
    private List<Annonce> list;
    SharedPreferences sharedPreferences,sharedPreferences2;
    private boolean isFavorited = false;
    public AnnonceViewHolder(@NonNull View itemView, List<Annonce> list, Context context, AnnonceAdapter adapter ) {
        super(itemView);
        this.context = context;
        imageView = itemView.findViewById(R.id.annimage);
        t2 = itemView.findViewById(R.id.anntitle);
        t3 = itemView.findViewById(R.id.anndesc);
        tm =itemView.findViewById(R.id.anndt);
        fav = itemView.findViewById(R.id.fav);
        this.list = list;
        this.adapter = adapter;

        itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, DescActivity.class);
                intent.putExtra("annImg", list.get(getAdapterPosition()).getImage());
                intent.putExtra("annname", list.get(getAdapterPosition()).getTitle());
                intent.putExtra("annDes", list.get(getAdapterPosition()).getDescription());
                Agriculteur agriculteur = list.get(getAdapterPosition()).getAgriculteur();
                if (agriculteur != null) {
                    intent.putExtra("annagrid", agriculteur.getAgriId());
                    intent.putExtra("annagr", agriculteur.getNom());
                    intent.putExtra("numero", agriculteur.getLignedecontact());
                }
                context.startActivity(intent);
            }
        });

        sharedPreferences = context.getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        Long apiculteurId = sharedPreferences.getLong("apiculteur_Id", -1);
        Long agriculteurId = sharedPreferences.getLong("agriculteur_Id", -1);

        if (agriculteurId != -1) {
         fav.setVisibility(View.INVISIBLE);
        } else {
            updateFavoriteIcon();
        }

        fav.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isFavorited = !isFavorited;
                updateFavoriteIcon();
                sharedPreferences2 = context.getSharedPreferences("fav", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences2.edit();
                editor.putBoolean("isFavorited_" + list.get(getAdapterPosition()).getAnnonceId()+"."+apiculteurId, isFavorited);
                editor.apply();

                Long annid = list.get(getAdapterPosition()).getAnnonceId();
                String img = list.get(getAdapterPosition()).getImage();
                String title = list.get(getAdapterPosition()).getTitle();
                String desc = list.get(getAdapterPosition()).getDescription();
                String date = list.get(getAdapterPosition()).getDate();
                Long agr = list.get(getAdapterPosition()).getAgriculteur().getAgriId();
                if (isFavorited) {
                    addFavorite(apiculteurId,agr,annid,img,title,desc,date);
                } else {
                    long annfavId = list.get(getAdapterPosition()).getAnnonceId();
                    removeFavorite(annfavId);
                }
            }
        });
    }

    private void updateFavoriteIcon() {
        if (isFavorited) {
            fav.setImageResource(R.drawable.favo);
        } else {
            fav.setImageResource(R.drawable.fav);
        }
    }
    public void bind(Annonce ann) {
        sharedPreferences = context.getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        Long apiculteurId = sharedPreferences.getLong("apiculteur_Id", -1);


        String imagePath = "/data/user/0/pfe.smarthive/cache/"+ann.getImage();

        sharedPreferences2 = context.getSharedPreferences("fav", Context.MODE_PRIVATE);
        boolean isFavoritedFromPrefs = sharedPreferences2.getBoolean("isFavorited_" + ann.getAnnonceId()+"."+apiculteurId, false);
        isFavorited = isFavoritedFromPrefs;
        updateFavoriteIcon();

        Glide.with(context)
                .load(imagePath)
                .into(imageView);
        t2.setText(String.valueOf(ann.getTitle()));
        t3.setText(String.valueOf(ann.getDescription()));
        tm.setText(String.valueOf(getTimeAgo(ann.getDate())));
    }

    private String getTimeAgo(String inputDate) {
        if (inputDate == null) {
            return "";
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        try {
            Date date = sdf.parse(inputDate);
            long timeInMillis = date.getTime();
            long now = System.currentTimeMillis();
            long differenceMillis = now - timeInMillis;

            if (differenceMillis < DateUtils.MINUTE_IN_MILLIS) {
                return "now";
            } else if (differenceMillis < DateUtils.HOUR_IN_MILLIS) {
                long minutes = differenceMillis / DateUtils.MINUTE_IN_MILLIS;
                return minutes + " min ago";
            } else {
                return DateUtils.getRelativeTimeSpanString(timeInMillis, now, DateUtils.HOUR_IN_MILLIS).toString();
            }
        } catch (ParseException e) {
            e.printStackTrace();
            return inputDate;
        }
    }

    private void addFavorite(Long apiculteurId,Long agriculteurId, Long annid, String img, String title, String desc, String date) {
        Service service = new Apis().getService();

        AnnonceFav annonceFav = new AnnonceFav(annid, img, title, desc, date);

        Call<AnnonceFav> call = service.addAnnonceFav(apiculteurId,agriculteurId, annonceFav);
        call.enqueue(new Callback<AnnonceFav>() {
            @Override
            public void onResponse(Call<AnnonceFav> call, Response<AnnonceFav> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(context, "Favorite", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(context, "Failed to add to in favorites", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<AnnonceFav> call, Throwable t) {
                Toast.makeText(context, "Failed to add to favorites", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void removeFavorite(Long annfavId) {
        Service service = new Apis().getService();
        Call<Void> call = service.deleteAnnonceFav(annfavId);
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(context, "Unfavorite", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(context, "Failed to remove from favorites", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(context, "Failed to remove from favorites", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
