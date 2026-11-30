package br.com.zorteabrowser;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.SslErrorHandler;
import android.net.http.SslError;
import android.os.Build;
import android.widget.FrameLayout;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(8, 13, 22);
    private static final int PANEL = Color.rgb(19, 29, 44);
    private static final int BLUE = Color.rgb(49, 164, 235);
    private static final int WHITE = Color.WHITE;
    private LinearLayout root, toolbar;
    private EditText address;
    private WebView web;
    private TextView status;
    private boolean showingHome = true;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        buildLayout();
        showHome();
    }

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER_VERTICAL);
        return t;
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label); b.setTextColor(WHITE); b.setTextSize(16);
        b.setAllCaps(false);
        b.setBackgroundColor(PANEL);
        b.setFocusable(true);
        b.setPadding(dp(14), dp(8), dp(14), dp(8));
        b.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override public void onFocusChange(View v, boolean focused) {
                v.setBackgroundColor(focused ? BLUE : PANEL);
            }
        });
        return b;
    }

    private void buildLayout() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(22), dp(12), dp(22), dp(12));
        setContentView(root);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand = text("ZORTÉA  BROWSER", 22, WHITE, true);
        header.addView(brand, new LinearLayout.LayoutParams(0, dp(48), 1));
        status = text("PRONTO", 12, BLUE, true);
        header.addView(status);
        root.addView(header);

        toolbar = new LinearLayout(this);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        address = new EditText(this);
        address.setSingleLine(true);
        address.setTextSize(16);
        address.setTextColor(WHITE);
        address.setHintTextColor(Color.LTGRAY);
        address.setHint("Digite um endereço ou pesquise");
        address.setImeOptions(EditorInfo.IME_ACTION_GO);
        address.setPadding(dp(12), 0, dp(12), 0);
        address.setBackgroundColor(PANEL);
        toolbar.addView(address, new LinearLayout.LayoutParams(0, dp(48), 1));
        Button go = button("IR");
        toolbar.addView(go, new LinearLayout.LayoutParams(dp(72), dp(48)));
        go.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { navigateFromAddress(); }
        });
        root.addView(toolbar);
        address.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO ||
                (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                navigateFromAddress(); return true;
            }
            return false;
        });

        web = new WebView(this);
        web.setBackgroundColor(BG);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setLoadWithOverviewMode(true);
        web.getSettings().setUseWideViewPort(true);
        web.getSettings().setSupportZoom(true);
        web.getSettings().setBuiltInZoomControls(true);
        web.getSettings().setDisplayZoomControls(false);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(false);
        web.getSettings().setGeolocationEnabled(false);
        web.getSettings().setSavePassword(false);
        // Mixed-content control exists only on Android 5.0+; keep API 19 compatible.
        if (Build.VERSION.SDK_INT >= 21) {
            web.getSettings().setMixedContentMode(android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        }
        web.setFocusable(true);
        web.setFocusableInTouchMode(true);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (url == null) return false;
                Uri parsed = Uri.parse(url);
                String scheme = parsed.getScheme();
                if (scheme != null && ("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme))) return false;
                Toast.makeText(MainActivity.this, "Por segurança, este tipo de link foi bloqueado", Toast.LENGTH_SHORT).show();
                return true;
            }
            @Override public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                status.setText("CARREGANDO");
                if (url != null) address.setText(url);
            }
            @Override public void onPageFinished(WebView view, String url) { status.setText("NAVEGANDO"); }
            @Override public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                // Never bypass certificate errors.
                handler.cancel();
                status.setText("ERRO DE CERTIFICADO");
                Toast.makeText(MainActivity.this, "Conexão não segura: certificado inválido", Toast.LENGTH_LONG).show();
            }
            @SuppressWarnings("deprecation")
            @Override public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                status.setText("ERRO DE PÁGINA");
            }
        });
        root.addView(web, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        web.setVisibility(View.GONE);

        LinearLayout footer = new LinearLayout(this);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(8), 0, 0);
        Button home = button("Início");
        Button back = button("Voltar");
        Button forward = button("Avançar");
        Button refresh = button("Atualizar");
        Button cast = button("Transmitir");
        Button privacy = button("Privacidade");
        Button[] buttons = {home, back, forward, refresh, cast, privacy};
        for (Button b : buttons) {
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(46), 1);
            p.setMargins(dp(3), 0, dp(3), 0);
            footer.addView(b, p);
        }
        home.setOnClickListener(v -> showHome());
        back.setOnClickListener(v -> { if (web.canGoBack()) web.goBack(); else showHome(); });
        forward.setOnClickListener(v -> { if (web.canGoForward()) web.goForward(); });
        refresh.setOnClickListener(v -> { if (!showingHome) web.reload(); });
        cast.setOnClickListener(v -> openCastSettings());
        privacy.setOnClickListener(v -> showPrivacy());
        root.addView(footer);
    }

    private void showHome() {
        showingHome = true;
        web.stopLoading();
        web.setVisibility(View.GONE);
        // Rebuild the home surface in a lightweight native layout.
        View old = findViewWithTag("home_surface");
        if (old != null) root.removeView(old);
        LinearLayout home = new LinearLayout(this);
        home.setTag("home_surface");
        home.setOrientation(LinearLayout.VERTICAL);
        home.setGravity(Gravity.CENTER);
        home.setPadding(dp(12), dp(10), dp(12), dp(10));
        TextView welcome = text("Tudo o que você gosta, em um só lugar", 23, WHITE, true);
        welcome.setGravity(Gravity.CENTER);
        home.addView(welcome, new LinearLayout.LayoutParams(-1, dp(64)));
        TextView sub = text("Escolha um serviço ou digite um endereço acima", 14, Color.LTGRAY, false);
        sub.setGravity(Gravity.CENTER);
        home.addView(sub, new LinearLayout.LayoutParams(-1, dp(36)));

        LinearLayout row1 = new LinearLayout(this); row1.setGravity(Gravity.CENTER);
        LinearLayout row2 = new LinearLayout(this); row2.setGravity(Gravity.CENTER);
        addService(row1, "NETFLIX", "https://www.netflix.com/");
        addService(row1, "YOUTUBE", "https://www.youtube.com/");
        addService(row2, "PREMIERE", "https://premiere.globo.com/");
        addService(row2, "PLUTO TV", "https://pluto.tv/br/");
        home.addView(row1, new LinearLayout.LayoutParams(-1, dp(76)));
        home.addView(row2, new LinearLayout.LayoutParams(-1, dp(76)));
        root.addView(home, root.indexOfChild(web), new LinearLayout.LayoutParams(-1, 0, 1));
        if (row1.getChildCount() > 0) row1.getChildAt(0).requestFocus();
        address.setText("");
        status.setText("INÍCIO");
    }

    private void addService(LinearLayout row, String title, String url) {
        Button b = button(title);
        b.setTextSize(18);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(62), 1);
        p.setMargins(dp(8), dp(5), dp(8), dp(5));
        row.addView(b, p);
        b.setOnClickListener(v -> loadUrl(url));
    }

    private void loadUrl(String url) {
        View home = findViewWithTag("home_surface");
        if (home != null) root.removeView(home);
        showingHome = false;
        web.setVisibility(View.VISIBLE);
        web.requestFocus();
        web.loadUrl(url);
    }

    private void navigateFromAddress() {
        String raw = address.getText().toString().trim();
        if (raw.length() == 0) return;
        String target;
        if (raw.matches("(?i)^[a-z][a-z0-9+.-]*://.*")) target = raw;
        else if (raw.matches("(?i)^([\\w-]+\\.)+[a-z]{2,}(/.*)?$")) target = "https://" + raw;
        else target = "https://www.google.com/search?q=" + Uri.encode(raw);
        ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE))
            .hideSoftInputFromWindow(address.getWindowToken(), 0);
        loadUrl(target);
    }


    private void showPrivacy() {
        new AlertDialog.Builder(this)
            .setTitle("Segurança e privacidade")
            .setMessage("O Zortéa Browser não possui conta própria, não envia histórico para um servidor do aplicativo e não adiciona anúncios ou rastreadores próprios. O navegador restringe acesso a arquivos/conteúdo locais e bloqueia esquemas de links desconhecidos.\n\nOs sites visitados ainda podem coletar dados, usar cookies e exigir login. HTTPS depende do site. O Android 4.4.2 é antigo e não recebe as proteções de segurança atuais. Não use esta TV para operações sensíveis, como banco ou senhas importantes.\n\nVocê pode apagar o histórico, cache e cookies armazenados neste navegador.")
            .setNegativeButton("Fechar", null)
            .setPositiveButton("Apagar dados", (d, w) -> clearBrowsingData())
            .show();
    }

    @SuppressWarnings("deprecation")
    private void clearBrowsingData() {
        try {
            web.clearHistory();
            web.clearCache(true);
            web.clearFormData();
            android.webkit.CookieManager cookies = android.webkit.CookieManager.getInstance();
            cookies.removeAllCookie();
            cookies.removeSessionCookie();
            Toast.makeText(this, "Dados locais de navegação apagados", Toast.LENGTH_LONG).show();
            showHome();
        } catch (Exception e) {
            Toast.makeText(this, "Não foi possível apagar todos os dados", Toast.LENGTH_LONG).show();
        }
    }

    private void openCastSettings() {
        new AlertDialog.Builder(this)
            .setTitle("Transmitir tela")
            .setMessage("A transmissão depende do suporte Miracast/Wi‑Fi Display da TV e do celular. Este botão abre as opções de tela sem fio do Android, quando disponíveis. iPhone/AirPlay exige receptor compatível.")
            .setNegativeButton("Fechar", null)
            .setPositiveButton("Abrir opções", (d, w) -> {
                try { startActivity(new Intent("android.settings.WIFI_DISPLAY_SETTINGS")); }
                catch (ActivityNotFoundException e) {
                    try { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
                    catch (Exception ignored) { Toast.makeText(this, "Opção de transmissão não disponível nesta TV", Toast.LENGTH_LONG).show(); }
                }
            }).show();
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (!showingHome && web.canGoBack()) { web.goBack(); return true; }
            if (!showingHome) { showHome(); return true; }
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override protected void onDestroy() {
        if (web != null) { web.stopLoading(); web.destroy(); }
        super.onDestroy();
    }
}
