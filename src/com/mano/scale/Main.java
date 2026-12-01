package com.mano.scale;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#0B0B22"), CARD = Color.parseColor("#1A1A46"), AM = Color.parseColor("#FBBF24"), TXT = Color.parseColor("#F2F2FF"), SUB = Color.parseColor("#9C9CCF"), GRN = Color.parseColor("#4ADE80");
    FrameLayout root; String[] crit = {}, opts = {}; int[] w = {}; int[][] sc = {}; TextView rank; LinearLayout setupBody; EditText cEt, oEt;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    LinearLayout page() { root.removeAllViews(); ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c); root.addView(sv); return c; }
    EditText box(String hint, String def) { EditText e = new EditText(this); e.setHint(hint); e.setHintTextColor(SUB); e.setTextColor(TXT); e.setTextSize(16); e.setMinLines(4); e.setGravity(Gravity.START | Gravity.TOP); e.setBackground(bg(CARD, 14)); e.setPadding(dp(12), dp(10), dp(12), dp(10)); e.setText(def); return e; }

    @Override protected void onCreate(Bundle b) { super.onCreate(b); root = new FrameLayout(this); root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); root.setBackgroundColor(BG); setContentView(root); setup(null, null); }
    @Override public void onBackPressed() { if (sc.length > 0 && !inSetup) setup(join(crit, w), join(opts, null)); else super.onBackPressed(); }
    boolean inSetup = true;
    String join(String[] n, int[] ww) { StringBuilder s = new StringBuilder(); for (int i = 0; i < n.length; i++) { if (i > 0) s.append('\n'); s.append(n[i]); if (ww != null) s.append('=').append(ww[i]); } return s.toString(); }

    void setup(String c0, String o0) {
        inSetup = true; LinearLayout c = page(); c.addView(tv("⚖️ ميزان", 30, AM, true)); c.addView(tv("قارن بين خياراتك بمعايير موزونة، والنتيجة ترتّبها", 14, SUB, false));
        c.addView(tv("المعايير (سطر لكل معيار، بعده = ووزن من ١ إلى ٥)", 14, AM, true), lp(16)); cEt = box("السعر=5\nالجودة=4\nالضمان=2", c0 == null ? "السعر=5\nالجودة=4\nالضمان=2" : c0); c.addView(cEt, lp(6));
        c.addView(tv("الخيارات (سطر لكل خيار)", 14, AM, true), lp(14)); oEt = box("خيار أ\nخيار ب", o0 == null ? "" : o0); c.addView(oEt, lp(6));
        TextView go = tv("ابدأ التقييم ←", 17, Color.BLACK, true); go.setGravity(Gravity.CENTER); go.setPadding(dp(16), dp(16), dp(16), dp(16)); go.setBackground(bg(AM, 18)); c.addView(go, lp(18));
        go.setOnClickListener(v -> {
            List<String> cn = new ArrayList<>(); List<Integer> cw = new ArrayList<>(); for (String l : cEt.getText().toString().split("\n")) { if (l.trim().isEmpty()) continue; int i = l.lastIndexOf('='); int wt = 3; String n = l.trim(); if (i > 0) { try { wt = Math.max(1, Math.min(5, Integer.parseInt(l.substring(i + 1).trim()))); n = l.substring(0, i).trim(); } catch (Exception e) {} } cn.add(n); cw.add(wt); }
            List<String> on = new ArrayList<>(); for (String l : oEt.getText().toString().split("\n")) if (!l.trim().isEmpty()) on.add(l.trim());
            if (cn.size() < 1 || on.size() < 2) { Toast.makeText(this, "محتاج معيار واحد وخيارين على الأقل", Toast.LENGTH_LONG).show(); return; }
            crit = cn.toArray(new String[0]); opts = on.toArray(new String[0]); w = new int[crit.length]; for (int i = 0; i < w.length; i++) w[i] = cw.get(i); sc = new int[opts.length][crit.length]; for (int[] r : sc) Arrays.fill(r, 5); score();
        });
    }

    void score() {
        inSetup = false; LinearLayout c = page(); c.addView(tv("⚖️ التقييم", 26, AM, true)); c.addView(tv("حرّك الشريط لكل خيار (٠ إلى ١٠). الترتيب يتحدث مباشرة. زر الرجوع للتعديل.", 13, SUB, false));
        rank = tv("", 16, TXT, true); rank.setPadding(dp(16), dp(14), dp(16), dp(14)); rank.setBackground(bg(Color.parseColor("#3B2A06"), 18)); c.addView(rank, lp(12));
        for (int o = 0; o < opts.length; o++) { final int oi = o; LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setPadding(dp(14), dp(12), dp(14), dp(12)); card.setBackground(bg(CARD, 16)); card.addView(tv(opts[o], 17, AM, true));
            for (int k = 0; k < crit.length; k++) { final int ki = k; final TextView lb = tv(crit[k] + " (وزن " + w[k] + "): " + sc[o][k], 13, TXT, false); card.addView(lb, lp(8)); SeekBar sb = new SeekBar(this); sb.setMax(10); sb.setProgress(sc[o][k]); card.addView(sb);
                sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { public void onProgressChanged(SeekBar s, int p, boolean u) { sc[oi][ki] = p; lb.setText(crit[ki] + " (وزن " + w[ki] + "): " + p); calc(); } public void onStartTrackingTouch(SeekBar s) {} public void onStopTrackingTouch(SeekBar s) {} }); }
            c.addView(card, lp(10)); }
        calc();
    }

    void calc() {
        if (rank == null) return; double tw = 0; for (int x : w) tw += x; final double[] tot = new double[opts.length]; for (int o = 0; o < opts.length; o++) { double s = 0; for (int k = 0; k < crit.length; k++) s += sc[o][k] * w[k]; tot[o] = s / (tw * 10) * 100; }
        Integer[] ix = new Integer[opts.length]; for (int i = 0; i < ix.length; i++) ix[i] = i; Arrays.sort(ix, (a, b) -> Double.compare(tot[b], tot[a]));
        StringBuilder s = new StringBuilder("🏆 الترتيب\n"); String[] m = {"🥇", "🥈", "🥉"}; for (int i = 0; i < ix.length; i++) s.append("\n").append(i < 3 ? m[i] : (i + 1) + ".").append(" ").append(opts[ix[i]]).append("  —  ").append(Math.round(tot[ix[i]])).append("٪");
        if (ix.length > 1 && Math.abs(tot[ix[0]] - tot[ix[1]]) < 3) s.append("\n\n⚠️ الفرق صغير جداً، فكّر في معايير إضافية.");
        rank.setText(s.toString());
    }
}
