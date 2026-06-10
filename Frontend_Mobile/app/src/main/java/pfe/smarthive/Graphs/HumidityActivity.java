package pfe.smarthive.Graphs;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import pfe.smarthive.DetailsActivity;
import pfe.smarthive.R;

public class HumidityActivity extends AppCompatActivity {
    ImageView back;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_humidity);

        back = findViewById(R.id.back_arrow3);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HumidityActivity.this, DetailsActivity.class));
                finish();
            }
        });

        LineChart lineChart = findViewById(R.id.lineChart);

        SharedPreferences sharedPreferences = getSharedPreferences("humidityData", Context.MODE_PRIVATE);
        Set<String> humiditySet = sharedPreferences.getStringSet("humidities", new HashSet<>());
        Log.d("HumidityData", "" + humiditySet);
        ArrayList<Entry> entries = new ArrayList<>();
        int index = 0;
        for (String humiString : humiditySet) {
            try {
                float humiValue = Float.parseFloat(humiString);
                entries.add(new Entry(index++, humiValue));
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }

        LineDataSet dataSet = new LineDataSet(entries, "Données de humidité");
        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);
        lineChart.invalidate();

        YAxis leftAxis = lineChart.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setAxisMaximum(100f);

        YAxis rightAxis = lineChart.getAxisRight();
        rightAxis.setAxisMinimum(0f);
        rightAxis.setAxisMaximum(100f);

        dataSet.setColor(Color.BLUE);
        dataSet.setValueTextColor(Color.RED);
        lineChart.getDescription().setText("Graphique de humidité");
        lineChart.animateX(1000);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(HumidityActivity.this, DetailsActivity.class));
        finish();
    }
}
