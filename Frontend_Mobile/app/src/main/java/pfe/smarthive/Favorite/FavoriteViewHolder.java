package pfe.smarthive.Favorite;

import android.content.Context;
import android.content.Intent;
import android.text.format.DateUtils;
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

import pfe.smarthive.DescActivity;
import pfe.smarthive.R;
import pfe.smarthive.model.Agriculteur;
import pfe.smarthive.model.Annonce;
import pfe.smarthive.model.AnnonceFav;

public class FavoriteViewHolder extends RecyclerView.ViewHolder {
    TextView t2, t3, tm;
    ImageView imageView;
    private Context context;
    private List<AnnonceFav> list;
    public FavoriteViewHolder(@NonNull View itemView, List<AnnonceFav> list, Context context) {
        super(itemView);
        this.context = context;
        imageView = itemView.findViewById(R.id.annimage);
        t2 = itemView.findViewById(R.id.anntitle);
        t3 = itemView.findViewById(R.id.anndesc);
        tm = itemView.findViewById(R.id.anndt);
        this.list = list;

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
    }

    public void bind(AnnonceFav annonce) {
        String imagePath = "/data/user/0/pfe.smarthive/cache/"+annonce.getImage();
        Glide.with(context)
                .load(imagePath)
                .into(imageView);
        t2.setText(annonce.getTitle());
        t3.setText(annonce.getDescription());
        tm.setText(String.valueOf(getTimeAgo(annonce.getDate())));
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
}
