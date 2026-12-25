package com.musthafa.voicetyper;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

public class LanguageActivity extends Activity {

    private static final int REQ_VOICE = 21;

    private static final int INK = 0xFF16213E;
    private static final int MUTED = 0xFF5A6270;
    private static final int PRIMARY = 0xFF2D6CDF;
    private static final int SURFACE = 0xFFFFFFFF;
    private static final int BG = 0xFFF2F5FB;

    private EditText search;
    private TextView status;
    private ListView list;
    private ArrayAdapter<String> adapter;
    private final List<Integer> shown = new ArrayList<Integer>();
    private String currentTag = "en-IN";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        currentTag = getIntent().getStringExtra("tag");
        if (currentTag == null) currentTag = "en-IN";

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(16), dp(18), dp(16), dp(8));

        TextView title = new TextView(this);
        title.setText("Choose a language");
        title.setTextSize(24);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(INK);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Type the name of the language to find it.");
        sub.setTextSize(14);
        sub.setTextColor(MUTED);
        sub.setPadding(0, dp(2), 0, dp(12));
        root.addView(sub);

        search = new EditText(this);
        search.setHint("Search languages");
        search.setTextSize(18);
        search.setSingleLine(true);
        search.setContentDescription("Search languages");
        search.setTextColor(INK);
        search.setHintTextColor(0xFF9AA2B1);
        search.setBackground(rounded(SURFACE, 16));
        search.setPadding(dp(14), dp(10), dp(14), dp(10));
        root.addView(search, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        status = new TextView(this);
        status.setTextSize(14);
        status.setTextColor(MUTED);
        status.setPadding(dp(4), 0, dp(4), dp(8));
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        root.addView(status);

        list = new ListView(this);
        list.setBackground(rounded(SURFACE, 16));
        list.setDividerHeight(1);
        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView v = (TextView) super.getView(position, convertView, parent);
                v.setTextSize(17);
                v.setTextColor(INK);
                v.setPadding(dp(16), dp(16), dp(16), dp(16));
                v.setMinHeight(dp(56));
                return v;
            }
        };
        list.setAdapter(adapter);
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position < 0 || position >= shown.size()) return;
                int idx = shown.get(position);
                Intent out = new Intent();
                out.putExtra("tag", Langs.L[idx][2]);
                out.putExtra("name", Langs.label(idx));
                setResult(RESULT_OK, out);
                finish();
            }
        });
        root.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(root);
        filter("");
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            public void afterTextChanged(Editable s) {
                filter(s.toString());
            }
        });
    }

    private int dp(int v) {
        return Math.round(getResources().getDisplayMetrics().density * v);
    }

    private GradientDrawable rounded(int colour, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(colour);
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    private void filter(String q) {
        String nq = Langs.normalise(q);
        shown.clear();
        adapter.clear();
        for (int i = 0; i < Langs.L.length; i++) {
            if (nq.length() == 0
                    || Langs.normalise(Langs.L[i][0]).contains(nq)
                    || Langs.normalise(Langs.L[i][1]).contains(nq)
                    || Langs.normalise(Langs.L[i][2]).contains(nq)) {
                shown.add(i);
                adapter.add(Langs.label(i));
            }
        }
        adapter.notifyDataSetChanged();
        if (nq.length() == 0) {
            status.setText(Langs.L.length + " languages.");
        } else {
            status.setText(shown.size() + " matching languages.");
        }
    }

    private void voiceSearch() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, currentTag);
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Say the name of the language");
        i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3);
        try {
            startActivityForResult(i, REQ_VOICE);
        } catch (Exception e) {
            status.setText("Voice search is not available on this phone.");
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_VOICE && res == RESULT_OK && data != null) {
            ArrayList<String> heard = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            int match = -1;
            if (heard != null) {
                int bestLen = 0;
                for (int h = 0; h < heard.size() && match < 0; h++) {
                    String nq = Langs.normalise(heard.get(h));
                    if (nq.length() < 3) continue;
                    for (int i = 0; i < Langs.L.length; i++) {
                        for (int k = 0; k < 3; k++) {
                            String n = Langs.normalise(Langs.L[i][k]);
                            if (n.length() < 4) continue;
                            boolean hit = nq.equals(n) || nq.contains(n) || n.contains(nq);
                            if (hit && (nq.equals(n) || n.length() > bestLen)) {
                                match = i;
                                bestLen = n.length();
                            }
                        }
                    }
                }
            }
            if (match >= 0) {
                Intent out = new Intent();
                out.putExtra("tag", Langs.L[match][2]);
                out.putExtra("name", Langs.label(match));
                setResult(RESULT_OK, out);
                finish();
            } else {
                status.setText("I did not catch a language name. Try the search box.");
                Toast.makeText(this, "I did not catch a language name", Toast.LENGTH_LONG).show();
            }
        }
    }
}
