import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class ContactApp extends JFrame {

    // ── Data model ────────────────────────────────────────────────
    static class Contact {
        int id;
        String name, email, phone;

        Contact(int id, String name, String email, String phone) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.phone = phone;
        }
    }

    // ── Color palette ─────────────────────────────────────────────
    private static final Color C_BG        = new Color(0xF5F5F7);
    private static final Color C_PANEL     = Color.WHITE;
    private static final Color C_ACCENT    = new Color(0x378ADD);
    private static final Color C_DANGER    = new Color(0xE24B4A);
    private static final Color C_TEXT      = new Color(0x1E1E1E);
    private static final Color C_SUBTEXT   = new Color(0x888780);
    private static final Color C_TOPBAR    = new Color(0x1E1E2E);
    private static final Font  FONT_TITLE  = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font  FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font  FONT_BOLD   = new Font("Segoe UI", Font.BOLD, 13);

    // ── State ─────────────────────────────────────────────────────
    private ArrayList<Contact> contacts = new ArrayList<>();
    private int nextId = 1;
    private int editingId = -1;

    // ── UI components ─────────────────────────────────────────────
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField nameField, emailField, phoneField, searchField;
    private JLabel formTitleLabel, statusLabel;
    private JButton saveBtn, cancelBtn;

    // ── Constructor ───────────────────────────────────────────────
    public ContactApp() {
        setTitle("Kontak");
        setSize(750, 620);
        setMinimumSize(new Dimension(650, 550));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(C_BG);
        setLayout(new BorderLayout(0, 0));

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildSidePanel(), BorderLayout.EAST);
        add(buildStatusBar(), BorderLayout.SOUTH);

        loadDummyData();
        refreshTable("");
        UIManager.put("ToolTip.font", FONT_BODY);
    }

    // ── Top bar ───────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel p = new JPanel(new BorderLayout(16, 0));
        p.setBackground(C_TOPBAR);
        p.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("📱 Kontak");
        title.setForeground(Color.WHITE);
        title.setFont(FONT_TITLE);
        p.add(title, BorderLayout.WEST);

        searchField = new JTextField(22);
        searchField.setFont(FONT_BODY);
        searchField.putClientProperty("JTextField.placeholderText", "🔍  Cari nama, email, atau nomor...");
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x444450), 1, true),
            new EmptyBorder(6, 10, 6, 10)
        ));
        searchField.setBackground(new Color(0x2E2E3E));
        searchField.setForeground(Color.WHITE);
        searchField.setCaretColor(Color.WHITE);
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshTable(searchField.getText()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshTable(searchField.getText()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshTable(searchField.getText()); }
        });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(searchField);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    // ── Center: table ─────────────────────────────────────────────
    private JPanel buildCenter() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_BG);
        p.setBorder(new EmptyBorder(16, 16, 16, 8));

        String[] cols = {"#", "Nama", "Email", "Nomor Telepon"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(FONT_BODY);
        table.setRowHeight(38);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setBackground(C_PANEL);
        table.setSelectionBackground(new Color(0xE6F1FB));
        table.setSelectionForeground(C_TEXT);
        table.setFocusable(false);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(0xF0F0F5));
        header.setForeground(C_SUBTEXT);
        header.setPreferredSize(new Dimension(0, 36));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);

        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(140);

        // Alternating row renderer
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel) {
                    comp.setBackground(r % 2 == 0 ? C_PANEL : new Color(0xFAFAFC));
                }
                setBorder(new EmptyBorder(0, 12, 0, 4));
                return comp;
            }
        });

        // Double-click to edit
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) editSelected();
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0xDDDDE0), 1, true));
        scroll.getViewport().setBackground(C_PANEL);

        p.add(scroll, BorderLayout.CENTER);

        // Action buttons under table
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnBar.setOpaque(false);

        JButton editBtn = makeButton("✏️  Edit", C_ACCENT, Color.WHITE);
        JButton delBtn  = makeButton("🗑  Hapus", C_DANGER,  Color.WHITE);
        editBtn.addActionListener(e -> editSelected());
        delBtn.addActionListener(e  -> deleteSelected());

        btnBar.add(editBtn);
        btnBar.add(delBtn);
        p.add(btnBar, BorderLayout.SOUTH);
        return p;
    }

    // ── Right panel: form ─────────────────────────────────────────
    private JPanel buildSidePanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBorder(new EmptyBorder(16, 8, 8, 16));
        outer.setBackground(C_BG);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(C_PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xDDDDE0), 1, true),
            new EmptyBorder(20, 18, 16, 18)
        ));
        card.setPreferredSize(new Dimension(220, 0));

        formTitleLabel = new JLabel("+ Tambah Kontak");
        formTitleLabel.setFont(FONT_BOLD);
        formTitleLabel.setForeground(C_ACCENT);
        formTitleLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(formTitleLabel);
        card.add(Box.createVerticalStrut(14));

        nameField  = addField(card, "Nama Lengkap *");
        emailField = addField(card, "Email");
        phoneField = addField(card, "Nomor Telepon *");
        card.add(Box.createVerticalStrut(14));

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setOpaque(false);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        cancelBtn = makeButton("Batal", new Color(0xEEEEEE), C_SUBTEXT);
        saveBtn   = makeButton("Simpan", C_ACCENT, Color.WHITE);
        cancelBtn.addActionListener(e -> resetForm());
        saveBtn.addActionListener(e -> saveContact());

        btnRow.add(cancelBtn);
        btnRow.add(saveBtn);
        card.add(btnRow);
        outer.add(card, BorderLayout.NORTH);
        return outer;
    }

    // ── Status bar ────────────────────────────────────────────────
    private JPanel buildStatusBar() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(0xEEEEF2));
        p.setBorder(new EmptyBorder(4, 16, 4, 16));
        statusLabel = new JLabel("Siap");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statusLabel.setForeground(C_SUBTEXT);
        p.add(statusLabel, BorderLayout.WEST);
        return p;
    }

    // ── Helpers ───────────────────────────────────────────────────
    private JTextField addField(JPanel parent, String label) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lbl.setForeground(C_SUBTEXT);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        parent.add(lbl);
        parent.add(Box.createVerticalStrut(3));

        JTextField tf = new JTextField();
        tf.setFont(FONT_BODY);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        tf.setAlignmentX(LEFT_ALIGNMENT);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xCCCCCC), 1, true),
            new EmptyBorder(4, 8, 4, 8)
        ));
        parent.add(tf);
        parent.add(Box.createVerticalStrut(10));
        return tf;
    }

    private JButton makeButton(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(FONT_BODY);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        b.setBorder(new EmptyBorder(7, 14, 7, 14));
        return b;
    }

    // ── CRUD operations ───────────────────────────────────────────
    private void saveContact() {
        String name  = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama dan nomor telepon wajib diisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (editingId >= 0) {
            for (Contact c : contacts) {
                if (c.id == editingId) {
                    c.name = name; c.email = email; c.phone = phone;
                    break;
                }
            }
            status("Kontak diperbarui: " + name);
        } else {
            contacts.add(new Contact(nextId++, name, email, phone));
            status("Kontak ditambahkan: " + name);
        }
        resetForm();
        refreshTable(searchField.getText());
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Pilih kontak yang ingin diedit.", "Info", JOptionPane.INFORMATION_MESSAGE); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        for (Contact c : contacts) {
            if (c.id == id) {
                editingId = id;
                nameField.setText(c.name);
                emailField.setText(c.email);
                phoneField.setText(c.phone);
                formTitleLabel.setText("✏️  Edit Kontak");
                saveBtn.setText("Perbarui");
                nameField.requestFocus();
                return;
            }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Pilih kontak yang ingin dihapus.", "Info", JOptionPane.INFORMATION_MESSAGE); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
            "Hapus kontak \"" + name + "\"?\nTindakan ini tidak dapat dibatalkan.",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            contacts.removeIf(c -> c.id == id);
            refreshTable(searchField.getText());
            status("Kontak dihapus: " + name);
        }
    }

    private void resetForm() {
        editingId = -1;
        nameField.setText(""); emailField.setText(""); phoneField.setText("");
        formTitleLabel.setText("+ Tambah Kontak");
        saveBtn.setText("Simpan");
    }

    private void refreshTable(String query) {
        tableModel.setRowCount(0);
        String q = query.toLowerCase();
        for (Contact c : contacts) {
            if (q.isEmpty() || c.name.toLowerCase().contains(q)
                || c.email.toLowerCase().contains(q)
                || c.phone.contains(q)) {
                tableModel.addRow(new Object[]{c.id, c.name, c.email, c.phone});
            }
        }
        status(tableModel.getRowCount() + " kontak ditampilkan dari " + contacts.size() + " total");
    }

    private void status(String msg) {
        statusLabel.setText(msg);
    }

    private void loadDummyData() {
        contacts.add(new Contact(nextId++, "Andi Pratama",   "andi@email.com",   "0812-3456-7890"));
        contacts.add(new Contact(nextId++, "Budi Santoso",   "budi@gmail.com",   "0821-9876-5432"));
        contacts.add(new Contact(nextId++, "Citra Dewi",     "citra@yahoo.com",  "0856-1122-3344"));
        contacts.add(new Contact(nextId++, "Dinda Ayu",      "dinda@email.com",  "0878-4455-6677"));
    }

    // ── Main ──────────────────────────────────────────────────────
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new ContactApp().setVisible(true));
    }
}
