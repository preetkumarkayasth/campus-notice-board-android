package com.example.campusnoticeboard;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

/**
 * Displays the logged-in user's Email and Role, retrieved from
 * Shared Preferences. Provides navigation to the Notice Board and
 * a Logout action that clears the session and signs the user out
 * of Firebase Authentication.
 */
public class WelcomeActivity extends AppCompatActivity {

    private TextView tvWelcome, tvRole;
    private Button btnLogout, btnGoToNoticeBoard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvRole = findViewById(R.id.tvRole);
        btnLogout = findViewById(R.id.btnLogout);
        btnGoToNoticeBoard = findViewById(R.id.btnGoToNoticeBoard);

        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        String email = prefs.getString(LoginActivity.KEY_EMAIL, "");
        String role = prefs.getString(LoginActivity.KEY_ROLE, "");

        tvWelcome.setText("Welcome, " + email);
        tvRole.setText("Role: " + role);

        // Start the background service that periodically posts a
        // reminder notification about the Notice Board.
        startService(new Intent(this, NotificationService.class));

        btnGoToNoticeBoard.setOnClickListener(v ->
                startActivity(new Intent(WelcomeActivity.this, NoticeBoardActivity.class)));

        btnLogout.setOnClickListener(v -> logout());
    }

    private void logout() {
        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        prefs.edit().clear().apply();

        FirebaseAuth.getInstance().signOut();

        stopService(new Intent(this, NotificationService.class));

        Intent intent = new Intent(WelcomeActivity.this, RegisterActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
