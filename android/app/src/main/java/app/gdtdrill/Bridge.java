package app.gdtdrill;

import android.app.Activity;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.webkit.JavascriptInterface;

public class Bridge implements Runnable {
    private final Activity act;

    Bridge(Activity act) {
        this.act = act;
    }

    @JavascriptInterface
    public void setReminder(boolean on, int h, int m) {
        try {
            act.getSharedPreferences(Reminder.PREFS, Context.MODE_PRIVATE).edit()
                    .putBoolean("on", on).putInt("h", h).putInt("m", m).apply();
            Reminder.schedule(act);
            if (on) act.runOnUiThread(this);
        } catch (Throwable ignored) {
        }
    }

    @JavascriptInterface
    public void setStatus(String day, int today, int goal, int streak) {
        try {
            act.getSharedPreferences(Reminder.PREFS, Context.MODE_PRIVATE).edit()
                    .putString("day", day).putInt("today", today).putInt("goal", goal).putInt("streak", streak).apply();
        } catch (Throwable ignored) {
        }
    }

    @JavascriptInterface
    public boolean notifAllowed() {
        try {
            NotificationManager nm = (NotificationManager) act.getSystemService(Context.NOTIFICATION_SERVICE);
            return nm.areNotificationsEnabled();
        } catch (Throwable t) {
            return false;
        }
    }

    @JavascriptInterface
    public void testNotify() {
        try {
            Reminder.notify(act, "通知のテストです。毎日この形でお知らせします。");
        } catch (Throwable ignored) {
        }
    }

    @JavascriptInterface
    public String saveImage(String base64, String fileName) {
        try {
            byte[] data = android.util.Base64.decode(base64, android.util.Base64.DEFAULT);
            String name = fileName.replaceAll("[\\\\/:*?\"<>|]", "_");
            if (Build.VERSION.SDK_INT >= 29) {
                android.content.ContentValues v = new android.content.ContentValues();
                v.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, name);
                v.put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "image/png");
                v.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH,
                        android.os.Environment.DIRECTORY_PICTURES + "/幾何公差ドリル");
                v.put(android.provider.MediaStore.MediaColumns.IS_PENDING, 1);
                android.content.ContentResolver cr = act.getContentResolver();
                android.net.Uri uri = cr.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
                if (uri == null) return "画像を保存できませんでした";
                try (java.io.OutputStream os = cr.openOutputStream(uri)) {
                    if (os == null) throw new java.io.IOException("no stream");
                    os.write(data);
                } catch (Throwable e) {
                    cr.delete(uri, null, null);
                    return "画像を保存できませんでした";
                }
                android.content.ContentValues done = new android.content.ContentValues();
                done.put(android.provider.MediaStore.MediaColumns.IS_PENDING, 0);
                cr.update(uri, done, null, null);
                return "ピクチャの「幾何公差ドリル」に保存しました";
            } else {
                java.io.File dir = act.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES);
                if (dir == null) return "画像を保存できませんでした";
                if (!dir.exists()) dir.mkdirs();
                java.io.File f = new java.io.File(dir, name);
                try (java.io.FileOutputStream os = new java.io.FileOutputStream(f)) {
                    os.write(data);
                }
                return "保存しました（アプリ専用のフォルダ。アンインストールすると消えます）：" + f.getAbsolutePath();
            }
        } catch (Throwable t) {
            return "画像を保存できませんでした";
        }
    }

    @Override
    public void run() {
        if (Build.VERSION.SDK_INT >= 33
                && act.checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
            act.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        }
    }
}
