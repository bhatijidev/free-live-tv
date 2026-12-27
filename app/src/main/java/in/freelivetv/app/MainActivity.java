package in.freelivetv.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.PictureInPictureParams;
import android.app.PendingIntent;
import android.app.RemoteAction;
import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.content.res.ColorStateList;
import android.graphics.drawable.Icon;
import android.util.Rational;
import android.widget.CheckBox;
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
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.view.TextureView;
import android.graphics.SurfaceTexture;
import android.view.Surface;
import android.media.MediaPlayer;
import android.media.AudioManager;
import android.content.Context;
import android.view.MotionEvent;
import android.provider.Settings;
import android.graphics.Matrix;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.RenderEffect;
import android.os.Build;
import android.media.audiofx.BassBoost;
import android.media.audiofx.Equalizer;
import android.media.audiofx.LoudnessEnhancer;
import android.os.Handler;
import android.os.Looper;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.SystemClock;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import java.net.URLEncoder;
import java.util.Locale;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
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
        String name, logo, cat, url, q, id = "", lang = "", country = "";
    }

    final String[][] SOURCES = {
            {"India", "countries/in"}, {"Hindi TV", "languages/hin"},
            {"Pakistan", "countries/pk"}, {"Bangladesh", "countries/bd"},
            {"Nepal", "countries/np"}, {"Sri Lanka", "countries/lk"},
            {"UAE", "countries/ae"}, {"UK", "countries/uk"}, {"USA", "countries/us"},
            {"World News", "categories/news"}, {"World Movies", "categories/movies"},
            {"World Music", "categories/music"}, {"World Sports", "categories/sports"},
            {"World Kids", "categories/kids"},
            {" International — All World", "index"},
            {"Canada", "countries/ca"}, {"Australia", "countries/au"},
            {"Germany", "countries/de"}, {"France", "countries/fr"},
            {"Spain", "countries/es"}, {"Italy", "countries/it"},
            {"Japan", "countries/jp"}, {"South Korea", "countries/kr"},
            {"China", "countries/cn"}, {"Russia", "countries/ru"},
            {"Brazil", "countries/br"}, {"Mexico", "countries/mx"},
            {"Turkey", "countries/tr"}, {"Saudi Arabia", "countries/sa"},
            {"World Entertainment", "categories/entertainment"},
            {"World Comedy", "categories/comedy"},
            {"World Documentary", "categories/documentary"},
            {"World Series", "categories/series"},
            {"World Animation", "categories/animation"},
            {"World Cooking", "categories/cooking"},
            {"World Travel", "categories/travel"},
            {"World Science", "categories/science"},
            {"World Relax", "categories/relax"},
            {" Free-TV India (GitHub)", "ext:freetv-in"},
            {" Free-TV World (GitHub)", "ext:freetv-world"},
            {" Radio — India", "ext:radio-in"},
            {" Radio — Hindi", "ext:radio-hindi"},
            {" Radio — World Top", "ext:radio-top"},
            {" SomaFM Radio (Music)", "ext:somafm"},
            {" Open Movies (Blender · CC)", "ext:openmovies"},
            {" Free Films — Public Domain", "ext:vod-movies"},
            {"World Education", "categories/education"},
            {"World Religious", "categories/religious"},
            {"World Business", "categories/business"},
            {"World Classic", "categories/classic"},
            {"World Family", "categories/family"},
            {"World Lifestyle", "categories/lifestyle"},
            {"World Outdoor", "categories/outdoor"},
            {"World Weather", "categories/weather"},
            {"World Legislative", "categories/legislative"},
            {"World Shopping", "categories/shop"},
            {"English TV", "languages/eng"}, {"Urdu TV", "languages/urd"},
            {"Bengali TV", "languages/ben"}, {"Punjabi TV", "languages/pan"},
            {"Tamil TV", "languages/tam"}, {"Telugu TV", "languages/tel"},
            {"Marathi TV", "languages/mar"}, {"Gujarati TV", "languages/guj"},
            {"Malayalam TV", "languages/mal"}, {"Kannada TV", "languages/kan"},
            {"Arabic TV", "languages/ara"}, {"Spanish TV", "languages/spa"},
            {"French TV", "languages/fra"}, {"Bhojpuri TV", "languages/bho"}
    };

    final List<Channel> all = new ArrayList<>();
    final List<Channel> baseAll = new ArrayList<>();
    final List<Channel> globalAll = new ArrayList<>();
    final List<Channel> adultAll = new ArrayList<>();
    boolean globalLoading = false, adultLoading = false, globalAdultMode = false;
    int suggMode = 0; // 0 auto (mobile off, big screen on), 1 on, 2 off
    final List<Channel> view = new ArrayList<>();
    final java.util.Map<String, List<Channel>> sourceCache = new HashMap<>();
    final java.util.Map<String, Set<String>> langSetCache = new HashMap<>();
    final List<String[]> langAvail = new ArrayList<>(); // code, label, count
    final java.util.Map<String, Set<String>> langKeep = new HashMap<>();
    String currentSource = "", langCode = "all", langLabel = "All";
    int loadGen = 0;
    Button langBtn; LinearLayout suggRow; TextView suggTitle;
    final Set<String> favs = new HashSet<>();
    final Set<String> workingUrls = new HashSet<>();
    final Set<String> deadUrls = new HashSet<>();
    final List<String> attemptUrls = new ArrayList<>();
    int attemptIdx = 0, autoSkipCount = 0;
    final Map<String, Bitmap> logoCache = new HashMap<>();
    final java.util.Set<String> logoLoading = java.util.Collections.synchronizedSet(new java.util.HashSet<>());
    final ExecutorService pool = Executors.newFixedThreadPool(2);
    String cat = "All";
    boolean favOnly = false, fullscreen = false, hdOnly = false, sortAz = false, adultMode = false, onlyAdult = false;
    LinearLayout overlayBar; TextView ovTitle; Button ovPlayBtn, adultBtn;
    FrameLayout playerBox; LinearLayout headerBar, nowBar; View statusBar;
    View qualityScroll, ctlScroll;
    boolean wantPlay = false, inPip = false;
    long lastCenterTap = 0;
    BroadcastReceiver pipReceiver;
    static final String PIP_ACTION = "in.freelivetv.app.PIP_ACTION";
    Button settingsBtn;
    Button ovAspectBtn, aspectBtn, ovCcBtn, ovTrBtn, ovQualityBtn;
    int sourceIdx = 0;
    boolean autoStartPending = true;
    String autoLocationLabel = "";
    Spinner srcSpinner;
    String aspectMode = "fit";
    int videoW = 0, videoH = 0;
    final String[][] ASPECTS = {{"fit","Fit","Whole video, black bars"},{"fill","Fill","Fill screen, edges cropped"},
        {"16:9","16:9","Widescreen"},{"4:3","4:3","Old TV"},{"21:9","21:9","Cinema"},
        {"stretch","Stretch","Stretch to fill"},{"zoom","Zoom","Zoom to fill"}};
    int audioPreset = 0, sleepIdx = 0, brightIdx = 0;
    Equalizer eq; BassBoost bassBoost; LoudnessEnhancer loudness;
    final Handler handler = new Handler(Looper.getMainLooper());
    Runnable sleepRunnable;
    final String[] AUDIO_NAMES = {"Normal", "Voice Clear", "Bass Boost", "Extra Loud", "Night"};
    Channel current;
    SharedPreferences prefs;

    TextureView video;
    MediaPlayer mp;
    Surface surface;
    String pendingUrl;
    TextView qBadge, bufText, gestureInd, gestureHint, captionTv, seekInd;
    LinearLayout gestureBox; ProgressBar gestureBar;
    int seekSec = 10; long lastTapTime = 0; boolean lastTapLeft = false;
    boolean trOn = false, trVoice = false;
    String trSrc = "en", trDst = "hi";
    SpeechRecognizer recognizer; TextToSpeech tts; boolean ttsReady = false, trDucked = false;
    String trLastText = "";
    final String[][] TR_LANGS = {{"Hindi","hi"},{"English","en"},{"Urdu","ur"},{"Punjabi","pa"},
        {"Bengali","bn"},{"Tamil","ta"},{"Telugu","te"},{"Marathi","mr"},{"Gujarati","gu"},
        {"Arabic","ar"},{"Spanish","es"},{"French","fr"},{"German","de"},{"Russian","ru"}};
    AudioManager audioMgr;
    int volumePercent = 100; // 0-200, above 100 = loudness boost
    float gestureStartY, gestureStartBright;
    int gestureStartVol;
    boolean gestureLeft, gestureMoved;
    LinearLayout qualityRow;
    final List<int[]> variantInfo = new ArrayList<>(); // height, bandwidth
    final List<String> variantUrls = new ArrayList<>();
    String chosenQuality = "auto";
    int clarityIdx = 0;
    final String[] CLARITY = {"Off", "Vivid", "Sharp+"};
    TextView nowName, nowMeta, status, countTv;
    Button favBtn, favToggleBtn;
    EditText search;
    LinearLayout chipsRow, body, qDrop, filterBox; Button filterBar; boolean filtersOpen = false; FrameLayout rootFrame; ScrollView qScroll;
    boolean qPicking = false;
    final List<Channel> qPicks = new ArrayList<>();
    ListView list;
    ProgressBar spinnerBar;
    ChannelAdapter adapter;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    static int clamp(int v, int lo, int hi) { return Math.max(lo, Math.min(hi, v)); }

    /** Location bina permission maange: device timezone + phone region/language se. */
    int detectLocationSourceIdx() {
        String tz = java.util.TimeZone.getDefault().getID();
        java.util.Map<String, String> tzSrc = new java.util.HashMap<>();
        tzSrc.put("Asia/Kolkata", "countries/in"); tzSrc.put("Asia/Calcutta", "countries/in");
        tzSrc.put("Asia/Karachi", "countries/pk"); tzSrc.put("Asia/Dhaka", "countries/bd");
        tzSrc.put("Asia/Kathmandu", "countries/np"); tzSrc.put("Asia/Colombo", "countries/lk");
        tzSrc.put("Asia/Dubai", "countries/ae"); tzSrc.put("Europe/London", "countries/uk");
        tzSrc.put("Asia/Tokyo", "countries/jp"); tzSrc.put("Asia/Seoul", "countries/kr");
        tzSrc.put("Asia/Shanghai", "countries/cn"); tzSrc.put("Europe/Moscow", "countries/ru");
        tzSrc.put("Europe/Berlin", "countries/de"); tzSrc.put("Europe/Paris", "countries/fr");
        tzSrc.put("Europe/Madrid", "countries/es"); tzSrc.put("Europe/Rome", "countries/it");
        tzSrc.put("Europe/Istanbul", "countries/tr"); tzSrc.put("Asia/Riyadh", "countries/sa");
        tzSrc.put("America/Mexico_City", "countries/mx"); tzSrc.put("America/Sao_Paulo", "countries/br");
        String src = tzSrc.get(tz);
        if (src == null && tz.startsWith("Australia/")) src = "countries/au";
        if (src == null && (tz.startsWith("America/Toronto") || tz.startsWith("America/Vancouver")
                || tz.startsWith("America/Winnipeg") || tz.startsWith("America/Montreal"))) src = "countries/ca";
        if (src == null && tz.startsWith("America/")) src = "countries/us";
        if (src == null) {
            String country = Locale.getDefault().getCountry();
            java.util.Map<String, String> regSrc = new java.util.HashMap<>();
            regSrc.put("IN", "countries/in"); regSrc.put("PK", "countries/pk");
            regSrc.put("BD", "countries/bd"); regSrc.put("NP", "countries/np");
            regSrc.put("LK", "countries/lk"); regSrc.put("AE", "countries/ae");
            regSrc.put("GB", "countries/uk"); regSrc.put("US", "countries/us");
            regSrc.put("CA", "countries/ca"); regSrc.put("AU", "countries/au");
            regSrc.put("DE", "countries/de"); regSrc.put("FR", "countries/fr");
            regSrc.put("ES", "countries/es"); regSrc.put("IT", "countries/it");
            regSrc.put("JP", "countries/jp"); regSrc.put("KR", "countries/kr");
            regSrc.put("CN", "countries/cn"); regSrc.put("RU", "countries/ru");
            regSrc.put("BR", "countries/br"); regSrc.put("MX", "countries/mx");
            regSrc.put("TR", "countries/tr"); regSrc.put("SA", "countries/sa");
            src = regSrc.get(country);
        }
        if (src == null) src = "index"; // International — All World
        for (int i = 0; i < SOURCES.length; i++) if (SOURCES[i][1].equals(src)) return i;
        return 0;
    }

    /** Random news channel — har baar dynamic, fixed nahi. Pichla wala dobara nahi (pool bada ho to). */
    Channel pickRandomNews() {
        if (all.isEmpty()) return null;
        java.util.List<Channel> pool = new ArrayList<>();
        for (Channel c : all) if (c.cat != null && c.cat.toLowerCase().contains("news") && c.url.contains(".m3u8")) pool.add(c);
        if (pool.isEmpty()) pool.addAll(all);
        java.util.List<Channel> working = new ArrayList<>();
        for (Channel c : pool) if (workingUrls.contains(c.url)) working.add(c);
        if (!working.isEmpty()) pool = working;
        else {
            java.util.List<Channel> alive = new ArrayList<>();
            for (Channel c : pool) if (!deadUrls.contains(c.url)) alive.add(c);
            if (!alive.isEmpty()) pool = alive;
        }
        String lastUrl = prefs != null ? prefs.getString("lastUrl", "") : "";
        if (pool.size() > 1 && lastUrl != null && !lastUrl.isEmpty()) {
            java.util.List<Channel> rest = new ArrayList<>();
            for (Channel c : pool) if (!c.url.equals(lastUrl)) rest.add(c);
            if (!rest.isEmpty()) pool = rest;
        }
        return pool.get(new java.util.Random().nextInt(pool.size()));
    }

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

    void setIcon(TextView v, String name, int color) {
        int id = getResources().getIdentifier("ic_" + name, "drawable", getPackageName());
        if (id == 0) return;
        android.graphics.drawable.Drawable d = getDrawable(id);
        if (d == null) return;
        d = d.mutate(); d.setTint(color);
        int s = dp(18); d.setBounds(0, 0, s, s);
        v.setCompoundDrawables(d, null, null, null);
        v.setCompoundDrawablePadding(dp(6));
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("fltv", MODE_PRIVATE);
        favs.addAll(prefs.getStringSet("favs", new HashSet<>()));
        workingUrls.addAll(prefs.getStringSet("working", new HashSet<>()));
        deadUrls.addAll(prefs.getStringSet("dead", new HashSet<>()));
        seekSec = Math.max(1, Math.min(120, prefs.getInt("seekSec", 10)));
        suggMode = clamp(prefs.getInt("suggMode", 0), 0, 2);
        trSrc = prefs.getString("trSrc", "en"); trDst = prefs.getString("trDst", "hi");
        trVoice = prefs.getBoolean("trVoice", false);
        aspectMode = prefs.getString("aspect", "fit");
        boolean aspectOk = false;
        for (String[] a : ASPECTS) if (a[0].equals(aspectMode)) aspectOk = true;
        if (!aspectOk) aspectMode = "fit";
        // Settings: local save mile to wahi, warna default
        audioPreset = clamp(prefs.getInt("audioPreset", 0), 0, AUDIO_NAMES.length - 1);
        clarityIdx = clamp(prefs.getInt("clarityIdx", 0), 0, CLARITY.length - 1);
        sleepIdx = clamp(prefs.getInt("sleepIdx", 0), 0, 4);
        brightIdx = clamp(prefs.getInt("brightIdx", 0), 0, 3);
        chosenQuality = prefs.getString("quality", "auto");
        if (!chosenQuality.matches("auto|1080|720|480|360")) chosenQuality = "auto";
        hdOnly = prefs.getBoolean("hdOnly", false);
        sortAz = prefs.getBoolean("sortAz", false);
        favOnly = prefs.getBoolean("favOnly", false);
        if (prefs.contains("sourceIdx")) {
            sourceIdx = clamp(prefs.getInt("sourceIdx", 0), 0, SOURCES.length - 1);
        } else {
            // Pehli baar: location (timezone + phone language/region) ke hisaab se source
            sourceIdx = detectLocationSourceIdx();
            prefs.edit().putInt("sourceIdx", sourceIdx).apply();
        }
        autoLocationLabel = SOURCES[sourceIdx][0];
        cat = prefs.getString("cat", "All");
        prefs.edit().remove("adult_pin").apply();
        adultMode = prefs.getBoolean("age_confirmed", false) && prefs.getBoolean("adult_on", false);
        volumePercent = clamp(prefs.getInt("volumePercent", -1), -1, 200);
        pipReceiver = new BroadcastReceiver() {
            @Override public void onReceive(Context c, Intent i) {
                String cmd = i.getStringExtra("cmd");
                if ("next".equals(cmd)) stepChannel(1);
                else togglePlay();
            }
        };
        try {
            if (Build.VERSION.SDK_INT >= 33)
                registerReceiver(pipReceiver, new IntentFilter(PIP_ACTION), Context.RECEIVER_NOT_EXPORTED);
            else
                registerReceiver(pipReceiver, new IntentFilter(PIP_ACTION));
        } catch (Exception ignored) {}
        buildUi();
        updatePipParams();
        load(adultMode ? "categories/xxx" : SOURCES[sourceIdx][1]);
    }

    View makeSplash() {
        LinearLayout s = new LinearLayout(this);
        s.setOrientation(LinearLayout.VERTICAL);
        s.setGravity(Gravity.CENTER);
        s.setPadding(dp(36), dp(36), dp(36), dp(36));
        GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#05070F"), Color.parseColor("#141B33"), Color.parseColor("#3A0710")});
        s.setBackground(gd);
        ImageView logo = new ImageView(this);
        int lid = getResources().getIdentifier("ic_play", "drawable", getPackageName());
        if (lid != 0) { android.graphics.drawable.Drawable d = getDrawable(lid).mutate(); d.setTint(Color.WHITE); logo.setImageDrawable(d); }
        logo.setPadding(dp(24), dp(24), dp(24), dp(24));
        logo.setBackground(bg(RED, 26, 0));
        logo.setElevation(dp(12));
        s.addView(logo, new LinearLayout.LayoutParams(dp(96), dp(96)));
        logo.setScaleX(0.7f); logo.setScaleY(0.7f); logo.setAlpha(0f);
        logo.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(550).start();
        TextView name = tv("Free Live TV", 34, Color.WHITE, true);
        name.setGravity(Gravity.CENTER); name.setPadding(0, dp(22), 0, 0);
        s.addView(name);
        TextView live = tv("LIVE", 12, Color.WHITE, true);
        setIcon(live, "dot", Color.WHITE); live.setGravity(Gravity.CENTER);
        live.setBackground(bg(RED, 999, 0)); live.setPadding(dp(14), dp(5), dp(14), dp(5));
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = dp(12); s.addView(live, llp);
        TextView tag = tv("Free-to-air channels from around the world", 14, MUTED, false);
        tag.setGravity(Gravity.CENTER); tag.setPadding(0, dp(16), 0, 0);
        s.addView(tag);
        ProgressBar pb = new ProgressBar(this);
        pb.setIndeterminateTintList(ColorStateList.valueOf(RED));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(dp(44), dp(44));
        plp.topMargin = dp(30); s.addView(pb, plp);
        TextView loading = tv("Loading channels...", 13, MUTED, false);
        loading.setGravity(Gravity.CENTER); loading.setPadding(0, dp(12), 0, 0);
        s.addView(loading);
        TextView foot = tv("Made in India", 12, MUTED, false);
        foot.setGravity(Gravity.CENTER); foot.setPadding(0, dp(42), 0, 0);
        s.addView(foot);
        s.postDelayed(() -> s.animate().alpha(0f).setDuration(420)
                .withEndAction(() -> { if (s.getParent() instanceof ViewGroup) ((ViewGroup) s.getParent()).removeView(s); })
                .start(), 1500);
        return s;
    }

    void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        // Header
        LinearLayout header = new LinearLayout(this); headerBar = header;
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(12), dp(8), dp(12), dp(4));
        TextView mark = tv("", 16, Color.WHITE, true); setIcon(mark, "play", Color.WHITE);
        mark.setGravity(Gravity.CENTER);
        mark.setBackground(bg(RED, 10, 0));
        header.addView(mark, new LinearLayout.LayoutParams(dp(38), dp(38)));
        TextView title = tv("  Free Live TV", 19, TEXT, true);
        title.setSingleLine(true);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView live = tv("", 12, Color.parseColor("#FF6B73"), true); setIcon(live, "dot", Color.parseColor("#FF6B73"));
        live.setContentDescription("Live");
        header.addView(live);
        Button radioBtn = smallBtn("Live Radio"); radioBtn.setContentDescription("Open Live Radio");
        setIcon(radioBtn, "radio", Color.WHITE);
        radioBtn.setTextColor(Color.WHITE); radioBtn.setTextSize(15);
        radioBtn.setTypeface(null, android.graphics.Typeface.BOLD);
        radioBtn.setBackground(bg(Color.parseColor("#BE123C"), 12, Color.parseColor("#BE123C")));
        radioBtn.setPadding(dp(16), 0, dp(16), 0);
        radioBtn.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(48)));
        ((LinearLayout.LayoutParams) radioBtn.getLayoutParams()).leftMargin = dp(8);
        radioBtn.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://bhatijidev.github.io/free-live-radio/"))));
        header.addView(radioBtn);
        settingsBtn = smallBtn(""); setIcon(settingsBtn, "gear", TEXT);
        settingsBtn.setContentDescription("Settings");
        settingsBtn.setPadding(dp(10), 0, dp(10), 0);
        settingsBtn.setOnClickListener(v -> showSettings());
        header.addView(settingsBtn);
        root.addView(header);

        // Player
        playerBox = new FrameLayout(this);
        playerBox.setBackgroundColor(Color.BLACK);
        video = new TextureView(this);
        playerBox.addView(video, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        spinnerBar = new ProgressBar(this);
        FrameLayout.LayoutParams sp = new FrameLayout.LayoutParams(dp(48), dp(48), Gravity.CENTER);
        playerBox.addView(spinnerBar, sp);
        spinnerBar.setVisibility(View.GONE);
        bufText = tv("Buffering…", 12, Color.WHITE, true);
        bufText.setGravity(Gravity.CENTER);
        bufText.setBackground(bg(Color.argb(170,0,0,0), 999, 0));
        bufText.setPadding(dp(14), dp(6), dp(14), dp(6));
        FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
        bp.bottomMargin = dp(64); bp.leftMargin = dp(12); bp.rightMargin = dp(12);
        playerBox.addView(bufText, bp);
        bufText.setVisibility(View.GONE);
        qBadge = tv("AUTO", 11, Color.WHITE, true);
        qBadge.setBackground(bg(Color.argb(170,0,0,0), 999, 0));
        qBadge.setPadding(dp(11), dp(5), dp(11), dp(5));
        FrameLayout.LayoutParams qp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        qp.topMargin = dp(10); qp.rightMargin = dp(10);
        qBadge.setAlpha(0f);
        playerBox.addView(qBadge, qp);
        gestureBox = new LinearLayout(this);
        gestureBox.setOrientation(LinearLayout.VERTICAL);
        gestureBox.setGravity(Gravity.CENTER_HORIZONTAL);
        gestureBox.setBackground(bg(Color.argb(215, 10, 12, 20), 20, Color.argb(90,255,255,255)));
        gestureBox.setPadding(dp(22), dp(16), dp(22), dp(18));
        gestureInd = tv("", 18, Color.WHITE, true);
        gestureInd.setGravity(Gravity.CENTER);
        gestureBox.addView(gestureInd);
        gestureBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        gestureBar.setMax(200);
        gestureBar.setProgressTintList(ColorStateList.valueOf(RED));
        gestureBar.setProgressBackgroundTintList(ColorStateList.valueOf(Color.argb(70,255,255,255)));
        LinearLayout.LayoutParams gbp = new LinearLayout.LayoutParams(dp(170), dp(8));
        gbp.topMargin = dp(12);
        gestureBox.addView(gestureBar, gbp);
        FrameLayout.LayoutParams gp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        playerBox.addView(gestureBox, gp);
        gestureBox.setVisibility(View.GONE);
        gestureHint = tv("Left: Brightness · Right: Volume · Double-tap: Seek", 11, Color.WHITE, true);
        gestureHint.setGravity(Gravity.CENTER);
        gestureHint.setBackground(bg(Color.argb(160,0,0,0), 999, 0));
        gestureHint.setPadding(dp(14), dp(6), dp(14), dp(6));
        FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
        hp.bottomMargin = dp(106); hp.leftMargin = dp(10); hp.rightMargin = dp(10);
        playerBox.addView(gestureHint, hp);
        handler.postDelayed(() -> { if (gestureHint != null) gestureHint.setVisibility(View.GONE); }, 6000);
        captionTv = tv("", 16, Color.WHITE, true);
        captionTv.setGravity(Gravity.CENTER);
        captionTv.setBackground(bg(Color.argb(210,0,0,0), 12, 0));
        captionTv.setPadding(dp(16), dp(9), dp(16), dp(9));
        FrameLayout.LayoutParams cap = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
        cap.bottomMargin = dp(106); cap.leftMargin = dp(16); cap.rightMargin = dp(16);
        playerBox.addView(captionTv, cap);
        captionTv.setVisibility(View.GONE);
        seekInd = tv("", 22, Color.WHITE, true);
        seekInd.setGravity(Gravity.CENTER);
        seekInd.setBackground(bg(Color.argb(190,10,12,20), 999, Color.argb(90,255,255,255)));
        seekInd.setPadding(dp(26), dp(30), dp(26), dp(30));
        FrameLayout.LayoutParams skp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        playerBox.addView(seekInd, skp);
        seekInd.setVisibility(View.GONE);
        audioMgr = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (audioMgr != null && volumePercent < 0) {
            int maxV = audioMgr.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int curV = audioMgr.getStreamVolume(AudioManager.STREAM_MUSIC);
            volumePercent = maxV > 0 ? Math.round(curV * 100f / maxV) : 100;
        }
        if (volumePercent <= 0) volumePercent = 100; // sound off saved tha to bhi start par awaaz on
        // YouTube-style overlay controller on the video
        LinearLayout ovTop = new LinearLayout(this);
        ovTop.setOrientation(LinearLayout.HORIZONTAL);
        ovTop.setGravity(Gravity.CENTER_VERTICAL);
        ovTop.setPadding(dp(12), dp(10), dp(92), dp(18));
        ovTop.setBackground(new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.argb(190,0,0,0), Color.TRANSPARENT}));
        TextView livePill = tv("LIVE ", 11, Color.WHITE, true); setIcon(livePill, "dot", Color.WHITE);
        livePill.setBackground(bg(RED, 6, 0));
        ovTop.addView(livePill);
        ovTitle = tv("  Free Live TV", 15, Color.WHITE, true);
        ovTitle.setSingleLine(true);
        ovTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        ovTop.addView(ovTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        playerBox.addView(ovTop, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP));

        overlayBar = new LinearLayout(this);
        overlayBar.setOrientation(LinearLayout.HORIZONTAL);
        overlayBar.setGravity(Gravity.CENTER_VERTICAL);
        overlayBar.setPadding(dp(4), dp(18), dp(4), dp(4));
        overlayBar.setBackground(new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.BOTTOM_TOP,
                new int[]{Color.argb(205,0,0,0), Color.TRANSPARENT}));
        ovPlayBtn = ovBtn(""); setIcon(ovPlayBtn, "play", Color.WHITE); ovPlayBtn.setContentDescription("Play / Pause");
        ovPlayBtn.setOnClickListener(v -> togglePlay());
        overlayBar.addView(ovPlayBtn);
        Button ovPrev = ovBtn(""); setIcon(ovPrev, "prev", Color.WHITE); ovPrev.setContentDescription("Previous channel"); ovPrev.setOnClickListener(v -> stepChannel(-1));
        overlayBar.addView(ovPrev);
        Button ovNext = ovBtn(""); setIcon(ovNext, "next", Color.WHITE); ovNext.setContentDescription("Next channel"); ovNext.setOnClickListener(v -> stepChannel(1));
        overlayBar.addView(ovNext);
        View ovSp = new View(this);
        overlayBar.addView(ovSp, new LinearLayout.LayoutParams(0, 1, 1));
        // Saaf labels: CC = Subtitle on/off,  = Translator (bhasha badlo)
        ovCcBtn = ovBtn("CC");
        ovCcBtn.setTextSize(12); ovCcBtn.setMinWidth(dp(38)); ovCcBtn.setMinimumWidth(dp(38));
        ovCcBtn.setContentDescription("Subtitle CC on off");
        ovCcBtn.setOnClickListener(v -> {
            if (trOn) { stopTranslator(null); Toast.makeText(this, "Subtitle (CC) OFF", Toast.LENGTH_SHORT).show(); }
            else { startTranslator(null); if (trOn) Toast.makeText(this, "Subtitles (CC) ON — captions will appear below", Toast.LENGTH_LONG).show(); }
            scheduleOverlayHide();
        });
        overlayBar.addView(ovCcBtn);
        ovTrBtn = ovBtn(langName(trDst)); setIcon(ovTrBtn, "globe", Color.WHITE);
        ovTrBtn.setTextSize(11); ovTrBtn.setMinWidth(dp(54)); ovTrBtn.setMinimumWidth(dp(54));
        ovTrBtn.setContentDescription("Translator — change language");
        ovTrBtn.setOnClickListener(v -> { showTranslateSettings(null); scheduleOverlayHide(); });
        overlayBar.addView(ovTrBtn);
        ovAspectBtn = ovBtn(aspectLabel());
        ovAspectBtn.setTextSize(11); ovAspectBtn.setMinWidth(dp(36)); ovAspectBtn.setMinimumWidth(dp(36));
        ovAspectBtn.setOnClickListener(v -> showAspectMenu());
        overlayBar.addView(ovAspectBtn);
        ovQualityBtn = ovBtn(chosenQuality.equals("auto") ? "Auto" : chosenQuality + "p");
        ovQualityBtn.setTextSize(11); ovQualityBtn.setMinWidth(dp(42)); ovQualityBtn.setMinimumWidth(dp(42));
        ovQualityBtn.setContentDescription("Quality");
        ovQualityBtn.setOnClickListener(v -> showQualityMenu());
        overlayBar.addView(ovQualityBtn);
        syncTrButtons();
        Button ovFs = ovBtn(""); setIcon(ovFs, "full", Color.WHITE); ovFs.setContentDescription("Fullscreen"); ovFs.setOnClickListener(v -> toggleFullscreen());
        overlayBar.addView(ovFs);
        playerBox.addView(overlayBar, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        int w = getResources().getDisplayMetrics().widthPixels;
        root.addView(playerBox, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, w * 9 / 16));
        playerBox.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, orr, ob) -> applyAspect());
        video.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
            public void onSurfaceTextureAvailable(SurfaceTexture st, int w2, int h2) {
                surface = new Surface(st);
                if (pendingUrl != null) { String u = pendingUrl; pendingUrl = null; startPlayer(u); }
                else if (mp != null) mp.setSurface(surface);
            }
            public void onSurfaceTextureSizeChanged(SurfaceTexture st, int w2, int h2) {}
            public boolean onSurfaceTextureDestroyed(SurfaceTexture st) {
                if (mp != null) mp.setSurface(null);
                surface = null; return true;
            }
            public void onSurfaceTextureUpdated(SurfaceTexture st) {}
        });
        video.setOnTouchListener((v, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    gestureStartY = e.getY();
                    gestureLeft = e.getX() < v.getWidth() / 2f;
                    gestureStartBright = currentBrightness();
                    gestureStartVol = volumePercent;
                    gestureMoved = false;
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    float dy = e.getY() - gestureStartY;
                    if (!gestureMoved && Math.abs(dy) < dp(14)) return true;
                    gestureMoved = true;
                    if (gestureHint != null) gestureHint.setVisibility(View.GONE);
                    float delta = (-dy / Math.max(1, v.getHeight())) * 150f;
                    if (gestureLeft) {
                        float br = Math.max(0.01f, Math.min(1f, gestureStartBright + delta / 100f));
                        android.view.WindowManager.LayoutParams lp = getWindow().getAttributes();
                        lp.screenBrightness = br;
                        getWindow().setAttributes(lp);
                        showGestureInd(true, Math.round(br * 100));
                    } else {
                        setVolumePercent(Math.round(gestureStartVol + delta));
                        showGestureInd(false, volumePercent);
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                    if (!gestureMoved) {
                        long now = SystemClock.uptimeMillis();
                        float fx = e.getX() / Math.max(1, v.getWidth());
                        float fy = e.getY() / Math.max(1, v.getHeight());
                        boolean center = fx > 0.35f && fx < 0.65f && fy > 0.2f && fy < 0.8f;
                        boolean left = fx < 0.5f;
                        if (center) {
                            // Center tap = play/pause (ignore a fast second tap)
                            if (now - lastCenterTap > 400) {
                                lastCenterTap = now;
                                if (volumePercent <= 0) {
                                    setVolumePercent(100);
                                    showGestureInd(false, volumePercent);
                                    Toast.makeText(MainActivity.this, "Sound is on", Toast.LENGTH_SHORT).show();
                                } else if (mp == null && current != null) play(current);
                                else togglePlay();
                                if (seekInd != null) {
                                    seekInd.setText("");
                                    setIcon(seekInd, isPlayingNow() ? "play" : "pause", Color.WHITE);
                                    seekInd.setVisibility(View.VISIBLE);
                                    handler.postDelayed(() -> seekInd.setVisibility(View.GONE), 600);
                                }
                                if (overlayBar != null) {
                                    overlayBar.setVisibility(View.VISIBLE);
                                    scheduleOverlayHide();
                                }
                            }
                            lastTapTime = 0;
                        } else if (now - lastTapTime < 320 && lastTapLeft == left
                                && (fx < 0.35f || fx > 0.65f)) {
                            doSeek(left ? -1 : 1);
                            lastTapTime = 0;
                        } else {
                            lastTapTime = now; lastTapLeft = left;
                            boolean show = overlayBar.getVisibility() != View.VISIBLE;
                            overlayBar.setVisibility(show ? View.VISIBLE : View.GONE);
                            if (show) scheduleOverlayHide();
                        }
                    } else lastTapTime = 0;
                    gestureMoved = false;
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    gestureMoved = false;
                    return true;
            }
            return false;
        });

        // Now playing bar
        LinearLayout now = new LinearLayout(this); nowBar = now;
        now.setOrientation(LinearLayout.HORIZONTAL);
        now.setGravity(Gravity.CENTER_VERTICAL);
        now.setBackgroundColor(CARD);
        now.setPadding(dp(14), dp(8), dp(10), dp(8));
        LinearLayout nowTexts = new LinearLayout(this);
        nowTexts.setOrientation(LinearLayout.VERTICAL);
        nowName = tv("Starting a news channel for your location…", 16, TEXT, true);
        nowName.setSingleLine(true); nowName.setEllipsize(android.text.TextUtils.TruncateAt.END);
        nowMeta = tv("A random news channel will play automatically · Free-to-air live streams", 12, MUTED, false);
        nowMeta.setSingleLine(true); nowMeta.setEllipsize(android.text.TextUtils.TruncateAt.END);
        nowTexts.addView(nowName); nowTexts.addView(nowMeta);
        now.addView(nowTexts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        favBtn = smallBtn(""); setIcon(favBtn, "star", GOLD); favBtn.setContentDescription("Add to favorites");
        favBtn.setOnClickListener(v -> toggleFav(current));
        now.addView(favBtn);
        root.addView(now);
        status = tv("", 12, Color.parseColor("#FF8A90"), false);
        status.setPadding(dp(14), dp(2), dp(14), dp(2));
        statusBar = status; root.addView(status);


        body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);

        // Filter accordion: one small bar, tap to open/close (closed = more channels)
        filtersOpen = prefs.getBoolean("filtersOpen", false);
        filterBar = smallBtn("Filters"); setIcon(filterBar, "filter", TEXT);
        filterBar.setSingleLine(true); filterBar.setEllipsize(android.text.TextUtils.TruncateAt.END);
        filterBar.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(42));
        fbLp.setMargins(dp(12), dp(8), dp(12), dp(4));
        filterBar.setLayoutParams(fbLp);
        filterBar.setOnClickListener(v -> {
            filtersOpen = !filtersOpen;
            prefs.edit().putBoolean("filtersOpen", filtersOpen).apply();
            if (filterBox != null) filterBox.setVisibility(filtersOpen ? View.VISIBLE : View.GONE);
            if (!filtersOpen && qScroll != null) qScroll.setVisibility(View.GONE);
            updateFilterBar();
        });
        body.addView(filterBar);
        filterBox = new LinearLayout(this);
        filterBox.setOrientation(LinearLayout.VERTICAL);
        filterBox.setVisibility(filtersOpen ? View.VISIBLE : View.GONE);
        body.addView(filterBox);
        // Search + source + favorites
        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        controls.setPadding(dp(12), dp(8), dp(12), dp(4));
        search = new EditText(this);
        search.setHint("Search all countries…");
        search.setHintTextColor(MUTED); search.setTextColor(TEXT); search.setTextSize(15);
        search.setBackground(bg(CARD, 12, BORDER));
        search.setPadding(dp(14), dp(10), dp(14), dp(10));
        search.setSingleLine(true);
        controls.addView(search, new LinearLayout.LayoutParams(0, dp(48), 1));
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                apply(); buildSuggestions();
                if (!qPicking) showQDrop();
            }
            public void afterTextChanged(Editable s) {}
        });
        search.setOnFocusChangeListener((v, has) -> { if (has) showQDrop(); });
        search.setOnEditorActionListener((v, actionId, ev) -> {
            if (!qPicks.isEmpty()) { pickQ(qPicks.get(0)); return true; }
            return false;
        });
        Spinner src = new Spinner(this); srcSpinner = src;
        List<String> names = new ArrayList<>();
        for (String[] s : SOURCES) names.add(s[0]);
        ArrayAdapter<String> sa = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
        sa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        src.setAdapter(sa);
        src.setSelection(sourceIdx);
        src.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            boolean first = true;
            public void onItemSelected(AdapterView<?> p, View v, int i, long id) {
                if (first) { first = false; return; }
                sourceIdx = i; cat = "All";
                prefs.edit().putInt("sourceIdx", i).putString("cat", "All").apply();
                load(SOURCES[i][1]);
            }
            public void onNothingSelected(AdapterView<?> p) {}
        });
        favToggleBtn = smallBtn("Fav"); setIcon(favToggleBtn, "star", GOLD);
        favToggleBtn.setTextColor(favOnly ? GOLD : TEXT);
        favToggleBtn.setBackground(bg(favOnly ? Color.parseColor("#3A2E08") : CARD, 12, favOnly ? GOLD : BORDER));
        favToggleBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(92), dp(48)));
        ((LinearLayout.LayoutParams) favToggleBtn.getLayoutParams()).leftMargin = dp(8);
        favToggleBtn.setOnClickListener(v -> {
            favOnly = !favOnly;
            prefs.edit().putBoolean("favOnly", favOnly).apply();
            if (favOnly && favs.isEmpty())
                Toast.makeText(this, "No favorites yet. Tap the star on a channel first.", Toast.LENGTH_LONG).show();
            updateFavBtn();
            apply(); buildSuggestions();
        });
        controls.addView(favToggleBtn);
        filterBox.addView(controls);
        LinearLayout srcRow = new LinearLayout(this);
        srcRow.setOrientation(LinearLayout.HORIZONTAL);
        srcRow.setGravity(Gravity.CENTER_VERTICAL);
        srcRow.setPadding(dp(12), dp(4), dp(12), dp(4));
        src.setBackground(bg(CARD, 12, BORDER));
        src.setPadding(dp(10), 0, dp(6), 0);
        srcRow.addView(src, new LinearLayout.LayoutParams(0, dp(48), 1f));
        langBtn = smallBtn("Language: All"); setIcon(langBtn, "globe", TEXT);
        langBtn.setSingleLine(true); langBtn.setEllipsize(android.text.TextUtils.TruncateAt.END);
        langBtn.setOnClickListener(v -> showLanguageMenu());
        LinearLayout.LayoutParams langLp = new LinearLayout.LayoutParams(0, dp(48), 1f);
        langLp.leftMargin = dp(8);
        srcRow.addView(langBtn, langLp);
        filterBox.addView(srcRow);
        //  Search dropdown: type karo, suggestion dabao, seedha chalega
        qDrop = new LinearLayout(this);
        qDrop.setOrientation(LinearLayout.VERTICAL);
        qDrop.setBackground(bg(Color.parseColor("#121830"), 14, Color.parseColor("#34406B")));
        qDrop.setPadding(dp(6), dp(6), dp(6), dp(6));
        qDrop.setVisibility(View.GONE);
        qDrop.setElevation(dp(24));
        qScroll = new ScrollView(this);
        qScroll.setVisibility(View.GONE);
        qScroll.setElevation(dp(24));
        qScroll.setBackground(bg(Color.parseColor("#121830"), 14, Color.parseColor("#34406B")));
        qScroll.addView(qDrop, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        // Language filter upar Source ke saath ek hi row me hai (website jaisa)
        // Category chips
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        chipsRow = new LinearLayout(this);
        chipsRow.setOrientation(LinearLayout.HORIZONTAL);
        chipsRow.setPadding(dp(12), dp(6), dp(12), dp(6));
        hsv.addView(chipsRow);
        filterBox.addView(hsv);
        // Best suggestions
        suggTitle = tv("For you — Best Suggestions", 15, TEXT, true); setIcon(suggTitle, "star", GOLD);
        suggTitle.setPadding(dp(14), dp(8), dp(14), dp(2));
        body.addView(suggTitle);
        HorizontalScrollView suggScroll = new HorizontalScrollView(this);
        suggScroll.setHorizontalScrollBarEnabled(false);
        suggRow = new LinearLayout(this);
        suggRow.setOrientation(LinearLayout.HORIZONTAL);
        suggRow.setPadding(dp(12), dp(4), dp(12), dp(6));
        suggScroll.addView(suggRow);
        body.addView(suggScroll);

        countTv = tv("Loading channels…", 12, MUTED, false);
        countTv.setPadding(dp(12), dp(2), dp(12), dp(6));
        body.addView(countTv);

        list = new ListView(this);
        list.setDivider(null);
        list.setBackgroundColor(BG);
        adapter = new ChannelAdapter();
        list.setAdapter(adapter);
        list.setOnItemClickListener((p, v, i, id) -> { autoSkipCount = 0; play(view.get(i)); });
        list.setOnItemLongClickListener((p, v, i, id) -> { toggleFav(view.get(i)); return true; });
        body.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        TextView foot = tv("Legal: public free streams only · Full note in Settings · Long-press a channel to favourite it", 11, MUTED, false);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(dp(14), dp(6), dp(14), dp(10));
        body.addView(foot);

        root.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        FrameLayout frame = new FrameLayout(this); rootFrame = frame;
        frame.setBackgroundColor(BG);
        frame.addView(root, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (qScroll != null) frame.addView(qScroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        frame.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, orr, ob) -> {
            if (qScroll != null && qScroll.getVisibility() == View.VISIBLE
                    && (b - t) != (ob - ot)) qScroll.post(this::positionQDrop);
        });
        frame.addView(makeSplash(), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(frame);
        // Saved settings apply karo (na mile to default upar set hai)
        applyBrightness();
        applyClarity();
        scheduleSleep();
        setVolumePercent(volumePercent);
    }

    /* ---------- Settings: everything in one place ---------- */
    final int[] SLEEP_MINS = {0, 15, 30, 60, 120};
    final float[] BRIGHTS = {-1f, 0.35f, 0.65f, 1f};

    void applyBrightness() {
        android.view.WindowManager.LayoutParams lp = getWindow().getAttributes();
        lp.screenBrightness = BRIGHTS[clamp(brightIdx, 0, BRIGHTS.length - 1)];
        getWindow().setAttributes(lp);
    }

    void scheduleSleep() {
        if (sleepRunnable != null) handler.removeCallbacks(sleepRunnable);
        int m = SLEEP_MINS[clamp(sleepIdx, 0, SLEEP_MINS.length - 1)];
        if (m > 0) {
            sleepRunnable = () -> { wantPlay = false; if (mp != null) try { mp.pause(); } catch (Exception ignored) {}
                Toast.makeText(this, "Sleep timer: paused. Good night ", Toast.LENGTH_LONG).show(); };
            handler.postDelayed(sleepRunnable, m * 60000L);
        }
    }

    Button settingRow(LinearLayout box, String label) {
        Button b = new Button(this);
        b.setText(label); b.setTextColor(TEXT); b.setTextSize(15);
        b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        b.setBackground(bg(Color.parseColor("#1C2338"), 12, BORDER));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(50));
        lp.topMargin = dp(8);
        b.setLayoutParams(lp);
        b.setPadding(dp(16), 0, dp(16), 0);
        box.addView(b);
        return b;
    }

    TextView settingHead(LinearLayout box, String label) {
        TextView t = tv(label, 14, GOLD, true);
        t.setPadding(0, dp(18), 0, dp(2));
        box.addView(t);
        return t;
    }

    void showSettings() {
        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(6), dp(18), dp(18));
        box.setBackgroundColor(BG);
        scroll.addView(box);
        TextView note = tv("Changes save on this phone. Next time the app opens, your saved settings are used; if none are saved, defaults are used.", 13, MUTED, false);
        box.addView(note);

        settingHead(box, "Playback & Screen");
        Button audioBtn = settingRow(box, "Audio: " + AUDIO_NAMES[audioPreset]);
        audioBtn.setOnClickListener(v -> {
            audioPreset = (audioPreset + 1) % AUDIO_NAMES.length;
            prefs.edit().putInt("audioPreset", audioPreset).apply();
            audioBtn.setText("Audio: " + AUDIO_NAMES[audioPreset]);
            applyAudio();
        });
        Button clarityBtn = settingRow(box, "Clarity: " + CLARITY[clarityIdx]);
        clarityBtn.setOnClickListener(v -> {
            clarityIdx = (clarityIdx + 1) % CLARITY.length;
            prefs.edit().putInt("clarityIdx", clarityIdx).apply();
            clarityBtn.setText("Clarity: " + CLARITY[clarityIdx]);
            applyClarity();
        });
        aspectBtn = settingRow(box, " Screen / Aspect: " + aspectLabel());
        aspectBtn.setOnClickListener(v -> showAspectMenu());
        Button brightBtn = settingRow(box, "Brightness: " + (brightIdx == 0 ? "Auto" : (int) (BRIGHTS[brightIdx] * 100) + "%"));
        brightBtn.setOnClickListener(v -> {
            brightIdx = (brightIdx + 1) % BRIGHTS.length;
            prefs.edit().putInt("brightIdx", brightIdx).apply();
            applyBrightness();
            brightBtn.setText("Brightness: " + (brightIdx == 0 ? "Auto" : (int) (BRIGHTS[brightIdx] * 100) + "%"));
        });
        Button seekBtn = settingRow(box, "Double-tap seek: " + seekSec + "s");
        seekBtn.setOnClickListener(v -> showSeekSettings(seekBtn));
        Button trBtn = settingRow(box, trOn ? "Translator (Subtitle + Voice): ON" : "Translator (Subtitle + Voice)");
        if (trOn) trBtn.setTextColor(GOLD);
        trBtn.setOnClickListener(v -> showTranslateSettings(trBtn));
        Button sleepBtn = settingRow(box, " Sleep: " + (SLEEP_MINS[sleepIdx] == 0 ? "Off" : SLEEP_MINS[sleepIdx] + " min"));
        sleepBtn.setOnClickListener(v -> {
            sleepIdx = (sleepIdx + 1) % SLEEP_MINS.length;
            prefs.edit().putInt("sleepIdx", sleepIdx).apply();
            scheduleSleep();
            sleepBtn.setText(" Sleep: " + (SLEEP_MINS[sleepIdx] == 0 ? "Off" : SLEEP_MINS[sleepIdx] + " min"));
            if (SLEEP_MINS[sleepIdx] > 0)
                Toast.makeText(this, "Sleep in " + SLEEP_MINS[sleepIdx] + " minutes", Toast.LENGTH_SHORT).show();
        });

        settingHead(box, " Channels");
        Button hdBtn = settingRow(box, "HD only: " + (hdOnly ? "ON" : "OFF"));
        hdBtn.setOnClickListener(v -> {
            hdOnly = !hdOnly;
            prefs.edit().putBoolean("hdOnly", hdOnly).apply();
            hdBtn.setText("HD only: " + (hdOnly ? "ON" : "OFF"));
            apply();
        });
        Button sortBtn = settingRow(box, "Sort: " + (sortAz ? "Name A–Z" : "Default"));
        sortBtn.setOnClickListener(v -> {
            sortAz = !sortAz;
            prefs.edit().putBoolean("sortAz", sortAz).apply();
            sortBtn.setText("Sort: " + (sortAz ? "Name A–Z" : "Default"));
            apply();
        });
        String[] suggNames = {"Auto — off on mobile, on on big screen", "Always on", "Always off"};
        Button suggBtn = settingRow(box, "Best Suggestions: " + suggNames[suggMode]);
        suggBtn.setOnClickListener(v -> {
            suggMode = (suggMode + 1) % 3;
            prefs.edit().putInt("suggMode", suggMode).apply();
            suggBtn.setText("Best Suggestions: " + suggNames[suggMode]);
            buildSuggestions();
        });
        Button favBtn2 = settingRow(box, "Favorites only: " + (favOnly ? "ON" : "OFF"));
        favBtn2.setOnClickListener(v -> {
            favOnly = !favOnly;
            prefs.edit().putBoolean("favOnly", favOnly).apply();
            favBtn2.setText("Favorites only: " + (favOnly ? "ON" : "OFF"));
            if (favToggleBtn != null) favToggleBtn.setTextColor(favOnly ? GOLD : TEXT);
            apply();
        });
        adultBtn = settingRow(box, "18+ section: " + (adultMode ? "ON" : "OFF"));
        adultBtn.setOnClickListener(v -> { if (adultMode) lockAdult(); else if (prefs.getBoolean("age_confirmed", false)) openAdult(); else showAgeConfirm(); });

        settingHead(box, "Legal — public free streams only");
        Button legalBtn = settingRow(box, "Legal / Takedown / 18+ note");
        legalBtn.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Legal — public free streams only")
                .setMessage("This app does not host, store or re-stream anything. It only lists publicly available, "
                        + "free-to-air / free legal streams (iptv-org, Free-TV/IPTV GitHub, "
                        + "Radio Browser, SomaFM, Blender open movies CC, Internet Archive public-domain films), "
                        + "and playback comes directly from the broadcaster/host server. No paywall, login or DRM bypass.\n\n"
                        + "Takedown: rights holders should contact the source project/host first so the stream is removed for everyone, "
                        + "and tell us via a GitHub issue (github.com/bhatijidev/free-live-tv/issues) — we will remove it from our list.\n\n"
                        + "18+: the adult section is separate and hidden by default. Confirm your age once — it is saved on this phone, no PIN, and you are not asked again. While ON, adult channels show an 18+ badge; turn it OFF anytime in Settings. "
                        + "Adult channels stay filtered in other sources. Following your region laws is your responsibility.")
                .setPositiveButton("Got it", null).show());

        settingHead(box, "Reset");
        Button resetBtn = settingRow(box, "Reset all settings to default");
        resetBtn.setOnClickListener(v -> resetSettings());

        new AlertDialog.Builder(this)
                .setTitle("Settings — everything is here")
                .setView(scroll)
                .setPositiveButton("Done — Close", null)
                .show();
    }

    void resetSettings() {
        // Favorites / history / 18+ age confirmation bacha rahega, sirf settings default
        prefs.edit()
                .remove("audioPreset").remove("clarityIdx").remove("sleepIdx").remove("brightIdx")
                .remove("quality").remove("hdOnly").remove("sortAz").remove("favOnly")
                .remove("sourceIdx").remove("cat").remove("volumePercent")
                .remove("aspect").remove("seekSec").remove("suggMode")
                .remove("trSrc").remove("trDst").remove("trVoice")
                .apply();
        audioPreset = 0; clarityIdx = 0; sleepIdx = 0; brightIdx = 0;
        chosenQuality = "auto"; hdOnly = false; sortAz = false; favOnly = false;
        sourceIdx = detectLocationSourceIdx();
        autoLocationLabel = SOURCES[sourceIdx][0];
        cat = "All"; aspectMode = "fit"; seekSec = 10; suggMode = 0;
        trSrc = "en"; trDst = "hi"; trVoice = false;
        applyBrightness(); applyClarity(); scheduleSleep(); applyAudio(); applyAspect();
        buildQualityRow(); syncTrButtons();
        if (ovAspectBtn != null) ovAspectBtn.setText(aspectLabel());
        if (favToggleBtn != null) favToggleBtn.setTextColor(TEXT);
        if (srcSpinner != null) srcSpinner.setSelection(sourceIdx);
        load(SOURCES[sourceIdx][1]);
        Toast.makeText(this, "Settings reset to default", Toast.LENGTH_LONG).show();
    }

    Button smallBtn(String s) {
        Button b = new Button(this);
        b.setText(s); b.setTextColor(TEXT); b.setTextSize(14); b.setAllCaps(false);
        b.setMinWidth(0); b.setMinimumWidth(0); b.setSingleLine(true);
        b.setBackground(bg(Color.parseColor("#1C2338"), 12, BORDER));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(44));
        lp.leftMargin = dp(8);
        b.setLayoutParams(lp);
        b.setPadding(dp(12), 0, dp(12), 0);
        return b;
    }

    void stepChannel(int dir) {
        if (view.isEmpty()) return;
        int i = -1;
        if (current != null) for (int k = 0; k < view.size(); k++)
            if (view.get(k).url.equals(current.url)) { i = k; break; }
        for (int k = 0; k < view.size(); k++) {
            i = (i + dir + view.size()) % view.size();
            if (!deadUrls.contains(view.get(i).url)) break;
        }
        autoSkipCount = 0;
        play(view.get(i));
        list.smoothScrollToPosition(i);
    }


    /* ---------- Double-tap seek + settings ---------- */
    void doSeek(int dir) {
        if (seekInd != null) {
            seekInd.setText(dir < 0 ? "-" + seekSec + "s" : "+" + seekSec + "s"); setIcon(seekInd, dir < 0 ? "rewind" : "forward", Color.WHITE);
            seekInd.setVisibility(View.VISIBLE);
            handler.postDelayed(() -> { if (seekInd != null) seekInd.setVisibility(View.GONE); }, 650);
        }
        if (mp == null || current == null) {
            Toast.makeText(this, "Play a channel first", Toast.LENGTH_SHORT).show(); return;
        }
        try {
            int pos = mp.getCurrentPosition();
            int dur = mp.getDuration();
            int target = pos + dir * seekSec * 1000;
            if (target < 0) target = 0;
            if (dur > 0 && target > dur - 500) target = Math.max(0, dur - 500);
            if (Math.abs(target - pos) < 400) {
                Toast.makeText(this, dir < 0 ? "You cannot go further back on this live channel"
                        : "You are at the live edge — you cannot go forward", Toast.LENGTH_LONG).show();
                return;
            }
            mp.seekTo(target);
            mp.start();
        } catch (Exception ex) {
            Toast.makeText(this, "Seek is not supported on this live channel", Toast.LENGTH_LONG).show();
        }
    }

    void showSeekSettings(Button btn) {
        String[] opts = {"5 seconds", "10 seconds", "20 seconds", "30 seconds", "Custom…"};
        new AlertDialog.Builder(this).setTitle("Double-tap seek")
            .setMessage("Double-tap left = back, double-tap right = forward.\nOn live channels, only as far as the buffer/DVR allows.")
            .setItems(opts, (d, w) -> {
                if (w < 4) {
                    seekSec = new int[]{5, 10, 20, 30}[w];
                    prefs.edit().putInt("seekSec", seekSec).apply();
                    btn.setText("Double-tap seek: " + seekSec + "s");
                    Toast.makeText(this, "Seek: " + seekSec + " seconds", Toast.LENGTH_SHORT).show();
                } else {
                    EditText et = new EditText(this);
                    et.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
                    et.setText(String.valueOf(seekSec));
                    et.setHint("1 - 120");
                    new AlertDialog.Builder(this).setTitle("Custom seconds").setView(et)
                        .setPositiveButton("Save", (d2, w2) -> {
                            try {
                                seekSec = Math.max(1, Math.min(120, Integer.parseInt(et.getText().toString().trim())));
                            } catch (Exception ignored) {}
                            prefs.edit().putInt("seekSec", seekSec).apply();
                            btn.setText("Double-tap seek: " + seekSec + "s");
                        }).setNegativeButton("Cancel", null).show();
                }
            }).show();
    }

    /* ---------- Live translator: caption (mic recognition) + TTS voice ---------- */
    String langName(String code) {
        for (String[] l : TR_LANGS) if (l[1].equals(code)) return l[0];
        return code;
    }

    void syncTrButtons() {
        if (ovCcBtn != null) {
            ovCcBtn.setText(trOn ? "CC ON" : "CC");
            ovCcBtn.setTextColor(trOn ? GOLD : Color.WHITE);
        }
        if (ovTrBtn != null) {
            ovTrBtn.setText(langName(trDst) + (trOn ? " ON" : "")); setIcon(ovTrBtn, "globe", Color.WHITE);
            ovTrBtn.setTextColor(trOn ? GOLD : Color.WHITE);
        }
    }

    void showTranslateSettings(Button btn) {
        String[] opts = {
            (trOn ? "Subtitles (CC): ON — turn off" : "Subtitles (CC): turn ON"),
            (trVoice ? " Translated voice: ON" : " Translated voice: OFF"),
            "Channel language: " + langName(trSrc),
            "Translate to: " + langName(trDst)
        };
        new AlertDialog.Builder(this).setTitle(" Translator — Subtitle + Voice")
            .setMessage("Captions are made by listening through the mic — keep the speaker close; headphones will not work. "
                    + "Support varies by channel/language; where unavailable, a clear message is shown.")
            .setItems(opts, (d, w) -> {
                if (w == 0) {
                    if (trOn) stopTranslator(btn); else startTranslator(btn);
                } else if (w == 1) {
                    trVoice = !trVoice;
                    prefs.edit().putBoolean("trVoice", trVoice).apply();
                    if (!trVoice) { if (tts != null) tts.stop(); unduck(); }
                    Toast.makeText(this, "Translated voice " + (trVoice ? "ON — original audio will be lowered" : "OFF"), Toast.LENGTH_LONG).show();
                } else {
                    boolean src = w == 2;
                    String[] names = new String[TR_LANGS.length];
                    for (int i = 0; i < TR_LANGS.length; i++) names[i] = TR_LANGS[i][0];
                    new AlertDialog.Builder(this).setTitle(src ? "Channel language" : "Translate to which language?")
                        .setItems(names, (d2, w2) -> {
                            if (src) { trSrc = TR_LANGS[w2][1]; prefs.edit().putString("trSrc", trSrc).apply(); }
                            else { trDst = TR_LANGS[w2][1]; prefs.edit().putString("trDst", trDst).apply(); }
                            trLastText = "";
                            syncTrButtons();
                            if (trOn) { stopTranslator(btn); startTranslator(btn); }
                        }).show();
                }
            }).show();
    }

    void startTranslator(Button btn) {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "Speech recognition is not supported on this phone", Toast.LENGTH_LONG).show();
            return;
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 77);
            Toast.makeText(this, "Grant mic permission, then turn Translate ON again", Toast.LENGTH_LONG).show();
            return;
        }
        trOn = true; trLastText = "";
        if (btn != null) { btn.setText("Translator (Subtitle + Voice): ON"); btn.setTextColor(GOLD); }
        syncTrButtons();
        if (tts == null) {
            tts = new TextToSpeech(this, st -> { ttsReady = st == TextToSpeech.SUCCESS; });
        }
        if (captionTv != null) {
            captionTv.setText(" Sun raha hoon… speaker paas rakho");
            captionTv.setVisibility(View.VISIBLE);
        }
        startRecognition();
    }

    void stopTranslator(Button btn) {
        trOn = false;
        if (recognizer != null) { try { recognizer.destroy(); } catch (Exception ignored) {} recognizer = null; }
        if (tts != null) tts.stop();
        unduck();
        if (captionTv != null) captionTv.setVisibility(View.GONE);
        if (btn != null) { btn.setText(" Translator (Subtitle + Voice)"); btn.setTextColor(TEXT); }
        syncTrButtons();
    }

    void startRecognition() {
        if (!trOn) return;
        try {
            if (recognizer != null) recognizer.destroy();
            recognizer = SpeechRecognizer.createSpeechRecognizer(this);
            recognizer.setRecognitionListener(new RecognitionListener() {
                public void onResults(Bundle res) {
                    java.util.ArrayList<String> list = res.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (list != null && !list.isEmpty()) handleCaption(list.get(0));
                    restartSoon();
                }
                public void onError(int err) {
                    if (err == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
                        Toast.makeText(MainActivity.this, "Microphone permission was not granted", Toast.LENGTH_LONG).show();
                        trOn = false;
                        syncTrButtons();
                        if (captionTv != null) captionTv.setVisibility(View.GONE);
                        return;
                    }
                    restartSoon();
                }
                public void onReadyForSpeech(Bundle p) {}
                public void onBeginningOfSpeech() {}
                public void onRmsChanged(float v) {}
                public void onBufferReceived(byte[] b) {}
                public void onEndOfSpeech() {}
                public void onPartialResults(Bundle p) {}
                public void onEvent(int t, Bundle p) {}
            });
            Intent it = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            it.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            it.putExtra(RecognizerIntent.EXTRA_LANGUAGE, trSrc);
            it.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false);
            recognizer.startListening(it);
        } catch (Exception ex) {
            Toast.makeText(this, "Translator did not start: " + ex.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    void restartSoon() {
        if (!trOn) return;
        handler.postDelayed(this::startRecognition, 700);
    }

    void handleCaption(String raw) {
        String text = raw == null ? "" : raw.replaceAll("\\s+", " ").trim();
        if (text.isEmpty() || text.equals(trLastText) || !trOn) return;
        trLastText = text;
        if (trSrc.equals(trDst)) { showCaption(text, null); speakTranslated(text); return; }
        pool.execute(() -> {
            String out = text;
            try {
                String url = "https://api.mymemory.translated.net/get?q="
                        + URLEncoder.encode(text.substring(0, Math.min(450, text.length())), "UTF-8")
                        + "&langpair=" + trSrc + "|" + trDst;
                HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
                c.setConnectTimeout(6000); c.setReadTimeout(6000);
                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"))) {
                    String line; while ((line = br.readLine()) != null) sb.append(line);
                }
                org.json.JSONObject j = new org.json.JSONObject(sb.toString());
                String t = j.getJSONObject("responseData").optString("translatedText", "");
                if (!t.isEmpty()) out = t;
            } catch (Exception ignored) {}
            String fin = out;
            handler.post(() -> { if (trOn) { showCaption(fin, text); speakTranslated(fin); } });
        });
    }

    void showCaption(String translated, String original) {
        if (captionTv == null) return;
        captionTv.setText(original != null && !original.equals(translated)
                ? translated + "\n" + original : translated);
        captionTv.setVisibility(View.VISIBLE);
    }

    void speakTranslated(String text) {
        if (!trVoice || tts == null || !ttsReady) return;
        try {
            if (tts.isSpeaking()) return; // live rakho, peeche mat pado
            tts.setLanguage(new Locale(trDst));
            tts.setSpeechRate(1.0f);
            if (mp != null) { mp.setVolume(0.25f, 0.25f); trDucked = true; }
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "fltv_tr");
            handler.postDelayed(this::unduck, Math.max(2500, text.length() * 90L));
        } catch (Exception ignored) {}
    }

    void unduck() {
        if (trDucked && mp != null) { try { mp.setVolume(1f, 1f); } catch (Exception ignored) {} }
        trDucked = false;
    }

    /** Audio enhancer: equalizer + bass boost + loudness, per preset. */
    void applyAudio() {
        try {
            int session = mp != null ? mp.getAudioSessionId() : 0;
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
            int presetGain = audioPreset == 3 ? 900 : audioPreset == 1 ? 400 : 0;
            int boostGain = volumePercent > 100 ? Math.min(1500, (volumePercent - 100) * 15) : 0;
            loudness.setTargetGain(Math.max(presetGain, boostGain));
        } catch (Exception ignored) {}
    }

    float currentBrightness() {
        float br = getWindow().getAttributes().screenBrightness;
        if (br >= 0) return br;
        try {
            int sys = Settings.System.getInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS);
            return Math.max(0.05f, Math.min(1f, sys / 255f));
        } catch (Exception e) { return 0.7f; }
    }

    /** Volume 0-200%: 0-100 system volume, 100-200 loudness boost on top. */
    void setVolumePercent(int pct) {
        volumePercent = Math.max(0, Math.min(200, pct));
        if (prefs != null) prefs.edit().putInt("volumePercent", volumePercent).apply();
        if (audioMgr != null) {
            int maxV = audioMgr.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int target = Math.round(maxV * Math.min(100, volumePercent) / 100f);
            try { audioMgr.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0); } catch (Exception ignored) {}
        }
        applyAudio(); // applies / removes the >100% loudness boost
    }

    final Runnable hideGestureInd = () -> { if (gestureBox != null) gestureBox.setVisibility(View.GONE); };
    void showGestureInd(boolean brightness, int pct) {
        if (gestureBox == null || gestureInd == null || gestureBar == null) return;
        int max = brightness ? 100 : 200;
        gestureInd.setText((brightness ? "Brightness  " : "Volume  ") + pct + "%");
        setIcon(gestureInd, brightness ? "sun" : (pct == 0 ? "mute" : "vol"), Color.WHITE);
        gestureBar.setMax(max);
        gestureBar.setProgress(Math.max(0, Math.min(max, pct)));
        gestureBar.setProgressTintList(ColorStateList.valueOf(brightness ? GOLD : RED));
        gestureBox.setVisibility(View.VISIBLE);
        handler.removeCallbacks(hideGestureInd);
        handler.postDelayed(hideGestureInd, 850);
    }

    String aspectLabel() {
        for (String[] a : ASPECTS) if (a[0].equals(aspectMode)) return a[1];
        return "Fit";
    }

    void showAspectMenu() {
        String[] items = new String[ASPECTS.length];
        int sel = 0;
        for (int i = 0; i < ASPECTS.length; i++) {
            items[i] = ASPECTS[i][1] + " — " + ASPECTS[i][2];
            if (ASPECTS[i][0].equals(aspectMode)) sel = i;
        }
        new AlertDialog.Builder(this).setTitle(" Screen / Aspect ratio")
                .setSingleChoiceItems(items, sel, (d, which) -> {
                    aspectMode = ASPECTS[which][0];
                    prefs.edit().putString("aspect", aspectMode).apply();
                    if (ovAspectBtn != null) ovAspectBtn.setText(aspectLabel());
                    if (aspectBtn != null) aspectBtn.setText(" Screen / Aspect: " + aspectLabel());
                    applyAspect();
                    Toast.makeText(this, "Screen: " + aspectLabel(), Toast.LENGTH_SHORT).show();
                    d.dismiss();
                }).setNegativeButton("Cancel", null).show();
    }

    /** TextureView transform: fit / fill / 16:9 / 4:3 / 21:9 / stretch / zoom. */
    void applyAspect() {
        if (video == null || playerBox == null) return;
        int W = playerBox.getWidth(), H = playerBox.getHeight();
        if (W <= 0 || H <= 0) return;
        float sx = 1f, sy = 1f;
        float vw = videoW > 0 ? videoW : 16f, vh = videoH > 0 ? videoH : 9f;
        switch (aspectMode) {
            case "stretch":
                sx = 1f; sy = 1f; break;
            case "fill":
            case "zoom": {
                float scale = Math.max(W / vw, H / vh) * ("zoom".equals(aspectMode) ? 1.35f : 1f);
                sx = scale * vw / W; sy = scale * vh / H; break;
            }
            case "16:9": case "4:3": case "21:9": {
                float r = "16:9".equals(aspectMode) ? 16f / 9f
                        : "4:3".equals(aspectMode) ? 4f / 3f : 21f / 9f;
                float bw, bh;
                if (W / (float) H > r) { bh = H; bw = H * r; } else { bw = W; bh = W / r; }
                sx = bw / W; sy = bh / H; break;
            }
            default: { // fit
                float scale = Math.min(W / vw, H / vh);
                sx = scale * vw / W; sy = scale * vh / H; break;
            }
        }
        Matrix m = new Matrix();
        m.setScale(sx, sy, W / 2f, H / 2f);
        video.setTransform(m);
    }

    void toggleFullscreen() {
        fullscreen = !fullscreen;
        int vis = fullscreen ? View.GONE : View.VISIBLE;
        if (headerBar != null) headerBar.setVisibility(vis);
        if (nowBar != null) nowBar.setVisibility(vis);
        if (statusBar != null) statusBar.setVisibility(vis);
        if (qualityScroll != null) qualityScroll.setVisibility(vis);
        if (ctlScroll != null) ctlScroll.setVisibility(vis);
        if (body != null) body.setVisibility(vis);
        // Player takes the whole screen in fullscreen, 16:9 box otherwise.
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) playerBox.getLayoutParams();
        if (fullscreen) { lp.height = 0; lp.weight = 1; }
        else {
            lp.weight = 0;
            lp.height = getResources().getDisplayMetrics().widthPixels * 9 / 16;
        }
        playerBox.setLayoutParams(lp);
        setRequestedOrientation(fullscreen
                ? ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                : ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        // Immersive: hide status/navigation bars in fullscreen.
        try {
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                if (fullscreen) {
                    c.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                    c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                } else {
                    c.show(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                }
            }
        } catch (Exception ignored) {}
        if (overlayBar != null) { overlayBar.setVisibility(View.VISIBLE); scheduleOverlayHide(); }
        handler.postDelayed(this::applyAspect, 120);
    }

    @Override public void onBackPressed() {
        if (fullscreen) toggleFullscreen();
        else if (enterPip()) { /* playing video continues in PiP */ }
        else super.onBackPressed();
    }

    /* ---------- Picture-in-Picture: auto on Home / Back / minimize ---------- */
    boolean isPlayingNow() {
        try { return mp != null && mp.isPlaying(); } catch (Exception e) { return false; }
    }

    PictureInPictureParams pipParams() {
        PictureInPictureParams.Builder b = new PictureInPictureParams.Builder()
                .setAspectRatio(new Rational(16, 9));
        if (Build.VERSION.SDK_INT >= 31) b.setAutoEnterEnabled(wantPlay && current != null);
        try {
            java.util.List<RemoteAction> actions = new java.util.ArrayList<>();
            boolean playing = isPlayingNow();
            Intent pi = new Intent(PIP_ACTION).setPackage(getPackageName()).putExtra("cmd", "toggle");
            PendingIntent pp = PendingIntent.getBroadcast(this, 1, pi,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            int iconId = getResources().getIdentifier(playing ? "ic_pause" : "ic_play", "drawable", getPackageName());
            actions.add(new RemoteAction(Icon.createWithResource(this, iconId),
                    playing ? "Pause" : "Play", playing ? "Pause" : "Play", pp));
            Intent ni = new Intent(PIP_ACTION).setPackage(getPackageName()).putExtra("cmd", "next");
            PendingIntent np = PendingIntent.getBroadcast(this, 2, ni,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            int nextId = getResources().getIdentifier("ic_next", "drawable", getPackageName());
            actions.add(new RemoteAction(Icon.createWithResource(this, nextId), "Next", "Next channel", np));
            b.setActions(actions);
        } catch (Exception ignored) {}
        return b.build();
    }

    void updatePipParams() {
        if (Build.VERSION.SDK_INT < 26) return;
        try { setPictureInPictureParams(pipParams()); } catch (Exception ignored) {}
    }

    boolean enterPip() {
        if (Build.VERSION.SDK_INT < 26 || inPip) return false;
        if (current == null || (!wantPlay && !isPlayingNow())) return false;
        try {
            if (!getPackageManager().hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE))
                return false;
            return enterPictureInPictureMode(pipParams());
        } catch (Exception e) { return false; }
    }

    @Override protected void onUserLeaveHint() {
        super.onUserLeaveHint();
        enterPip();
    }

    @Override public void onPictureInPictureModeChanged(boolean isInPip, Configuration newConfig) {
        super.onPictureInPictureModeChanged(isInPip, newConfig);
        inPip = isInPip;
        int vis = (isInPip || fullscreen) ? View.GONE : View.VISIBLE;
        if (headerBar != null) headerBar.setVisibility(vis);
        if (nowBar != null) nowBar.setVisibility(vis);
        if (statusBar != null) statusBar.setVisibility(vis);
        if (qualityScroll != null) qualityScroll.setVisibility(vis);
        if (ctlScroll != null) ctlScroll.setVisibility(vis);
        if (body != null) body.setVisibility(vis);
        if (overlayBar != null) overlayBar.setVisibility(isInPip ? View.GONE : View.VISIBLE);
        if (gestureHint != null && isInPip) gestureHint.setVisibility(View.GONE);
        if (playerBox != null) {
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) playerBox.getLayoutParams();
            if (isInPip || fullscreen) { lp.height = 0; lp.weight = 1; }
            else {
                lp.weight = 0;
                lp.height = getResources().getDisplayMetrics().widthPixels * 9 / 16;
            }
            playerBox.setLayoutParams(lp);
        }
        if (!isInPip) scheduleOverlayHide();
        handler.postDelayed(this::applyAspect, 120);
    }

    void toggleFav(Channel c) {
        if (c == null) { Toast.makeText(this, "Play a channel first", Toast.LENGTH_SHORT).show(); return; }
        boolean added;
        if (favs.contains(c.url)) { favs.remove(c.url); added = false; }
        else { favs.add(c.url); added = true; }
        prefs.edit().putStringSet("favs", new HashSet<>(favs)).apply();
        Toast.makeText(this, added ? "Added to favorites: " + c.name : "Removed from favorites: " + c.name,
                Toast.LENGTH_SHORT).show();
        updateFavBtn(); apply(); buildSuggestions();
    }

    void updateFavBtn() {
        boolean on = current != null && favs.contains(current.url);
        if (favBtn != null) {
            setIcon(favBtn, "star", on ? GOLD : MUTED);
            favBtn.setBackground(bg(on ? Color.parseColor("#3A2E08") : CARD, 12, on ? GOLD : BORDER));
            favBtn.setContentDescription(on ? "Remove from favorites" : "Add to favorites");
        }
        if (favToggleBtn != null) {
            favToggleBtn.setTextColor(favOnly ? GOLD : TEXT);
            favToggleBtn.setBackground(bg(favOnly ? Color.parseColor("#3A2E08") : CARD, 12, favOnly ? GOLD : BORDER));
        }
    }

    void play(Channel c) {
        wantPlay = true;
        current = c;
        if (prefs != null && c != null) {
            Set<String> hist = new HashSet<>(prefs.getStringSet("history", new HashSet<>()));
            hist.add(c.url);
            prefs.edit().putString("lastUrl", c.url).putStringSet("history", hist).apply();
        }
        nowName.setText(c.name);
        if (ovTitle != null) ovTitle.setText("  " + c.name);
        if (ovPlayBtn != null) setIcon(ovPlayBtn, "pause", Color.WHITE);
        if (overlayBar != null) { overlayBar.setVisibility(View.VISIBLE); scheduleOverlayHide(); }
        nowMeta.setText((isAdult(c) ? "18+ · " : "") + c.cat + (c.q.isEmpty() ? "" : " · " + c.q)
                + (c.cat.toLowerCase().contains("radio") ? " ·  Live Radio"
                : c.cat.contains("") ? " ·  Movie" : " · Live"));
        status.setText("Connecting to stream…");
        updateFavBtn();
        spinnerBar.setVisibility(View.VISIBLE);
        bufText.setText("Connecting…"); bufText.setVisibility(View.VISIBLE);
        variantInfo.clear(); variantUrls.clear(); buildQualityRow();
        attemptUrls.clear(); attemptUrls.add(c.url);
        for (Channel x : all)
            if (x.name.equalsIgnoreCase(c.name) && !x.url.equals(c.url)) attemptUrls.add(x.url);
        attemptIdx = 0;
        fetchVariants(c);
        playUrl(c.url);
        buildSuggestions();
    }

    void playUrl(String url) {
        if (surface == null) { pendingUrl = url; return; }
        startPlayer(url);
    }

    void startPlayer(String url) {
        try {
            if (mp != null) { mp.release(); mp = null; eq = null; bassBoost = null; loudness = null; }
            mp = new MediaPlayer();
            mp.setSurface(surface);
            mp.setDataSource(this, Uri.parse(url));
            mp.setOnPreparedListener(m -> {
                if (current != null) { workingUrls.add(current.url); deadUrls.remove(current.url); saveHealth(); }
                autoSkipCount = 0;
                spinnerBar.setVisibility(View.GONE);
                bufText.setVisibility(View.GONE);
                status.setText("");
                m.start(); applyAudio(); applyClarity(); updatePipParams();
            });
            mp.setOnInfoListener((m, what, extra) -> {
                if (what == MediaPlayer.MEDIA_INFO_BUFFERING_START) {
                    spinnerBar.setVisibility(View.VISIBLE);
                    bufText.setText("Buffering…"); bufText.setVisibility(View.VISIBLE);
                } else if (what == MediaPlayer.MEDIA_INFO_BUFFERING_END) {
                    spinnerBar.setVisibility(View.GONE); bufText.setVisibility(View.GONE);
                } else if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                    spinnerBar.setVisibility(View.GONE); bufText.setVisibility(View.GONE);
                }
                return true;
            });
            mp.setOnVideoSizeChangedListener((m, w2, h2) -> {
                if (w2 > 0 && h2 > 0) { videoW = w2; videoH = h2; applyAspect(); }
                if (current != null && w2 > 0) {
                    nowMeta.setText(current.cat + " · " + w2 + "x" + h2);
                    String qt = (chosenQuality.equals("auto") ? "AUTO · " : chosenQuality + "p · ") + h2 + "p";
                    if (!qt.equals(qBadge.getText().toString())) { qBadge.setText(qt); flashQBadge(); }
                }
            });
            mp.setOnErrorListener((m, what, extra) -> {
                nextAttempt();
                return true;
            });
            mp.prepareAsync();
        } catch (Exception e) {
            spinnerBar.setVisibility(View.GONE); bufText.setVisibility(View.GONE);
            status.setText("This stream could not start. Try another channel.");
        }
    }

    void saveHealth() {
        prefs.edit().putStringSet("working", new HashSet<>(workingUrls))
                .putStringSet("dead", new HashSet<>(deadUrls)).apply();
    }

    int healthRank(Channel c) {
        return workingUrls.contains(c.url) ? 0 : deadUrls.contains(c.url) ? 2 : 1;
    }

    /** Alternate source, then auto-skip dead channel to next working one. */
    void nextAttempt() {
        if (attemptIdx < attemptUrls.size() - 1) {
            attemptIdx++;
            status.setText("That source did not play — trying alternate source "
                    + (attemptIdx + 1) + "/" + attemptUrls.size() + "…");
            spinnerBar.setVisibility(View.VISIBLE);
            bufText.setText("Trying another source…"); bufText.setVisibility(View.VISIBLE);
            playUrl(attemptUrls.get(attemptIdx));
            return;
        }
        if (current != null) { deadUrls.add(current.url); workingUrls.remove(current.url); saveHealth(); }
        spinnerBar.setVisibility(View.GONE); bufText.setVisibility(View.GONE);
        autoSkipCount++;
        if (autoSkipCount <= 5 && !view.isEmpty()) {
            int idx = -1;
            for (int k = 0; k < view.size(); k++)
                if (current != null && view.get(k).url.equals(current.url)) { idx = k; break; }
            for (int k = 1; k <= view.size(); k++) {
                Channel nxt = view.get(((idx + k) % view.size() + view.size()) % view.size());
                if (!deadUrls.contains(nxt.url)) {
                    status.setText((current != null ? current.name : "Channel")
                            + " is offline. Skipping to " + nxt.name + "…");
                    handler.postDelayed(() -> play(nxt), 900);
                    return;
                }
            }
        }
        status.setText("These streams are offline or blocked. Try another channel.");
    }

    /** Read the master playlist so the user can pick 1080/720/480/360. */
    void fetchVariants(Channel c) {
        pool.execute(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(c.url).openConnection();
                conn.setConnectTimeout(10000); conn.setReadTimeout(15000);
                conn.setRequestProperty("User-Agent", "FreeLiveTV/1.1");
                BufferedReader r = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                List<int[]> infos = new ArrayList<>();
                List<String> urls = new ArrayList<>();
                String line; int[] pending = null;
                Pattern resP = Pattern.compile("RESOLUTION=(\\d+)x(\\d+)");
                Pattern bwP = Pattern.compile("BANDWIDTH=(\\d+)");
                while ((line = r.readLine()) != null) {
                    line = line.trim();
                    if (line.startsWith("#EXT-X-STREAM-INF")) {
                        Matcher rm = resP.matcher(line), bm = bwP.matcher(line);
                        pending = new int[]{rm.find() ? Integer.parseInt(rm.group(2)) : 0,
                                bm.find() ? Integer.parseInt(bm.group(1)) : 0};
                    } else if (pending != null && !line.isEmpty() && !line.startsWith("#")) {
                        infos.add(pending);
                        urls.add(new URL(new URL(c.url), line).toString());
                        pending = null;
                    }
                }
                r.close();
                runOnUiThread(() -> {
                    if (current != c) return;
                    variantInfo.clear(); variantInfo.addAll(infos);
                    variantUrls.clear(); variantUrls.addAll(urls);
                    buildQualityRow();
                    if (!chosenQuality.equals("auto")) applyQuality(false);
                });
            } catch (Exception ignored) {}
        });
    }

    Runnable qBadgeHide;
    void flashQBadge() {
        if (qBadge == null) return;
        qBadge.animate().cancel();
        qBadge.animate().alpha(1f).setDuration(200).start();
        if (qBadgeHide != null) handler.removeCallbacks(qBadgeHide);
        qBadgeHide = () -> { if (qBadge != null) qBadge.animate().alpha(0f).setDuration(400).start(); };
        handler.postDelayed(qBadgeHide, 2200);
    }
    void buildQualityRow() {
        if (qualityRow == null) return;
        if (ovQualityBtn != null)
            ovQualityBtn.setText(chosenQuality.equals("auto") ? "Auto" : chosenQuality + "p");
        if (qualityRow == null) return;
        qualityRow.removeAllViews();
        String[] labels = {"Auto", "1080p", "720p", "480p", "360p"};
        String[] values = {"auto", "1080", "720", "480", "360"};
        for (int i = 0; i < labels.length; i++) {
            final String val = values[i];
            Button b = new Button(this);
            b.setText(labels[i]); b.setTextSize(12); b.setAllCaps(false);
            b.setMinWidth(0); b.setMinimumWidth(0);
            boolean on = chosenQuality.equals(val);
            b.setTextColor(on ? Color.WHITE : TEXT);
            b.setBackground(bg(on ? RED : Color.parseColor("#1C2338"), 999, BORDER));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(38), 1);
            if (i < labels.length - 1) lp.rightMargin = dp(6);
            b.setLayoutParams(lp);
            b.setPadding(dp(2), 0, dp(2), 0);
            b.setOnClickListener(v -> { chosenQuality = val; prefs.edit().putString("quality", val).apply(); buildQualityRow(); applyQuality(true); });
            qualityRow.addView(b);
        }
        // Single-quality note is shown by the quality badge; keep the row clean.
    }

    void applyQuality(boolean announce) {
        if (current == null) return;
        if (chosenQuality.equals("auto")) {
            if (announce) { status.setText("Quality: Auto — best for your internet"); playUrl(current.url); }
            qBadge.setText("AUTO"); flashQBadge();
            return;
        }
        int target = Integer.parseInt(chosenQuality);
        if (variantUrls.isEmpty()) {
            if (announce) Toast.makeText(this,
                    "This channel sends one quality only — use Clarity to sharpen", Toast.LENGTH_LONG).show();
            return;
        }
        int best = 0, bd = Integer.MAX_VALUE;
        for (int i = 0; i < variantInfo.size(); i++) {
            int h = variantInfo.get(i)[0];
            if (h == 0) continue;
            int d = Math.abs(h - target);
            if (d < bd) { bd = d; best = i; }
        }
        spinnerBar.setVisibility(View.VISIBLE);
        bufText.setText("Switching to " + variantInfo.get(best)[0] + "p…");
        bufText.setVisibility(View.VISIBLE);
        status.setText("Quality: " + variantInfo.get(best)[0] + "p");
        playUrl(variantUrls.get(best));
    }

    /** Clarity / sharpen: contrast + colour boost on the video surface. */
    void applyClarity() {
        if (Build.VERSION.SDK_INT < 31) return;
        try {
            if (clarityIdx == 0) { video.setRenderEffect(null); return; }
            float contrast = clarityIdx == 1 ? 1.08f : 1.16f;
            float sat = clarityIdx == 1 ? 1.25f : 1.35f;
            float t = (1f - contrast) / 2f * 255f;
            ColorMatrix cm = new ColorMatrix(new float[]{
                    contrast, 0, 0, 0, t,
                    0, contrast, 0, 0, t,
                    0, 0, contrast, 0, t,
                    0, 0, 0, 1, 0});
            ColorMatrix satM = new ColorMatrix();
            satM.setSaturation(sat);
            cm.postConcat(satM);
            video.setRenderEffect(RenderEffect.createColorFilterEffect(new ColorMatrixColorFilter(cm)));
        } catch (Exception ignored) {}
    }

    Button ovBtn(String s) {
        Button b = new Button(this);
        b.setText(s); b.setTextColor(Color.WHITE); b.setTextSize(17); b.setAllCaps(false);
        b.setBackgroundColor(Color.TRANSPARENT);
        b.setMinWidth(dp(40)); b.setMinimumWidth(dp(40));
        b.setPadding(dp(3), dp(4), dp(3), dp(4));
        return b;
    }

    final Runnable hideOverlay = () -> { if (overlayBar != null) overlayBar.setVisibility(View.GONE); };
    void scheduleOverlayHide() {
        handler.removeCallbacks(hideOverlay);
        handler.postDelayed(hideOverlay, 3500);
    }

    void togglePlay() {
        if (mp == null) return;
        try {
            if (mp.isPlaying()) { mp.pause(); wantPlay = false; setIcon(ovPlayBtn, "play", Color.WHITE); }
            else { mp.start(); wantPlay = true; setIcon(ovPlayBtn, "pause", Color.WHITE); scheduleOverlayHide(); }
            updatePipParams();
        } catch (Exception ignored) {}
    }

    void showQualityMenu() {
        String[] labels = {"Auto — best for internet", "1080p Full HD", "720p HD", "480p Data saver", "360p Slow internet"};
        String[] values = {"auto", "1080", "720", "480", "360"};
        int checked = 0;
        for (int i = 0; i < values.length; i++) if (values[i].equals(chosenQuality)) checked = i;
        new AlertDialog.Builder(this)
                .setTitle("Quality")
                .setSingleChoiceItems(labels, checked, (d, which) -> {
                    chosenQuality = values[which];
                    prefs.edit().putString("quality", chosenQuality).apply();
                    buildQualityRow(); applyQuality(true); flashQBadge(); d.dismiss();
                })
                .setNegativeButton("Cancel", null)
                .show();
        scheduleOverlayHide();
    }

    boolean isAdult(Channel c) {
        String hay = (c.cat + " " + c.name).toLowerCase();
        return hay.contains("adult") || hay.contains("xxx") || hay.contains("18+");
    }
    boolean isAdultQuery(String q) {
        String n = q == null ? "" : q.trim().toLowerCase().replaceAll("\\s+", "");
        return n.equals("18+") || n.equals("adult") || n.equals("xxx");
    }

    /** 18+: confirm once (saved on phone), stays ON until turned OFF in Settings. No PIN. */
    void showAgeConfirm() {
        new AlertDialog.Builder(this)
                .setTitle("Are you 18 or older?")
                .setMessage("This section contains adult channels meant only for viewers aged 18 or older.\n\n"
                        + "Confirm once — it is saved on this phone and you will not be asked again. "
                        + "While 18+ is ON, adult channels show an 18+ badge. Turn it OFF anytime in Settings. No PIN needed.")
                .setNegativeButton("No, I am under 18", null)
                .setPositiveButton("Yes, I am 18+", (d, w) -> openAdult())
                .show();
    }

    void openAdult() {
        prefs.edit().putBoolean("age_confirmed", true).putBoolean("adult_on", true)
                .remove("adult_pin").apply();
        adultMode = true; onlyAdult = false; cat = "All"; globalAll.clear();
        if (adultBtn != null) {
            adultBtn.setText("18+ section: ON");
            adultBtn.setTextColor(Color.parseColor("#FF6B73"));
        }
        load("categories/xxx");
        Toast.makeText(this, "18+ is ON — stays on until you turn it OFF in Settings", Toast.LENGTH_LONG).show();
    }

    void lockAdult() {
        adultMode = false; onlyAdult = false; adultAll.clear(); globalAll.clear(); hideQDrop();
        prefs.edit().putBoolean("adult_on", false).apply();
        if (adultBtn != null) { adultBtn.setText("18+ section: OFF"); adultBtn.setTextColor(TEXT); }
        if (mp != null && current != null && isAdult(current)) try { mp.pause(); } catch (Exception ignored) {}
        cat = "All";
        prefs.edit().putString("cat", "All").apply();
        load(SOURCES[sourceIdx][1]);
        Toast.makeText(this, "18+ is OFF", Toast.LENGTH_SHORT).show();
    }

    /* ---------- Aur muft legal sources + language filter + suggestions ---------- */
    String extM3uUrl(String src) {
        switch (src) {
            case "ext:freetv-in": return "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_india.m3u8";
            case "ext:freetv-world": return "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlist.m3u8";
            case "ext:vod-movies": return "https://dearbulut.github.io/iptv/playlists/vod/movies.m3u";
            default: return null;
        }
    }

    List<Channel> fetchSource(String src) throws Exception {
        String key = src + "|" + adultMode;
        List<Channel> cached = sourceCache.get(key);
        if (cached != null) return cached;
        List<Channel> out = new ArrayList<>();
        String m3u = extM3uUrl(src);
        if (m3u != null || !src.startsWith("ext:")) {
            String url = m3u != null ? m3u : "https://iptv-org.github.io/iptv/" + src + ".m3u";
            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(15000); conn.setReadTimeout(30000);
            conn.setRequestProperty("User-Agent", "FreeLiveTV/2.0");
            out = parse(conn.getInputStream());
            if (src.equals("ext:vod-movies"))
                for (Channel c : out) if (c.cat == null || c.cat.equals("General")) c.cat = "Free Films";
        } else if (src.startsWith("ext:radio-")) {
            String q = src.equals("ext:radio-in") ? "country=India"
                    : src.equals("ext:radio-hindi") ? "language=hindi" : "order=clickcount";
            String url = "https://de1.api.radio-browser.info/json/stations/search?" + q
                    + "&hidebroken=true&order=clickcount&reverse=true&limit=400";
            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(15000); conn.setReadTimeout(30000);
            conn.setRequestProperty("User-Agent", "FreeLiveTV/2.0");
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"))) {
                String line; while ((line = br.readLine()) != null) sb.append(line);
            }
            org.json.JSONArray arr = new org.json.JSONArray(sb.toString());
            for (int i = 0; i < arr.length(); i++) {
                org.json.JSONObject s = arr.getJSONObject(i);
                String u = s.optString("url_resolved", "");
                String name = s.optString("name", "Radio").trim();
                String tags = s.optString("tags", "");
                if (u.isEmpty() || (name + tags).toLowerCase().matches(".*(adult|xxx).*")) continue;
                Channel c = new Channel();
                c.name = name; c.url = u; c.logo = s.optString("favicon", "");
                c.id = s.optString("stationuuid", "");
                String tag = tags.split(",")[0].trim();
                c.cat = " Radio" + (tag.isEmpty() ? "" : " · " + tag);
                c.q = s.optInt("bitrate", 0) > 0 ? s.optInt("bitrate") + " kbps" : "";
                c.lang = s.optString("language", "").toLowerCase();
                out.add(c);
            }
        } else if (src.equals("ext:somafm")) {
            String[][] soma = {{"Groove Salad","groovesalad","Chill"},{"Sonic Universe","sonicuniverse","Jazz"},
                {"Secret Agent","secretagent","Lounge"},{"Fluid","fluid","Chill"},{"Lush","lush","Chill"},
                {"Drone Zone","dronezone","Ambient"},{"DEF CON Radio","defcon","Electronic"},
                {"Seven Inch Soul","seveninch","Soul"},{"Folk Forward","folkfwd","Folk"},
                {"Mission Control","missioncontrol","Ambient"},{"Vaporwaves","vaporwaves","Electronic"},
                {"Cliqhop IDM","cliqhop","Electronic"},{"Metal Detector","metal","Metal"},
                {"Poptron","poptron","Pop"},{"Indie Pop Rocks","indiepop","Indie"},
                {"Underground 80s","u80s","80s"},{"Illinois Street Lounge","illstreet","Lounge"},
                {"Covers","covers","Covers"},{"SF Police Scanner","scanner","Scanner"}};
            for (String[] s : soma) {
                Channel c = new Channel();
                c.name = "SomaFM — " + s[0]; c.id = s[1]; c.logo = ""; c.q = "";
                c.cat = " Radio · " + s[2]; c.lang = "english";
                c.url = "https://ice1.somafm.com/" + s[1] + "-128-mp3";
                out.add(c);
            }
        } else if (src.equals("ext:openmovies")) {
            String[][] films = {
                {"Big Buck Bunny (2008)","https://upload.wikimedia.org/wikipedia/commons/transcoded/c/c0/Big_Buck_Bunny_4K.webm/Big_Buck_Bunny_4K.webm.720p.vp9.webm","Animation · CC BY · Blender"},
                {"Sintel (2010)","https://upload.wikimedia.org/wikipedia/commons/transcoded/f/f1/Sintel_movie_4K.webm/Sintel_movie_4K.webm.720p.vp9.webm","Fantasy · CC BY · Blender"},
                {"Tears of Steel (2012)","https://upload.wikimedia.org/wikipedia/commons/transcoded/1/10/Tears_of_Steel_in_4k_-_Official_Blender_Foundation_release.webm/Tears_of_Steel_in_4k_-_Official_Blender_Foundation_release.webm.480p.vp9.webm","Sci-Fi · CC BY · Blender"},
                {"Elephants Dream (2006)","https://upload.wikimedia.org/wikipedia/commons/transcoded/a/a2/Elephants_Dream_%282006%29.webm/Elephants_Dream_%282006%29.webm.480p.vp9.webm","Animation · CC BY · Blender"},
                {"Sita Sings the Blues (2008)","https://archive.org/download/Sita_Sings_the_Blues/SITA_SINGS_MOVIE_ONLY.mp4","Animation · CC0 · Archive"},
                {"Nosferatu (1922)","https://archive.org/download/nosferatu_1922/nosferatu_1922.mp4","Silent Classic · Public Domain"}};
            for (String[] f : films) {
                Channel c = new Channel();
                c.name = f[0]; c.url = f[1]; c.cat = " " + f[2];
                c.logo = ""; c.q = "720p"; c.lang = "english";
                out.add(c);
            }
        }
        sourceCache.put(key, out);
        return out;
    }

    String[][] countryLangs(String src) {
        switch (src) {
            case "countries/in": case "ext:freetv-in":
                return new String[][]{{"hin","Hindi"},{"eng","English"},{"pan","Punjabi"},{"ben","Bengali"},
                    {"tam","Tamil"},{"tel","Telugu"},{"mar","Marathi"},{"guj","Gujarati"},{"mal","Malayalam"},
                    {"kan","Kannada"},{"urd","Urdu"},{"asm","Assamese"},{"ori","Odia"},{"bho","Bhojpuri"}};
            case "countries/pk": return new String[][]{{"urd","Urdu"},{"eng","English"},{"pan","Punjabi"},{"pus","Pashto"},{"snd","Sindhi"}};
            case "countries/bd": return new String[][]{{"ben","Bengali"},{"eng","English"}};
            case "countries/np": return new String[][]{{"nep","Nepali"},{"hin","Hindi"},{"eng","English"}};
            case "countries/lk": return new String[][]{{"sin","Sinhala"},{"tam","Tamil"},{"eng","English"}};
            case "countries/ae": return new String[][]{{"ara","Arabic"},{"eng","English"},{"hin","Hindi"},{"urd","Urdu"},{"mal","Malayalam"}};
            case "countries/sa": return new String[][]{{"ara","Arabic"},{"eng","English"},{"urd","Urdu"}};
            case "countries/uk": return new String[][]{{"eng","English"},{"hin","Hindi"},{"pan","Punjabi"},{"urd","Urdu"},{"ben","Bengali"}};
            case "countries/us": return new String[][]{{"eng","English"},{"spa","Spanish"},{"hin","Hindi"},{"zho","Chinese"}};
            case "countries/ca": return new String[][]{{"eng","English"},{"fra","French"},{"hin","Hindi"},{"pan","Punjabi"}};
            case "countries/au": return new String[][]{{"eng","English"},{"hin","Hindi"},{"zho","Chinese"},{"ara","Arabic"}};
            case "countries/de": return new String[][]{{"deu","German"},{"eng","English"},{"tur","Turkish"}};
            case "countries/fr": return new String[][]{{"fra","French"},{"eng","English"},{"ara","Arabic"}};
            case "countries/es": return new String[][]{{"spa","Spanish"},{"cat","Catalan"},{"eng","English"}};
            case "countries/it": return new String[][]{{"ita","Italian"},{"eng","English"}};
            case "countries/jp": return new String[][]{{"jpn","Japanese"},{"eng","English"}};
            case "countries/kr": return new String[][]{{"kor","Korean"},{"eng","English"}};
            case "countries/cn": return new String[][]{{"zho","Chinese"},{"eng","English"}};
            case "countries/ru": return new String[][]{{"rus","Russian"},{"eng","English"}};
            case "countries/br": return new String[][]{{"por","Portuguese"},{"eng","English"},{"spa","Spanish"}};
            case "countries/mx": return new String[][]{{"spa","Spanish"},{"eng","English"}};
            case "countries/tr": return new String[][]{{"tur","Turkish"},{"eng","English"},{"ara","Arabic"}};
            case "index": case "ext:freetv-world":
                return new String[][]{{"hin","Hindi"},{"eng","English"},{"urd","Urdu"},{"ara","Arabic"},
                    {"spa","Spanish"},{"fra","French"},{"deu","German"},{"por","Portuguese"},{"rus","Russian"},{"tur","Turkish"}};
            default: return null;
        }
    }

    String sourceLanguageName(String src) {
        if (src == null) return null;
        if (src.equals("ext:radio-hindi")) return "Hindi";
        if (!src.startsWith("languages/")) return null;
        switch (src.substring("languages/".length())) {
            case "hin": return "Hindi"; case "eng": return "English";
            case "urd": return "Urdu"; case "ben": return "Bengali";
            case "pan": return "Punjabi"; case "tam": return "Tamil";
            case "tel": return "Telugu"; case "mar": return "Marathi";
            case "guj": return "Gujarati"; case "mal": return "Malayalam";
            case "kan": return "Kannada"; case "ara": return "Arabic";
            case "spa": return "Spanish"; case "fra": return "French"; case "bho": return "Bhojpuri";
            default: return null;
        }
    }

    void updateLanguageOptions(String src) {
        langAvail.clear(); langKeep.clear(); langCode = "all"; langLabel = "All";
        String srcLang = sourceLanguageName(src);
        if (srcLang != null) {
            // Ye list khud usi bhasha ki hai — button par wahi dikhao, "All" nahi
            langLabel = srcLang;
            if (langBtn != null) langBtn.setText(" Language: " + srcLang);
            return;
        }
        if (langBtn != null) langBtn.setText(" Language: All");
        boolean hasLang = false;
        for (Channel c : baseAll) if (c.lang != null && !c.lang.isEmpty()) { hasLang = true; break; }
        if (hasLang) {
            Map<String, Integer> counts = new HashMap<>();
            for (Channel c : baseAll) {
                String l = c.lang == null ? "" : c.lang.split(",")[0].trim();
                if (!l.isEmpty()) counts.put(l, counts.getOrDefault(l, 0) + 1);
            }
            List<Map.Entry<String, Integer>> es = new ArrayList<>(counts.entrySet());
            es.sort((a, b) -> b.getValue() - a.getValue());
            for (Map.Entry<String, Integer> e : es)
                langAvail.add(new String[]{"lang:" + e.getKey(),
                        e.getKey().substring(0, 1).toUpperCase() + e.getKey().substring(1),
                        String.valueOf(e.getValue())});
            return;
        }
        String[][] cand = countryLangs(src);
        if (cand == null) return;
        if (langBtn != null) langBtn.setText(" Language: checking…");
        final List<Channel> base = new ArrayList<>(baseAll);
        final int gen = loadGen;
        pool.execute(() -> {
            List<String[]> avail = new ArrayList<>();
            Map<String, Set<String>> keep = new HashMap<>();
            for (String[] cl : cand) {
                try {
                    Set<String> set = langSetCache.get(cl[0]);
                    if (set == null) {
                        HttpURLConnection conn = (HttpURLConnection) new URL(
                                "https://iptv-org.github.io/iptv/languages/" + cl[0] + ".m3u").openConnection();
                        conn.setConnectTimeout(15000); conn.setReadTimeout(30000);
                        conn.setRequestProperty("User-Agent", "FreeLiveTV/2.0");
                        set = new HashSet<>();
                        for (Channel c : parse(conn.getInputStream())) {
                            set.add(c.url);
                            if (c.id != null && !c.id.isEmpty()) set.add("id:" + c.id);
                        }
                        langSetCache.put(cl[0], set);
                    }
                    // Strict language: Bhojpuri is its own language, never inside Hindi
                    Set<String> excl = new HashSet<>();
                    if (cl[0].equals("hin")) {
                        try {
                            Set<String> bho = langSetCache.get("bho");
                            if (bho == null) {
                                HttpURLConnection bc = (HttpURLConnection) new URL(
                                        "https://iptv-org.github.io/iptv/languages/bho.m3u").openConnection();
                                bc.setConnectTimeout(15000); bc.setReadTimeout(30000);
                                bc.setRequestProperty("User-Agent", "FreeLiveTV/2.0");
                                bho = new HashSet<>();
                                for (Channel c : parse(bc.getInputStream())) {
                                    bho.add(c.url);
                                    if (c.id != null && !c.id.isEmpty()) bho.add("id:" + c.id);
                                }
                                langSetCache.put("bho", bho);
                            }
                            excl = bho;
                        } catch (Exception ignored) {}
                    }
                    Set<String> k = new HashSet<>();
                    for (Channel c : base) {
                        if (excl.contains(c.url) || (c.id != null && excl.contains("id:" + c.id))) continue;
                        if (cl[0].equals("hin") && c.name.toLowerCase().contains("bhojpuri")) continue;
                        if (set.contains(c.url) || (c.id != null && set.contains("id:" + c.id))) k.add(c.url);
                    }
                    if (!k.isEmpty()) {
                        avail.add(new String[]{cl[0], cl[1], String.valueOf(k.size())});
                        keep.put(cl[0], k);
                    }
                } catch (Exception ignored) {}
            }
            avail.sort((a, b) -> Integer.parseInt(b[2]) - Integer.parseInt(a[2]));
            runOnUiThread(() -> {
                if (!src.equals(currentSource) || gen != loadGen) return;
                langAvail.clear(); langAvail.addAll(avail);
                langKeep.clear(); langKeep.putAll(keep);
                if (langBtn != null) langBtn.setText(" Language: All");
            });
        });
    }

    void showLanguageMenu() {
        if (langAvail.isEmpty()) {
            String srcLang = sourceLanguageName(currentSource);
            Toast.makeText(this, srcLang != null
                    ? "This whole list is already " + srcLang + " — pick a country list to change language"
                    : "This list has no language filter — choose a country list", Toast.LENGTH_LONG).show();
            return;
        }
        String[] items = new String[langAvail.size() + 1];
        items[0] = " All languages (" + baseAll.size() + ")";
        for (int i = 0; i < langAvail.size(); i++)
            items[i + 1] = " " + langAvail.get(i)[1] + " (" + langAvail.get(i)[2] + " channel)";
        new AlertDialog.Builder(this).setTitle(" Language — only available languages")
                .setItems(items, (d, w) -> {
                    if (w == 0) applyLanguage("all", "All");
                    else applyLanguage(langAvail.get(w - 1)[0], langAvail.get(w - 1)[1]);
                }).show();
    }

    void applyLanguage(String code, String label) {
        langCode = code; langLabel = label; cat = "All";
        prefs.edit().putString("cat", "All").apply();
        all.clear();
        if (code.equals("all")) all.addAll(baseAll);
        else if (code.startsWith("lang:")) {
            String l = code.substring(5);
            for (Channel c : baseAll)
                if (c.lang != null && c.lang.split(",")[0].trim().equals(l)) all.add(c);
        } else {
            Set<String> keep = langKeep.get(code);
            if (keep != null) {
                Set<String> seen = new HashSet<>();
                for (Channel c : baseAll)
                    if (keep.contains(c.url) && seen.add(c.name + "|" + c.url)) all.add(c);
            } // keep missing = language still loading; never show unfiltered list
        }
        if (langBtn != null) langBtn.setText(" Language: " + label);
        buildChips(); apply(); buildSuggestions();
        if (!code.equals("all"))
            Toast.makeText(this, " " + label + " — " + all.size() + " channels found", Toast.LENGTH_LONG).show();
    }

    void buildSuggestions() {
        if (suggRow == null) return;
        suggRow.removeAllViews();
        boolean suggOn = suggMode == 1 || (suggMode == 0
                && getResources().getConfiguration().smallestScreenWidthDp >= 600);
        boolean show = suggOn && !all.isEmpty() && !favOnly && !onlyAdult
                && (search == null || search.getText().toString().trim().isEmpty());
        if (suggTitle != null) suggTitle.setVisibility(show ? View.VISIBLE : View.GONE);
        if (!show) return;
        Set<String> history = prefs != null
                ? prefs.getStringSet("history", new HashSet<>()) : new HashSet<>();
        Map<String, Integer> favCats = new HashMap<>();
        for (Channel c : baseAll) if (favs.contains(c.url))
            favCats.put(c.cat, favCats.getOrDefault(c.cat, 0) + 1);
        List<Channel> scored = new ArrayList<>();
        for (Channel c : all)
            if (adultMode || !(c.cat + c.name).toLowerCase().matches(".*(adult|xxx).*")) scored.add(c);
        scored.sort((a, b) -> Integer.compare(suggScore(b, history, favCats), suggScore(a, history, favCats)));
        Set<String> seen = new HashSet<>();
        int added = 0;
        for (Channel c : scored) {
            if (added >= 12 || suggScore(c, history, favCats) <= -50) break;
            if (!seen.add(c.name.toLowerCase())) continue;
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(bg(CARD, 14, BORDER));
            card.setPadding(dp(12), dp(10), dp(12), dp(10));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(146), ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(10);
            card.setLayoutParams(lp);
            String icon = c.cat.toLowerCase().contains("radio") ? ""
                    : c.cat.contains("") ? "" : "";
            TextView t1 = tv(icon + " " + c.name, 14, TEXT, true);
            t1.setMaxLines(2);
            card.addView(t1);
            card.addView(tv(c.cat + (workingUrls.contains(c.url) ? " · Working" : ""), 11, MUTED, false));
            card.setOnClickListener(v -> { autoSkipCount = 0; play(c); });
            suggRow.addView(card);
            added++;
        }
        if (suggTitle != null) suggTitle.setVisibility(added >= 3 ? View.VISIBLE : View.GONE);
    }

    int suggScore(Channel c, Set<String> history, Map<String, Integer> favCats) {
        int s = 0;
        // Suggestions in your language first
        String pref = langCode;
        if (pref.equals("all")) {
            java.util.Map<String,String> m = new HashMap<>();
            m.put("hi","hin"); m.put("en","eng"); m.put("ur","urd"); m.put("bn","ben");
            m.put("pa","pan"); m.put("ta","tam"); m.put("te","tel"); m.put("mr","mar");
            m.put("gu","guj"); m.put("ml","mal"); m.put("kn","kan"); m.put("ar","ara");
            m.put("es","spa"); m.put("fr","fra"); m.put("de","deu");
            pref = m.getOrDefault(Locale.getDefault().getLanguage(), "eng");
        }
        Set<String> keep = langKeep.get(pref);
        if (keep != null && keep.contains(c.url)) s += 45;
        if (c.lang != null && !c.lang.isEmpty() && pref.equals("hin") && c.lang.contains("hindi")) s += 45;
        if (deadUrls.contains(c.url)) s -= 100;
        if (workingUrls.contains(c.url)) s += 30;
        if (favs.contains(c.url)) s += 50;
        if (history.contains(c.url)) s += 18;
        if (favCats.containsKey(c.cat)) s += Math.min(20, favCats.get(c.cat) * 6);
        if (c.cat.toLowerCase().contains("news")) s += 8;
        if (c.q.contains("720") || c.q.contains("1080") || c.q.contains("4K")) s += 6;
        if (current != null && c.url.equals(current.url)) s -= 60;
        return s;
    }

    void load(String src) {
        currentSource = src;
        loadGen++;
        langAvail.clear(); langKeep.clear(); langCode = "all"; langLabel = "All";
        if (langBtn != null) langBtn.setText(" Language: All");
        countTv.setText("Loading channels…");
        pool.execute(() -> {
            try {
                List<Channel> parsed = fetchSource(src);
                runOnUiThread(() -> {
                    if (!src.equals(currentSource)) return;
                    // Dedupe so counts always match this source only
                    List<Channel> clean = new ArrayList<>();
                    Set<String> seen = new HashSet<>();
                    for (Channel c : parsed) if (seen.add(c.name + "|" + c.url)) clean.add(c);
                    baseAll.clear(); baseAll.addAll(clean);
                    all.clear(); all.addAll(clean);
                    buildChips(); apply(); buildSuggestions();
                    updateLanguageOptions(src);
                    if (autoStartPending && !adultMode && current == null) {
                        autoStartPending = false;
                        Channel pick = pickRandomNews();
                        if (pick != null) {
                            status.setText(" Location: " + autoLocationLabel
                                    + " · Random news channel playing: " + pick.name
                                    + " — different every time, never fixed.");
                            play(pick);
                        } else {
                            nowName.setText("Pick a channel below ");
                            nowMeta.setText("Free-to-air live streams · No sign-up");
                        }
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    countTv.setText("Could not load channels. Check internet and reopen the app.");
                    if (autoStartPending) { autoStartPending = false;
                        nowName.setText("Pick a channel below ");
                        nowMeta.setText("Check your internet and reopen the app"); }
                });
            }
        });
    }

    List<Channel> parse(InputStream in) throws Exception {
        List<Channel> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        Pattern logoP = Pattern.compile("tvg-logo=\"([^\"]*)\"");
        Pattern idP = Pattern.compile("tvg-id=\"([^\"]*)\"");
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
                Matcher im = idP.matcher(line);
                cur.id = im.find() ? im.group(1) : "";
                int dot = cur.id.lastIndexOf('.');
                cur.country = dot >= 0 ? cur.id.substring(dot + 1).toUpperCase() : "";
                Matcher gm = groupP.matcher(line);
                cur.cat = gm.find() ? gm.group(1).split(";")[0].trim() : "General";
                if (cur.cat.isEmpty()) cur.cat = "General";
            } else if (cur != null && !line.trim().isEmpty() && !line.startsWith("#")) {
                cur.url = line.trim();
                if ((adultMode || !(cur.cat + " " + cur.name).toLowerCase().matches(".*(adult|xxx|18\\+).*"))
                        && seen.add(cur.name + "|" + cur.url)) out.add(cur);
                cur = null;
            }
        }
        r.close();
        return out;
    }


    /* ----------  Search dropdown suggestions ---------- */
    int qScore(Channel c, String q) {
        String n = c.name.toLowerCase();
        int s = 0;
        if (q.isEmpty()) {
            if (favs.contains(c.url)) s += 60;
            if (workingUrls.contains(c.url)) s += 40;
            if (c.cat.toLowerCase().contains("news")) s += 12;
        } else if (isAdultQuery(q)) {
            if (!isAdult(c)) return -999;
            s += 100;
            if (workingUrls.contains(c.url)) s += 22;
            if (favs.contains(c.url)) s += 16;
            if (c.q.contains("720") || c.q.contains("1080") || c.q.contains("4K")) s += 5;
        } else {
            if (n.equals(q)) s += 120;
            else if (n.startsWith(q)) s += 90;
            else {
                boolean word = false;
                for (String w : n.split("[^a-z0-9]+")) if (w.startsWith(q)) { word = true; break; }
                if (word) s += 65;
                else if (n.contains(q)) s += 45;
                else if (c.cat.toLowerCase().contains(q)) s += 18;
                else return -999;
            }
            if (workingUrls.contains(c.url)) s += 22;
            if (favs.contains(c.url)) s += 16;
            if (c.q.contains("720") || c.q.contains("1080") || c.q.contains("4K")) s += 5;
        }
        if (deadUrls.contains(c.url)) s -= 70;
        return s;
    }

    void hideQDrop() {
        if (qDrop != null) qDrop.setVisibility(View.GONE);
        if (qScroll != null) qScroll.setVisibility(View.GONE);
    }
    void positionQDrop() {
        if (qScroll == null || search == null || rootFrame == null) return;
        int[] loc = new int[2]; search.getLocationOnScreen(loc);
        int[] floc = new int[2]; rootFrame.getLocationOnScreen(floc);
        int searchTop = loc[1] - floc[1];
        int belowTop = searchTop + search.getHeight() + dp(4);
        // Keyboard khula ho to dikhai dene wali jagah chhoti ho jati hai —
        // dropdown keyboard ke peeche na chhupe, isliye visible frame se hisaab.
        android.graphics.Rect vis = new android.graphics.Rect();
        rootFrame.getWindowVisibleDisplayFrame(vis);
        int visibleBottom = vis.bottom - floc[1];
        if (visibleBottom <= 0 || visibleBottom > rootFrame.getHeight())
            visibleBottom = rootFrame.getHeight();
        int spaceBelow = visibleBottom - belowTop - dp(8);
        int spaceAbove = searchTop - dp(8);
        int want = dp(420);
        int h, top;
        if (spaceBelow >= dp(200) || spaceBelow >= spaceAbove) {
            h = Math.max(dp(120), Math.min(want, spaceBelow));
            top = belowTop;
        } else {
            // Neeche jagah nahi (keyboard) — search ke upar kholo, keyboard ke upar dikhega
            h = Math.max(dp(120), Math.min(want, spaceAbove));
            top = Math.max(dp(4), searchTop - h - dp(4));
        }
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                rootFrame.getWidth() - dp(24), h);
        lp.leftMargin = dp(12); lp.topMargin = top;
        qScroll.setLayoutParams(lp);
        qScroll.bringToFront();
    }


    void ensureAdultSearch() {
        if (!adultMode || adultLoading || !adultAll.isEmpty()) return;
        adultLoading = true;
        pool.execute(() -> {
            try {
                List<Channel> parsed = fetchSource("categories/xxx");
                runOnUiThread(() -> {
                    adultLoading = false;
                    if (!adultMode) { adultAll.clear(); return; }
                    adultAll.clear();
                    for (Channel c : parsed) if (isAdult(c)) adultAll.add(c);
                    buildChips(); apply();
                    if (qScroll != null && qScroll.getVisibility() == View.VISIBLE) showQDrop();
                });
            } catch (Exception e) { adultLoading = false; }
        });
    }

    void ensureGlobalSearch() {
        if (globalLoading || "index".equals(currentSource)) return;
        if (!globalAll.isEmpty() && globalAdultMode == adultMode) return;
        globalLoading = true;
        final boolean modeAtFetch = adultMode;
        pool.execute(() -> {
            try {
                List<Channel> parsed = fetchSource("index");
                runOnUiThread(() -> {
                    globalAll.clear(); globalAll.addAll(parsed);
                    globalAdultMode = modeAtFetch; globalLoading = false;
                    if (search != null && search.getText().toString().trim().length() >= 2) {
                        apply(); showQDrop();
                    }
                });
            } catch (Exception e) { globalLoading = false; }
        });
    }

    List<Channel> searchPool() {
        String q = search == null ? "" : search.getText().toString().trim();
        if (q.length() < 2 && !onlyAdult) return all;
        List<Channel> out = new ArrayList<>(all);
        Set<String> seen = new HashSet<>();
        for (Channel c : all) seen.add(c.url);
        if (q.length() >= 2) for (Channel c : globalAll) if (seen.add(c.url)) out.add(c);
        if (adultMode) for (Channel c : adultAll) if (seen.add(c.url)) out.add(c);
        return out;
    }

    void showQDrop() {
        if (qDrop == null || search == null) return;
        String q = search.getText().toString().trim().toLowerCase();
        if (q.length() >= 2) ensureGlobalSearch();
        if (adultMode && (onlyAdult || q.length() >= 2)) ensureAdultSearch();
        List<Channel> scored = new ArrayList<>();
        for (Channel c : searchPool()) {
            if (!adultMode && isAdult(c)) continue;
            if (onlyAdult && !isAdult(c)) continue;
            if (qScore(c, q) > -900) scored.add(c);
        }
        scored.sort((a, b) -> {
            int d = Integer.compare(qScore(b, q), qScore(a, q));
            return d != 0 ? d : a.name.compareToIgnoreCase(b.name);
        });
        qPicks.clear();
        Set<String> seen = new HashSet<>();
        for (Channel c : scored) {
            if (!seen.add(c.name.toLowerCase())) continue;
            qPicks.add(c);
            if (qPicks.size() >= 8) break;
        }
        qDrop.removeAllViews();
        TextView head = tv(q.isEmpty()
                ? "Favourite / working — tap to play directly"
                : (onlyAdult ? "Only 18+ — tap to play directly — " : "All countries — tap to play directly — ") + qPicks.size() + " suggestion", 11, MUTED, true);
        head.setPadding(dp(8), dp(4), dp(8), dp(6));
        qDrop.addView(head);
        if (qPicks.isEmpty()) {
            TextView e = tv((all.isEmpty() || adultLoading) ? "Loading channel list…"
                    : "No channel found. Try another name, or change country / language.", 13, MUTED, false);
            e.setPadding(dp(8), dp(4), dp(8), dp(8));
            qDrop.addView(e);
        }
        for (Channel c : qPicks) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(8), dp(8), dp(8), dp(8));
            row.setBackground(bg(Color.parseColor("#1A2242"), 10, 0));
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = dp(5);
            row.setLayoutParams(rlp);
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView nm = tv((isAdult(c) ? "18+  " : "") + c.name + (favs.contains(c.url) ? "  (Favourite)" : ""), 14, TEXT, true);
            nm.setSingleLine(true);
            nm.setEllipsize(android.text.TextUtils.TruncateAt.END);
            texts.addView(nm);
            String meta = c.cat + (c.country.length() == 2 ? " · " + c.country : "") + (c.q.isEmpty() ? "" : " · " + c.q)
                    + (workingUrls.contains(c.url) ? " · Working" : "")
                    + (deadUrls.contains(c.url) ? " · Offline" : "");
            TextView mt = tv(meta, 12, MUTED, false);
            mt.setSingleLine(true);
            mt.setEllipsize(android.text.TextUtils.TruncateAt.END);
            texts.addView(mt);
            row.addView(texts, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            TextView pl = tv("Play", 12, Color.WHITE, true); setIcon(pl, "play", Color.WHITE);
            pl.setBackground(bg(RED, 999, 0));
            pl.setPadding(dp(12), dp(6), dp(12), dp(6));
            row.addView(pl);
            row.setOnClickListener(v -> pickQ(c));
            qDrop.addView(row);
        }
        qDrop.setVisibility(View.VISIBLE);
        if (qScroll != null) { qScroll.setVisibility(View.VISIBLE); qScroll.scrollTo(0, 0); }
        positionQDrop();
        if (qScroll != null) {
            qScroll.post(this::positionQDrop);
            qScroll.postDelayed(this::positionQDrop, 250);
        }
    }

    void pickQ(Channel c) {
        qPicking = true;
        search.setText(c.name);
        search.setSelection(c.name.length());
        qPicking = false;
        hideQDrop();
        apply(); buildSuggestions();
        autoSkipCount = 0;
        play(c);
    }

    void buildChips() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Channel c : all) counts.put(c.cat, counts.getOrDefault(c.cat, 0) + 1);
        List<String> cats = new ArrayList<>(counts.keySet());
        cats.sort((a, b) -> counts.get(b) - counts.get(a));
        cats.add(0, "All");
        if (!cats.contains(cat)) cat = "All";
        chipsRow.removeAllViews();
        if (adultMode) {
            int adultCount = !adultAll.isEmpty() ? adultAll.size() : 0;
            if (adultCount == 0) for (Channel c : all) if (isAdult(c)) adultCount++;
            Button oa = new Button(this);
            oa.setText("Only 18+" + (adultCount > 0 ? "  " + adultCount : ""));
            oa.setSingleLine(true); oa.setMinWidth(0); oa.setMinimumWidth(0);
            oa.setTextSize(13); oa.setAllCaps(false);
            oa.setTextColor(Color.WHITE);
            oa.setBackground(bg(onlyAdult ? Color.parseColor("#BE123C") : CARD, 999,
                    onlyAdult ? Color.parseColor("#BE123C") : Color.parseColor("#7A1F33")));
            LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(42));
            olp.rightMargin = dp(8);
            oa.setLayoutParams(olp);
            oa.setPadding(dp(16), 0, dp(16), 0);
            oa.setOnClickListener(v -> {
                onlyAdult = !onlyAdult;
                if (onlyAdult) ensureAdultSearch();
                else if (search != null && search.getText().length() > 0) {
                    qPicking = true; search.setText(""); qPicking = false; hideQDrop();
                }
                buildChips(); apply(); buildSuggestions();
                if (qScroll != null && qScroll.getVisibility() == View.VISIBLE) showQDrop();
            });
            chipsRow.addView(oa);
        }
        for (String c : cats) {
            Button b = new Button(this);
            b.setText(c.equals("All") ? "All  " + all.size() : c + "  " + counts.get(c));
            b.setSingleLine(true); b.setMinWidth(0); b.setMinimumWidth(0);
            b.setTextSize(13); b.setAllCaps(false);
            b.setTextColor(c.equals(cat) && !onlyAdult ? Color.WHITE : TEXT);
            b.setBackground(bg(c.equals(cat) && !onlyAdult ? RED : CARD, 999, BORDER));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(42));
            lp.rightMargin = dp(8);
            b.setLayoutParams(lp);
            b.setPadding(dp(16), 0, dp(16), 0);
            b.setOnClickListener(v -> {
                onlyAdult = false; cat = c;
                prefs.edit().putString("cat", c).apply();
                if (search != null && search.getText().length() > 0) {
                    qPicking = true; search.setText(""); qPicking = false;
                }
                hideQDrop();
                buildChips(); apply(); buildSuggestions();
            });
            chipsRow.addView(b);
        }
    }

    void apply() {
        String q = search.getText().toString().trim().toLowerCase();
        if (q.length() >= 2) ensureGlobalSearch();
        if (adultMode && (onlyAdult || q.length() >= 2)) ensureAdultSearch();
        view.clear();
        boolean searching = !q.isEmpty();
        for (Channel c : searchPool()) {
            if (!adultMode && isAdult(c)) continue;
            if (onlyAdult && !isAdult(c)) continue;
            if (!searching && !onlyAdult && !cat.equals("All") && !c.cat.equals(cat)) continue;
            if (!searching && !onlyAdult && favOnly && !favs.contains(c.url)) continue;
            if (!searching && !onlyAdult && hdOnly && !(c.q.contains("720") || c.q.contains("1080") || c.q.contains("4K"))) continue;
            if (!q.isEmpty() && !(isAdultQuery(q) && isAdult(c))
                    && !c.name.toLowerCase().contains(q)
                    && !c.cat.toLowerCase().contains(q)) continue;
            view.add(c);
        }
        if (sortAz) view.sort((a, b) -> healthRank(a) != healthRank(b)
                ? healthRank(a) - healthRank(b) : a.name.compareToIgnoreCase(b.name));
        else view.sort((a, b) -> healthRank(a) - healthRank(b));
        countTv.setText(view.size() + " channels" + (onlyAdult ? " · Only 18+" : "") + (!q.isEmpty() ? " in all countries" : "") + (q.isEmpty() && favOnly ? " in favorites" : "")
                + (q.isEmpty() && !onlyAdult && !cat.equals("All") ? " · " + cat : "")
                + (!langCode.equals("all") ? " ·  " + langLabel : ""));
        adapter.notifyDataSetChanged();
        updateFilterBar();
    }

    void updateFilterBar() {
        if (filterBar == null) return;
        StringBuilder sb = new StringBuilder("Filters");
        if (sourceIdx >= 0 && sourceIdx < SOURCES.length) sb.append("  ·  ").append(SOURCES[sourceIdx][0].trim());
        if (!langCode.equals("all")) sb.append("  ·  ").append(langLabel);
        if (onlyAdult) sb.append("  ·  Only 18+"); else if (!cat.equals("All")) sb.append("  ·  ").append(cat);
        if (favOnly) sb.append("  ·  Favorites");
        String q = search == null ? "" : search.getText().toString().trim();
        if (!q.isEmpty()) sb.append("  ·  \u201C").append(q).append("\u201D");
        sb.append(filtersOpen ? "   \u25B2" : "   \u25BC");
        filterBar.setText(sb.toString());
    }

    static class Holder {
        LinearLayout row, texts; ImageView img; TextView name, meta, star;
    }

    class ChannelAdapter extends BaseAdapter {
        public int getCount() { return view.size(); }
        public Object getItem(int i) { return view.get(i); }
        public long getItemId(int i) { return i; }

        public View getView(int i, View convert, ViewGroup parent) {
            Channel c = view.get(i);
            Holder hd;
            if (convert != null && convert.getTag() instanceof Holder) {
                hd = (Holder) convert.getTag();
            } else {
                hd = new Holder();
                hd.row = new LinearLayout(MainActivity.this);
                hd.row.setOrientation(LinearLayout.HORIZONTAL);
                hd.row.setGravity(Gravity.CENTER_VERTICAL);
                hd.row.setPadding(dp(12), dp(10), dp(12), dp(10));
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp.setMargins(dp(12), dp(5), dp(12), dp(5));
                hd.row.setLayoutParams(rlp);
                hd.img = new ImageView(MainActivity.this);
                hd.img.setBackground(bg(Color.WHITE, 10, 0));
                hd.img.setPadding(dp(5), dp(5), dp(5), dp(5));
                hd.img.setScaleType(ImageView.ScaleType.FIT_CENTER);
                hd.row.addView(hd.img, new LinearLayout.LayoutParams(dp(64), dp(52)));
                hd.texts = new LinearLayout(MainActivity.this);
                hd.texts.setOrientation(LinearLayout.VERTICAL);
                hd.texts.setPadding(dp(12), 0, 0, 0);
                hd.name = tv("", 15, TEXT, true);
                hd.meta = tv("", 12, MUTED, false);
                hd.texts.addView(hd.name);
                hd.texts.addView(hd.meta);
                hd.row.addView(hd.texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
                hd.star = tv("", 18, GOLD, true); setIcon(hd.star, "star", GOLD);
                hd.row.addView(hd.star);
                TextView hdPlay = tv("", 15, Color.parseColor("#FF6B73"), true); setIcon(hdPlay, "play", Color.parseColor("#FF6B73")); hd.row.addView(hdPlay);
                hd.row.setTag(hd);
            }
            hd.row.setBackground(bg(current != null && current.url.equals(c.url)
                    ? Color.parseColor("#2A1220") : CARD, 14, BORDER));
            String icon = c.cat.toLowerCase().contains("radio") ? " "
                    : c.cat.contains("") ? " " : "";
            hd.name.setText((isAdult(c) ? "18+  " : "") + icon + c.name);
            hd.meta.setText((isAdult(c) ? "18+ · " : "") + c.cat + (c.q.isEmpty() ? "" : " · " + c.q)
                    + (workingUrls.contains(c.url) ? " · Working"
                    : deadUrls.contains(c.url) ? " · Offline" : ""));
            hd.star.setVisibility(favs.contains(c.url) ? View.VISIBLE : View.GONE);
            loadLogo(c.logo, hd.img);
            return hd.row;
        }
    }

    void loadLogo(String url, ImageView img) {
        img.setImageBitmap(null);
        if (url == null || url.isEmpty()) return;
        Bitmap cached = logoCache.get(url);
        if (cached != null) { img.setImageBitmap(cached); return; }
        img.setTag(url);
        if (!logoLoading.add(url)) return;
        pool.execute(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
                conn.setConnectTimeout(8000); conn.setReadTimeout(8000);
                byte[] data; try (java.io.InputStream in = conn.getInputStream()) { data = in.readAllBytes(); }
                BitmapFactory.Options o = new BitmapFactory.Options(); o.inJustDecodeBounds = true;
                BitmapFactory.decodeByteArray(data, 0, data.length, o);
                o.inSampleSize = 1;
                while (o.outWidth / (o.inSampleSize * 2) >= 160) o.inSampleSize *= 2;
                o.inJustDecodeBounds = false;
                Bitmap bmp = BitmapFactory.decodeByteArray(data, 0, data.length, o);
                if (bmp != null) {
                    synchronized (logoCache) {
                        if (logoCache.size() > 80) logoCache.clear();
                        logoCache.put(url, bmp);
                    }
                    runOnUiThread(() -> { if (url.equals(img.getTag())) img.setImageBitmap(bmp); });
                }
            } catch (Exception ignored) {
            } finally { logoLoading.remove(url); }
        });
    }

    boolean pausedInBackground;
    @Override protected void onStop() {
        super.onStop();
        if (!inPip && mp != null) {
            try { if (mp.isPlaying()) { mp.pause(); pausedInBackground = true; } } catch (Exception ignored) {}
        }
    }
    @Override protected void onStart() {
        super.onStart();
        if (pausedInBackground && mp != null) {
            pausedInBackground = false;
            try { mp.start(); } catch (Exception ignored) {}
        }
    }

    @Override protected void onDestroy() {
        if (pipReceiver != null) { try { unregisterReceiver(pipReceiver); } catch (Exception ignored) {} }
        trOn = false;
        if (recognizer != null) { try { recognizer.destroy(); } catch (Exception ignored) {} }
        if (tts != null) { try { tts.stop(); tts.shutdown(); } catch (Exception ignored) {} }
        super.onDestroy();
    }
}
