package main.java.client.ui;
import client.rmi.RmiClient;
import shared.Question;
import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ContestFrame extends JFrame {
    private String clientName;
    private String host;
    private List<Question> questions;
    private RmiClient rmiClient;
    private Map<Integer, JTextField> answerFields;
    private JLabel scoreLabel;

    public ContestFrame(String clientName, String host, List<Question> questions) {
        super("SyncCenter Contest - " + clientName);
        this.clientName = clientName;
        this.host = host;
        this.questions = questions;
        this.rmiClient = new RmiClient(host);
        this.answerFields = new HashMap<>();

        initComponents();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 600);
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        // Panel supérieur avec titre et score
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Contest - " + clientName);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        topPanel.add(titleLabel, BorderLayout.WEST);

        scoreLabel = new JLabel("Score: 0");
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 14));
        topPanel.add(scoreLabel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Panel central avec les questions (scrollable)
        JPanel questionsPanel = new JPanel();
        questionsPanel.setLayout(new BoxLayout(questionsPanel, BoxLayout.Y_AXIS));
        questionsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for (Question q : questions) {
            JPanel questionPanel = createQuestionPanel(q);
            questionsPanel.add(questionPanel);
            questionsPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        }

        JScrollPane scrollPane = new JScrollPane(questionsPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        // Panel inférieur avec bouton de rafraîchissement du score
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));

        JButton refreshScoreBtn = new JButton("Rafraîchir le score");
        refreshScoreBtn.addActionListener(e -> updateScore());
        bottomPanel.add(refreshScoreBtn);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createQuestionPanel(Question q) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout(10, 5));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        // Question text
        JTextArea questionText = new JTextArea(q.getQuestionText());
        questionText.setWrapStyleWord(true);
        questionText.setLineWrap(true);
        questionText.setEditable(false);
        questionText.setBackground(panel.getBackground());
        questionText.setFont(new Font("Arial", Font.PLAIN, 13));

        JLabel questionLabel = new JLabel("Question " + q.getId() + ":");
        questionLabel.setFont(new Font("Arial", Font.BOLD, 13));

        JPanel topPart = new JPanel(new BorderLayout());
        topPart.add(questionLabel, BorderLayout.NORTH);
        topPart.add(questionText, BorderLayout.CENTER);

        panel.add(topPart, BorderLayout.CENTER);

        // Answer field and submit button
        JPanel answerPanel = new JPanel(new BorderLayout(5, 0));
        JTextField answerField = new JTextField();
        answerFields.put(q.getId(), answerField);

        JButton submitBtn = new JButton("Soumettre");
        submitBtn.setPreferredSize(new Dimension(100, 25));
        submitBtn.addActionListener(e -> submitAnswer(q.getId(), answerField, submitBtn));

        answerPanel.add(new JLabel("Réponse:"), BorderLayout.WEST);
        answerPanel.add(answerField, BorderLayout.CENTER);
        answerPanel.add(submitBtn, BorderLayout.EAST);

        panel.add(answerPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void submitAnswer(int questionId, JTextField answerField, JButton submitBtn) {
        String answer = answerField.getText().trim();

        if (answer.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez entrer une réponse",
                    "Erreur",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        submitBtn.setEnabled(false);
        submitBtn.setText("Envoi...");

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            private String errorMessage = null;

            @Override
            protected Void doInBackground() throws Exception {
                try {
                    rmiClient.sendAnswer(clientName, questionId, answer);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    errorMessage = ex.getMessage();
                }
                return null;
            }

            @Override
            protected void done() {
                if (errorMessage != null) {
                    JOptionPane.showMessageDialog(ContestFrame.this,
                            "Erreur lors de l'envoi: " + errorMessage,
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                    submitBtn.setText("Soumettre");
                    submitBtn.setEnabled(true);
                } else {
                    submitBtn.setText("✓ Envoyé");
                    submitBtn.setBackground(new Color(144, 238, 144));
                    answerField.setEnabled(false);
                    updateScore();
                }
            }
        };

        worker.execute();
    }

    private void updateScore() {
        SwingWorker<Integer, Void> worker = new SwingWorker<>() {
            @Override
            protected Integer doInBackground() throws Exception {
                return rmiClient.getScore(clientName);
            }

            @Override
            protected void done() {
                try {
                    int score = get();
                    scoreLabel.setText("Score: " + score);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    scoreLabel.setText("Score: Erreur");
                }
            }
        };

        worker.execute();
    }
}