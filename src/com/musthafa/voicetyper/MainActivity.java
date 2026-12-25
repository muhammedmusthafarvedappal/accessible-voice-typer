package com.musthafa.voicetyper;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity implements RecognitionListener {

    private static final int REQ_LANG = 11;
    private static final int REQ_MIC = 12;
    private static final int REQ_PROJECTS = 13;
    private static final int REQ_DOC = 14;

    private EditText textBox;
    private Button speakBtn;
    private Button langButton;

    private SpeechRecognizer recognizer;
    private boolean listening = false;
    private boolean resultDelivered = false;
    private ToneGenerator tone;
    private byte[] pendingBytes;
    private String pendingMime;
    private String baseText = "";
    private TextToSpeech tts;
    private boolean ttsReady = false;

    private String currentProject = "";
    private SharedPreferences prefs;
    private String langTag = "en-IN";
    private String langName = "English";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("vt", MODE_PRIVATE);
        langTag = prefs.getString("tag", "en-IN");
        langName = prefs.getString("name", "English");
        currentProject = prefs.getString("project", "");

        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(24), dp(20), dp(32));
        scroll.addView(root);

        Button aboutButton = new Button(this);
        aboutButton.setText("About");
        aboutButton.setTextSize(16);
        aboutButton.setMinHeight(dp(48));
        aboutButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, AboutActivity.class));
            }
        });
        root.addView(aboutButton);

        langButton = new Button(this);
        langButton.setTextSize(18);
        langButton.setMinHeight(dp(56));
        langButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pickLanguage(); }
        });
        setLangLabel();
        root.addView(langButton);

        TextView title = new TextView(this);
        title.setText("Accessible Voice Typer");
        title.setTextSize(26);
        title.setPadding(0, dp(24), 0, 0);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Tap Speak and say what you want written.");
        subtitle.setTextSize(15);
        subtitle.setPadding(0, dp(2), 0, dp(12));
        root.addView(subtitle);

        textBox = new EditText(this);
        textBox.setHint("Your text");
        textBox.setTextSize(19);
        textBox.setGravity(Gravity.TOP | Gravity.START);
        textBox.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        textBox.setMinLines(7);
        textBox.setContentDescription("Your text");
        if (savedInstanceState != null) {
            textBox.setText(savedInstanceState.getString("text", ""));
        }
        LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        boxLp.bottomMargin = dp(12);
        root.addView(textBox, boxLp);

        speakBtn = new Button(this);
        speakBtn.setText("Speak");
        speakBtn.setTextSize(20);
        speakBtn.setMinHeight(dp(68));
        speakBtn.setContentDescription("Speak. Starts listening and types what you say.");
        speakBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (listening) stopListening(); else startListening();
            }
        });
        root.addView(speakBtn);

        Button saveBtn = new Button(this);
        saveBtn.setText("Save");
        saveBtn.setTextSize(18);
        saveBtn.setMinHeight(dp(56));
        saveBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { saveProject(); }
        });
        root.addView(saveBtn);

        Button docBtn = new Button(this);
        docBtn.setText("Export to device");
        docBtn.setTextSize(18);
        docBtn.setMinHeight(dp(56));
        docBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { exportDialog(); }
        });
        root.addView(docBtn);

        Button projBtn = new Button(this);
        projBtn.setText("Projects");
        projBtn.setTextSize(18);
        projBtn.setMinHeight(dp(56));
        projBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivityForResult(new Intent(MainActivity.this, ProjectsActivity.class), REQ_PROJECTS);
            }
        });
        root.addView(projBtn);

        Button copyBtn = new Button(this);
        copyBtn.setText("Copy");
        copyBtn.setTextSize(18);
        copyBtn.setMinHeight(dp(56));
        copyBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { copyText(); }
        });
        root.addView(copyBtn);

        Button shareBtn = new Button(this);
        shareBtn.setText("Share");
        shareBtn.setTextSize(18);
        shareBtn.setMinHeight(dp(56));
        shareBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { shareText(); }
        });
        root.addView(shareBtn);

        Button readBtn = new Button(this);
        readBtn.setText("Text to audio");
        readBtn.setTextSize(18);
        readBtn.setMinHeight(dp(56));
        readBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { speakText(); }
        });
        root.addView(readBtn);

        Button delBtn = new Button(this);
        delBtn.setText("Delete");
        delBtn.setTextSize(18);
        delBtn.setMinHeight(dp(56));
        delBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { deleteText(); }
        });
        root.addView(delBtn);

        setContentView(scroll);

        tts = new TextToSpeech(this, new TextToSpeech.OnInitListener() {
            public void onInit(int status) {
                ttsReady = status == TextToSpeech.SUCCESS;
            }
        });
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            say("Speech recognition is not available on this phone. Install or enable the Google app.");
            speakBtn.setEnabled(false);
        }
    }

    private void say(String m) {
        Toast.makeText(this, m, Toast.LENGTH_SHORT).show();
    }

    private void beep(int type) {
        try {
            if (tone == null) tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 80);
            tone.startTone(type, 120);
        } catch (Exception ignored) {
        }
    }

    private int dp(int v) {
        return Math.round(getResources().getDisplayMetrics().density * v);
    }

    private void setLangLabel() {
        if (langButton != null) langButton.setText("Language: " + langName);
    }

    private void pickLanguage() {
        Intent i = new Intent(this, LanguageActivity.class);
        i.putExtra("tag", langTag);
        startActivityForResult(i, REQ_LANG);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_DOC) {
            if (res == RESULT_OK && data != null && data.getData() != null) {
                try {
                    java.io.OutputStream out = getContentResolver().openOutputStream(data.getData());
                    out.write(pendingBytes == null ? new byte[0] : pendingBytes);
                    out.close();
                    pendingBytes = null;
                    say("Saved.");
                } catch (Exception e) {
                    say("Could not save the file.");
                }
            }
            return;
        }
        if (req == REQ_PROJECTS && res == RESULT_OK && data != null) {
            String name = data.getStringExtra("name");
            String body = data.getStringExtra("text");
            if (name != null) {
                currentProject = name;
                prefs.edit().putString("project", name).apply();
                textBox.setText(body == null ? "" : body);
                textBox.setSelection(textBox.getText().length());
                say("Opened " + name + ". Keep typing, then tap Save.");
            }
            return;
        }
        if (req == REQ_LANG && res == RESULT_OK && data != null) {
            String t = data.getStringExtra("tag");
            String n = data.getStringExtra("name");
            if (t != null) {
                langTag = t;
                langName = n == null ? t : n;
                setLangLabel();
                prefs.edit().putString("tag", langTag).putString("name", langName).apply();
                say("Language set to " + langName + ".");
                applyTtsLanguage();
            }
        }
    }

    private Locale currentLocale() {
        String[] parts = langTag.split("-");
        if (parts.length >= 2) return new Locale(parts[0], parts[1]);
        return new Locale(parts[0]);
    }

    private void applyTtsLanguage() {
        if (ttsReady) {
            try {
                tts.setLanguage(currentLocale());
            } catch (Exception ignored) {
            }
        }
    }

    private void startListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_MIC);
            return;
        }
        if (recognizer == null) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(this);
            recognizer.setRecognitionListener(this);
        }
        baseText = textBox.getText().toString();
        if (baseText.length() > 0 && !baseText.endsWith(" ") && !baseText.endsWith("\n")) baseText = baseText + " ";

        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, langTag);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, langTag);
        i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
        i.putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, getPackageName());

        listening = true;
        resultDelivered = false;
        speakBtn.setText("Stop");
        speakBtn.setContentDescription("Stop listening.");
        speakBtn.announceForAccessibility("Listening in " + langName + ". Tap Stop when you are done.");
        beep(ToneGenerator.TONE_PROP_ACK);
        try {
            recognizer.startListening(i);
        } catch (Exception e) {
            listening = false;
            speakBtn.setText("Speak");
            say("Could not start listening. Try again.");
        }
    }

    private void stopListening() {
        listening = false;
        resultDelivered = true;
        if (recognizer != null) {
            try {
                recognizer.cancel();
            } catch (Exception ignored) {
            }
            try {
                recognizer.destroy();
            } catch (Exception ignored) {
            }
            recognizer = null;
        }
        speakBtn.setText("Speak");
        speakBtn.setContentDescription("Speak. Starts listening and types what you say.");
        speakBtn.announceForAccessibility("Stopped.");
        beep(ToneGenerator.TONE_PROP_BEEP);
    }

    @Override
    public void onRequestPermissionsResult(int req, String[] perms, int[] res) {
        if (req == REQ_MIC) {
            if (res.length > 0 && res[0] == PackageManager.PERMISSION_GRANTED) {
                startListening();
            } else {
                say("Microphone permission is needed to type by voice.");
                Toast.makeText(this, "Microphone permission is needed to type by voice.", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public void onReadyForSpeech(Bundle params) {
    }

    @Override
    public void onBeginningOfSpeech() {
    }

    @Override
    public void onRmsChanged(float rmsdB) {
    }

    @Override
    public void onBufferReceived(byte[] buffer) {
    }

    @Override
    public void onEndOfSpeech() {
    }

    @Override
    public void onError(int error) {
        resultDelivered = true;
        listening = false;
        speakBtn.setText("Speak");
        speakBtn.setContentDescription("Speak. Starts listening and types what you say.");
        String m;
        switch (error) {
            case SpeechRecognizer.ERROR_NO_MATCH: m = "I did not catch that. Tap Speak and try again."; break;
            case SpeechRecognizer.ERROR_SPEECH_TIMEOUT: m = "I did not hear anything."; break;
            case SpeechRecognizer.ERROR_NETWORK:
            case SpeechRecognizer.ERROR_NETWORK_TIMEOUT: m = "The speech service needs internet right now."; break;
            case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS: m = "Microphone permission is needed."; break;
            case SpeechRecognizer.ERROR_RECOGNIZER_BUSY: m = "The speech service is busy. Try again in a moment."; break;
            case SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED:
            case SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE: m = "This phone cannot recognise " + langName + " yet. Pick another language, or add it in the Google app."; break;
            default: m = "Speech recognition stopped. Try again.";
        }
        say(m);
    }

    @Override
    public void onResults(Bundle results) {
        if (resultDelivered) return;
        resultDelivered = true;
        ArrayList<String> list = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        String best = (list != null && !list.isEmpty()) ? list.get(0) : "";
        listening = false;
        speakBtn.setText("Speak");
        speakBtn.setContentDescription("Speak. Starts listening and types what you say.");
        if (best.length() > 0) {
            textBox.setText(baseText + best);
            textBox.setSelection(textBox.getText().length());
            speakBtn.announceForAccessibility("Added.");
        } else {
            say("I did not catch that. Tap Speak and try again.");
        }
    }

    @Override
    public void onPartialResults(Bundle partial) {
        ArrayList<String> list = partial.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        if (list != null && !list.isEmpty()) {
            String part = list.get(0);
            if (part.length() > 0) {
                textBox.setText(baseText + part);
                textBox.setSelection(textBox.getText().length());
            }
        }
    }

    @Override
    public void onEvent(int type, Bundle params) {
    }

    private void saveProject() {
        final String body = textBox.getText().toString();
        if (body.trim().length() == 0) {
            say("There is nothing to save yet.");
            return;
        }
        final EditText nameBox = new EditText(this);
        nameBox.setHint("Name for this text");
        nameBox.setTextSize(18);
        nameBox.setSingleLine(true);
        nameBox.setContentDescription("Name for this text");
        if (currentProject.length() > 0) nameBox.setText(currentProject);
        nameBox.setSelection(nameBox.getText().length());

        AlertDialog.Builder b = new AlertDialog.Builder(this);
        b.setTitle("Save as");
        b.setView(nameBox);
        b.setPositiveButton("Save", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface d, int w) {
                String name = nameBox.getText().toString().trim();
                if (name.length() == 0) name = defaultName();
                ProjectStore.save(MainActivity.this, name, body);
                currentProject = name;
                prefs.edit().putString("project", name).apply();
                say("Saved as " + name + ".");
                Toast.makeText(MainActivity.this, "Saved as " + name, Toast.LENGTH_SHORT).show();
            }
        });
        b.setNegativeButton("Cancel", null);
        b.show();
    }

    private void exportDialog() {
        final String body = textBox.getText().toString();
        if (body.trim().length() == 0) {
            say("There is nothing to export yet.");
            return;
        }
        final String[] items = new String[]{"Text file", "PDF", "EPUB book", "PNG image"};
        new AlertDialog.Builder(this)
                .setTitle("Export to device")
                .setItems(items, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int which) {
                        askNameAndExport(which, body);
                    }
                })
                .show();
    }

    private String defaultName() {
        if (currentProject.length() > 0 && !currentProject.equalsIgnoreCase("Untitled")) return currentProject;
        java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("d MMM HH.mm");
        return "note " + f.format(new java.util.Date());
    }

    private void askNameAndExport(final int which, final String body) {
        final EditText nameBox = new EditText(this);
        nameBox.setHint("File name");
        nameBox.setTextSize(18);
        nameBox.setSingleLine(true);
        nameBox.setContentDescription("File name");
        nameBox.setText(defaultName());
        nameBox.setSelection(nameBox.getText().length());
        new AlertDialog.Builder(this)
                .setTitle("File name")
                .setView(nameBox)
                .setPositiveButton("Save", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        String n = nameBox.getText().toString().trim();
                        if (n.length() == 0) n = "voice-typer";
                        doExport(which, Exporter.safeName(n), body);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void doExport(int which, String base, String body) {
        try {
            if (which == 0) {
                deliver(base + ".txt", "text/plain", body.getBytes("UTF-8"));
            } else if (which == 1) {
                deliver(base + ".pdf", "application/pdf", Exporter.pdf(body));
            } else if (which == 2) {
                deliver(base + ".epub", "application/epub+zip", Exporter.epub(base, body));
            } else {
                deliver(base + ".png", "image/png", Exporter.png(body));
            }
        } catch (Exception e) {
            say("Could not make the file.");
        }
    }

    private void deliver(String displayName, String mime, byte[] data) {
        if (Exporter.canWriteDirectly()) {
            Exporter.write(this, displayName, mime, data, new Exporter.Done() {
                public void onDone(boolean ok, String message) {
                    say(message);
                }
            });
            return;
        }
        pendingBytes = data;
        pendingMime = mime;
        Intent create = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        create.addCategory(Intent.CATEGORY_OPENABLE);
        create.setType(mime);
        create.putExtra(Intent.EXTRA_TITLE, displayName);
        startActivityForResult(create, REQ_DOC);
        say("Choose where to save " + displayName + ".");
    }

    private void copyText() {
        String t = textBox.getText().toString();
        if (t.length() == 0) {
            say("There is nothing to copy yet.");
            return;
        }
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("Voice Typer", t));
        say("Copied.");
        Toast.makeText(this, "Copied", Toast.LENGTH_SHORT).show();
    }

    private void shareText() {
        String t = textBox.getText().toString();
        if (t.length() == 0) {
            say("There is nothing to share yet.");
            return;
        }
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, t);
        startActivity(Intent.createChooser(i, "Share the text"));
    }

    private void speakText() {
        String t = textBox.getText().toString();
        if (t.length() == 0) {
            say("There is nothing to read out yet.");
            return;
        }
        if (!ttsReady) {
            say("The phone's speech engine is still starting. Try again in a moment.");
            return;
        }
        if (tts.isSpeaking()) {
            tts.stop();
            say("Stopped.");
            return;
        }
        applyTtsLanguage();
        tts.speak(t, TextToSpeech.QUEUE_FLUSH, null, "voicetyper");
        say("Reading the text.");
    }

    private void deleteText() {
        if (textBox.getText().length() == 0) {
            say("The box is already empty.");
            return;
        }
        textBox.setText("");
        say("Deleted.");
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("text", textBox.getText().toString());
    }

    @Override
    public void onBackPressed() {
        textBox.setText("");
        super.onBackPressed();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (listening) stopListening();
    }

    @Override
    protected void onDestroy() {
        if (recognizer != null) {
            try {
                recognizer.destroy();
            } catch (Exception ignored) {
            }
            recognizer = null;
        }
        if (tts != null) {
            try {
                tts.stop();
                tts.shutdown();
            } catch (Exception ignored) {
            }
        }
        if (tone != null) {
            try {
                tone.release();
            } catch (Exception ignored) {
            }
            tone = null;
        }
        super.onDestroy();
    }
}
