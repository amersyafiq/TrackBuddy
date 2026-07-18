package com.example.trackbuddy.activity;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.trackbuddy.R;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.trackbuddy.utils.DBHelper;
import com.example.trackbuddy.utils.NavHelper;
import com.example.trackbuddy.utils.Utils;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportActivity extends AppCompatActivity implements View.OnClickListener {
    private DBHelper dbHelper;
    private BarChart barChartGender;
    private PieChart pieChartState;
    private ImageView btnLogout;
    private int userId;
    private final int[] statePalette = new int[]{
            R.color.chart_palette_1, R.color.chart_palette_2, R.color.chart_palette_3,
            R.color.chart_palette_4, R.color.chart_palette_5, R.color.chart_palette_6,
            R.color.chart_palette_7, R.color.chart_palette_8
    };
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Utils.checkSession(this)) return;
        setContentView(R.layout.activity_report);

        dbHelper = new DBHelper(this);

        userId = Utils.getLoggedInUserId(this);

        btnLogout = findViewById(R.id.btnLogout);
        barChartGender = findViewById(R.id.barChartGender);
        pieChartState = findViewById(R.id.pieChartState);

        btnLogout.setOnClickListener(this);

        Utils.setupNavigation(this, NavHelper.Tab.REPORTS);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadGenderChart();
        loadStateChart();
        Utils.setupNavigation(this, NavHelper.Tab.REPORTS);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btnLogout) Utils.showLogoutDialog(this);
    }

    private void loadGenderChart() {
        Map<String, Integer> counts = dbHelper.getGenderCounts(userId);

        if (counts.isEmpty()) {
            barChartGender.setVisibility(View.GONE);
            findViewById(R.id.tvGenderEmptyState).setVisibility(View.VISIBLE);
            return;
        }
        barChartGender.setVisibility(View.VISIBLE);
        findViewById(R.id.tvGenderEmptyState).setVisibility(View.GONE);

        List<String> labels = new ArrayList<>();
        List<BarEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        int index = 0;

        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            String gender = entry.getKey();
            labels.add(gender);
            entries.add(new BarEntry(index++, entry.getValue()));

            int colorRes = gender.equalsIgnoreCase("Male") ? R.color.chart_male :
                           gender.equalsIgnoreCase("Female") ? R.color.chart_female : R.color.text_hint;
            colors.add(ContextCompat.getColor(this, colorRes));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Gender Distribution");
        dataSet.setColors(colors);
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(ContextCompat.getColor(this, R.color.text_primary));

        barChartGender.setData(new BarData(dataSet));
        barChartGender.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        barChartGender.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        barChartGender.getXAxis().setGranularity(1f);
        barChartGender.getXAxis().setDrawGridLines(false);
        barChartGender.getAxisLeft().setAxisMinimum(0f);
        barChartGender.getAxisRight().setEnabled(false);
        barChartGender.getDescription().setEnabled(false);
        barChartGender.getLegend().setEnabled(false);
        barChartGender.animateY(1000);
        barChartGender.invalidate();
    }

    private void loadStateChart() {
        Map<String, Integer> counts = dbHelper.getStateCounts(userId);

        if (counts.isEmpty()) {
            pieChartState.setVisibility(View.GONE);
            findViewById(R.id.tvStateEmptyState).setVisibility(View.VISIBLE);
            return;
        }
        pieChartState.setVisibility(View.VISIBLE);
        findViewById(R.id.tvStateEmptyState).setVisibility(View.GONE);

        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        int colorIdx = 0;

        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
            colors.add(ContextCompat.getColor(this, statePalette[colorIdx++ % statePalette.length]));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(12f);

        pieChartState.setData(new PieData(dataSet));
        pieChartState.setEntryLabelColor(Color.WHITE);
        pieChartState.getDescription().setEnabled(false);
        pieChartState.animateXY(1000, 1000);
        pieChartState.invalidate();
    }

}