package com.group3.fesnews.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.group3.fesnews.controller.AccountService;
import com.group3.fesnews.databinding.ActivityRegisterBinding;
import com.group3.fesnews.db.Callback;
import com.group3.fesnews.model.Account;

public class RegisterActivity extends AppCompatActivity {
    private ActivityRegisterBinding binding;
    private AccountService accountService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        accountService = new AccountService(this);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnRegister.setOnClickListener(v -> {
            String fullName = binding.edtFullName.getText() != null
                    ? binding.edtFullName.getText().toString().trim() : "";
            String email = binding.edtRegEmail.getText() != null
                    ? binding.edtRegEmail.getText().toString().trim() : "";
            String password = binding.edtRegPassword.getText() != null
                    ? binding.edtRegPassword.getText().toString().trim() : "";
            String confirm = binding.edtConfirmPassword.getText() != null
                    ? binding.edtConfirmPassword.getText().toString().trim() : "";

            if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (password.length() < 6) {
                Toast.makeText(this, "Mật khẩu phải có ít nhất 6 ký tự!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!password.equals(confirm)) {
                Toast.makeText(this, "Mật khẩu nhập lại không khớp!", Toast.LENGTH_SHORT).show();
                return;
            }

            String username = email.contains("@") ? email.substring(0, email.indexOf("@")) : email;

            binding.btnRegister.setEnabled(false);
            accountService.register(fullName, username, email, password, new Callback<Account>() {
                @Override
                public void onSuccess(Account result) {
                    binding.btnRegister.setEnabled(true);
                    Toast.makeText(RegisterActivity.this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(RegisterActivity.this, SelectTopicActivity.class));
                    finish();
                }

                @Override
                public void onError(Exception e) {
                    binding.btnRegister.setEnabled(true);
                    Toast.makeText(RegisterActivity.this, "Lỗi đăng ký: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        binding.tvBackToLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}
