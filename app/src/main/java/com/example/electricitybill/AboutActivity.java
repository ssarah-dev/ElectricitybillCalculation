package com.example.electricitybill;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class AboutActivity extends AppCompatActivity {

    private TextView textGitHubLink;
    private TextView textStudentName, textStudentId, textCourseCode, textCourseName;
    private TextView textCopyright, textAppVersion;
    private Button buttonBackFromAbout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("About");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        initViews();
        setStudentInfo();
        setupGitHubLink();
        setupButtonListener();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void initViews() {
        textGitHubLink = findViewById(R.id.textGitHubLink);
        textStudentName = findViewById(R.id.textStudentName);
        textStudentId = findViewById(R.id.textStudentId);
        textCourseCode = findViewById(R.id.textCourseCode);
        textCourseName = findViewById(R.id.textCourseName);
        textCopyright = findViewById(R.id.textCopyright);
        textAppVersion = findViewById(R.id.textAppVersion);
        buttonBackFromAbout = findViewById(R.id.buttonBackFromAbout);
    }

    private void setStudentInfo() {
        textStudentName.setText(getString(R.string.student_name));
        textStudentId.setText(getString(R.string.student_id));
        textCourseCode.setText(getString(R.string.course_code));
        textCourseName.setText(getString(R.string.course_name));
        textCopyright.setText(getString(R.string.copyright));
        textAppVersion.setText("Version 2.0.0");

        // Set GitHub URL
        textGitHubLink.setText("https://github.com/ssarah-dev/ElectricitybillCalcApp.git");
    }

    private void setupGitHubLink() {
        textGitHubLink.setOnClickListener(v -> {
            String githubUrl = textGitHubLink.getText().toString();

            // Ensure URL has proper scheme
            if (!githubUrl.startsWith("http://") && !githubUrl.startsWith("https://")) {
                githubUrl = "https://" + githubUrl;
            }

            try {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(githubUrl));
                startActivity(browserIntent);
            } catch (Exception e) {
                Toast.makeText(this, "Cannot open browser", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupButtonListener() {
        buttonBackFromAbout.setOnClickListener(v -> finish());
    }
}