# Free Live TV 📺

Watch **free-to-air live TV channels** directly in the browser or Android app — News, Entertainment,
Movies, Music, Sports, Kids, Religious and more. No sign-up, no payment.

- **Website:** https://bhatijidev.github.io/free-live-tv/
- **Android app:** `FreeLiveTV-debug.apk` (build with `python3 build.py`)

## Features
- 800+ Indian channels by default (plus Hindi, Pakistan, Bangladesh, Nepal, Sri Lanka, UAE, UK, USA,
  world categories, and the full world list)
- Category chips with counts, instant search
- ★ Favorites (saved on your device), long-press in app to favorite
- HLS player on web (hls.js) with mini-player (Picture-in-Picture); native player in the app,
  fullscreen landscape mode
- Channel logos, quality badges (720p/1080p)

## How it works
Channel lists are fetched live from the public
[iptv-org](https://github.com/iptv-org/iptv) collection
(`https://iptv-org.github.io/iptv/countries/in.m3u` etc.), so channels stay updated automatically.
Playback is **directly from each broadcaster's own server**.

## Copyright note
This project does **not** host, store, or re-stream any video, and contains no pirated content.
It only plays publicly available, free-to-air streams listed by iptv-org. All channel names and
logos belong to their respective owners. Some streams may be offline, region-locked, or blocked
by the broadcaster in a web browser (the Android app plays more streams). Rights holders who want
a stream removed should raise it with the iptv-org project / the stream host, so it is removed at
the source for everyone.

Made with ❤️ from India

## Controls (v1.1)
- **Quality control:** Auto / manual quality (1080p, 720p, 480p…) on web, resolution shown in app
- **Audio enhancer:** Voice Clear, Bass Boost, Extra Loud, Night presets; volume boost up to 250%,
  bass/treble sliders and compressor on web; equalizer + bass boost + loudness in app
- **Picture filters:** Vivid, Cinema, Sports, Night/Eye-care, Black & White
- **Deep Edit panel:** brightness, contrast, saturation, hue, warmth sliders — saved on device
- **More:** prev/next channel, speed, fit/fill/stretch, screenshot, sleep timer, share link,
  live stats (resolution/bandwidth/buffer), keyboard shortcuts (←/→/F/M), HD-only filter, sort A–Z/HD
- **Mobile gestures:** swipe up/down on the **left side** of the video for brightness, on the **right side** for volume up to **200%** (indicator shows in the middle)
- **Double-tap seek:** left side double-tap = back, right side = forward; seconds set in Deep Edit / app Seek button (5/10/20/30/custom). Live channels only seek as far as their buffer/DVR allows
- **Live translator (caption + voice):** 🌐 Live Translate — captions from channel subtitles when available, otherwise speech recognition via the device microphone (keep speaker near mic; headphones won't work), translated on screen, with optional TTS voice that ducks the original audio. Support varies by browser/device/channel; YouTube-grade dubbing needs a server
- **Clean main controls + ⚙ Settings (v1.7):** only main controls stay outside (Prev/Next + Quality;
  search/source/favorites on web). Everything setting-related — speed, screen/aspect, picture,
  audio, screenshot, sleep, share, stats, sort, HD-only, 18+, Deep Edit, double-tap seek,
  Live Translate — lives inside the **⚙ Settings** button at the top. All settings are saved
  locally (browser localStorage / app SharedPreferences) and restored on load; if nothing is
  saved (or saved data is invalid), defaults are used. "Reset all settings" restores defaults
  while keeping favorites and channel history.
- **Auto-start random news (v1.8):** on first open the player no longer waits on
  "Select a channel" — it detects the viewer's location from the device timezone +
  language/region (no permission prompt), loads that country's list, and auto-plays a
  **random news channel** from it. It is dynamic, not a fixed channel: working channels
  are preferred, offline ones and the previously played channel are avoided when possible.
  If the user has saved a source in Settings, that saved source is respected. On the web,
  browsers may block sound on autoplay, so it starts muted with a "tap for sound" note.
- **Controller CC + Translator, Settings popup (v1.9):** the YouTube-style overlay controller
  now has clearly labelled **CC Subtitle** (one-tap captions on/off, red underline / ● when on)
  and **🌐 Translate** buttons next to Fit/Quality, on web and in the app. 🌐 opens a small
  popup right on the video — Subtitle (CC) on/off, translated voice on/off, channel language,
  and "kis bhasha me chahiye" (target language) — no need to open Settings. Keyboard: `C` =
  subtitle, `T` = translator. The **⚙ Settings** button now opens a **popup** over the page
  (web) like the app's dialog, with a clear "✕ Close — Band karo" button; clicking outside
  the popup or pressing Esc also closes it.
- **More legal free sources + language filter + best suggestions (v2.0):** new clearly-labelled
  sources in the source list — 📺 Free-TV India/World (Free-TV/IPTV GitHub project), 📻 Radio
  India/Hindi/World Top (Radio Browser), 🎵 SomaFM music radio, 🎬 Open Movies (Blender,
  Creative Commons, via Wikimedia Commons) and 🎬 Free Films (public-domain, Internet Archive),
  plus more iptv-org categories (Education, Religious, Business, Classic, Family, Lifestyle,
  Outdoor, Weather, Legislative, Shopping) and language TV lists. **Language filter:** next to
  the source list, 🌐 Language shows only the languages that actually have channels in the
  selected country's list, with counts (e.g. India → Hindi/English/Punjabi… as available);
  radio lists use the station's own language data. **⭐ Best Suggestions:** a row of picks
  scored by working/favorite/history/news/HD, with offline channels pushed back. **Ultra
  smooth/fast:** playlist + language results are cached, search uses a prebuilt index, cards
  use content-visibility, the app list recycles rows (ViewHolder), and radio/movie files play
  directly in the native player.
- **Legal safe:** only public, free streams are listed. This project does **not** host, store,
  proxy or re-stream anything — playback is direct from the broadcaster/host server, with no
  paywall/login/DRM bypass. Disclaimer + takedown note live in ⚙ Settings and the footer:
  rights holders should raise removal with the source project/host (so it is removed at the
  source for everyone) and tell us via a GitHub issue, and we will remove it from our list.
  The 18+ section stays separate, hidden and locked by default, opening only after age
  confirmation (optional PIN); adult channels are filtered out of every other source,
  including suggestions and radio.
