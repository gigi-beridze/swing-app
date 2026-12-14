// დავალება 6: შეხვედრების ძებნა პერსონის გვარის პირველი ორი ასოს მიხედვით, შედეგები - JList-ში
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public class MeetingNameSearch extends JFrame {
    static final Path FILE = Paths.get("meetings.txt"); // ფორმატი: დრო;ოთახი;გვარი;მიზანი

    private final JTextField prefix = new JTextField(5);
    private final DefaultListModel<String> model = new DefaultListModel<>();
    private final JList<String> list = new JList<>(model);
    private final JLabel status = new JLabel(" ");

    public MeetingNameSearch() {
        super("შეხვედრების ძებნა (გვარის პირველი 2 ასო)");

        JButton search = new JButton("ძებნა");
        search.addActionListener(e -> search());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("გვარის პირველი 2 ასო:"));
        top.add(prefix);
        top.add(search);

        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(480, 250));
        scroll.setBorder(BorderFactory.createTitledBorder("ძებნის შედეგები"));

        JPanel root = new JPanel(new BorderLayout(5, 5));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.add(top, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        root.add(status, BorderLayout.SOUTH);
        setContentPane(root);

        getRootPane().setDefaultButton(search);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void search() {
        String p = prefix.getText().trim();
        if (p.length() != 2) {
            JOptionPane.showMessageDialog(this, "შეიყვანეთ ზუსტად 2 ასო!", "შეცდომა", JOptionPane.ERROR_MESSAGE);
            return;
        }
        model.clear();
        try {
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                String[] f = line.split(";");
                if (f.length < 4) continue;
                if (f[2].trim().toLowerCase().startsWith(p.toLowerCase())) {
                    model.addElement(f[0] + " | ოთახი " + f[1] + " | " + f[2] + " | " + f[3]);
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "ფაილის წაკითხვა ვერ მოხერხდა: " + FILE.toAbsolutePath(),
                    "შეცდომა", JOptionPane.ERROR_MESSAGE);
            return;
        }
        status.setText(model.isEmpty() ? "შეხვედრა ვერ მოიძებნა." : "ნაპოვნია: " + model.size());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MeetingNameSearch().setVisible(true));
    }
}
