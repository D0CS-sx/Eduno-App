package com.eduno.challenges;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import com.google.android.material.tabs.TabLayout;
import com.eduno.R;
import com.eduno.challenges.ChallengeViewState;

public class ChallengeFragment extends Fragment implements ChallengeViewModel.StateChangeListener {
    private ChallengeViewModel viewModel;
    private TabLayout challengeTabLayout;

    public ChallengeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_challenges_container, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        setupViewModel();
        setupTabs();

        // Update activity title
        if (getActivity() instanceof ChallengeActivity) {
            ((ChallengeActivity) getActivity()).setToolbarTitle("Challenges");
        }

        // Load the default fragment (Daily)
        if (savedInstanceState == null) {
            loadDailyChallengeFragment();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.addStateChangeListener(this);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (viewModel != null) {
            viewModel.removeStateChangeListener(this);
        }
    }

    @Override
    public void onStateChanged(ChallengeViewState state) {
        // Handle state changes at the parent level if needed
    }

    private void initializeViews(View view) {
        challengeTabLayout = view.findViewById(R.id.challengeTabLayout);
    }

    private void setupViewModel() {
        viewModel = new ChallengeViewModel();
        viewModel.addStateChangeListener(this);
    }

    private void setupTabs() {
        // Add tabs programmatically
        challengeTabLayout.addTab(challengeTabLayout.newTab().setText("Daily"));
        challengeTabLayout.addTab(challengeTabLayout.newTab().setText("Solo"));
        challengeTabLayout.addTab(challengeTabLayout.newTab().setText("Group"));

        challengeTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int position = tab.getPosition();
                switch (position) {
                    case 0:
                        loadDailyChallengeFragment();
                        break;
                    case 1:
                        loadSoloChallengesFragment();
                        break;
                    case 2:
                        loadGroupChallengesFragment();
                        break;
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                // Optional: Handle tab unselection
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                // Optional: Handle tab reselection
            }
        });
    }

    private void loadDailyChallengeFragment() {
        DailyChallengeFragment fragment = new DailyChallengeFragment();
        fragment.setViewModel(viewModel);
        getChildFragmentManager().beginTransaction()
                .replace(R.id.challengeFragmentContainer, fragment)
                .commit();
    }

    private void loadSoloChallengesFragment() {
        SoloChallengesFragment fragment = new SoloChallengesFragment();
        fragment.setViewModel(viewModel);
        getChildFragmentManager().beginTransaction()
                .replace(R.id.challengeFragmentContainer, fragment)
                .commit();
    }

    private void loadGroupChallengesFragment() {
        GroupChallengesFragment fragment = new GroupChallengesFragment();
        fragment.setViewModel(viewModel);
        getChildFragmentManager().beginTransaction()
                .replace(R.id.challengeFragmentContainer, fragment)
                .commit();
    }

    public ChallengeViewModel getViewModel() {
        return viewModel;
    }

    public void refreshData() {
        if (viewModel != null) {
            viewModel.refreshData();
        }
    }
}
