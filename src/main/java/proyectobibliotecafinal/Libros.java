package proyectobibliotecafinal;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Libros {
    private String isbn;
    private String titulo;
    private String autor;
    private String editorial;
    private int anioPublicacion;
    private String categoria;
    private String estado;
    
    public Libros(String isbn, String titulo, String autor, String editorial, 
                  int anioPublicacion, String categoria, String estado) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.editorial = editorial;
        this.anioPublicacion = anioPublicacion;
        this.categoria = categoria;
        this.estado = estado;
    }
    public boolean registrar() {
    DatabaseConnection db = new DatabaseConnection();
    if (!db.isConnected()) return false;
    
    try (Connection conn = db.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(
             "INSERT INTO libros (isbn, titulo, autor, editorial, anio_publicacion, categoria, estado) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
        
        pstmt.setString(1, isbn);
        pstmt.setString(2, titulo);
        pstmt.setString(3, autor);
        pstmt.setString(4, editorial);
        pstmt.setInt(5, anioPublicacion);
        pstmt.setString(6, categoria);
        pstmt.setString(7, estado);
        
        int result = pstmt.executeUpdate();
        return result > 0;
        
    } catch (SQLException e) {
        System.err.println("Error al registrar libro: " + e.getMessage());
        return false;
    } finally {
        db.closeConnection();
    }
}    
    public boolean actualizarInformacion() {
    DatabaseConnection db = new DatabaseConnection();
    if (!db.isConnected()) return false;
    
    try (Connection conn = db.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(
             "UPDATE libros SET titulo = ?, autor = ?, editorial = ?, anio_publicacion = ?, categoria = ?, estado = ? WHERE isbn = ?")) {
        
        pstmt.setString(1, titulo);
        pstmt.setString(2, autor);
        pstmt.setString(3, editorial);
        pstmt.setInt(4, anioPublicacion);
        pstmt.setString(5, categoria);
        pstmt.setString(6, estado);
        pstmt.setString(7, isbn);
        
        return pstmt.executeUpdate() > 0;
        
    } catch (SQLException e) {
        System.err.println("Error al actualizar libro: " + e.getMessage());
        return false;
    } finally {
        db.closeConnection();
    }
}
    public boolean actualizarInformacionSinEstado() {
    DatabaseConnection db = new DatabaseConnection();
    if (!db.isConnected()) return false;
    
    try (Connection conn = db.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(
             "UPDATE libros SET titulo = ?, autor = ?, editorial = ?, anio_publicacion = ?, categoria = ? WHERE isbn = ?")) {
        
        pstmt.setString(1, titulo);
        pstmt.setString(2, autor);
        pstmt.setString(3, editorial);
        pstmt.setInt(4, anioPublicacion);
        pstmt.setString(5, categoria);
        pstmt.setString(6, isbn);
        
        return pstmt.executeUpdate() > 0;
        
    } catch (SQLException e) {
        System.err.println("Error al actualizar información del libro: " + e.getMessage());
        return false;
    } finally {
        db.closeConnection();
    }
}
    public boolean actualizarSoloEstado() {
    DatabaseConnection db = new DatabaseConnection();
    if (!db.isConnected()) return false;
    
    try (Connection conn = db.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(
             "UPDATE libros SET estado = ? WHERE isbn = ?")) {
        
        pstmt.setString(1, estado);
        pstmt.setString(2, isbn);
        
        return pstmt.executeUpdate() > 0;
        
    } catch (SQLException e) {
        System.err.println("Error al actualizar estado del libro: " + e.getMessage());
        return false;
    } finally {
        db.closeConnection();
    }
}
    public static List<Libros> obtenerTodosLibros() {
        List<Libros> libros = new ArrayList<>();
        DatabaseConnection db = new DatabaseConnection();
        
        if (!db.isConnected()) {
            System.err.println("No hay conexión a la base de datos");
            return libros;
        }
        
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM libros")) {
            
            while (rs.next()) {
                Libros libro = new Libros(
                    rs.getString("isbn"),
                    rs.getString("titulo"),
                    rs.getString("autor"),
                    rs.getString("editorial"),
                    rs.getInt("anio_publicacion"),
                    rs.getString("categoria"),
                    rs.getString("estado")
                );
                libros.add(libro);
            }
            System.out.println("Libros cargados: " + libros.size());
            
        } catch (SQLException e) {
            System.err.println("Error al cargar libros: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
        return libros;
    }
    
    public static List<Libros> buscarLibros(String criterio) {
        List<Libros> libros = new ArrayList<>();
        DatabaseConnection db = new DatabaseConnection();
        
        if (!db.isConnected()) return libros;
        
        try (Connection conn = db.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT * FROM libros WHERE titulo LIKE ? OR autor LIKE ? OR categoria LIKE ?")) {
            
            String likeCriterio = "%" + criterio + "%";
            pstmt.setString(1, likeCriterio);
            pstmt.setString(2, likeCriterio);
            pstmt.setString(3, likeCriterio);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Libros libro = new Libros(
                    rs.getString("isbn"),
                    rs.getString("titulo"),
                    rs.getString("autor"),
                    rs.getString("editorial"),
                    rs.getInt("anio_publicacion"),
                    rs.getString("categoria"),
                    rs.getString("estado")
                );
                libros.add(libro);
            }
            
        } catch (SQLException e) {
            System.err.println("Error al buscar libros: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
        return libros;
    }
    
    
    public static Libros obtenerLibroPorIsbn(String isbn) {
        DatabaseConnection db = new DatabaseConnection();
        
        if (!db.isConnected()) return null;
        
        try (Connection conn = db.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM libros WHERE isbn = ?")) {
            
            pstmt.setString(1, isbn);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return new Libros(
                    rs.getString("isbn"),
                    rs.getString("titulo"),
                    rs.getString("autor"),
                    rs.getString("editorial"),
                    rs.getInt("anio_publicacion"),
                    rs.getString("categoria"),
                    rs.getString("estado")
                );
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener libro por ISBN: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
        return null;
    }
    
    public boolean verificarDisponibilidad() {
        return "Disponible".equals(estado);
    }

    // Getters y Setters
    public String getIsbn() { return isbn; }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public String getEditorial() { return editorial; }
    public int getAnioPublicacion() { return anioPublicacion; }
    public String getCategoria() { return categoria; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public void setAutor(String autor) { this.autor = autor; }
    public void setEditorial(String editorial) { this.editorial = editorial; }
    public void setAnioPublicacion(int anioPublicacion) { this.anioPublicacion = anioPublicacion; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
}