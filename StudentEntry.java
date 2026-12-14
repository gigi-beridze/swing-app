// დავალება 1: სტუდენტის ინფორმაციის შეტანა და ფაილში ჩაწერა
import javax.swing.*;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Year;

public class StudentEntry extends JFrame {
    static final Path FILE = Paths.get("students.txt"); // ფორმატი: გვარი;სახელი;წელი;ჯგუფი

    private final JTextField lastName = new JTextField(15);
    private final JTextField firstName = new JTextField(15);
    private final JTextField birthYear = new JTextField(15);
    private final JTextField group = new JTextField(15);

    public StudentEntry() {
        super("სტუდენტის რეგისტრაცია");

        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
        form.add(new JLabel("გვარი:"));         form.add(lastName);
        form.add(new JLabel("სახელი:"));        form.add(firstName);
        form.add(new JLabel("დაბადების წელი:")); form.add(birthYear);
        form.add(new JLabel("ჯგუფი:"));         form.add(group);

        JButton save = new JButton("შენახვა");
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
        String ln = lastName.getText().trim();
        String fn = firstName.getText().trim();
        String yr = birthYear.getText().trim();
        String gr = group.getText().trim();

        if (ln.isEmpty() || fn.isEmpty() || yr.isEmpty() || gr.isEmpty()) {
            error("შეავსეთ ყველა ველი!");
            return;
        }
        if ((ln + fn + gr).contains(";")) {
            error("ველები არ უნდა შეიცავდეს სიმბოლოს ';'");
            return;
        }
        int year;
        try {
            year = Integer.parseInt(yr);
        } catch (NumberFormatException ex) {
            error("დაბადების წელი უნდა იყოს რიცხვი!");
            return;
        }
        if (year < 1900 || year > Year.now().getValue()) {
            error("დაბადების წელი არასწორია!");
            return;
        }

        try (BufferedWriter w = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            w.write(ln + ";" + fn + ";" + year + ";" + gr);
            w.newLine();
        } catch (IOException ex) {
            error("ფაილში ჩაწერის შეცდომა: " + ex.getMessage());
            return;
        }
        JOptionPane.showMessageDialog(this, "სტუდენტი შენახულია ფაილში " + FILE.toAbsolutePath(),
                "შენახულია", JOptionPane.INFORMATION_MESSAGE);
        clearFields();
    }

    private void clearFields() {
        lastName.setText(""); firstName.setText(""); birthYear.setText(""); group.setText("");
        lastName.requestFocus();
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "შეცდომა", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentEntry().setVisible(true));
    }
}
