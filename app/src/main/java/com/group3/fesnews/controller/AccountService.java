package com.group3.fesnews.controller;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.group3.fesnews.db.Callback;
import com.group3.fesnews.model.Account;
import com.group3.fesnews.model.CategoryEnum;
import com.group3.fesnews.model.Role;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AccountService {
    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    // Login via email and password
    public void login(String email, String password, Callback<Account> callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser firebaseUser = authResult.getUser();
                    if (firebaseUser == null) {
                        callback.onError(new Exception("Thất bại. Vui lòng thử lại!"));
                        return;
                    }

                    db.collection("accounts").document(firebaseUser.getUid())
                            .get()
                            .addOnSuccessListener(documentSnapshot -> {
                                Account acc = documentSnapshot.toObject(Account.class);
                                if (acc != null) {
                                    SessionManager.getInstance().login(acc);
                                    callback.onSuccess(acc);
                                } else {
                                    callback.onError(new Exception("Tài khoản không tồn tại.!"));
                                }
                            })
                            .addOnFailureListener(callback::onError);
                })
                .addOnFailureListener(e ->
                        callback.onError(new Exception("ERROR" + e.getMessage()))
                );
    }

    // Register via FirebaseAuth and save profile via Firestore
    public void register(Account newAccount, String password, Callback<Account> callback) {
        auth.createUserWithEmailAndPassword(newAccount.getEmail(), password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser firebaseUser = authResult.getUser();
                    if (firebaseUser == null) {
                        callback.onError(new Exception("Vui lòng thử lại!"));
                        return;
                    }

                    String uid = firebaseUser.getUid();
                    newAccount.setUid(uid);
                    if (newAccount.getRole() == null) {
                        newAccount.setRole(Role.USER);
                    }

                    Map<String, Object> data = new HashMap<>();
                    data.put("uid", uid);
                    data.put("username", newAccount.getUsername());
                    data.put("name", newAccount.getName());
                    data.put("role", newAccount.getRole().name());
                    data.put("email", newAccount.getEmail());
                    data.put("avatarUrl", newAccount.getAvatarUrl());
                    data.put("interestedCat", newAccount.getInterestedCat());

                    db.collection("accounts").document(uid)
                            .set(data)
                            .addOnSuccessListener(unused -> {
                                SessionManager.getInstance().login(newAccount);
                                callback.onSuccess(newAccount);
                            })
                            .addOnFailureListener(callback::onError);
                })
                .addOnFailureListener(callback::onError);
    }

    // Update interest categories list
    public void updateInterestedCategories(Account account, List<CategoryEnum> categories, Callback<Void> callback) {
        db.collection("accounts").document(account.getUid())
                .update("interestedCat", categories)
                .addOnSuccessListener(unused -> {
                    account.setInterestedCat(categories);
                    if (callback != null) callback.onSuccess(null);
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e);
                });
    }

    // Logout and sync
    public void logout() {
        auth.signOut();
        SessionManager.getInstance().logout();
    }
}