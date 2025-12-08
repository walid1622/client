package main.java.client.ui;
import client.rmi.RmiClient;
import client.udp.UdpClockListener;
import shared.Question;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
public class LoginFrame extends JFrame {
    // Palette de couleurs
    private static final Color NAVY_BLUE = new Color(25, 42, 86);
    private static final Color LIGHT_BLUE = new Color(58, 96, 161);
    private static final Color ACCENT_BLUE = new Color(76, 175, 240);
    private static final Color SOFT_WHITE = new Color(248, 249, 250);
    private static final Color SUCCESS_GREEN = new Color(46, 204, 113);
    private static final Color ERROR_RED = new Color(231, 76, 60);
    private static final Color GOLD = new Color(241, 196, 15);

    private JTextField tfName;
    private JTextField tfHost;
    private JTextField tfOffset;
    private JLabel lblStatus;
    private JButton btnConnect;
    private JPanel statusPanel;

    public LoginFrame() {
        super("SyncCenter Contest");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 650);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponents();
    }

    private void initComponents() {
        // Panel principal avec dégradé
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth(), h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, NAVY_BLUE, 0, h, LIGHT_BLUE);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        backgroundPanel.setLayout(new BorderLayout());
        setContentPane(backgroundPanel);

        JPanel mainPanel = new JPanel();
        mainPanel.setOpaque(false);
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(40, 50, 40, 50));

        // Logo/Icône avec cercle décoratif
        JPanel logoPanel = createLogoPanel();
        mainPanel.add(logoPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Titre principal
        JLabel titleLabel = new JLabel("SYNCCENTER CONTEST");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Plateforme de Quiz en Temps Réel");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(ACCENT_BLUE);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(subtitleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 40)));

        // Panel blanc arrondi pour les champs
        JPanel formPanel = createFormPanel();
        mainPanel.add(formPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        // Bouton de connexion stylisé
        btnConnect = createStyledButton("SE CONNECTER", ACCENT_BLUE);
        btnConnect.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnConnect.addActionListener(e -> onConnect());
        mainPanel.add(btnConnect);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Panel de statut
        statusPanel = new JPanel();
        statusPanel.setOpaque(false);
        statusPanel.setMaximumSize(new Dimension(400, 50));
        lblStatus = new JLabel(" ");
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStatus.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusPanel.add(lblStatus);
        mainPanel.add(statusPanel);

        mainPanel.add(Box.createVerticalGlue());

        backgroundPanel.add(mainPanel, BorderLayout.CENTER);

        // Footer
        JLabel footerLabel = new JLabel("© 2024 SyncCenter - Tous droits réservés");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        footerLabel.setForeground(new Color(255, 255, 255, 150));
        footerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        footerLabel.setBorder(new EmptyBorder(10, 0, 10, 0));
        backgroundPanel.add(footerLabel, BorderLayout.SOUTH);
    }

    private JPanel createLogoPanel() {
        JPanel logoPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int size = 80;
                int x = (getWidth() - size) / 2;
                int y = 10;

                // Cercle extérieur doré
                g2d.setColor(GOLD);
                g2d.fillOval(x - 5, y - 5, size + 10, size + 10);

                // Cercle principal
                g2d.setColor(ACCENT_BLUE);
                g2d.fillOval(x, y, size, size);

                // Icône "Q" pour Quiz
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 48));
                FontMetrics fm = g2d.getFontMetrics();
                String letter = "Q";
                int textX = x + (size - fm.stringWidth(letter)) / 2;
                int textY = y + ((size - fm.getHeight()) / 2) + fm.getAscent();
                g2d.drawString(letter, textX, textY);
            }
        };
        logoPanel.setOpaque(false);
        logoPanel.setPreferredSize(new Dimension(400, 100));
        logoPanel.setMaximumSize(new Dimension(400, 100));
        return logoPanel;
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_BLUE, 2, true),
                new EmptyBorder(25, 30, 25, 30)
        ));
        formPanel.setMaximumSize(new Dimension(400, 280));

        // Champ Nom
        tfName = createStyledTextField("CentreA");
        formPanel.add(createFieldPanel("🏢 Nom du Centre", tfName));
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Champ Host
        tfHost = createStyledTextField("localhost");
        formPanel.add(createFieldPanel("🌐 Serveur (Host)", tfHost));
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Champ Offset
        tfOffset = createStyledTextField("1");
        formPanel.add(createFieldPanel("🕐 Fuseau Horaire (UTC)", tfOffset));

        return formPanel;
    }

    private JPanel createFieldPanel(String labelText, JTextField textField) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout(0, 5));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(340, 65));

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(NAVY_BLUE);
        panel.add(label, BorderLayout.NORTH);
        panel.add(textField, BorderLayout.CENTER);

        return panel;
    }

    private JTextField createStyledTextField(String defaultValue) {
        JTextField field = new JTextField(defaultValue);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(340, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LIGHT_BLUE, 2, true),
                new EmptyBorder(5, 10, 5, 10)
        ));

        // Effet de focus
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ACCENT_BLUE, 2, true),
                        new EmptyBorder(5, 10, 5, 10)
                ));
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(LIGHT_BLUE, 2, true),
                        new EmptyBorder(5, 10, 5, 10)
                ));
            }
        });

        return field;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (getModel().isPressed()) {
                    g2d.setColor(bgColor.darker());
                } else if (getModel().isRollover()) {
                    g2d.setColor(bgColor.brighter());
                } else {
                    g2d.setColor(bgColor);
                }

                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
                g2d.dispose();

                super.paintComponent(g);
            }
        };

        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setPreferredSize(new Dimension(300, 50));
        button.setMaximumSize(new Dimension(300, 50));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void onConnect() {
        btnConnect.setEnabled(false);
        btnConnect.setText("⏳ CONNEXION...");
        showStatus("Connexion en cours...", ACCENT_BLUE);

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            private String errorMessage = null;
            private List<Question> questions = null;

            @Override
            protected Void doInBackground() throws Exception {
                try {
                    String name = tfName.getText().trim();
                    String host = tfHost.getText().trim();
                    int offset = Integer.parseInt(tfOffset.getText().trim());

                    String resp = UdpClockListener.requestStartTime(host, name, offset);
                    System.out.println("UDP Response: " + resp);

                    RmiClient rc = new RmiClient(host);
                    rc.register(name);
                    questions = rc.fetchQuestions();

                } catch (Exception ex) {
                    ex.printStackTrace();
                    errorMessage = ex.getMessage();
                    throw ex;
                }
                return null;
            }

            @Override
            protected void done() {
                if (errorMessage != null) {
                    showStatus("❌ Erreur: " + errorMessage, ERROR_RED);
                    btnConnect.setEnabled(true);
                    btnConnect.setText("SE CONNECTER");
                } else {
                    showStatus("✅ Connexion réussie!", SUCCESS_GREEN);

                    Timer timer = new Timer(800, e -> {
                        String name = tfName.getText().trim();
                        String host = tfHost.getText().trim();
                        ContestFrame contestFrame = new ContestFrame(name, host, questions);
                        contestFrame.setVisible(true);
                        dispose();
                    });
                    timer.setRepeats(false);
                    timer.start();
                }
            }
        };

        worker.execute();
    }

    private void showStatus(String message, Color color) {
        lblStatus.setText(message);
        lblStatus.setForeground(color);

        // Animation de fade-in
        statusPanel.setOpaque(true);
        statusPanel.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
        statusPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 1, true),
                new EmptyBorder(10, 20, 10, 20)
        ));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new LoginFrame().setVisible(true);
        });
    }
}