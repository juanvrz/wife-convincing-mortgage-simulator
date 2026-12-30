package com.juanvrz.mortgagesim;

import com.juanvrz.mortgagesim.desktop.DesktopLauncher;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MortgageSimulatorApplication {

    public static void main(String[] args) {
        // Set by the packaged .exe; everything else runs as a plain web server.
        if (Boolean.getBoolean("mortgagesim.desktop")) {
            DesktopLauncher.launch(args);
        } else {
            SpringApplication.run(MortgageSimulatorApplication.class, args);
        }
    }
}
