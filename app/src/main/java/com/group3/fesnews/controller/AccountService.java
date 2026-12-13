package com.group3.fesnews.controller;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;

import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.group3.fesnews.db.Callback;
import com.group3.fesnews.model.Account;
import com.group3.fesnews.model.CategoryEnum;
import com.group3.fesnews.model.Role;

import java.util.ArrayList;
import java.util.List;

public class AccountService {
    private static final String PREF_PROFILE = "fesnews_user_profiles";
    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final SharedPreferences prefs;

    public AccountService(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_PROFILE, Context.MODE_PRIVATE);
    }

    // Khôi phục phiên đăng nhập khi mở lại app (dùng trong MainActivity)
    public void restoreSession() {
        FirebaseUser fbUser = auth.getCurrentUser();
        if (fbUser != null && !SessionManager.getInstance().isLoggedIn()) {
            Account acc = getOrCreateLocalAccount(fbUser, null, null);
            SessionManager.getInstance().login(acc);
        }
    }

    // 1. Đăng nhập Email / Password
    public void login(String email, String password, Callback<Account> callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser fbUser = authResult.getUser();
                    if (fbUser == null) {
                        callback.onError(new Exception("Không lấy được thông tin tài khoản!"));
                        return;
                    }
                    Account acc = getOrCreateLocalAccount(fbUser, null, null);
                    SessionManager.getInstance().login(acc);
                    callback.onSuccess(acc);
                })
                .addOnFailureListener(e -> callback.onError(new Exception("Sai email hoặc mật khẩu!")));
    }

    // 2. Đăng ký Email / Password
    public void register(String fullName, String username, String email, String password, Callback<Account> callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser fbUser = authResult.getUser();
                    if (fbUser == null) {
                        callback.onError(new Exception("Tạo tài khoản thất bại!"));
                        return;
                    }
                    // Cập nhật luôn displayName lên Firebase Auth
                    UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                            .setDisplayName(fullName)
                            .build();
                    fbUser.updateProfile(profileUpdates);

                    Account acc = getOrCreateLocalAccount(fbUser, fullName, username);
                    SessionManager.getInstance().login(acc);
                    callback.onSuccess(acc);
                })
                .addOnFailureListener(callback::onError);
    }

    // 3. Đăng nhập / Tự tạo tài khoản với Google ID Token
    public void loginWithGoogle(String idToken, Callback<Account> callback) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        auth.signInWithCredential(credential)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser fbUser = authResult.getUser();
                    if (fbUser == null) {
                        callback.onError(new Exception("Đăng nhập Google thất bại!"));
                        return;
                    }
                    Account acc = getOrCreateLocalAccount(fbUser, null, null);
                    SessionManager.getInstance().login(acc);
                    callback.onSuccess(acc);
                })
                .addOnFailureListener(callback::onError);
    }

    // 4. Cập nhật tên hiển thị (và ảnh đại diện nếu có)
    public void updateProfile(String newName, String newAvatarUrl, Callback<Account> callback) {
        FirebaseUser fbUser = auth.getCurrentUser();
        Account current = SessionManager.getInstance().getCurrentUser();
        if (fbUser == null || current == null) {
            if (callback != null) callback.onError(new Exception("Chưa đăng nhập!"));
            return;
        }

        UserProfileChangeRequest.Builder builder = new UserProfileChangeRequest.Builder()
                .setDisplayName(newName);
        if (newAvatarUrl != null && !newAvatarUrl.isEmpty()) {
            builder.setPhotoUri(Uri.parse(newAvatarUrl));
        }

        fbUser.updateProfile(builder.build())
                .addOnSuccessListener(unused -> {
                    current.setName(newName);
                    if (newAvatarUrl != null && !newAvatarUrl.isEmpty()) {
                        current.setAvatarUrl(newAvatarUrl);
                    }
                    saveLocalAccount(current);
                    if (callback != null) callback.onSuccess(current);
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e);
                });
    }

    // 5. Cập nhật danh sách chủ đề quan tâm
    public void updateInterestedCategories(Account account, List<CategoryEnum> categories, Callback<Void> callback) {
        account.setInterestedCat(categories);
        saveLocalAccount(account);
        if (callback != null) callback.onSuccess(null);
    }

    // 6. Quên mật khẩu
    public void sendPasswordReset(String email, Callback<Void> callback) {
        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onError);
    }

    public void logout() {
        auth.signOut();
        SessionManager.getInstance().logout();
    }

    // --- Lưu & đọc thông tin Account theo UID bằng SharedPreferences ---

    private Account getOrCreateLocalAccount(FirebaseUser fbUser, String customName, String customUsername) {
        String uid = fbUser.getUid();
        String email = fbUser.getEmail() != null ? fbUser.getEmail() : "";

        if (prefs.contains(uid + "_username")) {
            String username = prefs.getString(uid + "_username", "");
            String name = prefs.getString(uid + "_name", "");
            String roleStr = prefs.getString(uid + "_role", Role.USER.name());
            String avatarUrl = prefs.getString(uid + "_avatar", "");
            List<CategoryEnum> cats = decodeCategories(prefs.getString(uid + "_cats", ""));

            Role role;
            try {
                role = Role.valueOf(roleStr);
            } catch (Exception e) {
                role = Role.USER;
            }
            return new Account(uid, username, name, role, email, avatarUrl, cats);
        }

        String defaultUsername = email.contains("@") ? email.substring(0, email.indexOf("@")) : "user";
        String username = (customUsername != null && !customUsername.isEmpty()) ? customUsername : defaultUsername;

        String name = (customName != null && !customName.isEmpty())
                ? customName
                : (fbUser.getDisplayName() != null && !fbUser.getDisplayName().isEmpty() ? fbUser.getDisplayName() : username);

        String avatarUrl = fbUser.getPhotoUrl() != null ? fbUser.getPhotoUrl().toString() : "";
        Role role = email.toLowerCase().startsWith("admin") ? Role.ADMIN : Role.USER;

        Account newAcc = new Account(uid, username, name, role, email, avatarUrl, new ArrayList<>());
        saveLocalAccount(newAcc);
        return newAcc;
    }

    private void saveLocalAccount(Account acc) {
        String uid = acc.getUid();
        prefs.edit()
                .putString(uid + "_username", acc.getUsername())
                .putString(uid + "_name", acc.getName())
                .putString(uid + "_role", acc.getRole() != null ? acc.getRole().name() : Role.USER.name())
                .putString(uid + "_avatar", acc.getAvatarUrl() != null ? acc.getAvatarUrl() : "")
                .putString(uid + "_cats", encodeCategories(acc.getInterestedCat()))
                .apply();
    }

    private String encodeCategories(List<CategoryEnum> list) {
        if (list == null || list.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(list.get(i).name());
        }
        return sb.toString();
    }

    private List<CategoryEnum> decodeCategories(String raw) {
        List<CategoryEnum> list = new ArrayList<>();
        if (raw == null || raw.isEmpty()) return list;
        for (String item : raw.split(",")) {
            try {
                list.add(CategoryEnum.valueOf(item));
            } catch (Exception ignored) {}
        }
        return list;
    }
}