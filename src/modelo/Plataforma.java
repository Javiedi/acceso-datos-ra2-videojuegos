package modelo;

public class Plataforma {
    private int id;
    private String nombre;
    private String fabricante;
    private int anioLanzamiento;

    public Plataforma() {
    }

    public Plataforma(int id, String nombre, String fabricante, int anioLanzamiento) {
        this.id = id;
        this.nombre = nombre;
        this.fabricante = fabricante;
        this.anioLanzamiento = anioLanzamiento;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getFabricante() {
        return fabricante;
    }

    public void setFabricante(String fabricante) {
        this.fabricante = fabricante;
    }

    public int getAnioLanzamiento() {
        return anioLanzamiento;
    }

    public void setAnioLanzamiento(int anioLanzamiento) {
        this.anioLanzamiento = anioLanzamiento;
    }

    @Override
    public String toString() {
        return "Plataforma{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", fabricante='" + fabricante + '\'' +
                ", anioLanzamiento=" + anioLanzamiento +
                '}';
    }
}
