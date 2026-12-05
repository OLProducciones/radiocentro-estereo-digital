package com.radiocentroestereodigital.app;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.PowerManager;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
import android.content.res.AssetFileDescriptor;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity {
  // ===== Configuración =====
  // Enlace del stream de la emisora. Pendiente: poner aquí el enlace que dé el usuario.
  static final String STREAM_URL = "https://stream.zeno.fm/z3h4kaa6n98uv";
  static final String NAME = "Radiocentro Estéreo Digital";
  static final String SLOGAN = "La radio que cruza fronteras";
  static final String JINGLE_TEXT = "Bienvenido a Radio Centro Stéreo Digital, la radio que cruza fronteras. Dale Play.";
  static final String[] REFL = {
    "Cada día es una página en blanco; escribe algo amable.",
    "La música no pide permiso para llegar al corazón.",
    "Escuchar con atención es una forma de querer.",
    "Lo pequeño, repetido con cariño, se vuelve grande.",
    "Hoy puedes ser la voz que alguien necesitaba oír.",
    "El silencio también es parte de la canción.",
    "Sembrar paciencia hoy da paz mañana.",
    "Una palabra buena viaja más lejos que una antena.",
    "No tienes que verlo todo para avanzar con rumbo.",
    "La constancia suena mejor que la prisa.",
    "Compartir lo que sabes multiplica lo que tienes.",
    "Cada error enseña algo que ningún acierto muestra.",
    "Ayudar sin ruido es de las mejores músicas.",
    "La calma se practica, como un instrumento.",
    "Hoy es buen día para agradecer algo pequeño.",
    "Quien escucha con respeto construye puentes.",
    "La alegría compartida crece, como las ondas de una radio.",
    "Un paso firme vale más que cien promesas.",
    "Habla con claridad y escucha con paciencia.",
    "Lo que haces con amor deja eco.",
    "El esfuerzo de hoy es la tranquilidad de mañana.",
    "No compares tu camino; cada voz tiene su tono.",
    "Una sonrisa se oye aunque no se vea.",
    "Aprender es una forma de rejuvenecer.",
    "Cuida tus palabras; son semillas.",
    "La esperanza también se transmite en onda.",
    "Haz tu parte y deja que el resto fluya.",
    "Los buenos amigos son como las buenas canciones: se quedan.",
    "Respira hondo; el mundo no se acaba en este minuto.",
    "La generosidad no tiene volumen, pero se nota.",
    "Hoy puedes empezar de nuevo, sin pedir permiso.",
    "Lo importante muchas veces se dice bajito.",
    "Una mente curiosa nunca está sola.",
    "Dar las gracias abre más puertas que exigir.",
    "La disciplina es el ritmo de los sueños.",
    "Cada mañana trae una frecuencia nueva para sintonizar.",
    "Quien comparte alegría, la recibe de vuelta.",
    "Escucha lo que te hace bien y regálalo.",
    "Un buen día se construye con pequeñas decisiones.",
    "Tu voz importa; úsala para sumar."};

  // Jingle: si existe el archivo assets/jingle.mp3 se reproduce; si no, se dice la frase.

  MediaPlayer mp, jingle; boolean prepared = false, wantPlay = false;
  void setBg(View v, int art, int[] g) { if (art != 0) { android.graphics.drawable.BitmapDrawable d = (android.graphics.drawable.BitmapDrawable) getResources().getDrawable(art); d.setGravity(Gravity.FILL); v.setBackground(d); } else v.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, g)); }
  TextView status; TextToSpeech tts; SharedPreferences prefs; Handler h = new Handler();
  Button toggle; int retries = 0; String spoken = "";

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    prefs = getSharedPreferences("rc", 0);
    setVolumeControlStream(AudioManager.STREAM_MUSIC);
    ScrollView sv = new ScrollView(this); sv.setFillViewport(true);
    final int[] ART = {0,0,0,0,0,0,R.drawable.bg_7,R.drawable.bg_8,R.drawable.bg_9,R.drawable.bg_10,R.drawable.bg_11,R.drawable.bg_12};
    final int[][] BG = {{0xFF0D1B3E,0xFF1A3A6B},{0xFF000000,0xFF1C1C1C},{0xFF0B3D2E,0xFF14213D},{0xFF3B0A1A,0xFF1A0A2E},{0xFF4A1500,0xFF1F1030},{0xFF123524,0xFF5A1010},{0,0},{0,0},{0,0},{0,0},{0,0},{0,0}};
    final String[] BGN = {"Azul noche","Negro","Verde selva","Vino y morado","Atardecer oscuro","Verde y rojo de México","Ondas de sonido","Ondas de radio al atardecer","Luces de escenario","Micrófono dorado","Ecualizador de colores","Luces de México"};
    final int[] bgi = {Math.min(prefs.getInt("bg", 0), BG.length - 1)};
    setBg(sv, ART[bgi[0]], BG[bgi[0]]);
    LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(32, 32, 32, 32); root.setGravity(Gravity.CENTER_HORIZONTAL);
    sv.addView(root); setContentView(sv);
    root.setFocusableInTouchMode(true); root.requestFocus();

    ImageView logo = new ImageView(this); logo.setImageResource(R.drawable.logo); logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
    logo.setContentDescription("Logo de Radio Centro Stéreo Digital: círculo con un micrófono dorado antiguo sobre fondo rojo, anillo azul con el nombre Radio Centro Stéreo Digital y el lema La radio que cruza fronteras, y el texto pequeño Villahermosa, Tabasco, México.");
    logo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(420, 420); lp.bottomMargin = 16; root.addView(logo, lp);

    TextView name = new TextView(this); name.setText(NAME); name.setTextSize(28); name.setTypeface(Typeface.DEFAULT_BOLD); name.setTextColor(Color.WHITE); name.setGravity(Gravity.CENTER); name.setAccessibilityHeading(true); root.addView(name);
    TextView slogan = new TextView(this); slogan.setText(SLOGAN); slogan.setTextSize(20); slogan.setTextColor(Color.WHITE); slogan.setGravity(Gravity.CENTER); slogan.setPadding(0, 6, 0, 24); root.addView(slogan);

    ImageView flag = new ImageView(this); flag.setImageResource(R.drawable.flag_mx); flag.setScaleType(ImageView.ScaleType.FIT_CENTER);
    flag.setContentDescription("Bandera de México: tres franjas verticales, verde, blanca y roja, con el Escudo Nacional al centro: un águila real parada sobre un nopal, devorando una serpiente.");
    flag.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
    LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(420, 240); flp.bottomMargin = 8; root.addView(flag, flp);
    TextView fcap = new TextView(this); fcap.setText("Villahermosa, Tabasco, México"); fcap.setTextSize(18); fcap.setTextColor(Color.WHITE); fcap.setGravity(Gravity.CENTER); fcap.setPadding(0, 0, 0, 24); root.addView(fcap);

    status = new TextView(this); status.setText("Listo. Toca Reproducir para escuchar en vivo."); status.setTextSize(20); status.setTextColor(Color.WHITE); status.setGravity(Gravity.CENTER);
    status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE); root.addView(status);

    toggle = big("Reproducir", 0xFF2E7D32, v -> play()); root.addView(toggle);
    root.addView(big("Pausar", 0xFFBF360C, v -> pause()));
    Button jb = big("Jingle al abrir: " + (prefs.getBoolean("jingle", true) ? "activado" : "apagado") + ". Toca para cambiar", 0xFF455A64, null);
    jb.setOnClickListener(v -> { boolean on = !prefs.getBoolean("jingle", true); prefs.edit().putBoolean("jingle", on).apply();
      jb.setText("Jingle al abrir: " + (on ? "activado" : "apagado") + ". Toca para cambiar"); say(on ? "Jingle al abrir activado." : "Jingle al abrir apagado."); });
    root.addView(jb);
    Button rb = big("Reflexión al abrir: " + (prefs.getBoolean("refl", true) ? "activada" : "apagada") + ". Toca para cambiar", 0xFF455A64, null);
    rb.setOnClickListener(v -> { boolean on = !prefs.getBoolean("refl", true); prefs.edit().putBoolean("refl", on).apply();
      rb.setText("Reflexión al abrir: " + (on ? "activada" : "apagada") + ". Toca para cambiar"); say(on ? "Reflexión al abrir activada. Se oirá la próxima vez que abras la app." : "Reflexión al abrir apagada."); });
    root.addView(rb);
    Button bb = big("Fondo: " + BGN[bgi[0]] + ". Toca para cambiar", 0xFF455A64, null);
    bb.setOnClickListener(v -> { bgi[0] = (bgi[0] + 1) % BG.length; prefs.edit().putInt("bg", bgi[0]).apply();
      setBg(sv, ART[bgi[0]], BG[bgi[0]]);
      bb.setText("Fondo: " + BGN[bgi[0]] + ". Toca para cambiar"); say("Fondo " + BGN[bgi[0]] + "."); });
    root.addView(bb);
    root.addView(big("Facebook de Radiocentro Estéreo Digital", 0xFF1565C0, v -> {
      try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com/share/1Cb3zQDqg3/"))); say("Abriendo la página de Facebook de Radiocentro Estéreo Digital."); }
      catch (Exception e) { say("No se pudo abrir Facebook. Revisa que tengas un navegador o la app de Facebook."); } }));
    TextView note = new TextView(this); note.setText("El volumen se cambia con los botones de volumen del teléfono."); note.setTextSize(16); note.setTextColor(Color.WHITE); note.setPadding(0, 16, 0, 0); root.addView(note);

    sv.setOnApplyWindowInsetsListener((v, ins) -> { v.setPadding(ins.getSystemWindowInsetLeft(), ins.getSystemWindowInsetTop(), ins.getSystemWindowInsetRight(), ins.getSystemWindowInsetBottom()); return ins; });
    if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 5);
    spoken = JINGLE_TEXT;
    if (prefs.getBoolean("refl", true)) {
      int last = prefs.getInt("lastRefl", -1), k; do { k = new java.util.Random().nextInt(REFL.length); } while (k == last && REFL.length > 1);
      prefs.edit().putInt("lastRefl", k).apply();
      TextView rv = new TextView(this); rv.setText("Reflexión: " + REFL[k]); rv.setTextSize(18); rv.setTextColor(Color.WHITE); rv.setGravity(Gravity.CENTER); rv.setPadding(0, 24, 0, 8);
      root.addView(rv, 4); spoken = JINGLE_TEXT + " Reflexión: " + REFL[k];
    }
    if (prefs.getBoolean("jingle", true)) openingJingle(); else say(spoken);
  }

  Button big(String t, int color, View.OnClickListener l) {
    Button b = new Button(this); b.setText(t); b.setTextSize(24); b.setAllCaps(false); b.setTextColor(Color.WHITE); b.setBackgroundColor(color); b.setMinHeight(190); b.setOnClickListener(l);
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = 20; b.setLayoutParams(p); return b;
  }
  void say(String s) { status.setText(s); status.announceForAccessibility(s); }

  void openingJingle() {
    try {
      AssetFileDescriptor fd = getAssets().openFd("jingle.mp3");
      jingle = new MediaPlayer(); jingle.setDataSource(fd.getFileDescriptor(), fd.getStartOffset(), fd.getLength()); fd.close();
      jingle.setOnCompletionListener(m -> { m.release(); jingle = null; });
      jingle.prepare(); jingle.start(); status.setText(NAME + ". " + SLOGAN); return;
    } catch (Exception e) { jingle = null; }
    AccessibilityManager am = (AccessibilityManager) getSystemService(ACCESSIBILITY_SERVICE);
    final String say = spoken; status.setText(say);
    if (am != null && am.isEnabled() && am.isTouchExplorationEnabled()) status.announceForAccessibility(say);
    else tts = new TextToSpeech(this, st -> { if (st == TextToSpeech.SUCCESS) { tts.setLanguage(new Locale("es")); tts.speak(say, TextToSpeech.QUEUE_FLUSH, null, "j"); } });
  }

  void play() {
    if (STREAM_URL.isEmpty()) { say("El enlace de la emisora todavía no está configurado."); return; }
    if (mp != null && prepared) { if (!mp.isPlaying()) mp.start(); wantPlay = true; say("En vivo, reproduciendo " + NAME); return; }
    wantPlay = true; connect();
  }
  android.media.AudioFocusRequest focusReq;
  void getFocus() { try { AudioManager am = (AudioManager) getSystemService(AUDIO_SERVICE);
    focusReq = new android.media.AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN).setAudioAttributes(new android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_MEDIA).setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC).build())
      .setOnAudioFocusChangeListener(c -> { if (c == AudioManager.AUDIOFOCUS_LOSS || c == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) h.post(() -> { try { if (mp != null && prepared && mp.isPlaying()) { mp.pause(); wantPlay = false; say("En pausa, otra app usa el audio. Toca Reproducir para volver."); } } catch (Exception e) {} }); }).build();
    am.requestAudioFocus(focusReq); } catch (Exception e) {} }
  void connect() {
    try { if (mp != null) mp.release(); } catch (Exception e) {}
    prepared = false; mp = new MediaPlayer(); mp.setAudioAttributes(new android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_MEDIA).setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC).build()); getFocus(); mp.setWakeMode(this, PowerManager.PARTIAL_WAKE_LOCK);
    say("Conectando con " + NAME + "…");
    try { Intent si = new Intent(this, KeepAliveService.class); if (Build.VERSION.SDK_INT >= 26) startForegroundService(si); else startService(si); } catch (Exception e) {}
    try {
      mp.setDataSource(this, Uri.parse(STREAM_URL));
      mp.setOnPreparedListener(m -> { prepared = true; retries = 0; if (wantPlay) { m.start(); say("En vivo, reproduciendo " + NAME); } });
      mp.setOnErrorListener((m, w, e) -> { prepared = false;
        if (wantPlay && retries < 3) { retries++; say("Se cortó la señal. Reintentando, intento " + retries + " de 3."); h.postDelayed(this::connect, 2000); }
        else { say("No se pudo conectar con la emisora. Revisa tu internet y toca Reproducir."); wantPlay = false; } return true; });
      mp.prepareAsync();
    } catch (Exception e) { say("No se pudo abrir la emisora: " + e.getMessage()); }
  }
  void pause() {
    if (mp != null && prepared && mp.isPlaying()) { mp.pause(); wantPlay = false; say("En pausa"); }
    else if (wantPlay) { wantPlay = false; try { if (mp != null) mp.release(); } catch (Exception e) {} mp = null; prepared = false; say("Conexión cancelada"); }
    else say("No se está reproduciendo nada");
  }

  @Override protected void onDestroy() { super.onDestroy();
    if (isFinishing()) { stopService(new Intent(this, KeepAliveService.class)); if (mp != null) mp.release(); if (jingle != null) jingle.release(); if (tts != null) tts.shutdown(); } }
}
