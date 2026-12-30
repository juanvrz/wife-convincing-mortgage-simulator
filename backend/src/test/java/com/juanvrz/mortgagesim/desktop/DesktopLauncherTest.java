package com.juanvrz.mortgagesim.desktop;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetAddress;
import java.net.ServerSocket;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class DesktopLauncherTest {

    @LocalServerPort
    private int port;

    @Test
    void recognisesACopyAlreadyRunning() {
        assertThat(DesktopLauncher.isSimulatorRunningOn(port)).isTrue();
    }

    @Test
    void detectsPortsTakenByOtherPrograms() throws Exception {
        int taken;
        try (ServerSocket other = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))) {
            taken = other.getLocalPort();
            assertThat(DesktopLauncher.isFree(taken)).isFalse();
        }
        assertThat(DesktopLauncher.isFree(taken)).isTrue();
        assertThat(DesktopLauncher.isSimulatorRunningOn(taken)).isFalse();
    }
}
