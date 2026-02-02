package com.example.myapplication.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapters.ContestAdapter;
import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.models.Contest;
import com.example.myapplication.models.ContestParticipant;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class ContestsFragment extends Fragment {

    private TabLayout contestTabLayout;
    private RecyclerView contestsRecyclerView;
    private ContestAdapter contestAdapter;
    private List<Contest> contestList;
    private DatabaseHelper databaseHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_contests, container, false);

        initializeViews(view);
        setupTabs();
        setupRecyclerView();
        loadContests();

        return view;
    }

    private void initializeViews(View view) {
        contestTabLayout = view.findViewById(R.id.contest_tab_layout);
        contestsRecyclerView = view.findViewById(R.id.contests_recycler_view);
        databaseHelper = new DatabaseHelper(getContext());
        contestList = new ArrayList<>();
    }

    private void setupTabs() {
        contestTabLayout.addTab(contestTabLayout.newTab().setText("Active"));
        contestTabLayout.addTab(contestTabLayout.newTab().setText("Upcoming"));
        contestTabLayout.addTab(contestTabLayout.newTab().setText("Completed"));

        contestTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                loadContests(); // Reload contests based on selected tab
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
    }

    private void setupRecyclerView() {
        contestAdapter = new ContestAdapter(contestList, this::onContestClick);
        contestsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        contestsRecyclerView.setAdapter(contestAdapter);
    }

    private void loadContests() {
        // Load sample contests - in real app, this would come from database
        addSampleContests();
    }

    private void addSampleContests() {
        contestList.clear();

        // Sample Weekly Contest
        Contest weeklyContest = new Contest("Weekly Push-up Challenge",
                "Complete the most push-ups this week!",
                Contest.ContestType.WEEKLY,
                Contest.ContestMetric.TOTAL_EXERCISES);
        weeklyContest.setPrize("Fitness Tracker Premium");

        // Add sample participants
        ContestParticipant participant1 = new ContestParticipant("user_1", "John Doe");
        participant1.setScore(150);
        participant1.setRanking(2);
        weeklyContest.addParticipant(participant1);

        ContestParticipant participant2 = new ContestParticipant("user_2", "Jane Smith");
        participant2.setScore(200);
        participant2.setRanking(1);
        weeklyContest.addParticipant(participant2);

        ContestParticipant participant3 = new ContestParticipant("user_3", "Mike Johnson");
        participant3.setScore(120);
        participant3.setRanking(3);
        weeklyContest.addParticipant(participant3);

        contestList.add(weeklyContest);

        // Sample Monthly Contest
        Contest monthlyContest = new Contest("Monthly Weight Lifting Challenge",
                "Lift the most total weight this month!",
                Contest.ContestType.MONTHLY,
                Contest.ContestMetric.TOTAL_WEIGHT_LIFTED);
        monthlyContest.setPrize("Gym Membership for 3 months");

        ContestParticipant participant4 = new ContestParticipant("user_1", "John Doe");
        participant4.setScore(2500.5);
        participant4.setRanking(1);
        monthlyContest.addParticipant(participant4);

        ContestParticipant participant5 = new ContestParticipant("user_4", "Sarah Wilson");
        participant5.setScore(2200.0);
        participant5.setRanking(2);
        monthlyContest.addParticipant(participant5);

        contestList.add(monthlyContest);

        // Sample Bi-weekly Contest
        Contest biweeklyContest = new Contest("Bi-Weekly Consistency Challenge",
                "Maintain the longest workout streak!",
                Contest.ContestType.BIWEEKLY,
                Contest.ContestMetric.CONSISTENCY_STREAK);
        biweeklyContest.setPrize("Protein Supplements");

        ContestParticipant participant6 = new ContestParticipant("user_5", "Alex Brown");
        participant6.setScore(14);
        participant6.setRanking(1);
        biweeklyContest.addParticipant(participant6);

        ContestParticipant participant7 = new ContestParticipant("user_1", "John Doe");
        participant7.setScore(12);
        participant7.setRanking(2);
        biweeklyContest.addParticipant(participant7);

        contestList.add(biweeklyContest);

        if (contestAdapter != null) {
            contestAdapter.notifyDataSetChanged();
        }
    }

    private void onContestClick(Contest contest) {
        // Show contest details and leaderboard
        showContestDetails(contest);
    }

    private void showContestDetails(Contest contest) {
        StringBuilder details = new StringBuilder();
        details.append("Contest: ").append(contest.getName()).append("\n\n");
        details.append("Description: ").append(contest.getDescription()).append("\n\n");
        details.append("Type: ").append(contest.getTypeDisplayName()).append("\n");
        details.append("Metric: ").append(contest.getMetricDisplayName()).append("\n");
        details.append("Prize: ").append(contest.getPrize()).append("\n");
        details.append("Participants: ").append(contest.getParticipantCount()).append("\n");
        details.append("Days Remaining: ").append(contest.getDaysRemaining()).append("\n\n");

        details.append("🏆 Leaderboard:\n");
        List<ContestParticipant> leaderboard = contest.getLeaderboard();
        for (int i = 0; i < Math.min(5, leaderboard.size()); i++) {
            ContestParticipant participant = leaderboard.get(i);
            details.append(participant.getRanking()).append(". ")
                    .append(participant.getUserName()).append(" - ")
                    .append(participant.getScoreDisplay()).append("\n");
        }

        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Contest Details")
                .setMessage(details.toString())
                .setPositiveButton("Join Contest", (dialog, which) -> {
                    // Join contest logic
                })
                .setNegativeButton("Close", null)
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadContests();
    }
}