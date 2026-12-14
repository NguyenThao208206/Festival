package com.group3.fesnews.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import com.group3.fesnews.R;
import com.group3.fesnews.controller.FesService;
import com.group3.fesnews.controller.NewsService;
import com.group3.fesnews.db.FirebaseFesRepo;
import com.group3.fesnews.model.Callback;
import com.group3.fesnews.model.CategoryEnum;
import com.group3.fesnews.model.FesActivity;
import com.group3.fesnews.model.Festival;
import com.group3.fesnews.model.FilterCriteria;
import com.group3.fesnews.model.News;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SearchFragment extends Fragment {

    private EditText edtSearchKeyword;
    private ImageButton btnSearch;

    private ChipGroup chipGroupCategories;
    private ChipGroup chipGroupSuggestions;

    private View layoutSearchHome;
    private View layoutSearchResults;

    private TextView tvSearchOverview;
    private TextView tvSearchResultTitle;
    private TextView tvSearchEmpty;

    private ProgressBar progressSearch;

    private RecyclerView rvSearchResults;
    private RecyclerView rvFeaturedActivities;
    private RecyclerView rvFeaturedNews;

    private FesService fesService;
    private NewsService newsService;

    private FestivalSearchAdapter festivalAdapter;
    private FesActivityAdapter activityAdapter;
    private NewsAdapter newsAdapter;

    private CategoryEnum selectedCategory = null;

    private static final int FEATURED_LIMIT = 5;

    public SearchFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        fesService = new FesService(new FirebaseFesRepo());
        newsService = new NewsService();
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_search,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupRecyclerViews();
        setupCategoryChips();
        setupSuggestionChips();
        setupSearchEvents();

        loadFeaturedContent();
    }

    // ------------------------------------------------
    // 1. Ánh xạ View
    // ------------------------------------------------

    private void initViews(View view) {

        edtSearchKeyword = view.findViewById(R.id.edt_search_keyword);
        btnSearch = view.findViewById(R.id.btn_search);

        chipGroupCategories =
                view.findViewById(R.id.chip_group_search_categories);

        chipGroupSuggestions =
                view.findViewById(R.id.chip_group_suggestions);

        layoutSearchHome =
                view.findViewById(R.id.layout_search_home);

        layoutSearchResults =
                view.findViewById(R.id.layout_search_results);

        tvSearchOverview =
                view.findViewById(R.id.tv_search_overview);

        tvSearchResultTitle =
                view.findViewById(R.id.tv_search_result_title);

        tvSearchEmpty =
                view.findViewById(R.id.tv_search_empty);

        progressSearch =
                view.findViewById(R.id.progress_search);

        rvSearchResults =
                view.findViewById(R.id.rv_search_results);

        rvFeaturedActivities =
                view.findViewById(R.id.rv_featured_activities);

        rvFeaturedNews =
                view.findViewById(R.id.rv_featured_news);
    }

    // ------------------------------------------------
    // 2. Khởi tạo RecyclerView
    // ------------------------------------------------

    private void setupRecyclerViews() {

        festivalAdapter = new FestivalSearchAdapter();
        activityAdapter = new FesActivityAdapter();
        newsAdapter = new NewsAdapter();

        rvSearchResults.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        rvFeaturedActivities.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        rvFeaturedNews.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        rvSearchResults.setAdapter(festivalAdapter);
        rvFeaturedActivities.setAdapter(activityAdapter);
        rvFeaturedNews.setAdapter(newsAdapter);

        rvSearchResults.setNestedScrollingEnabled(false);
        rvFeaturedActivities.setNestedScrollingEnabled(false);
        rvFeaturedNews.setNestedScrollingEnabled(false);
    }

    // ------------------------------------------------
    // 3. Khởi tạo chip danh mục
    // ------------------------------------------------

    private void setupCategoryChips() {

        chipGroupCategories.removeAllViews();

        Chip allChip = createChip("Tất cả");
        allChip.setChecked(true);
        allChip.setTag(null);

        chipGroupCategories.addView(allChip);

        for (CategoryEnum category : CategoryEnum.values()) {

            Chip chip = createChip(category.getDisplayName());

            chip.setTag(category);

            chipGroupCategories.addView(chip);
        }

        chipGroupCategories.setOnCheckedStateChangeListener(
                (group, checkedIds) -> {

                    selectedCategory = null;

                    if (checkedIds.isEmpty()) {
                        return;
                    }

                    View selectedView =
                            group.findViewById(checkedIds.get(0));

                    if (selectedView != null
                            && selectedView.getTag() instanceof CategoryEnum) {

                        selectedCategory =
                                (CategoryEnum) selectedView.getTag();
                    }
                }
        );
    }

    private Chip createChip(String text) {

        Chip chip = new Chip(requireContext());

        chip.setText(text);
        chip.setCheckable(true);
        chip.setClickable(true);
        chip.setChipCornerRadius(24f);

        return chip;
    }

    // ------------------------------------------------
    // 4. Từ khóa gợi ý
    // ------------------------------------------------

    private void setupSuggestionChips() {

        chipGroupSuggestions.removeAllViews();

        List<String> suggestions = Arrays.asList(
                "Lễ hội truyền thống",
                "Đà Lạt",
                "Đà Nẵng",
                "Lễ hội âm nhạc",
                "Lễ hội lịch sử",
                "Ẩm thực"
        );

        for (String keyword : suggestions) {

            Chip chip = createChip(keyword);

            chip.setOnClickListener(v -> {

                edtSearchKeyword.setText(keyword);

                edtSearchKeyword.setSelection(keyword.length());

                searchFestivals();
            });

            chipGroupSuggestions.addView(chip);
        }
    }

    // ------------------------------------------------
    // 5. Sự kiện tìm kiếm
    // ------------------------------------------------

    private void setupSearchEvents() {

        btnSearch.setOnClickListener(v -> searchFestivals());

        edtSearchKeyword.setOnEditorActionListener(
                (textView, actionId, event) -> {

                    if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                        searchFestivals();
                        return true;
                    }

                    return false;
                }
        );
    }

    // ------------------------------------------------
    // 6. Tải nội dung nổi bật ban đầu
    // ------------------------------------------------

    private void loadFeaturedContent() {

        FilterCriteria criteria = new FilterCriteria.Builder()
                .build();

        fesService.getFestivals(
                criteria,
                new Callback<List<Festival>>() {

                    @Override
                    public void onSuccess(List<Festival> festivals) {

                        if (!isAdded()) return;

                        if (festivals == null) {
                            festivals = new ArrayList<>();
                        }

                        tvSearchOverview.setText(
                                "Hiện có " + festivals.size()
                                        + " lễ hội đang được giới thiệu. "
                                        + "Khám phá các hoạt động và sự kiện "
                                        + "văn hóa nổi bật."
                        );

                        loadFeaturedActivities(festivals);
                    }

                    @Override
                    public void onError(Exception e) {

                        if (!isAdded()) return;

                        tvSearchOverview.setText(
                                "Chưa thể tải dữ liệu lễ hội."
                        );
                    }
                }
        );

        loadFeaturedNews();
    }

    // ------------------------------------------------
    // 7. Lấy hoạt động nổi bật
    // ------------------------------------------------

    private void loadFeaturedActivities(List<Festival> festivals) {

        List<FesActivityAdapter.ActivityItem> activityItems =
                new ArrayList<>();

        for (Festival festival : festivals) {

            if (festival.getActivities() == null) {
                continue;
            }

            for (FesActivity activity : festival.getActivities()) {

                if (activity == null) {
                    continue;
                }

                activityItems.add(
                        new FesActivityAdapter.ActivityItem(
                                activity,
                                festival.getName()
                        )
                );

                if (activityItems.size() >= FEATURED_LIMIT) {
                    break;
                }
            }

            if (activityItems.size() >= FEATURED_LIMIT) {
                break;
            }
        }

        activityAdapter.setData(activityItems);
    }

    // ------------------------------------------------
    // 8. Lấy tin tức nổi bật
    // ------------------------------------------------

    private void loadFeaturedNews() {

        newsService.getApprovedNews(new Callback<List<News>>() {

            @Override
            public void onSuccess(List<News> newsList) {

                if (!isAdded()) return;

                List<News> featuredNews = new ArrayList<>();

                if (newsList != null) {

                    int limit = Math.min(
                            FEATURED_LIMIT,
                            newsList.size()
                    );

                    featuredNews.addAll(
                            newsList.subList(0, limit)
                    );
                }

                newsAdapter.setData(featuredNews);
            }

            @Override
            public void onError(Exception e) {

                if (!isAdded()) return;

                newsAdapter.setData(new ArrayList<>());
            }
        });
    }

    // ------------------------------------------------
    // 9. Tìm kiếm lễ hội
    // ------------------------------------------------

    private void searchFestivals() {

        String keyword = edtSearchKeyword.getText()
                .toString()
                .trim();

        // Chuyển từ nội dung mặc định sang kết quả
        layoutSearchHome.setVisibility(View.GONE);
        layoutSearchResults.setVisibility(View.VISIBLE);

        progressSearch.setVisibility(View.VISIBLE);
        tvSearchEmpty.setVisibility(View.GONE);

        festivalAdapter.setData(new ArrayList<>());

        tvSearchResultTitle.setText(
                keyword.isEmpty()
                        ? "Kết quả tìm kiếm"
                        : "Kết quả cho: " + keyword
        );

        // Tạo tiêu chí tìm kiếm
        FilterCriteria.Builder builder =
                new FilterCriteria.Builder();

        if (!keyword.isEmpty()) {
            builder.setKeyword(keyword);
        }

        if (selectedCategory != null) {
            builder.setCategory(selectedCategory);
        }

        FilterCriteria criteria = builder.build();

        // Gọi Service để tìm kiếm
        fesService.getFestivals(
                criteria,
                new Callback<List<Festival>>() {

                    @Override
                    public void onSuccess(List<Festival> festivals) {

                        if (!isAdded()) return;

                        progressSearch.setVisibility(View.GONE);

                        if (festivals == null || festivals.isEmpty()) {

                            festivalAdapter.setData(
                                    new ArrayList<>()
                            );

                            tvSearchEmpty.setText(
                                    "Không tìm thấy lễ hội phù hợp."
                            );

                            tvSearchEmpty.setVisibility(View.VISIBLE);

                        } else {

                            festivalAdapter.setData(festivals);

                            tvSearchEmpty.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onError(Exception e) {

                        if (!isAdded()) return;

                        progressSearch.setVisibility(View.GONE);

                        tvSearchEmpty.setText(
                                "Đã xảy ra lỗi khi tìm kiếm. Vui lòng thử lại."
                        );

                        tvSearchEmpty.setVisibility(View.VISIBLE);

                        Toast.makeText(
                                requireContext(),
                                "Lỗi: " + e.getMessage(),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }
}