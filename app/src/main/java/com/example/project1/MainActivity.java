package com.example.project1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // --- Declare View Variables (DO NOT initialize here) ---
    private LinearLayout loginView;
    private View newPasswordView;
    private View registerView;

    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "UserPrefs";


    // Login UI elements
    private EditText usernameInput, passwordInput;
    private Button loginButton, forgotPasswordButton; // Added forgotPasswordButton
    private TextView registerLink;

    // New Password UI elements
    private EditText newPasswordInput, confirmPasswordInput;
    private Button savePasswordButton;
    private TextView backToLoginLink;

    //Register UI Elements
    private EditText registerUsernameInput, registerPasswordInput, registerConfirmPasswordInput;
    private Button registerButton;
    private TextView backToLoginFromRegisterLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // --- Initialize ALL views here, inside onCreate ---
        loginView = findViewById(R.id.login_view);
        newPasswordView = findViewById(R.id.new_password_view);
        registerView = findViewById(R.id.register_view);


        // --- Initialize Login UI ---
        usernameInput = findViewById(R.id.username_input);
        passwordInput = findViewById(R.id.password_input);
        loginButton = findViewById(R.id.login_button);
        forgotPasswordButton = findViewById(R.id.forgot_password_button); // New Button
        registerLink = findViewById(R.id.link_register); // New Register Link

        // --- Initialize New Password UI ---
        newPasswordInput = newPasswordView.findViewById(R.id.new_password_input);
        confirmPasswordInput = newPasswordView.findViewById(R.id.confirm_password_input);
        savePasswordButton = newPasswordView.findViewById(R.id.save_password_button);
        backToLoginLink = newPasswordView.findViewById(R.id.link_back_to_login);

        // --- Initialize Register UI ---
        registerUsernameInput = registerView.findViewById(R.id.register_username_input);
        registerPasswordInput = registerView.findViewById(R.id.register_password_input);
        registerConfirmPasswordInput = registerView.findViewById(R.id.register_confirm_password_input);
        registerButton = registerView.findViewById(R.id.register_button);
        backToLoginFromRegisterLink = registerView.findViewById(R.id.link_back_to_login_from_register);

        // --- Set Click Listeners ---
        loginButton.setOnClickListener(v -> validateLoginForm());
        savePasswordButton.setOnClickListener(v -> validateNewPasswordForm());
        registerButton.setOnClickListener(v -> validateRegisterForm());

        // Listeners to switch between views
        forgotPasswordButton.setOnClickListener(v -> showView("password"));
        registerLink.setOnClickListener(v -> showView("register"));
        backToLoginLink.setOnClickListener(v -> showView("login"));
        backToLoginFromRegisterLink.setOnClickListener(v -> showView("login"));

    }
    // A single function to manage which view is shown
    private void showView(String viewName) {
        // Hide all views first
        loginView.setVisibility(View.GONE);
        newPasswordView.setVisibility(View.GONE);
        registerView.setVisibility(View.GONE);

        // Show the requested view
        switch (viewName) {
            case "password":
                newPasswordView.setVisibility(View.VISIBLE);
                break;
            case "register":
                registerView.setVisibility(View.VISIBLE);
                break;
            case "login":
            default:
                loginView.setVisibility(View.VISIBLE);
                break;
        }
    }

    private void validateRegisterForm() {
        String username = registerUsernameInput.getText().toString().trim();
        String password = registerPasswordInput.getText().toString().trim();
        String confirmPassword = registerConfirmPasswordInput.getText().toString().trim();

        if (TextUtils.isEmpty(username)) {
            registerUsernameInput.setError("Username is required");
            registerUsernameInput.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            registerPasswordInput.setError("Password is required");
            registerPasswordInput.requestFocus();
            return;
        }

        if (password.length() < 6) {
            registerPasswordInput.setError("Password must be at least 6 characters");
            registerPasswordInput.requestFocus();
            return;
        }
        if (!password.equals(confirmPassword)) {
            registerConfirmPasswordInput.setError("Passwords do not match");
            registerConfirmPasswordInput.requestFocus();
            return;
        }

        // --- THIS IS THE LOGIC TO SAVE THE DATA ---
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("username", username);
        editor.putString("password", password);
        editor.apply(); // Use apply() to save changes asynchronously

        Toast.makeText(this, "Registration successful! Please login.", Toast.LENGTH_LONG).show();

        // Switch back to the login screen
        showView("login");
    }

    private void validateLoginForm() {
        String enteredUsername = usernameInput.getText().toString().trim();
        String enteredPassword = passwordInput.getText().toString().trim();

        if (TextUtils.isEmpty(enteredUsername)) {
            usernameInput.setError("Username is required");
            usernameInput.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(enteredPassword)) {
            passwordInput.setError("Password is required");
            passwordInput.requestFocus();
            return;
        }

        // Retrieve the saved credentials from SharedPreferences
        // This will now work correctly because sharedPreferences is initialized
        String savedUsername = sharedPreferences.getString("username", null);
        String savedPassword = sharedPreferences.getString("password", null);

        // Check if the entered credentials match the saved ones
        if (enteredUsername.equals(savedUsername) && savedPassword != null && enteredPassword.equals(savedPassword)) {
            // Login successful
            Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show();

            // Navigate to the GalleryActivity
            Intent intent = new Intent(MainActivity.this, GalleryActivity.class);
            startActivity(intent);
            finish(); // Close the login activity so the user can't go back to it

        } else {
            // Login failed
            Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show();
        }
    }


    private void validateNewPasswordForm() {
        String newPassword = newPasswordInput.getText().toString().trim();
        String confirmPassword = confirmPasswordInput.getText().toString().trim();

        if (TextUtils.isEmpty(newPassword)) {
            newPasswordInput.setError("New password is required");
            newPasswordInput.requestFocus();
            return;
        }

        if (newPassword.length() < 6) {
            newPasswordInput.setError("Password must be at least 6 characters");
            newPasswordInput.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            confirmPasswordInput.setError("Please confirm your password");
            confirmPasswordInput.requestFocus();
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            confirmPasswordInput.setError("Passwords do not match");
            confirmPasswordInput.requestFocus();
            return;
        }

        Toast.makeText(this, "Password has been reset successfully!", Toast.LENGTH_LONG).show();
        showView("login");
    }
}
