package in.freelivetv.app;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.MediaController;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;
import android.media.audiofx.BassBoost;
import android.media.audiofx.Equalizer;
import android.media.audiofx.LoudnessEnhancer;
import android.os.Handler;
import android.os.Looper;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Free Live TV — plays publicly available free-to-air streams listed by the
 * iptv-org project. The app does not host or re-stream any video; playback is
 * directly from each broadcaster's server.
 */
public class MainActivity extends Activity {
    static final int BG = Color.parseColor("#0B0E17");
    static final int CARD = Color.parseColor("#151A2A");
    static final int BORDER = Color.parseColor("#242C47");
    static final int TEXT = Color.parseColor("#F4F6FB");
    static final int MUTED = Color.parseColor("#9AA4BD");
    static final int RED = Color.parseColor("#E50914");
    static final int GOLD = Color.parseColor("#FFB020");

    static class Channel {
        String name, logo, cat, url, q;
    }

    final String[][] SOURCES = {
            {"India", "countries/in"}, {"Hindi", "languages/hin"},
            {"Pakistan", "countries/pk"}, {"Bangladesh", "countries/bd"},
            {"Nepal", "countries/np"}, {"Sri Lanka", "countries/lk"},
            {"UAE", "countries/ae"}, {"UK", "countries/gb"}, {"USA", "countries/us"},
            {"World News", "categories/news"}, {"World Movies", "categories/movies"},
            {"World Music", "categories/music"}, {"World Sports", "categories/sports"},
            {"World Kids", "categories/kids"}, {"All World", "index"}
    };

    final List<Channel> all = new ArrayList<>();
    final List<Channel> view = new ArrayList<>();
    final Set<String> favs = new HashSet<>();
    final Map<String, Bitmap> logoCache = new HashMap<>();
    final ExecutorService pool = Executors.newFixedThreadPool(4);
    String cat = "All";
    boolean favOnly = false, fullscreen = false, hdOnly = false, sortAz = false;
    int audioPreset = 0, sleepIdx = 0, brightIdx = 0;
    Equalizer eq; BassBoost bassBoost; LoudnessEnhancer loudness;
    final Handler handler = new Handler(Looper.getMainLooper());
    Runnable sleepRunnable;
    final String[] AUDIO_NAMES = {"Normal", "Voice Clear", "Bass Boost", "Extra Loud", "Night"};
    Channel current;
    SharedPreferences prefs;

    VideoView video;
    TextView nowName, nowMeta, status, countTv;
    Button favBtn, favToggleBtn;
    EditText search;
    LinearLayout chipsRow, body;
    ListView list;
    ProgressBar spinnerBar;
    ChannelAdapter adapter;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    GradientDrawable bg(int color, int radius, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color); g.setCornerRadius(dp(radius));
        if (stroke != 0) g.setStroke(dp(1), stroke);
        return g;
    }

    TextView tv(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(t.getTypeface(), android.graphics.Typeface.BOLD);
        return t;
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("fltv", MODE_PRIVATE);
        favs.addAll(prefs.getStringSet("favs", new HashSet<>()));
        buildUi();
        load(SOURCES[0][1]);
    }

    void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        // Header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(14), dp(10), dp(14), dp(6));
        TextView mark = tv("▶", 16, Color.WHITE, true);
        mark.setGravity(Gravity.CENTER);
        mark.setBackground(bg(RED, 10, 0));
        header.addView(mark, new LinearLayout.LayoutParams(dp(38), dp(38)));
        TextView title = tv("  Free Live TV", 21, TEXT, true);
        header.addView(title);
        TextView live = tv("  ● LIVE", 12, Color.parseColor("#FF6B73"), true);
        header.addView(live);
        root.addView(header);

        // Player
        FrameLayout playerBox = new FrameLayout(this);
        playerBox.setBackgroundColor(Color.BLACK);
        video = new VideoView(this);
        playerBox.addView(video, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        spinnerBar = new ProgressBar(this);
        FrameLayout.LayoutParams sp = new FrameLayout.LayoutParams(dp(48), dp(48), Gravity.CENTER);
        playerBox.addView(spinnerBar, sp);
        spinnerBar.setVisibility(View.GONE);
        int w = getResources().getDisplayMetrics().widthPixels;
        root.addView(playerBox, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, w * 9 / 16));
        MediaController mc = new MediaController(this);
        mc.setAnchorView(video);
        video.setMediaController(mc);
        video.setOnPreparedListener(mp -> {
            spinnerBar.setVisibility(View.GONE); status.setText(""); video.start(); applyAudio();
            mp.setOnVideoSizeChangedListener((m, w2, h2) -> {
                if (current != null && w2 > 0)
                    nowMeta.setText(current.cat + " · " + w2 + "x" + h2 + " · Live");
            });
        });
        video.setOnErrorListener((mp, what, extra) -> {
            spinnerBar.setVisibility(View.GONE);
            status.setText("This stream is offline or blocked. Try another channel.");
            return true;
        });

        // Now playing bar
        LinearLayout now = new LinearLayout(this);
        now.setOrientation(LinearLayout.HORIZONTAL);
        now.setGravity(Gravity.CENTER_VERTICAL);
        now.setBackgroundColor(CARD);
        now.setPadding(dp(14), dp(8), dp(10), dp(8));
        LinearLayout nowTexts = new LinearLayout(this);
        nowTexts.setOrientation(LinearLayout.VERTICAL);
        nowName = tv("Pick a channel below 👇", 16, TEXT, true);
        nowMeta = tv("Free-to-air live streams · No sign-up", 12, MUTED, false);
        nowTexts.addView(nowName); nowTexts.addView(nowMeta);
        now.addView(nowTexts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        favBtn = smallBtn("★");
        favBtn.setOnClickListener(v -> toggleFav(current));
        now.addView(favBtn);
        Button fs = smallBtn("⛶");
        fs.setOnClickListener(v -> toggleFullscreen());
        now.addView(fs);
        root.addView(now);
        status = tv("", 12, Color.parseColor("#FF8A90"), false);
        status.setPadding(dp(14), dp(2), dp(14), dp(2));
        root.addView(status);

        // Playback controls: prev/next, audio enhancer, sleep, brightness
        LinearLayout ctl = new LinearLayout(this);
        ctl.setOrientation(LinearLayout.HORIZONTAL);
        ctl.setPadding(dp(12), dp(4), dp(12), dp(4));
        Button prev = smallBtn("⏮");
        prev.setOnClickListener(v -> stepChannel(-1));
        ctl.addView(prev);
        Button next = smallBtn("⏭");
        next.setOnClickListener(v -> stepChannel(1));
        ctl.addView(next);
        Button audioBtn = smallBtn("🎚 Audio: Normal");
        audioBtn.setOnClickListener(v -> {
            audioPreset = (audioPreset + 1) % AUDIO_NAMES.length;
            audioBtn.setText("🎚 Audio: " + AUDIO_NAMES[audioPreset]);
            applyAudio();
        });
        ctl.addView(audioBtn);
        Button sleepBtn = smallBtn("😴 Sleep");
        int[] sleepMins = {0, 15, 30, 60, 120};
        sleepBtn.setOnClickListener(v -> {
            sleepIdx = (sleepIdx + 1) % sleepMins.length;
            int m = sleepMins[sleepIdx];
            sleepBtn.setText(m == 0 ? "😴 Sleep" : "😴 " + m + "m");
            if (sleepRunnable != null) handler.removeCallbacks(sleepRunnable);
            if (m > 0) {
                sleepRunnable = () -> { video.pause(); Toast.makeText(this, "Sleep timer: paused. Good night 🌙", Toast.LENGTH_LONG).show(); };
                handler.postDelayed(sleepRunnable, m * 60000L);
                Toast.makeText(this, "Sleep in " + m + " minutes", Toast.LENGTH_SHORT).show();
            }
        });
        ctl.addView(sleepBtn);
        Button brightBtn = smallBtn("☀");
        float[] brights = {-1f, 0.35f, 0.65f, 1f};
        brightBtn.setOnClickListener(v -> {
            brightIdx = (brightIdx + 1) % brights.length;
            android.view.WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.screenBrightness = brights[brightIdx];
            getWindow().setAttributes(lp);
            Toast.makeText(this, brightIdx == 0 ? "Brightness: Auto" : "Brightness: " + (int) (brights[brightIdx] * 100) + "%", Toast.LENGTH_SHORT).show();
        });
        ctl.addView(brightBtn);
        HorizontalScrollView ctlScroll = new HorizontalScrollView(this);
        ctlScroll.setHorizontalScrollBarEnabled(false);
        ctlScroll.addView(ctl);
        root.addView(ctlScroll);

        body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);

        // Search + source + favorites
        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        controls.setPadding(dp(12), dp(8), dp(12), dp(4));
        search = new EditText(this);
        search.setHint("Search channels…");
        search.setHintTextColor(MUTED); search.setTextColor(TEXT); search.setTextSize(15);
        search.setBackground(bg(CARD, 12, BORDER));
        search.setPadding(dp(14), dp(10), dp(14), dp(10));
        search.setSingleLine(true);
        controls.addView(search, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { apply(); }
            public void afterTextChanged(Editable s) {}
        });
        Spinner src = new Spinner(this);
        List<String> names = new ArrayList<>();
        for (String[] s : SOURCES) names.add(s[0]);
        ArrayAdapter<String> sa = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
        sa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        src.setAdapter(sa);
        src.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            boolean first = true;
            public void onItemSelected(AdapterView<?> p, View v, int i, long id) {
                if (first) { first = false; return; }
                cat = "All"; load(SOURCES[i][1]);
            }
            public void onNothingSelected(AdapterView<?> p) {}
        });
        controls.addView(src);
        favToggleBtn = smallBtn("★ Fav");
        favToggleBtn.setOnClickListener(v -> {
            favOnly = !favOnly;
            favToggleBtn.setTextColor(favOnly ? GOLD : TEXT);
            apply();
        });
        controls.addView(favToggleBtn);
        body.addView(controls);
        LinearLayout controls2 = new LinearLayout(this);
        controls2.setOrientation(LinearLayout.HORIZONTAL);
        controls2.setPadding(dp(12), dp(2), dp(12), dp(2));
        Button hdBtn = smallBtn("HD only");
        hdBtn.setOnClickListener(v -> { hdOnly = !hdOnly; hdBtn.setTextColor(hdOnly ? GOLD : TEXT); apply(); });
        controls2.addView(hdBtn);
        Button sortBtn = smallBtn("Sort: Default");
        sortBtn.setOnClickListener(v -> { sortAz = !sortAz; sortBtn.setText(sortAz ? "Sort: A–Z" : "Sort: Default"); apply(); });
        controls2.addView(sortBtn);
        body.addView(controls2);

        // Category chips
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        chipsRow = new LinearLayout(this);
        chipsRow.setOrientation(LinearLayout.HORIZONTAL);
        chipsRow.setPadding(dp(12), dp(6), dp(12), dp(6));
        hsv.addView(chipsRow);
        body.addView(hsv);

        countTv = tv("Loading channels…", 12, MUTED, false);
        countTv.setPadding(dp(14), dp(2), dp(14), dp(6));
        body.addView(countTv);

        list = new ListView(this);
        list.setDivider(null);
        list.setBackgroundColor(BG);
        adapter = new ChannelAdapter();
        list.setAdapter(adapter);
        list.setOnItemClickListener((p, v, i, id) -> play(view.get(i)));
        list.setOnItemLongClickListener((p, v, i, id) -> { toggleFav(view.get(i)); return true; });
        body.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        TextView foot = tv("Streams: iptv-org public collection of free-to-air channels. "
                + "This app does not host or re-stream video; playback is from each broadcaster's server. "
                + "Logos/names belong to their owners. Long-press a channel to favorite it.", 11, MUTED, false);
        foot.setPadding(dp(14), dp(8), dp(14), dp(12));
        body.addView(foot);

        root.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(root);
    }

    Button smallBtn(String s) {
        Button b = new Button(this);
        b.setText(s); b.setTextColor(TEXT); b.setTextSize(15);
        b.setBackground(bg(Color.parseColor("#1C2338"), 12, BORDER));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(44));
        lp.leftMargin = dp(8);
        b.setLayoutParams(lp);
        b.setPadding(dp(14), 0, dp(14), 0);
        return b;
    }

    void stepChannel(int dir) {
        if (view.isEmpty()) return;
        int i = -1;
        if (current != null) for (int k = 0; k < view.size(); k++)
            if (view.get(k).url.equals(current.url)) { i = k; break; }
        i = (i + dir + view.size()) % view.size();
        play(view.get(i));
        list.smoothScrollToPosition(i);
    }

    /** Audio enhancer: equalizer + bass boost + loudness, per preset. */
    void applyAudio() {
        try {
            int session = video.getAudioSessionId();
            if (session == 0) return;
            if (eq == null) {
                eq = new Equalizer(0, session); eq.setEnabled(true);
                bassBoost = new BassBoost(0, session); bassBoost.setEnabled(true);
                loudness = new LoudnessEnhancer(session); loudness.setEnabled(true);
            }
            // band gains in millibels, low -> high
            short[][] presets = {
                    {0, 0, 0, 0, 0},          // Normal
                    {-400, 200, 600, 800, 600}, // Voice Clear
                    {1200, 800, 200, 0, 0},    // Bass Boost
                    {600, 400, 400, 400, 600}, // Extra Loud
                    {200, 0, -200, -400, -600} // Night
            };
            short[] gains = presets[audioPreset];
            short bands = eq.getNumberOfBands();
            for (short b = 0; b < bands; b++) {
                int idx = Math.min(b * gains.length / Math.max(1, bands), gains.length - 1);
                short[] range = eq.getBandLevelRange();
                short level = (short) Math.max(range[0], Math.min(range[1], gains[idx]));
                eq.setBandLevel(b, level);
            }
            bassBoost.setStrength((short) (audioPreset == 2 ? 900 : audioPreset == 3 ? 500 : 0));
            loudness.setTargetGain(audioPreset == 3 ? 900 : audioPreset == 1 ? 400 : 0);
        } catch (Exception ignored) {}
    }

    void toggleFullscreen() {
        fullscreen = !fullscreen;
        body.setVisibility(fullscreen ? View.GONE : View.VISIBLE);
        setRequestedOrientation(fullscreen
                ? ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                : ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
    }

    @Override public void onBackPressed() {
        if (fullscreen) toggleFullscreen(); else super.onBackPressed();
    }

    void toggleFav(Channel c) {
        if (c == null) { Toast.makeText(this, "Play a channel first", Toast.LENGTH_SHORT).show(); return; }
        if (favs.contains(c.url)) favs.remove(c.url); else favs.add(c.url);
        prefs.edit().putStringSet("favs", new HashSet<>(favs)).apply();
        updateFavBtn(); apply();
    }

    void updateFavBtn() {
        favBtn.setTextColor(current != null && favs.contains(current.url) ? GOLD : MUTED);
    }

    void play(Channel c) {
        current = c;
        nowName.setText(c.name);
        nowMeta.setText(c.cat + (c.q.isEmpty() ? "" : " · " + c.q) + " · Live");
        status.setText("Connecting to stream…");
        updateFavBtn();
        spinnerBar.setVisibility(View.VISIBLE);
        video.stopPlayback();
        video.setVideoURI(Uri.parse(c.url));
        video.requestFocus();
        video.start();
    }

    void load(String src) {
        countTv.setText("Loading channels…");
        pool.execute(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(
                        "https://iptv-org.github.io/iptv/" + src + ".m3u").openConnection();
                conn.setConnectTimeout(15000); conn.setReadTimeout(30000);
                conn.setRequestProperty("User-Agent", "FreeLiveTV/1.0");
                List<Channel> parsed = parse(conn.getInputStream());
                runOnUiThread(() -> {
                    all.clear(); all.addAll(parsed);
                    buildChips(); apply();
                });
            } catch (Exception e) {
                runOnUiThread(() -> countTv.setText("Could not load channels. Check internet and reopen the app."));
            }
        });
    }

    List<Channel> parse(InputStream in) throws Exception {
        List<Channel> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        Pattern logoP = Pattern.compile("tvg-logo=\"([^\"]*)\"");
        Pattern groupP = Pattern.compile("group-title=\"([^\"]*)\"");
        Pattern qP = Pattern.compile("\\((\\d+p|4K)\\)", Pattern.CASE_INSENSITIVE);
        BufferedReader r = new BufferedReader(new InputStreamReader(in, "UTF-8"));
        String line; Channel cur = null;
        while ((line = r.readLine()) != null) {
            if (line.startsWith("#EXTINF")) {
                cur = new Channel();
                String name = line.substring(line.lastIndexOf(',') + 1).trim();
                Matcher qm = qP.matcher(name);
                cur.q = qm.find() ? qm.group(1).toUpperCase() : "";
                cur.name = name.replaceAll("\\s*\\((\\d+p|HD|SD|FHD|4K)\\)\\s*", " ").trim();
                Matcher lm = logoP.matcher(line);
                cur.logo = lm.find() ? lm.group(1) : "";
                Matcher gm = groupP.matcher(line);
                cur.cat = gm.find() ? gm.group(1).split(";")[0].trim() : "General";
                if (cur.cat.isEmpty()) cur.cat = "General";
            } else if (cur != null && !line.trim().isEmpty() && !line.startsWith("#")) {
                cur.url = line.trim();
                if (!cur.cat.toLowerCase().matches(".*(adult|xxx).*")
                        && seen.add(cur.name + "|" + cur.url)) out.add(cur);
                cur = null;
            }
        }
        r.close();
        return out;
    }

    void buildChips() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Channel c : all) counts.put(c.cat, counts.getOrDefault(c.cat, 0) + 1);
        List<String> cats = new ArrayList<>(counts.keySet());
        cats.sort((a, b) -> counts.get(b) - counts.get(a));
        cats.add(0, "All");
        if (!cats.contains(cat)) cat = "All";
        chipsRow.removeAllViews();
        for (String c : cats) {
            Button b = new Button(this);
            b.setText(c.equals("All") ? "All" : c + "  " + counts.get(c));
            b.setTextSize(13);
            b.setTextColor(c.equals(cat) ? Color.WHITE : TEXT);
            b.setBackground(bg(c.equals(cat) ? RED : CARD, 999, BORDER));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(40));
            lp.rightMargin = dp(8);
            b.setLayoutParams(lp);
            b.setPadding(dp(16), 0, dp(16), 0);
            b.setOnClickListener(v -> { cat = c; buildChips(); apply(); });
            chipsRow.addView(b);
        }
    }

    void apply() {
        String q = search.getText().toString().trim().toLowerCase();
        view.clear();
        for (Channel c : all) {
            if (!cat.equals("All") && !c.cat.equals(cat)) continue;
            if (favOnly && !favs.contains(c.url)) continue;
            if (hdOnly && !(c.q.contains("720") || c.q.contains("1080") || c.q.contains("4K"))) continue;
            if (!q.isEmpty() && !c.name.toLowerCase().contains(q)
                    && !c.cat.toLowerCase().contains(q)) continue;
            view.add(c);
        }
        if (sortAz) view.sort((a, b) -> a.name.compareToIgnoreCase(b.name));
        countTv.setText(view.size() + " channels" + (favOnly ? " in favorites" : "")
                + (!cat.equals("All") ? " · " + cat : ""));
        adapter.notifyDataSetChanged();
    }

    class ChannelAdapter extends BaseAdapter {
        public int getCount() { return view.size(); }
        public Object getItem(int i) { return view.get(i); }
        public long getItemId(int i) { return i; }

        public View getView(int i, View convert, ViewGroup parent) {
            Channel c = view.get(i);
            LinearLayout row = new LinearLayout(MainActivity.this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(bg(current != null && current.url.equals(c.url)
                    ? Color.parseColor("#2A1220") : CARD, 14, BORDER));
            row.setPadding(dp(12), dp(10), dp(12), dp(10));
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.setMargins(dp(12), dp(5), dp(12), dp(5));
            row.setLayoutParams(rlp);

            ImageView img = new ImageView(MainActivity.this);
            img.setBackground(bg(Color.WHITE, 10, 0));
            img.setPadding(dp(5), dp(5), dp(5), dp(5));
            img.setScaleType(ImageView.ScaleType.FIT_CENTER);
            row.addView(img, new LinearLayout.LayoutParams(dp(64), dp(52)));
            loadLogo(c.logo, img);

            LinearLayout texts = new LinearLayout(MainActivity.this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setPadding(dp(12), 0, 0, 0);
            texts.addView(tv(c.name, 15, TEXT, true));
            texts.addView(tv(c.cat + (c.q.isEmpty() ? "" : " · " + c.q), 12, MUTED, false));
            row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

            if (favs.contains(c.url)) row.addView(tv("★", 18, GOLD, true));
            row.addView(tv("  ▶", 15, Color.parseColor("#FF6B73"), true));
            return row;
        }
    }

    void loadLogo(String url, ImageView img) {
        img.setImageBitmap(null);
        if (url == null || url.isEmpty()) return;
        Bitmap cached = logoCache.get(url);
        if (cached != null) { img.setImageBitmap(cached); return; }
        img.setTag(url);
        pool.execute(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
                conn.setConnectTimeout(8000); conn.setReadTimeout(8000);
                Bitmap bmp = BitmapFactory.decodeStream(conn.getInputStream());
                if (bmp != null) {
                    logoCache.put(url, bmp);
                    runOnUiThread(() -> { if (url.equals(img.getTag())) img.setImageBitmap(bmp); });
                }
            } catch (Exception ignored) {}
        });
    }
}
