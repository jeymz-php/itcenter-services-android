package com.example.uccitcenterservices.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.uccitcenterservices.R;
import com.example.uccitcenterservices.api.ApiService;
import com.example.uccitcenterservices.api.RetrofitClient;
import com.example.uccitcenterservices.models.LoginResponse;
import com.example.uccitcenterservices.utils.TokenManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    // Display label -> API key, must match config/campuses.php exactly
    private final String[] campusLabels = {
            "UCC Main Campus", "UCC Congressional Campus",
            "UCC Camarin Campus", "UCC Bagong Silang Campus"
    };
    private final String[] campusKeys = {
            "main", "congressional", "camarin", "bagong_silang"
    };

    private final String[] userTypeLabels = {"Student", "Faculty / Staff"};
    private final String[] userTypeKeys = {"student", "faculty_staff"};

    private Spinner spinnerCampus, spinnerUserType;
    private EditText etIdNumber, etPassword;
    private Button btnLogin;
    private ProgressBar progressBar;
    private TextView tvError, tvRegister, tvBackToHome;

    private TokenManager tokenManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        tokenManager = new TokenManager(this);

        // Already logged in? Skip straight past login.
        if (tokenManager.isLoggedIn()) {
            goToDashboard();
            return;
        }

        spinnerCampus = findViewById(R.id.spinnerCampus);
        spinnerUserType = findViewById(R.id.spinnerUserType);
        etIdNumber = findViewById(R.id.etIdNumber);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        progressBar = findViewById(R.id.progressBar);
        tvError = findViewById(R.id.tvError);
        tvRegister = findViewById(R.id.tvRegister);
        tvBackToHome = findViewById(R.id.tvBackToHome);

        spinnerCampus.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, campusLabels));
        spinnerUserType.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, userTypeLabels));

        btnLogin.setOnClickListener(v -> attemptLogin());

        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });

        tvBackToHome.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, WelcomeActivity.class));
            finish();
        });
    }

    private void attemptLogin() {
        String idNumber = etIdNumber.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (idNumber.isEmpty() || password.isEmpty()) {
            showError("Please fill in your ID number and password.");
            return;
        }

        String campus = campusKeys[spinnerCampus.getSelectedItemPosition()];
        String userType = userTypeKeys[spinnerUserType.getSelectedItemPosition()];

        setLoading(true);

        ApiService api = RetrofitClient.getApiService(this);
        api.login(campus, userType, idNumber, password).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                setLoading(false);

                if (response.isSuccessful() && response.body() != null) {
                    tokenManager.saveToken(response.body().getToken());
                    goToDashboard();
                } else {
                    showError("Invalid credentials. Please check your details and try again.");
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                setLoading(false);
                showError("Couldn't reach the server. Check your connection and try again.");
            }
        });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }

    private void goToDashboard() {
        // We haven't built DashboardActivity yet — placeholder for next step.
        // Intent intent = new Intent(this, DashboardActivity.class);
        // startActivity(intent);
        // finish();
        Toast.makeText(this, "Login successful! Dashboard screen coming next.", Toast.LENGTH_LONG).show();
    }
}