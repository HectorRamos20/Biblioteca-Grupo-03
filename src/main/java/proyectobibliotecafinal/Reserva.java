package proyectobibliotecafinal;

import java.sql.*;
import java.util.Date;

public class Reserva {
    private String idReserva;
    private Date fechaReserva;
    private String estado;
    private int idUsuario;
    private String idLibro;
    
    public Reserva(String idReserva, int idUsuario, String idLibro) {
        this.idReserva = idReserva;
        this.idUsuario = idUsuario;
        this.idLibro = idLibro;
        this.fechaReserva = new Date();
        this.estado = "Pendiente";
    }
    
    public boolean registrar() {
        DatabaseConnection db = new DatabaseConnection();
        if (!db.isConnected()) return false;
        
        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            
            PreparedStatement pstmt = conn.prepareStatement(
                "INSERT INTO reservas (id_reserva, id_usuario, isbn_libro, fecha_reserva, estado) VALUES (?, ?, ?, ?, ?)");
            
            pstmt.setString(1, idReserva);
            pstmt.setInt(2, idUsuario);
            pstmt.setString(3, idLibro);
            pstmt.setDate(4, new java.sql.Date(fechaReserva.getTime()));
            pstmt.setString(5, estado);
            
            boolean exito = pstmt.executeUpdate() > 0;
            
            if (exito) {
                Libros libro = Libros.obtenerLibroPorIsbn(idLibro);
                if (libro != null && "Disponible".equals(libro.getEstado())) {
                    libro.setEstado("Reservado");
                    libro.actualizarInformacion();

                    notificarActualizacionLibro(idLibro, "Reservado");
                }
                
                mostrarConfirmacionReserva();
                conn.commit();
                return true;
            }
            
            conn.rollback();
            return false;
            
        } catch (SQLException e) {
            System.err.println("Error al registrar reserva: " + e.getMessage());
            return false;
        } finally {
            db.closeConnection();
        }
    }

    private void notificarActualizacionLibro(String isbn, String nuevoEstado) {
        System.out.println("Libro actualizado: " + isbn + " -> " + nuevoEstado);
        
        DatabaseConnection db = new DatabaseConnection();
        if (!db.isConnected()) return;
        
        try (Connection conn = db.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "UPDATE libros SET estado = ? WHERE isbn = ?")) {
            
            pstmt.setString(1, nuevoEstado);
            pstmt.setString(2, isbn);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Error al actualizar estado del libro: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
    }
    
    private void mostrarConfirmacionReserva() {
        System.out.println("Reserva registrada exitosamente: " + this.idReserva);
    }
    
    public static boolean tieneReservasPendientes(String isbn) {
        DatabaseConnection db = new DatabaseConnection();
        if (!db.isConnected()) return false;
        
        try (Connection conn = db.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT COUNT(*) as count FROM reservas WHERE isbn_libro = ? AND estado = 'Pendiente'")) {
            
            pstmt.setString(1, isbn);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count") > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error al verificar reservas: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
        return false;
    }

    public int getIdUsuario() { return idUsuario; }
    public String getIdReserva() { return idReserva; }
    public String getEstado() { return estado; }
    public Date getFechaReserva() { return fechaReserva; }
    public String getIdLibro() { return idLibro; }
}