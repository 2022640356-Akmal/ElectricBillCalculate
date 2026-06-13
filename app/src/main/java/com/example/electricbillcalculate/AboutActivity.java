package com.example.electricbillcalculate;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    // ===== FILL IN YOUR DETAILS BELOW =====
    private static final String STUDENT_NAME = "MUHAMMAD AKMAL HAZIQ BIN AHMAD AZIZI";
    private static final String STUDENT_ID   = "2022640356";
    private static final String GITHUB_URL   = "https://github.com/2022640356-Akmal/ElectricBillCalculate";
    // ======================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        TextView tvName   = findViewById(R.id.tvStudentName);
        TextView tvId     = findViewById(R.id.tvStudentId);
        TextView tvGithub = findViewById(R.id.tvGithubUrl);

        tvName.setText(STUDENT_NAME);
        tvId.setText(STUDENT_ID);

        // Make GitHub URL clickable
        SpannableString spann = new SpannableString("🔗 View Source on GitHub");
        ClickableSpan click   = new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_URL));
                startActivity(browserIntent);
            }
        };
        spann.setSpan(click, 0, spann.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        tvGithub.setText(spann);
        tvGithub.setMovementMethod(LinkMovementMethod.getInstance());
    }
}
