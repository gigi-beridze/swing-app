// დავალება 5: შეხვედრების ძებნა დროის მიხედვით, შედეგები - JTextArea-ში
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public class MeetingTimeSearch extends JFrame {
    static final Path FILE = Paths.get("meetings.txt"); // ფორმატი: დრო;ოთახი;გვარი;მიზანი

    private final JTextField time = new JTextField(8);
    private final JTextArea area = new JTextArea(12, 40);

    public MeetingTimeSearch() {
        super("შეხვედრების ძებნა დროის მიხედვით");

        JButton search = new JButton("ძებნა");
        search.addActionListener(e -> search());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("დრო (სს:წწ):"));
        top.add(time);
        top.add(search);

        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createTitledBorder("ძებნის შედეგები"));

        JPanel root = new JPanel(new BorderLayout(5, 5));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.add(top, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        setContentPane(root);

        getRootPane().setDefaultButton(search);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void search() {
        String t = time.getText().trim();
        if (t.isEmpty()) {
            JOptionPane.showMessageDialog(this, "შეიყვანეთ დრო!", "შეცდომა", JOptionPane.ERROR_MESSAGE);
            return;
        }
        area.setText("");
        int found = 0;
        try {
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                String[] f = line.split(";");
                if (f.length < 4) continue;
                if (f[0].trim().equals(t)) {
                    found++;
                    area.append("დრო: " + f[0] + "\nოთახი: " + f[1]
                            + "\nპერსონა: " + f[2] + "\nმიზანი: " + f[3]
                            + "\n----------------------------\n");
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "ფაილის წაკითხვა ვერ მოხერხდა: " + FILE.toAbsolutePath(),
                    "შეცდომა", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (found == 0) area.setText("დროზე " + t + " შეხვედრა ვერ მოიძებნა.");
        else area.append("სულ ნაპოვნია: " + found);
        area.setCaretPosition(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MeetingTimeSearch().setVisible(true));
    }
}
