package controlador;

import modelo.persona;
import modelo.personaDAO;
import vista.ventana;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.event.*;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class logica_ventana {

    private ventana view;
    private personaDAO personaDao;
    private List<persona> listaContactos;

    public logica_ventana(ventana view) {
        this.view = view;

        // Inicializamos sin persona fija, luego usaremos persona para agregar
        personaDao = new personaDAO(null);

        // Cargar contactos en background
        cargarContactos();

        // Configurar eventos
        configurarEventos();
    }

    private void cargarContactos() {
        // Barra progreso visible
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

    // Llena la JTable con la lista de contactos
    private void llenarTabla(List<persona> contactos) {
        DefaultTableModel model = view.tableModel;
        model.setRowCount(0); // Limpiar tabla
        for (persona p : contactos) {
            Object[] fila = {
                p.getNombre(),
                p.getTelefono(),
                p.getEmail(),
                p.getCategoria(),
                p.isFavorito()
            };
            model.addRow(fila);
        }
    }

    private void configurarEventos() {
        // Botón agregar
        view.btn_add.addActionListener(e -> agregarContacto());

        // Botón modificar
        view.btn_modificar.addActionListener(e -> modificarContacto());

        // Botón eliminar
        view.btn_eliminar.addActionListener(e -> eliminarContacto());

        // Filtro búsqueda en tiempo real
        view.txt_buscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filtrarContactos(); }
            public void removeUpdate(DocumentEvent e) { filtrarContactos(); }
            public void changedUpdate(DocumentEvent e) { filtrarContactos(); }
        });

        // Atajos teclado: CTRL+E exportar CSV
        view.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_E, KeyEvent.CTRL_DOWN_MASK), "exportCSV");
        view.getRootPane().getActionMap().put("exportCSV", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportarCSV();
            }
        });

        // Clic derecho para menú contextual sobre tabla
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem exportItem = new JMenuItem("Exportar a CSV");
        exportItem.addActionListener(e -> exportarCSV());
        popupMenu.add(exportItem);

        view.tableContactos.setComponentPopupMenu(popupMenu);
        view.tableContactos.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    showMenu(e);
                }
            }
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    showMenu(e);
                }
            }
            private void showMenu(MouseEvent e) {
                popupMenu.show(e.getComponent(), e.getX(), e.getY());
            }
        });
    }

    private void agregarContacto() {
        // Validar campos mínimos
        String nombre = view.txt_nombres.getText().trim();
        String telefono = view.txt_telefono.getText().trim();
        String email = view.txt_email.getText().trim();
        String categoria = (String) view.cmb_categoria.getSelectedItem();
        boolean favorito = view.chb_favorito.isSelected();

        if (nombre.isEmpty() || telefono.isEmpty() || categoria.equals("Elija una Categoria")) {
            JOptionPane.showMessageDialog(view, "Complete todos los campos obligatorios (Nombre, Teléfono, Categoría).", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        persona nuevo = new persona(nombre, telefono, email, categoria, favorito);

        // Agregar al archivo y lista
        personaDao = new personaDAO(nuevo); // actualizar persona en DAO
        if (personaDao.escribirArchivo()) {
            listaContactos.add(nuevo);
            llenarTabla(listaContactos);
            limpiarCampos();
            JOptionPane.showMessageDialog(view, "Contacto agregado exitosamente.");
        } else {
            JOptionPane.showMessageDialog(view, "Error al agregar contacto.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void modificarContacto() {
        int filaSeleccionada = view.tableContactos.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(view, "Seleccione un contacto para modificar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Obtener índice real si tabla está ordenada
        filaSeleccionada = view.tableContactos.convertRowIndexToModel(filaSeleccionada);

        persona seleccionado = listaContactos.get(filaSeleccionada);

        // Actualizar con valores del formulario
        String nombre = view.txt_nombres.getText().trim();
        String telefono = view.txt_telefono.getText().trim();
        String email = view.txt_email.getText().trim();
        String categoria = (String) view.cmb_categoria.getSelectedItem();
        boolean favorito = view.chb_favorito.isSelected();

        if (nombre.isEmpty() || telefono.isEmpty() || categoria.equals("Elija una Categoria")) {
            JOptionPane.showMessageDialog(view, "Complete todos los campos obligatorios.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        seleccionado.setNombre(nombre);
        seleccionado.setTelefono(telefono);
        seleccionado.setEmail(email);
        seleccionado.setCategoria(categoria);
        seleccionado.setFavorito(favorito);

        try {
            personaDao.actualizarContactos(listaContactos);
            llenarTabla(listaContactos);
            JOptionPane.showMessageDialog(view, "Contacto modificado correctamente.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(view, "Error al actualizar archivo.", "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void eliminarContacto() {
        int filaSeleccionada = view.tableContactos.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(view, "Seleccione un contacto para eliminar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Confirmar eliminación
        int confirmar = JOptionPane.showConfirmDialog(view, "¿Está seguro que desea eliminar el contacto?", "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (confirmar != JOptionPane.YES_OPTION) return;

        filaSeleccionada = view.tableContactos.convertRowIndexToModel(filaSeleccionada);

        listaContactos.remove(filaSeleccionada);

        try {
            personaDao.actualizarContactos(listaContactos);
            llenarTabla(listaContactos);
            limpiarCampos();
            JOptionPane.showMessageDialog(view, "Contacto eliminado.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(view, "Error al eliminar contacto.", "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void limpiarCampos() {
        view.txt_nombres.setText("");
        view.txt_telefono.setText("");
        view.txt_email.setText("");
        view.chb_favorito.setSelected(false);
        view.cmb_categoria.setSelectedIndex(0);
    }

    private void filtrarContactos() {
        String filtro = view.txt_buscar.getText().toLowerCase();

        List<persona> filtrados = listaContactos.stream()
            .filter(p -> p.getNombre().toLowerCase().contains(filtro))
            .collect(Collectors.toList());

        llenarTabla(filtrados);
    }

    private void exportarCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Guardar contactos como CSV");
        int userSelection = fileChooser.showSaveDialog(view);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            String rutaArchivo = fileChooser.getSelectedFile().getAbsolutePath();

            // Añadir extensión .csv si no la tiene
            if (!rutaArchivo.toLowerCase().endsWith(".csv")) {
                rutaArchivo += ".csv";
            }

            try (FileWriter fw = new FileWriter(rutaArchivo)) {
                // Escribir encabezado
                fw.write("NOMBRE;TELEFONO;EMAIL;CATEGORIA;FAVORITO\n");

                for (persona p : listaContactos) {
                    fw.write(p.datosContacto() + "\n");
                }

                JOptionPane.showMessageDialog(view, "Exportación completada con éxito.");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(view, "Error al exportar el archivo.", "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }
}
