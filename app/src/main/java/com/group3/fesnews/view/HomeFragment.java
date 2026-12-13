package com.group3.fesnews.view;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.group3.fesnews.R;
import com.group3.fesnews.controller.BookmarkService;
import com.group3.fesnews.controller.FeaturedFestivalAdapter;
import com.group3.fesnews.controller.FesService;
import com.group3.fesnews.controller.RecommendedFestivalAdapter;
import com.group3.fesnews.controller.SessionManager;
import com.group3.fesnews.db.Callback;
import com.group3.fesnews.db.FirebaseFesRepo;
import com.group3.fesnews.model.Account;
import com.group3.fesnews.model.CategoryEnum;
import com.group3.fesnews.model.Festival;
import com.group3.fesnews.model.FilterCriteria;

import java.util.List;

public class HomeFragment extends Fragment {
    private TextView tvHomeAvatar, tvHomeGreeting;
    private MaterialButton btnHeaderLogin;
    private ProgressBar progressHome;
    private RecyclerView rvRecommended, rvFeatured;
    private ChipGroup chipGroupCategories;
    private FeaturedFestivalAdapter featuredAdapter;

    private final FesService fesService = new FesService(new FirebaseFesRepo());
    private final BookmarkService bookmarkService = new BookmarkService();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        tvHomeAvatar = view.findViewById(R.id.tv_home_avatar);
        tvHomeGreeting = view.findViewById(R.id.tv_home_greeting);
        btnHeaderLogin = view.findViewById(R.id.btn_header_login);
        progressHome = view.findViewById(R.id.progress_home);
        rvRecommended = view.findViewById(R.id.rv_recommended_festivals);
        rvFeatured = view.findViewById(R.id.rv_featured_festivals);
        chipGroupCategories = view.findViewById(R.id.chip_group_home_categories);

        rvRecommended.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        rvFeatured.setLayoutManager(new LinearLayoutManager(requireContext()));

        view.findViewById(R.id.btn_home_search).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).switchToTab(R.id.search);
            }
        });

        setupCategoryChips();
        loadFestivals(null);
        return view;
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void onResume() {
        super.onResume();
        updateHeaderAuthState();
        if (featuredAdapter != null) featuredAdapter.notifyDataSetChanged();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) onResume();
    }

    @SuppressLint("SetTextI18n")
    private void updateHeaderAuthState() {
        Account user = SessionManager.getInstance().getCurrentUser();
        if (user == null) {
            btnHeaderLogin.setVisibility(View.VISIBLE);
            tvHomeGreeting.setText("Xin chào GUEST 👋");
            tvHomeAvatar.setText("GU");
            btnHeaderLogin.setOnClickListener(v ->
                    startActivity(new Intent(requireContext(), LoginActivity.class))
            );
        } else {
            btnHeaderLogin.setVisibility(View.GONE);
            tvHomeGreeting.setText("Xin chào, " + user.getName() + " 👋");
            String initials = user.getName() != null && !user.getName().isEmpty()
                    ? user.getName().substring(0, 1).toUpperCase() : "US";
            tvHomeAvatar.setText(initials);
        }
    }

    private void setupCategoryChips() {
        Chip allChip = new Chip(requireContext());
        allChip.setText("Tất cả");
        allChip.setCheckable(true);
        allChip.setChecked(true);
        allChip.setOnClickListener(v -> loadFestivals(null));
        chipGroupCategories.addView(allChip);

        for (CategoryEnum cat : CategoryEnum.values()) {
            Chip chip = new Chip(requireContext());
            chip.setText(cat.getDisplayName());
            chip.setCheckable(true);
            chip.setOnClickListener(v -> loadFestivals(cat));
            chipGroupCategories.addView(chip);
        }
    }

    private void loadFestivals(@Nullable CategoryEnum category) {
        progressHome.setVisibility(View.VISIBLE);
        FilterCriteria crit = new FilterCriteria.Builder().setCategory(category).build();
        fesService.getFestivals(crit, new Callback<List<Festival>>() {
            @Override
            public void onSuccess(List<Festival> result) {
                progressHome.setVisibility(View.GONE);
                rvRecommended.setAdapter(new RecommendedFestivalAdapter(sortByInterest(result), HomeFragment.this::openDetail));
                featuredAdapter = new FeaturedFestivalAdapter(result, bookmarkService, HomeFragment.this::openDetail);
                rvFeatured.setAdapter(featuredAdapter);
            }

            @Override
            public void onError(Exception e) {
                progressHome.setVisibility(View.GONE);
                Toast.makeText(requireContext(), "ERROR: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Recommend for u
    private List<Festival> sortByInterest(List<Festival> source) {
        Account user = SessionManager.getInstance().getCurrentUser();
        if (user == null || user.getInterestedCat().isEmpty()) return source;
        List<Festival> sorted = new java.util.ArrayList<>(source);
        java.util.Collections.sort(sorted, (a, b) -> {
            boolean ia = a.getCat() != null && user.getInterestedCat().contains(a.getCat());
            boolean ib = b.getCat() != null && user.getInterestedCat().contains(b.getCat());
            if (ia != ib) return ia ? -1 : 1;
            return Long.compare(a.getStartDate(), b.getStartDate());
        });
        return sorted;
    }

    private void openDetail(Festival fes) {
        Intent intent = new Intent(requireContext(), FestivalDetailActivity.class);
        intent.putExtra(FestivalDetailActivity.EXTRA_FESTIVAL_ID, fes.getId());
        startActivity(intent);
    }
}
