package pfe.smarthive.History;

import android.graphics.Typeface;
import android.text.Html;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.StyleSpan;
import android.text.style.UnderlineSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Size;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

import pfe.smarthive.R;
import pfe.smarthive.model.Capteur;

public class CapteurAdapter extends RecyclerView.Adapter<CapteurAdapter.CapteurViewHolder> {

    private List<Capteur> capteurs;

    public CapteurAdapter() {
        this.capteurs = new ArrayList<>();
    }

    public void setCapteurs(List<Capteur> capteurs) {
        this.capteurs = capteurs;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CapteurViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_capteur, parent, false);
        return new CapteurViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CapteurViewHolder holder, int position) {
        Capteur capteur = capteurs.get(position);
        holder.bind(capteur);
    }

    @Override
    public int getItemCount() {
        return capteurs.size();
    }

    public static class CapteurViewHolder extends RecyclerView.ViewHolder {

        private TextView tmp, weight , temperature,mouvement,humidity,flamme;

        public CapteurViewHolder(@NonNull View itemView) {
            super(itemView);
            tmp = itemView.findViewById(R.id.textViewTmp);
            weight = itemView.findViewById(R.id.textViewWeight);
            temperature = itemView.findViewById(R.id.textViewTemperature);
            mouvement = itemView.findViewById(R.id.textViewMouvement);
            humidity = itemView.findViewById(R.id.textViewHumidity);
            flamme = itemView.findViewById(R.id.textViewFlamme);
        }

        public void bind(Capteur capteur) {

            String timestamp = "Timestamp: " + capteur.getTemp();
            SpannableString spannableString = new SpannableString(timestamp);

            spannableString.setSpan(new UnderlineSpan(), 11, 21, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            spannableString.setSpan(new UnderlineSpan(), 22, timestamp.length()-1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

            spannableString.setSpan(new AbsoluteSizeSpan(46), 11, timestamp.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

            spannableString.setSpan(new StyleSpan(Typeface.BOLD), 21, 22, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            spannableString.setSpan(new StyleSpan(Typeface.BOLD), timestamp.length()-1, timestamp.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

            tmp.setText(spannableString);
            weight.setText("Weight: " + String.format("%.2f",capteur.getWeight()) + " KG");
            temperature.setText("Temperature: " + String.format("%.2f",capteur.getTemperature())+"°C");
            mouvement.setText("Mouvement: " + capteur.getMouvement());
            humidity.setText("Humidity: " + String.format("%.2f",capteur.getHumidity())+"%");
            flamme.setText("Flamme: " + capteur.getFlamme());

        }
    }
}

