package modelo;

public class persona {
    private String nombre;
    private String telefono;
    private String email;
    private String categoria;
    private boolean favorito;

    public persona(String nombre, String telefono, String email, String categoria, boolean favorito) {
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
        this.categoria = categoria;
        this.favorito = favorito;
    }

    // Getters
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public String getEmail() { return email; }
    public String getCategoria() { return categoria; }
    public boolean isFavorito() { return favorito; }

    // Setters
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public void setEmail(String email) { this.email = email; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public void setFavorito(boolean favorito) { this.favorito = favorito; }

    // Devuelve los datos en formato CSV (separador ;)
    public String datosContacto() {
        return nombre + ";" + telefono + ";" + email + ";" + categoria + ";" + String.valueOf(favorito);
    }
}