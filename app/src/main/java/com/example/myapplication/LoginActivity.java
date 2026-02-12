package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.api.AuthManager;
import com.example.myapplication.api.LoginResponse;
import com.google.android.material.textfield.TextInputEditText;

/**
 * 登录Activity
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvError;
    private ProgressBar progressBar;
    private AuthManager authManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        authManager = AuthManager.getInstance(this);
        
        // 如果已登录，直接跳转主页
        if (authManager.isLoggedIn()) {
            goToMain();
            return;
        }

        initViews();
    }

    private void initViews() {
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvError = findViewById(R.id.tv_error);
        progressBar = findViewById(R.id.progress_bar);

        btnLogin.setOnClickListener(v -> doLogin());
    }

    private void doLogin() {
        String username = etUsername.getText() != null ? 
            etUsername.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? 
            etPassword.getText().toString().trim() : "";

        // 验证输入
        if (username.isEmpty()) {
            showError("请输入学号/用户名");
            return;
        }
        if (password.isEmpty()) {
            showError("请输入密码");
            return;
        }

        // 显示加载状态
        setLoading(true);
        hideError();

        // 调用登录接口
        authManager.login(username, password, new AuthManager.AuthCallback() {
            @Override
            public void onSuccess(LoginResponse response) {
                setLoading(false);
                Toast.makeText(LoginActivity.this, 
                    "欢迎回来，" + response.getNickname(), Toast.LENGTH_SHORT).show();
                goToMain();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                showError(message);
            }
        });
    }

    private void setLoading(boolean loading) {
        btnLogin.setEnabled(!loading);
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setText(loading ? "登录中..." : "登 录");
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        tvError.setVisibility(View.GONE);
    }

    private void goToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
