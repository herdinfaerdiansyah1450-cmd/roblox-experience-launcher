package com.example.robloxlauncher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String GAME_URL =
            "https://www.roblox.com/games/127888232241302/Anime-Pixel-Legends";

    private EditText accountReminder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(24);
        content.setPadding(padding, padding, padding, padding);
        content.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(
                    padding,
                    padding + insets.getSystemWindowInsetTop(),
                    padding,
                    padding + insets.getSystemWindowInsetBottom());
            return insets;
        });

        TextView title = new TextView(this);
        title.setText(R.string.title);
        title.setTextSize(24);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        content.addView(title, matchWrap());

        TextView description = new TextView(this);
        description.setText(R.string.description);
        description.setTextSize(16);
        description.setPadding(0, dp(12), 0, dp(20));
        content.addView(description, matchWrap());

        TextView reminderLabel = new TextView(this);
        reminderLabel.setText(R.string.reminder_label);
        reminderLabel.setTextSize(16);
        content.addView(reminderLabel, matchWrap());

        accountReminder = new EditText(this);
        accountReminder.setSingleLine(true);
        accountReminder.setHint(R.string.reminder_hint);
        accountReminder.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        content.addView(accountReminder, matchWrap());

        TextView privacyNote = new TextView(this);
        privacyNote.setText(R.string.privacy_note);
        privacyNote.setTextSize(14);
        privacyNote.setPadding(0, dp(4), 0, dp(20));
        content.addView(privacyNote, matchWrap());

        Button launchButton = new Button(this);
        launchButton.setText(R.string.launch_button);
        launchButton.setOnClickListener(view -> confirmAndLaunch());
        content.addView(launchButton, matchWrap());

        setContentView(content);
    }

    private void confirmAndLaunch() {
        String reminder = accountReminder.getText().toString().trim();
        String message = getString(R.string.launch_confirmation,
                reminder.isEmpty() ? getString(R.string.no_reminder) : reminder);

        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmation_title)
                .setMessage(message)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.continue_button, (dialog, which) -> openGame())
                .show();
    }

    private void openGame() {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(GAME_URL));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, R.string.no_browser, Toast.LENGTH_LONG).show();
        }
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
