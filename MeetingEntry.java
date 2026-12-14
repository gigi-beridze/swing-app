// დავალება 4: შეხვედრების ჩანიშვნა (დრო, ოთახი, გვარი, მიზანი) და ფაილში ჩაწერა
import javax.swing.*;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class MeetingEntry extends JFrame {
    static final Path FILE = Paths.get("meetings.txt"); // ფორმატი: დრო;ოთახი;გვარი;მიზანი
    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final JTextField time = new JTextField(15);
    private final JTextField room = new JTextField(15);
    private final JTextField lastName = new JTextField(15);
    private final JTextField purpose = new JTextField(15);

    public MeetingEntry() {
        super("შეხვედრის ჩანიშვნა");

        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
        form.add(new JLabel("დრო (სს:წწ):"));     form.add(time);
        form.add(new JLabel("ოთახი:"));           form.add(room);
        form.add(new JLabel("პერსონის გვარი:"));   form.add(lastName);
        form.add(new JLabel("შეხვედრის მიზანი:")); form.add(purpose);

        JButton save = new JButton("ჩანიშვნა");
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
        String t = time.getText().trim();
        String r = room.getText().trim();
        String ln = lastName.getText().trim();
        String p = purpose.getText().trim();

        if (t.isEmpty() || r.isEmpty() || ln.isEmpty() || p.isEmpty()) {
            error("შეავსეთ ყველა ველი!");
            return;
        }
        if ((r + ln + p).contains(";")) {
            error("ველები არ უნდა შეიცავდეს სიმბოლოს ';'");
            return;
        }
        try {
            t = LocalTime.parse(t, TIME).format(TIME);
        } catch (DateTimeParseException ex) {
            error("დრო შეიყვანეთ ფორმატით სს:წწ (მაგ. 09:30)");
            return;
        }

        try (BufferedWriter w = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            w.write(t + ";" + r + ";" + ln + ";" + p);
            w.newLine();
        } catch (IOException ex) {
            error("ფაილში ჩაწერის შეცდომა: " + ex.getMessage());
            return;
        }
        JOptionPane.showMessageDialog(this, "შეხვედრა ჩანიშნულია.", "შენახულია", JOptionPane.INFORMATION_MESSAGE);
        clearFields();
    }

    private void clearFields() {
        time.setText(""); room.setText(""); lastName.setText(""); purpose.setText("");
        time.requestFocus();
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "შეცდომა", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MeetingEntry().setVisible(true));
    }
}
