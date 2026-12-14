// დავალება 8: საწყობის საქონლის ინფორმაციის ფაილიდან წაკითხვა და ძებნა, შედეგები - JList-ში
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Locale;

public class GoodsView extends JFrame {
    static final Path FILE = Paths.get("warehouse.txt"); // ფორმატი: კატეგორია;რაოდენობა;ფასი

    private final JTextField category = new JTextField(12);
    private final DefaultListModel<String> model = new DefaultListModel<>();
    private final JList<String> list = new JList<>(model);
    private final JLabel status = new JLabel(" ");

    public GoodsView() {
        super("საწყობის საქონელი");

        JButton search = new JButton("ძებნა");
        JButton all = new JButton("ყველას ჩვენება");
        search.addActionListener(e -> load(category.getText().trim()));
        all.addActionListener(e -> { category.setText(""); load(""); });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("კატეგორია:"));
        top.add(category);
        top.add(search);
        top.add(all);

        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(480, 250));
        scroll.setBorder(BorderFactory.createTitledBorder("საქონელი"));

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

    /** კითხულობს ფაილს; ცარიელი filter ნიშნავს ყველა ჩანაწერს */
    private void load(String filter) {
        model.clear();
        int totalQty = 0;
        double totalValue = 0;
        try {
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                String[] f = line.split(";");
                if (f.length < 3) continue;
                if (!filter.isEmpty() && !f[0].trim().equalsIgnoreCase(filter)) continue;
                try {
                    int q = Integer.parseInt(f[1].trim());
                    double p = Double.parseDouble(f[2].trim());
                    totalQty += q;
                    totalValue += q * p;
                    model.addElement(String.format(Locale.US, "%s | რაოდენობა: %d | ფასი: %.2f ₾ | ჯამი: %.2f ₾",
                            f[0], q, p, q * p));
                } catch (NumberFormatException ignored) {
                    // დაზიანებული ჩანაწერი გამოტოვდება
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "ფაილის წაკითხვა ვერ მოხერხდა: " + FILE.toAbsolutePath(),
                    "შეცდომა", JOptionPane.ERROR_MESSAGE);
            status.setText(" ");
            return;
        }
        status.setText(model.isEmpty() ? "ჩანაწერი ვერ მოიძებნა."
                : String.format(Locale.US, "ჩანაწერები: %d | სულ რაოდენობა: %d | სულ ღირებულება: %.2f ₾",
                        model.size(), totalQty, totalValue));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GoodsView v = new GoodsView();
            v.setVisible(true);
            v.load("");
        });
    }
}
