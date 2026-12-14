// დავალება 3: სტუდენტების ძებნა გვარის პირველი სამი ასოს მიხედვით, შედეგები - JList-ში
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public class StudentPrefixSearch extends JFrame {
    static final Path FILE = Paths.get("students.txt"); // ფორმატი: გვარი;სახელი;წელი;ჯგუფი

    private final JTextField prefix = new JTextField(6);
    private final DefaultListModel<String> model = new DefaultListModel<>();
    private final JList<String> list = new JList<>(model);
    private final JLabel status = new JLabel(" ");

    public StudentPrefixSearch() {
        super("სტუდენტების ძებნა (გვარის პირველი 3 ასო)");

        JButton search = new JButton("ძებნა");
        search.addActionListener(e -> search());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("გვარის პირველი 3 ასო:"));
        top.add(prefix);
        top.add(search);

        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(450, 250));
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
        if (p.length() != 3) {
            JOptionPane.showMessageDialog(this, "შეიყვანეთ ზუსტად 3 ასო!", "შეცდომა", JOptionPane.ERROR_MESSAGE);
            return;
        }
        model.clear();
        try {
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                String[] f = line.split(";");
                if (f.length < 4) continue;
                if (f[0].trim().toLowerCase().startsWith(p.toLowerCase())) {
                    model.addElement(f[0] + " " + f[1] + ", დაბ. წელი: " + f[2] + ", ჯგუფი: " + f[3]);
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "ფაილის წაკითხვა ვერ მოხერხდა: " + FILE.toAbsolutePath(),
                    "შეცდომა", JOptionPane.ERROR_MESSAGE);
            return;
        }
        status.setText(model.isEmpty() ? "ჩანაწერი ვერ მოიძებნა." : "ნაპოვნია: " + model.size());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentPrefixSearch().setVisible(true));
    }
}
