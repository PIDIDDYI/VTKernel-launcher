package com.example.root;

import android.content.Context;
import java.io.*;

public class RootScriptRunner {

    public interface LogCallback {
        void onLine(String line);
    }

    public static void run(Context ctx, String assetName,
                           boolean launchedBefore, LogCallback log) throws Exception {
        File tmp = new File(ctx.getCacheDir(), assetName);
        InputStream in = ctx.getAssets().open(assetName);
        OutputStream out = new FileOutputStream(tmp);
        try {
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
        } finally {
            in.close();
            out.close();
        }
        String dst = "/data/local/tmp/" + assetName;

        Process p = Runtime.getRuntime().exec("su");
        OutputStream os = p.getOutputStream();

        readAsync(p.getInputStream(), "", log);
        readAsync(p.getErrorStream(), "ERR: ", log);

        send(os, "cp '" + tmp.getAbsolutePath() + "' " + dst);
        send(os, "chmod 777 " + dst);
        send(os, "sh " + dst);

        Thread.sleep(10000);

        String[] keys;
        if (launchedBefore) {
            keys = new String[]{"0", "1", "2", "1", "2"};
        } else {
            keys = new String[]{"1", "2", "1", "2"};
        }

        for (int i = 0; i < keys.length; i++) {
            send(os, keys[i]);
            Thread.sleep(200);
        }
    }

    private static void send(OutputStream os, String line) throws IOException {
        os.write((line + "\n").getBytes());
        os.flush();
    }

    private static void readAsync(final InputStream is, final String prefix,
                                  final LogCallback log) {
        new Thread(new Runnable() {
            public void run() {
                try {
                    BufferedReader r = new BufferedReader(new InputStreamReader(is));
                    String line;
                    while ((line = r.readLine()) != null) {
                        log.onLine(prefix + line);
                    }
                } catch (IOException e) {
                }
            }
        }).start();
    }
}
