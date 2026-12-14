// დავალება 9: ახალი საბანკო ანაბრის გახსნა (ანგარიშის ნომერი, გვარი, სახელი, თანხა) და ფაილში ჩაწერა
import javax.swing.*;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Locale;

public class DepositOpen extends JFrame {
    static final Path FILE = Paths.get("deposits.txt"); // ფორმატი: ანგარიში;გვარი;სახელი;თანხა

    private final JTextField account = new JTextField(15);
    private final JTextField lastName = new JTextField(15);
    private final JTextField firstName = new JTextField(15);
    private final JTextField amount = new JTextField(15);

    public DepositOpen() {
        super("ახალი ანაბრის გახსნა");

        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
        form.add(new JLabel("ანგარიშის ნომერი:"));    form.add(account);
        form.add(new JLabel("მეანაბრის გვარი:"));     form.add(lastName);
        form.add(new JLabel("მეანაბრის სახელი:"));    form.add(firstName);
        form.add(new JLabel("თანხა ანაბარზე (₾):"));  form.add(amount);

        JButton open = new JButton("ანაბრის გახსნა");
        JButton clear = new JButton("გასუფთავება");
        open.addActionListener(e -> save());
        clear.addActionListener(e -> clearFields());
        JPanel buttons = new JPanel();
        buttons.add(open);
        buttons.add(clear);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.add(form, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);

        getRootPane().setDefaultButton(open);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void save() {
        String acc = account.getText().trim();
        String ln = lastName.getText().trim();
        String fn = firstName.getText().trim();
        String am = amount.getText().trim().replace(',', '.');

        if (acc.isEmpty() || ln.isEmpty() || fn.isEmpty() || am.isEmpty()) {
            error("შეავსეთ ყველა ველი!");
            return;
        }
        if ((acc + ln + fn).contains(";")) {
            error("ველები არ უნდა შეიცავდეს სიმბოლოს ';'");
            return;
        }
        double sum;
        try {
            sum = Double.parseDouble(am);
        } catch (NumberFormatException ex) {
            error("თანხა უნდა იყოს რიცხვი!");
            return;
        }
        if (sum < 0) {
            error("თანხა არ შეიძლება იყოს უარყოფითი!");
            return;
        }
        if (accountExists(acc)) {
            error("ანგარიში ნომრით " + acc + " უკვე არსებობს!");
            return;
        }

        try (BufferedWriter w = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            w.write(acc + ";" + ln + ";" + fn + ";" + String.format(Locale.US, "%.2f", sum));
            w.newLine();
        } catch (IOException ex) {
            error("ფაილში ჩაწერის შეცდომა: " + ex.getMessage());
            return;
        }
        JOptionPane.showMessageDialog(this, "ანაბარი წარმატებით გაიხსნა.", "შენახულია", JOptionPane.INFORMATION_MESSAGE);
        clearFields();
    }

    private boolean accountExists(String acc) {
        if (!Files.exists(FILE)) return false;
        try {
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                if (line.split(";")[0].trim().equals(acc)) return true;
            }
        } catch (IOException ignored) { }
        return false;
    }

    private void clearFields() {
        account.setText(""); lastName.setText(""); firstName.setText(""); amount.setText("");
        account.requestFocus();
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "შეცდომა", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DepositOpen().setVisible(true));
    }
}
