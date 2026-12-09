package task2;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;


public class PcConfigurator extends JFrame {

    private static final class Part {
        final String name;
        final int price;

        Part(String name, int price) {
            this.name = name;
            this.price = price;
        }

        @Override
        public String toString() {       
            return name + " - " + price + " грн";
        }
    }

    private static final Part[] CPUS = {
            new Part("Intel Core i3-12100", 4300),
            new Part("Intel Core i5-13400F", 7600),
            new Part("Intel Core i7-14700K", 15900),
            new Part("AMD Ryzen 5 7600", 8200),
            new Part("AMD Ryzen 7 7800X3D", 16800)
    };
    private static final Part[] GPUS = {
            new Part("NVIDIA GeForce GTX 1650 4 ГБ", 6400),
            new Part("NVIDIA GeForce RTX 4060 8 ГБ", 13200),
            new Part("AMD Radeon RX 7700 XT 12 ГБ", 18500),
            new Part("NVIDIA GeForce RTX 4070 Super 12 ГБ", 26900)
    };
    private static final Part[] RAM = {
            new Part("16 ГБ DDR5", 2100),
            new Part("32 ГБ DDR5", 3900),
            new Part("64 ГБ DDR5", 7600)
    };
    private static final Part[] EXTRAS = {
            new Part("Монітор 27\" IPS 165 Гц", 8200),
            new Part("Миша ігрова", 900),
            new Part("Клавіатура механічна", 2300)
    };
    private static final Part BASE = new Part("База: корпус, мат. плата, БЖ 650 Вт, SSD 1 ТБ", 9500);

    private final JComboBox<Part> cpuBox = new JComboBox<>(CPUS);
    private final JComboBox<Part> gpuBox = new JComboBox<>(GPUS);
    private final JRadioButton[] ramButtons = new JRadioButton[RAM.length];
    private final JCheckBox[] extraBoxes = new JCheckBox[EXTRAS.length];
    private final JLabel totalLabel = new JLabel();

    public PcConfigurator() {
        super("Конфігуратор ПК");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBorder(BorderFactory.createEmptyBorder(10, 12, 4, 12));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 5, 5, 5);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;

        gc.gridx = 0; gc.gridy = 0;
        center.add(new JLabel("Процесор:"), gc);
        gc.gridx = 1; gc.weightx = 1;
        center.add(cpuBox, gc);

        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0;
        center.add(new JLabel("Відеокарта:"), gc);
        gc.gridx = 1; gc.weightx = 1;
        center.add(gpuBox, gc);

        JPanel ramPanel = new JPanel(new GridLayout(1, RAM.length, 10, 0));
        ramPanel.setBorder(BorderFactory.createTitledBorder("Оперативна пам'ять"));
        ButtonGroup ramGroup = new ButtonGroup();
        for (int i = 0; i < RAM.length; i++) {
            ramButtons[i] = new JRadioButton(RAM[i].name.substring(0, 5) + " (" + RAM[i].price + " грн)");
            ramGroup.add(ramButtons[i]);
            ramPanel.add(ramButtons[i]);
        }
        gc.gridx = 0; gc.gridy = 2; gc.gridwidth = 2;
        center.add(ramPanel, gc);

        JPanel extraPanel = new JPanel(new GridLayout(EXTRAS.length, 1));
        extraPanel.setBorder(BorderFactory.createTitledBorder("Периферійне обладнання"));
        for (int i = 0; i < EXTRAS.length; i++) {
            extraBoxes[i] = new JCheckBox(EXTRAS[i].toString());
            extraPanel.add(extraBoxes[i]);
        }
        gc.gridy = 3;
        center.add(extraPanel, gc);

        JLabel baseLabel = new JLabel("Завжди входить: " + BASE);
        baseLabel.setFont(baseLabel.getFont().deriveFont(Font.ITALIC, 11f));
        gc.gridy = 4;
        center.add(baseLabel, gc);

        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 15f));
        totalLabel.setForeground(new Color(0, 110, 50));

        JButton specButton = new JButton("Сформувати специфікацію");
        JButton resetButton = new JButton("Скинути");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(specButton);
        buttons.add(resetButton);

        JPanel south = new JPanel(new BorderLayout());
        south.setBorder(BorderFactory.createEmptyBorder(6, 17, 12, 12));
        south.add(totalLabel, BorderLayout.WEST);
        south.add(buttons, BorderLayout.EAST);

        setLayout(new BorderLayout());
        add(center, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        ActionListener recalc = e -> updateTotal();
        cpuBox.addActionListener(recalc);
        gpuBox.addActionListener(recalc);
        for (JRadioButton b : ramButtons) b.addActionListener(recalc);
        for (JCheckBox b : extraBoxes) b.addActionListener(recalc);

        specButton.addActionListener(e -> showSpecification());
        resetButton.addActionListener(e -> reset());

        reset();
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void reset() {
        cpuBox.setSelectedIndex(0);
        gpuBox.setSelectedIndex(0);
        ramButtons[0].setSelected(true);
        for (JCheckBox b : extraBoxes) b.setSelected(false);
        updateTotal();
    }

    private Part selectedRam() {
        for (int i = 0; i < ramButtons.length; i++) {
            if (ramButtons[i].isSelected()) return RAM[i];
        }
        return RAM[0];
    }

    private int calculateTotal() {
        int total = BASE.price
                + ((Part) cpuBox.getSelectedItem()).price
                + ((Part) gpuBox.getSelectedItem()).price
                + selectedRam().price;
        for (int i = 0; i < extraBoxes.length; i++) {
            if (extraBoxes[i].isSelected()) total += EXTRAS[i].price;
        }
        return total;
    }

    private void updateTotal() {
        totalLabel.setText("Разом: " + String.format("%,d", calculateTotal()) + " грн");
    }

    private void showSpecification() {
        StringBuilder sb = new StringBuilder();
        sb.append("СПЕЦИФІКАЦІЯ ЗБІРКИ ПК\n\n");
        sb.append(String.format("%-14s %-38s %8s%n", "Компонент", "Модель", "Ціна"));
        sb.append("-".repeat(62)).append('\n');
        appendRow(sb, "Процесор", (Part) cpuBox.getSelectedItem());
        appendRow(sb, "Відеокарта", (Part) gpuBox.getSelectedItem());
        appendRow(sb, "Пам'ять", selectedRam());
        appendRow(sb, "База", new Part("корпус, мат. плата, БЖ, SSD 1 ТБ", BASE.price));

        boolean anyExtra = false;
        for (int i = 0; i < extraBoxes.length; i++) {
            if (extraBoxes[i].isSelected()) {
                appendRow(sb, "Периферія", EXTRAS[i]);
                anyExtra = true;
            }
        }
        if (!anyExtra) {
            sb.append(String.format("%-14s %-38s %8s%n", "Периферія", "(не обрано)", "-"));
        }
        sb.append("-".repeat(62)).append('\n');
        sb.append(String.format("%-53s %8d грн%n", "ЗАГАЛЬНА ВАРТІСТЬ:", calculateTotal()));

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JDialog dialog = new JDialog(this, "Підсумок конфігурації", true);
        dialog.add(new JScrollPane(area), BorderLayout.CENTER);
        JButton close = new JButton("OK");
        close.addActionListener(e -> dialog.dispose());
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        p.add(close);
        dialog.add(p, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private static void appendRow(StringBuilder sb, String kind, Part part) {
        sb.append(String.format("%-14s %-38s %8d грн%n", kind, part.name, part.price));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PcConfigurator().setVisible(true));
    }
}
