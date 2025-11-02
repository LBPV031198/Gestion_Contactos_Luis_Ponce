package controlador;

import modelo.persona;
import modelo.personaDAO;
import vista.ventana;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.event.*;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.MissingResourceException; 
import java.util.stream.Collectors;

public class logica_ventana implements ActionListener, DocumentListener {

    private final ventana view; // Corregido: añadido final
    private final personaDAO personaDao; // Corregido: añadido final
    private List<persona> listaContactos;
    private ResourceBundle bundle; 

    public logica_ventana(ventana view, ResourceBundle initialBundle) {
        this.view = view;
        this.bundle = initialBundle; 

        personaDao = new personaDAO(); 
        
        cargarContactos();
        configurarEventos();
    }

    private void configurarEventos() {
        view.btn_add.addActionListener(this);
        view.btn_modificar.addActionListener(this);
        view.btn_eliminar.addActionListener(this);
        view.cmb_idioma.addActionListener(this);
        
        view.txt_buscar.getDocument().addDocumentListener(this);
        view.tableContactos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                mostrarDetallesContacto();
            }
        });
        
        view.tabbedPane.addChangeListener(e -> {
            if (view.tabbedPane.getSelectedIndex() == 0) {
                limpiarCampos();
            }
        });
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == view.btn_add) {
            agregarContacto();
        } else if (e.getSource() == view.btn_modificar) {
            modificarContacto();
        } else if (e.getSource() == view.btn_eliminar) {
            eliminarContacto();
        } else if (e.getSource() == view.cmb_idioma) {
            String seleccion = (String) view.cmb_idioma.getSelectedItem();
            String codigoIdioma = seleccion.substring(seleccion.lastIndexOf('(') + 1, seleccion.lastIndexOf(')'));
            cambiarIdioma(codigoIdioma);
        }
    }
    
    private void cambiarIdioma(String idioma) {
        Locale nuevaLocale = new Locale(idioma);
        
        try {
            ResourceBundle nuevoBundle = ResourceBundle.getBundle("Messages", nuevaLocale);
            
            this.bundle = nuevoBundle; 
            view.actualizarTextos(nuevoBundle);
            
            JOptionPane.showMessageDialog(view, 
                bundle.getString("msg.idioma.cambiado"), 
                bundle.getString("msg.exito.titulo"), 
                JOptionPane.INFORMATION_MESSAGE);
                
            cargarContactos(); 
                
        } catch (MissingResourceException ex) {
            JOptionPane.showMessageDialog(view, 
                "Error al cargar recursos para el idioma seleccionado. Verifique que exista Messages_" + idioma + ".properties", 
                bundle.getString("msg.error.titulo"), 
                JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    private void cargarContactos() {
        view.progressBar.setIndeterminate(true);
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                listaContactos = personaDao.leerArchivo(); 
                return null;
            }

            @Override
            protected void done() {
                view.progressBar.setIndeterminate(false);
                llenarTabla(listaContactos); 
            }
        };
        worker.execute();
    }
    
    private void llenarTabla(List<persona> personas) {
        view.tableModel.setRowCount(0); 
        String literalSi = bundle.getString("literal.si");
        
        for (persona p : personas) {
            String esFavorito = p.isFavorito() ? literalSi : bundle.getString("literal.no"); 
            
            view.tableModel.addRow(new Object[] {
                p.getNombre(), p.getTelefono(), p.getEmail(), p.getCategoria(), esFavorito 
            });
        }
    }
    
    private void limpiarCampos() {
        view.txt_nombres.setText("");
        view.txt_telefono.setText("");
        view.txt_email.setText("");
        view.cmb_categoria.setSelectedIndex(0);
        view.chb_favorito.setSelected(false);
        view.tableContactos.clearSelection();
    }
    
    private void agregarContacto() {
        if (view.txt_nombres.getText().isEmpty() || view.txt_telefono.getText().isEmpty() || view.cmb_categoria.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(view, bundle.getString("msg.error.campos_obligatorios"), bundle.getString("msg.advertencia.titulo"), JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        persona nuevaPersona = new persona(
            view.txt_nombres.getText(), 
            view.txt_telefono.getText(), 
            view.txt_email.getText(), 
            (String) view.cmb_categoria.getSelectedItem(), 
            view.chb_favorito.isSelected()
        );
        
        personaDAO escritorDao = new personaDAO(nuevaPersona);
        if (escritorDao.escribirArchivo()) {
            JOptionPane.showMessageDialog(view, bundle.getString("msg.exito.agregado"), bundle.getString("msg.exito.titulo"), JOptionPane.INFORMATION_MESSAGE);
            limpiarCampos(); 
            cargarContactos(); 
        } else {
            // CORRECCIÓN CLAVE FALTANTE: Se usa la clave existente 'msg.error.actualizar_archivo'
            JOptionPane.showMessageDialog(view, bundle.getString("msg.error.actualizar_archivo"), bundle.getString("msg.error.titulo"), JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void modificarContacto() {
        int fila = view.tableContactos.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(view, bundle.getString("msg.advertencia.seleccionar"), bundle.getString("msg.advertencia.titulo"), JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Asumimos que la columna 0 es el nombre y es la clave para la búsqueda
        String nombreOriginal = (String) view.tableContactos.getValueAt(fila, 0);

        if (view.txt_nombres.getText().isEmpty() || view.txt_telefono.getText().isEmpty() || view.cmb_categoria.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(view, bundle.getString("msg.error.campos_obligatorios"), bundle.getString("msg.advertencia.titulo"), JOptionPane.WARNING_MESSAGE);
            return;
        }

        persona personaModificada = new persona(
            view.txt_nombres.getText(), 
            view.txt_telefono.getText(), 
            view.txt_email.getText(), 
            (String) view.cmb_categoria.getSelectedItem(), 
            view.chb_favorito.isSelected()
        );
        
        try {
            boolean encontrado = false;
            for (int i = 0; i < listaContactos.size(); i++) {
                if (listaContactos.get(i).getNombre().equals(nombreOriginal)) {
                    listaContactos.set(i, personaModificada); 
                    encontrado = true;
                    break;
                }
            }
            
            if (encontrado) {
                personaDao.actualizarContactos(listaContactos); 
                
                JOptionPane.showMessageDialog(view, bundle.getString("msg.exito.modificado"), bundle.getString("msg.exito.titulo"), JOptionPane.INFORMATION_MESSAGE);
                limpiarCampos();
                cargarContactos(); 
            } else {
                 JOptionPane.showMessageDialog(view, "No se encontró el contacto original para modificar.", bundle.getString("msg.error.titulo"), JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (IOException e) {
            JOptionPane.showMessageDialog(view, bundle.getString("msg.error.actualizar_archivo"), bundle.getString("msg.error.titulo"), JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void eliminarContacto() {
        int fila = view.tableContactos.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(view, bundle.getString("msg.advertencia.seleccionar"), bundle.getString("msg.advertencia.titulo"), JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String nombreAEliminar = (String) view.tableContactos.getValueAt(fila, 0);

        int opcion = JOptionPane.showConfirmDialog(view, 
            bundle.getString("msg.confirmar.eliminar"), 
            bundle.getString("msg.confirmar.titulo"), 
            JOptionPane.YES_NO_OPTION, 
            JOptionPane.QUESTION_MESSAGE);
            
        if (opcion == JOptionPane.YES_OPTION) {
            try {
                listaContactos.removeIf(p -> p.getNombre().equals(nombreAEliminar));
                
                personaDao.actualizarContactos(listaContactos);
                
                JOptionPane.showMessageDialog(view, bundle.getString("msg.exito.eliminado"), bundle.getString("msg.exito.titulo"), JOptionPane.INFORMATION_MESSAGE);
                limpiarCampos();
                cargarContactos(); 
                
            } catch (IOException e) {
                JOptionPane.showMessageDialog(view, bundle.getString("msg.error.actualizar_archivo"), bundle.getString("msg.error.titulo"), JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private void mostrarDetallesContacto() {
        int fila = view.tableContactos.getSelectedRow();
        if (fila >= 0) {
            view.txt_nombres.setText((String) view.tableContactos.getValueAt(fila, 0));
            view.txt_telefono.setText((String) view.tableContactos.getValueAt(fila, 1));
            view.txt_email.setText((String) view.tableContactos.getValueAt(fila, 2));
            view.cmb_categoria.setSelectedItem((String) view.tableContactos.getValueAt(fila, 3));
            
            String literalSi = bundle.getString("literal.si");
            String valorFavorito = (String) view.tableContactos.getValueAt(fila, 4);
            view.chb_favorito.setSelected(valorFavorito.equals(literalSi));
        }
    }
    
    @Override
    public void insertUpdate(DocumentEvent e) { filtrarContactos(); }

    @Override
    public void removeUpdate(DocumentEvent e) { filtrarContactos(); }

    @Override
    public void changedUpdate(DocumentEvent e) { /* No usado */ }

    private void filtrarContactos() {
        String filtro = view.txt_buscar.getText().toLowerCase();
        List<persona> filtrados = listaContactos.stream()
            .filter(p -> p.getNombre().toLowerCase().contains(filtro) || 
                         p.getTelefono().contains(filtro)) 
            .collect(Collectors.toList());
        llenarTabla(filtrados);
    }
}