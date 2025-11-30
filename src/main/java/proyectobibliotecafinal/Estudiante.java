package proyectobibliotecafinal;

public class Estudiante extends Usuarios {
    public Estudiante(int idUsuario, String nombre, String email, String telefono) {
        super(idUsuario, nombre, email, telefono, "Estudiante");
    }
}