package proyectobibliotecafinal;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Multa {
    private String idMulta;
    private String idPrestamo;
    private double monto;
    private String motivo;
    private String estado;
    private Date fechaGeneracion;
    private Date fechaPago;
    
    public Multa(String idMulta, String idPrestamo, double monto, String motivo, String estado) {
        this.idMulta = idMulta;
        this.idPrestamo = idPrestamo;
        this.monto = monto;
        this.motivo = motivo;
        this.estado = estado;
        this.fechaGeneracion = new Date();
    }
    
    public boolean pagarMulta() {
        DatabaseConnection db = new DatabaseConnection();
        if (!db.isConnected()) return false;
        
        try (Connection conn = db.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "UPDATE multas SET estado = 'Pagada', fecha_pago = GETDATE() WHERE id_multa = ?")) {
            
            pstmt.setString(1, idMulta);
            boolean exito = pstmt.executeUpdate() > 0;
            
            if (exito) {
                this.estado = "Pagada";
                this.fechaPago = new Date();
            }
            return exito;
            
        } catch (SQLException e) {
            System.err.println("Error al pagar multa: " + e.getMessage());
            return false;
        } finally {
            db.closeConnection();
        }
    }
    public static List<Multa> obtenerMultasPorPrestamo(String idPrestamo) {
    List<Multa> multas = new ArrayList<>();
    DatabaseConnection db = new DatabaseConnection();
    
    if (!db.isConnected()) return multas;
    
    try (Connection conn = db.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(
             "SELECT * FROM multas WHERE id_prestamo = ? ORDER BY fecha_generacion DESC")) {
        
        pstmt.setString(1, idPrestamo);
        ResultSet rs = pstmt.executeQuery();
        
        while (rs.next()) {
            Multa multa = new Multa(
                rs.getString("id_multa"),
                rs.getString("id_prestamo"),
                rs.getDouble("monto"),
                rs.getString("motivo"),
                rs.getString("estado")
            );
            multa.fechaGeneracion = rs.getDate("fecha_generacion");
            multa.fechaPago = rs.getDate("fecha_pago");
            multas.add(multa);
        }
        
    } catch (SQLException e) {
        System.err.println("Error al obtener multas por préstamo: " + e.getMessage());
    } finally {
        db.closeConnection();
    }
    return multas;
}

    public static List<Multa> obtenerMultasPendientesUsuario(int idUsuario) {
        List<Multa> multas = new ArrayList<>();
        DatabaseConnection db = new DatabaseConnection();
        
        if (!db.isConnected()) return multas;
        
        try (Connection conn = db.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT m.* FROM multas m " +
                 "JOIN prestamos p ON m.id_prestamo = p.id_prestamo " +
                 "WHERE p.id_usuario = ? AND m.estado = 'Pendiente'")) {
            
            pstmt.setInt(1, idUsuario);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Multa multa = new Multa(
                    rs.getString("id_multa"),
                    rs.getString("id_prestamo"),
                    rs.getDouble("monto"),
                    rs.getString("motivo"),
                    rs.getString("estado")
                );
                multa.fechaGeneracion = rs.getDate("fecha_generacion");
                multa.fechaPago = rs.getDate("fecha_pago");
                multas.add(multa);
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener multas del usuario: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
        return multas;
    }

    public static List<Multa> obtenerTodasMultas() {
        List<Multa> multas = new ArrayList<>();
        DatabaseConnection db = new DatabaseConnection();
        
        if (!db.isConnected()) return multas;
        
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM multas ORDER BY fecha_generacion DESC")) {
            
            while (rs.next()) {
                Multa multa = new Multa(
                    rs.getString("id_multa"),
                    rs.getString("id_prestamo"),
                    rs.getDouble("monto"),
                    rs.getString("motivo"),
                    rs.getString("estado")
                );
                multa.fechaGeneracion = rs.getDate("fecha_generacion");
                multa.fechaPago = rs.getDate("fecha_pago");
                multas.add(multa);
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener todas las multas: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
        return multas;
    }
    
    public static double obtenerTotalMultasPendientes(int idUsuario) {
        DatabaseConnection db = new DatabaseConnection();
        if (!db.isConnected()) return 0.0;
        
        try (Connection conn = db.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT SUM(m.monto) as total FROM multas m " +
                 "JOIN prestamos p ON m.id_prestamo = p.id_prestamo " +
                 "WHERE p.id_usuario = ? AND m.estado = 'Pendiente'")) {
            
            pstmt.setInt(1, idUsuario);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble("total");
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener multas: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
        return 0.0;
    }

    // Getters
    public String getIdMulta() { return idMulta; }
    public String getIdPrestamo() { return idPrestamo; }
    public double getMonto() { return monto; }
    public String getMotivo() { return motivo; }
    public String getEstado() { return estado; }
    public Date getFechaGeneracion() { return fechaGeneracion; }
    public Date getFechaPago() { return fechaPago; }
}