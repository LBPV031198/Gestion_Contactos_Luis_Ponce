package main;

import controlador.logica_ventana;
import vista.ventana;

import javax.swing.SwingUtilities;
import java.util.Locale;
import java.util.ResourceBundle;

public class Main {
    public static void main(String[] args) {
        // 1. Establecer el idioma por defecto (Español)
        Locale defaultLocale = new Locale("es");
        
        try {
            // Carga el archivo desde el classpath (asume que 'recursos' es Resource Root)
            ResourceBundle bundle = ResourceBundle.getBundle("Messages", defaultLocale);
            
            SwingUtilities.invokeLater(() -> {
                // 2. Pasar el bundle al constructor de la vista
                ventana view = new ventana(bundle);
                // 3. Pasar el bundle al constructor del controlador
                new logica_ventana(view, bundle);
                view.setVisible(true);
            });
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error fatal al cargar los recursos de idioma. Verifique la existencia de 'Messages_es.properties' en el Classpath.");
        }
    }
}