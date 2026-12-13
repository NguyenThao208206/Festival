package com.group3.fesnews.view;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.group3.fesnews.R;
import com.group3.fesnews.controller.FesService;
import com.group3.fesnews.controller.ImageLoader;
import com.group3.fesnews.controller.InvitationService;
import com.group3.fesnews.controller.MapApiHandler;
import com.group3.fesnews.controller.NotificationService;
import com.group3.fesnews.controller.SessionManager;
import com.group3.fesnews.db.Callback;
import com.group3.fesnews.db.FirebaseFesRepo;
import com.group3.fesnews.model.Account;
import com.group3.fesnews.model.Festival;
import com.group3.fesnews.model.Invitation;
import com.group3.fesnews.model.Status;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class FestivalDetailActivity extends AppCompatActivity {
    public static final String EXTRA_FESTIVAL_ID = "extra_festival_id";

    private final FesService fesService = new FesService(new FirebaseFesRepo());
    private final NotificationService notificationService = new NotificationService();
    private final MapApiHandler mapApiHandler = new MapApiHandler();
    private final InvitationService invitationService = new InvitationService();
    private Festival currentFestival;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_festival_detail);

        String fesId = getIntent().getStringExtra(EXTRA_FESTIVAL_ID);
        if (fesId == null) {
            finish();
            return;
        }

        ImageView ivBanner = findViewById(R.id.iv_detail_banner);
        TextView tvCat = findViewById(R.id.tv_detail_category);
        TextView tvTitle = findViewById(R.id.tv_detail_title);
        TextView tvLocation = findViewById(R.id.tv_detail_location);
        TextView tvDate = findViewById(R.id.tv_detail_date);
        TextView tvDesc = findViewById(R.id.tv_detail_description);
        MaterialButton btnReminder = findViewById(R.id.btn_detail_reminder);
        MaterialButton btnMap = findViewById(R.id.btn_detail_map);
        MaterialButton btnInvite = findViewById(R.id.btn_detail_invite);
        MaterialButton btnShare = findViewById(R.id.btn_detail_share);

        Account user = SessionManager.getInstance().getCurrentUser();
        String uid = user != null ? user.getUid() : "guest";

        fesService.getFestivalById(fesId, new Callback<Festival>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onSuccess(Festival fes) {
                currentFestival = fes;
                ImageLoader.load(fes.getImageUrl(), ivBanner, android.R.drawable.ic_menu_gallery);
                tvCat.setText(fes.getCat() != null ? fes.getCat().getDisplayName() : "Lễ hội");
                tvTitle.setText(fes.getName());
                String prov = (fes.getLocation() != null && fes.getLocation().getAddress() != null)
                        ? fes.getLocation().getAddress().getProvince() : "Việt Nam";
                tvLocation.setText("📍 " + prov);
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                tvDate.setText("📅 " + sdf.format(new Date(fes.getStartDate())) + " - " + sdf.format(new Date(fes.getEndDate())));
                tvDesc.setText(fes.getDescription());

                boolean joined = notificationService.isJoined(uid, fes.getId());
                btnReminder.setText(joined ? "Đã nhắc lịch" : "Nhắc lịch");
            }

            @Override
            public void onError(Exception e) {
                Toast.makeText(FestivalDetailActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        btnReminder.setOnClickListener(v -> {
            if (currentFestival == null) return;
            boolean joined = notificationService.toggleEventReminder(this, uid, currentFestival.getId(), currentFestival.getName());
            btnReminder.setText(joined ? "Đã nhắc lịch" : "Nhắc lịch");
        });

        btnMap.setOnClickListener(v -> {
            if (currentFestival == null) return;
            double lat = currentFestival.getLocation() != null ? currentFestival.getLocation().getLatitude() : 0;
            double lng = currentFestival.getLocation() != null ? currentFestival.getLocation().getLongitude() : 0;
            mapApiHandler.openDirections(this, lat, lng, currentFestival.getName());
        });

        btnInvite.setOnClickListener(v -> {
            if (currentFestival == null || user == null) {
                Toast.makeText(this, "Vui lòng đăng nhập để mời bạn bè!", Toast.LENGTH_SHORT).show();
                return;
            }
            EditText edtEmail = new EditText(this);
            edtEmail.setHint("Nhập email bạn bè...");
            new AlertDialog.Builder(this)
                    .setTitle("Mời bạn tham gia " + currentFestival.getName())
                    .setView(edtEmail)
                    .setPositiveButton("Gửi lời mời", (d, w) -> {
                        String email = edtEmail.getText().toString().trim();
                        if (email.isEmpty()) return;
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
}