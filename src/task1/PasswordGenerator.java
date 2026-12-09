package task1;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.security.SecureRandom;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;


public class PasswordGenerator {

    private static final int MIN_LENGTH = 4;
    private static final int MAX_LENGTH = 64;

    private static final String DIGITS = "0123456789";
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String SPECIAL = "!@#$%^&*()-_=+[]{};:,.?/";

    private static final String[] LEVELS = {"Тільки цифри", "Букви та цифри", "З спецсимволами"};

    private final SecureRandom random = new SecureRandom();

    private final JFrame frame = new JFrame("Генератор паролів");
    private final JTextField lengthField = new JTextField("12", 6);
    private final JComboBox<String> levelBox = new JComboBox<>(LEVELS);
    private final JTextField resultField = new JTextField(28);

    public PasswordGenerator() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel inputs = new JPanel(new GridLayout(2, 2, 8, 8));
        inputs.add(new JLabel("Довжина пароля (" + MIN_LENGTH + "-" + MAX_LENGTH + "):"));
        inputs.add(lengthField);
        inputs.add(new JLabel("Складність:"));
        inputs.add(levelBox);

        JButton generate = new JButton("Згенерувати");
        JButton copy = new JButton("Копіювати");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        buttons.add(generate);
        buttons.add(copy);

        resultField.setEditable(false);
        resultField.setFont(new Font(Font.MONOSPACED, Font.BOLD, 15));
        JPanel result = new JPanel(new BorderLayout(5, 5));
        result.add(new JLabel("Пароль:"), BorderLayout.WEST);
        result.add(resultField, BorderLayout.CENTER);

        JPanel root = new JPanel(new BorderLayout(10, 12));
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        root.add(inputs, BorderLayout.NORTH);
        root.add(buttons, BorderLayout.CENTER);
        root.add(result, BorderLayout.SOUTH);
        frame.setContentPane(root);

        generate.addActionListener(e -> onGenerate());
        lengthField.addActionListener(e -> onGenerate());
        copy.addActionListener(e -> {
            if (!resultField.getText().isEmpty()) {
                Toolkit.getDefaultToolkit().getSystemClipboard()
                        .setContents(new StringSelection(resultField.getText()), null);
            }
        });

        frame.pack();
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
    }

    private void onGenerate() {
        int length;
        try {
            length = Integer.parseInt(lengthField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Довжина має бути цілим числом.",
                    "Помилка", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (length < MIN_LENGTH || length > MAX_LENGTH) {
            JOptionPane.showMessageDialog(frame,
                    "Довжина має бути від " + MIN_LENGTH + " до " + MAX_LENGTH + ".",
                    "Помилка", JOptionPane.ERROR_MESSAGE);
            return;
        }
        resultField.setText(generate(length, levelBox.getSelectedIndex()));
    }

    String generate(int length, int level) {
        String[] groups;
        switch (level) {
            case 0:
                groups = new String[]{DIGITS};
                break;
            case 1:
                groups = new String[]{LOWER, UPPER, DIGITS};
                break;
            default:
                groups = new String[]{LOWER, UPPER, DIGITS, SPECIAL};
        }
        String all = String.join("", groups);

        char[] password = new char[length];
        for (int i = 0; i < length; i++) {
            String source = i < groups.length ? groups[i] : all;
            password[i] = source.charAt(random.nextInt(source.length()));
        }
        for (int i = length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            char t = password[i];
            password[i] = password[j];
            password[j] = t;
        }
        return new String(password);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PasswordGenerator().frame.setVisible(true));
    }
}
