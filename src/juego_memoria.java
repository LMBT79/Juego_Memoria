import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Timer;

public class juego_memoria extends JFrame {
    private final JButton[] buttons = new JButton[16];
    private final List<String> words = new ArrayList<>();
    private JButton firstButton, secondButton;
    private int score = 0;
    private JLabel scoreLabel;
    private Timer timer;

    public juego_memoria() {
        setTitle("Juego de Memoria");
        setSize(400, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Panel de puntuación
        scoreLabel = new JLabel("Puntuación: 0");
        add(scoreLabel, BorderLayout.NORTH);

        // Inicializa el panel de botones
        JPanel gridPanel = new JPanel();
        gridPanel.setLayout(new GridLayout(4, 4));
        add(gridPanel, BorderLayout.CENTER);

        // Añade palabras en pares y mezcla
        initializeWords();
        Collections.shuffle(words);

        // Crea botones
        for (int i = 0; i < 16; i++) {
            buttons[i] = new JButton();
            buttons[i].setFont(new Font("Arial", Font.PLAIN, 20));
            buttons[i].putClientProperty("word", words.get(i)); // Asigna la palabra como propiedad del botón
            buttons[i].addActionListener(new ButtonClickListener());
            gridPanel.add(buttons[i]);
        }

        // Configura temporizador opcional
        startCountdown();
    }

    private void initializeWords() {
        String[] wordPairs = {"Gato", "Perro", "Casa", "Auto", "Sol", "Luna", "Árbol", "Flor"};
        for (String word : wordPairs) {
            words.add(word);
            words.add(word); // Añadir cada palabra dos veces
        }
    }

    private void startCountdown() {
        timer = new Timer(1000, new ActionListener() {
            int countdown = 90; // 1:30 minutos

            @Override
            public void actionPerformed(ActionEvent e) {
                countdown--;
                scoreLabel.setText("Puntuación: " + score + " | Tiempo: " + countdown + "s");

                if (countdown <= 0) {
                    timer.stop();
                    JOptionPane.showMessageDialog(null, "¡Tiempo agotado! Puntuación final: " + score);
                    resetGame();
                }
            }
        });
        timer.start();
    }

    private class ButtonClickListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            JButton clickedButton = (JButton) e.getSource();

            // Ignora si el botón ya está descubierto
            if (clickedButton.getText().length() > 0 || (firstButton != null && secondButton != null))
                return;

            // Muestra la palabra en el botón
            clickedButton.setText((String) clickedButton.getClientProperty("word"));

            if (firstButton == null) {
                firstButton = clickedButton;
            } else {
                secondButton = clickedButton;

                // Verifica coincidencia después de un pequeño retraso
                Timer matchCheckTimer = new Timer(500, new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        checkForMatch();
                        ((Timer) e.getSource()).stop();
                    }
                });
                matchCheckTimer.setRepeats(false);
                matchCheckTimer.start();
            }
        }

        private void checkForMatch() {
            if (firstButton.getText().equals(secondButton.getText())) {
                score += 10;
                scoreLabel.setText("Puntuación: " + score);
                firstButton.setEnabled(false);
                secondButton.setEnabled(false);
            } else {
                // Oculta palabras si no coinciden
                firstButton.setText("");
                secondButton.setText("");
            }
            firstButton = null;
            secondButton = null;
        }
    }

    private void resetGame() {
        // Reinicia el juego: mezcla las palabras y reinicia los botones
        Collections.shuffle(words);
        for (int i = 0; i < buttons.length; i++) {
            buttons[i].setText("");
            buttons[i].setEnabled(true);
            buttons[i].putClientProperty("word", words.get(i));
        }
        score = 0;
        scoreLabel.setText("Puntuación: 0");
        timer.restart();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            juego_memoria game = new juego_memoria();
            game.setVisible(true);
        });
    }
}
