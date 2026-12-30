package com.juanvrz.mortgagesim.desktop;

import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.Locale;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Small control window. Closing it stops the simulator. */
final class LauncherWindow {

    /** Spanish, or a language of Spain on the computer: Spanish texts. Anything else: English. */
    private static final boolean SPANISH = Set.of("es", "ca", "eu", "gl").contains(Locale.getDefault().getLanguage());
    private static final String TITLE = text("Simulador de hipoteca", "Mortgage simulator");

    private final JFrame frame = new JFrame(TITLE);
    private final JLabel status = new JLabel(text("Arrancando…", "Starting…"));
    private final JLabel detail = new JLabel(text("Tarda unos segundos.", "This takes a few seconds."));
    private final JButton browse = new JButton(text("Abrir en el navegador", "Open in browser"));

    private URI url;

    private LauncherWindow() {
        status.setFont(status.getFont().deriveFont(Font.BOLD, status.getFont().getSize2D() + 3));

        JPanel text = new JPanel(new BorderLayout(0, 6));
        text.add(status, BorderLayout.NORTH);
        text.add(detail, BorderLayout.CENTER);

        JButton stop = new JButton(text("Apagar", "Stop"));
        stop.addActionListener(event -> System.exit(0));
        browse.setEnabled(false);
        browse.addActionListener(event -> openBrowser(url));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setBorder(BorderFactory.createEmptyBorder(0, -8, 0, 0));
        buttons.add(browse);
        buttons.add(stop);

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        content.add(text, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);

        URL icon = LauncherWindow.class.getResource("/icon.png");
        if (icon != null) {
            frame.setIconImage(new ImageIcon(icon).getImage());
        }
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(content);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static String text(String spanish, String english) {
        return SPANISH ? spanish : english;
    }

    static LauncherWindow open() {
        LauncherWindow[] window = new LauncherWindow[1];
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            SwingUtilities.invokeAndWait(() -> window[0] = new LauncherWindow());
        } catch (Exception e) {
            throw new IllegalStateException("Could not open the launcher window", e);
        }
        return window[0];
    }

    void ready(URI address) {
        SwingUtilities.invokeLater(() -> {
            url = address;
            status.setText(text("El simulador está en marcha", "The simulator is running"));
            detail.setText("<html>" + text("Se abre en el navegador: ", "It opens in your browser: ") + address + "<br>"
                    + text("Cierra esta ventana cuando termines para apagarlo.",
                            "Close this window when you finish to stop it.") + "</html>");
            browse.setEnabled(true);
            browse.requestFocusInWindow();
            frame.pack();
            openBrowser(address);
        });
    }

    void failed(Exception cause) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(frame, text("El simulador no ha podido arrancar.",
                    "The simulator could not start.") + "\n" + cause.getMessage(),
                    TITLE, JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        });
    }

    static void openBrowser(URI address) {
        try {
            Desktop.getDesktop().browse(address);
        } catch (IOException | UnsupportedOperationException e) {
            JOptionPane.showMessageDialog(null, text("Abre esta dirección en tu navegador:",
                    "Open this address in your browser:") + "\n" + address,
                    TITLE, JOptionPane.INFORMATION_MESSAGE);
        }
    }

}
