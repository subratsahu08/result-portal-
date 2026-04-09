
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.*;

public class AcademicResultPortalGUI implements ActionListener {
    static class Subject {

        String name;
        int credit, gradePoint;
        String grade;

        Subject(String name, int credit, String grade) {
            this.name = name;
            this.credit = credit;
            this.grade = grade;
            this.gradePoint = switch (grade) {
            case "O" -> 10; case "E" ->  9; case "A" ->  8;  
            case "B" ->  7; case "C" ->  6; case "D" ->  5; 
            default ->   0;
            };
        }
    }
    static class StudentRecord {

        String regdNo, name;
        List<Subject> subjects = new ArrayList<>();

        StudentRecord(String regdNo, String name) {
            this.regdNo = regdNo;
            this.name = name;
        }

        void addSubject(Subject s) {
            subjects.add(s);
        }

        double calculateSGPA() {
            int totalCredits = subjects.stream().mapToInt(s -> s.credit).sum();
            int weightedSum = subjects.stream().mapToInt(s -> s.credit * s.gradePoint).sum();
            return totalCredits == 0 ? 0.0 : (double) weightedSum / totalCredits;
        }
    }

    private static final String LOGIN_CARD = "Login", RESULT_CARD = "Result";
    private static final String DEFAULT_PROGRAM = "B.Tech", DEFAULT_BRANCH = "CSE";
    private static final int RESULT_AREA_WIDTH = 750;

    private static final Color PRIMARY_BLUE = new Color(25, 118, 210);
    private static final Color RESULT_BG = new Color(224, 247, 250);
    private static final Color TABLE_HEADER_BG = new Color(173, 216, 230);
    private static final Color TABLE_ROW_EVEN = Color.WHITE;
    private static final Color TABLE_ROW_ODD = new Color(230, 240, 250);
    private static final Color LOGOUT_RED = new Color(231, 76, 60);

    private final JFrame frame = new JFrame("CUTM Result Portal");
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainPanel = new JPanel(cardLayout);

    private JTextField regdNoFieldLogin;
    private JPasswordField passwordField;
    private JButton loginButton, calculateButton, clearButton, logoutButton;
    private JComboBox<String> semesterComboBox;
    private JTextArea infoAreaTop, infoAreaBottom;
    private JTable subjectTable;
    private DefaultTableModel tableModel;

    private Map<String, StudentRecord> sem1Data, sem2Data;
    private Map<String, String> validCredentials = new HashMap<>();
    private String loggedInRegdNo = "";

    public AcademicResultPortalGUI() {
        try {
            loadCredentials("credentials.csv");
            sem1Data = loadData("sem1.csv");
            sem2Data = loadData("sem2.csv");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, 
            "FATAL: Data files missing.\n" + e.getMessage());
            System.exit(1);
        }
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(750, 780);
        frame.getContentPane().setBackground(RESULT_BG);
        frame.add(mainPanel);
        mainPanel.add(createLoginPage(), LOGIN_CARD);
        mainPanel.add(createResultPage(), RESULT_CARD);
        cardLayout.show(mainPanel, LOGIN_CARD);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void loadCredentials(String file) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                String[] v = line.split(",");
                if (v.length >= 2) {
                    validCredentials.put(v[0].trim(), v[1].trim());
                }
            }
        }
    }

    private Map<String, StudentRecord> loadData(String file) throws IOException {
        Map<String, StudentRecord> data = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                String[] v = line.split(",");
                if (v.length != 5) {
                    continue;
                }
                try {
                    StudentRecord s = data.computeIfAbsent(v[0].trim(),
                            _ -> new StudentRecord(v[0].trim(), v[1].trim()));
                    s.addSubject(new Subject(v[2].trim(), Integer.parseInt(v[3].trim()), v[4].trim().toUpperCase()));
                } catch (NumberFormatException ignore) {
                }
            }
        }
        return data;
    }

    private String getSection(String regdNo) {
        try {
            long num = Long.parseLong(regdNo);
            return (num >= 240101120001L && num <= 240101120060L) ? "D" : "E";
        } catch (NumberFormatException e) {
            return "N/A";
        }
    }

    private double calculateCGPA(StudentRecord... records) {
        int totalC = 0, sum = 0;
        for (StudentRecord r : records) {
            for (Subject s : r.subjects) {
                totalC += s.credit;
                sum += s.credit * s.gradePoint;
            }
        }
        return totalC == 0 ? 0.0 : (double) sum / totalC;
    }

    private JPanel createLoginPage() {
        ImageIcon bgIcon = new ImageIcon("bg_login.jpg");
        Image bgImage = bgIcon.getImage();
        JPanel backgroundPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
            }
        };
        backgroundPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;JPanel loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setBackground(new Color(255, 255, 255, 210));
        JLabel title = new JLabel("CUTM Result Portal Login", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));title.setForeground(PRIMARY_BLUE);
        gbc.gridx = 0;gbc.gridy = 0;
        gbc.gridwidth = 2;loginPanel.add(title, gbc);gbc.gridy = 1;
        loginPanel.add(new JLabel("Registration No:"), gbc);gbc.gridy = 2;
        regdNoFieldLogin = new JTextField(15);loginPanel.add(regdNoFieldLogin, gbc);
        gbc.gridy = 3;
        loginPanel.add(new JLabel("Password:"), gbc);
        gbc.gridy = 4;
        passwordField = new JPasswordField(15);
        loginPanel.add(passwordField, gbc);
        gbc.gridy = 5;
        loginButton = new JButton("Login");
        loginButton.setBackground(new Color(46, 204, 113));
        loginButton.setForeground(Color.WHITE);
        loginButton.addActionListener(this);
        loginPanel.add(loginButton, gbc);

        backgroundPanel.add(loginPanel, gbc);
        return backgroundPanel;
    }

    private JPanel createResultPage() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(RESULT_BG);
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createLineBorder(PRIMARY_BLUE),
        "Select Semester", TitledBorder.LEFT, TitledBorder.TOP,
        new Font("Segoe UI", Font.BOLD, 14), PRIMARY_BLUE));inputPanel.setBackground(RESULT_BG);
        semesterComboBox = new JComboBox<>(new String[]{"1", "2"});
        calculateButton = new JButton("Fetch Result");calculateButton.setBackground(PRIMARY_BLUE);
        calculateButton.setForeground(Color.WHITE);calculateButton.addActionListener(this);
        inputPanel.add(new JLabel("Semester:"));inputPanel.add(semesterComboBox);
        inputPanel.add(calculateButton);clearButton = new JButton("Clear");
        clearButton.addActionListener(this);clearButton.setBackground(Color.GRAY);
        clearButton.setForeground(Color.WHITE);logoutButton = new JButton("Logout");
        logoutButton.addActionListener(this);logoutButton.setBackground(LOGOUT_RED);
        logoutButton.setForeground(Color.WHITE);JPanel topBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topBtns.setBackground(RESULT_BG);topBtns.add(clearButton);topBtns.add(logoutButton);
        infoAreaTop = new JTextArea(8, 40);infoAreaTop.setEditable(false);
        String[] cols = {"Subject Name", "Credits", "Grade", "Grade Point"};
        tableModel = new DefaultTableModel(cols, 0);subjectTable = new JTable(tableModel);
        subjectTable.getTableHeader().setBackground(TABLE_HEADER_BG);
        subjectTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                comp.setBackground(r % 2 == 0 ? TABLE_ROW_EVEN : TABLE_ROW_ODD);
                return comp;
            }
        });
        infoAreaBottom = new JTextArea(3, 40);infoAreaBottom.setEditable(false);
        panel.add(inputPanel);panel.add(topBtns);panel.add(new JScrollPane(infoAreaTop));
        panel.add(new JScrollPane(subjectTable));
panel.add(new JScrollPane(infoAreaBottom));
        return panel;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == loginButton || src == passwordField) {handleLogin(); }
        else if (src == calculateButton) {  showResult(); }
        else if (src == clearButton) { clearResult(); }
        else if (src == logoutButton) {logout();}
    }
    private void handleLogin() {
        String id = regdNoFieldLogin.getText().trim();
        String pass = new String(passwordField.getPassword());
        if (pass.equals(validCredentials.get(id))) {
            loggedInRegdNo = id;
            cardLayout.show(mainPanel, RESULT_CARD);
            clearResult();
        } else {
            showError("Invalid ID or Password");
        }
    }

    private void logout() {
        if (JOptionPane.showConfirmDialog(frame, "Logout?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            loggedInRegdNo = "";
            cardLayout.show(mainPanel, LOGIN_CARD);
        }
    }
    private void clearResult() {
        tableModel.setRowCount(0);
        infoAreaTop.setText("Logged in as " + loggedInRegdNo + ". Select a Semester.");
        infoAreaBottom.setText("");
    }

    private void showResult() {
        calculateButton.setEnabled(false);
        Executors.newSingleThreadScheduledExecutor().schedule(() -> {
            try {
                int sem = Integer.parseInt((String) semesterComboBox.getSelectedItem());
                Map<String, StudentRecord> data = (sem == 1) ? sem1Data : sem2Data;
                StudentRecord s = data.get(loggedInRegdNo);
                if (s == null) {
                    SwingUtilities.invokeLater(() -> showError("Result not found."));
                    return;
                }

                double sgpa = s.calculateSGPA();
                StringBuilder top = new StringBuilder();
                top.append("SEMESTER: ").append(sem)
                        .append("\nNAME: ").append(s.name)
                        .append("\nREGD NO: ").append(s.regdNo)
                        .append("\nPROGRAM: ").append(DEFAULT_PROGRAM)
                        .append("\nBRANCH: ").append(DEFAULT_BRANCH)
                        .append("\nSECTION: ").append(getSection(s.regdNo));

                StringBuilder bottom = new StringBuilder(String.format("SGPA (Sem %d): %.2f\n", sem, sgpa));
                if (sem == 2 && sem1Data.containsKey(loggedInRegdNo)) {
                    bottom.append(String.format("CGPA: %.2f", calculateCGPA(sem1Data.get(loggedInRegdNo), s)));
                }

                SwingUtilities.invokeLater(() -> {
                    tableModel.setRowCount(0);
                    for (Subject sub : s.subjects) {
                        tableModel.addRow(new Object[]{sub.name, sub.credit, sub.grade, sub.gradePoint});
                    }
                    infoAreaTop.setText(top.toString());
                    infoAreaBottom.setText(bottom.toString());
                });
            } finally {
                SwingUtilities.invokeLater(() -> calculateButton.setEnabled(true));
            }
        }, 500, TimeUnit.MILLISECONDS);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(frame, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AcademicResultPortalGUI::new);
    }
}
