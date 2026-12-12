package com.example.campusnoticeboard;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

/**
 * Allows Staff users to publish notices and all authenticated users
 * (Staff and Student) to view the list of notices retrieved in
 * real time from Firebase Realtime Database.
 */
public class NoticeBoardActivity extends AppCompatActivity {

    private LinearLayout layoutNoticeForm;
    private EditText etNoticeTitle, etNoticeDescription;
    private Button btnPublishNotice;
    private RecyclerView rvNotices;

    private DatabaseReference noticesRef;
    private List<Notice> noticeList = new ArrayList<>();
    private NoticeAdapter noticeAdapter;

    private String currentUserEmail;
    private String currentUserRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notice_board);

        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        currentUserEmail = prefs.getString(LoginActivity.KEY_EMAIL, "");
        currentUserRole = prefs.getString(LoginActivity.KEY_ROLE, "Student");

        layoutNoticeForm = findViewById(R.id.layoutNoticeForm);
        etNoticeTitle = findViewById(R.id.etNoticeTitle);
        etNoticeDescription = findViewById(R.id.etNoticeDescription);
        btnPublishNotice = findViewById(R.id.btnPublishNotice);
        rvNotices = findViewById(R.id.rvNotices);

        // Role-based access control: only Staff can see/use the publish form
        layoutNoticeForm.setVisibility(
                "Staff".equalsIgnoreCase(currentUserRole) ? View.VISIBLE : View.GONE);

        rvNotices.setLayoutManager(new LinearLayoutManager(this));
        noticeAdapter = new NoticeAdapter(noticeList);
        rvNotices.setAdapter(noticeAdapter);

        noticesRef = FirebaseDatabase.getInstance().getReference("notices");

        btnPublishNotice.setOnClickListener(v -> publishNotice());

        loadNotices();
    }

    private void publishNotice() {
        String title = etNoticeTitle.getText().toString().trim();
        String description = etNoticeDescription.getText().toString().trim();

        if (title.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Please fill in title and description", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, "No internet connection. Please connect and try again.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        long timestamp = System.currentTimeMillis();
        Notice notice = new Notice(title, description, currentUserEmail, timestamp);

        String noticeId = noticesRef.push().getKey();
        if (noticeId == null) return;

        noticesRef.child(noticeId).setValue(notice).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(NoticeBoardActivity.this, "Notice Published Successfully",
                        Toast.LENGTH_SHORT).show();
                etNoticeTitle.setText("");
                etNoticeDescription.setText("");
            } else {
                Toast.makeText(NoticeBoardActivity.this,
                        "Failed to publish notice: " + task.getException(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadNotices() {
        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, "No internet connection. Notices cannot be loaded.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        noticesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                noticeList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Notice notice = child.getValue(Notice.class);
                    if (notice != null) {
                        noticeList.add(notice);
                    }
                }
                noticeAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(NoticeBoardActivity.this,
                        "Failed to load notices: " + error.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
