package proyectobibliotecafinal;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Prestamos {
    private String idPrestamo;
    private Date fechaPrestamo;
    private Date fechaDevolucion;
    private Date fechaDevolucionEsperada;
    private String estado;
    private Libros libro;
    private Usuarios usuario;
    
    public Prestamos(String idPrestamo, Libros libro, Usuarios usuario, Date fechaPrestamo, Date fechaDevolucionEsperada) {
        this.idPrestamo = idPrestamo;
        this.libro = libro;
        this.usuario = usuario;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaDevolucionEsperada = fechaDevolucionEsperada;
        this.estado = "Activo";
        
        System.out.println("=== PRÉSTAMO CREADO ===");
        System.out.println("Fecha préstamo: " + fechaPrestamo);
        System.out.println("Fecha devolución esperada: " + fechaDevolucionEsperada);
        System.out.println("=== FIN PRÉSTAMO ===");
    }
    
    public boolean realizarPrestamo() {
        if (libro.getEstado().equals("Disponible") || libro.getEstado().equals("Reservado")) {
            DatabaseConnection db = new DatabaseConnection();
            if (!db.isConnected()) return false;
            
            try (Connection conn = db.getConnection()) {
                conn.setAutoCommit(false);
                
                int diasPrestamo = calcularDiasPrestamo(fechaPrestamo, fechaDevolucionEsperada);
                
                System.out.println("=== CÁLCULO DÍAS PRÉSTAMO ===");
                System.out.println("Fecha préstamo: " + fechaPrestamo);
                System.out.println("Fecha devolución esperada: " + fechaDevolucionEsperada);
                System.out.println("Días de préstamo calculados: " + diasPrestamo);
                System.out.println("=== FIN CÁLCULO ===");
                
                PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT INTO prestamos (id_prestamo, isbn_libro, id_usuario, fecha_prestamo, " +
                    "fecha_devolucion_esperada, estado, dias_prestamo) VALUES (?, ?, ?, ?, ?, ?, ?)");
                
                pstmt.setString(1, idPrestamo);
                pstmt.setString(2, libro.getIsbn());
                pstmt.setInt(3, usuario.getIdUsuario());
                pstmt.setDate(4, new java.sql.Date(fechaPrestamo.getTime()));
                pstmt.setDate(5, new java.sql.Date(fechaDevolucionEsperada.getTime()));
                pstmt.setString(6, estado);
                pstmt.setInt(7, diasPrestamo);
                
                boolean exito = pstmt.executeUpdate() > 0;
                if (exito) {
                    libro.setEstado("Prestado");
                    libro.actualizarInformacion();
                    
                    verificarYActualizarReservas(libro.getIsbn());
                    
                    conn.commit();
                    
                    System.out.println("PRÉSTAMO REGISTRADO EXITOSAMENTE");
                    System.out.println("Libro: " + libro.getTitulo());
                    System.out.println("Devolución esperada: " + fechaDevolucionEsperada);
                    System.out.println("Días de préstamo: " + diasPrestamo);
                } else {
                    conn.rollback();
                }
                return exito;
                
            } catch (SQLException e) {
                System.err.println("Error al realizar préstamo: " + e.getMessage());
                e.printStackTrace();
                return false;
            } finally {
                db.closeConnection();
            }
        }
        return false;
    }
    public boolean registrarDevolucion() {
    DatabaseConnection db = new DatabaseConnection();
    if (!db.isConnected()) return false;
    
    try (Connection conn = db.getConnection()) {
        conn.setAutoCommit(false);

        PreparedStatement pstmtSelect = conn.prepareStatement(
            "SELECT fecha_prestamo, fecha_devolucion_esperada FROM prestamos WHERE id_prestamo = ?");
        pstmtSelect.setString(1, idPrestamo);
        ResultSet rs = pstmtSelect.executeQuery();
        
        if (rs.next()) {
            this.fechaPrestamo = rs.getDate("fecha_prestamo");
            this.fechaDevolucionEsperada = rs.getDate("fecha_devolucion_esperada");
        }

        Date fechaDevolucionReal = new Date();

        int diasPrestamoReal = calcularDiasPrestamo(fechaPrestamo, fechaDevolucionReal);
        
        System.out.println("=== CÁLCULO DÍAS PRÉSTAMO REAL ===");
        System.out.println("Fecha préstamo: " + fechaPrestamo);
        System.out.println("Fecha devolución real: " + fechaDevolucionReal);
        System.out.println("Días de préstamo reales: " + diasPrestamoReal);
        System.out.println("=== FIN CÁLCULO ===");

        PreparedStatement pstmt = conn.prepareStatement(
            "UPDATE prestamos SET fecha_devolucion_real = CONVERT(date, GETDATE()), " +
            "estado = 'Devuelto', dias_prestamo = ? WHERE id_prestamo = ?");
        
        pstmt.setInt(1, diasPrestamoReal);
        pstmt.setString(2, idPrestamo);
        
        boolean exito = pstmt.executeUpdate() > 0;
        
        if (exito) {
            PreparedStatement pstmtGetFecha = conn.prepareStatement(
                "SELECT fecha_devolucion_real FROM prestamos WHERE id_prestamo = ?");
            pstmtGetFecha.setString(1, idPrestamo);
            ResultSet rsFecha = pstmtGetFecha.executeQuery();
            if (rsFecha.next()) {
                this.fechaDevolucion = rsFecha.getDate("fecha_devolucion_real");
            }

            int diasRetraso = calcularDiasRetraso();
            
            if (diasRetraso > 0) {
                double montoMulta = diasRetraso * 5.0;
                
                PreparedStatement pstmtMulta = conn.prepareStatement(
                    "INSERT INTO multas (id_prestamo, monto, dias_retraso, motivo, estado, fecha_generacion) " +
                    "VALUES (?, ?, ?, ?, 'Pendiente', CONVERT(date, GETDATE()))");
                
                pstmtMulta.setString(1, this.idPrestamo);
                pstmtMulta.setDouble(2, montoMulta);
                pstmtMulta.setInt(3, diasRetraso);
                pstmtMulta.setString(4, "Retraso de " + diasRetraso + " día(s)");
                pstmtMulta.executeUpdate();
                
                System.out.println("MULTA GENERADA: $" + montoMulta + " por " + diasRetraso + " días de retraso");
            } else {
                System.out.println("Devolución a tiempo - SIN MULTA");
            }

            String nuevoEstado = determinarNuevoEstadoLibro(conn, libro.getIsbn());
            libro.setEstado(nuevoEstado);
            libro.actualizarInformacion();
            
            conn.commit();
            System.out.println("DEVOLUCIÓN REGISTRADA EXITOSAMENTE");
            System.out.println("Días totales de préstamo: " + diasPrestamoReal);
            return true;
        }
        
        conn.rollback();
        return false;
        
    } catch (SQLException e) {
        System.err.println("Error al registrar devolución: " + e.getMessage());
        e.printStackTrace();
        return false;
    } finally {
        db.closeConnection();
    }
}
   
    private int calcularDiasPrestamo(Date fechaInicio, Date fechaFin) {
        if (fechaInicio == null || fechaFin == null) {
            return 0;
        }
        long diff = fechaFin.getTime() - fechaInicio.getTime();
        int dias = (int) (diff / (1000 * 60 * 60 * 24));
        return Math.max(dias, 0);
    }
    
    private int calcularDiasRetraso() {
        if (fechaDevolucionEsperada == null || fechaDevolucion == null) {
            return 0;
        }

        long diff = fechaDevolucion.getTime() - fechaDevolucionEsperada.getTime();
        int dias = (int) (diff / (1000 * 60 * 60 * 24));
        
        System.out.println("=== CÁLCULO MULTA ===");
        System.out.println("Fecha préstamo: " + fechaPrestamo);
        System.out.println("Fecha esperada: " + fechaDevolucionEsperada);
        System.out.println("Fecha devolución: " + fechaDevolucion);
        System.out.println("Días de retraso: " + Math.max(dias, 0));
        System.out.println("=== FIN CÁLCULO ===");
        
        return Math.max(dias, 0);
    }

    public static List<MultaCalculada> calcularMultasEnTiempoReal() {
        List<MultaCalculada> multasCalculadas = new ArrayList<>();
        DatabaseConnection db = new DatabaseConnection();
        
        if (!db.isConnected()) return multasCalculadas;
        
        try (Connection conn = db.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT p.id_prestamo, p.id_usuario, p.fecha_prestamo, p.fecha_devolucion_esperada, " +
                 "DATEDIFF(DAY, p.fecha_devolucion_esperada, CONVERT(date, GETDATE())) as dias_retraso " +
                 "FROM prestamos p " +
                 "WHERE p.estado = 'Activo' " +
                 "AND p.fecha_devolucion_real IS NULL " +
                 "AND p.fecha_devolucion_esperada < CONVERT(date, GETDATE()) " +
                 "AND NOT EXISTS (SELECT 1 FROM multas m WHERE m.id_prestamo = p.id_prestamo)")) {
            
            ResultSet rs = pstmt.executeQuery();
            
            System.out.println("Buscando préstamos vencidos activos...");
            
            while (rs.next()) {
                String idPrestamo = rs.getString("id_prestamo");
                int idUsuario = rs.getInt("id_usuario");
                int diasRetraso = rs.getInt("dias_retraso");
                
                System.out.println("Préstamo vencido encontrado: " + idPrestamo + " - " + diasRetraso + " días");
                
                if (diasRetraso > 0) {
                    double monto = diasRetraso * 5.0;
                    MultaCalculada multa = new MultaCalculada(
                        idPrestamo, 
                        idUsuario, 
                        monto, 
                        "Retraso de " + diasRetraso + " día(s)"
                    );
                    multasCalculadas.add(multa);
                }
            }
            
            System.out.println("Multas calculadas: " + multasCalculadas.size());
            
        } catch (SQLException e) {
            System.err.println("Error al calcular multas: " + e.getMessage());
            e.printStackTrace();
        } finally {
            db.closeConnection();
        }
        
        return multasCalculadas;
    }

    public static class MultaCalculada {
        public String idPrestamo;
        public int idUsuario;
        public double monto;
        public String motivo;
        
        public MultaCalculada(String idPrestamo, int idUsuario, double monto, String motivo) {
            this.idPrestamo = idPrestamo;
            this.idUsuario = idUsuario;
            this.monto = monto;
            this.motivo = motivo;
        }
    }

    private String determinarNuevoEstadoLibro(Connection conn, String isbn) throws SQLException {
        PreparedStatement pstmt = conn.prepareStatement(
            "SELECT COUNT(*) as count FROM reservas WHERE isbn_libro = ? AND estado = 'Pendiente'");
        
        pstmt.setString(1, isbn);
        ResultSet rs = pstmt.executeQuery();
        
        if (rs.next() && rs.getInt("count") > 0) {
            return "Reservado";
        } else {
            return "Disponible";
        }
    }
    
    private void verificarYActualizarReservas(String isbn) {
        DatabaseConnection db = new DatabaseConnection();
        if (!db.isConnected()) return;
        
        try (Connection conn = db.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT TOP 1 id_reserva, id_usuario FROM reservas WHERE isbn_libro = ? AND estado = 'Pendiente' ORDER BY fecha_reserva")) {
            
            pstmt.setString(1, isbn);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                actualizarEstadoReserva(rs.getString("id_reserva"), "Activa");
            }
            
        } catch (SQLException e) {
            System.err.println("Error al verificar reservas: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
    }

    private void actualizarEstadoReserva(String idReserva, String estado) {
        DatabaseConnection db = new DatabaseConnection();
        if (!db.isConnected()) return;
        
        try (Connection conn = db.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "UPDATE reservas SET estado = ? WHERE id_reserva = ?")) {
            
            pstmt.setString(1, estado);
            pstmt.setString(2, idReserva);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Error al actualizar estado de reserva: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
    }
    
    public static Prestamos obtenerPrestamoActivoPorLibro(String isbn) {
        DatabaseConnection db = new DatabaseConnection();
        if (!db.isConnected()) return null;
        
        try (Connection conn = db.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT p.*, l.titulo, l.autor, l.editorial, l.anio_publicacion, l.categoria, l.estado " +
                 "FROM prestamos p " +
                 "JOIN libros l ON p.isbn_libro = l.isbn " +
                 "WHERE p.isbn_libro = ? AND p.estado = 'Activo'")) {
            
            pstmt.setString(1, isbn);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Libros libro = new Libros(
                    rs.getString("isbn_libro"),
                    rs.getString("titulo"),
                    rs.getString("autor"),
                    rs.getString("editorial"),
                    rs.getInt("anio_publicacion"),
                    rs.getString("categoria"),
                    rs.getString("estado")
                );
                
                Usuarios usuario = Usuarios.obtenerUsuarioPorId(rs.getInt("id_usuario"));

                Prestamos prestamo = new Prestamos(
                    rs.getString("id_prestamo"), 
                    libro, 
                    usuario,
                    rs.getDate("fecha_prestamo"),
                    rs.getDate("fecha_devolucion_esperada")
                );
                prestamo.estado = rs.getString("estado");
                
                return prestamo;
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener préstamo activo: " + e.getMessage());
        } finally {
            db.closeConnection();
        }
        return null;
    }
    
    public int obtenerDiasRetraso() {
        if (fechaDevolucionEsperada == null) return 0;
        Date fechaCalculo = (fechaDevolucion != null) ? fechaDevolucion : new Date();

        if (fechaCalculo.after(fechaDevolucionEsperada)) {
            long diff = fechaCalculo.getTime() - fechaDevolucionEsperada.getTime();
            int dias = (int) (diff / (1000 * 60 * 60 * 24));
            return Math.max(dias, 0);
        }
        return 0;
    }

    public String getIdPrestamo() { return idPrestamo; }
    public Libros getLibro() { return libro; }
    public Usuarios getUsuario() { return usuario; }
    public Date getFechaDevolucionEsperada() { return fechaDevolucionEsperada; }
    public String getEstado() { return estado; }
}