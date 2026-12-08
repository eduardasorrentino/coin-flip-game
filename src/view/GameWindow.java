package view;

import facade.GameFacade;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;

public class GameWindow extends JFrame {

    private final GameFacade game = new GameFacade();

    private final Color background = new Color(16, 24, 39);
    private final Color gold = new Color(217, 182, 93);
    private final Color panelColor = new Color(30, 41, 59);

    private final JLabel scoreLabel = new JLabel("0");
    private final JLabel attemptsLabel = new JLabel("0/5");
    private final JLabel messageLabel =
            new JLabel("Escolha um lado da moeda");

    private final JButton headsButton = new JButton("CARA");
    private final JButton tailsButton = new JButton("COROA");
    private final JButton resetButton = new JButton("Reiniciar partida");

    private String coinSide = "";

    private final JPanel coinPanel = new JPanel() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            drawCoin(g);
        }
    };

    public GameWindow() {
        setTitle("Coin Flip Game");
        setSize(540, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new BorderLayout(15, 20));
        panel.setBackground(background);
        panel.setBorder(
                BorderFactory.createEmptyBorder(25, 35, 25, 35));

        JLabel title = new JLabel("COIN FLIP");
        styleLabel(title, 32, gold);

        JLabel subtitle = new JLabel("Teste sua sorte");
        styleLabel(subtitle, 14, Color.LIGHT_GRAY);

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setOpaque(false);
        header.add(title);
        header.add(subtitle);

        JPanel stats = new JPanel(new GridLayout(1, 2, 15, 0));
        stats.setOpaque(false);
        stats.add(createCard("PONTUAÇÃO", scoreLabel));
        stats.add(createCard("TENTATIVAS", attemptsLabel));

        JPanel top = new JPanel(new BorderLayout(0, 20));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(stats, BorderLayout.CENTER);

        coinPanel.setBackground(background);
        coinPanel.setPreferredSize(new Dimension(220, 220));

        styleLabel(messageLabel, 16, Color.WHITE);

        styleButton(headsButton);
        styleButton(tailsButton);
        styleButton(resetButton);

        resetButton.setBackground(panelColor);
        resetButton.setForeground(Color.WHITE);

        headsButton.addActionListener(e -> play("Heads"));
        tailsButton.addActionListener(e -> play("Tails"));
        resetButton.addActionListener(e -> reset());

        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 0));
        buttons.setOpaque(false);
        buttons.add(headsButton);
        buttons.add(tailsButton);

        JPanel bottom = new JPanel(new GridLayout(3, 1, 12, 12));
        bottom.setOpaque(false);
        bottom.add(messageLabel);
        bottom.add(buttons);
        bottom.add(resetButton);

        panel.add(top, BorderLayout.NORTH);
        panel.add(coinPanel, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        add(panel);
    }

    private JPanel createCard(String title, JLabel value) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(panelColor);
        card.setBorder(
                BorderFactory.createEmptyBorder(12, 10, 12, 10));

        JLabel label = new JLabel(title);
        styleLabel(label, 12, Color.LIGHT_GRAY);
        styleLabel(value, 26, gold);

        card.add(label);
        card.add(value);

        return card;
    }

    private void drawCoin(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int size = Math.min(coinPanel.getWidth(),
                coinPanel.getHeight()) - 20;

        if (size <= 0) {
            g2.dispose();
            return;
        }

        size = Math.min(size, 210);

        int x = (coinPanel.getWidth() - size) / 2;
        int y = (coinPanel.getHeight() - size) / 2;

        g2.translate(x, y);
        g2.scale(size / 200.0, size / 200.0);

        g2.setColor(gold);
        g2.fillOval(0, 0, 200, 200);

        g2.setColor(new Color(245, 217, 145));
        g2.setStroke(new BasicStroke(3));
        g2.drawOval(8, 8, 184, 184);

        g2.setColor(new Color(173, 137, 61));
        g2.setStroke(new BasicStroke(1));
        g2.drawOval(15, 15, 170, 170);

        g2.setColor(new Color(128, 96, 37));

        if (coinSide.equals("Heads")) {

            Path2D face = new Path2D.Double();

            face.moveTo(55, 155);
            face.quadTo(55, 137, 82, 124);
            face.lineTo(82, 111);
            face.quadTo(65, 98, 70, 76);
            face.quadTo(72, 47, 100, 47);
            face.quadTo(129, 47, 130, 76);
            face.lineTo(143, 96);
            face.lineTo(130, 101);
            face.lineTo(128, 115);
            face.quadTo(125, 122, 110, 120);
            face.lineTo(110, 132);
            face.lineTo(145, 155);
            face.closePath();

            g2.fill(face);

        } else if (coinSide.equals("Tails")) {

            int[] pointsX = {45, 75, 100, 125, 155, 140, 60};
            int[] pointsY = {65, 90, 50, 90, 65, 130, 130};

            g2.fillPolygon(pointsX, pointsY, 7);
            g2.fillRoundRect(60, 140, 80, 9, 4, 4);

            g2.fillOval(40, 55, 10, 10);
            g2.fillOval(95, 40, 10, 10);
            g2.fillOval(150, 55, 10, 10);

        } else {

            g2.setFont(new Font("SansSerif", Font.BOLD, 90));

            FontMetrics metrics = g2.getFontMetrics();

            g2.drawString("?",
                    (200 - metrics.stringWidth("?")) / 2,
                    130);
        }

        g2.dispose();
    }

    private void play(String choice) {
        String result = game.play(choice);

        if (result == null) {
            return;
        }

        coinSide = result;
        coinPanel.repaint();

        boolean correct = result.equals(choice);

        messageLabel.setText(correct
                ? "Você acertou!"
                : "Você errou!");

        messageLabel.setForeground(correct
                ? new Color(74, 222, 128)
                : new Color(248, 113, 113));

        scoreLabel.setText(String.valueOf(game.getScore()));
        attemptsLabel.setText(game.getAttempts() + "/5");

        if (game.isGameOver()) {
            headsButton.setEnabled(false);
            tailsButton.setEnabled(false);

            messageLabel.setForeground(gold);
            messageLabel.setText(
                    "Fim de jogo! Você acertou "
                            + game.getScore() + " de 5.");
        }
    }

    private void reset() {
        game.resetGame();

        scoreLabel.setText("0");
        attemptsLabel.setText("0/5");

        coinSide = "";
        coinPanel.repaint();

        messageLabel.setText("Escolha um lado da moeda");
        messageLabel.setForeground(Color.WHITE);

        headsButton.setEnabled(true);
        tailsButton.setEnabled(true);
    }

    private void styleLabel(JLabel label, int size, Color color) {
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, size));
        label.setForeground(color);
    }

    private void styleButton(JButton button) {
        button.setBackground(gold);
        button.setForeground(background);
        button.setFont(new Font("SansSerif", Font.BOLD, 15));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(150, 45));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}