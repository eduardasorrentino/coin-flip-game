package view;

import facade.GameFacade;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.util.Arrays;
import java.util.List;

public class GameWindow extends JFrame {

    private final GameFacade game = new GameFacade();

    private final Color background = new Color(16, 24, 39);
    private final Color gold = new Color(217, 182, 93);
    private final Color goldLight = new Color(236, 205, 124);
    private final Color panelColor = new Color(30, 41, 59);
    private final Color panelBorder = new Color(51, 65, 85);

    private static final List<String> FONTS = Arrays.asList(
            GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getAvailableFontFamilyNames());

    private static final String TITLE_FONT = pickFont("Arial Black");
    private static final String NUMBER_FONT = pickFont("Bahnschrift");
    private static final String TEXT_FONT = pickFont("Segoe UI");

    private final JLabel scoreLabel = new JLabel("0");
    private final JLabel attemptsLabel = new JLabel("0/5");
    private final JLabel messageLabel =
            new JLabel("Escolha um lado da moeda");

    private final JButton headsButton = new RoundedButton("CARA");
    private final JButton tailsButton = new RoundedButton("COROA");
    private final JButton resetButton = new RoundedButton("Reiniciar partida");

    private String coinSide = "";

    // Animação: a moeda gira no eixo vertical (encolhe e estica na horizontal)
    private static final int FRAME_DELAY = 16;
    private static final long FLIP_DURATION_MS = 2600;
    private static final int HALF_TURNS = 7;
    private static final int LIFT_HEIGHT = 18;

    private final Timer flipTimer = new Timer(FRAME_DELAY, e -> animateFlip());
    private long flipStart = 0;
    private double coinScaleX = 1.0;
    private double coinLift = 0.0;
    private String flipResult = "";
    private String flipChoice = "";

    private final JPanel coinPanel = new JPanel() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            drawCoin(g);
        }
    };

    public GameWindow() {
        setTitle("Coin Flip Game");
        setSize(540, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new BorderLayout(15, 20));
        panel.setBackground(background);
        panel.setBorder(
                BorderFactory.createEmptyBorder(25, 35, 25, 35));

        JLabel title = new JLabel("COIN FLIP");
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setFont(new Font(TITLE_FONT, Font.PLAIN, 36));
        title.setForeground(gold);

        JLabel subtitle = new JLabel("Teste sua sorte");
        styleLabel(subtitle, 14, Color.LIGHT_GRAY);
        subtitle.setFont(new Font(TEXT_FONT, Font.PLAIN, 15));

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

        styleLabel(messageLabel, 17, Color.WHITE);

        styleButton(headsButton);
        styleButton(tailsButton);
        styleButton(resetButton);

        resetButton.setBackground(panelColor);
        resetButton.setForeground(Color.WHITE);
        resetButton.setFont(new Font(TEXT_FONT, Font.BOLD, 14));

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
        JPanel card = new RoundedPanel(22, panelColor, panelBorder);
        card.setLayout(new GridLayout(2, 1));
        card.setBorder(
                BorderFactory.createEmptyBorder(12, 10, 12, 10));

        JLabel label = new JLabel(title);
        styleLabel(label, 12, Color.LIGHT_GRAY);
        styleLabel(value, 28, gold);
        value.setFont(new Font(NUMBER_FONT, Font.BOLD, 30));

        card.add(label);
        card.add(value);

        return card;
    }

    private void drawCoin(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        // Reserva espaço acima para a moeda subir sem ser cortada
        int size = Math.min(coinPanel.getWidth(),
                coinPanel.getHeight() - LIFT_HEIGHT) - 20;

        if (size <= 0) {
            g2.dispose();
            return;
        }

        size = Math.min(size, 210);

        int x = (coinPanel.getWidth() - size) / 2;
        int y = (coinPanel.getHeight() - size + LIFT_HEIGHT) / 2;

        // Sombra no "chão": acompanha a largura da moeda e diminui quando ela sobe
        double liftRatio = coinLift / LIFT_HEIGHT;
        int shadowWidth = (int) (size * (0.45 + 0.35 * coinScaleX)
                * (1 - 0.25 * liftRatio));
        g2.setColor(new Color(0, 0, 0, (int) (70 - 30 * liftRatio)));
        g2.fillOval(x + (size - shadowWidth) / 2, y + size - 4,
                shadowWidth, 14);

        // Gira em torno do centro: escala só no eixo X
        g2.translate(x + size / 2.0, y - coinLift);
        g2.scale(coinScaleX * size / 200.0, size / 200.0);
        g2.translate(-100, 0);

        // Quanto mais "de lado" a moeda está, mais escura fica a cor
        g2.setColor(mix(gold, new Color(173, 137, 61),
                (float) (1 - coinScaleX) * 0.8f));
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

            g2.setFont(new Font(TITLE_FONT, Font.PLAIN, 90));

            FontMetrics metrics = g2.getFontMetrics();

            g2.drawString("?",
                    (200 - metrics.stringWidth("?")) / 2,
                    132);
        }

        g2.dispose();
    }

    private void play(String choice) {
        String result = game.play(choice);

        if (result == null) {
            return;
        }

        flipResult = result;
        flipChoice = choice;

        setButtonsEnabled(false);
        messageLabel.setForeground(gold);
        messageLabel.setText("Girando a moeda...");

        flipStart = System.currentTimeMillis();
        flipTimer.start();
    }

    private void animateFlip() {
        long elapsed = System.currentTimeMillis() - flipStart;
        double progress = Math.min(1.0, (double) elapsed / FLIP_DURATION_MS);
        // Acelera suavemente no início e desacelera suavemente no final
        double eased = progress < 0.5
                ? 4 * Math.pow(progress, 3)
                : 1 - Math.pow(-2 * progress + 2, 3) / 2;
        double angle = eased * HALF_TURNS * Math.PI;

        coinScaleX = Math.max(Math.abs(Math.cos(angle)), 0.04);
        // A moeda sobe e desce em arco enquanto gira
        coinLift = Math.sin(progress * Math.PI) * LIFT_HEIGHT;

        // A cada meia volta troca a face; a última meia volta mostra o resultado
        int halfTurn = Math.min((int) (angle / Math.PI), HALF_TURNS - 1);
        boolean showResult = (HALF_TURNS - 1 - halfTurn) % 2 == 0;
        coinSide = showResult ? flipResult : opposite(flipResult);

        coinPanel.repaint();

        if (progress >= 1.0) {
            flipTimer.stop();
            finishFlip();
        }
    }

    private void finishFlip() {
        coinScaleX = 1.0;
        coinLift = 0.0;
        coinSide = flipResult;
        coinPanel.repaint();

        boolean correct = flipResult.equals(flipChoice);

        messageLabel.setText(correct
                ? "Você acertou!"
                : "Você errou!");

        messageLabel.setForeground(correct
                ? new Color(74, 222, 128)
                : new Color(248, 113, 113));

        scoreLabel.setText(String.valueOf(game.getScore()));
        attemptsLabel.setText(game.getAttempts() + "/5");

        resetButton.setEnabled(true);

        if (game.isGameOver()) {
            messageLabel.setForeground(gold);
            messageLabel.setText(
                    "Fim de jogo! Você acertou "
                            + game.getScore() + " de 5.");
        } else {
            headsButton.setEnabled(true);
            tailsButton.setEnabled(true);
        }
    }

    private void reset() {
        game.resetGame();

        scoreLabel.setText("0");
        attemptsLabel.setText("0/5");

        coinSide = "";
        coinScaleX = 1.0;
        coinLift = 0.0;
        coinPanel.repaint();

        messageLabel.setText("Escolha um lado da moeda");
        messageLabel.setForeground(Color.WHITE);

        setButtonsEnabled(true);
    }

    private void setButtonsEnabled(boolean enabled) {
        headsButton.setEnabled(enabled);
        tailsButton.setEnabled(enabled);
        resetButton.setEnabled(enabled);
    }

    private String opposite(String side) {
        return side.equals("Heads") ? "Tails" : "Heads";
    }

    // Mistura duas cores: amount 0 = from, 1 = to
    private static Color mix(Color from, Color to, float amount) {
        float a = Math.max(0f, Math.min(1f, amount));
        return new Color(
                Math.round(from.getRed() + (to.getRed() - from.getRed()) * a),
                Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * a),
                Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * a));
    }

    private static String pickFont(String name) {
        return FONTS.contains(name) ? name : Font.SANS_SERIF;
    }

    private void styleLabel(JLabel label, int size, Color color) {
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setFont(new Font(TEXT_FONT, Font.BOLD, size));
        label.setForeground(color);
    }

    private void styleButton(JButton button) {
        button.setBackground(gold);
        button.setForeground(background);
        button.setFont(new Font(TITLE_FONT, Font.PLAIN, 16));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setPreferredSize(new Dimension(150, 48));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // Painel com cantos arredondados (cards de pontuação e tentativas)
    private static class RoundedPanel extends JPanel {

        private final int radius;
        private final Color fill;
        private final Color border;

        RoundedPanel(int radius, Color fill, Color border) {
            this.radius = radius;
            this.fill = fill;
            this.border = border;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                    radius, radius);

            g2.setColor(border);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                    radius, radius);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Botão arredondado com transições suaves de hover, clique e travamento
    private class RoundedButton extends JButton {

        private final Color disabledFill = new Color(51, 60, 77);
        private final Color disabledText = new Color(130, 140, 155);

        private float hover = 0f;
        private float press = 0f;
        private float disabled = 0f;

        private final Timer fadeTimer = new Timer(FRAME_DELAY, e -> fadeStep());

        RoundedButton(String text) {
            super(text);
            getModel().addChangeListener(e -> fadeTimer.start());
            addPropertyChangeListener("enabled", e -> fadeTimer.start());
        }

        // Aproxima cada estado do seu alvo um pouco a cada quadro
        private void fadeStep() {
            hover = approach(hover,
                    getModel().isRollover() && isEnabled() ? 1f : 0f, 0.15f);
            press = approach(press,
                    getModel().isPressed() ? 1f : 0f, 0.3f);
            disabled = approach(disabled, isEnabled() ? 0f : 1f, 0.1f);

            repaint();

            boolean settled =
                    hover == (getModel().isRollover() && isEnabled() ? 1f : 0f)
                    && press == (getModel().isPressed() ? 1f : 0f)
                    && disabled == (isEnabled() ? 0f : 1f);

            if (settled) {
                fadeTimer.stop();
            }
        }

        private float approach(float value, float target, float speed) {
            float next = value + (target - value) * speed;
            return Math.abs(target - next) < 0.01f ? target : next;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Color idle = getBackground();
            Color hovered = idle.equals(gold) ? goldLight : panelBorder;

            Color fill = mix(idle, hovered, hover);
            fill = mix(fill, fill.darker(), press * 0.6f);
            fill = mix(fill, disabledFill, disabled);

            // Ao clicar, o botão "afunda" alguns pixels
            int inset = Math.round(press * 3);

            g2.setColor(fill);
            g2.fillRoundRect(inset, inset,
                    getWidth() - inset * 2, getHeight() - inset * 2,
                    24, 24);

            g2.setFont(getFont());
            g2.setColor(mix(getForeground(), disabledText, disabled));

            FontMetrics metrics = g2.getFontMetrics();
            int textX = (getWidth() - metrics.stringWidth(getText())) / 2;
            int textY = (getHeight() - metrics.getHeight()) / 2
                    + metrics.getAscent();
            g2.drawString(getText(), textX, textY);

            g2.dispose();
        }
    }
}
