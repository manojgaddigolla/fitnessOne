package com.example.myapplication;

import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.myapplication.fragments.DashboardFragment;
import com.example.myapplication.fragments.ExercisesFragment;
import com.example.myapplication.fragments.RoutinesFragment;
import com.example.myapplication.fragments.ProgressFragment;
import com.example.myapplication.fragments.ContestsFragment;
import com.example.myapplication.database.DatabaseHelper;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final String CURRENT_FRAGMENT_TAG = "current_fragment";

    private BottomNavigationView bottomNavigationView;
    private FragmentManager fragmentManager;
    private DatabaseHelper databaseHelper;
    private String currentFragmentTag = "dashboard";

    // Fragment instances for better memory management
    private DashboardFragment dashboardFragment;
    private ExercisesFragment exercisesFragment;
    private RoutinesFragment routinesFragment;
    private ProgressFragment progressFragment;
    private ContestsFragment contestsFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        try {
            initializeComponents();
            setupBottomNavigation();

            // Restore fragment state or load default
            if (savedInstanceState != null) {
                currentFragmentTag = savedInstanceState.getString(CURRENT_FRAGMENT_TAG, "dashboard");
                restoreFragmentState();
            } else {
                loadDefaultFragment();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error initializing MainActivity", e);
            // Handle initialization error gracefully
            finish();
        }
    }

    private void initializeComponents() {
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        fragmentManager = getSupportFragmentManager();
        databaseHelper = new DatabaseHelper(this);

        // Initialize fragment instances
        dashboardFragment = new DashboardFragment();
        exercisesFragment = new ExercisesFragment();
        routinesFragment = new RoutinesFragment();
        progressFragment = new ProgressFragment();
        contestsFragment = new ContestsFragment();
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                return handleNavigationItemSelected(item);
            }
        });

        // Set default selection
        bottomNavigationView.setSelectedItemId(R.id.nav_dashboard);
    }

    private boolean handleNavigationItemSelected(@NonNull MenuItem item) {
        Fragment fragment = null;
        String tag = null;
        int itemId = item.getItemId();

        if (itemId == R.id.nav_dashboard) {
            fragment = dashboardFragment;
            tag = "dashboard";
        } else if (itemId == R.id.nav_exercises) {
            fragment = exercisesFragment;
            tag = "exercises";
        } else if (itemId == R.id.nav_routines) {
            fragment = routinesFragment;
            tag = "routines";
        } else if (itemId == R.id.nav_progress) {
            fragment = progressFragment;
            tag = "progress";
        } else if (itemId == R.id.nav_contests) {
            fragment = contestsFragment;
            tag = "contests";
        }

        if (fragment != null && !tag.equals(currentFragmentTag)) {
            return loadFragment(fragment, tag);
        }
        return false;
    }

    private void loadDefaultFragment() {
        loadFragment(dashboardFragment, "dashboard");
    }

    private void restoreFragmentState() {
        Fragment fragment = null;

        switch (currentFragmentTag) {
            case "dashboard":
                fragment = dashboardFragment;
                break;
            case "exercises":
                fragment = exercisesFragment;
                break;
            case "routines":
                fragment = routinesFragment;
                break;
            case "progress":
                fragment = progressFragment;
                break;
            case "contests":
                fragment = contestsFragment;
                break;
            default:
                fragment = dashboardFragment;
                currentFragmentTag = "dashboard";
                break;
        }

        if (fragment != null) {
            loadFragment(fragment, currentFragmentTag);
        }
    }

    private boolean loadFragment(Fragment fragment, String tag) {
        if (fragment != null) {
            try {
                FragmentTransaction transaction = fragmentManager.beginTransaction();

                // Add smooth animation
                transaction.setCustomAnimations(
                        android.R.anim.fade_in,
                        android.R.anim.fade_out
                );

                transaction.replace(R.id.fragment_container, fragment, tag);
                transaction.commit();

                currentFragmentTag = tag;
                return true;

            } catch (Exception e) {
                Log.e(TAG, "Error loading fragment: " + tag, e);
                return false;
            }
        }
        return false;
    }

    public void selectBottomNavigationItem(int itemId) {
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(itemId);
        }
    }

    public DatabaseHelper getDatabaseHelper() {
        return databaseHelper;
    }

    // Public method for fragments to refresh other fragments
    public void refreshFragment(String fragmentTag) {
        Fragment fragment = fragmentManager.findFragmentByTag(fragmentTag);
        if (fragment != null && fragment.isVisible()) {
            // Refresh the visible fragment
            FragmentTransaction transaction = fragmentManager.beginTransaction();
            transaction.detach(fragment).attach(fragment).commit();
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(CURRENT_FRAGMENT_TAG, currentFragmentTag);
    }

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) {
            databaseHelper.close();
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        // If not on dashboard, navigate to dashboard, otherwise exit
        if (!currentFragmentTag.equals("dashboard")) {
            bottomNavigationView.setSelectedItemId(R.id.nav_dashboard);
        } else {
            super.onBackPressed();
        }
    }
}