import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CalculatorGUI {
    private JTextField textField;
    private String currentInput = "";
    private String operator = "";
    private double firstNumber = 0;
    private boolean startNewNumber = true;

    private final Color BACKGROUND_COLOR = new Color(117, 114, 114);
    private final Color BUTTON_COLOR = new Color(69, 163, 175);
    private final Color BUTTON_COLOR1 = new Color(157, 201, 211);
    private final Color BUTTON_COLOR2 = new Color(204, 138, 48);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new CalculatorGUI().createAndShowGUI();
        });
    }

    public void createAndShowGUI() {
        // Создание основного окна
        JFrame frame = new JFrame("Калькулятор");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        textField = new JTextField("0");
        textField.setFont(new Font("Arial", Font.BOLD, 20));
        textField.setHorizontalAlignment(JTextField.RIGHT);
        textField.setEditable(false);
        frame.add(textField, BorderLayout.NORTH);
        textField.setBackground(BUTTON_COLOR1);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(4, 5, 5, 5));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        String[] buttons = {
                "7", "8", "9", "/", "^",
                "4", "5", "6", "*", "pi",
                "1", "2", "3", "-", "cs",
                ".", "0", "+", "=", "sn"
        };

        for (String text : buttons) {
            JButton button = new JButton(text);
            button.setFont(new Font("Arial", Font.BOLD, 12));
            button.addActionListener(new ButtonClickListener());
            buttonPanel.add(button);
            button.setBackground(BUTTON_COLOR);
        }

        frame.add(buttonPanel, BorderLayout.CENTER);
        frame.pack();
        frame.setSize(300, 400);
        frame.setLocationRelativeTo(null); // Центрировать окно
        frame.setVisible(true);
    }

    private class ButtonClickListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String command = e.getActionCommand();

            if ("0123456789".contains(command)) {
                if (startNewNumber) {
                    currentInput = command;
                    startNewNumber = false;
                } else {
                    currentInput += command;
                }
                textField.setText(currentInput);
            }
            // Обработка точки
            else if (command.equals(".")) {
                if (startNewNumber) {
                    currentInput = "0.";
                    startNewNumber = false;
                } else if (!currentInput.contains(".")) {
                    currentInput += ".";
                }
                textField.setText(currentInput);
            }
            else if (command.equals("sn")) {
                if (!currentInput.isEmpty()) {
                    double number = Double.parseDouble(currentInput);
                    double sin = Math.sin(number);
                    currentInput = String.format("%.4f", sin);
                    textField.setText(currentInput);
                }
            }

            else if (command.equals("cs")) {
                if (!currentInput.isEmpty()) {
                    double number = Double.parseDouble(currentInput);
                    double cos = Math.cos(number);
                    currentInput = String.format("%.4f", cos);
                    textField.setText(currentInput);
                }
            }

            else if(command.equals("pi")){
                currentInput += 3.14;
                textField.setText(currentInput);
            }


            else if ("+-*/^".contains(command)) {
                if (!operator.isEmpty() && !startNewNumber) {
                    calculate();
                }
                firstNumber = Double.parseDouble(currentInput);
                operator = command;
                startNewNumber = true;
            }

            else if (command.equals("=")) {
                if (!operator.isEmpty()) {
                    calculate();
                    operator = "";
                }
                startNewNumber = true;
            }
        }

        private void calculate() {
            double secondNumber = Double.parseDouble(currentInput);
            double result = 0;

            switch (operator) {
                case "+":
                    result = firstNumber + secondNumber;
                    break;
                case "-":
                    result = firstNumber - secondNumber;
                    break;
                case "*":
                    result = firstNumber * secondNumber;
                    break;
                case "/":
                    if (secondNumber != 0) {
                        result = firstNumber / secondNumber;
                    } else {
                        textField.setText("Ошибка");
                        currentInput = "0";
                        startNewNumber = true;
                        return;
                    }
                case "^":
                    result = Math.pow(firstNumber, secondNumber);
                    break;
            }

            // Проверка на целое число
            if (result == (long) result) {
                currentInput = String.valueOf((long) result);
            } else {
                currentInput = String.valueOf(result);
            }

            textField.setText(currentInput);
            startNewNumber = true;
        }
    }
}