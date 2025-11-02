package modelo;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class personaDAO {

    private static final String RUTA_ARCHIVO = "c:/gestionContactos/datosContactos.csv";
    private final File archivo; // Corregido: añadido final
    private final persona persona; // Corregido: añadido final

    public personaDAO(persona persona) {
        this.persona = persona;
        archivo = new File(RUTA_ARCHIVO);
        prepararArchivo();
    }
    
    public personaDAO() {
        this(null);
    }

    private void prepararArchivo() {
        try {
            File directorio = new File(archivo.getParent());
            if (!directorio.exists()) {
                directorio.mkdir();
            }
            if (!archivo.exists()) {
                archivo.createNewFile();
                escribirEncabezado();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void escribirEncabezado() {
        String encabezado = "NOMBRE;TELEFONO;EMAIL;CATEGORIA;FAVORITO";
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivo, true))) {
            bw.write(encabezado);
            bw.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public boolean escribirArchivo() {
        if (persona == null) return false;
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivo, true))) {
            bw.write(persona.datosContacto());
            bw.newLine();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<persona> leerArchivo() throws IOException {
        List<persona> personas = new ArrayList<>();
        if (!archivo.exists()) {
            return personas;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            boolean primeraLinea = true;

            while ((linea = br.readLine()) != null) {
                if (primeraLinea) {
                    primeraLinea = false; 
                    continue;
                }
                if (linea.trim().isEmpty()) continue; 
                
                String[] datos = linea.split(";");
                if (datos.length == 5) {
                    String nombre = datos[0].trim();
                    String telefono = datos[1].trim();
                    String email = datos[2].trim();
                    String categoria = datos[3].trim();
                    boolean favorito = datos[4].trim().equalsIgnoreCase("true"); 

                    personas.add(new persona(nombre, telefono, email, categoria, favorito));
                }
            }
        }
        return personas;
    }

    // Método crucial para MODIFICAR/ELIMINAR
    public void actualizarContactos(List<persona> personas) throws IOException {
        // Usa 'false' en FileWriter para sobreescribir todo el archivo
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivo, false))) { 
            bw.write("NOMBRE;TELEFONO;EMAIL;CATEGORIA;FAVORITO");
            bw.newLine();
            for (persona p : personas) {
                bw.write(p.datosContacto());
                bw.newLine();
            }
        }
    }
}