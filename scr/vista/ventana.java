package vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.ResourceBundle;

public class ventana extends JFrame {

    // Componentes Públicos
    public JPanel contentPane;
    public JTextField txt_nombres, txt_telefono, txt_email, txt_buscar;
    public JCheckBox chb_favorito;
    public JComboBox<String> cmb_categoria, cmb_idioma; 
    public JButton btn_add, btn_modificar, btn_eliminar;
    public JProgressBar progressBar;
    public JTabbedPane tabbedPane;
    public JTable tableContactos;
    public DefaultTableModel tableModel;
    
    // Componentes Internos de Internacionalización
    private ResourceBundle bundle; 
    private JLabel lblNombre, lblTelefono, lblEmail, lblBuscar, lblIdioma;

    public ventana(ResourceBundle bundle) {
        this.bundle = bundle; 
        
        setTitle(bundle.getString("titulo"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setBounds(100, 100, 1026, 748);

        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);
        
        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setBounds(0, 0, 1010, 710);
        contentPane.add(tabbedPane);
        
        // PESTAÑA 1: CONTACTOS
        JPanel panelContactos = new JPanel();
        tabbedPane.addTab(bundle.getString("tab.contactos"), null, panelContactos, null);
        panelContactos.setLayout(null);

        JPanel panelFormulario = new JPanel();
        panelFormulario.setBorder(BorderFactory.createTitledBorder(bundle.getString("titulo.formulario")));
        panelFormulario.setBounds(10, 10, 980, 200);
        panelContactos.add(panelFormulario);
        panelFormulario.setLayout(null);

        // Idioma
        lblIdioma = new JLabel(bundle.getString("lbl.idioma"));
        lblIdioma.setBounds(780, 20, 80, 25);
        panelFormulario.add(lblIdioma);

        cmb_idioma = new JComboBox<>();
        cmb_idioma.addItem("Español (es)");
        cmb_idioma.addItem("English (en)");
        cmb_idioma.addItem("Français (fr)");
        cmb_idioma.setSelectedItem("Español (es)");
        cmb_idioma.setBounds(860, 20, 100, 25);
        panelFormulario.add(cmb_idioma);
        
        // Campos de Formulario
        lblNombre = new JLabel(bundle.getString("lbl.nombre")); lblNombre.setBounds(20, 50, 80, 25); panelFormulario.add(lblNombre);
        txt_nombres = new JTextField(); txt_nombres.setBounds(110, 50, 200, 25); panelFormulario.add(txt_nombres);

        lblTelefono = new JLabel(bundle.getString("lbl.telefono")); lblTelefono.setBounds(20, 90, 80, 25); panelFormulario.add(lblTelefono);
        txt_telefono = new JTextField(); txt_telefono.setBounds(110, 90, 200, 25); panelFormulario.add(txt_telefono);

        lblEmail = new JLabel(bundle.getString("lbl.email")); lblEmail.setBounds(20, 130, 80, 25); panelFormulario.add(lblEmail);
        txt_email = new JTextField(); txt_email.setBounds(110, 130, 200, 25); panelFormulario.add(txt_email);

        cmb_categoria = new JComboBox<>(); cmb_categoria.setBounds(330, 50, 150, 25);
        cmb_categoria.addItem(bundle.getString("cat.default"));
        cmb_categoria.addItem(bundle.getString("cat.familia"));
        cmb_categoria.addItem(bundle.getString("cat.amigos"));
        cmb_categoria.addItem(bundle.getString("cat.trabajo"));
        panelFormulario.add(cmb_categoria);

        chb_favorito = new JCheckBox(bundle.getString("chb.favorito")); chb_favorito.setBounds(330, 90, 150, 25); panelFormulario.add(chb_favorito);

        btn_add = new JButton(bundle.getString("btn.agregar")); btn_add.setBounds(500, 50, 120, 30); panelFormulario.add(btn_add);
        btn_modificar = new JButton(bundle.getString("btn.modificar")); btn_modificar.setBounds(500, 90, 120, 30); panelFormulario.add(btn_modificar);
        btn_eliminar = new JButton(bundle.getString("btn.eliminar")); btn_eliminar.setBounds(500, 130, 120, 30); panelFormulario.add(btn_eliminar);
        
        progressBar = new JProgressBar(); progressBar.setBounds(25, 650, 971, 15); panelContactos.add(progressBar);
        
        lblBuscar = new JLabel(bundle.getString("lbl.buscar")); lblBuscar.setBounds(25, 215, 150, 25); panelContactos.add(lblBuscar);
        txt_buscar = new JTextField(); txt_buscar.setBounds(180, 215, 250, 25); panelContactos.add(txt_buscar);

        // TABLA
        String[] columnas = { 
            bundle.getString("tabla.nombre"), 
            bundle.getString("tabla.telefono"), 
            bundle.getString("tabla.email"), 
            bundle.getString("tabla.categoria"), 
            bundle.getString("tabla.favorito")
        };
        tableModel = new DefaultTableModel(null, columnas) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
            // Se asume que la columna 4 es String para mostrar "Si/No" traducido
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return String.class;
            }
        };

        tableContactos = new JTable(tableModel);
        // Se elimina el renderer BooleanRenderer ya que la lógica ahora maneja Strings traducidos directamente en logica_ventana.java/llenarTabla
        // tableContactos.getColumnModel().getColumn(4).setCellRenderer(new BooleanRenderer(this)); 
        
        JScrollPane scrollPane = new JScrollPane(tableContactos);
        scrollPane.setBounds(25, 242, 971, 398);
        panelContactos.add(scrollPane);
        
        // PESTAÑA 2: ESTADÍSTICAS
        JPanel panelEstadisticas = new JPanel();
        tabbedPane.addTab(bundle.getString("tab.estadisticas"), null, panelEstadisticas, null);
        panelEstadisticas.setLayout(new BorderLayout());
        panelEstadisticas.add(new JLabel("Contenido de estadísticas aquí", SwingConstants.CENTER), BorderLayout.CENTER);
    }
    
    // Método para obtener el bundle actual
    public ResourceBundle getBundle() {
        return this.bundle;
    }
    
    // MÉTODO CRÍTICO PARA LA TRADUCCIÓN
    public void actualizarTextos(ResourceBundle newBundle) {
        this.bundle = newBundle; 
        
        setTitle(newBundle.getString("titulo"));
        tabbedPane.setTitleAt(0, newBundle.getString("tab.contactos"));
        tabbedPane.setTitleAt(1, newBundle.getString("tab.estadisticas"));
        
        lblIdioma.setText(newBundle.getString("lbl.idioma"));
        lblNombre.setText(newBundle.getString("lbl.nombre"));
        lblTelefono.setText(newBundle.getString("lbl.telefono"));
        lblEmail.setText(newBundle.getString("lbl.email"));
        chb_favorito.setText(newBundle.getString("chb.favorito"));
        lblBuscar.setText(newBundle.getString("lbl.buscar"));
        
        btn_add.setText(newBundle.getString("btn.agregar"));
        btn_modificar.setText(newBundle.getString("btn.modificar"));
        btn_eliminar.setText(newBundle.getString("btn.eliminar"));
        
        String[] columnas = { 
            newBundle.getString("tabla.nombre"), 
            newBundle.getString("tabla.telefono"), 
            newBundle.getString("tabla.email"), 
            newBundle.getString("tabla.categoria"), 
            newBundle.getString("tabla.favorito")
        };
        tableModel.setColumnIdentifiers(columnas);
        
        cmb_categoria.removeAllItems();
        cmb_categoria.addItem(newBundle.getString("cat.default"));
        cmb_categoria.addItem(newBundle.getString("cat.familia"));
        cmb_categoria.addItem(newBundle.getString("cat.amigos"));
        cmb_categoria.addItem(newBundle.getString("cat.trabajo"));
        
        tableContactos.repaint(); 
    }
}