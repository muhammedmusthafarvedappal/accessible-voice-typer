package com.musthafa.voicetyper;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ProjectsActivity extends Activity {

    private static final int INK = 0xFF16213E;
    private static final int MUTED = 0xFF5A6270;
    private static final int SURFACE = 0xFFFFFFFF;
    private static final int BG = 0xFFF2F5FB;

    private ListView list;
    private TextView status;
    private ArrayAdapter<String> adapter;
    private List<ProjectStore.P> items = new ArrayList<ProjectStore.P>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(16), dp(18), dp(16), dp(8));

        TextView title = new TextView(this);
        title.setText("Saved projects");
        title.setTextSize(24);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(INK);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Tap one to open it and keep typing. Long press to delete it.");
        sub.setTextSize(14);
        sub.setTextColor(MUTED);
        sub.setPadding(0, dp(2), 0, dp(12));
        root.addView(sub);

        status = new TextView(this);
        status.setTextSize(14);
        status.setTextColor(MUTED);
        status.setPadding(dp(4), 0, dp(4), dp(8));
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        root.addView(status);

        list = new ListView(this);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(SURFACE);
        g.setCornerRadius(dp(16));
        list.setBackground(g);
        list.setDividerHeight(1);

        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView v = (TextView) super.getView(position, convertView, parent);
                v.setTextSize(17);
                v.setTextColor(INK);
                v.setPadding(dp(16), dp(14), dp(16), dp(14));
                v.setMinHeight(dp(56));
                return v;
            }
        };
        list.setAdapter(adapter);

        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position < 0 || position >= items.size()) return;
                ProjectStore.P p = items.get(position);
                Intent out = new Intent();
                out.putExtra("name", p.name);
                out.putExtra("text", p.text);
                setResult(RESULT_OK, out);
                finish();
            }
        });

        list.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                if (position < 0 || position >= items.size()) return true;
                confirmDelete(items.get(position).name);
                return true;
            }
        });

        root.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
        refresh();
    }

    private int dp(int v) {
        return Math.round(getResources().getDisplayMetrics().density * v);
    }

    private void refresh() {
        items = ProjectStore.all(this);
        adapter.clear();
        SimpleDateFormat f = new SimpleDateFormat("d MMM, h:mm a");
        for (ProjectStore.P p : items) {
            String when = p.updated > 0 ? f.format(new Date(p.updated)) : "";
            adapter.add(p.name + ", " + when);
        }
        adapter.notifyDataSetChanged();
        if (items.isEmpty()) {
            status.setText("Nothing saved yet. Go back, write something and tap Save.");
        } else {
            status.setText(items.size() + " saved.");
        }
    }

    private void confirmDelete(final String name) {
        AlertDialog.Builder b = new AlertDialog.Builder(this);
        b.setTitle("Delete");
        b.setMessage("Delete " + name + "? This cannot be undone.");
        b.setPositiveButton("Delete", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface d, int w) {
                ProjectStore.remove(ProjectsActivity.this, name);
                refresh();
                status.setText("Deleted " + name + ".");
                Toast.makeText(ProjectsActivity.this, "Deleted", Toast.LENGTH_SHORT).show();
            }
        });
        b.setNegativeButton("Keep", null);
        b.show();
    }
}
