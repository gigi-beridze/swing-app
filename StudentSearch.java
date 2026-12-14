// დავალება 2: სტუდენტის ძებნა ფაილში (გვარით ან სახელით), შედეგი - დიალოგურ ფანჯარაში
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;

public class StudentSearch extends JFrame {
    static final Path FILE = Paths.get("students.txt"); // ფორმატი: გვარი;სახელი;წელი;ჯგუფი

    private final JTextField query = new JTextField(15);
    private final JComboBox<String> mode = new JComboBox<>(new String[]{"გვარით", "სახელით"});

    public StudentSearch() {
        super("სტუდენტის ძებნა");

        JButton search = new JButton("ძებნა");
        search.addActionListener(e -> search());

        JPanel root = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.add(new JLabel("ძებნა:"));
        root.add(mode);
        root.add(query);
        root.add(search);
        setContentPane(root);

        getRootPane().setDefaultButton(search);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void search() {
        String q = query.getText().trim();
        if (q.isEmpty()) {
            JOptionPane.showMessageDialog(this, "შეიყვანეთ საძიებო სიტყვა!", "შეცდომა", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int column = mode.getSelectedIndex(); // 0 - გვარი, 1 - სახელი

        List<String> lines;
        try {
            lines = Files.readAllLines(FILE, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "ფაილის წაკითხვა ვერ მოხერხდა: " + FILE.toAbsolutePath(),
                    "შეცდომა", JOptionPane.ERROR_MESSAGE);
            return;
        }

        StringBuilder result = new StringBuilder();
        int found = 0;
        for (String line : lines) {
            String[] p = line.split(";");
            if (p.length < 4) continue;
            if (p[column].trim().equalsIgnoreCase(q)) {
                found++;
                result.append("გვარი: ").append(p[0])
                      .append("\nსახელი: ").append(p[1])
                      .append("\nდაბადების წელი: ").append(p[2])
                      .append("\nჯგუფი: ").append(p[3])
                      .append("\n\n");
            }
        }

        if (found == 0) {
            JOptionPane.showMessageDialog(this, "სტუდენტი \"" + q + "\" ვერ მოიძებნა.",
                    "ძებნის შედეგი", JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "ნაპოვნია " + found + " ჩანაწერი:\n\n" + result.toString().trim(),
                    "ძებნის შედეგი", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentSearch().setVisible(true));
    }
}
