package proyectobibliotecafinal;

public class Profesor extends Usuarios {
    public Profesor(int idUsuario, String nombre, String email, String telefono) {
        super(idUsuario, nombre, email, telefono, "Profesor");
    }
}