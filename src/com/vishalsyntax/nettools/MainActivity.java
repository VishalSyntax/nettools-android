package com.vishalsyntax.nettools;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * NetTools - a pocket network toolkit.
 * Plain Java + programmatic UI, no AndroidX / third-party dependencies.
 */
public class MainActivity extends Activity {

    // Palette: GitHub-dark inspired, accent is Vishal's profile blue #0E75B6.
    private static final int BG = Color.parseColor("#0D1117");
    private static final int SURFACE = Color.parseColor("#161B22");
    private static final int SURFACE_2 = Color.parseColor("#1C2129");
    private static final int BORDER = Color.parseColor("#30363D");
    private static final int ACCENT = Color.parseColor("#0E75B6");
    private static final int ACCENT_LIGHT = Color.parseColor("#58A6FF");
    private static final int TEXT = Color.parseColor("#E6EDF3");
    private static final int MUTED = Color.parseColor("#8B949E");
    private static final int GREEN = Color.parseColor("#3FB950");
    private static final int RED = Color.parseColor("#F85149");

    private final Handler ui = new Handler(Looper.getMainLooper());
    private final ExecutorService net = Executors.newCachedThreadPool();

    private final List<View> panels = new ArrayList<>();
    private final List<Button> tabButtons = new ArrayList<>();
    private Process pingProcess;
    private boolean myIpLoaded = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        // Header
        TextView title = new TextView(this);
        title.setText("NetTools");
        title.setTextColor(TEXT);
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setPadding(dp(16), dp(18), dp(16), 0);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Subnet calculator, ping, DNS, ports & more");
        subtitle.setTextColor(MUTED);
        subtitle.setTextSize(13);
        subtitle.setPadding(dp(16), dp(2), dp(16), dp(12));
        root.addView(subtitle);

        // Tab bar
        String[] tabs = {"Subnet", "Splitter", "Ping", "DNS", "Ports", "My IP", "Cheat Sheet"};
        LinearLayout tabRow = new LinearLayout(this);
        tabRow.setOrientation(LinearLayout.HORIZONTAL);
        tabRow.setPadding(dp(10), 0, dp(10), dp(10));
        for (int i = 0; i < tabs.length; i++) {
            final int index = i;
            Button b = new Button(this);
            b.setText(tabs[i]);
            b.setAllCaps(false);
            b.setTextSize(13);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(40));
            lp.setMargins(dp(3), 0, dp(3), 0);
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> selectTab(index));
            tabRow.addView(b);
            tabButtons.add(b);
        }
        HorizontalScrollView tabScroll = new HorizontalScrollView(this);
        tabScroll.setHorizontalScrollBarEnabled(false);
        tabScroll.addView(tabRow);
        root.addView(tabScroll);

        View divider = new View(this);
        divider.setBackgroundColor(BORDER);
        root.addView(divider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));

        // Panels
        panels.add(buildSubnetPanel());
        panels.add(buildSplitterPanel());
        panels.add(buildPingPanel());
        panels.add(buildDnsPanel());
        panels.add(buildPortPanel());
        panels.add(buildMyIpPanel());
        panels.add(buildCheatSheetPanel());

        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(16), dp(16), dp(32));
        for (View p : panels) content.addView(p);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(root);
        selectTab(0);
    }


    @Override
    protected void onDestroy() {
        stopPing();
        net.shutdownNow();
        super.onDestroy();
    }


    private void selectTab(int index) {
        for (int i = 0; i < panels.size(); i++) {
            panels.get(i).setVisibility(i == index ? View.VISIBLE : View.GONE);
            Button b = tabButtons.get(i);
            b.setBackground(rounded(i == index ? ACCENT : SURFACE_2, 20, BORDER));
            b.setTextColor(i == index ? Color.WHITE : MUTED);
        }
        if (index == 5 && !myIpLoaded) {
            myIpLoaded = true;
            refreshMyIp();
        }
    }

    // ------------------------------------------------------------------ UI helpers


    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable rounded(int fill, int radiusDp, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(radiusDp));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private LinearLayout panel() {
        LinearLayout p = new LinearLayout(this);
        p.setOrientation(LinearLayout.VERTICAL);
        return p;
    }

    private TextView label(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(MUTED);
        t.setTextSize(12);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setAllCaps(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(14), 0, dp(6));
        t.setLayoutParams(lp);
        return t;
    }

    private EditText input(String hint, String initial, int inputType) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setHintTextColor(MUTED);
        e.setText(initial);
        e.setTextColor(TEXT);
        e.setTextSize(16);
        e.setTypeface(Typeface.MONOSPACE);
        e.setInputType(inputType);
        e.setSingleLine(true);
        e.setBackground(rounded(SURFACE, 10, BORDER));
        e.setPadding(dp(14), dp(12), dp(14), dp(12));
        e.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return e;
    }

    private Button actionButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setTextSize(15);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(rounded(ACCENT, 10, 0));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(50));
        lp.setMargins(0, dp(16), 0, 0);
        b.setLayoutParams(lp);
        return b;
    }

    private Button chip(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(13);
        b.setTextColor(ACCENT_LIGHT);
        b.setBackground(rounded(SURFACE_2, 20, BORDER));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(40));
        lp.setMargins(dp(3), dp(3), dp(3), dp(3));
        b.setLayoutParams(lp);
        return b;
    }

    /** Monospace result card. */
    private TextView output() {
        TextView t = new TextView(this);
        t.setTextColor(TEXT);
        t.setTextSize(14);
        t.setTypeface(Typeface.MONOSPACE);
        t.setBackground(rounded(SURFACE, 10, BORDER));
        t.setPadding(dp(14), dp(12), dp(14), dp(12));
        t.setTextIsSelectable(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(16), 0, 0);
        t.setLayoutParams(lp);
        return t;
    }

    private static String row(String key, String value) {
        return String.format("%-18s %s%n", key, value);
    }

    private static boolean validHost(String host) {
        // Hostnames / IPs only; also blocks ping flag injection (leading '-').
        return host != null && host.matches("[A-Za-z0-9._:\\-]{1,253}")
                && !host.startsWith("-") && !host.startsWith(".");
    }

    // ------------------------------------------------------------------ 1. Subnet calculator


    private View buildSubnetPanel() {
        LinearLayout p = panel();
        p.addView(label("IPv4 address"));
        EditText ipIn = input("192.168.1.10", "192.168.1.10",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        p.addView(ipIn);

        p.addView(label("CIDR prefix"));
        LinearLayout prefixRow = new LinearLayout(this);
        prefixRow.setOrientation(LinearLayout.HORIZONTAL);
        prefixRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView prefixLabel = new TextView(this);
        prefixLabel.setText("/24");
        prefixLabel.setTextColor(ACCENT_LIGHT);
        prefixLabel.setTextSize(20);
        prefixLabel.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        prefixLabel.setWidth(dp(64));
        SeekBar slider = new SeekBar(this);
        slider.setMax(32);
        slider.setProgress(24);
        prefixRow.addView(prefixLabel);
        prefixRow.addView(slider, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        p.addView(prefixRow);

        TextView out = output();
        p.addView(out);

        Runnable calculate = () -> {
            int prefix = slider.getProgress();
            prefixLabel.setText("/" + prefix);
            try {
                long ip = SubnetMath.parseIp(ipIn.getText().toString());
                SubnetMath.Info info = SubnetMath.calculate(ip, prefix);
                StringBuilder sb = new StringBuilder();
                sb.append(row("IP address", SubnetMath.toIp(info.ip) + "/" + prefix));
                sb.append(row("Network", SubnetMath.toIp(info.network)));
                sb.append(row("Broadcast", SubnetMath.toIp(info.broadcast)));
                sb.append(row("Subnet mask", SubnetMath.toIp(info.mask)));
                sb.append(row("Wildcard mask", SubnetMath.toIp(info.wildcard)));
                sb.append(row("First usable", SubnetMath.toIp(info.firstUsable)));
                sb.append(row("Last usable", SubnetMath.toIp(info.lastUsable)));
                sb.append(row("Total addresses", SubnetMath.formatCount(info.totalAddresses)));
                sb.append(row("Usable hosts", SubnetMath.formatCount(info.usableHosts)));
                sb.append(row("IP class", SubnetMath.ipClass(info.ip)));
                sb.append(row("Type", SubnetMath.addressType(info.ip)));
                sb.append("\nBinary:\n");
                sb.append("IP   ").append(SubnetMath.toBinary(info.ip)).append('\n');
                sb.append("Mask ").append(SubnetMath.toBinary(info.mask)).append('\n');
                sb.append("Net  ").append(SubnetMath.toBinary(info.network));
                out.setTextColor(TEXT);
                out.setText(sb.toString());
            } catch (IllegalArgumentException e) {
                out.setTextColor(RED);
                out.setText(e.getMessage());
            }
        };

        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
                calculate.run();
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        ipIn.addTextChangedListener(new SimpleWatcher(calculate));
        calculate.run();
        return p;
    }

    private static final class SimpleWatcher implements android.text.TextWatcher {
        private final Runnable r;
        SimpleWatcher(Runnable r) { this.r = r; }
        public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
        public void onTextChanged(CharSequence s, int a, int b, int c) {}
        public void afterTextChanged(android.text.Editable s) { r.run(); }
    }

    // ------------------------------------------------------------------ 2. Subnet splitter

    private View buildSplitterPanel() {
        LinearLayout p = panel();
        p.addView(label("Base network (CIDR)"));
        EditText baseIn = input("192.168.1.0/24", "192.168.1.0/24",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        p.addView(baseIn);

        p.addView(label("Split into how many subnets?"));
        EditText countIn = input("4", "4", InputType.TYPE_CLASS_NUMBER);
        p.addView(countIn);

        p.addView(label("...or new prefix (optional, overrides count)"));
        EditText prefixIn = input("e.g. 26", "", InputType.TYPE_CLASS_NUMBER);
        p.addView(prefixIn);

        Button go = actionButton("Split");
        p.addView(go);
        TextView out = output();
        p.addView(out);

        go.setOnClickListener(v -> {
            try {
                String base = baseIn.getText().toString().trim();
                int slash = base.lastIndexOf('/');
                if (slash < 0) throw new IllegalArgumentException(
                        "Enter the base network in CIDR form, e.g. 192.168.1.0/24");
                long baseIp = SubnetMath.parseIp(base.substring(0, slash));
                int basePrefix = Integer.parseInt(base.substring(slash + 1).trim());
                int newPrefix;
                String prefixText = prefixIn.getText().toString().trim();
                if (!prefixText.isEmpty()) {
                    newPrefix = Integer.parseInt(prefixText);
                } else {
                    int wanted = Integer.parseInt(countIn.getText().toString().trim());
                    newPrefix = SubnetMath.prefixForSubnetCount(basePrefix, wanted);
                }
                List<SubnetMath.Info> subnets = SubnetMath.split(baseIp, basePrefix, newPrefix);
                StringBuilder sb = new StringBuilder();
                sb.append(subnets.size()).append(" subnet(s) of /").append(newPrefix)
                        .append("  (mask ").append(SubnetMath.toIp(SubnetMath.maskFor(newPrefix)))
                        .append(", ").append(SubnetMath.formatCount(subnets.get(0).usableHosts))
                        .append(" usable hosts each)\n\n");
                int show = Math.min(subnets.size(), 256);
                for (int i = 0; i < show; i++) {
                    SubnetMath.Info s = subnets.get(i);
                    sb.append(String.format("#%-4d %s/%d%n      %s - %s%n",
                            i + 1, SubnetMath.toIp(s.network), newPrefix,
                            SubnetMath.toIp(s.firstUsable), SubnetMath.toIp(s.lastUsable)));
                }
                if (subnets.size() > show) {
                    sb.append("\n... and ").append(subnets.size() - show).append(" more (not shown)");
                }
                out.setTextColor(TEXT);
                out.setText(sb.toString());
            } catch (NumberFormatException e) {
                out.setTextColor(RED);
                out.setText("Numbers only for subnet count / prefix.");
            } catch (IllegalArgumentException e) {
                out.setTextColor(RED);
                out.setText(e.getMessage());
            }
        });
        go.performClick();
        return p;
    }

    // ------------------------------------------------------------------ 3. Ping

    private TextView pingOut;
    private Button pingGo;
    private Button pingStop;

    private View buildPingPanel() {
        LinearLayout p = panel();
        p.addView(label("Host or IP"));
        EditText hostIn = input("8.8.8.8 or google.com", "8.8.8.8",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        p.addView(hostIn);

        p.addView(label("Packet count"));
        EditText countIn = input("4", "4", InputType.TYPE_CLASS_NUMBER);
        p.addView(countIn);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        pingGo = actionButton("Ping");
        pingStop = actionButton("Stop");
        pingStop.setBackground(rounded(SURFACE_2, 10, BORDER));
        pingStop.setEnabled(false);
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, dp(50), 1f);
        half.setMargins(0, dp(16), dp(6), 0);
        pingGo.setLayoutParams(half);
        LinearLayout.LayoutParams half2 = new LinearLayout.LayoutParams(0, dp(50), 1f);
        half2.setMargins(dp(6), dp(16), 0, 0);
        pingStop.setLayoutParams(half2);
        btnRow.addView(pingGo);
        btnRow.addView(pingStop);
        p.addView(btnRow);

        pingOut = output();
        pingOut.setText("Output will appear here.");
        pingOut.setTextColor(MUTED);
        p.addView(pingOut);

        pingStop.setOnClickListener(v -> stopPing());
        pingGo.setOnClickListener(v -> {
            String host = hostIn.getText().toString().trim();
            if (!validHost(host)) {
                pingOut.setTextColor(RED);
                pingOut.setText("Enter a valid hostname or IP address.");
                return;
            }
            int count;
            try {
                count = Integer.parseInt(countIn.getText().toString().trim());
                if (count < 1 || count > 100) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                pingOut.setTextColor(RED);
                pingOut.setText("Packet count must be between 1 and 100.");
                return;
            }
            startPing(host, count);
        });
        return p;
    }

    private void startPing(String host, int count) {
        stopPing();
        pingOut.setTextColor(TEXT);
        pingOut.setText("PING " + host + " (" + count + " packets)...\n");
        pingGo.setEnabled(false);
        pingStop.setEnabled(true);
        net.execute(() -> {
            try {
                ProcessBuilder pb = new ProcessBuilder(
                        "/system/bin/ping", "-c", String.valueOf(count), "-W", "2", host);
                pb.redirectErrorStream(true);
                pingProcess = pb.start();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(pingProcess.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        final String l = line;
                        ui.post(() -> pingOut.append(l + "\n"));
                    }
                }
                int exit = pingProcess.waitFor();
                ui.post(() -> {
                    pingOut.append(exit == 0 ? "\nDone: host reachable."
                            : "\nDone: no reply / unreachable (exit " + exit + ").");
                    pingGo.setEnabled(true);
                    pingStop.setEnabled(false);
                });
            } catch (Exception e) {
                ui.post(() -> {
                    pingOut.append("\nPing failed: " + e.getMessage()
                            + "\n(Some Android builds restrict the ping binary.)");
                    pingGo.setEnabled(true);
                    pingStop.setEnabled(false);
                });
            } finally {
                pingProcess = null;
            }
        });
    }

    private void stopPing() {
        Process proc = pingProcess;
        if (proc != null) {
            proc.destroy();
            pingProcess = null;
        }
        if (pingGo != null) {
            ui.post(() -> {
                pingGo.setEnabled(true);
                if (pingStop != null) pingStop.setEnabled(false);
            });
        }
    }

    // ------------------------------------------------------------------ 4. DNS lookup

    private View buildDnsPanel() {
        LinearLayout p = panel();
        p.addView(label("Hostname or IP (auto-detected)"));
        EditText hostIn = input("google.com or 8.8.8.8", "google.com",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        p.addView(hostIn);

        Button go = actionButton("Look up");
        p.addView(go);
        TextView out = output();
        out.setText("Forward lookup for hostnames, reverse lookup for IPs.");
        out.setTextColor(MUTED);
        p.addView(out);

        go.setOnClickListener(v -> {
            String host = hostIn.getText().toString().trim();
            if (!validHost(host)) {
                out.setTextColor(RED);
                out.setText("Enter a valid hostname or IP address.");
                return;
            }
            out.setTextColor(MUTED);
            out.setText("Resolving " + host + "...");
            go.setEnabled(false);
            net.execute(() -> {
                StringBuilder sb = new StringBuilder();
                try {
                    if (SubnetMath.isValidIp(host)) {
                        // Reverse lookup
                        byte[] bytes = new byte[4];
                        long ip = SubnetMath.parseIp(host);
                        for (int i = 0; i < 4; i++) bytes[i] = (byte) (ip >>> (24 - i * 8));
                        InetAddress addr = InetAddress.getByAddress(bytes);
                        String canonical = addr.getCanonicalHostName();
                        sb.append(row("IP", host));
                        sb.append(row("Hostname", canonical.equals(host)
                                ? "(no PTR record found)" : canonical));
                    } else {
                        InetAddress[] all = InetAddress.getAllByName(host);
                        sb.append(host).append(" resolves to ")
                                .append(all.length).append(" address(es):\n\n");
                        for (InetAddress a : all) {
                            String ip = a.getHostAddress();
                            sb.append(ip.contains(":") ? "IPv6  " : "IPv4  ").append(ip).append('\n');
                        }
                    }
                } catch (Exception e) {
                    sb.append("Lookup failed: ").append(e.getMessage())
                            .append("\nCheck the name and your connection.");
                }
                final String result = sb.toString();
                ui.post(() -> {
                    out.setTextColor(TEXT);
                    out.setText(result);
                    go.setEnabled(true);
                });
            });
        });
        return p;
    }

    // ------------------------------------------------------------------ 5. Port checker

    private View buildPortPanel() {
        LinearLayout p = panel();
        p.addView(label("Host or IP"));
        EditText hostIn = input("example.com", "example.com",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        p.addView(hostIn);

        p.addView(label("Port"));
        EditText portIn = input("443", "443", InputType.TYPE_CLASS_NUMBER);
        p.addView(portIn);

        p.addView(label("Common ports (tap to check)"));
        int[][] presets = {{22, 0}, {80, 0}, {443, 0}, {3389, 0}, {53, 0}, {8080, 0}};
        String[] presetNames = {"22 SSH", "80 HTTP", "443 HTTPS", "3389 RDP", "53 DNS", "8080 Alt-HTTP"};
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        // Two rows of three chips for narrow screens.
        LinearLayout chipCol = panel();
        LinearLayout row1 = new LinearLayout(this);
        LinearLayout row2 = new LinearLayout(this);
        TextView out = output();
        out.setText("TCP connect test with a 3-second timeout.\nNote: port 53 is usually UDP; a TCP check may show closed even when DNS works.");
        out.setTextColor(MUTED);

        Button go = actionButton("Check port");

        Runnable check = () -> {
            String host = hostIn.getText().toString().trim();
            if (!validHost(host)) {
                out.setTextColor(RED);
                out.setText("Enter a valid hostname or IP address.");
                return;
            }
            int port;
            try {
                port = Integer.parseInt(portIn.getText().toString().trim());
                if (port < 1 || port > 65535) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                out.setTextColor(RED);
                out.setText("Port must be between 1 and 65535.");
                return;
            }
            out.setTextColor(MUTED);
            out.setText("Connecting to " + host + ":" + port + "...");
            go.setEnabled(false);
            net.execute(() -> {
                long start = System.currentTimeMillis();
                String result;
                int color;
                try (Socket socket = new Socket()) {
                    socket.connect(new InetSocketAddress(host, port), 3000);
                    long ms = System.currentTimeMillis() - start;
                    result = "OPEN  " + host + ":" + port + "\nConnected in " + ms + " ms.";
                    color = GREEN;
                } catch (Exception e) {
                    long ms = System.currentTimeMillis() - start;
                    result = "CLOSED / FILTERED  " + host + ":" + port
                            + "\n" + e.getClass().getSimpleName() + ": " + e.getMessage()
                            + "\n(after " + ms + " ms)";
                    color = RED;
                }
                final String r = result;
                final int c = color;
                ui.post(() -> {
                    out.setTextColor(c);
                    out.setText(r);
                    go.setEnabled(true);
                });
            });
        };

        for (int i = 0; i < presets.length; i++) {
            final int port = presets[i][0];
            Button chip = chip(presetNames[i]);
            chip.setOnClickListener(v -> {
                portIn.setText(String.valueOf(port));
                check.run();
            });
            (i < 3 ? row1 : row2).addView(chip);
        }
        chipCol.addView(row1);
        chipCol.addView(row2);
        p.addView(chipCol);

        go.setOnClickListener(v -> check.run());
        p.addView(go);
        p.addView(out);
        return p;
    }

    // ------------------------------------------------------------------ 6. My IP

    private TextView myIpOut;

    private View buildMyIpPanel() {
        LinearLayout p = panel();
        Button refresh = actionButton("Refresh");
        refresh.setOnClickListener(v -> refreshMyIp());
        p.addView(refresh);
        myIpOut = output();
        myIpOut.setText("Loading...");
        myIpOut.setTextColor(MUTED);
        p.addView(myIpOut);
        return p;
    }

    private void refreshMyIp() {
        if (myIpOut == null) return;
        myIpOut.setTextColor(MUTED);
        myIpOut.setText("Loading...");
        net.execute(() -> {
            StringBuilder sb = new StringBuilder();
            sb.append("Local addresses:\n");
            try {
                List<NetworkInterface> ifaces =
                        Collections.list(NetworkInterface.getNetworkInterfaces());
                boolean any = false;
                for (NetworkInterface ni : ifaces) {
                    if (!ni.isUp() || ni.isLoopback()) continue;
                    for (InetAddress a : Collections.list(ni.getInetAddresses())) {
                        String ip = a.getHostAddress();
                        if (ip == null) continue;
                        int zone = ip.indexOf('%');
                        if (zone > 0) ip = ip.substring(0, zone);
                        sb.append(String.format("  %-10s %s%n", ni.getName(), ip));
                        any = true;
                    }
                }
                if (!any) sb.append("  (none found - are you connected?)\n");
            } catch (Exception e) {
                sb.append("  Could not read interfaces: ").append(e.getMessage()).append('\n');
            }

            sb.append("\nPublic IP:\n");
            String publicIp = fetchPublicIp("https://api.ipify.org");
            if (publicIp == null) publicIp = fetchPublicIp("https://api64.ipify.org");
            if (publicIp != null) {
                sb.append("  ").append(publicIp);
                if (SubnetMath.isValidIp(publicIp)) {
                    sb.append("  (").append(SubnetMath.addressType(
                            SubnetMath.parseIp(publicIp))).append(')');
                }
                sb.append('\n');
            } else {
                sb.append("  Could not fetch (no internet, or api.ipify.org unreachable).\n");
            }
            final String result = sb.toString();
            ui.post(() -> {
                myIpOut.setTextColor(TEXT);
                myIpOut.setText(result);
            });
        });
    }

    private String fetchPublicIp(String url) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setRequestProperty("User-Agent", "NetTools/1.0 (Android)");
            if (conn.getResponseCode() != 200) return null;
            try (BufferedReader r = new BufferedReader(
                    new InputStreamReader(conn.getInputStream()))) {
                String line = r.readLine();
                return line == null ? null : line.trim();
            }
        } catch (Exception e) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    // ------------------------------------------------------------------ 7. CIDR cheat sheet

    private View buildCheatSheetPanel() {
        LinearLayout p = panel();
        TextView out = output();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-6s %-18s %-14s %s%n", "CIDR", "Subnet mask", "Usable hosts", "Total"));
        sb.append("------------------------------------------------\n");
        for (int prefix = 8; prefix <= 32; prefix++) {
            SubnetMath.Info info = SubnetMath.calculate(0, prefix);
            sb.append(String.format("/%-5d %-18s %-14s %s%n",
                    prefix,
                    SubnetMath.toIp(info.mask),
                    SubnetMath.formatCount(info.usableHosts),
                    SubnetMath.formatCount(info.totalAddresses)));
        }
        sb.append("\n/31 = point-to-point link (RFC 3021, both usable)");
        sb.append("\n/32 = single host route");
        out.setText(sb.toString());
        p.addView(out);
        return p;
    }
}
