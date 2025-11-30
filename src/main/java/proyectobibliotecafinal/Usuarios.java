package proyectobibliotecafinal;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Usuarios {
    protected int idUsuario;
    protected String nombre;
    protected String email;
    protected String telefono;
    protected String tipoUsuario;
    
    public Usuarios(int idUsuario, String nombre, String email, String telefono, String tipoUsuario) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.tipoUsuario = tipoUsuario;
    }
    
    public boolean registrar() {
        DatabaseConnection db = new DatabaseConnection();
        if (!db.isConnected()) return false;
        
        try (Connection conn = db.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO usuarios (nombre, email, telefono, tipo_usuario) VALUES (?, ?, ?, ?)", 
                 Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, nombre);
            pstmt.setString(2, email);
            pstmt.setString(3, telefono);
            pstmt.setString(4, tipoUsuario);
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        this.idUsuario = rs.getInt(1);
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error al registrar usuario: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
        return false;
    }
    
    public static List<Usuarios> obtenerTodosUsuarios() {
        List<Usuarios> usuarios = new ArrayList<>();
        DatabaseConnection db = new DatabaseConnection();
        
        if (!db.isConnected()) return usuarios;
        
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM usuarios")) {
            
            while (rs.next()) {
                Usuarios usuario;
                String tipo = rs.getString("tipo_usuario");
                if ("Estudiante".equals(tipo)) {
                    usuario = new Estudiante(
                        rs.getInt("id_usuario"),
                        rs.getString("nombre"),
                        rs.getString("email"),
                        rs.getString("telefono")
                    );
                } else {
                    usuario = new Profesor(
                        rs.getInt("id_usuario"),
                        rs.getString("nombre"),
                        rs.getString("email"),
                        rs.getString("telefono")
                    );
                }
                usuarios.add(usuario);
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener usuarios: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
        return usuarios;
    }
    
    public static Usuarios obtenerUsuarioPorId(int idUsuario) {
        DatabaseConnection db = new DatabaseConnection();
        
        if (!db.isConnected()) return null;
        
        try (Connection conn = db.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM usuarios WHERE id_usuario = ?")) {
            
            pstmt.setInt(1, idUsuario);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Usuarios usuario;
                String tipo = rs.getString("tipo_usuario");
                if ("Estudiante".equals(tipo)) {
                    usuario = new Estudiante(
                        rs.getInt("id_usuario"),
                        rs.getString("nombre"),
                        rs.getString("email"),
                        rs.getString("telefono")
                    );
                } else {
                    usuario = new Profesor(
                        rs.getInt("id_usuario"),
                        rs.getString("nombre"),
                        rs.getString("email"),
                        rs.getString("telefono")
                    );
                }
                return usuario;
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener usuario por ID: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
        return null;
    }

    public int getIdUsuario() { return idUsuario; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    public String getTelefono() { return telefono; }
    public String getTipoUsuario() { return tipoUsuario; }
    
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setEmail(String email) { this.email = email; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public void setTipoUsuario(String tipoUsuario) { this.tipoUsuario = tipoUsuario; }
}