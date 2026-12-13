package com.group3.fesnews.view;

import android.content.Intent;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import android.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialCancellationException;
import androidx.credentials.exceptions.GetCredentialException;
import androidx.core.content.ContextCompat;
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.group3.fesnews.R;
import com.group3.fesnews.controller.AccountService;
import com.group3.fesnews.controller.SessionManager;
import com.group3.fesnews.databinding.ActivityLoginBinding;
import com.group3.fesnews.db.Callback;
import com.group3.fesnews.model.Account;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private AccountService accountService;
    private CredentialManager credentialManager;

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

        credentialManager = CredentialManager.create(this);
        binding.btnGoogleLogin.setOnClickListener(v -> signInWithGoogle());

        binding.tabLogin.setOnClickListener(v -> showLoginForm());
        binding.tabRegister.setOnClickListener(v -> showRegisterForm());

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

        binding.tvForgotPassword.setOnClickListener(v -> {
            EditText edtMail = new EditText(this);
            edtMail.setHint("Nhập email đã đăng ký");
            edtMail.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                    | android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
            if (binding.edtEmail.getText() != null) edtMail.setText(binding.edtEmail.getText().toString().trim());
            new AlertDialog.Builder(this)
                    .setTitle("Quên mật khẩu")
                    .setMessage("Chúng tôi sẽ gửi liên kết đặt lại mật khẩu tới email của bạn.")
                    .setView(edtMail)
                    .setPositiveButton("Gửi", (d, w) -> {
                        String mail = edtMail.getText().toString().trim();
                        if (mail.isEmpty()) {
                            Toast.makeText(this, "Vui lòng nhập email!", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        accountService.sendPasswordReset(mail, new Callback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                Toast.makeText(LoginActivity.this, "Đã gửi email đặt lại mật khẩu!", Toast.LENGTH_LONG).show();
                            }

                            @Override
                            public void onError(Exception e) {
                                Toast.makeText(LoginActivity.this, "Không gửi được: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            }
                        });
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });

        binding.tvGoToRegister.setOnClickListener(v -> {
            showRegisterForm();
        });

        binding.btnRegister.setOnClickListener(v -> {
            String fullName = binding.edtRegName.getText() != null
                    ? binding.edtRegName.getText().toString().trim() : "";
            String email = binding.edtRegEmail.getText() != null
                    ? binding.edtRegEmail.getText().toString().trim() : "";
            String password = binding.edtRegPassword.getText() != null
                    ? binding.edtRegPassword.getText().toString().trim() : "";
            String confirmPassword = binding.edtRegConfirmPassword.getText() != null
                    ? binding.edtRegConfirmPassword.getText().toString().trim() : "";

            if (fullName.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (password.length() < 6) {
                Toast.makeText(this, "Mật khẩu phải có ít nhất 6 ký tự!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Mật khẩu nhập lại không khớp!", Toast.LENGTH_SHORT).show();
                return;
            }

            String username = email.contains("@") ? email.substring(0, email.indexOf("@")) : email;
            binding.btnRegister.setEnabled(false);
            accountService.register(fullName, username, email, password, new Callback<Account>() {
                @Override
                public void onSuccess(Account result) {
                    binding.btnRegister.setEnabled(true);
                    Toast.makeText(LoginActivity.this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(LoginActivity.this, SelectTopicActivity.class));
                    finish();
                }

                @Override
                public void onError(Exception e) {
                    binding.btnRegister.setEnabled(true);
                    Toast.makeText(LoginActivity.this, "Lỗi đăng ký: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void showLoginForm() {
        binding.layoutLoginForm.setVisibility(View.VISIBLE);
        binding.layoutRegisterForm.setVisibility(View.GONE);
        updateSelectedTab(true);
    }

    private void showRegisterForm() {
        binding.layoutLoginForm.setVisibility(View.GONE);
        binding.layoutRegisterForm.setVisibility(View.VISIBLE);
        updateSelectedTab(false);
    }

    private void updateSelectedTab(boolean loginSelected) {
        int selectedColor = ContextCompat.getColor(this, com.group3.fesnews.R.color.purple_primary);
        int normalColor = ContextCompat.getColor(this, com.group3.fesnews.R.color.text_primary);

        binding.tabLogin.setBackgroundResource(loginSelected ? R.drawable.bg_tab_selected : 0);
        binding.tabRegister.setBackgroundResource(loginSelected ? 0 : R.drawable.bg_tab_selected);
        binding.tabLogin.setTextColor(loginSelected ? selectedColor : normalColor);
        binding.tabRegister.setTextColor(loginSelected ? normalColor : selectedColor);
        binding.tabLogin.setElevation(loginSelected ? dpToPx(1) : 0);
        binding.tabRegister.setElevation(loginSelected ? 0 : dpToPx(1));
    }

    private float dpToPx(float dp) {
        return dp * getResources().getDisplayMetrics().density;
    }

    private void signInWithGoogle() {
        binding.btnGoogleLogin.setEnabled(false);

        GetSignInWithGoogleOption googleOption = new GetSignInWithGoogleOption.Builder(
                getString(R.string.default_web_client_id)).build();
        GetCredentialRequest request = new GetCredentialRequest.Builder()
                .addCredentialOption(googleOption)
                .build();

        credentialManager.getCredentialAsync(
                this,
                request,
                new CancellationSignal(),
                ContextCompat.getMainExecutor(this),
                new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                    @Override
                    public void onResult(GetCredentialResponse result) {
                        handleGoogleCredential(result.getCredential());
                    }

                    @Override
                    public void onError(GetCredentialException e) {
                        binding.btnGoogleLogin.setEnabled(true);
                        if (!(e instanceof GetCredentialCancellationException)) {
                            Toast.makeText(LoginActivity.this,
                                    "Không thể đăng nhập bằng Google: " + e.getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void handleGoogleCredential(Credential credential) {
        if (!(credential instanceof CustomCredential)
                || !GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL.equals(credential.getType())) {
            binding.btnGoogleLogin.setEnabled(true);
            Toast.makeText(this, "Thông tin đăng nhập Google không hợp lệ!", Toast.LENGTH_LONG).show();
            return;
        }

        GoogleIdTokenCredential googleCredential = GoogleIdTokenCredential.createFrom(
                ((CustomCredential) credential).getData());
        accountService.loginWithGoogle(googleCredential.getIdToken(), new Callback<Account>() {
            @Override
            public void onSuccess(Account result) {
                binding.btnGoogleLogin.setEnabled(true);
                Toast.makeText(LoginActivity.this, "Chào mừng " + result.getName(), Toast.LENGTH_SHORT).show();
                navigateToMain();
            }

            @Override
            public void onError(Exception e) {
                binding.btnGoogleLogin.setEnabled(true);
                Toast.makeText(LoginActivity.this,
                        "Không thể đăng nhập bằng Google: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void navigateToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
