package com.group3.fesnews.view;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.tabs.TabLayout;
import com.group3.fesnews.R;
import com.group3.fesnews.controller.AdminFestivalAdapter;
import com.group3.fesnews.controller.AdminNewsAdapter;
import com.group3.fesnews.controller.BookmarkService;
import com.group3.fesnews.controller.FesService;
import com.group3.fesnews.controller.NewsService;
import com.group3.fesnews.controller.SessionManager;
import com.group3.fesnews.db.Callback;
import com.group3.fesnews.db.FirebaseFesRepo;
import com.group3.fesnews.model.Address;
import com.group3.fesnews.model.CategoryEnum;
import com.group3.fesnews.model.FesActivity;
import com.group3.fesnews.model.Festival;
import com.group3.fesnews.model.FilterCriteria;
import com.group3.fesnews.model.Location;
import com.group3.fesnews.model.News;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class AdminFragment extends Fragment {
    private final FesService fesService = new FesService(new FirebaseFesRepo());
    private final NewsService newsService = new NewsService();
    private final BookmarkService bookmarkService = new BookmarkService();

    private TextView tvStatTotal, tvStatPending, tvStatLikes, tvAnalytics;
    private RecyclerView rvPending, rvFestivals;
    private View sectionRss, sectionFestivals, sectionStats;
    private TextView tvRssEmpty;

    private final List<Festival> festivals = new ArrayList<>();
    private final SimpleDateFormat dateFmt = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    @SuppressLint("SetTextI18n")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin, container, false);
        tvStatTotal = view.findViewById(R.id.tv_stat_total_festivals);
        tvStatPending = view.findViewById(R.id.tv_stat_pending_news);
        tvStatLikes = view.findViewById(R.id.tv_stat_total_likes);
        tvAnalytics = view.findViewById(R.id.tv_admin_analytics_summary);
        rvPending = view.findViewById(R.id.rv_pending_rss_news);
        rvFestivals = view.findViewById(R.id.rv_admin_festivals);
        sectionRss = view.findViewById(R.id.section_admin_rss);
        sectionFestivals = view.findViewById(R.id.section_admin_festivals);
        sectionStats = view.findViewById(R.id.section_admin_stats);
        rvPending.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvFestivals.setLayoutManager(new LinearLayoutManager(requireContext()));

        tvRssEmpty = new TextView(requireContext());
        tvRssEmpty.setText("Không có tin chờ duyệt.");
        tvRssEmpty.setTextColor(requireContext().getColor(R.color.text_secondary));
        tvRssEmpty.setVisibility(View.GONE);
        ((ViewGroup) sectionRss).addView(tvRssEmpty);

        TabLayout tabs = view.findViewById(R.id.tab_admin_sections);
        tabs.addTab(tabs.newTab().setText("Duyệt tin RSS"));
        tabs.addTab(tabs.newTab().setText("Quản lý lễ hội"));
        tabs.addTab(tabs.newTab().setText("Thống kê"));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int p = tab.getPosition();
                sectionRss.setVisibility(p == 0 ? View.VISIBLE : View.GONE);
                sectionFestivals.setVisibility(p == 1 ? View.VISIBLE : View.GONE);
                sectionStats.setVisibility(p == 2 ? View.VISIBLE : View.GONE);
            }

            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        view.findViewById(R.id.btn_admin_sync_rss).setOnClickListener(v -> syncRss());
        view.findViewById(R.id.btn_add_new_festival).setOnClickListener(v -> showFestivalDialog(null));
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!SessionManager.getInstance().isAdmin()) return;
        loadFestivals();
        loadPendingNews();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden && SessionManager.getInstance().isAdmin()) {
            loadFestivals();
            loadPendingNews();
        }
    }

    // RSS moderation
    private void syncRss() {
        Toast.makeText(requireContext(), "Đang thu thập tin từ RSS...", Toast.LENGTH_SHORT).show();
        newsService.syncRssNews(new Callback<List<News>>() {
            @Override
            public void onSuccess(List<News> added) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Đã thêm " + added.size() + " tin mới", Toast.LENGTH_SHORT).show();
                loadPendingNews();
            }

            @Override
            public void onError(Exception e) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Lỗi đồng bộ RSS: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadPendingNews() {
        newsService.getPendingNews(new Callback<List<News>>() {
            @Override
            public void onSuccess(List<News> list) {
                if (!isAdded()) return;
                tvStatPending.setText(String.valueOf(list.size()));
                tvRssEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
                rvPending.setAdapter(new AdminNewsAdapter(list, new AdminNewsAdapter.Listener() {
                    @Override
                    public void onApprove(News news) {
                        chooseFestivalTagAndApprove(news);
                    }

                    @Override
                    public void onReject(News news) {
                        newsService.rejectNews(news.getId(), simpleResult("Đã từ chối tin"));
                    }

                    @Override
                    public void onOpen(News news) {
                        Intent i = new Intent(requireContext(), NewsWebViewActivity.class);
                        i.putExtra(NewsWebViewActivity.EXTRA_URL, news.getArticleUrl());
                        i.putExtra(NewsWebViewActivity.EXTRA_TITLE, news.getTitle());
                        startActivity(i);
                    }
                }));
            }

            @Override
            public void onError(Exception e) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Lỗi tải tin: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Still add tag but it's in UI :V
    private void chooseFestivalTagAndApprove(News news) {
        if (festivals.isEmpty()) {
            newsService.approveNews(news.getId(), news.getFesId(), simpleResult("Đã phê duyệt tin"));
            return;
        }
        String[] names = new String[festivals.size() + 1];
        names[0] = "(Chưa gắn thẻ)";
        for (int i = 0; i < festivals.size(); i++) names[i + 1] = festivals.get(i).getName();

        int checked = suggestFestival(news);
        final int[] selected = {checked + 1};
        new AlertDialog.Builder(requireContext())
                .setTitle("Gắn thẻ lễ hội liên quan")
                .setSingleChoiceItems(names, selected[0], (d, which) -> selected[0] = which)
                .setPositiveButton("Phê duyệt", (d, w) -> {
                    String fesId = selected[0] == 0 ? null : festivals.get(selected[0] - 1).getId();
                    newsService.approveNews(news.getId(), fesId, simpleResult("Đã phê duyệt tin"));
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    // Depend on keywords
    private int suggestFestival(News news) {
        if (news.getFesId() != null && !news.getFesId().isEmpty()) {
            for (int i = 0; i < festivals.size(); i++) {
                if (festivals.get(i).getId().equals(news.getFesId())) return i;
            }
        }
        String title = (news.getTitle() != null ? news.getTitle() : "").toLowerCase(Locale.ROOT);
        int best = getBest(title);
        return best;
    }

    private int getBest(String title) {
        int best = -1, bestScore = 1;
        for (int i = 0; i < festivals.size(); i++) {
            String name = festivals.get(i).getName();
            if (name == null) continue;
            int score = 0;
            for (String token : name.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+")) {
                if (token.length() >= 3 && title.contains(token)) score++;
            }
            if (score > bestScore) {
                bestScore = score;
                best = i;
            }
        }
        return best;
    }

    private Callback<Void> simpleResult(String okMessage) {
        return new Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), okMessage, Toast.LENGTH_SHORT).show();
                loadPendingNews();
            }

            @Override
            public void onError(Exception e) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "ERROR: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };
    }

    // Festival CRUD

    private void loadFestivals() {
        fesService.getFestivals(new FilterCriteria.Builder().build(), new Callback<List<Festival>>() {
            @Override
            public void onSuccess(List<Festival> result) {
                if (!isAdded()) return;
                festivals.clear();
                festivals.addAll(result);
                tvStatTotal.setText(String.valueOf(result.size()));
                tvStatLikes.setText(String.valueOf(bookmarkService.getTotalBookmarks()));
                rvFestivals.setAdapter(new AdminFestivalAdapter(festivals, new AdminFestivalAdapter.Listener() {
                    @Override
                    public void onEdit(Festival festival) {
                        showFestivalDialog(festival);
                    }

                    @Override
                    public void onDelete(Festival festival) {
                        confirmDelete(festival);
                    }
                }));
                bindAnalytics(result);
            }

            @Override
            public void onError(Exception e) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "ERROR: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bindAnalytics(List<Festival> list) {
        Map<CategoryEnum, Integer> byCat = new EnumMap<>(CategoryEnum.class);
        int ongoing = 0, upcoming = 0;
        for (Festival f : list) {
            if (f.getCat() != null) {
                byCat.compute(f.getCat(), (k, cur) -> cur == null ? 1 : cur + 1);
            }
            if (f.isGoingOn()) ongoing++;
            if (f.isUpComing()) upcoming++;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Tổng số lễ hội: ").append(list.size()).append('\n');
        sb.append("Đang diễn ra: ").append(ongoing).append("  ·  Sắp diễn ra: ").append(upcoming).append("\n\n");
        sb.append("Theo danh mục:\n");
        for (CategoryEnum c : CategoryEnum.values()) {
            sb.append("• ").append(c.getDisplayName()).append(": ").append((byCat.get(c) == null ? 0 : byCat.get(c))).append('\n');
        }
        tvAnalytics.setText(sb.toString().trim());
    }

    private void confirmDelete(Festival fes) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Xóa lễ hội")
                .setMessage("Bạn chắc chắn muốn xóa \"" + fes.getName() + "\"?")
                .setPositiveButton("Xóa", (d, w) -> fesService.deleteFestival(fes.getId(), new Callback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), "Đã xóa lễ hội", Toast.LENGTH_SHORT).show();
                        loadFestivals();
                    }

                    @Override
                    public void onError(Exception e) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), "ERROR: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }))
                .setNegativeButton("Hủy", null)
                .show();
    }

    // Add new
    private void showFestivalDialog(@Nullable Festival existing) {
        View form = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_modify_festival, null);
        EditText edtName = form.findViewById(R.id.edt_fes_name);
        Spinner spCat = form.findViewById(R.id.spinner_fes_category);
        EditText edtProvince = form.findViewById(R.id.edt_fes_province);
        EditText edtPlace = form.findViewById(R.id.edt_fes_place);
        EditText edtLat = form.findViewById(R.id.edt_fes_lat);
        EditText edtLng = form.findViewById(R.id.edt_fes_lng);
        EditText edtStart = form.findViewById(R.id.edt_fes_start_date);
        EditText edtEnd = form.findViewById(R.id.edt_fes_end_date);
        EditText edtImage = form.findViewById(R.id.edt_fes_image_url);
        EditText edtDesc = form.findViewById(R.id.edt_fes_description);
        EditText edtActs = form.findViewById(R.id.edt_fes_activities);

        CategoryEnum[] cats = CategoryEnum.values();
        String[] catNames = new String[cats.length];
        for (int i = 0; i < cats.length; i++) catNames[i] = cats[i].getDisplayName();
        spCat.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, catNames));

        final long[] startMillis = {0};
        final long[] endMillis = {0};

        if (existing != null) {
            edtName.setText(existing.getName());
            if (existing.getCat() != null) spCat.setSelection(existing.getCat().ordinal());
            edtImage.setText(existing.getImageUrl());
            edtDesc.setText(existing.getDescription());
            startMillis[0] = existing.getStartDate();
            endMillis[0] = existing.getEndDate();
            edtStart.setText(dateFmt.format(new Date(startMillis[0])));
            edtEnd.setText(dateFmt.format(new Date(endMillis[0])));
            Location loc = existing.getLocation();
            if (loc != null) {
                edtPlace.setText(loc.getGgPlace());
                edtLat.setText(String.valueOf(loc.getLatitude()));
                edtLng.setText(String.valueOf(loc.getLongitude()));
                if (loc.getAddress() != null) edtProvince.setText(loc.getAddress().getProvince());
            }
            StringBuilder sb = new StringBuilder();
            for (FesActivity a : existing.getActivities()) {
                if (sb.length() > 0) sb.append('\n');
                sb.append(a.getName());
                if (a.getDescription() != null && !a.getDescription().isEmpty()) {
                    sb.append(" | ").append(a.getDescription());
                }
            }
            edtActs.setText(sb.toString());
        }

        edtStart.setOnClickListener(v -> pickDate(startMillis, edtStart, false));
        edtEnd.setOnClickListener(v -> pickDate(endMillis, edtEnd, true));

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(existing == null ? "Thêm lễ hội mới" : "Chỉnh sửa lễ hội")
                .setView(form)
                .setPositiveButton("Lưu", null)
                .setNegativeButton("Hủy", null)
                .create();
        dialog.show();

        // Ghi đè nút Lưu để dialog không tự đóng khi dữ liệu chưa hợp lệ
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = edtName.getText().toString().trim();
            String province = edtProvince.getText().toString().trim();
            if (name.isEmpty()) {
                edtName.setError("Vui lòng nhập tên lễ hội");
                return;
            }
            if (province.isEmpty()) {
                edtProvince.setError("Vui lòng nhập tỉnh/thành phố");
                return;
            }
            if (startMillis[0] == 0 || endMillis[0] == 0) {
                Toast.makeText(requireContext(), "Vui lòng chọn ngày bắt đầu và kết thúc!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (startMillis[0] > endMillis[0]) {
                Toast.makeText(requireContext(), "Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc!", Toast.LENGTH_SHORT).show();
                return;
            }
            double lat = parseDouble(edtLat.getText().toString());
            double lng = parseDouble(edtLng.getText().toString());
            if (lat < -90 || lat > 90 || lng < -180 || lng > 180) {
                Toast.makeText(requireContext(), "Tọa độ không hợp lệ!", Toast.LENGTH_SHORT).show();
                return;
            }

            Festival fes = existing != null ? existing : new Festival();
            fes.setName(name);
            fes.setCat(cats[spCat.getSelectedItemPosition()]);
            fes.setDescription(edtDesc.getText().toString().trim());
            fes.setImageUrl(edtImage.getText().toString().trim());
            fes.setStartDate(startMillis[0]);
            fes.setEndDate(endMillis[0]);

            Location loc = fes.getLocation() != null ? fes.getLocation() : new Location();
            Address addr = loc.getAddress() != null ? loc.getAddress() : new Address("", "", "", "", "");
            addr.setProvince(province);
            String place = edtPlace.getText().toString().trim();
            loc.setGgPlace(place.isEmpty() ? name : place);
            loc.setLatitude(lat);
            loc.setLongitude(lng);
            loc.setAddress(addr);
            fes.setLocation(loc);
            fes.setActivities(parseActivities(edtActs.getText().toString(), startMillis[0], endMillis[0], existing));

            Callback<Void> cb = new Callback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    if (!isAdded()) return;
                    Toast.makeText(requireContext(), "Đã lưu lễ hội", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    loadFestivals();
                }

                @Override
                public void onError(Exception e) {
                    if (!isAdded()) return;
                    Toast.makeText(requireContext(), "ERROR: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            };
            if (existing == null) fesService.addFestival(fes, cb);
            else fesService.updateFestival(fes, cb);
        });
    }

    private void pickDate(long[] holder, EditText target, boolean endOfDay) {
        Calendar cal = Calendar.getInstance();
        if (holder[0] > 0) cal.setTimeInMillis(holder[0]);
        new DatePickerDialog(requireContext(), (view, y, m, d) -> {
            Calendar c = Calendar.getInstance();
            if (endOfDay) c.set(y, m, d, 23, 59, 59);
            else c.set(y, m, d, 0, 0, 0);
            c.set(Calendar.MILLISECOND, 0);
            holder[0] = c.getTimeInMillis();
            target.setText(dateFmt.format(c.getTime()));
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private double parseDouble(String s) {
        try {
            return Double.parseDouble(s.trim());
        } catch (Exception e) {
            return 0.0;
        }
    }

    private List<FesActivity> parseActivities(String raw, long start, long end, @Nullable Festival old) {
        List<FesActivity> list = new ArrayList<>();
        for (String line : raw.split("\\n")) {
            String t = line.trim();
            if (t.isEmpty()) continue;
            String[] parts = t.split("\\|", 2);
            String name = parts[0].trim();
            String desc = parts.length > 1 ? parts[1].trim() : "";
            FesActivity act = null;
            if (old != null) {
                for (FesActivity a : old.getActivities()) {
                    if (name.equalsIgnoreCase(a.getName())) {
                        act = a;
                        break;
                    }
                }
            }
            if (act == null) {
                act = new FesActivity(UUID.randomUUID().toString(), name, desc, start, end);
            } else {
                act.setDescription(desc);
            }
            list.add(act);
        }
        return list;
    }
}
