// დავალება 7: საწყობში შემოსული საქონლის რეგისტრაცია (კატეგორია, რაოდენობა, ფასი) და ფაილში ჩაწერა
import javax.swing.*;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Locale;

public class GoodsEntry extends JFrame {
    static final Path FILE = Paths.get("warehouse.txt"); // ფორმატი: კატეგორია;რაოდენობა;ფასი

    private final JComboBox<String> category = new JComboBox<>(
            new String[]{"საკვები", "სასმელი", "ტექნიკა", "ტანსაცმელი", "საყოფაცხოვრებო"});
    private final JTextField quantity = new JTextField(12);
    private final JTextField price = new JTextField(12);

    public GoodsEntry() {
        super("საქონლის რეგისტრაცია საწყობში");
        category.setEditable(true); // შეიძლება ახალი კატეგორიის ჩაწერაც

        JPanel form = new JPanel(new GridLayout(3, 2, 5, 5));
        form.add(new JLabel("საქონლის კატეგორია:")); form.add(category);
        form.add(new JLabel("რაოდენობა:"));          form.add(quantity);
        form.add(new JLabel("ფასი (ლარი):"));         form.add(price);

        JButton save = new JButton("რეგისტრაცია");
        JButton clear = new JButton("გასუფთავება");
        save.addActionListener(e -> save());
        clear.addActionListener(e -> clearFields());
        JPanel buttons = new JPanel();
        buttons.add(save);
        buttons.add(clear);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.add(form, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);

        getRootPane().setDefaultButton(save);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void save() {
        Object sel = category.getEditor().getItem();
        String c = sel == null ? "" : sel.toString().trim();
        String q = quantity.getText().trim();
        String p = price.getText().trim().replace(',', '.');

        if (c.isEmpty() || q.isEmpty() || p.isEmpty()) {
            error("შეავსეთ ყველა ველი!");
            return;
        }
        if (c.contains(";")) {
            error("კატეგორია არ უნდა შეიცავდეს სიმბოლოს ';'");
            return;
        }
        int qty;
        double pr;
        try {
            qty = Integer.parseInt(q);
            pr = Double.parseDouble(p);
        } catch (NumberFormatException ex) {
            error("რაოდენობა უნდა იყოს მთელი რიცხვი, ფასი - რიცხვი!");
            return;
        }
        if (qty <= 0 || pr < 0) {
            error("რაოდენობა უნდა იყოს დადებითი, ფასი - არაუარყოფითი!");
            return;
        }

        try (BufferedWriter w = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            w.write(c + ";" + qty + ";" + String.format(Locale.US, "%.2f", pr));
            w.newLine();
        } catch (IOException ex) {
            error("ფაილში ჩაწერის შეცდომა: " + ex.getMessage());
            return;
        }
        JOptionPane.showMessageDialog(this, "საქონელი დარეგისტრირდა.", "შენახულია", JOptionPane.INFORMATION_MESSAGE);
        clearFields();
    }

    private void clearFields() {
        quantity.setText(""); price.setText("");
        quantity.requestFocus();
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "შეცდომა", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GoodsEntry().setVisible(true));
    }
}
