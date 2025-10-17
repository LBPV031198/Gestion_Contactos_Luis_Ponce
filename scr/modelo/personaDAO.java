package modelo;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class personaDAO {

    private File archivo;
    private persona persona;

    public personaDAO(persona persona) {
        this.persona = persona;
        archivo = new File("c:/gestionContactos/datosContactos.csv");
        prepararArchivo();
    }

    private void prepararArchivo() {
        try {
            File directorio = new File("c:/gestionContactos");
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
            archivo.createNewFile();
            escribirEncabezado();
            return personas;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            boolean primeraLinea = true;

            while ((linea = br.readLine()) != null) {
                if (primeraLinea) {
                    primeraLinea = false; // Saltar encabezado
                    continue;
                }
                String[] datos = linea.split(";");
                if (datos.length == 5) {
                    String nombre = datos[0];
                    String telefono = datos[1];
                    String email = datos[2];
                    String categoria = datos[3];
                    boolean favorito = Boolean.parseBoolean(datos[4]);

                    persona p = new persona(nombre, telefono, email, categoria, favorito);
                    personas.add(p);
                }
            }
        }
        return personas;
    }

    public void actualizarContactos(List<persona> personas) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivo))) {
            bw.write("NOMBRE;TELEFONO;EMAIL;CATEGORIA;FAVORITO");
            bw.newLine();
            for (persona p : personas) {
                bw.write(p.datosContacto());
                bw.newLine();
            }
        }
    }
}
