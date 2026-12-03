package modelo;

/** Una fila de la tabla cuidadores (criterio g). */
public class Cuidador {
    private int id;
    private String nombre;
    private String telefono; // puede ser null (columna sin NOT NULL)

    public Cuidador() {
    }

    public Cuidador(int id, String nombre, String telefono) {
        this.id = id;
        this.nombre = nombre;
        this.telefono = telefono;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    @Override
    public String toString() {
        return "Cuidador [id=" + id + ", nombre=" + nombre + ", telefono=" + telefono + "]";
    }
}
