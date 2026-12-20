package com.tyxy.box32;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;

public class K32 extends Activity {

    int BG = 0xFF0B1512;
    int CARD = 0xFF16241F;
    int TXT = 0xFFE9F7F2;
    int SUB = 0xFF7FA396;
    int AC = 0xFF35D6A4;
    int AC2 = 0xFF1BA37C;

    static int mixc(int a, int b, float k) {
        int r = (int) (android.graphics.Color.red(a) * k + android.graphics.Color.red(b) * (1 - k));
        int g = (int) (android.graphics.Color.green(a) * k + android.graphics.Color.green(b) * (1 - k));
        int bl = (int) (android.graphics.Color.blue(a) * k + android.graphics.Color.blue(b) * (1 - k));
        return android.graphics.Color.rgb(r, g, bl);
    }

    void theme() {
        android.content.SharedPreferences p = getSharedPreferences("box", 0);
        AC = p.getInt("ac", 0xFF35D6A4);
        AC2 = p.getInt("ac2", 0xFF1BA37C);
        try {
            String sa = Share.get("ac", "");
            String sb = Share.get("ac2", "");
            if (sa.length() > 0) {
                AC = Integer.parseInt(sa);
                if (sb.length() > 0) {
                    AC2 = Integer.parseInt(sb);
                }
            }
        } catch (Throwable t) {
        }
        BG = mixc(AC, 0xFF05090C, 0.05f);
        CARD = mixc(AC, 0xFF101920, 0.11f);
        SUB = mixc(AC, 0xFFFFFFFF, 0.56f);
        TXT = mixc(AC, 0xFFFFFFFF, 0.14f);
    }

    void applyTheme(int a1, int b1) {
        AC = a1;
        AC2 = b1;
        BG = mixc(AC, 0xFF05090C, 0.05f);
        CARD = mixc(AC, 0xFF101920, 0.11f);
        SUB = mixc(AC, 0xFFFFFFFF, 0.56f);
        TXT = mixc(AC, 0xFFFFFFFF, 0.14f);
        getSharedPreferences("box", 0).edit().putInt("ac", AC).putInt("ac2", AC2).commit();
        try {
            build();
            render();
            Set32.autoScan();
        } catch (Throwable t) {
        }
    }

    void applyShare() {
        try {
            Share.load();
        } catch (Throwable t) {
        }
        try {
            String p = Share.get("lk_p", "");
            String w = Share.get("lk_w", "");
            if (p.length() > 0 || w.length() > 0) {
                L32.putHash(this, p, w);
            }
        } catch (Throwable t) {
        }
        try {
            String sa = Share.get("ac", "");
            if (sa.length() > 0) {
                int a1 = Integer.parseInt(sa);
                int b1 = AC2;
                try {
                    b1 = Integer.parseInt(Share.get("ac2", String.valueOf(AC2)));
                } catch (Throwable t) {
                }
                if (a1 != AC || b1 != AC2) {
                    applyTheme(a1, b1);
                }
            }
        } catch (Throwable t) {
        }
        try {
            writeFxFromShare();
        } catch (Throwable t) {
        }
    }

    void writeFxFromShare() {
        try {
            int lv = Share.getInt("fxLevel", 2);
            int hue = Share.getInt("fxHue", 152);
            int ms = Share.getInt("fxMs", 420);
            int pow = Share.getInt("fxPow", 3);
            boolean trail = Share.getBool("fxTrail", true);
            boolean fxOn = Share.getBool("fxOn", true);
            String cfg = "touch=" + (fxOn ? 1 : 0) + "\nfx=" + lv + "\nhue=" + hue + "\nvib=" + (Share.getBool("fxVib", false) ? 1 : 0)
                    + "\npress=" + (Share.getBool("fxPress", true) ? 1 : 0)
                    + "\nms=" + ms + "\npow=" + pow + "\ntrail=" + (trail ? 1 : 0)
                    + "\nscope=all\n";
            Vfs.pack(this, cfg, 0);
            File f = new File(getFilesDir(), "tyxy_fx.pack");
            FileOutputStream os = new FileOutputStream(f);
            os.write(cfg.getBytes("UTF-8"));
            os.close();
        } catch (Throwable t) {
        }
    }

    String verName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Throwable t) {
            return "?";
        }
    }

    Handler h = new Handler(Looper.getMainLooper());
    LinearLayout body;
    TextView headSub;
    final ArrayList<String[]> apps = new ArrayList<String[]>();
    final ArrayList<Drawable> icons = new ArrayList<Drawable>();
    int busy = 0;

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        try {
            Share.load();
        } catch (Throwable t) {
        }
        try {
            theme();
        } catch (Throwable t) {
        }
        build();
        try {
            Share.watch(new Runnable() {
                public void run() {
                    h.post(new Runnable() {
                        public void run() {
                            try {
                                applyShare();
                            } catch (Throwable t) {
                            }
                        }
                    });
                }
            });
        } catch (Throwable t) {
        }
        bootMods();
        writeFx(getIntent());
        writeFxFromShare();
        final Intent it = getIntent();
        final boolean priv = it != null && it.getBooleanExtra("priv", false);
        L32.syncFromPeer(this);
        if (priv || !L32.hasPwd(this)) {
            unlocked = true;
            handle(it);
            refresh();
        } else {
            L32.lock(this, new Runnable() {
                public void run() {
                    unlocked = true;
                    handle(it);
                    refresh();
                }
            });
        }
    }

    boolean unlocked = false;

    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        setIntent(i);
        if (unlocked || (i != null && i.getBooleanExtra("priv", false))) {
            unlocked = true;
            handle(i);
        }
    }

    int dp(float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    int wash(int base, int tint, float k) {
        int r = (int) (Color.red(base) + (Color.red(tint) - Color.red(base)) * k);
        int g = (int) (Color.green(base) + (Color.green(tint) - Color.green(base)) * k);
        int b2 = (int) (Color.blue(base) + (Color.blue(tint) - Color.blue(base)) * k);
        return Color.rgb(r, g, b2);
    }

    GradientDrawable grad(int a, int b2, int r) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{a, b2});
        d.setCornerRadius(dp(r));
        return d;
    }

    GradientDrawable round(int c, int r) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(c);
        d.setCornerRadius(dp(r));
        return d;
    }

    TextView text(String s, int c, float sz) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(c);
        t.setTextSize(sz);
        return t;
    }

    static double lin(int c) {
        double v = c / 255.0;
        return v <= 0.04045 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
    }

    static double lum(int c) {
        return 0.2126 * lin((c >> 16) & 255) + 0.7152 * lin((c >> 8) & 255) + 0.0722 * lin(c & 255);
    }

    static double ratio(int x, int y) {
        double la = lum(x);
        double lb = lum(y);
        double hi = la > lb ? la : lb;
        double lo = la > lb ? lb : la;
        return (hi + 0.05) / (lo + 0.05);
    }

    static int onColor(int bg) {
        return ratio(0xFFFFFFFF, bg) >= ratio(0xFF06231B, bg) ? 0xFFFFFFFF : 0xFF06231B;
    }

    Button chip(String s, boolean main) {
        Button b = new Button(this);
        b.setText(s);
        b.setTextSize(12);
        b.setTextColor(main ? onColor(AC) : TXT);
        b.setAllCaps(false);
        b.setPadding(dp(14), 0, dp(14), 0);
        b.setBackground(main ? grad(AC, AC2, 18) : round(0x14FFFFFF, 18));
        return b;
    }

    void build() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(BG);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.VERTICAL);
        head.setPadding(dp(18), dp(22), dp(18), dp(16));
        head.setBackground(grad(wash(AC, BG, 0.82f), BG, 0));
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        ImageView ic = new ImageView(this);
        ic.setImageResource(getApplicationInfo().icon);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(34), dp(34));
        ilp.setMargins(0, 0, dp(10), 0);
        row.addView(ic, ilp);
        LinearLayout tt = new LinearLayout(this);
        tt.setOrientation(LinearLayout.VERTICAL);
        tt.addView(text("蜥蜴 32 位容器", TXT, 19));
        headSub = text("专跑 32 位应用", SUB, 11);
        tt.addView(headSub);
        row.addView(tt, new LinearLayout.LayoutParams(0, -2, 1f));
        Button back64 = chip("回 64 位", false);
        back64.setTextSize(11);
        back64.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                backToBox();
            }
        });
        LinearLayout.LayoutParams bklp = new LinearLayout.LayoutParams(dp(72), dp(32));
        row.addView(back64, bklp);
        head.addView(row);

        LinearLayout rrow = new LinearLayout(this);
        rrow.setGravity(Gravity.CENTER_VERTICAL);
        Button rfb = chip("立即刷新", true);
        rfbRef = rfb;
        rfb.setTextSize(12);
        rfb.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                refreshAll((Button) v);
            }
        });
        rrow.addView(rfb, new LinearLayout.LayoutParams(0, dp(36), 1f));
        TextView rtip = text("停应用 · 覆盖最新安装包", SUB, 10);
        rtip.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rtlp = new LinearLayout.LayoutParams(0, -2, 1.7f);
        rtlp.setMargins(dp(9), 0, 0, 0);
        rrow.addView(rtip, rtlp);
        LinearLayout.LayoutParams r0lp = new LinearLayout.LayoutParams(-1, -2);
        r0lp.setMargins(0, dp(10), 0, 0);
        head.addView(rrow, r0lp);
        col.addView(head);

        ScrollView sc = new ScrollView(this);
        body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(14), dp(4), dp(14), dp(24));
        sc.addView(body);
        col.addView(sc, new LinearLayout.LayoutParams(-1, 0, 1f));
        root.addView(col);

        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(14), dp(10), dp(14), dp(14));
        Button add = chip("＋ 装 32 位 APK", true);
        add.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                pickApk();
            }
        });
        bar.addView(add, new LinearLayout.LayoutParams(0, dp(44), 1f));
        Button bk = chip("回 64", false);
        bk.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                backToBox();
            }
        });
        LinearLayout.LayoutParams bklp2 = new LinearLayout.LayoutParams(dp(70), dp(44));
        bklp2.setMargins(dp(8), 0, 0, 0);
        bar.addView(bk, bklp2);
        Button rf = chip("设置", false);
        rf.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                new Set32(K32.this).show();
            }
        });
        Button rl = chip("刷新", false);
        rl.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                refresh();
            }
        });
        LinearLayout.LayoutParams rrlp = new LinearLayout.LayoutParams(dp(66), dp(44));
        rrlp.setMargins(dp(8), 0, 0, 0);
        bar.addView(rl, rrlp);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(dp(78), dp(44));
        rlp.setMargins(dp(8), 0, 0, 0);
        bar.addView(rf, rlp);
        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(-1, -2);
        blp.gravity = Gravity.BOTTOM;
        root.addView(bar, blp);

        setContentView(root);
    }

    void copyAsset(String name, File dst) {
        InputStream is = null;
        FileOutputStream os = null;
        try {
            is = getAssets().open(name);
            os = new FileOutputStream(dst);
            byte[] b = new byte[131072];
            int n;
            while ((n = is.read(b)) > 0) {
                os.write(b, 0, n);
            }
        } catch (Throwable t) {
        } finally {
            try {
                if (os != null) {
                    os.close();
                }
                if (is != null) {
                    is.close();
                }
            } catch (Throwable t) {
            }
        }
    }

    int apkVC(File f) {
        try {
            android.content.pm.PackageInfo pi = getPackageManager().getPackageArchiveInfo(f.getAbsolutePath(), 0);
            return pi == null ? -1 : pi.versionCode;
        } catch (Throwable t) {
            return -1;
        }
    }

    void copy0(File a, File b) throws Exception {
        java.io.FileInputStream in = new java.io.FileInputStream(a);
        FileOutputStream o = new FileOutputStream(b);
        byte[] buf = new byte[131072];
        int n;
        while ((n = in.read(buf)) > 0) {
            o.write(buf, 0, n);
        }
        o.close();
        in.close();
    }

    void forceAsset(String asset, File dst) {
        File tmp = new File(getCacheDir(), "frc_" + asset);
        try {
            copyAsset(asset, tmp);
            if (tmp.length() >= 100000) {
                if (dst.exists()) {
                    dst.delete();
                }
                copy0(tmp, dst);
            }
        } catch (Throwable t) {
            try {
                if (dst.exists()) {
                    dst.delete();
                }
                copyAsset(asset, dst);
            } catch (Throwable t2) {
            }
        } finally {
            tmp.delete();
        }
    }

    File assetApk(String asset) {
        File f = new File(getFilesDir(), asset);
        File tmp = new File(getCacheDir(), "chk_" + asset);
        try {
            copyAsset(asset, tmp);
            int av = apkVC(tmp);
            int dv = f.exists() ? apkVC(f) : -1;
            boolean bad = !f.exists() || f.length() < 100000;
            if (bad || (av > 0 && av != dv)) {
                if (f.exists()) {
                    f.delete();
                }
                copy0(tmp, f);
            }
        } catch (Throwable t) {
            try {
                if (!f.exists()) {
                    copyAsset(asset, f);
                }
            } catch (Throwable t2) {
            }
        } finally {
            tmp.delete();
        }
        return f;
    }

    Button rfbRef;

    static final java.util.HashMap<String, Integer> AVC = new java.util.HashMap<String, Integer>();

    int assetVC(String n) {
        Integer c = AVC.get(n);
        if (c != null && c.intValue() > 0) {
            return c.intValue();
        }
        File t = new File(getCacheDir(), "_vc_" + n);
        try {
            copyAsset(n, t);
            int v = apkVC(t);
            if (v > 0) {
                AVC.put(n, Integer.valueOf(v));
            }
            return v;
        } catch (Throwable e) {
            return -1;
        } finally {
            t.delete();
        }
    }

    void autoCheck() {
        try {
            if (rfbRef == null || !rfbRef.isEnabled()) {
                return;
            }
            int av = assetVC("fz.apk");
            File d = new File(getFilesDir(), "fz.apk");
            int cv = d.exists() ? apkVC(d) : -1;
            if (av > cv && av > 0) {
                say("发现新模块 v" + av + "（当前 " + (cv < 0 ? "未装" : "v" + cv) + "），自动刷新中");
                refreshAll(rfbRef);
            }
        } catch (Throwable t) {
        }
    }

    protected void onResume() {
        super.onResume();
        try {
            new android.os.Handler().postDelayed(new Runnable() {
                public void run() {
                    autoCheck();
                }
            }, 900);
        } catch (Throwable t) {
        }
    }

    void refreshAll(final Button btn) {
        if (btn != null) {
            btn.setText("刷新中…");
            btn.setEnabled(false);
        }
        new Thread(new Runnable() {
            public void run() {
                StringBuilder sb = new StringBuilder();
                try {
                    boolean k = Bb.killAll();
                    sb.append("停止容器应用：").append(k ? "已下发" : "接口不在，已跳过").append("\n");
                    try {
                        Thread.sleep(600);
                    } catch (Throwable t) {
                    }
                    boolean[] on = modOn();
                    String[][] mods = new String[][]{{"fz.apk", "com.tyxy.ga"}, {"fx.apk", "com.tyxy.fx"}, {"tr.apk", "com.tyxy.tmod"}};
                    for (int i = 0; i < mods.length; i++) {
                        File f = new File(getFilesDir(), mods[i][0]);
                        int bv = f.exists() ? apkVC(f) : -1;
                        forceAsset(mods[i][0], f);
                        int av = apkVC(f);
                        Bb.install(f, 0);
                        String r = "off";
                        if (on[i]) {
                            r = Bb.module(f, mods[i][1]);
                        } else {
                            Bb.moduleSet(mods[i][1], false);
                        }
                        sb.append(mods[i][1]).append("：").append(bv).append(" → ").append(av).append(" ").append(r).append("\n");
                        if (on[i]) {
                            int mv = Bb.moduleVC(mods[i][1]);
                            int tr = 0;
                            while (mv > 0 && av > 0 && mv < av && tr < 3) {
                                tr++;
                                try {
                                    Thread.sleep(900);
                                } catch (Throwable t3) {
                                }
                                Bb.module(f, mods[i][1]);
                                mv = Bb.moduleVC(mods[i][1]);
                                sb.append("   自动补装第 ").append(tr).append(" 次：").append(mv).append(mv < av ? "（还没跟上）" : "（已一致）").append("\n");
                            }
                        }
                    }
                    sb.append("\n现在打开应用就是最新版本。");
                } catch (Throwable t) {
                    sb.append("\n出错：").append(t);
                }
                final String msg = sb.toString();
                runOnUiThread(new Runnable() {
                    public void run() {
                        btn.setText("立即刷新");
                        btn.setEnabled(true);
                        try {
                            render();
                        } catch (Throwable t) {
                        }
                        new AlertDialog.Builder(K32.this).setTitle("刷新完成").setMessage(msg).setPositiveButton("知道了", null).show();
                    }
                });
            }
        }).start();
    }

    boolean[] modOn() {
        Intent it = getIntent();
        boolean fz = it == null || it.getBooleanExtra("fzOn", true);
        boolean fx = it == null || it.getBooleanExtra("fxOn", true);
        boolean tr = it == null || it.getBooleanExtra("trOn", true);
        return new boolean[]{fz, fx, tr};
    }

    void bootMods() {
        final boolean[] on = modOn();
        new Thread(new Runnable() {
            public void run() {
                String[][] mods = new String[][]{{"fz.apk", "com.tyxy.ga"}, {"fx.apk", "com.tyxy.fx"}, {"tr.apk", "com.tyxy.tmod"}};
                for (int i = 0; i < mods.length; i++) {
                    try {
                        File f = assetApk(mods[i][0]);
                        boolean yes = i < on.length ? on[i] : true;
                        if (f.exists() && !Bb.installed(mods[i][1], 0)) {
                            String ins = Bb.install(f, 0);
                            if (ins == null || !ins.startsWith("ok")) {
                                instErr = instErr + mods[i][1] + " 安装失败(" + ins + ") ";
                            }
                        } else if (!f.exists()) {
                            instErr = instErr + mods[i][0] + " 缺失 ";
                        }
                        if (yes) {
                            Bb.module(f, mods[i][1]);
                        } else {
                            Bb.moduleSet(mods[i][1], false);
                        }
                    } catch (Throwable t) {
                    }
                }
                h.postDelayed(new Runnable() {
                    public void run() {
                        try {
                            render();
                        } catch (Throwable t) {
                        }
                    }
                }, 1200);
            }
        }).start();
    }

    void writeFx(Intent it) {
        try {
            int lv = it == null ? 2 : it.getIntExtra("fxLevel", 2);
            int hue = it == null ? 152 : it.getIntExtra("fxHue", 152);
            boolean vib = it != null && it.getBooleanExtra("fxVib", false);
            boolean press = it == null || it.getBooleanExtra("fxPress", true);
            String sc = it == null ? "all" : it.getStringExtra("fxScope");
            if (sc == null || sc.length() == 0) {
                sc = "all";
            }
            boolean fxOn = it == null || it.getBooleanExtra("fxOn", true);
            String cfg = "touch=" + (fxOn ? 1 : 0) + "\nfx=" + lv + "\nhue=" + hue + "\nvib=" + (vib ? 1 : 0)
                    + "\npress=" + (press ? 1 : 0) + "\nscope=" + sc + "\n";
            Vfs.pack(this, cfg, 0);
            File f = new File(getFilesDir(), "tyxy_fx.pack");
            FileOutputStream os = new FileOutputStream(f);
            os.write(cfg.getBytes("UTF-8"));
            os.close();
        } catch (Throwable t) {
        }
    }

    void more() {
        final String[] items = new String[]{"从本机已装应用装入", "内存优化（停掉全部）", "模块状态与版本", "打开 64 位修改器", "这个容器能做什么"};
        new AlertDialog.Builder(this).setTitle("更多").setItems(items, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface d, int w) {
                if (w == 0) {
                    pickLocal();
                } else if (w == 1) {
                    memOpt();
                } else if (w == 2) {
                    modState();
                } else if (w == 3) {
                    open64();
                } else {
                    stateCard("32 位容器", "这里只跑 32 位应用（只带 armeabi-v7a 的）。\n64 位应用请用「蜥蜴免root修改器」。\n内置三个模块（辅助 / 触控特效 / 翻译）已随本容器安装，作用与 64 位容器一致。\n数据存在本容器私有目录，桌面不显示图标，平时由主应用调起。");
                }
            }
        }).show();
    }

    void appInfo(String pkg, String label) {
        StringBuilder sb = new StringBuilder();
        sb.append("包名：").append(pkg).append('\n');
        sb.append("本容器状态：").append(Bb.installed(pkg, 0) ? "已装" : "没装").append('\n');
        sb.append("模块：");
        if ("com.tyxy.ga".equals(pkg)) {
            sb.append("辅助模块本体");
        } else if ("com.tyxy.fx".equals(pkg)) {
            sb.append("触控特效模块本体");
        } else if ("com.tyxy.tmod".equals(pkg)) {
            sb.append("翻译模块本体");
        } else {
            sb.append("普通应用").append(Bb.moduleEnabled(pkg) ? "（已开注入）" : "（未开注入）");
        }
        sb.append('\n');
        sb.append("\n这一页只管 32 位这一份：启动、重新启动、清数据、卸载都在上面菜单里。");
        sb.append("\n想换 64 位版本、多开、置顶、导出 APK、迁移空间，回「蜥蜴免root修改器」点同一个应用的菜单。");
        stateCard(label == null ? pkg : label, sb.toString());
    }

    String mvOf(String pkg) {
        try {
            int v = Bb.moduleVC(pkg);
            return v > 0 ? "v" + v : "-";
        } catch (Throwable t) {
            return "-";
        }
    }

    void modState() {
        StringBuilder sb = new StringBuilder();
        sb.append("辅助模块：").append(Bb.installed("com.tyxy.ga", 0) ? "已装 " : "未装 ").append(mvOf("com.tyxy.ga")).append('\n');
        sb.append("特效模块：").append(Bb.installed("com.tyxy.fx", 0) ? "已装 " : "未装 ").append(mvOf("com.tyxy.fx")).append('\n');
        sb.append("翻译模块：").append(Bb.installed("com.tyxy.tmod", 0) ? "已装 " : "未装 ").append(mvOf("com.tyxy.tmod")).append('\n');
        sb.append("注入开关：辅助 ").append(Bb.moduleEnabled("com.tyxy.ga") ? "开" : "关")
                .append(" / 特效 ").append(Bb.moduleEnabled("com.tyxy.fx") ? "开" : "关")
                .append(" / 翻译 ").append(Bb.moduleEnabled("com.tyxy.tmod") ? "开" : "关").append('\n');
        if (instErr != null && instErr.length() > 0) {
            sb.append("上次安装异常：").append(instErr).append('\n');
        }
        File p = new File(getFilesDir(), "tyxy_fx.pack");
        sb.append("特效配置：").append(p.exists() ? "已写入" : "还没写").append('\n');
        stateCard("模块状态", sb.toString());
    }

    void open64() {
        try {
            Intent it = getPackageManager().getLaunchIntentForPackage("top.niunaijun.blackboxa64");
            if (it == null) {
                toast("本机没装 64 位修改器");
                return;
            }
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(it);
        } catch (Throwable t) {
            toast("打不开 64 位修改器：" + t);
        }
    }

    void memOpt() {
        final ArrayList<String[]> li = Bb.installedApps(0);
        new Thread(new Runnable() {
            public void run() {
                int n = 0;
                for (int i = 0; i < li.size(); i++) {
                    if (Bb.stop(li.get(i)[0])) {
                        n++;
                    }
                }
                final int c = n;
                h.post(new Runnable() {
                    public void run() {
                        toast("已停掉 " + c + " 个实例");
                        refresh();
                    }
                });
            }
        }).start();
    }

    void pickLocal() {
        ArrayList<String[]> list = new ArrayList<String[]>();
        final ArrayList<String> paths = new ArrayList<String>();
        try {
            android.content.pm.PackageManager pm = getPackageManager();
            java.util.List<android.content.pm.ApplicationInfo> all = pm.getInstalledApplications(0);
            for (int i = 0; i < all.size(); i++) {
                android.content.pm.ApplicationInfo ai = all.get(i);
                if (ai == null || ai.packageName == null) {
                    continue;
                }
                if (ai.packageName.equals(getPackageName()) || ai.packageName.startsWith("top.niunaijun.blackboxa")) {
                    continue;
                }
                if (pm.getLaunchIntentForPackage(ai.packageName) == null) {
                    continue;
                }
                String lb;
                try {
                    lb = String.valueOf(pm.getApplicationLabel(ai));
                } catch (Throwable t) {
                    lb = ai.packageName;
                }
                list.add(new String[]{lb, ai.packageName});
                paths.add(ai.sourceDir);
            }
        } catch (Throwable t) {
        }
        if (list.isEmpty()) {
            toast("读不到本机应用列表");
            return;
        }
        final String[] items = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            items[i] = list.get(i)[0] + "　" + list.get(i)[1];
        }
        new AlertDialog.Builder(this).setTitle("从本机装（只装 32 位的）").setItems(items, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface d, int w) {
                installFromPath(paths.get(w));
            }
        }).show();
    }

    boolean has64(File f) {
        java.util.zip.ZipFile z = null;
        try {
            z = new java.util.zip.ZipFile(f);
            java.util.Enumeration<? extends java.util.zip.ZipEntry> en = z.entries();
            while (en.hasMoreElements()) {
                if (en.nextElement().getName().startsWith("lib/arm64")) {
                    return true;
                }
            }
        } catch (Throwable t) {
        } finally {
            try {
                if (z != null) {
                    z.close();
                }
            } catch (Throwable t) {
            }
        }
        return false;
    }

    void say(String s) {
        if (headSub != null) {
            headSub.setText(s);
        }
    }

    Drawable modIcon(String asset, String pkg) {
        try {
            Drawable d = Bb.iconOf(this, pkg);
            if (d != null) {
                return d;
            }
        } catch (Throwable t) {
        }
        try {
            File f = assetApk(asset);
            android.content.pm.PackageInfo pi = getPackageManager().getPackageArchiveInfo(f.getAbsolutePath(), 0);
            if (pi != null && pi.applicationInfo != null) {
                pi.applicationInfo.sourceDir = f.getAbsolutePath();
                pi.applicationInfo.publicSourceDir = f.getAbsolutePath();
                return pi.applicationInfo.loadIcon(getPackageManager());
            }
        } catch (Throwable t) {
        }
        return null;
    }

    void modsStrip() {
        String[][] mods = new String[][]{{"com.tyxy.ga", "辅助", "田园蜥蜴辅助", "fz.apk"},
                {"com.tyxy.fx", "特效", "田园蜥蜴触控特效", "fx.apk"},
                {"com.tyxy.tmod", "翻译", "田园蜥蜴翻译模块", "tr.apk"}};
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < mods.length; i++) {
            final String pkg = mods[i][0];
            final String label = mods[i][1];
            final String full = mods[i][2];
            LinearLayout card = new LinearLayout(this);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(9), dp(9), dp(9), dp(9));
            GradientDrawable g = grad(0xFF14261E, 0xFF101C17, 14);
            g.setStroke(dp(1), 0x4D7FE6C4);
            card.setBackground(g);
            ImageView iv = new ImageView(this);
            Drawable d = modIcon(mods[i][3], pkg);
            if (d != null) {
                iv.setImageDrawable(d);
            } else {
                iv.setBackground(round(0x337FE6C4, 10));
            }
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(30), dp(30));
            ilp.setMargins(0, 0, dp(8), 0);
            card.addView(iv, ilp);
            LinearLayout tc = new LinearLayout(this);
            tc.setOrientation(LinearLayout.VERTICAL);
            TextView nm = text(label, TXT, 11);
            nm.setSingleLine(true);
            tc.addView(nm);
            boolean inst = Bb.installed(pkg, 0);
            boolean en = Bb.moduleEnabled(pkg);
            tc.addView(text(inst ? (en ? "已装·注入开" : "已装·注入关") : "未装", inst ? (en ? AC : 0xFFFFC46B) : 0xFF9ECDC0, 9));
            card.addView(tc);
            card.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (!Bb.installed(pkg, 0)) {
                        toast(full + " 还没装进 32 容器，点「立即刷新」会自动装");
                        return;
                    }
                    if (!Bb.launch(pkg, 0)) {
                        toast("模块界面起不来，可以先在主应用的设置里改");
                    }
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
            lp.setMargins(i == 0 ? 0 : dp(8), 0, 0, 0);
            row.addView(card, lp);
        }
        body.addView(text("内置模块 辅助 / 特效 / 翻译 · 点一下打开它的设置页", SUB, 10));
        body.addView(row);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.setMargins(0, 0, 0, dp(6));
        body.addView(new View(this), sp);
    }

    void render() {
        body.removeAllViews();
        modsStrip();
        if (apps.size() == 0) {
            LinearLayout empty = new LinearLayout(this);
            empty.setOrientation(LinearLayout.VERTICAL);
            empty.setPadding(dp(18), dp(26), dp(18), dp(26));
            empty.setBackground(grad(0xFF10201A, 0xFF0C1713, 18));
            empty.addView(text("这里还没有应用", TXT, 15));
            TextView d = text("在 64 位「蜥蜴免root修改器」里点一个 32 位应用，它会自动送到这里安装并打开；也可以点下面「＋ 装 32 位 APK」自己选。", SUB, 12);
            d.setLineSpacing(dp(3), 1.2f);
            empty.addView(d);
            body.addView(empty);
            return;
        }
        if (apps.size() > 3) {
            final EditText se = new EditText(this);
            se.setSingleLine(true);
            se.setTextSize(12);
            se.setTextColor(TXT);
            se.setHintTextColor(SUB);
            se.setHint("搜应用名或包名");
            se.setBackground(round(0x14FFFFFF, 12));
            se.setPadding(dp(12), dp(7), dp(12), dp(7));
            se.setText(q32);
            try {
                se.setSelection(q32.length());
            } catch (Throwable tS) {
            }
            se.addTextChangedListener(new TextWatcher() {
                public void beforeTextChanged(CharSequence s, int a, int b, int c) {
                }

                public void onTextChanged(CharSequence s, int a, int b, int c) {
                }

                public void afterTextChanged(Editable s) {
                    String nv = s == null ? "" : s.toString().trim();
                    if (nv.equals(q32)) {
                        return;
                    }
                    q32 = nv;
                    render();
                }
            });
            body.addView(se);
        }
        int shown = 0;
        ArrayList<String[]> vis = new ArrayList<String[]>();
        for (int i = 0; i < apps.size(); i++) {
            String pk = apps.get(i)[0];
            String lb0 = apps.get(i)[1];
            String name0 = lb0 == null || lb0.length() == 0 ? pk : lb0;
            if (q32.length() > 0
                    && !name0.toLowerCase().contains(q32.toLowerCase())
                    && !pk.toLowerCase().contains(q32.toLowerCase())) {
                continue;
            }
            vis.add(apps.get(i));
        }
        shown = vis.size();
        body.addView(text("已装 " + apps.size() + " 个" + (q32.length() > 0 ? " · 命中 " + shown : "")
                + " · 点一下启动，长按有菜单", SUB, 11));
        if (shown == 0) {
            body.addView(text("没有匹配「" + q32 + "」的应用，清空搜索框看重全部。", SUB, 11));
            return;
        }
        for (int i = 0; i < vis.size(); i++) {
            final String pkg = vis.get(i)[0];
            String lb = vis.get(i)[1];
            final String label = lb == null || lb.length() == 0 ? pkg : lb;
            LinearLayout card = new LinearLayout(this);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(12), dp(12), dp(12), dp(12));
            card.setBackground(grad(CARD, 0xFF121E1A, 16));
            ImageView iv = new ImageView(this);
            int oi = apps.indexOf(vis.get(i));
            Drawable d = oi >= 0 && icons.size() > oi ? icons.get(oi) : null;
            if (d != null) {
                iv.setImageDrawable(d);
            } else {
                iv.setBackground(round(0x1AFFFFFF, 12));
            }
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(44), dp(44));
            ilp.setMargins(0, 0, dp(12), 0);
            card.addView(iv, ilp);
            LinearLayout tc = new LinearLayout(this);
            tc.setOrientation(LinearLayout.VERTICAL);
            tc.addView(text(label, TXT, 14));
            tc.addView(text(pkg, SUB, 10));
            card.addView(tc, new LinearLayout.LayoutParams(0, -2, 1f));
            Button go = chip("启动", true);
            go.setLayoutParams(new LinearLayout.LayoutParams(dp(64), dp(36)));
            go.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    launchApp(pkg, label);
                }
            });
            card.addView(go);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
            clp.setMargins(0, 0, 0, dp(8));
            card.setLayoutParams(clp);
            card.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    launchApp(pkg, label);
                }
            });
            card.setOnLongClickListener(new View.OnLongClickListener() {
                public boolean onLongClick(View v) {
                    menu(pkg, label);
                    return true;
                }
            });
            body.addView(card);
        }
        body.addView(text("32 位容器只跑 32 位应用；64 位应用请用 64 位修改器。两个容器都内置同一套模块。", SUB, 10));
    }

    void restartApp(final String pkg, final String label) {
        toast("正在重启 " + label + "…");
        new Thread(new Runnable() {
            public void run() {
                boolean sent = false;
                try {
                    sent = Bb.stop(pkg);
                } catch (Throwable t) {
                }
                try {
                    Thread.sleep(sent ? 750 : 200);
                } catch (Throwable t) {
                }
                try {
                    Bb.stop(pkg);
                } catch (Throwable t) {
                }
                try {
                    Thread.sleep(300);
                } catch (Throwable t) {
                }
                h.post(new Runnable() {
                    public void run() {
                        launchApp(pkg, label);
                    }
                });
            }
        }, "tyxy-restart32").start();
    }

    void menu(final String pkg, final String label) {
        final String[] items = new String[]{"启动", "重新启动", "停止", "清空数据", "卸载", "复制包名", "应用信息"};
        new AlertDialog.Builder(this).setTitle(label).setItems(items, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface d, int w) {
                String pick = (w >= 0 && w < items.length) ? items[w] : "";
                if ("启动".equals(pick)) {
                    launchApp(pkg, label);
                } else if ("重新启动".equals(pick)) {
                    restartApp(pkg, label);
                } else if ("停止".equals(pick)) {
                    toast(Bb.stop(pkg) ? "已停止" : "停止失败，可能没在跑");
                } else if ("清空数据".equals(pick)) {
                    toast(wipe(pkg) ? "已清空数据" : "清空失败");
                } else if ("卸载".equals(pick)) {
                    if (Bb.uninstall(pkg, 0)) {
                        toast("已卸载");
                        refresh();
                    } else {
                        toast("卸载失败");
                    }
                } else if ("复制包名".equals(pick)) {
                    try {
                        ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                        cm.setPrimaryClip(ClipData.newPlainText("pkg", pkg));
                        toast("已复制");
                    } catch (Throwable t) {
                        toast("复制失败");
                    }
                } else {
                    appInfo(pkg, label);
                }
            }
        }).show();
    }

    boolean wipe(String pkg) {
        try {
            File d = new File(new File(getFilesDir().getParentFile(), "blackbox/data/user/0"), pkg);
            if (d.exists()) {
                rm(d);
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    void rm(File f) {
        if (f.isDirectory()) {
            File[] fs = f.listFiles();
            if (fs != null) {
                for (int i = 0; i < fs.length; i++) {
                    rm(fs[i]);
                }
            }
        }
        f.delete();
    }

    void backToBox() {
        try {
            Intent i = new Intent();
            i.setClassName("top.niunaijun.blackboxa64", "com.tyxy.box.Box");
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            i.putExtra("from32", true);
            startActivity(i);
        } catch (Throwable t) {
            toast("没找到 64 位容器，可能被卸载了");
        }
    }

    void toast(String s) {
        android.widget.Toast.makeText(this, s, android.widget.Toast.LENGTH_SHORT).show();
    }

    void launchApp(final String pkg, final String label) {
        say("正在启动 " + label + "…");
        new Thread(new Runnable() {
            public void run() {
                final boolean ok = Bb.launch(pkg, 0);
                h.post(new Runnable() {
                    public void run() {
                        say(ok ? "已启动 " + label : "启动失败：" + label + "，多半不是 32 位应用，换 64 位修改器");
                    }
                });
            }
        }).start();
    }

    void pickApk() {
        try {
            Intent i = new Intent(Intent.ACTION_GET_CONTENT);
            i.setType("*/*");
            i.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(i, "选 32 位 APK"), 77);
        } catch (Throwable t) {
            toast("打不开选择器：" + t);
        }
    }

    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 77 && res == RESULT_OK && data != null && data.getData() != null) {
            installUri(data.getData());
        }
    }

    void handle(Intent i) {
        if (i == null) {
            return;
        }
        Uri u = i.getData();
        String path = i.getStringExtra("path");
        final String pkg = i.getStringExtra("pkg");
        if (u != null) {
            installUri(u);
        } else if (path != null && path.length() > 0) {
            installFromPath(path);
        } else if (pkg != null && pkg.length() > 0) {
            if (Bb.installed(pkg, 0)) {
                launchApp(pkg, pkg);
            } else {
                stateCard("这里还没装 " + pkg, "可能被卸载了。回 64 位修改器再点一次这个应用，会重新送过来安装。");
            }
        }
    }

    void installUri(final Uri uri) {
        busy++;
        showState("正在接收安装包…", "从 64 位那边接过来的，读完就装。");
        new Thread(new Runnable() {
            public void run() {
                String err = null;
                try {
                    File dir = new File(getFilesDir(), "in");
                    if (!dir.exists()) {
                        dir.mkdirs();
                    }
                    File f = new File(dir, "incoming.apk");
                    InputStream is = getContentResolver().openInputStream(uri);
                    FileOutputStream os = new FileOutputStream(f);
                    byte[] buf = new byte[65536];
                    int n;
                    while ((n = is.read(buf)) > 0) {
                        os.write(buf, 0, n);
                    }
                    os.close();
                    is.close();
                    err = doInstall(f);
                } catch (Throwable t) {
                    err = String.valueOf(t);
                }
                final String e2 = err;
                if (e2 != null) {
                    h.post(new Runnable() {
                        public void run() {
                            busy--;
                            showState("装不上", e2);
                        }
                    });
                }
            }
        }).start();
    }

    void installFromPath(final String path) {
        File f = new File(path);
        if (!f.exists() || f.length() < 1024) {
            File alt = new File("/sdcard/LizardBox/bridge", f.getName());
            if (alt.exists()) {
                f = alt;
            }
        }
        if (!f.exists() || f.length() < 1024) {
            showState("找不到安装包", "路径：" + path + "\n\n64 位那边可能没把文件放到公共目录 /sdcard/LizardBox/bridge/。回 64 位修改器里再点一次那个应用即可。");
            return;
        }
        final File ff = f;
        busy++;
        showState("正在用 32 位内核安装…", "文件：" + ff.getName() + "（" + (ff.length() / 1024) + " KB）");
        new Thread(new Runnable() {
            public void run() {
                String r = doInstall(ff);
                if (r != null) {
                    final String rr = r;
                    h.post(new Runnable() {
                        public void run() {
                            busy--;
                            showState("装不上", rr);
                        }
                    });
                }
            }
        }).start();
    }

    String doInstall(File f) {
        if (has64(f)) {
            return "这个包里带 64 位 so，32 位容器跑不了。请回 64 位「蜥蜴免root修改器」里装。";
        }
        String pkg = "";
        try {
            android.content.pm.PackageInfo pi = getPackageManager().getPackageArchiveInfo(f.getAbsolutePath(), 0);
            if (pi != null) {
                pkg = pi.packageName;
            }
        } catch (Throwable t) {
        }
        if (pkg.length() == 0) {
            return "读不出包名，这个文件不是正常 apk（分卷包 .apks/.xapk 不支持）。";
        }
        final String p = pkg;
        h.post(new Runnable() {
            public void run() {
                showState("正在装 " + p + "…", "装到 32 位容器的空间 0。");
            }
        });
        String r = Bb.installed(p, 0) ? "ok" : Bb.install(f, 0);
        if (!"ok".equals(r) && !Bb.installed(p, 0)) {
            return r + "\n\n若提示不兼容，说明这个应用其实带了 64 位 so，请回 64 位修改器里装。";
        }
        final boolean ok = Bb.launch(p, 0);
        h.post(new Runnable() {
            public void run() {
                busy--;
                done(ok, p);
            }
        });
        return null;
    }

    void done(boolean ok, String pkg) {
        body.removeAllViews();
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(18), dp(20), dp(18), dp(18));
        c.setBackground(grad(wash(AC, CARD, 0.18f), CARD, 18));
        c.addView(text(ok ? "已装好并启动" : "已装好", TXT, 16));
        TextView d = text(ok ? "切过去就能用。回来能在这里看到它的卡片，点一下再启动。" : "启动没成功，在列表里点一下它重试。", SUB, 12);
        d.setLineSpacing(dp(3), 1.2f);
        c.addView(d);
        Button go = chip("看应用列表", true);
        go.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                refresh();
            }
        });
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, dp(40));
        blp.setMargins(0, dp(12), 0, 0);
        c.addView(go, blp);
        body.addView(c);
        h.postDelayed(new Runnable() {
            public void run() {
                if (busy == 0) {
                    refresh();
                }
            }
        }, 900);
    }

    void showState(String title, String desc) {
        stateCard(title, desc);
    }

    LinearLayout stateCard(String title, String desc) {
        body.removeAllViews();
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(18), dp(20), dp(18), dp(18));
        c.setBackground(grad(CARD, 0xFF101C18, 18));
        c.addView(text(title, TXT, 16));
        TextView d = text(desc, SUB, 12);
        d.setTextIsSelectable(true);
        d.setLineSpacing(dp(3), 1.25f);
        c.addView(d);
        Button back = chip("回到列表", false);
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                refresh();
            }
        });
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, dp(40));
        blp.setMargins(0, dp(12), 0, 0);
        c.addView(back, blp);
        body.addView(c);
        return c;
    }

    String q32 = "";
    static String instErr = "";

    void refresh() {
        say("正在读应用列表…");
        new Thread(new Runnable() {
            public void run() {
                ArrayList<String[]> raw = Bb.installedApps(0);
                final ArrayList<String[]> list = new ArrayList<String[]>();
                for (int i = 0; i < raw.size(); i++) {
                    String pk = raw.get(i)[0];
                    if ("com.tyxy.ga".equals(pk) || "com.tyxy.fx".equals(pk) || "com.tyxy.tmod".equals(pk)) {
                        continue;
                    }
                    list.add(raw.get(i));
                }
                h.post(new Runnable() {
                    public void run() {
                        apps.clear();
                        apps.addAll(list);
                        icons.clear();
                        for (int i = 0; i < apps.size(); i++) {
                            icons.add(Bb.iconOf(K32.this, apps.get(i)[0]));
                        }
                        render();
                        Set32.autoScan();
                        bootMods();
                        say("32 位容器 · 已装 " + apps.size() + " 个应用");
                    }
                });
            }
        }).start();
    }
}
