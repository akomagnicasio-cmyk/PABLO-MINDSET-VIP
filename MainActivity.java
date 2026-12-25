package com.pablomindset.vip;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.content.res.ColorStateList;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.security.MessageDigest;

public class MainActivity extends Activity {
    private static final int NAVY = Color.rgb(7,22,41);
    private static final int PANEL = Color.rgb(19,43,65);
    private static final int GOLD = Color.rgb(224,184,96);
    private static final int WHITE = Color.WHITE;
    private static final String AFFILIATE = "https://reffpa.com/L?tag=d_3739660m_1573c_1034990635&site=3739660&ad=1573";
    // WhatsApp group URL supplied earlier in the conversation.
    private static final String WHATSAPP = "https://chat.whatsapp.com/KNJOylxtYPdHieXtq13m0k?s=cl&p=a&mlu=4&ilr=4";
    private android.content.SharedPreferences prefs;
    private LinearLayout page;
    private boolean admin = false;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("pablo_vip_local", MODE_PRIVATE);
        getWindow().setStatusBarColor(NAVY);
        getWindow().setNavigationBarColor(NAVY);
        showHome();
        requestNotificationPermission();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 55);
        }
    }

    private TextView label(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setPadding(0, 7, 0, 7);
        return t;
    }

    private void base(String subtitle) {
        ScrollView scroll = new ScrollView(this);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(20, 22, 20, 28);
        page.setBackgroundColor(NAVY);
        scroll.addView(page);
        setContentView(scroll);

        TextView brand = label("PABLO MINDSET", 25, WHITE, true);
        brand.setGravity(Gravity.CENTER);
        page.addView(brand);
        TextView vip = label("VIP  •  CODE PROMO CAZ7", 14, GOLD, true);
        vip.setGravity(Gravity.CENTER);
        page.addView(vip);
        TextView sub = label(subtitle, 14, Color.LTGRAY, false);
        sub.setGravity(Gravity.CENTER);
        page.addView(sub);
        View line = new View(this);
        line.setBackgroundColor(GOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 1);
        lp.setMargins(0, 14, 0, 14);
        page.addView(line, lp);
    }

    private void addText(String s, int size, int color, boolean bold) {
        page.addView(label(s, size, color, bold));
    }

    private EditText edit(String hint, boolean phone) {
        EditText e = new EditText(this);
        e.setSingleLine(!phone);
        e.setHint(hint);
        e.setTextColor(WHITE);
        e.setHintTextColor(Color.LTGRAY);
        e.setPadding(12, 8, 12, 8);
        e.setBackgroundTintList(ColorStateList.valueOf(GOLD));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 5, 0, 8);
        page.addView(e, p);
        return e;
    }

    private void button(String s, Runnable r) {
        Button b = new Button(this);
        b.setText(s); b.setTextColor(NAVY); b.setTextSize(14); b.setAllCaps(false);
        b.setBackgroundTintList(ColorStateList.valueOf(GOLD));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 6, 0, 6);
        page.addView(b, p);
        b.setOnClickListener(v -> r.run());
    }

    private void secondary(String s, Runnable r) {
        Button b = new Button(this);
        b.setText(s); b.setTextColor(WHITE); b.setTextSize(13); b.setAllCaps(false);
        b.setBackgroundTintList(ColorStateList.valueOf(PANEL));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 4, 0, 4);
        page.addView(b, p);
        b.setOnClickListener(v -> r.run());
    }

    private void hideKeyboard() {
        try {
            ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(page.getWindowToken(), 0);
        } catch (Exception ignored) {}
    }

    private String hash(String value) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(value.getBytes("UTF-8"));
            StringBuilder out = new StringBuilder();
            for (byte b : bytes) out.append(String.format("%02x", b));
            return out.toString();
        } catch (Exception e) { return ""; }
    }

    private JSONArray readArray(String key) {
        try { return new JSONArray(prefs.getString(key, "[]")); }
        catch (Exception e) { return new JSONArray(); }
    }

    private void saveArray(String key, JSONArray a) {
        prefs.edit().putString(key, a.toString()).apply();
    }

    private void showHome() {
        admin = false;
        base("Pronostics football • Analyses • Communauté");
        addText("Bienvenue dans ton espace pronostics.", 19, WHITE, true);
        addText("Consulte les sélections gratuites, découvre l'espace VIP et retrouve la communauté.", 14, Color.LTGRAY, false);
        button("PRONOSTICS GRATUITS", () -> showPredictions(false));
        button("ESPACE VIP", this::showVip);
        button("S'INSCRIRE AVEC LE CODE CAZ7", () -> open(AFFILIATE));
        button("REJOINDRE LE GROUPE WHATSAPP", () -> open(WHATSAPP));
        secondary("ESPACE ADMINISTRATEUR", this::adminLogin);
        addText("Code promo : CAZ7", 16, GOLD, true);
        addText("Les pronostics comportent des risques et ne garantissent aucun gain. Cette application ne reçoit aucun dépôt et ne place aucun pari.", 12, Color.LTGRAY, false);
    }

    private void open(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
        catch (Exception e) { Toast.makeText(this, "Lien impossible à ouvrir.", Toast.LENGTH_LONG).show(); }
    }

    private void adminLogin() {
        base("CONNEXION ADMINISTRATEUR");
        addText("Compte : PABLO MINDSET", 16, WHITE, true);
        boolean setup = !prefs.contains("admin_hash");
        if (setup) addText("Première ouverture : crée un nouveau mot de passe administrateur ici. Ne réutilise pas un mot de passe déjà partagé.", 13, GOLD, false);
        EditText pass = edit(setup ? "Créer un nouveau mot de passe" : "Mot de passe administrateur", false);
        pass.setInputType(129);
        button(setup ? "CRÉER LE COMPTE ADMIN" : "SE CONNECTER", () -> {
            String value = pass.getText().toString();
            if (value.length() < 10) {
                Toast.makeText(this, "Choisis un mot de passe d'au moins 10 caractères.", Toast.LENGTH_LONG).show();
                return;
            }
            if (setup) {
                prefs.edit().putString("admin_hash", hash(value)).apply();
                admin = true; showAdmin();
            } else if (hash(value).equals(prefs.getString("admin_hash", ""))) {
                admin = true; showAdmin();
            } else Toast.makeText(this, "Mot de passe incorrect.", Toast.LENGTH_LONG).show();
        });
        secondary("RETOUR", this::showHome);
    }

    private void showAdmin() {
        if (!admin) { showHome(); return; }
        base("TABLEAU DE BORD • ADMIN");
        addText("Connecté en tant que PABLO MINDSET", 16, GOLD, true);
        button("PUBLIER UN PRONOSTIC", this::newPrediction);
        button("GÉRER LES MEMBRES VIP", this::manageMembers);
        button("VOIR LES PRONOSTICS PUBLIÉS", () -> showPredictions(true));
        button("ENVOYER UNE NOTIFICATION DE TEST", this::notifyTest);
        secondary("SE DÉCONNECTER", () -> { admin = false; showHome(); });
        addText("Attention : cette version enregistre les données uniquement sur cet appareil.", 12, Color.LTGRAY, false);
    }

    private void newPrediction() {
        if (!admin) return;
        base("NOUVEAU PRONOSTIC");
        EditText match = edit("Match / événement", false);
        EditText selection = edit("Sélection / pronostic", false);
        EditText analysis = edit("Analyse ou commentaire", true);
        final boolean[] isVip = {false};
        CheckBox vip = new CheckBox(this);
        vip.setText("Réserver ce pronostic aux membres VIP");
        vip.setTextColor(WHITE); vip.setButtonTintList(ColorStateList.valueOf(GOLD));
        page.addView(vip);
        button("PUBLIER", () -> {
            String m = match.getText().toString().trim();
            String s = selection.getText().toString().trim();
            if (m.isEmpty() || s.isEmpty()) {
                Toast.makeText(this, "Renseigne le match et la sélection.", Toast.LENGTH_LONG).show(); return;
            }
            try {
                JSONArray a = readArray("predictions");
                JSONObject o = new JSONObject();
                o.put("match", m); o.put("selection", s);
                o.put("analysis", analysis.getText().toString().trim());
                o.put("vip", vip.isChecked()); o.put("time", System.currentTimeMillis());
                a.put(o); saveArray("predictions", a);
                notifyLocal("Nouveau pronostic publié", m);
                Toast.makeText(this, "Pronostic enregistré sur cet appareil.", Toast.LENGTH_LONG).show();
                showAdmin();
            } catch (Exception e) { Toast.makeText(this, "Erreur d'enregistrement.", Toast.LENGTH_LONG).show(); }
        });
        secondary("ANNULER", this::showAdmin);
    }

    private void showPredictions(boolean fromAdmin) {
        base(fromAdmin ? "PRONOSTICS PUBLIÉS" : "PRONOSTICS GRATUITS");
        JSONArray a = readArray("predictions");
        boolean found = false;
        for (int i = a.length()-1; i >= 0; i--) {
            JSONObject o = a.optJSONObject(i);
            if (o == null) continue;
            boolean vip = o.optBoolean("vip");
            if (vip && !fromAdmin) continue;
            found = true;
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(13, 9, 13, 9);
            card.setBackgroundColor(PANEL);
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
            cp.setMargins(0, 6, 0, 6);
            page.addView(card, cp);
            TextView title = label(o.optString("match"), 17, WHITE, true);
            card.addView(title);
            card.addView(label(o.optString("selection") + (vip ? "  •  VIP" : "  •  GRATUIT"), 14, GOLD, true));
            if (!o.optString("analysis").isEmpty()) card.addView(label(o.optString("analysis"), 13, Color.LTGRAY, false));
            if (fromAdmin && admin) {
                final int index = i;
                Button del = new Button(this); del.setText("Supprimer"); del.setAllCaps(false);
                del.setOnClickListener(v -> {
                    JSONArray updated = readArray("predictions");
                    JSONArray next = new JSONArray();
                    for (int j=0;j<updated.length();j++) if(j!=index) next.put(updated.opt(j));
                    saveArray("predictions", next); showPredictions(true);
                });
                card.addView(del);
            }
        }
        if (!found) addText("Aucun pronostic publié pour le moment.", 14, Color.LTGRAY, false);
        button("INSCRIPTION AVEC CAZ7", () -> open(AFFILIATE));
        secondary("RETOUR", fromAdmin ? this::showAdmin : this::showHome);
    }

    private void showVip() {
        base("ESPACE VIP");
        addText("Accès réservé aux membres autorisés.", 17, WHITE, true);
        EditText phone = edit("Ton numéro de téléphone", true);
        button("VÉRIFIER MON ACCÈS VIP", () -> {
            String n = phone.getText().toString().trim();
            if (n.isEmpty()) { Toast.makeText(this, "Entre ton numéro.", Toast.LENGTH_LONG).show(); return; }
            JSONArray members = readArray("members");
            boolean ok = false;
            for (int i=0;i<members.length();i++) {
                JSONObject m = members.optJSONObject(i);
                if (m != null && n.equals(m.optString("phone")) && m.optBoolean("active", true)) { ok=true; break; }
            }
            if (ok) showPredictions(true);
            else Toast.makeText(this, "Numéro non autorisé sur cet appareil. Contacte l'administrateur.", Toast.LENGTH_LONG).show();
        });
        secondary("REJOINDRE WHATSAPP", () -> open(WHATSAPP));
        secondary("RETOUR", this::showHome);
        addText("Note : cette vérification locale est une maquette fonctionnelle sur un seul appareil, pas une authentification en ligne.", 12, Color.LTGRAY, false);
    }

    private void manageMembers() {
        if (!admin) return;
        base("GESTION DES MEMBRES VIP");
        EditText phone = edit("Numéro de téléphone du membre", true);
        button("AJOUTER CE MEMBRE", () -> {
            String n = phone.getText().toString().trim();
            if (n.isEmpty()) { Toast.makeText(this, "Entre un numéro.", Toast.LENGTH_LONG).show(); return; }
            JSONArray a = readArray("members");
            try {
                boolean exists = false;
                for (int i=0;i<a.length();i++) if(n.equals(a.getJSONObject(i).optString("phone"))) exists=true;
                if (!exists) { JSONObject m = new JSONObject(); m.put("phone", n); m.put("active", true); a.put(m); saveArray("members", a); }
                Toast.makeText(this, exists ? "Ce numéro existe déjà." : "Membre ajouté sur cet appareil.", Toast.LENGTH_LONG).show();
                manageMembers();
            } catch (Exception e) { Toast.makeText(this, "Erreur.", Toast.LENGTH_LONG).show(); }
        });
        JSONArray a = readArray("members");
        addText("Membres enregistrés : " + a.length(), 15, GOLD, true);
        for (int i=0;i<a.length();i++) {
            JSONObject m = a.optJSONObject(i);
            if (m == null) continue;
            final int idx = i;
            secondary(m.optString("phone") + "  —  SUPPRIMER", () -> {
                JSONArray old = readArray("members"), next = new JSONArray();
                for(int j=0;j<old.length();j++) if(j!=idx) next.put(old.opt(j));
                saveArray("members", next); manageMembers();
            });
        }
        secondary("RETOUR AU TABLEAU DE BORD", this::showAdmin);
    }

    private void notifyLocal(String title, String body) {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED) return;
        String channel = "pablo_updates";
        NotificationManager nm = (NotificationManager)getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26)
            nm.createNotificationChannel(new NotificationChannel(channel, "Pablo Mindset VIP", NotificationManager.IMPORTANCE_DEFAULT));
        Notification.Builder b = new Notification.Builder(this)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title).setContentText(body).setAutoCancel(true);
        if (Build.VERSION.SDK_INT >= 26) b.setChannelId(channel);
        nm.notify((int)(System.currentTimeMillis()%100000), b.build());
    }

    private void notifyTest() {
        notifyLocal("PABLO MINDSET VIP", "Les notifications locales sont activées sur cet appareil.");
        Toast.makeText(this, "Notification locale envoyée si l'autorisation est active.", Toast.LENGTH_LONG).show();
    }
}
