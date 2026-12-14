package com.group3.fesnews.view;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.group3.fesnews.R;
import com.group3.fesnews.controller.BookmarkService;
import com.group3.fesnews.controller.FesService;
import com.group3.fesnews.controller.ImageLoader;
import com.group3.fesnews.controller.InvitationService;
import com.group3.fesnews.controller.MapApiHandler;
import com.group3.fesnews.controller.NewsService;
import com.group3.fesnews.controller.NotificationService;
import com.group3.fesnews.controller.RecommendedFestivalAdapter;
import com.group3.fesnews.controller.SessionManager;
import com.group3.fesnews.db.Callback;
import com.group3.fesnews.db.FirebaseFesRepo;
import com.group3.fesnews.model.Account;
import com.group3.fesnews.model.FesActivity;
import com.group3.fesnews.model.Festival;
import com.group3.fesnews.model.Invitation;
import com.group3.fesnews.model.News;
import com.group3.fesnews.model.Status;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class FestivalDetailActivity extends AppCompatActivity {
    public static final String EXTRA_FESTIVAL_ID = "extra_festival_id";
    private final FesService fesService = new FesService(new FirebaseFesRepo());
    private final NotificationService notificationService = new NotificationService();
    private final BookmarkService bookmarkService = new BookmarkService();
    private final NewsService newsService = new NewsService();
    private final MapApiHandler mapApiHandler = new MapApiHandler();
    private final InvitationService invitationService = new InvitationService();
    private Festival currentFestival;

    private LinearLayout layoutActivities, layoutNews;
    private TextView tvActivitiesHeader, tvNewsHeader, tvRelatedHeader;
    private RecyclerView rvRelated;
    private MaterialButton btnBookmark, btnReminder;
    
    private WorkScheduler workScheduler;
    private Festival festival;
    private String currentAccountId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_festival_detail);

        workScheduler = new WorkScheduler(this);

        String fesId = getIntent().getStringExtra(EXTRA_FESTIVAL_ID);
        if (fesId == null) {
            finish();
            return;
        }

        View root = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, 0, bars.right, bars.bottom);
            return insets;
        });

        ImageView ivBanner = findViewById(R.id.iv_detail_banner);
        TextView tvCat = findViewById(R.id.tv_detail_category);
        TextView tvTitle = findViewById(R.id.tv_detail_title);
        TextView tvLocation = findViewById(R.id.tv_detail_location);
        TextView tvDate = findViewById(R.id.tv_detail_date);
        TextView tvDesc = findViewById(R.id.tv_detail_description);
        btnReminder = findViewById(R.id.btn_detail_reminder);
        MaterialButton btnMap = findViewById(R.id.btn_detail_map);
        MaterialButton btnInvite = findViewById(R.id.btn_detail_invite);
        MaterialButton btnShare = findViewById(R.id.btn_detail_share);
        btnBookmark = findViewById(R.id.btn_detail_bookmark);
        layoutActivities = findViewById(R.id.layout_detail_activities);
        layoutNews = findViewById(R.id.layout_detail_news);
        tvActivitiesHeader = findViewById(R.id.tv_detail_activities_header);
        tvNewsHeader = findViewById(R.id.tv_detail_news_header);
        tvRelatedHeader = findViewById(R.id.tv_detail_related_header);
        rvRelated = findViewById(R.id.rv_detail_related);
        rvRelated.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        fesService.getFestivalById(fesId, new Callback<Festival>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onSuccess(Festival fes) {
                currentFestival = fes;
                ImageLoader.load(fes.getImageUrl(), ivBanner, android.R.drawable.ic_menu_gallery);
                tvCat.setText(fes.getCat() != null ? fes.getCat().getDisplayName() : "Lễ hội");
                tvTitle.setText(fes.getName());
                tvLocation.setText("📍 " + describeLocation(fes));
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                tvDate.setText("📅 " + sdf.format(new Date(fes.getStartDate())) + " - " + sdf.format(new Date(fes.getEndDate())));
                tvDesc.setText(fes.getDescription());

                refreshActionButtons();
                bindActivities(fes);
                loadRelatedNews(fes);
                loadRelatedFestivals(fes);
            }

            @Override
            public void onError(Exception e) {
                Toast.makeText(FestivalDetailActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        btnReminder.setOnClickListener(v -> {
            if (currentFestival == null || !requireLogin()) return;
            notificationService.toggleEventReminder(this, currentUid(), currentFestival.getId(), currentFestival.getName());
            refreshActionButtons();
        });

        btnBookmark.setOnClickListener(v -> {
            if (currentFestival == null || !requireLogin()) return;
            bookmarkService.toggleBookmark(this, currentUid(), currentFestival.getId());
            refreshActionButtons();
        });

        btnMap.setOnClickListener(v -> {
            if (currentFestival == null) return;
            double lat = currentFestival.getLocation() != null ? currentFestival.getLocation().getLatitude() : 0;
            double lng = currentFestival.getLocation() != null ? currentFestival.getLocation().getLongitude() : 0;
            mapApiHandler.openDirections(this, lat, lng, currentFestival.getName());
        });

        btnInvite.setOnClickListener(v -> {
            if (currentFestival == null || !requireLogin()) return;
            Account user = SessionManager.getInstance().getCurrentUser();
            EditText edtEmail = new EditText(this);
            edtEmail.setHint("Nhập email bạn bè...");
            edtEmail.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                    | android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
            new AlertDialog.Builder(this)
                    .setTitle("Mời bạn tham gia " + currentFestival.getName())
                    .setView(edtEmail)
                    .setPositiveButton("Gửi lời mời", (d, w) -> {
                        String email = edtEmail.getText().toString().trim();
                        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                            Toast.makeText(this, "Email không hợp lệ!", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (email.equalsIgnoreCase(user.getEmail())) {
                            Toast.makeText(this, "Bạn không thể tự mời chính mình!", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        Invitation inv = new Invitation(
                                UUID.randomUUID().toString(),
                                currentFestival.getId(),
                                currentFestival.getName(),
                                currentFestival.getStartDate(),
                                user.getUid(),
                                user.getName(),
                                email,
                                Status.PENDING.name()
                        );
                        invitationService.sendInvitation(inv, new Callback<Void>() {
                            @Override
                            public void onSuccess(Void r) {
                                Toast.makeText(FestivalDetailActivity.this, "Đã gửi lời mời!", Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onError(Exception e) {
                                Toast.makeText(FestivalDetailActivity.this, "Lỗi gửi lời mời: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });

        btnShare.setOnClickListener(v -> fesService.shareFestival(this, currentFestival));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentFestival != null) refreshActionButtons();
    }

    private String currentUid() {
        Account user = SessionManager.getInstance().getCurrentUser();
        return user != null ? user.getUid() : "guest";
    }

    private void refreshActionButtons() {
        if (currentFestival == null) return;
        String uid = currentUid();
        btnReminder.setText(notificationService.isJoined(uid, currentFestival.getId()) ? "Đã nhắc lịch" : "Nhắc lịch");
        btnBookmark.setText(bookmarkService.isBookmarked(uid, currentFestival.getId()) ? "★ Đã lưu" : "☆ Lưu yêu thích");
    }

    private String describeLocation(Festival fes) {
        if (fes.getLocation() == null) return "Việt Nam";
        String place = fes.getLocation().getGgPlace();
        String prov = fes.getLocation().getAddress() != null ? fes.getLocation().getAddress().getProvince() : null;
        if (place != null && !place.isEmpty() && prov != null && !prov.isEmpty() && !place.contains(prov)) {
            return place + ", " + prov;
        }
        if (place != null && !place.isEmpty()) return place;
        return prov != null && !prov.isEmpty() ? prov : "Việt Nam";
    }

    // highlighted activity
    @SuppressLint("SetTextI18n")
    private void bindActivities(Festival fes) {
        layoutActivities.removeAllViews();
        List<FesActivity> acts = fes.getActivities();
        if (acts.isEmpty()) {
            tvActivitiesHeader.setVisibility(View.GONE);
            return;
        }
        tvActivitiesHeader.setVisibility(View.VISIBLE);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault());
        LayoutInflater inflater = LayoutInflater.from(this);
        for (FesActivity act : acts) {
            View item = inflater.inflate(R.layout.item_fes_activity, layoutActivities, false);
            ((TextView) item.findViewById(R.id.tv_act_name)).setText(act.getName());
            TextView tvTime = item.findViewById(R.id.tv_act_time);
            if (act.getStartTime() > 0) {
                tvTime.setText("🕒 " + sdf.format(new Date(act.getStartTime())));
            } else {
                tvTime.setVisibility(View.GONE);
            }
            TextView tvDesc = item.findViewById(R.id.tv_act_desc);
            if (act.getDescription() != null && !act.getDescription().isEmpty()) {
                tvDesc.setText(act.getDescription());
            } else {
                tvDesc.setVisibility(View.GONE);
            }
            layoutActivities.addView(item);
        }
    }

    // Reload
    private void loadRelatedNews(Festival fes) {
        newsService.getApprovedNewsByFestival(fes.getId(), new Callback<List<News>>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onSuccess(List<News> list) {
                layoutNews.removeAllViews();
                if (list.isEmpty()) {
                    tvNewsHeader.setVisibility(View.GONE);
                    return;
                }
                tvNewsHeader.setVisibility(View.VISIBLE);
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                LayoutInflater inflater = LayoutInflater.from(FestivalDetailActivity.this);
                for (News n : list) {
                    View item = inflater.inflate(R.layout.item_news, layoutNews, false);
                    ((TextView) item.findViewById(R.id.tv_news_title)).setText(n.getTitle());
                    ((TextView) item.findViewById(R.id.tv_news_meta)).setText(
                            (n.getSourceName() != null ? n.getSourceName() : "") + " · " + sdf.format(new Date(n.getPublishedAt())));
                    ImageLoader.load(n.getImageUrl(), item.findViewById(R.id.iv_news_thumb), android.R.drawable.ic_menu_gallery);
                    item.setOnClickListener(v -> {
                        Intent intent = new Intent(FestivalDetailActivity.this, NewsWebViewActivity.class);
                        intent.putExtra(NewsWebViewActivity.EXTRA_URL, n.getArticleUrl());
                        intent.putExtra(NewsWebViewActivity.EXTRA_TITLE, n.getTitle());
                        startActivity(intent);
                    });
                    layoutNews.addView(item);
                }
            }

            @Override
            public void onError(Exception e) {
                tvNewsHeader.setVisibility(View.GONE);
            }
        });
    }

    private void loadRelatedFestivals(Festival fes) {
        fesService.getRelatedFestivals(fes, new Callback<List<Festival>>() {
            @Override
            public void onSuccess(List<Festival> list) {
                if (list.isEmpty()) {
                    tvRelatedHeader.setVisibility(View.GONE);
                    rvRelated.setAdapter(null);
                    return;
                }
                tvRelatedHeader.setVisibility(View.VISIBLE);
                rvRelated.setAdapter(new RecommendedFestivalAdapter(list, related -> {
                    Intent intent = new Intent(FestivalDetailActivity.this, FestivalDetailActivity.class);
                    intent.putExtra(EXTRA_FESTIVAL_ID, related.getId());
                    startActivity(intent);
                }));
            }

            @Override
            public void onError(Exception e) {
                tvRelatedHeader.setVisibility(View.GONE);
            }
        });
    }

    private boolean requireLogin() {
        if (SessionManager.getInstance().isLoggedIn()) {
            return true;
        }
        new AlertDialog.Builder(this)
                .setTitle("Yêu cầu đăng nhập")
                .setMessage("Vui lòng đăng nhập tài khoản để lưu lễ hội yêu thích, nhận nhắc lịch và mời bạn bè.")
                .setPositiveButton("Đăng nhập ngay", (d, w) ->
                        startActivity(new Intent(this, LoginActivity.class)))
                .setNegativeButton("Để sau", null)
                .show();
        return false;
    }

    // Khi người dùng bật nhắc lịch
    private void enableReminder() {
        workScheduler.scheduleAllReminders(
                currentAccountId,
                festival.getId(),
                festival.getName(),
                festival.getStartDate()
        );
    }

    // Khi người dùng tắt nhắc lịch
    private void disableReminder() {
        workScheduler.cancelReminder(
                currentAccountId,
                festival.getId()
        );
    }
}
