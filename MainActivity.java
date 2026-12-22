package com.example.robloxlauncher;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String GAME_URL = "https://www.roblox.com/games/127888232241302/Anime-Pixel-Legends";
    private static final String LOGIN_URL = "https://www.roblox.com/login";
    private static final String PREFS = "roblox_login";

    private EditText usernameInput;
    private EditText passwordInput;
    private CheckBox rememberCheck;
    private WebView webView;
    private LinearLayout loginLayout;
    private boolean autoLoginTried = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT));

        // --- LAYAR LOGIN ---
        loginLayout = new LinearLayout(this);
        loginLayout.setOrientation(LinearLayout.VERTICAL);
        loginLayout.setPadding(60, 120, 60, 60);

        TextView title = new TextView(this);
        title.setText("Anime Pixel Legends\nAuto Login");
        title.setTextSize(24);
        title.setPadding(0, 0, 0, 40);
        loginLayout.addView(title);

        TextView userLabel = new TextView(this);
        userLabel.setText("Username");
        loginLayout.addView(userLabel);

        usernameInput = new EditText(this);
        usernameInput.setHint("Username Roblox");
        loginLayout.addView(usernameInput);

        TextView passLabel = new TextView(this);
        passLabel.setText("Password");
        passLabel.setPadding(0, 30, 0, 0);
        loginLayout.addView(passLabel);

        passwordInput = new EditText(this);
        passwordInput.setHint("Password Roblox");
        passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        loginLayout.addView(passwordInput);

        rememberCheck = new CheckBox(this);
        rememberCheck.setText("Ingat saya - auto login");
        rememberCheck.setChecked(true);
        rememberCheck.setPadding(0, 20, 0, 20);
        loginLayout.addView(rememberCheck);

        Button loginBtn = new Button(this);
        loginBtn.setText("LOGIN & MAIN GAME");
        loginLayout.addView(loginBtn);

        TextView note = new TextView(this);
        note.setText("Login pertama isi username + password.\nBuka kedua langsung auto login.");
        note.setPadding(0, 30, 0, 0);
        loginLayout.addView(note);

        // --- WEBVIEW ---
        webView = new WebView(this);
        webView.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT));
        webView.setVisibility(View.GONE);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                // Kalo masih di halaman login, auto isi username + password
                if (url.contains("roblox.com/login") && !autoLoginTried) {
                    autoLoginTried = true;
                    SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
                    String u = prefs.getString("username", "");
                    String p = prefs.getString("password", "");
                    if (!u.isEmpty() && !p.isEmpty()) {
                        String js = "javascript:(function(){"
                            + "var u=document.querySelector('input[name=\"username\"]')||document.getElementById('login-username');"
                            + "var pw=document.querySelector('input[name=\"password\"]')||document.getElementById('login-password');"
                            + "if(u&&pw){u.focus();document.execCommand('selectAll',false,null);document.execCommand('insertText',false,'" + u + "');"
                            + "pw.focus();document.execCommand('selectAll',false,null);document.execCommand('insertText',false,'" + p + "');"
                            + "u.dispatchEvent(new Event('input',{bubbles:true}));pw.dispatchEvent(new Event('input',{bubbles:true}));"
                            + "u.dispatchEvent(new Event('change',{bubbles:true}));pw.dispatchEvent(new Event('change',{bubbles:true}));"
                            + "var b=document.querySelector('button[type=\"submit\"]');if(b){b.click();}}"
                            + "})()";
                        view.evaluateJavascript(js, null);
                    }
                }
                // Kalo udah login dan masih di halaman login, lempar ke game
                if (url.equals("https://www.roblox.com/") || url.equals("https://www.roblox.com/home")) {
                    view.loadUrl(GAME_URL);
                }
            }
        });

        root.addView(loginLayout);
        root.addView(webView);
        setContentView(root);

        // Cek ada login tersimpan gak?
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        String savedUser = prefs.getString("username", "");
        String savedPass = prefs.getString("password", "");
        if (!savedUser.isEmpty() && !savedPass.isEmpty()) {
            usernameInput.setText(savedUser);
            passwordInput.setText(savedPass);
            // AUTO LOGIN langsung, tanpa pencet tombol
            startLogin(savedUser, savedPass);
        }

        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String u = usernameInput.getText().toString().trim();
                String p = passwordInput.getText().toString().trim();
                if (u.isEmpty() || p.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Isi username + password dulu", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (rememberCheck.isChecked()) {
                    getSharedPreferences(PREFS, MODE_PRIVATE).