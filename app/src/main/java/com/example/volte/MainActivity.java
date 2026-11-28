package com.example.volte;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    private int selectedTab = R.id.nav_home;

    private DatabaseHelper database;
    private HomePage homePage;
    private HistoryPage historyPage;
    private BillDetailsPage detailsPage;

    private View homeView;
    private View historyView;
    private View detailsView;
    private View aboutView;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tabs);

        setupInsets();

        homeView = findViewById(R.id.pageHome);
        historyView = findViewById(R.id.pageHistory);
        detailsView = findViewById(R.id.pageDetail);
        aboutView = findViewById(R.id.pageAbout);
        bottomNav = findViewById(R.id.bottomNav);

        int month = Calendar.getInstance().get(Calendar.MONTH);
        long openedBillId = -1;

        if (savedInstanceState != null) {
            selectedTab = savedInstanceState.getInt("selectedTab", R.id.nav_home);
            month = savedInstanceState.getInt("selectedMonth", month);
            openedBillId = savedInstanceState.getLong("openedBillId", -1);
        }

        database = new DatabaseHelper(this);
        historyPage = new HistoryPage(historyView, database, this::openBillDetails);
        detailsPage = new BillDetailsPage(
                detailsView, database,
                () -> showTab(R.id.nav_history),
                historyPage::refresh
        );
        homePage = new HomePage(homeView, getWindow(), database, month, () -> {
            historyPage.refresh();
            bottomNav.setSelectedItemId(R.id.nav_history);
        });

        setupBottomNavigation();

        if (selectedTab == R.id.nav_history && openedBillId != -1) {
            openBillDetails(openedBillId);
        }
    }

    private void setupInsets() {
        View root = findViewById(R.id.tabsRoot);

        WindowCompat.getInsetsController(getWindow(), root)
                .setAppearanceLightStatusBars(false);
        WindowCompat.getInsetsController(getWindow(), root)
                .setAppearanceLightNavigationBars(false);

        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.displayCutout()
            );
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        ViewCompat.requestApplyInsets(root);
    }

    private void setupBottomNavigation() {
        bottomNav.setSaveEnabled(false);

        ColorStateList iconColors = new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{Color.parseColor("#F2B8D7"), Color.parseColor("#D0B5E7")}
        );

        bottomNav.setItemIconTintList(iconColors);
        bottomNav.setItemActiveIndicatorEnabled(true);
        bottomNav.setItemActiveIndicatorColor(
                ColorStateList.valueOf(Color.parseColor("#63436F"))
        );

        bottomNav.setSelectedItemId(selectedTab);
        showTab(selectedTab);

        bottomNav.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });
        bottomNav.setOnItemReselectedListener(item -> showTab(item.getItemId()));
    }

    private void showTab(int tabId) {
        selectedTab = tabId;
        detailsPage.close();
        detailsView.setVisibility(View.GONE);

        homeView.setVisibility(tabId == R.id.nav_home ? View.VISIBLE : View.GONE);
        historyView.setVisibility(tabId == R.id.nav_history ? View.VISIBLE : View.GONE);
        aboutView.setVisibility(tabId == R.id.nav_about ? View.VISIBLE : View.GONE);
    }

    private void openBillDetails(long billId) {
        if (!detailsPage.open(billId)) {
            historyPage.refresh();
            showTab(R.id.nav_history);
            return;
        }

        historyView.setVisibility(View.GONE);
        detailsView.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putInt("selectedTab", selectedTab);
        outState.putInt("selectedMonth", homePage.getSelectedMonth());
        outState.putLong("openedBillId", detailsPage.getOpenedBillId());
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        if (database != null) {
            database.close();
        }
        super.onDestroy();
    }
}