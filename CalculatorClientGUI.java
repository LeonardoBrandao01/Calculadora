import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.rmi.Naming;

/**
 * Calculadora RMI — Interface Gráfica do Cliente
 *
 * Ao iniciar, exibe uma tela de conexão onde o operador informa
 * o IP e a porta do servidor RMI. Após conectar com sucesso,
 * a janela principal da calculadora é aberta.
 */
public class CalculatorClientGUI extends JFrame implements ActionListener {

    // ------------------------------------------------------------------ //
    //  RMI connection                                                      //
    // ------------------------------------------------------------------ //
    private ICalculator calculator;

    // ------------------------------------------------------------------ //
    //  Calculator state                                                    //
    // ------------------------------------------------------------------ //
    private JTextField display;
    private double firstOperand  = 0;
    private String  operator     = "";
    private boolean startNewNumber = true;

    private int            currentBase = 10;
    private ButtonGroup    baseGroup;
    private JRadioButton   decButton;
    private JRadioButton   binButton;
    private JRadioButton   hexButton;

    // ------------------------------------------------------------------ //
    //  Theme                                                               //
    // ------------------------------------------------------------------ //
    private static final Color BG_COLOR      = new Color(28, 28, 32);
    private static final Color FG_COLOR      = new Color(240, 240, 240);
    private static final Color BTN_COLOR     = new Color(55, 55, 65);
    private static final Color OP_COLOR      = new Color(255, 140, 0);
    private static final Color ACCENT_COLOR  = new Color(0, 170, 255);
    private static final Font  FONT_NORMAL   = new Font("Segoe UI", Font.PLAIN,  22);
    private static final Font  FONT_DISPLAY  = new Font("Segoe UI", Font.BOLD,   34);
    private static final Font  FONT_LABEL    = new Font("Segoe UI", Font.BOLD,   13);

    // ================================================================== //
    //  Entry point                                                         //
    // ================================================================== //
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> showConnectionDialog());
    }

    // ================================================================== //
    //  Connection dialog (shown before the calculator window)             //
    // ================================================================== //
    private static void showConnectionDialog() {
        // ---- outer frame ----
        JFrame dialog = new JFrame("Conectar ao Servidor RMI");
        dialog.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        dialog.setSize(420, 320);
        dialog.setLocationRelativeTo(null);
        dialog.setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_COLOR);
        root.setBorder(new EmptyBorder(30, 40, 30, 40));
        dialog.setContentPane(root);

        // ---- title ----
        JLabel title = new JLabel("Calculadora RMI", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ACCENT_COLOR);
        title.setBorder(new EmptyBorder(0, 0, 6, 0));
        root.add(title, BorderLayout.NORTH);

        // ---- form ----
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(BG_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 4, 8, 4);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        // IP label + field
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        JLabel ipLabel = styledLabel("IP do Servidor:");
        form.add(ipLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        JTextField ipField = styledTextField("localhost");
        form.add(ipField, gbc);

        // Port label + field
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        JLabel portLabel = styledLabel("Porta:");
        form.add(portLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        JTextField portField = styledTextField("1099");
        form.add(portField, gbc);

        // Status label
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        JLabel statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        statusLabel.setForeground(new Color(200, 200, 200));
        form.add(statusLabel, gbc);

        root.add(form, BorderLayout.CENTER);

        // ---- connect button ----
        JButton connectBtn = new JButton("Conectar");
        connectBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        connectBtn.setBackground(ACCENT_COLOR);
        connectBtn.setForeground(Color.WHITE);
        connectBtn.setFocusPainted(false);
        connectBtn.setBorder(BorderFactory.createEmptyBorder(12, 30, 12, 30));
        connectBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setBackground(BG_COLOR);
        btnPanel.add(connectBtn);
        root.add(btnPanel, BorderLayout.SOUTH);

        // ---- button action ----
        connectBtn.addActionListener(ev -> {
            String ip   = ipField.getText().trim();
            String portStr = portField.getText().trim();

            if (ip.isEmpty()) {
                flashError(statusLabel, "⚠  Informe o IP do servidor.");
                return;
            }

            int port;
            try {
                port = Integer.parseInt(portStr);
                if (port < 1 || port > 65535) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                flashError(statusLabel, "⚠  Porta inválida (1–65535).");
                return;
            }

            statusLabel.setForeground(new Color(100, 200, 255));
            statusLabel.setText("Conectando a " + ip + ":" + port + " …");
            connectBtn.setEnabled(false);
            dialog.repaint();

            // Run connection in background to keep UI responsive
            SwingWorker<ICalculator, Void> worker = new SwingWorker<>() {
                @Override
                protected ICalculator doInBackground() throws Exception {
                    String url = "rmi://" + ip + ":" + port + "/CalculatorService";
                    return (ICalculator) Naming.lookup(url);
                }

                @Override
                protected void done() {
                    try {
                        ICalculator calc = get();
                        // Success — open calculator
                        dialog.dispose();
                        SwingUtilities.invokeLater(() -> {
                            CalculatorClientGUI gui = new CalculatorClientGUI(calc, ip, port);
                            gui.setVisible(true);
                        });
                    } catch (Exception ex) {
                        connectBtn.setEnabled(true);
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                        flashError(statusLabel, "✗  Falha: " + cause.getMessage());
                    }
                }
            };
            worker.execute();
        });

        // Allow pressing Enter in either field to trigger connect
        ActionListener pressEnter = e -> connectBtn.doClick();
        ipField.addActionListener(pressEnter);
        portField.addActionListener(pressEnter);

        dialog.setVisible(true);
    }

    // ================================================================== //
    //  Calculator window constructor                                       //
    // ================================================================== //
    public CalculatorClientGUI(ICalculator calculator, String serverIP, int serverPort) {
        super("Calculadora RMI  —  " + serverIP + ":" + serverPort);
        this.calculator = calculator;
        initUI();
    }

    // ================================================================== //
    //  UI setup                                                            //
    // ================================================================== //
    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 640);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(BG_COLOR);
        setLayout(new BorderLayout(8, 8));

        // ------ top: display + base selectors ------
        JPanel topPanel = new JPanel(new BorderLayout(0, 6));
        topPanel.setBackground(BG_COLOR);
        topPanel.setBorder(new EmptyBorder(20, 20, 8, 20));

        display = new JTextField("0");
        display.setFont(FONT_DISPLAY);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setBackground(new Color(20, 20, 24));
        display.setForeground(FG_COLOR);
        display.setCaretColor(FG_COLOR);
        display.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 80), 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        display.setEditable(false);
        topPanel.add(display, BorderLayout.CENTER);

        // Base conversion radio buttons
        JPanel basePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        basePanel.setBackground(BG_COLOR);
        decButton = createRadioButton("Dec", true);
        binButton = createRadioButton("Bin", false);
        hexButton = createRadioButton("Hex", false);

        baseGroup = new ButtonGroup();
        baseGroup.add(decButton);
        baseGroup.add(binButton);
        baseGroup.add(hexButton);

        basePanel.add(decButton);
        basePanel.add(binButton);
        basePanel.add(hexButton);
        topPanel.add(basePanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // ------ button grid ------
        JPanel gridPanel = new JPanel(new GridLayout(7, 4, 8, 8));
        gridPanel.setBackground(BG_COLOR);
        gridPanel.setBorder(new EmptyBorder(8, 20, 20, 20));

        String[] buttons = {
            "AC",  "n!",  "Mod", "√",
            "D",   "E",   "F",   "/",
            "A",   "B",   "C",   "*",
            "7",   "8",   "9",   "-",
            "4",   "5",   "6",   "+",
            "1",   "2",   "3",   "^",
            "0",   ".",   "%",   "="
        };

        for (String text : buttons) {
            JButton btn = buildButton(text);
            gridPanel.add(btn);
        }

        add(gridPanel, BorderLayout.CENTER);
    }

    private JButton buildButton(String text) {
        boolean isOp = isOperator(text);
        boolean isEq = text.equals("=");

        JButton btn = new JButton(text);
        btn.setFont(FONT_NORMAL);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(this);

        if (isEq) {
            btn.setBackground(OP_COLOR);
            btn.setForeground(Color.WHITE);
        } else if (isOp) {
            btn.setBackground(new Color(70, 70, 88));
            btn.setForeground(ACCENT_COLOR);
        } else {
            btn.setBackground(BTN_COLOR);
            btn.setForeground(FG_COLOR);
        }

        // Hover highlight
        Color normalBg = btn.getBackground();
        Color hoverBg  = normalBg.brighter();
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(hoverBg); }
            public void mouseExited (java.awt.event.MouseEvent e) { btn.setBackground(normalBg); }
        });

        return btn;
    }

    private JRadioButton createRadioButton(String text, boolean selected) {
        JRadioButton rb = new JRadioButton(text, selected);
        rb.setFont(FONT_LABEL);
        rb.setForeground(FG_COLOR);
        rb.setBackground(BG_COLOR);
        rb.setFocusPainted(false);
        rb.addActionListener(e -> handleBaseChange(text));
        return rb;
    }

    private boolean isOperator(String text) {
        return switch (text) {
            case "AC","n!","Mod","√","/","*","-","+","=","^","%" -> true;
            default -> false;
        };
    }

    // ================================================================== //
    //  Base conversion                                                     //
    // ================================================================== //
    private void handleBaseChange(String newBaseStr) {
        int targetBase = switch (newBaseStr) {
            case "Bin" -> 2;
            case "Hex" -> 16;
            default    -> 10;
        };
        if (targetBase == currentBase) return;

        try {
            String currentVal = display.getText();
            String converted  = calculator.convertBase(currentVal, currentBase, targetBase);
            display.setText(converted);
            currentBase    = targetBase;
            startNewNumber = true;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro de conversão: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            // Revert selection
            if      (currentBase == 10) decButton.setSelected(true);
            else if (currentBase ==  2) binButton.setSelected(true);
            else                        hexButton.setSelected(true);
        }
    }

    // ================================================================== //
    //  Button handler                                                      //
    // ================================================================== //
    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();
        try {
            if ("0123456789ABCDEF.".contains(cmd) && cmd.length() == 1) {
                if (startNewNumber) {
                    display.setText(cmd);
                    startNewNumber = false;
                } else {
                    display.setText(display.getText() + cmd);
                }

            } else if (cmd.equals("AC")) {
                display.setText("0");
                firstOperand   = 0;
                operator       = "";
                startNewNumber = true;

            } else if (cmd.equals("n!")) {
                int  val = Integer.parseInt(display.getText());
                long res = calculator.factorial(val);
                display.setText(String.valueOf(res));
                startNewNumber = true;

            } else if (cmd.equals("=")) {
                if (!operator.isEmpty()) {
                    double secondOperand = Double.parseDouble(display.getText());
                    double result = switch (operator) {
                        case "+"   -> calculator.add(firstOperand, secondOperand);
                        case "-"   -> calculator.subtract(firstOperand, secondOperand);
                        case "*"   -> calculator.multiply(firstOperand, secondOperand);
                        case "/"   -> calculator.divide(firstOperand, secondOperand);
                        case "Mod" -> calculator.modulo(firstOperand, secondOperand);
                        case "√"   -> calculator.root(firstOperand, secondOperand);
                        case "^"   -> calculator.power(firstOperand, secondOperand);
                        case "%"   -> calculator.percentage(firstOperand, secondOperand);
                        default    -> 0;
                    };

                    if (result == Math.floor(result) && !Double.isInfinite(result)) {
                        display.setText(String.valueOf((long) result));
                    } else {
                        display.setText(String.valueOf(result));
                    }
                    operator       = "";
                    startNewNumber = true;
                }

            } else {
                // Binary operator: store left operand and wait for right
                firstOperand   = Double.parseDouble(display.getText());
                operator       = cmd;
                startNewNumber = true;
            }

        } catch (Exception ex) {
            display.setText("Erro");
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            startNewNumber = true;
        }
    }

    // ================================================================== //
    //  Helper UI factories                                                 //
    // ================================================================== //
    private static JLabel styledLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(new Color(180, 180, 200));
        return lbl;
    }

    private static JTextField styledTextField(String placeholder) {
        JTextField tf = new JTextField(placeholder, 14);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        tf.setBackground(new Color(45, 45, 55));
        tf.setForeground(FG_COLOR);
        tf.setCaretColor(FG_COLOR);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 80, 100), 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return tf;
    }

    private static void flashError(JLabel label, String msg) {
        label.setForeground(new Color(255, 100, 100));
        label.setText(msg);
    }
}
