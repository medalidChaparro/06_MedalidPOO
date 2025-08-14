package vallegrande.edu.pe.view;

import vallegrande.edu.pe.controller.ContactController;
import vallegrande.edu.pe.model.Contact;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;

public class ContactView extends JFrame {

    private JTable contactTable;
    private JTextField txtName, txtPhone, txtEmail, txtFilter;
    private JButton btnAdd, btnEdit, btnDelete, btnClear;
    private DefaultTableModel tableModel;
    private ContactController controller;

    public ContactView(ContactController controller) {
        this.controller = controller;

        setTitle("📒 Agenda de Contactos");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        Font mainFont = new Font("Segoe UI", Font.PLAIN, 14);
        Color primaryColor = new Color(30, 136, 229); // Azul principal
        Color secondaryColor = new Color(25, 118, 210); // Azul hover
        Color successColor = new Color(67, 160, 71);   // Verde para éxito
        Color errorColor = new Color(211, 47, 47);     // Rojo para error

        // Panel principal
        JPanel panelMain = new JPanel(new BorderLayout(10, 10));
        panelMain.setBackground(Color.WHITE);
        panelMain.setBorder(new EmptyBorder(10, 10, 10, 10));
        add(panelMain);

        // Mensaje de bienvenida
        JLabel lblWelcome = new JLabel("👋 Bienvenido a tu Agenda de Contactos");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblWelcome.setForeground(primaryColor);
        panelMain.add(lblWelcome, BorderLayout.NORTH);

        // Panel formulario
        JPanel panelForm = new JPanel(new GridLayout(2, 4, 10, 10));
        panelForm.setBackground(Color.WHITE);

        txtName = new JTextField();
        txtPhone = new JTextField();
        txtEmail = new JTextField();
        txtFilter = new JTextField();

        panelForm.add(new JLabel("Nombre:"));
        panelForm.add(txtName);
        panelForm.add(new JLabel("Teléfono:"));
        panelForm.add(txtPhone);
        panelForm.add(new JLabel("Email:"));
        panelForm.add(txtEmail);
        panelForm.add(new JLabel("Buscar:"));
        panelForm.add(txtFilter);

        panelMain.add(panelForm, BorderLayout.CENTER);

        // Panel botones
        JPanel panelButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelButtons.setBackground(Color.WHITE);

        btnAdd = createStyledButton(" Agregar", "➕", primaryColor, secondaryColor);
        btnEdit = createStyledButton(" Editar", "✏️", new Color(255, 152, 0), new Color(239, 108, 0));
        btnDelete = createStyledButton(" Eliminar", "🗑️", errorColor, new Color(183, 28, 28));
        btnClear = createStyledButton(" Limpiar", "🧹", new Color(97, 97, 97), new Color(66, 66, 66));

        panelButtons.add(btnAdd);
        panelButtons.add(btnEdit);
        panelButtons.add(btnDelete);
        panelButtons.add(btnClear);

        panelMain.add(panelButtons, BorderLayout.SOUTH);

        // Tabla de contactos
        String[] columnNames = {"Nombre", "Teléfono", "Email"};
        tableModel = new DefaultTableModel(columnNames, 0);
        contactTable = new JTable(tableModel);
        contactTable.setFont(mainFont);
        contactTable.setRowHeight(30);
        contactTable.setFillsViewportHeight(true);
        contactTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        contactTable.getTableHeader().setBackground(primaryColor);
        contactTable.getTableHeader().setForeground(Color.WHITE);

        contactTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(240, 240, 240));
                }
                return c;
            }
        });

        // Orden y filtro
        TableRowSorter<TableModel> sorter = new TableRowSorter<>(tableModel);
        contactTable.setRowSorter(sorter);
        txtFilter.getDocument().addDocumentListener(new SimpleDocumentListener() {
            @Override
            public void update(DocumentEvent e) {
                sorter.setRowFilter(RowFilter.regexFilter("(?i)" + txtFilter.getText()));
            }
        });

        JScrollPane scrollPane = new JScrollPane(contactTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(primaryColor, 1));
        panelMain.add(scrollPane, BorderLayout.EAST);

        // Cargar contactos iniciales
        refreshTable();

        // Eventos usando el controlador
        btnAdd.addActionListener(e -> {
            String id = UUID.randomUUID().toString(); // Genera ID único
            controller.create(id, txtName.getText(), txtEmail.getText(), txtPhone.getText());
            showToast("Contacto agregado ✅", successColor);
            refreshTable();
        });

        btnDelete.addActionListener(e -> {
            int selectedRow = contactTable.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = contactTable.convertRowIndexToModel(selectedRow);
                Contact contact = controller.list().get(modelRow);
                controller.removeContact(contact);
                showToast("Contacto eliminado 🗑️", errorColor);
                refreshTable();
            }
        });

        setVisible(true);
    }

    private JButton createStyledButton(String text, String icon, Color bgColor, Color hoverColor) {
        JButton button = new JButton(icon + text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0,0,0,20)),
                BorderFactory.createEmptyBorder(8,16,8,16)
        ));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) { button.setBackground(hoverColor); }
            public void mouseExited(MouseEvent evt) { button.setBackground(bgColor); }
        });
        return button;
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Contact> contacts = controller.list();
        for (Contact c : contacts) {
            tableModel.addRow(new Object[]{c.getName(), c.getPhone(), c.getEmail()});
        }
    }

    private void showToast(String message, Color bgColor) {
        JWindow toast = new JWindow();
        toast.setLayout(new BorderLayout());
        JLabel label = new JLabel(message, SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(bgColor);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setBorder(new EmptyBorder(10, 20, 10, 20));
        toast.add(label, BorderLayout.CENTER);

        toast.setSize(label.getPreferredSize());
        toast.setLocationRelativeTo(this);
        toast.setVisible(true);

        new Timer().schedule(new TimerTask() {
            @Override
            public void run() {
                toast.setVisible(false);
                toast.dispose();
            }
        }, 2000);
    }

    @FunctionalInterface
    interface SimpleDocumentListener extends javax.swing.event.DocumentListener {
        void update(javax.swing.event.DocumentEvent e);
        default void insertUpdate(DocumentEvent e) { update(e); }
        default void removeUpdate(DocumentEvent e) { update(e); }
        default void changedUpdate(DocumentEvent e) { update(e); }
    }
}