package com.example.individualass;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    private Button btnAboutBack;
    private RadioGroup rgThemeSelector;
    private RadioButton rbBlue, rbGreen, rbPurple, rbDark;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // Link your layout UI pieces
        btnAboutBack = findViewById(R.id.btn_about_back);
        TextView tvGithubLink = findViewById(R.id.tv_github_link);
        rgThemeSelector = findViewById(R.id.rg_theme_selector);
        rbBlue = findViewById(R.id.rb_theme_blue);
        rbGreen = findViewById(R.id.rb_theme_green);
        rbPurple = findViewById(R.id.rb_theme_purple);
        rbDark = findViewById(R.id.rb_theme_dark);

        // Pre-select the active saved theme radio button item component state check
        String activeTheme = ThemeHelper.getSavedTheme(this);
        if (activeTheme.equals(ThemeHelper.THEME_GREEN)) rbGreen.setChecked(true);
        else if (activeTheme.equals(ThemeHelper.THEME_PURPLE)) rbPurple.setChecked(true);
        else if (activeTheme.equals(ThemeHelper.THEME_DARK)) rbDark.setChecked(true);
        else rbBlue.setChecked(true);

        // Apply theme color settings immediately to the Back Button element view rendering instance
        updateActivityThemeStyling();

        // Radio group interaction change listener block configuration pipeline
        rgThemeSelector.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_theme_green) {
                ThemeHelper.saveTheme(this, ThemeHelper.THEME_GREEN);
            } else if (checkedId == R.id.rb_theme_purple) {
                ThemeHelper.saveTheme(this, ThemeHelper.THEME_PURPLE);
            } else if (checkedId == R.id.rb_theme_dark) {
                ThemeHelper.saveTheme(this, ThemeHelper.THEME_DARK);
            } else {
                ThemeHelper.saveTheme(this, ThemeHelper.THEME_BLUE);
            }
            // Repaint the background color profile metrics live instantly!
            updateActivityThemeStyling();
        });

        // Click Listener: Launches the URL link inside the phone's web browser app
        tvGithubLink.setOnClickListener(v -> {
            String url = tvGithubLink.getText().toString().trim();
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(browserIntent);
        });

        // Close view back action
        btnAboutBack.setOnClickListener(v -> finish());
    }

    private void updateActivityThemeStyling() {
        // Redraws the primary colors of our buttons instantly inside this layout view profile container
        ThemeHelper.applyThemeToButton(this, btnAboutBack, false);
    }
}