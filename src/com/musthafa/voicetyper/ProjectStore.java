package com.musthafa.voicetyper;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Saved pieces of text ("projects"), kept on the phone. */
public class ProjectStore {

    public static class P {
        public String name = "";
        public String text = "";
        public long updated = 0;
    }

    private static File file(Context c) {
        return new File(c.getFilesDir(), "projects.json");
    }

    public static List<P> all(Context c) {
        List<P> out = new ArrayList<P>();
        File f = file(c);
        if (!f.exists()) return out;
        StringBuilder b = new StringBuilder();
        try {
            FileInputStream in = new FileInputStream(f);
            BufferedReader r = new BufferedReader(new InputStreamReader(in, "UTF-8"));
            String line;
            while ((line = r.readLine()) != null) b.append(line);
            r.close();
            JSONArray a = new JSONArray(b.toString());
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                P p = new P();
                p.name = o.optString("name", "");
                p.text = o.optString("text", "");
                p.updated = o.optLong("updated", 0);
                if (p.name.length() > 0) out.add(p);
            }
        } catch (Exception ignored) {
        }
        Collections.sort(out, new Comparator<P>() {
            public int compare(P a, P b) {
                return Long.compare(b.updated, a.updated);
            }
        });
        return out;
    }

    public static void save(Context c, String name, String text) {
        List<P> list = all(c);
        boolean found = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).name.equalsIgnoreCase(name)) {
                list.get(i).text = text;
                list.get(i).updated = System.currentTimeMillis();
                found = true;
                break;
            }
        }
        if (!found) {
            P p = new P();
            p.name = name;
            p.text = text;
            p.updated = System.currentTimeMillis();
            list.add(p);
        }
        write(c, list);
    }

    public static void remove(Context c, String name) {
        List<P> list = all(c);
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i).name.equalsIgnoreCase(name)) list.remove(i);
        }
        write(c, list);
    }

    public static P get(Context c, String name) {
        for (P p : all(c)) {
            if (p.name.equalsIgnoreCase(name)) return p;
        }
        return null;
    }

    private static void write(Context c, List<P> list) {
        try {
            JSONArray a = new JSONArray();
            for (P p : list) {
                JSONObject o = new JSONObject();
                o.put("name", p.name);
                o.put("text", p.text);
                o.put("updated", p.updated);
                a.put(o);
            }
            FileOutputStream out = new FileOutputStream(file(c));
            out.write(a.toString().getBytes("UTF-8"));
            out.close();
        } catch (Exception ignored) {
        }
    }
}
