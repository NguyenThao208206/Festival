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
    private static final String PREF_PROFILE = "user_profiles";
    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final SharedPreferences prefs;

    public AccountService(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_PROFILE, Context.MODE_PRIVATE);
    }

    public void restoreSession() {
        FirebaseUser user = auth.getCurrentUser();
        if (user != null && !SessionManager.getInstance().isLoggedIn()) {
            Account acc = getOrCreateLocalAccount(user, null, null);
            SessionManager.getInstance().login(acc);
        }
    }

    // Sign in with email+password
    public void login(String email, String password, Callback<Account> callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    if (user == null) {
                        callback.onError(new Exception("Thất bại!"));
                        return;
                    }
                    Account acc = getOrCreateLocalAccount(user, null, null);
                    SessionManager.getInstance().login(acc);
                    callback.onSuccess(acc);
                })
                .addOnFailureListener(e -> callback.onError(new Exception("Email hoặc mật khẩu không đúng!")));
    }

    // Register
    public void register(String fullName, String username, String email, String password, Callback<Account> callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    if (user == null) {
                        callback.onError(new Exception("Tạo tài khoản không thành công!"));
                        return;
                    }
                    // Update display name, btw
                    UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                            .setDisplayName(fullName)
                            .build();
                    user.updateProfile(profileUpdates);

                    Account acc = getOrCreateLocalAccount(user, fullName, username);
                    SessionManager.getInstance().login(acc);
                    callback.onSuccess(acc);
                })
                .addOnFailureListener(callback::onError);
    }

    // Sign in with gg
    public void loginWithGoogle(String idToken, Callback<Account> callback) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        auth.signInWithCredential(credential)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    if (user == null) {
                        callback.onError(new Exception("Đăng nhập Google thất bại!"));
                        return;
                    }
                    Account acc = getOrCreateLocalAccount(user, null, null);
                    SessionManager.getInstance().login(acc);
                    callback.onSuccess(acc);
                })
                .addOnFailureListener(callback::onError);
    }

    public void updateProfile(String newName, String newAvatarUrl, Callback<Account> callback) {
        FirebaseUser user = auth.getCurrentUser();
        Account current = SessionManager.getInstance().getCurrentUser();
        if (user == null || current == null) {
            if (callback != null) callback.onError(new Exception("Bạn chưa đăng nhập!"));
            return;
        }

        UserProfileChangeRequest.Builder builder = new UserProfileChangeRequest.Builder()
                .setDisplayName(newName);
        if (newAvatarUrl != null && !newAvatarUrl.isEmpty()) {
            builder.setPhotoUri(Uri.parse(newAvatarUrl));
        }

        user.updateProfile(builder.build())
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

    public void updateInterestedCategories(Account account, List<CategoryEnum> categories, Callback<Void> callback) {
        account.setInterestedCat(categories);
        saveLocalAccount(account);
        if (callback != null) callback.onSuccess(null);
    }

    // Forgot password
    public void sendPasswordReset(String email, Callback<Void> callback) {
        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onError);
    }

    public void logout() {
        auth.signOut();
        SessionManager.getInstance().logout();
    }

    // --- Save and read account - SharedPreferences ---
    private Account getOrCreateLocalAccount(FirebaseUser user, String customName, String customUsername) {
        String uid = user.getUid();
        String email = user.getEmail() != null ? user.getEmail() : "";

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
                : (user.getDisplayName() != null && !user.getDisplayName().isEmpty() ? user.getDisplayName() : username);

        String avatarUrl = user.getPhotoUrl() != null ? user.getPhotoUrl().toString() : "";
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