// დავალება 10: ანაბრის ინფორმაციის ძებნა მეანაბრის გვარის მიხედვით, შედეგები - JTextArea-ში
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public class DepositSearch extends JFrame {
    static final Path FILE = Paths.get("deposits.txt"); // ფორმატი: ანგარიში;გვარი;სახელი;თანხა

    private final JTextField lastName = new JTextField(15);
    private final JTextArea area = new JTextArea(12, 40);

    public DepositSearch() {
        super("ანაბრის ძებნა გვარის მიხედვით");

        JButton search = new JButton("ძებნა");
        search.addActionListener(e -> search());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("მეანაბრის გვარი:"));
        top.add(lastName);
        top.add(search);

        area.setEditable(false);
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
        String q = lastName.getText().trim();
        if (q.isEmpty()) {
            JOptionPane.showMessageDialog(this, "შეიყვანეთ გვარი!", "შეცდომა", JOptionPane.ERROR_MESSAGE);
            return;
        }
        area.setText("");
        int found = 0;
        try {
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                String[] f = line.split(";");
                if (f.length < 4) continue;
                if (f[1].trim().equalsIgnoreCase(q)) {
                    found++;
                    area.append("ანგარიშის ნომერი: " + f[0]
                            + "\nგვარი: " + f[1]
                            + "\nსახელი: " + f[2]
                            + "\nთანხა ანაბარზე: " + f[3] + " ₾"
                            + "\n----------------------------\n");
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "ფაილის წაკითხვა ვერ მოხერხდა: " + FILE.toAbsolutePath(),
                    "შეცდომა", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (found == 0) area.setText("მეანაბრე გვარით \"" + q + "\" ვერ მოიძებნა.");
        else area.append("სულ ნაპოვნია: " + found);
        area.setCaretPosition(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DepositSearch().setVisible(true));
    }
}
