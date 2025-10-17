package vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ventana extends JFrame {

    public JPanel contentPane;
    public JTextField txt_nombres;
    public JTextField txt_telefono;
    public JTextField txt_email;
    public JTextField txt_buscar;
    public JCheckBox chb_favorito;
    public JComboBox<String> cmb_categoria;
    public JButton btn_add;
    public JButton btn_modificar;
    public JButton btn_eliminar;
    public JProgressBar progressBar;

    // Nuevos componentes
    public JTabbedPane tabbedPane;
    public JTable tableContactos;
    public DefaultTableModel tableModel;

    public ventana() {
        setTitle("GESTION DE CONTACTOS");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setBounds(100, 100, 1026, 748);

        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(new BorderLayout());

        // Crear JTabbedPane
        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        contentPane.add(tabbedPane, BorderLayout.CENTER);

        // Panel Contactos
        JPanel panelContactos = new JPanel();
        panelContactos.setLayout(null);
        tabbedPane.addTab("Contactos", null, panelContactos, "Gestión de Contactos");

        // Panel Estadísticas (vacío por ahora)
        JPanel panelEstadisticas = new JPanel();
        tabbedPane.addTab("Estadísticas", null, panelEstadisticas, "Estadísticas de Contactos");

        // COMPONENTES EN panelContactos
        JLabel lblNombre = new JLabel("NOMBRES:");
        lblNombre.setFont(new Font("Tahoma", Font.BOLD, 15));
        lblNombre.setBounds(25, 41, 89, 13);
        panelContactos.add(lblNombre);

        txt_nombres = new JTextField();
        txt_nombres.setFont(new Font("Tahoma", Font.PLAIN, 15));
        txt_nombres.setBounds(124, 28, 427, 31);
        panelContactos.add(txt_nombres);

        JLabel lblTelefono = new JLabel("TELEFONO:");
        lblTelefono.setFont(new Font("Tahoma", Font.BOLD, 15));
        lblTelefono.setBounds(25, 80, 89, 13);
        panelContactos.add(lblTelefono);

        txt_telefono = new JTextField();
        txt_telefono.setFont(new Font("Tahoma", Font.PLAIN, 15));
        txt_telefono.setBounds(124, 69, 427, 31);
        panelContactos.add(txt_telefono);

        JLabel lblEmail = new JLabel("EMAIL:");
        lblEmail.setFont(new Font("Tahoma", Font.BOLD, 15));
        lblEmail.setBounds(25, 122, 89, 13);
        panelContactos.add(lblEmail);

        txt_email = new JTextField();
        txt_email.setFont(new Font("Tahoma", Font.PLAIN, 15));
        txt_email.setBounds(124, 110, 427, 31);
        panelContactos.add(txt_email);

        chb_favorito = new JCheckBox("CONTACTO FAVORITO");
        chb_favorito.setFont(new Font("Tahoma", Font.PLAIN, 15));
        chb_favorito.setBounds(24, 170, 193, 21);
        panelContactos.add(chb_favorito);

        cmb_categoria = new JComboBox<>();
        cmb_categoria.setFont(new Font("Tahoma", Font.PLAIN, 14));
        cmb_categoria.setBounds(300, 167, 251, 31);
        panelContactos.add(cmb_categoria);
        cargarCategorias();

        btn_add = new JButton("AGREGAR");
        btn_add.setFont(new Font("Tahoma", Font.PLAIN, 15));
        btn_add.setBounds(601, 70, 125, 65);
        panelContactos.add(btn_add);

        btn_modificar = new JButton("MODIFICAR");
        btn_modificar.setFont(new Font("Tahoma", Font.PLAIN, 15));
        btn_modificar.setBounds(736, 70, 125, 65);
        panelContactos.add(btn_modificar);

        btn_eliminar = new JButton("ELIMINAR");
        btn_eliminar.setFont(new Font("Tahoma", Font.PLAIN, 15));
        btn_eliminar.setBounds(871, 69, 125, 65);
        panelContactos.add(btn_eliminar);

        JLabel lblBuscar = new JLabel("BUSCAR POR NOMBRE:");
        lblBuscar.setFont(new Font("Tahoma", Font.BOLD, 15));
        lblBuscar.setBounds(25, 661, 192, 13);
        panelContactos.add(lblBuscar);

        txt_buscar = new JTextField();
        txt_buscar.setFont(new Font("Tahoma", Font.PLAIN, 15));
        txt_buscar.setBounds(212, 650, 784, 31);
        panelContactos.add(txt_buscar);

        // JProgressBar
        progressBar = new JProgressBar();
        progressBar.setBounds(25, 700, 971, 20);
        progressBar.setStringPainted(true);
        panelContactos.add(progressBar);

        // JTable para contactos
        String[] columnas = { "Nombre", "Teléfono", "Email", "Categoría", "Favorito" };
        tableModel = new DefaultTableModel(null, columnas) {
            // Para que la tabla no sea editable directamente
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableContactos = new JTable(tableModel);
        tableContactos.setAutoCreateRowSorter(true); // Permite ordenamiento
        tableContactos.setFont(new Font("Tahoma", Font.PLAIN, 15));
        tableContactos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(tableContactos);
        scrollPane.setBounds(25, 242, 971, 398);
        panelContactos.add(scrollPane);
    }

    private void cargarCategorias() {
        String[] categorias = { "Elija una Categoria", "Familia", "Amigos", "Trabajo" };
        for (String categoria : categorias) {
            cmb_categoria.addItem(categoria);
        }
    }
}
