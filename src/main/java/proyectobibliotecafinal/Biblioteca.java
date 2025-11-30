package proyectobibliotecafinal;

import java.util.ArrayList;
import java.util.List;

class Biblioteca {
    private String nombre;
    private List<Libros> libros;
    private List<Categorias> categorias;
    private List<Autor> autores;
    
    public Biblioteca(String nombre) {
        this.nombre = nombre;
        this.libros = new ArrayList<>();
        this.categorias = new ArrayList<>();
        this.autores = new ArrayList<>();
    }
    
    public void generarReporte() {
        System.out.println("=== REPORTE DE BIBLIOTECA ===");
        System.out.println("Nombre: " + nombre);
        System.out.println("Total de libros: " + libros.size());
        System.out.println("Total de categorías: " + categorias.size());
        System.out.println("Total de autores: " + autores.size());
    }
    
    public void agregarLibro(Libros libro) {
        libros.add(libro);
    }
    
    public String getNombre() { return nombre; }
    public List<Libros> getLibros() { return libros; }
    public List<Categorias> getCategorias() { return categorias; }
    public List<Autor> getAutores() { return autores; }
    
    public void setNombre(String nombre) { this.nombre = nombre; }
}