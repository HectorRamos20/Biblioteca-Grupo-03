package proyectobibliotecafinal;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

class Categorias {
    private String idCategoria;
    private String nombre;
    private String descripcion;
    
    public Categorias(String idCategoria, String nombre, String descripcion) {
        this.idCategoria = idCategoria;
        this.nombre = nombre;
        this.descripcion = descripcion;

    }
    
    public static List<Categorias> obtenerTodasCategorias() {
        List<Categorias> categorias = new ArrayList<>();
        try {
            DatabaseConnection db = new DatabaseConnection();
            String sql = "SELECT * FROM categorias";
            Statement stmt = db.getConnection().createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                Categorias categoria = new Categorias(
                    rs.getString("id_categoria"),
                    rs.getString("nombre"),
                    rs.getString("descripcion")
                );
                categorias.add(categoria);
            }
            
            rs.close();
            stmt.close();
            db.closeConnection();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return categorias;
    }
    
    public String getIdCategoria() { return idCategoria; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}