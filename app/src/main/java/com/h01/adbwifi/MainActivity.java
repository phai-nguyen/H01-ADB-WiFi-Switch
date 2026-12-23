package com.h01.adbwifi;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.net.Socket;
import java.net.InetSocketAddress;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

public class MainActivity extends Activity {
    TextView status;
    Handler handler = new Handler();
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(12, 12, 12, 12);
        root.setBackgroundColor(Color.WHITE);
        TextView title = new TextView(this);
        title.setText("H01 ADB Wi-Fi"); title.setTextSize(22); title.setTextColor(Color.BLACK); title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, 48));
        status = new TextView(this); status.setTextSize(15); status.setTextColor(Color.DKGRAY); status.setText("Đang kiểm tra...");
        root.addView(status, new LinearLayout.LayoutParams(-1, 72));
        Button on = button("BẬT ADB Wi-Fi", root);
        Button off = button("TẮT ADB Wi-Fi", root);
        Button check = button("KIỂM TRA", root);
        on.setOnClickListener(v -> execute(true));
        off.setOnClickListener(v -> execute(false));
        check.setOnClickListener(v -> checkPort("Trạng thái"));
        setContentView(root);
        checkPort("Trạng thái");
    }
    private Button button(String text, LinearLayout root) {
        Button b = new Button(this); b.setText(text); b.setTextSize(16); b.setAllCaps(false);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, 58); p.bottomMargin = 8; root.addView(b,p); return b;
    }
    private void execute(boolean enable) {
        status.setText("Đang yêu cầu quyền Magisk...");
        new Thread(() -> {
            String command = enable ? "setprop service.adb.tcp.port 5555; stop adbd; start adbd" : "setprop service.adb.tcp.port -1; stop adbd; start adbd";
            String output = ""; int exit = -1;
            try {
                Process p = new ProcessBuilder("su", "-c", command).redirectErrorStream(true).start();
                BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
                StringBuilder sb = new StringBuilder(); String line;
                while ((line = reader.readLine()) != null && sb.length() < 1500) sb.append(line).append('\n');
                if (p.waitFor(12, TimeUnit.SECONDS)) exit = p.exitValue(); else p.destroy();
                output = sb.toString();
            } catch (Exception e) { output = e.toString(); }
            final String msg = "Lệnh " + (enable ? "bật" : "tắt") + " (mã " + exit + "): " + output;
            handler.postDelayed(() -> checkPort(msg), 1200);
        }).start();
    }
    private void checkPort(String prefix) {
        new Thread(() -> {
            boolean open = false;
            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress("127.0.0.1", 5555), 1200); open = true;
            } catch (Exception ignored) { }
            final boolean found = open;
            handler.post(() -> status.setText(prefix + "\nCổng 5555: " + (found ? "ĐANG MỞ" : "ĐANG ĐÓNG") + "\nIP H01: xem mục Bộ định tuyến trên iPhone"));
        }).start();
    }
}
