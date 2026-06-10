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

public class WeightActivity extends AppCompatActivity {
    ImageView back;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weight);

        back = findViewById(R.id.back_arrow3);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(WeightActivity.this, DetailsActivity.class));
                finish();
            }
        });

        LineChart lineChart = findViewById(R.id.lineChart);

        SharedPreferences sharedPreferences = getSharedPreferences("weightData", Context.MODE_PRIVATE);
        Set<String> weightSet = sharedPreferences.getStringSet("weights", new HashSet<>());
        Log.d("WeightData", "" + weightSet);
        ArrayList<Entry> entries = new ArrayList<>();
        int index = 0;
        for (String weightString : weightSet) {
            try {
                float weightValue = Float.parseFloat(weightString);
                entries.add(new Entry(index++, weightValue));
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }

        LineDataSet dataSet = new LineDataSet(entries, "Données de poids");
        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);
        lineChart.invalidate();

        YAxis leftAxis = lineChart.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setAxisMaximum(10000f);
        leftAxis.setDrawLabels(true);
        leftAxis.setDrawGridLines(true);
        leftAxis.setDrawAxisLine(true);

        YAxis rightAxis = lineChart.getAxisRight();
        rightAxis.setAxisMinimum(0f);
        rightAxis.setAxisMaximum(10000f);
        rightAxis.setDrawLabels(false);
        rightAxis.setDrawGridLines(false);
        rightAxis.setDrawAxisLine(false);

        dataSet.setColor(Color.BLUE);
        dataSet.setValueTextColor(Color.RED);
        lineChart.getDescription().setText("Graphique de poids");
        lineChart.animateX(1000);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(WeightActivity.this, DetailsActivity.class));
        finish();
    }
}
