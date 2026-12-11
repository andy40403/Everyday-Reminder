package com.everyday.reminder;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Process;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/* loaded from: classes.dex */
final class AppCache {
    private static final String DIR_ICONS = "icons";
    private static final String FILE = "apps_cache.txt";
    private static final int ICON_PX = 96;
    private static final Object LOCK = new Object();

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public interface Progress {
        void onStep(int i, int i2);
    }

    private AppCache() {
    }

    private static File file(Context context) {
        return new File(context.getFilesDir(), FILE);
    }

    private static File iconDir(Context context) {
        File file = new File(context.getFilesDir(), DIR_ICONS);
        if (!file.exists()) {
            file.mkdirs();
        }
        return file;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean exists(Context context) {
        return file(context).exists();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static List<String[]> read(Context context) {
        File file = file(context);
        if (!file.exists()) {
            return null;
        }
        ArrayList arrayList = new ArrayList();
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"));
            while (true) {
                try {
                    String readLine = bufferedReader.readLine();
                    if (readLine == null) {
                        bufferedReader.close();
                        return arrayList;
                    }
                    int indexOf = readLine.indexOf('\t');
                    if (indexOf > 0) {
                        arrayList.add(new String[]{readLine.substring(0, indexOf), readLine.substring(indexOf + 1)});
                    }
                } finally {
                }
            }
        } catch (IOException e) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static Drawable loadIcon(Context context, PackageManager packageManager, String str) {
        Bitmap decodeFile;
        File file = new File(iconDir(context), str + ".png");
        if (file.exists() && (decodeFile = BitmapFactory.decodeFile(file.getAbsolutePath())) != null) {
            return new BitmapDrawable(context.getResources(), decodeFile);
        }
        try {
            return packageManager.getApplicationIcon(str);
        } catch (PackageManager.NameNotFoundException e) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void rebuild(Context context) {
        rebuild(context, null);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void rebuild(Context context, final Progress progress) {
        synchronized (LOCK) {
            final PackageManager packageManager = context.getPackageManager();
            ArrayList arrayList = LauncherApps.userApps(packageManager);
            final int size = arrayList.size();
            final String[] strArr = new String[size];
            final AtomicInteger atomicInteger = new AtomicInteger(0);
            final Context applicationContext = context.getApplicationContext();
            ExecutorService newFixedThreadPool = Executors.newFixedThreadPool(Math.max(2, Math.min(5, Runtime.getRuntime().availableProcessors())));
            for (int i = 0; i < size; i++) {
                final int idx = i;
                final ResolveInfo resolveInfo2 = (ResolveInfo) arrayList.get(idx);
                newFixedThreadPool.execute(new Runnable() { // from class: com.everyday.reminder.AppCache.1
                    @Override // java.lang.Runnable
                    public void run() {
                        Process.setThreadPriority(-1);
                        String str = resolveInfo2.activityInfo.packageName;
                        String replace = resolveInfo2.loadLabel(packageManager).toString().replace('\t', ' ').replace('\n', ' ').replace('\r', ' ');
                        AppCache.saveIcon(applicationContext, str, resolveInfo2.loadIcon(packageManager));
                        strArr[idx] = str + "\t" + replace + "\n";
                        int incrementAndGet = atomicInteger.incrementAndGet();
                        if (progress != null) {
                            progress.onStep(incrementAndGet, size);
                        }
                    }
                });
            }
            newFixedThreadPool.shutdown();
            try {
                newFixedThreadPool.awaitTermination(10L, TimeUnit.MINUTES);
            } catch (InterruptedException e) {
            }
            StringBuilder sb = new StringBuilder();
            for (String str : strArr) {
                if (str != null) {
                    sb.append(str);
                }
            }
            writeAtomic(context, FILE, sb.toString());
        }
    }

    private static void writeAtomic(Context context, String str, String str2) {
        File file = new File(context.getFilesDir(), str + ".tmp");
        try {
            OutputStreamWriter outputStreamWriter = new OutputStreamWriter(new FileOutputStream(file), "UTF-8");
            try {
                outputStreamWriter.write(str2);
                outputStreamWriter.close();
                file.renameTo(new File(context.getFilesDir(), str));
            } finally {
            }
        } catch (IOException e) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void saveIcon(Context context, String str, Drawable drawable) {
        if (drawable != null) {
            try {
                Bitmap createBitmap = Bitmap.createBitmap(ICON_PX, ICON_PX, Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(createBitmap);
                drawable.setBounds(0, 0, ICON_PX, ICON_PX);
                drawable.draw(canvas);
                FileOutputStream fileOutputStream = new FileOutputStream(new File(iconDir(context), str + ".png"));
                createBitmap.compress(Bitmap.CompressFormat.PNG, 100, fileOutputStream);
                fileOutputStream.close();
                createBitmap.recycle();
            } catch (Exception e) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void warmUpIfNeeded(Context context) {
        if (!exists(context)) {
            final Context applicationContext = context.getApplicationContext();
            Workers.dedicated(new Runnable() { // from class: com.everyday.reminder.AppCache.2
                @Override // java.lang.Runnable
                public void run() {
                    Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
                    if (!AppCache.exists(applicationContext)) {
                        AppCache.rebuild(applicationContext);
                    }
                }
            }, "app-cache");
        }
    }
}
