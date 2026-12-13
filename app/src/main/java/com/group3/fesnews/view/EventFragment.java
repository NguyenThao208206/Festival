package com.group3.fesnews.view;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.group3.fesnews.R;
import com.group3.fesnews.controller.BookmarkService;
import com.group3.fesnews.controller.FeaturedFestivalAdapter;
import com.group3.fesnews.controller.FesService;
import com.group3.fesnews.controller.InvitationService;
import com.group3.fesnews.controller.NotificationService;
import com.group3.fesnews.controller.SessionManager;
import com.group3.fesnews.db.Callback;
import com.group3.fesnews.db.FirebaseFesRepo;
import com.group3.fesnews.model.Account;
import com.group3.fesnews.model.Festival;
import com.group3.fesnews.model.FilterCriteria;
import com.group3.fesnews.model.Invitation;
import com.group3.fesnews.model.Status;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EventFragment extends Fragment {
    private LinearLayout layoutInvitations;
    private TextView tvInvitationsEmpty, tvBookmarksEmpty;
    private RecyclerView rvBookmarked;

    private final InvitationService invitationService = new InvitationService();
    private final BookmarkService bookmarkService = new BookmarkService();
    private final NotificationService notificationService = new NotificationService();
    private final FesService fesService = new FesService(new FirebaseFesRepo());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_event, container, false);
        layoutInvitations = view.findViewById(R.id.layout_invitations_container);
        tvInvitationsEmpty = view.findViewById(R.id.tv_invitations_empty);
        tvBookmarksEmpty = view.findViewById(R.id.tv_bookmarks_empty);
        rvBookmarked = view.findViewById(R.id.rv_bookmarked_festivals);
        rvBookmarked.setLayoutManager(new LinearLayoutManager(requireContext()));
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) refresh();
    }

    private void refresh() {
        Account user = SessionManager.getInstance().getCurrentUser();
        if (user == null) {
            layoutInvitations.removeAllViews();
            rvBookmarked.setAdapter(null);
            showMessage(tvInvitationsEmpty, "Đăng nhập để xem lời mời từ bạn bè.");
            showMessage(tvBookmarksEmpty, "Đăng nhập để lưu lễ hội yêu thích và nhận nhắc lịch.");
            return;
        }
        loadInvitations(user);
        loadBookmarks(user);
    }

    private void showMessage(TextView tv, String msg) {
        tv.setText(msg);
        tv.setVisibility(View.VISIBLE);
    }

    private void loadInvitations(Account user) {
        invitationService.getInvitations(user.getEmail(), new Callback<List<Invitation>>() {
            @Override
            public void onSuccess(List<Invitation> list) {
                if (!isAdded()) return;
                layoutInvitations.removeAllViews();
                if (list.isEmpty()) {
                    showMessage(tvInvitationsEmpty, "Bạn chưa có lời mời nào.");
                    return;
                }
                tvInvitationsEmpty.setVisibility(View.GONE);
                for (Invitation inv : list) addInvitationView(inv, user);
            }

            @Override
            public void onError(Exception e) {
                if (!isAdded()) return;
                showMessage(tvInvitationsEmpty, "Không tải được lời mời: " + e.getMessage());
            }
        });
    }

    @SuppressLint("SetTextI18n")
    private void addInvitationView(Invitation inv, Account user) {
        View item = LayoutInflater.from(requireContext()).inflate(R.layout.item_invitation, layoutInvitations, false);
        TextView tvTitle = item.findViewById(R.id.tv_inv_title);
        TextView tvSender = item.findViewById(R.id.tv_inv_sender);
        TextView tvStatus = item.findViewById(R.id.tv_inv_status);
        View actions = item.findViewById(R.id.layout_inv_actions);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        tvTitle.setText(inv.getFesName());
        tvSender.setText(inv.getSenderName() + " mời bạn tham gia · Khởi đầu " + sdf.format(new Date(inv.getStartDate())));

        boolean pending = Status.PENDING.name().equals(inv.getStatus());
        if (pending) {
            actions.setVisibility(View.VISIBLE);
            tvStatus.setVisibility(View.GONE);
            item.findViewById(R.id.btn_inv_accept).setOnClickListener(v -> respond(inv, user, Status.ACCEPTED));
            item.findViewById(R.id.btn_inv_decline).setOnClickListener(v -> respond(inv, user, Status.DECLINED));
        } else {
            actions.setVisibility(View.GONE);
            tvStatus.setVisibility(View.VISIBLE);
            tvStatus.setText(Status.ACCEPTED.name().equals(inv.getStatus()) ? "✔ Đã tham gia" : "✖ Đã từ chối");
        }
        item.setOnClickListener(v -> openDetail(inv.getFesId()));
        layoutInvitations.addView(item);
    }

    // Accepted invite -> Saving to fav
    private void respond(Invitation inv, Account user, Status status) {
        invitationService.respondInvitation(inv.getId(), status, new Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                if (!isAdded()) return;
                if (status == Status.ACCEPTED) {
                    if (!bookmarkService.isBookmarked(user.getUid(), inv.getFesId())) {
                        bookmarkService.toggleBookmark(requireContext(), user.getUid(), inv.getFesId());
                    }
                    if (!notificationService.isJoined(user.getUid(), inv.getFesId())) {
                        notificationService.toggleEventReminder(requireContext(), user.getUid(), inv.getFesId(), inv.getFesName());
                    }
                }
                refresh();
            }

            @Override
            public void onError(Exception e) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "ERROR: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadBookmarks(Account user) {
        List<String> ids = bookmarkService.getBookmarkedFesIds(user.getUid());
        if (ids.isEmpty()) {
            rvBookmarked.setAdapter(null);
            showMessage(tvBookmarksEmpty, "Bạn chưa lưu lễ hội nào. Bấm vào biểu tượng ☆ để lưu.");
            return;
        }
        fesService.getFestivals(new FilterCriteria.Builder().build(), new Callback<List<Festival>>() {
            @Override
            public void onSuccess(List<Festival> all) {
                if (!isAdded()) return;
                List<Festival> saved = new ArrayList<>();
                for (Festival f : all) if (ids.contains(f.getId())) saved.add(f);
                if (saved.isEmpty()) {
                    rvBookmarked.setAdapter(null);
                    showMessage(tvBookmarksEmpty, "Bạn chưa lưu lễ hội nào.");
                    return;
                }
                tvBookmarksEmpty.setVisibility(View.GONE);
                rvBookmarked.setAdapter(new FeaturedFestivalAdapter(saved, bookmarkService,
                        fes -> openDetail(fes.getId())));
            }

            @Override
            public void onError(Exception e) {
                if (!isAdded()) return;
                showMessage(tvBookmarksEmpty, "ERROR: " + e.getMessage());
            }
        });
    }

    private void openDetail(String fesId) {
        Intent intent = new Intent(requireContext(), FestivalDetailActivity.class);
        intent.putExtra(FestivalDetailActivity.EXTRA_FESTIVAL_ID, fesId);
        startActivity(intent);
    }
}
