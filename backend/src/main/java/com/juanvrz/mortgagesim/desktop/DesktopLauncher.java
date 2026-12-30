package com.juanvrz.mortgagesim.desktop;

import com.juanvrz.mortgagesim.MortgageSimulatorApplication;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.context.WebServerApplicationContext;

/**
 * Starts the simulator as a desktop program: opens the browser by itself and shows a small
 * window that switches everything off when closed.
 */
public final class DesktopLauncher {

    /** Fixed so that a second double click finds the copy already running. */
    static final int PREFERRED_PORT = 18765;

    private DesktopLauncher() {}

    public static void launch(String[] args) {
        if (isSimulatorRunningOn(PREFERRED_PORT)) {
            LauncherWindow.openBrowser(urlFor(PREFERRED_PORT));
            return;
        }
        LauncherWindow window = LauncherWindow.open();
        try {
            var context = new SpringApplicationBuilder(MortgageSimulatorApplication.class)
                    .headless(false)
                    .run(serverArguments(args, isFree(PREFERRED_PORT) ? PREFERRED_PORT : 0));
            int port = ((WebServerApplicationContext) context).getWebServer().getPort();
            window.ready(urlFor(port));
        } catch (RuntimeException e) {
            window.failed(e);
        }
    }

    /** Only this computer can connect, which also avoids the Windows firewall prompt. */
    private static String[] serverArguments(String[] args, int port) {
        String[] all = Arrays.copyOf(args, args.length + 2);
        all[args.length] = "--server.address=127.0.0.1";
        all[args.length + 1] = "--server.port=" + port;
        return all;
    }

    private static URI urlFor(int port) {
        return URI.create("http://localhost:" + port);
    }

    static boolean isSimulatorRunningOn(int port) {
        try {
            URL health = URI.create("http://127.0.0.1:" + port + "/api/health").toURL();
            HttpURLConnection connection = (HttpURLConnection) health.openConnection();
            connection.setConnectTimeout(500);
            connection.setReadTimeout(1000);
            try (var body = connection.getInputStream()) {
                return "ok".equals(new String(body.readNBytes(16), StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            return false;
        }
    }

    static boolean isFree(int port) {
        try (ServerSocket socket = new ServerSocket(port, 1, InetAddress.getByName("127.0.0.1"))) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
