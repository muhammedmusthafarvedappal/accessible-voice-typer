package com.musthafa.voicetyper;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class AboutActivity extends Activity {

    private static final int INK = 0xFF16213E;
    private static final int MUTED = 0xFF5A6270;
    private static final int PRIMARY = 0xFF2D6CDF;
    private static final int BG = 0xFFF2F5FB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(20), dp(18), dp(24));
        scroll.addView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(this);
        title.setText("Accessible Voice Typer");
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(INK);
        root.addView(title);

        TextView body = new TextView(this);
        body.setTextSize(17);
        body.setTextColor(MUTED);
        body.setLineSpacing(dp(3), 1f);
        body.setPadding(0, dp(10), 0, dp(18));
        body.setText("A simple app to type with your voice. Choose a language, tap Speak and say what you want written. The words appear in the box, and you can copy, share, read them out with the phone's own speech engine, or delete them.\n\nSpeech is recognised by the Google speech service on your phone. The text stays on the phone. No ads, no tracking, no data collection.");
        root.addView(body);

        Button gh = linkButton("GitHub: github.com/muhammedmusthafarvedappal");
        gh.setContentDescription("Open the GitHub page");
        gh.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                open("https://github.com/muhammedmusthafarvedappal");
            }
        });
        root.addView(gh, lp());

        Button mail = linkButton("Email: muhammedmuthu888@gmail.com");
        mail.setContentDescription("Send an email to the developer");
        mail.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    Intent i = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:muhammedmuthu888@gmail.com"));
                    startActivity(i);
                } catch (Exception e) {
                    Toast.makeText(AboutActivity.this, "muhammedmuthu888@gmail.com", Toast.LENGTH_LONG).show();
                }
            }
        });
        root.addView(mail, lp());

        TextView version = new TextView(this);
        version.setText("Version 0.0");
        version.setTextSize(14);
        version.setTextColor(MUTED);
        version.setPadding(dp(4), dp(16), 0, 0);
        root.addView(version);

        setContentView(scroll);
    }

    private LinearLayout.LayoutParams lp() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.bottomMargin = dp(10);
        return p;
    }

    private int dp(int v) {
        return Math.round(getResources().getDisplayMetrics().density * v);
    }

    private Button linkButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(16);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(PRIMARY);
        g.setCornerRadius(dp(18));
        b.setBackground(g);
        b.setMinHeight(dp(56));
        return b;
    }

    private void open(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(this, url, Toast.LENGTH_LONG).show();
        }
    }
}
