package com.example.greenapk;

import android.graphics.Color;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;

// Import BarChartView dari package yang sama
import com.example.greenapk.BarchartView;

public class MainActivity extends AppCompatActivity {

    private TextView tvSuhu, tvKelembapan, tvPompa;
    private TextView tvAverage;
    private TextView tabSuhu, tabKelembapan;
    private BarchartView barChart;

    private View navBeranda, navGrafik, navNotifikasi, navProfil;

    private final float[] dataSuhu       = {29f, 31f, 30f, 32f, 28f, 33f, 27f};
    private final float[] dataKelembapan = {67.21f, 36.53f, 67.11f, 48.68f, 68.5f, 86.09f, 62.55f};
    private final String[] days          = {"Senin","Selasa","Rabu","Kamis","Jumat","Sabtu","Minggu"};

    private boolean isShowingSuhu = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupSensorData();
        setupChart();
        setupTabListeners();
        setupBottomNav();
    }

    private void initViews() {
        tvSuhu        = findViewById(R.id.tvSuhu);
        tvKelembapan  = findViewById(R.id.tvKelembapan);
        tvPompa       = findViewById(R.id.tvPompa);
        tvAverage     = findViewById(R.id.tvAverage);
        tabSuhu       = findViewById(R.id.tabSuhu);
        tabKelembapan = findViewById(R.id.tabKelembapan);
        barChart      = findViewById(R.id.barChart);
        navBeranda    = findViewById(R.id.navBeranda);
        navGrafik     = findViewById(R.id.navGrafik);
        navNotifikasi = findViewById(R.id.navNotifikasi);
        navProfil     = findViewById(R.id.navProfil);
    }

    private void setupSensorData() {
        tvSuhu.setText("27°");
        tvKelembapan.setText("60%");
        tvPompa.setText("On");
    }

    private void setupChart() {
        barChart.setData(dataKelembapan, days, "#1565C0");
        updateAverage(dataKelembapan, "Kelembapan");
        isShowingSuhu = false;
        setTabActive(false);
    }

    private void setupTabListeners() {
        tabSuhu.setOnClickListener(v -> {
            if (!isShowingSuhu) {
                isShowingSuhu = true;
                setTabActive(true);
                barChart.setData(dataSuhu, days, "#E64A19");
                updateAverage(dataSuhu, "Suhu");
            }
        });

        tabKelembapan.setOnClickListener(v -> {
            if (isShowingSuhu) {
                isShowingSuhu = false;
                setTabActive(false);
                barChart.setData(dataKelembapan, days, "#1565C0");
                updateAverage(dataKelembapan, "Kelembapan");
            }
        });
    }

    private void setTabActive(boolean suhuActive) {
        if (suhuActive) {
            tabSuhu.setBackgroundColor(Color.parseColor("#2E7D32"));
            tabSuhu.setTextColor(Color.WHITE);
            tabKelembapan.setBackgroundColor(Color.TRANSPARENT);
            tabKelembapan.setTextColor(Color.parseColor("#9E9E9E"));
        } else {
            tabKelembapan.setBackgroundColor(Color.parseColor("#2E7D32"));
            tabKelembapan.setTextColor(Color.WHITE);
            tabSuhu.setBackgroundColor(Color.TRANSPARENT);
            tabSuhu.setTextColor(Color.parseColor("#9E9E9E"));
        }
    }

    private void updateAverage(float[] data, String label) {
        float sum = 0;
        for (float v : data) sum += v;
        float avg = sum / data.length;
        String unit = label.equals("Suhu") ? "°" : "%";
        tvAverage.setText("Rata-rata : " + String.format("%.0f", avg) + unit);
    }

    private void setupBottomNav() {
        navBeranda.setOnClickListener(v -> highlightNav(0));
        navGrafik.setOnClickListener(v -> {
            highlightNav(1);
            Toast.makeText(this, "Grafik", Toast.LENGTH_SHORT).show();
        });
        navNotifikasi.setOnClickListener(v -> {
            highlightNav(2);
            Toast.makeText(this, "Notifikasi", Toast.LENGTH_SHORT).show();
        });
        navProfil.setOnClickListener(v -> {
            highlightNav(3);
            Toast.makeText(this, "Profil", Toast.LENGTH_SHORT).show();
        });
    }

    private void highlightNav(int index) {
        int[] navIds = {R.id.navBeranda, R.id.navGrafik, R.id.navNotifikasi, R.id.navProfil};
        for (int i = 0; i < navIds.length; i++) {
            ViewGroup nav = (ViewGroup) findViewById(navIds[i]);
            TextView label = (TextView) nav.getChildAt(1);
            label.setTextColor(i == index
                    ? Color.parseColor("#2E7D32")
                    : Color.parseColor("#9E9E9E"));
        }
    }
}