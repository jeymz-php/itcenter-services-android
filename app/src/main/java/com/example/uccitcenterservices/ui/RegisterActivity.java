package com.example.uccitcenterservices.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.graphics.Typeface;
import android.view.View;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.example.uccitcenterservices.R;
import com.example.uccitcenterservices.api.ApiService;
import com.example.uccitcenterservices.api.RetrofitClient;
import com.example.uccitcenterservices.models.RegisterResponse;
import com.example.uccitcenterservices.utils.TokenManager;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.regex.Pattern;

public class RegisterActivity extends AppCompatActivity {

    private final String[] campusLabels = {
            "UCC Main Campus", "UCC Congressional Campus",
            "UCC Camarin Campus", "UCC Bagong Silang Campus"
    };
    private final String[] campusKeys = {
            "main", "congressional", "camarin", "bagong_silang"
    };
    private final String[] userTypeLabels = {"Student", "Faculty / Staff"};
    private final String[] userTypeKeys = {"student", "faculty_staff"};

    private static final String TERMS_TEXT =
            "1. Purpose of Use\n" +
                    "IT Center services (printing, photocopy, and computer lab) are provided for academic and research purposes only.\n\n" +
                    "2. Account Responsibility\n" +
                    "You are responsible for all activity submitted under your account. Do not share your login credentials.\n\n" +
                    "3. Proper Use\n" +
                    "Handle equipment with care. Do not install software or change system settings on lab computers.\n\n" +
                    "4. Service Limits\n" +
                    "Daily printing, photocopy, and computer lab usage are subject to limits set by the IT Center and may change without prior notice.\n\n" +
                    "5. Account Actions\n" +
                    "The IT Center may restrict, deactivate, or archive an account found to be in violation of these terms.";

    private static final String PRIVACY_TEXT =
            "We collect your name, ID number, email, campus, and account type solely to verify your identity as a UCC student or faculty member and to process your service requests.\n\n" +
                    "Your data is stored securely and is only accessible to authorized IT Center administrators. It is not sold, rented, or shared with third parties.\n\n" +
                    "Uploaded files (e.g. documents for printing) and your profile picture are retained only as long as needed to process your requests and maintain service records.\n\n" +
                    "You may request correction of your account details, or request account deactivation, by contacting the IT Center directly.\n\n" +
                    "This policy is consistent with the Data Privacy Act of 2012 (Republic Act No. 10173) of the Philippines.";

    private EditText etIdNumber, etFirstName, etLastName, etEmail, etPassword, etConfirmPassword;
    private Spinner spinnerCampus, spinnerUserType;
    private CheckBox cbTerms;
    private Button btnNext, btnBack;
    private ProgressBar progressBar;
    private TextView tvError, tvBackToLogin, tvTermsText;
    private TextView tvStrengthLabel, reqLength, reqUppercase, reqNumber, reqSymbol;
    private View segStrength1, segStrength2, segStrength3, segStrength4;
    private ImageView ivProfilePreview, ivTogglePassword, ivToggleConfirmPassword;
    private LinearLayout layoutPhotoPicker, layoutStep1, layoutStep2, layoutStep3, layoutStep4;
    private TextView tvStep1Circle, tvStep2Circle, tvStep3Circle, tvStep4Circle;

    // Review step views
    private ImageView ivReviewPhoto;
    private TextView tvReviewPhotoStatus, tvReviewIdNumber, tvReviewName, tvReviewEmail, tvReviewCampus, tvReviewUserType;

    private int currentStep = 1;
    private static final int TOTAL_STEPS = 4;
    private Uri selectedPhotoUri = null;
    private TokenManager tokenManager;

    private boolean hasViewedTerms = false;
    private boolean hasViewedPrivacy = false;
    private boolean passwordVisible = false;
    private boolean confirmPasswordVisible = false;

    private static final Pattern HAS_UPPER = Pattern.compile("[A-Z]");
    private static final Pattern HAS_NUMBER = Pattern.compile("[0-9]");
    private static final Pattern HAS_SYMBOL = Pattern.compile("[@$!%*#?&]");

    private final ActivityResultLauncher<String> photoPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedPhotoUri = uri;
                    ivProfilePreview.setImageURI(uri);
                    ivProfilePreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    ivProfilePreview.setPadding(0, 0, 0, 0);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        tokenManager = new TokenManager(this);

        etIdNumber = findViewById(R.id.etIdNumber);
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        spinnerCampus = findViewById(R.id.spinnerCampus);
        spinnerUserType = findViewById(R.id.spinnerUserType);
        cbTerms = findViewById(R.id.cbTerms);
        btnNext = findViewById(R.id.btnNext);
        btnBack = findViewById(R.id.btnBack);
        progressBar = findViewById(R.id.progressBar);
        tvError = findViewById(R.id.tvError);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);
        tvTermsText = findViewById(R.id.tvTermsText);
        tvStrengthLabel = findViewById(R.id.tvStrengthLabel);
        reqLength = findViewById(R.id.reqLength);
        reqUppercase = findViewById(R.id.reqUppercase);
        reqNumber = findViewById(R.id.reqNumber);
        reqSymbol = findViewById(R.id.reqSymbol);
        segStrength1 = findViewById(R.id.segStrength1);
        segStrength2 = findViewById(R.id.segStrength2);
        segStrength3 = findViewById(R.id.segStrength3);
        segStrength4 = findViewById(R.id.segStrength4);
        ivProfilePreview = findViewById(R.id.ivProfilePreview);
        ivTogglePassword = findViewById(R.id.ivTogglePassword);
        ivToggleConfirmPassword = findViewById(R.id.ivToggleConfirmPassword);
        layoutPhotoPicker = findViewById(R.id.layoutPhotoPicker);
        layoutStep1 = findViewById(R.id.layoutStep1);
        layoutStep2 = findViewById(R.id.layoutStep2);
        layoutStep3 = findViewById(R.id.layoutStep3);
        layoutStep4 = findViewById(R.id.layoutStep4);
        tvStep1Circle = findViewById(R.id.tvStep1Circle);
        tvStep2Circle = findViewById(R.id.tvStep2Circle);
        tvStep3Circle = findViewById(R.id.tvStep3Circle);
        tvStep4Circle = findViewById(R.id.tvStep4Circle);

        ivReviewPhoto = findViewById(R.id.ivReviewPhoto);
        tvReviewPhotoStatus = findViewById(R.id.tvReviewPhotoStatus);
        tvReviewIdNumber = findViewById(R.id.tvReviewIdNumber);
        tvReviewName = findViewById(R.id.tvReviewName);
        tvReviewEmail = findViewById(R.id.tvReviewEmail);
        tvReviewCampus = findViewById(R.id.tvReviewCampus);
        tvReviewUserType = findViewById(R.id.tvReviewUserType);

        spinnerCampus.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, campusLabels));
        spinnerUserType.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, userTypeLabels));

        layoutPhotoPicker.setOnClickListener(v -> photoPickerLauncher.launch("image/*"));

        setupTermsText();
        setupPasswordToggles();
        setupPasswordStrengthWatcher();

        btnNext.setOnClickListener(v -> onNextClicked());
        btnBack.setOnClickListener(v -> {
            if (currentStep > 1) {
                currentStep--;
                updateStepUI();
            }
        });

        tvBackToLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });

        updateStepUI();
    }

    // ── Password strength meter + live requirements checklist ──
    private void setupPasswordStrengthWatcher() {
        etPassword.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable editable) {
                String pw = editable.toString();

                boolean lengthOk = pw.length() >= 8;
                boolean upperOk = HAS_UPPER.matcher(pw).find();
                boolean numberOk = HAS_NUMBER.matcher(pw).find();
                boolean symbolOk = HAS_SYMBOL.matcher(pw).find();

                setRequirementState(reqLength, "At least 8 characters", lengthOk);
                setRequirementState(reqUppercase, "One uppercase letter (A–Z)", upperOk);
                setRequirementState(reqNumber, "One number (0–9)", numberOk);
                setRequirementState(reqSymbol, "One symbol (@$!%*#?&)", symbolOk);

                int score = (lengthOk ? 1 : 0) + (upperOk ? 1 : 0) + (numberOk ? 1 : 0) + (symbolOk ? 1 : 0);
                updateStrengthMeter(pw.isEmpty() ? 0 : score);
            }
        });
    }

    private void setRequirementState(TextView view, String label, boolean met) {
        view.setText((met ? "✓  " : "○  ") + label);
        view.setTextColor(ContextCompat.getColor(this, met ? R.color.g600 : R.color.gray400));
    }

    private void updateStrengthMeter(int score) {
        View[] segments = { segStrength1, segStrength2, segStrength3, segStrength4 };
        int filledColor;
        String label;

        if (score <= 1) {
            filledColor = ContextCompat.getColor(this, R.color.red);
            label = score == 0 ? " " : "Weak password";
        } else if (score <= 3) {
            filledColor = 0xFFE67E00; // orange, matches web app's --orange
            label = "Fair password";
        } else {
            filledColor = ContextCompat.getColor(this, R.color.g600);
            label = "Strong password";
        }

        for (int i = 0; i < segments.length; i++) {
            segments[i].setBackgroundColor(i < score ? filledColor : ContextCompat.getColor(this, R.color.gray200));
        }
        tvStrengthLabel.setText(label);
        tvStrengthLabel.setTextColor(filledColor);
    }

    // Makes "Terms & Conditions" and "Data Privacy Policy" independently
    // tappable within the same sentence, each opening its own dialog.
    private void setupTermsText() {
        String full = "I agree to the Terms & Conditions and Data Privacy Policy";
        SpannableString spannable = new SpannableString(full);

        int termsStart = full.indexOf("Terms & Conditions");
        int termsEnd = termsStart + "Terms & Conditions".length();
        int privacyStart = full.indexOf("Data Privacy Policy");
        int privacyEnd = privacyStart + "Data Privacy Policy".length();

        ClickableSpan termsSpan = new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                showTermsDialog();
            }
        };
        ClickableSpan privacySpan = new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                showPrivacyDialog();
            }
        };

        int green = ContextCompat.getColor(this, R.color.g700);
        spannable.setSpan(termsSpan, termsStart, termsEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannable.setSpan(new ForegroundColorSpan(green), termsStart, termsEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannable.setSpan(new StyleSpan(Typeface.BOLD), termsStart, termsEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        spannable.setSpan(privacySpan, privacyStart, privacyEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannable.setSpan(new ForegroundColorSpan(green), privacyStart, privacyEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannable.setSpan(new StyleSpan(Typeface.BOLD), privacyStart, privacyEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        tvTermsText.setText(spannable);
        tvTermsText.setMovementMethod(LinkMovementMethod.getInstance());
    }

    private void showTermsDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Terms & Conditions")
                .setMessage(TERMS_TEXT)
                .setPositiveButton("Close", (dialog, which) -> {
                    hasViewedTerms = true;
                    updateCheckboxAvailability();
                })
                .show();
    }

    private void showPrivacyDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Data Privacy Policy")
                .setMessage(PRIVACY_TEXT)
                .setPositiveButton("Close", (dialog, which) -> {
                    hasViewedPrivacy = true;
                    updateCheckboxAvailability();
                })
                .show();
    }

    private void updateCheckboxAvailability() {
        cbTerms.setEnabled(hasViewedTerms && hasViewedPrivacy);
    }

    private void setupPasswordToggles() {
        ivTogglePassword.setOnClickListener(v -> {
            passwordVisible = !passwordVisible;
            if (passwordVisible) {
                etPassword.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                        | android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                ivTogglePassword.setImageResource(R.drawable.ic_eye);
            } else {
                etPassword.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                        | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
                ivTogglePassword.setImageResource(R.drawable.ic_eye_off);
            }
            etPassword.setSelection(etPassword.getText().length());
        });

        ivToggleConfirmPassword.setOnClickListener(v -> {
            confirmPasswordVisible = !confirmPasswordVisible;
            if (confirmPasswordVisible) {
                etConfirmPassword.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                        | android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                ivToggleConfirmPassword.setImageResource(R.drawable.ic_eye);
            } else {
                etConfirmPassword.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                        | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
                ivToggleConfirmPassword.setImageResource(R.drawable.ic_eye_off);
            }
            etConfirmPassword.setSelection(etConfirmPassword.getText().length());
        });
    }

    private void onNextClicked() {
        hideError();
        if (currentStep == 1) {
            if (!validateStep1()) return;
            currentStep = 2;
            updateStepUI();
        } else if (currentStep == 2) {
            if (!validateStep2()) return;
            currentStep = 3;
            updateStepUI();
        } else if (currentStep == 3) {
            if (!validateStep3()) return;
            populateReviewStep();
            currentStep = 4;
            updateStepUI();
        } else {
            attemptRegister();
        }
    }

    private boolean validateStep1() {
        if (etIdNumber.getText().toString().trim().length() != 8) {
            showError("ID Number must be exactly 8 digits.");
            return false;
        }
        if (etFirstName.getText().toString().trim().isEmpty()
                || etLastName.getText().toString().trim().isEmpty()) {
            showError("Please enter your first and last name.");
            return false;
        }
        return true;
    }

    private boolean validateStep2() {
        String email = etEmail.getText().toString().trim();
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError("Please enter a valid email address.");
            return false;
        }
        return true;
    }

    private boolean validateStep3() {
        String password = etPassword.getText().toString();
        String confirm = etConfirmPassword.getText().toString();

        boolean lengthOk = password.length() >= 8;
        boolean upperOk = HAS_UPPER.matcher(password).find();
        boolean numberOk = HAS_NUMBER.matcher(password).find();
        boolean symbolOk = HAS_SYMBOL.matcher(password).find();

        if (!lengthOk || !upperOk || !numberOk || !symbolOk) {
            showError("Password doesn't meet all requirements yet — check the list above.");
            return false;
        }
        if (!password.equals(confirm)) {
            showError("Passwords do not match.");
            return false;
        }
        if (!hasViewedTerms || !hasViewedPrivacy) {
            showError("Please review both the Terms & Conditions and Data Privacy Policy first.");
            return false;
        }
        if (!cbTerms.isChecked()) {
            showError("Please check the box to agree to the Terms & Conditions and Data Privacy Policy.");
            return false;
        }
        return true;
    }

    // Fills in Step 4 with everything collected so far — password is
    // deliberately never shown back, even masked, on a review screen.
    private void populateReviewStep() {
        tvReviewIdNumber.setText(etIdNumber.getText().toString().trim());
        tvReviewName.setText(etFirstName.getText().toString().trim() + " " + etLastName.getText().toString().trim());
        tvReviewEmail.setText(etEmail.getText().toString().trim());
        tvReviewCampus.setText(campusLabels[spinnerCampus.getSelectedItemPosition()]);
        tvReviewUserType.setText(userTypeLabels[spinnerUserType.getSelectedItemPosition()]);

        if (selectedPhotoUri != null) {
            ivReviewPhoto.setImageURI(selectedPhotoUri);
            ivReviewPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
            ivReviewPhoto.setPadding(0, 0, 0, 0);
            tvReviewPhotoStatus.setText("Photo selected ✓");
        } else {
            ivReviewPhoto.setImageResource(android.R.drawable.ic_menu_camera);
            ivReviewPhoto.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            ivReviewPhoto.setPadding(12, 12, 12, 12);
            tvReviewPhotoStatus.setText("No photo selected — you can add one later from your profile");
        }
    }

    private void updateStepUI() {
        layoutStep1.setVisibility(currentStep == 1 ? View.VISIBLE : View.GONE);
        layoutStep2.setVisibility(currentStep == 2 ? View.VISIBLE : View.GONE);
        layoutStep3.setVisibility(currentStep == 3 ? View.VISIBLE : View.GONE);
        layoutStep4.setVisibility(currentStep == 4 ? View.VISIBLE : View.GONE);

        setCircleState(tvStep1Circle, currentStep >= 1);
        setCircleState(tvStep2Circle, currentStep >= 2);
        setCircleState(tvStep3Circle, currentStep >= 3);
        setCircleState(tvStep4Circle, currentStep >= 4);

        btnBack.setVisibility(currentStep == 1 ? View.GONE : View.VISIBLE);
        btnNext.setText(currentStep == TOTAL_STEPS ? "Create Account" : "Next  →");

        hideError();
    }

    private void setCircleState(TextView circle, boolean active) {
        circle.setBackgroundResource(active ? R.drawable.step_circle_active : R.drawable.step_circle_inactive);
        circle.setTextColor(ContextCompat.getColor(this, active ? R.color.white : R.color.gray600));
    }

    private void attemptRegister() {
        String idNumber = etIdNumber.getText().toString().trim();
        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();
        String campus = campusKeys[spinnerCampus.getSelectedItemPosition()];
        String userType = userTypeKeys[spinnerUserType.getSelectedItemPosition()];

        setLoading(true);

        MediaType textType = MediaType.parse("text/plain");

        MultipartBody.Part photoPart = null;
        if (selectedPhotoUri != null) {
            File photoFile = uriToFile(selectedPhotoUri);
            if (photoFile != null) {
                RequestBody photoBody = RequestBody.create(MediaType.parse("image/*"), photoFile);
                photoPart = MultipartBody.Part.createFormData("profile_picture", photoFile.getName(), photoBody);
            }
        }

        ApiService api = RetrofitClient.getApiService(this);
        api.register(
                RequestBody.create(textType, idNumber),
                RequestBody.create(textType, firstName),
                RequestBody.create(textType, lastName),
                RequestBody.create(textType, email),
                RequestBody.create(textType, campus),
                RequestBody.create(textType, userType),
                RequestBody.create(textType, password),
                RequestBody.create(textType, confirmPassword),
                RequestBody.create(textType, "1"),
                photoPart
        ).enqueue(new Callback<RegisterResponse>() {
            @Override
            public void onResponse(Call<RegisterResponse> call, Response<RegisterResponse> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    tokenManager.saveToken(response.body().getToken());
                    Toast.makeText(RegisterActivity.this,
                            "Account created! Awaiting IT Center approval.", Toast.LENGTH_LONG).show();
                    // DashboardActivity not built yet — next screen.
                } else {
                    showError("Registration failed. Check that your ID number and email aren't already used.");
                }
            }

            @Override
            public void onFailure(Call<RegisterResponse> call, Throwable t) {
                setLoading(false);
                showError("Couldn't reach the server. Check your connection and try again.");
            }
        });
    }

    private File uriToFile(Uri uri) {
        try {
            String fileName = "upload_" + System.currentTimeMillis() + ".jpg";
            File tempFile = new File(getCacheDir(), fileName);
            InputStream inputStream = getContentResolver().openInputStream(uri);
            FileOutputStream outputStream = new FileOutputStream(tempFile);

            byte[] buffer = new byte[4096];
            int bytesRead;
            while (inputStream != null && (bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.close();
            if (inputStream != null) inputStream.close();
            return tempFile;
        } catch (Exception e) {
            return null;
        }
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnNext.setEnabled(!loading);
        btnBack.setEnabled(!loading);
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        tvError.setVisibility(View.GONE);
    }
}