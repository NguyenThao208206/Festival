package com.group3.fesnews.view;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.group3.fesnews.R;
import com.group3.fesnews.controller.AccountService;
import com.group3.fesnews.controller.ImageLoader;
import com.group3.fesnews.controller.SessionManager;
import com.group3.fesnews.db.Callback;
import com.group3.fesnews.model.Account;
import com.group3.fesnews.model.CategoryEnum;

public class ProfileFragment extends Fragment {
    private LinearLayout layoutGuestProfile, layoutUserProfile;
    private TextView tvProfileName, tvProfileUsername;
    private ChipGroup chipGroupProfile;
    private AccountService accountService;
    private ImageView imgAvatar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        accountService = new AccountService(requireContext());

        layoutGuestProfile = view.findViewById(R.id.layout_guest_profile);
        layoutUserProfile = view.findViewById(R.id.layout_user_profile);
        tvProfileName = view.findViewById(R.id.tv_profile_name);
        tvProfileUsername = view.findViewById(R.id.tv_profile_username);
        chipGroupProfile = view.findViewById(R.id.chip_group_profile_topics);
        imgAvatar = view.findViewById(R.id.img_profile_avatar);
        view.findViewById(R.id.layout_avatar_picker).setOnClickListener(v -> showChangeAvatarDialog());
        view.findViewById(R.id.tv_edit_topics).setOnClickListener(v -> {
            if (SessionManager.getInstance().isLoggedIn()) {
                startActivity(new Intent(requireContext(), SelectTopicActivity.class));
            }
        });

        Button btnProfileGoLogin = view.findViewById(R.id.btn_profile_go_login);
        Button btnEditProfile = view.findViewById(R.id.btn_edit_profile);
        Button btnChangePassword = view.findViewById(R.id.btn_change_password);
        Button btnLogout = view.findViewById(R.id.btn_logout);

        btnProfileGoLogin.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), LoginActivity.class))
        );

        btnEditProfile.setOnClickListener(v -> showEditNameDialog());
        btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());

        btnLogout.setOnClickListener(v -> {
            accountService.logout();
            Toast.makeText(requireContext(), "Đã đăng xuất về chế độ Khách", Toast.LENGTH_SHORT).show();
            refreshUI();
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).onResume(); // Hide admin
            }
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshUI();
    }

    @SuppressLint("SetTextI18n")
    private void refreshUI() {
        Account user = SessionManager.getInstance().getCurrentUser();
        if (user == null) {
            layoutGuestProfile.setVisibility(View.VISIBLE);
            layoutUserProfile.setVisibility(View.GONE);
        } else {
            layoutGuestProfile.setVisibility(View.GONE);
            layoutUserProfile.setVisibility(View.VISIBLE);
            tvProfileName.setText(user.getName());
            tvProfileUsername.setText("@" + user.getUsername() + " • " + user.getEmail());
            loadSelectedTopics(user);
            ImageLoader.load(user.getAvatarUrl(), imgAvatar, R.drawable.baseline_account_circle_24);
        }
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) refreshUI();
    }

    private void showChangeAvatarDialog() {
        Account user = SessionManager.getInstance().getCurrentUser();
        if (user == null) return;

        EditText edtUrl = new EditText(requireContext());
        edtUrl.setHint("Dán đường dẫn (URL) ảnh đại diện...");
        edtUrl.setText(user.getAvatarUrl());

        new AlertDialog.Builder(requireContext())
                .setTitle("Đổi ảnh đại diện")
                .setView(edtUrl)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String url = edtUrl.getText().toString().trim();
                    if (!url.isEmpty() && !android.util.Patterns.WEB_URL.matcher(url).matches()) {
                        Toast.makeText(requireContext(), "Đường dẫn ảnh không hợp lệ!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    accountService.updateProfile(user.getName(), url, new Callback<Account>() {
                        @Override
                        public void onSuccess(Account result) {
                            refreshUI();
                            Toast.makeText(requireContext(), "Đã cập nhật ảnh đại diện!", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onError(Exception e) {
                            Toast.makeText(requireContext(), "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void loadSelectedTopics(Account user) {
        chipGroupProfile.removeAllViews();
        int purpleColor = ContextCompat.getColor(requireContext(), R.color.purple_primary);
        int lightPurple = ContextCompat.getColor(requireContext(), R.color.purple_light_bg);

        if (user.getInterestedCat() != null) {
            for (CategoryEnum cat : user.getInterestedCat()) {
                Chip chip = new Chip(requireContext());
                chip.setText(cat.getDisplayName());
                chip.setClickable(false);
                chip.setTextColor(purpleColor);
                chip.setChipBackgroundColor(ColorStateList.valueOf(lightPurple));
                chip.setChipStrokeColor(ColorStateList.valueOf(purpleColor));
                chip.setChipStrokeWidth(2f);
                chipGroupProfile.addView(chip);
            }
        }
    }

    private void showEditNameDialog() {
        Account user = SessionManager.getInstance().getCurrentUser();
        if (user == null) return;

        EditText edtName = new EditText(requireContext());
        edtName.setText(user.getName());

        new AlertDialog.Builder(requireContext())
                .setTitle("Cập nhật tên hiển thị")
                .setView(edtName)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String newName = edtName.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        accountService.updateProfile(newName, user.getAvatarUrl(), new Callback<Account>() {
                            @Override
                            public void onSuccess(Account result) {
                                refreshUI();
                                Toast.makeText(requireContext(), "Đã cập nhật thông tin!", Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onError(Exception e) {
                                Toast.makeText(requireContext(), "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showChangePasswordDialog() {
        FirebaseUser fbUser = FirebaseAuth.getInstance().getCurrentUser();
        if (fbUser == null) return;

        EditText edtNewPass = new EditText(requireContext());
        edtNewPass.setHint("Nhập mật khẩu mới (tối thiểu 6 ký tự)");

        new AlertDialog.Builder(requireContext())
                .setTitle("Đổi mật khẩu")
                .setView(edtNewPass)
                .setPositiveButton("Xác nhận", (dialog, which) -> {
                    String newPass = edtNewPass.getText().toString().trim();
                    if (newPass.length() < 6) {
                        Toast.makeText(requireContext(), "Mật khẩu phải từ 6 ký tự!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    fbUser.updatePassword(newPass)
                            .addOnSuccessListener(unused ->
                                    Toast.makeText(requireContext(), "Đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e ->
                                    Toast.makeText(requireContext(), "Lỗi (hoặc tài khoản Google không dùng mật khẩu): " + e.getMessage(), Toast.LENGTH_LONG).show());
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
