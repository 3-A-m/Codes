import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class lovasoa_lab7 extends JFrame implements ActionListener {

    private JTextField exprDisplay;
    private JTextField resultDisplay;
    private String expression = "";

    public lovasoa_lab7() {
        exprDisplay = new JTextField();
        exprDisplay.setEditable(false);
        exprDisplay.setHorizontalAlignment(SwingConstants.LEFT);
        exprDisplay.setFont(new Font("Consolas", Font.PLAIN, 28));
        exprDisplay.setBackground(Color.BLACK);
        exprDisplay.setForeground(Color.WHITE);
        exprDisplay.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));

        resultDisplay = new JTextField();
        resultDisplay.setEditable(false);
        resultDisplay.setHorizontalAlignment(SwingConstants.RIGHT);
        resultDisplay.setFont(new Font("Consolas", Font.BOLD, 28));
        resultDisplay.setBackground(Color.BLACK);
        resultDisplay.setForeground(Color.WHITE);
        resultDisplay.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));

        JPanel displayPanel = new JPanel(new GridLayout(2, 1));
        displayPanel.setBackground(Color.BLACK);
        displayPanel.add(exprDisplay);
        displayPanel.add(resultDisplay);

        String[][] layout = {
            {"<", "C", "%", "/"},
            {"7", "8", "9", "*"},
            {"4", "5", "6", "-"},
            {"1", "2", "3", "+"},
            {"(-)", "0", ".", "="}
        };

        JPanel buttonsPanel = new JPanel(new GridBagLayout());
        buttonsPanel.setBackground(Color.BLACK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 3, 3, 3);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;

        for (int r = 0; r < layout.length; r++) {
            for (int c = 0; c < layout[r].length; c++) {
                String key = layout[r][c];
                CircleButton btn = new CircleButton(key);
                btn.setFont(new Font("Arial", Font.BOLD, 28));
                btn.addActionListener(this);
                btn.setFocusPainted(false);

                if (key.equals("/") || key.equals("*") || key.equals("-") || key.equals("+") || key.equals("=")) {
                    btn.setBackground(new Color(0xFF9500));
                    btn.setForeground(Color.WHITE);
                } else if (key.equals("C") || key.equals("<") || key.equals("%") || key.equals("(-)")) {
                    btn.setBackground(new Color(0xA5A5A5));
                    btn.setForeground(Color.BLACK);
                } else {
                    btn.setBackground(new Color(0x505050));
                    btn.setForeground(Color.WHITE);
                }

                gbc.gridx = c;
                gbc.gridy = r;
                gbc.gridwidth = 1;
                buttonsPanel.add(btn, gbc);
            }
        }

        setLayout(new BorderLayout(8, 8));
        add(displayPanel, BorderLayout.NORTH);
        add(buttonsPanel, BorderLayout.CENTER);

        getContentPane().setBackground(Color.BLACK);
        setSize(360, 500);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        if (cmd.equals("C")) {
            expression = "";
            exprDisplay.setText("");
            resultDisplay.setText("");
            return;
        }

        if (cmd.equals("<")) {
            if (expression.length() > 0) expression = expression.substring(0, expression.length() - 1);
            exprDisplay.setText(expression);
            return;
        }

        if (cmd.equals("(-)")) {
            expression = toggleNegative(expression);
            exprDisplay.setText(expression);
            return;
        }

        if (cmd.equals("%")) {
            expression = applyPercentToLastNumber(expression);
            exprDisplay.setText(expression);
            return;
        }

        if (cmd.equals("=")) {
            try {
                double res = evaluateNoBrackets(expression);
                resultDisplay.setText(formatResult(res));
            } catch (Exception ex) {
                resultDisplay.setText("Error");
            }
            return;
        }

        expression += cmd;
        exprDisplay.setText(expression);
    }

    private String toggleNegative(String exp) {
        if (exp.isEmpty()) return exp;
        int i = exp.length() - 1;
        while (i >= 0 && (Character.isDigit(exp.charAt(i)) || exp.charAt(i) == '.')) i--;
        String before = exp.substring(0, i + 1);
        String number = exp.substring(i + 1);
        if (number.isEmpty()) return exp;
        if (number.startsWith("-")) number = number.substring(1);
        else number = "-" + number;
        return before + number;
    }

    private String applyPercentToLastNumber(String exp) {
        if (exp.isEmpty()) return exp;
        int i = exp.length() - 1;
        while (i >= 0 && (Character.isDigit(exp.charAt(i)) || exp.charAt(i) == '.')) i--;
        String before = exp.substring(0, i + 1);
        String number = exp.substring(i + 1);
        if (number.isEmpty()) return exp;
        try {
            double val = Double.parseDouble(number);
            val = val / 100.0;
            String rep = stripTrailingZeros(val);
            return before + rep;
        } catch (NumberFormatException ex) {
            return exp;
        }
    }

    private double evaluateNoBrackets(String exp) {
        ArrayList<Double> nums = new ArrayList<>();
        ArrayList<Character> ops = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (int i = 0; i < exp.length(); i++) {
            char c = exp.charAt(i);
            if ((c >= '0' && c <= '9') || c == '.') cur.append(c);
            else if (c == '+' || c == '-' || c == '*' || c == '/') {
                if (cur.length() == 0) cur.append('0');
                nums.add(Double.parseDouble(cur.toString()));
                cur.setLength(0);
                ops.add(c);
            }
        }
        if (cur.length() > 0) nums.add(Double.parseDouble(cur.toString()));
        if (nums.isEmpty()) return 0;

        for (int i = 0; i < ops.size(); i++) {
            if (ops.get(i) == '*' || ops.get(i) == '/') {
                double a = nums.get(i);
                double b = nums.get(i + 1);
                double r = ops.get(i) == '*' ? a * b : a / b;
                nums.set(i, r);
                nums.remove(i + 1);
                ops.remove(i);
                i--;
            }
        }

        double result = nums.get(0);
        for (int i = 0; i < ops.size(); i++) {
            char op = ops.get(i);
            double val = nums.get(i + 1);
            if (op == '+') result += val;
            else result -= val;
        }
        return result;
    }

    private String formatResult(double v) { return stripTrailingZeros(v); }

    private String stripTrailingZeros(double v) {
        if (Double.isInfinite(v) || Double.isNaN(v)) return "Error";
        if (Math.floor(v) == v) return String.format("%.0f", v);
        String s = String.format("%.10f", v).replaceAll("0+$", "").replaceAll("\\.$", "");
        return s;
    }

    class CircleButton extends JButton {
        CircleButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setBorderPainted(false);
        }
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            int size = Math.min(getWidth(), getHeight());
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;
            g2.fillOval(x, y, size, size);
            g2.setColor(getForeground());
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int tx = (getWidth() - fm.stringWidth(getText())) / 2;
            int ty = (getHeight() + fm.getAscent()) / 2 - 4;
            g2.drawString(getText(), tx, ty);
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new lovasoa_lab7());
    }
}
