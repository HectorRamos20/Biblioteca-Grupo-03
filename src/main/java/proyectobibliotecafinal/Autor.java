package proyectobibliotecafinal;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

class Autor {
    private int idAutor;
    private String nombre;
    
    public Autor(String nombre) {
        this.nombre = nombre;

    }
    
    public Autor(int idAutor, String nombre) {
        this.idAutor = idAutor;
        this.nombre = nombre;
    }

    public static List<Autor> obtenerTodosAutores() {
        List<Autor> autores = new ArrayList<>();
        try {
            DatabaseConnection db = new DatabaseConnection();
            String sql = "SELECT * FROM autores";
            Statement stmt = db.getConnection().createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                Autor autor = new Autor(rs.getInt("id_autor"), rs.getString("nombre"));
                autores.add(autor);
            }
            
            rs.close();
            stmt.close();
            db.closeConnection();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return autores;
    }
    
    public int getIdAutor() { return idAutor; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}