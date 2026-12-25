package com.vishalsyntax.nettools;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * NetTools - a pocket network toolkit.
 * Plain Java + programmatic UI, no AndroidX / third-party dependencies.
 *
 * Day 1: project skeleton - app shell, theme and launcher icon.
 * The tools themselves land one by one; see README roadmap.
 */
public class MainActivity extends Activity {

    // Palette: GitHub-dark inspired, accent is Vishal's profile blue #0E75B6.
    private static final int BG = Color.parseColor("#0D1117");
    private static final int SURFACE = Color.parseColor("#161B22");
    private static final int BORDER = Color.parseColor("#30363D");
    private static final int TEXT = Color.parseColor("#E6EDF3");
    private static final int MUTED = Color.parseColor("#8B949E");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(16), dp(18), dp(16), dp(16));

        TextView title = new TextView(this);
        title.setText("NetTools");
        title.setTextColor(TEXT);
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Subnet calculator, ping, DNS, ports & more");
        subtitle.setTextColor(MUTED);
        subtitle.setTextSize(13);
        subtitle.setPadding(0, dp(2), 0, dp(16));
        root.addView(subtitle);

        TextView card = new TextView(this);
        card.setText("Coming soon:\n\n"
                + "- Subnet calculator\n"
                + "- Subnet splitter\n"
                + "- Ping\n"
                + "- DNS lookup\n"
                + "- Port checker\n"
                + "- My IP\n"
                + "- CIDR cheat sheet");
        card.setTextColor(TEXT);
        card.setTextSize(15);
        card.setBackground(rounded(SURFACE, 10, BORDER));
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(card);

        setContentView(root);
    }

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
}
