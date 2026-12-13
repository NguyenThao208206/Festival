package com.group3.fesnews.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.group3.fesnews.controller.AccountService;
import com.group3.fesnews.controller.SessionManager;
import com.group3.fesnews.databinding.ActivityLoginBinding;
import com.group3.fesnews.db.Callback;
import com.group3.fesnews.model.Account;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private AccountService accountService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        accountService = new AccountService(this);
        if (SessionManager.getInstance().isLoggedIn()) {
            navigateToMain();
            return;
        }

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnGoogleLogin.setVisibility(View.GONE);

        binding.btnLogin.setOnClickListener(v -> {
            String email = binding.edtEmail.getText() != null
                    ? binding.edtEmail.getText().toString().trim() : "";
            String password = binding.edtPassword.getText() != null
                    ? binding.edtPassword.getText().toString().trim() : "";

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ email và mật khẩu!", Toast.LENGTH_SHORT).show();
                return;
            }

            binding.btnLogin.setEnabled(false);
            accountService.login(email, password, new Callback<Account>() {
                @Override
                public void onSuccess(Account result) {
                    binding.btnLogin.setEnabled(true);
                    Toast.makeText(LoginActivity.this, "Chào mừng " + result.getName(), Toast.LENGTH_SHORT).show();
                    navigateToMain();
                }

                @Override
                public void onError(Exception e) {
                    binding.btnLogin.setEnabled(true);
                    Toast.makeText(LoginActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        binding.tvGoToRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            finish();
        });
    }

    private void navigateToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}