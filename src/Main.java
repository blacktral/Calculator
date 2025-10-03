import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Калькулятор");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 400);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(10, 10));
        frame.setResizable(false);

        // --- верхня панель з полем вводу ---
        JTextField tf1 = new JTextField("0.0");
        tf1.setEditable(false);
        frame.add(tf1, BorderLayout.NORTH);

        // --- права панель (історія) ---
        JTextArea history = new JTextArea();
        history.setEditable(false);
        JScrollPane scroll = new JScrollPane(history);
        scroll.setPreferredSize(new Dimension(220, 0));
        frame.add(scroll, BorderLayout.EAST);

        // --- панель з кнопками ---
        JPanel panel = new JPanel(new GridLayout(6, 4, 5, 5));
        frame.add(panel, BorderLayout.CENTER);

        // --- кнопки пам’яті ---
        String[] memButtons = {"MC", "MR", "M+", "M-"};
        for (String b : memButtons) {
            JButton btn = new JButton(b);
            panel.add(btn);
        }

        // --- кнопки цифр та операцій ---
        String[] buttons = {
                "7", "8", "9", "/",
                "4", "5", "6", "*",
                "1", "2", "3", "-",
                "0", ".", "=", "+",
                "C", "^", "", ""
        };

        Map<String, JButton> btnMap = new HashMap<>();
        for (String text : buttons) {
            if (text.isEmpty()) {
                panel.add(new JLabel()); // порожня клітинка
            } else {
                JButton btn = new JButton(text);
                btn.setFont(new Font("Arial", Font.BOLD, 14));
                btnMap.put(text, btn);
                panel.add(btn);
            }
        }

        // --- нижній напис ---
        JLabel l1 = new JLabel("Проходець, КІ-23-2", SwingConstants.CENTER);
        frame.add(l1, BorderLayout.SOUTH);

        // --- логіка обчислень ---
        Calculation c = new Calculation();
        final float[] a = {0};
        final char[] op = {' '};

        // слухач для цифр
        for (int i = 0; i <= 9; i++) {
            String num = String.valueOf(i);
            if (btnMap.containsKey(num)) {
                btnMap.get(num).addActionListener(e -> {
                    if (tf1.getText().equals("0.0")) tf1.setText("");
                    tf1.setText(tf1.getText() + num);
                });
            }
        }

        // слухач для крапки
        btnMap.get(".").addActionListener(e -> {
            if (!tf1.getText().contains(".")) {
                tf1.setText(tf1.getText() + ".");
            }
        });

        // операції
        Map<String, Character> ops = Map.of("+", '+', "-", '-', "*", '*', "/", '/', "^", '^');
        for (Map.Entry<String, Character> entry : ops.entrySet()) {
            JButton btn = btnMap.get(entry.getKey());
            btn.addActionListener(e -> {
                if (tf1.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Помилка: не введено перше число!",
                            "Помилка", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                a[0] = Float.parseFloat(tf1.getText());
                op[0] = entry.getValue();

                // виклик потрібного методу
                switch (op[0]) {
                    case '+': c.add(a[0]); break;
                    case '-': c.sub(a[0]); break;
                    case '*': c.mul(a[0]); break;
                    case '/': c.div(a[0]); break;
                    case '^': c.exp(a[0]); break;
                }

                tf1.setText("");
            });
        }

        // "="
        btnMap.get("=").addActionListener(e -> {
            if (op[0] == ' ') {
                JOptionPane.showMessageDialog(frame, "Помилка: не обрано дію!",
                        "Помилка", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (tf1.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Помилка: не введено друге число!",
                        "Помилка", JOptionPane.ERROR_MESSAGE);
                return;
            }
            float num2 = Float.parseFloat(tf1.getText());
            float result = c.equal(num2);
            tf1.setText(Float.toString(result));
            history.append(a[0] + " " + op[0] + " " + num2 + " = " + result + "\n");
            op[0] = ' ';
        });

        // "C"
        btnMap.get("C").addActionListener(e -> tf1.setText(""));

        // пам’ять
        ((JButton) panel.getComponent(0)).addActionListener(e -> { c.memoryClear(); history.append("MC\n"); });
        ((JButton) panel.getComponent(1)).addActionListener(e -> { float val = c.memoryRecall(); tf1.setText(Float.toString(val)); history.append("MR → " + val + "\n"); });
        ((JButton) panel.getComponent(2)).addActionListener(e -> {
            if (!tf1.getText().isEmpty()) {
                float val = Float.parseFloat(tf1.getText());
                c.memoryAdd(val);
                history.append("M+ " + val + "\n");
                tf1.setText("");
                op[0] = ' ';
            }
        });
        ((JButton) panel.getComponent(3)).addActionListener(e -> {
            if (!tf1.getText().isEmpty()) {
                float val = Float.parseFloat(tf1.getText());
                c.memoryAdd(-val);
                history.append("M- " + val + "\n");
                tf1.setText("");
                op[0] = ' ';
            }
        });

        frame.setVisible(true);
    }
}

