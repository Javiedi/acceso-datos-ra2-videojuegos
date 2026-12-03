package modelo;

/** Una fila de la tabla animales (criterio g). Un atributo por columna. */
public class Animal {
    private int id;
    private String nombre;
    private String especie;
    private String estado;   // EN_REFUGIO | ADOPTADO | EN_TRATAMIENTO
    private int idCuidador;  // en la BD es una clave foránea; aquí, el id del cuidador

    public Animal() {
    }

    public Animal(int id, String nombre, String especie, String estado, int idCuidador) {
        this.id = id;
        this.nombre = nombre;
        this.especie = especie;
        this.estado = estado;
        this.idCuidador = idCuidador;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEspecie() { return especie; }
    public void setEspecie(String especie) { this.especie = especie; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public int getIdCuidador() { return idCuidador; }
    public void setIdCuidador(int idCuidador) { this.idCuidador = idCuidador; }

    @Override
    public String toString() {
        return "Animal [id=" + id + ", nombre=" + nombre + ", especie=" + especie
                + ", estado=" + estado + ", idCuidador=" + idCuidador + "]";
    }
}
