package proyectobibliotecafinal;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

class BibliotecaGUI extends JFrame {
    private Biblioteca biblioteca;
    private JTable tablaLibros;
    private DefaultTableModel modeloTabla;
    private JTextArea areaResultados;
    
    public BibliotecaGUI() {
        biblioteca = new Biblioteca("Biblioteca Central");
        inicializarComponentes();
        cargarDatosDesdeBD();
    }
    private void inicializarComponentes() {
        setTitle("Sistema de Gestión de Biblioteca");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBackground(new Color(240, 245, 250));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel panelTitulo = new JPanel();
        panelTitulo.setBackground(new Color(100, 150, 200));
        JLabel lblTitulo = new JLabel("SISTEMA DE GESTIÓN DE BIBLIOTECA");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitulo.setForeground(Color.WHITE);
        panelTitulo.add(lblTitulo);

        JPanel panelBotones = new JPanel(new GridLayout(2, 4, 10, 10));
        panelBotones.setBackground(new Color(240, 245, 250));
        panelBotones.setBorder(BorderFactory.createTitledBorder("Operaciones"));

        JButton btnAgregarLibro = crearBoton("Agregar/Editar Libro", new Color(120, 200, 120));
        JButton btnRegistrarUsuario = crearBoton("Registrar Usuario", new Color(150, 180, 220));
        JButton btnRealizarPrestamo = crearBoton("Realizar Préstamo", new Color(255, 200, 100));
        JButton btnDevolverLibro = crearBoton("Devolver Libro", new Color(255, 150, 150));
        JButton btnBuscarLibro = crearBoton("Buscar Libro", new Color(200, 150, 255));
        JButton btnGenerarReporte = crearBoton("Generar Reporte", new Color(100, 220, 200));
        JButton btnVerMultas = crearBoton("Ver Multas", new Color(255, 180, 180));
        JButton btnReservar = crearBoton("Reservar", new Color(180, 220, 180));
        JButton btnPagarMulta = crearBoton("Pagar Multa", new Color(200, 100, 100));

        panelBotones.add(btnAgregarLibro);
        panelBotones.add(btnRegistrarUsuario);
        panelBotones.add(btnRealizarPrestamo);
        panelBotones.add(btnDevolverLibro);
        panelBotones.add(btnBuscarLibro);
        panelBotones.add(btnGenerarReporte);
        panelBotones.add(btnVerMultas);
        panelBotones.add(btnReservar);
        panelBotones.add(btnPagarMulta);

        String[] columnas = {"ISBN", "Título", "Autor", "Editorial", "Año", "Categoría", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0);
        tablaLibros = new JTable(modeloTabla);
        tablaLibros.setRowHeight(25);
        tablaLibros.setFont(new Font("Arial", Font.PLAIN, 12));
        tablaLibros.getTableHeader().setBackground(new Color(150, 180, 220));
        tablaLibros.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        tablaLibros.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    
    tablaLibros.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent evt) {
            int row = tablaLibros.rowAtPoint(evt.getPoint());
            if (row != -1 && tablaLibros.isRowSelected(row)) {
                if (SwingUtilities.isRightMouseButton(evt)) {
                    tablaLibros.clearSelection();
                    areaResultados.append("Libro deseleccionado\n");
                }
            }
        }
    });

        JScrollPane scrollTabla = new JScrollPane(tablaLibros);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Catálogo de Libros"));

        areaResultados = new JTextArea(8, 40);
        areaResultados.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaResultados.setEditable(false);
        areaResultados.setBackground(new Color(255, 255, 245));
        JScrollPane scrollResultados = new JScrollPane(areaResultados);
        scrollResultados.setBorder(BorderFactory.createTitledBorder("Resultados y Mensajes"));

        JPanel panelCentro = new JPanel(new BorderLayout(10, 10));
        panelCentro.setBackground(new Color(240, 245, 250));
        panelCentro.add(scrollTabla, BorderLayout.CENTER);
        panelCentro.add(scrollResultados, BorderLayout.SOUTH);

        panelPrincipal.add(panelTitulo, BorderLayout.NORTH);
        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);
        panelPrincipal.add(panelCentro, BorderLayout.CENTER);

        add(panelPrincipal);

        btnAgregarLibro.addActionListener(e -> agregarLibro());
        btnRegistrarUsuario.addActionListener(e -> registrarUsuario());
        btnRealizarPrestamo.addActionListener(e -> realizarPrestamo());
        btnDevolverLibro.addActionListener(e -> devolverLibro());
        btnBuscarLibro.addActionListener(e -> buscarLibro());
        btnGenerarReporte.addActionListener(e -> generarReporte());
        btnVerMultas.addActionListener(e -> verMultas());
        btnReservar.addActionListener(e -> realizarReserva());
        btnPagarMulta.addActionListener(e -> pagarMulta());
    }

    
    private void agregarLibro() {
    int fila = tablaLibros.getSelectedRow();
    
    if (fila == -1) {
        agregarNuevoLibro();
    } else {
        editarLibroExistente(fila);
    }
}

private void agregarNuevoLibro() {
    JTextField txtIsbn = new JTextField();
    JTextField txtTitulo = new JTextField();
    JTextField txtAutor = new JTextField();
    JTextField txtEditorial = new JTextField();
    JTextField txtAnio = new JTextField();
    JTextField txtCategoria = new JTextField();
    
    Object[] campos = {
        "ISBN:*", txtIsbn,
        "Título:*", txtTitulo,
        "Autor:*", txtAutor,
        "Editorial:", txtEditorial,
        "Año Publicación:", txtAnio,
        "Categoría:", txtCategoria
    };
    
    int resultado = JOptionPane.showConfirmDialog(this, campos, 
        "Agregar Nuevo Libro", JOptionPane.OK_CANCEL_OPTION);
    
    if (resultado == JOptionPane.OK_OPTION) {
        try {
            if (txtIsbn.getText().trim().isEmpty() || 
                txtTitulo.getText().trim().isEmpty() || 
                txtAutor.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Los campos marcados con (*) son obligatorios");
                return;
            }

            Libros libroExistente = Libros.obtenerLibroPorIsbn(txtIsbn.getText().trim());
            if (libroExistente != null) {
                JOptionPane.showMessageDialog(this, 
                    "Ya existe un libro con este ISBN: " + libroExistente.getTitulo());
                return;
            }

            Libros nuevoLibro = new Libros(
                txtIsbn.getText().trim(),
                txtTitulo.getText().trim(),
                txtAutor.getText().trim(),
                txtEditorial.getText().trim(),
                txtAnio.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtAnio.getText().trim()),
                txtCategoria.getText().trim(),
                "Disponible"
            );
            
            if (nuevoLibro.registrar()) {
                refrescarDatosCompletos();
                areaResultados.append("Nuevo libro agregado: " + nuevoLibro.getTitulo() + "\n");
                JOptionPane.showMessageDialog(this, "Libro agregado exitosamente!");
            } else {
                JOptionPane.showMessageDialog(this, "Error al agregar el libro");
            }
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: El año debe ser un número válido");
        }
    }
}

private void editarLibroExistente(int fila) {
    String isbnOriginal = (String) modeloTabla.getValueAt(fila, 0);
    Libros libroExistente = Libros.obtenerLibroPorIsbn(isbnOriginal);
    
    if (libroExistente == null) {
        JOptionPane.showMessageDialog(this, "Libro no encontrado");
        return;
    }
    
    JTextField txtIsbn = new JTextField(libroExistente.getIsbn());
    JTextField txtTitulo = new JTextField(libroExistente.getTitulo());
    JTextField txtAutor = new JTextField(libroExistente.getAutor());
    JTextField txtEditorial = new JTextField(libroExistente.getEditorial());
    JTextField txtAnio = new JTextField(String.valueOf(libroExistente.getAnioPublicacion()));
    JTextField txtCategoria = new JTextField(libroExistente.getCategoria());
    
    boolean estaPrestado = libroExistente.getEstado().equals("Prestado");
    txtIsbn.setEditable(!estaPrestado);
    
    Object[] campos = {
        "ISBN:", txtIsbn,
        "Título:", txtTitulo,
        "Autor:", txtAutor,
        "Editorial:", txtEditorial,
        "Año:", txtAnio,
        "Categoría:", txtCategoria
    };
    
    String tituloDialogo = estaPrestado ? 
        "Editar Libro (PRESTADO - No se puede cambiar ISBN)" : "Editar Libro";
    
    int resultado = JOptionPane.showConfirmDialog(this, campos, tituloDialogo, 
                                                   JOptionPane.OK_CANCEL_OPTION);
    if (resultado == JOptionPane.OK_OPTION) {
        try {
            libroExistente.setTitulo(txtTitulo.getText());
            libroExistente.setAutor(txtAutor.getText());
            libroExistente.setEditorial(txtEditorial.getText());
            libroExistente.setAnioPublicacion(Integer.parseInt(txtAnio.getText()));
            libroExistente.setCategoria(txtCategoria.getText());
            
            boolean exito;
            if (estaPrestado) {
                exito = libroExistente.actualizarInformacionSinEstado();
            } else {
                exito = libroExistente.actualizarInformacion();
            }
            
            if (exito) {
                refrescarDatosCompletos();
                areaResultados.append("Libro actualizado: " + libroExistente.getTitulo() + 
                                    (estaPrestado ? " (solo información, estado preservado)" : "") + "\n");
            } else {
                JOptionPane.showMessageDialog(this, "Error al actualizar el libro");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: Año inválido");
        }
    }
}

    private void refrescarDatosCompletos() {
        biblioteca.getLibros().clear();
        List<Libros> librosActualizados = Libros.obtenerTodosLibros();
        for (Libros libro : librosActualizados) {
            biblioteca.agregarLibro(libro);
        }
        actualizarTablaVisual();
    }

    private void actualizarTablaVisual() {
        modeloTabla.setRowCount(0);
        for (Libros libro : biblioteca.getLibros()) {
            Object[] fila = {
                libro.getIsbn(),
                libro.getTitulo(),
                libro.getAutor(),
                libro.getEditorial(),
                libro.getAnioPublicacion(),
                libro.getCategoria(),
                libro.getEstado()
            };
            modeloTabla.addRow(fila);
        }
    }
    private void devolverLibro() {
    int fila = tablaLibros.getSelectedRow();
    if (fila == -1) {
        JOptionPane.showMessageDialog(this, "Seleccione un libro de la tabla");
        return;
    }
    
    String isbn = (String) modeloTabla.getValueAt(fila, 0);
    Prestamos prestamo = Prestamos.obtenerPrestamoActivoPorLibro(isbn);
    
    if (prestamo != null) {
        if (prestamo.registrarDevolucion()) {
            refrescarDatosCompletos();
            
            int diasRetraso = prestamo.obtenerDiasRetraso();
            if (diasRetraso > 0) {
                double multa = diasRetraso * 5.0;
                areaResultados.append("Devolución registrada: " + prestamo.getLibro().getTitulo() + "\n");
                areaResultados.append("Multa generada: $" + multa + " por " + diasRetraso + " día(s) de retraso\n");
                areaResultados.append("Use 'Pagar Multa' para liquidar\n");
            } else {
                areaResultados.append("Devolución a tiempo: " + prestamo.getLibro().getTitulo() + "\n");
                areaResultados.append("Sin multas\n");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Error al registrar la devolución");
        }
    } else {
        JOptionPane.showMessageDialog(this, "No se encontró préstamo activo para este libro");
    }
}

    private JButton crearBoton(String texto, Color color) {
        JButton boton = new JButton(texto);
        boton.setBackground(color);
        boton.setFont(new Font("Arial", Font.BOLD, 12));
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
    }
    
    private void cargarDatosDesdeBD() {
        List<Libros> libros = Libros.obtenerTodosLibros();
        for (Libros libro : libros) {
            biblioteca.agregarLibro(libro);
        }
        actualizarTablaVisual();
        areaResultados.append("Sistema iniciado. Libros cargados desde BD: " + libros.size() + "\n");
    }
   
    private void realizarPrestamo() {
    int fila = tablaLibros.getSelectedRow();
    if (fila == -1) {
        JOptionPane.showMessageDialog(this, "Seleccione un libro de la tabla");
        return;
    }
    
    String isbn = (String) modeloTabla.getValueAt(fila, 0);
    String estadoActual = (String) modeloTabla.getValueAt(fila, 6);
    Libros libro = Libros.obtenerLibroPorIsbn(isbn);

    if (!estadoActual.equals("Disponible") && !estadoActual.equals("Reservado")) {
        JOptionPane.showMessageDialog(this, 
            "El libro no está disponible para préstamo. Estado actual: " + estadoActual);
        return;
    }
    
    if (libro != null) {
        List<Usuarios> usuarios = Usuarios.obtenerTodosUsuarios();
        if (usuarios.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay usuarios registrados");
            return;
        }
        
        String[] nombresUsuarios = usuarios.stream()
            .map(u -> u.getIdUsuario() + " - " + u.getNombre() + " (" + u.getTipoUsuario() + ")")
            .toArray(String[]::new);
        
        String usuarioSeleccionado = (String) JOptionPane.showInputDialog(this,
            "Seleccione un usuario:", "Seleccionar Usuario",
            JOptionPane.QUESTION_MESSAGE, null, nombresUsuarios, nombresUsuarios[0]);
        
        if (usuarioSeleccionado == null) return;
        
        int idUsuario = Integer.parseInt(usuarioSeleccionado.split(" - ")[0]);
        Usuarios usuario = Usuarios.obtenerUsuarioPorId(idUsuario);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        
        JTextField txtFechaPrestamo = new JTextField("dd/MM/yyyy");
        JTextField txtFechaDevolucion = new JTextField("dd/MM/yyyy");
        
        panel.add(new JLabel("Fecha de Préstamo (dd/MM/yyyy):"));
        panel.add(txtFechaPrestamo);
        panel.add(new JLabel("Fecha de Devolución (dd/MM/yyyy):"));
        panel.add(txtFechaDevolucion);
        panel.add(new JLabel("Multa por día de retraso: $5"));
        panel.add(new JLabel(""));
        
        int result = JOptionPane.showConfirmDialog(this, panel, 
            "Registrar Préstamo - " + libro.getTitulo(), 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy");
                sdf.setLenient(false);
                
                java.util.Date fechaPrestamo = sdf.parse(txtFechaPrestamo.getText().trim());
                java.util.Date fechaDevolucion = sdf.parse(txtFechaDevolucion.getText().trim());
                
                if (!fechaDevolucion.after(fechaPrestamo)) {
                    JOptionPane.showMessageDialog(this, 
                        "La fecha de devolución debe ser posterior a la fecha de préstamo");
                    return;
                }
                
                Prestamos prestamo = new Prestamos("P" + System.currentTimeMillis(), libro, usuario, 
                    new java.sql.Date(fechaPrestamo.getTime()), 
                    new java.sql.Date(fechaDevolucion.getTime()));
                    
                if (prestamo.realizarPrestamo()) {
                    refrescarDatosCompletos();
                    areaResultados.append("Préstamo realizado: " + libro.getTitulo() + "\n");
                    areaResultados.append("   Usuario: " + usuario.getNombre() + "\n");
                    areaResultados.append("   Préstamo: " + sdf.format(fechaPrestamo) + "\n");
                    areaResultados.append("   Devolución esperada: " + sdf.format(fechaDevolucion) + "\n");
                    areaResultados.append("   Multa: $5 por cada día de retraso\n\n");
                } else {
                    JOptionPane.showMessageDialog(this, "Error al realizar el préstamo");
                }
                
            } catch (java.text.ParseException e) {
                JOptionPane.showMessageDialog(this, 
                    "Formato de fecha incorrecto. Use: dd/MM/yyyy\nEjemplo: 22/11/2025");
            }
        }
    } else {
        JOptionPane.showMessageDialog(this, "Libro no encontrado");
    }
}
    private void realizarReserva() {
        int fila = tablaLibros.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un libro de la tabla");
            return;
        }
        
        String isbn = (String) modeloTabla.getValueAt(fila, 0);
        String titulo = (String) modeloTabla.getValueAt(fila, 1);
        String estado = (String) modeloTabla.getValueAt(fila, 6);

        if (estado.equals("No Disponible")) {
            JOptionPane.showMessageDialog(this, 
                "Este libro no está disponible para reservar.");
            return;
        }

        List<Usuarios> usuarios = Usuarios.obtenerTodosUsuarios();
        if (usuarios.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay usuarios registrados");
            return;
        }
        
        String[] nombresUsuarios = usuarios.stream()
            .map(u -> u.getIdUsuario() + " - " + u.getNombre() + " (" + u.getTipoUsuario() + ")")
            .toArray(String[]::new);
        
        String usuarioSeleccionado = (String) JOptionPane.showInputDialog(this,
            "Seleccione un usuario:", "Seleccionar Usuario",
            JOptionPane.QUESTION_MESSAGE, null, nombresUsuarios, nombresUsuarios[0]);
        
        if (usuarioSeleccionado != null) {
            int idUsuario = Integer.parseInt(usuarioSeleccionado.split(" - ")[0]);
            Reserva reserva = new Reserva("R" + System.currentTimeMillis(), 
                                         idUsuario, isbn);
            if (reserva.registrar()) {
                areaResultados.append("Reserva realizada para: " + titulo + 
                                    " por usuario ID: " + idUsuario + "\n");

                String mensajeEstado = "";
                if (estado.equals("Disponible")) {
                    mensajeEstado = "Reserva activa - El libro ahora está RESERVADO";
                } else if (estado.equals("Prestado")) {
                    mensajeEstado = "En cola de espera (libro actualmente prestado)";
                } else {
                    mensajeEstado = "Reserva registrada";
                }

                JOptionPane.showMessageDialog(this, 
                    "RESERVA EXITOSA\n\n" +
                    "Libro: " + titulo + "\n" +
                    "Usuario: " + usuarioSeleccionado.split(" - ")[1] + "\n" +
                    "Estado: " + mensajeEstado);

                refrescarDatosCompletos();
                
            } else {
                JOptionPane.showMessageDialog(this, "Error al realizar la reserva");
            }
        }
    }
    
    private void registrarUsuario() {
        String[] opciones = {"Estudiante", "Profesor"};
        int tipo = JOptionPane.showOptionDialog(this, "Seleccione el tipo de usuario:", 
                                                "Registrar Usuario",
                                                JOptionPane.DEFAULT_OPTION, 
                                                JOptionPane.QUESTION_MESSAGE, 
                                                null, opciones, opciones[0]);
        
        JTextField txtNombre = new JTextField();
        JTextField txtEmail = new JTextField();
        JTextField txtTelefono = new JTextField();
        
        Object[] campos = {
            "Nombre:", txtNombre,
            "Email:", txtEmail,
            "Teléfono:", txtTelefono
        };
        
        int resultado = JOptionPane.showConfirmDialog(this, campos, "Datos del Usuario", 
                                                       JOptionPane.OK_CANCEL_OPTION);
        if (resultado == JOptionPane.OK_OPTION) {
            try {
                Usuarios usuario;
                if (tipo == 0) {
                    usuario = new Estudiante(0, txtNombre.getText(), txtEmail.getText(), 
                                            txtTelefono.getText());
                } else {
                    usuario = new Profesor(0, txtNombre.getText(), txtEmail.getText(), 
                                          txtTelefono.getText());
                }
                
                if (usuario.registrar()) {
                    areaResultados.append("Usuario registrado: " + txtNombre.getText() + 
                                         " (" + opciones[tipo] + ")\n");
                } else {
                    JOptionPane.showMessageDialog(this, "Error al registrar usuario");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Error: Teléfono inválido");
            }
        }
    }
    
    private void buscarLibro() {
        String busqueda = JOptionPane.showInputDialog(this, "Ingrese título, autor o categoría:");
        if (busqueda != null && !busqueda.trim().isEmpty()) {
            List<Libros> resultados = Libros.buscarLibros(busqueda);
            areaResultados.append("\nResultados de búsqueda para: " + busqueda + "\n");
            
            if (!resultados.isEmpty()) {
                for (Libros libro : resultados) {
                    areaResultados.append(libro.getTitulo() + " - " + 
                                         libro.getAutor() + " [" + libro.getEstado() + "]\n");
                }
                areaResultados.append("Total encontrados: " + resultados.size() + "\n");
            } else {
                areaResultados.append("No se encontraron resultados\n");
            }
        }
    }
    
    private void generarReporte() {
        List<Libros> todosLibros = Libros.obtenerTodosLibros();
        List<Usuarios> todosUsuarios = Usuarios.obtenerTodosUsuarios();
        
        long disponibles = todosLibros.stream().filter(l -> "Disponible".equals(l.getEstado())).count();
        long prestados = todosLibros.stream().filter(l -> "Prestado".equals(l.getEstado())).count();
        long reservados = todosLibros.stream().filter(l -> "Reservado".equals(l.getEstado())).count();
        
        areaResultados.append("\n========== REPORTE DE BIBLIOTECA ==========\n");
        areaResultados.append("  Total de libros: " + todosLibros.size() + "\n");
        areaResultados.append("  Libros disponibles: " + disponibles + "\n");
        areaResultados.append("  Libros prestados: " + prestados + "\n");
        areaResultados.append("  Libros reservados: " + reservados + "\n");
        areaResultados.append("  Total de usuarios: " + todosUsuarios.size() + "\n");
        areaResultados.append("  Estudiantes: " + 
                            todosUsuarios.stream().filter(u -> "Estudiante".equals(u.getTipoUsuario())).count() + "\n");
        areaResultados.append("  Profesores: " + 
                            todosUsuarios.stream().filter(u -> "Profesor".equals(u.getTipoUsuario())).count() + "\n");
        areaResultados.append("============================================\n");
    }
    
    private void verMultas() {
        areaResultados.append("\n=== MULTAS ===\n");
        
        List<Prestamos.MultaCalculada> multasEnTiempoReal = Prestamos.calcularMultasEnTiempoReal();
        
        if (multasEnTiempoReal.isEmpty()) {
            areaResultados.append("  No hay préstamos vencidos - Sin multas\n");
        } else {
            List<Usuarios> usuarios = Usuarios.obtenerTodosUsuarios();
            
            for (Usuarios usuario : usuarios) {
                double totalUsuario = 0;
                List<Prestamos.MultaCalculada> multasUsuario = new ArrayList<>();
                
                for (Prestamos.MultaCalculada multa : multasEnTiempoReal) {
                    if (multa.idUsuario == usuario.getIdUsuario()) {
                        multasUsuario.add(multa);
                        totalUsuario += multa.monto;
                    }
                }
                
                if (!multasUsuario.isEmpty()) {
                    areaResultados.append(" " + usuario.getNombre() + " (" + usuario.getTipoUsuario() + "):\n");
                    
                    for (Prestamos.MultaCalculada multa : multasUsuario) {
                        areaResultados.append("    $" + String.format("%.2f", multa.monto) + " - " + 
                                            multa.motivo + "\n");
                    }
                    areaResultados.append("    TOTAL: $" + String.format("%.2f", totalUsuario) + "\n\n");
                }
            }
        }
 
        areaResultados.append("\n=== HISTORIAL DE MULTAS===\n");
        List<Multa> multasGuardadas = Multa.obtenerTodasMultas();
        
        if (multasGuardadas.isEmpty()) {
            areaResultados.append("  Sin multas en historial\n");
        } else {
            int pendientes = 0;
            int pagadas = 0;
            double totalPendiente = 0;
            double totalPagado = 0;
            
            for (Multa multa : multasGuardadas) {
                if ("Pendiente".equals(multa.getEstado())) {
                    pendientes++;
                    totalPendiente += multa.getMonto();
                } else {
                    pagadas++;
                    totalPagado += multa.getMonto();
                }
            }
            
            areaResultados.append("  Multas pendientes de pago: " + pendientes + " - Total: $" + totalPendiente + "\n");
            areaResultados.append("  Multas pagadas: " + pagadas + " - Total: $" + totalPagado + "\n");
        }
    }
    
    private void pagarMulta() {
        List<Usuarios> usuarios = Usuarios.obtenerTodosUsuarios();
        if (usuarios.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay usuarios registrados");
            return;
        }
        
        String[] nombresUsuarios = usuarios.stream()
            .map(u -> u.getIdUsuario() + " - " + u.getNombre() + " (" + u.getTipoUsuario() + ")")
            .toArray(String[]::new);
        
        String usuarioSeleccionado = (String) JOptionPane.showInputDialog(this,
            "Seleccione un usuario para pagar multas:", "Pagar Multas",
            JOptionPane.QUESTION_MESSAGE, null, nombresUsuarios, nombresUsuarios[0]);
        
        if (usuarioSeleccionado != null) {
            int idUsuario = Integer.parseInt(usuarioSeleccionado.split(" - ")[0]);
            Usuarios usuario = Usuarios.obtenerUsuarioPorId(idUsuario);

            List<Multa> multasPendientes = Multa.obtenerMultasPendientesUsuario(idUsuario);
            
            if (multasPendientes.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "El usuario " + usuario.getNombre() + " no tiene multas pendientes.");
                return;
            }

            StringBuilder mensaje = new StringBuilder();
            mensaje.append("Multas pendientes de: ").append(usuario.getNombre()).append("\n\n");
            double total = 0;
            
            for (Multa multa : multasPendientes) {
                mensaje.append("Multa: $").append(multa.getMonto())
                       .append(" - ").append(multa.getMotivo())
                       .append(" (").append(multa.getFechaGeneracion()).append(")\n");
                total += multa.getMonto();
            }
            
            mensaje.append("\nTOTAL A PAGAR: $").append(total).append("\n\n");
            mensaje.append("¿Desea pagar todas las multas pendientes?");
            
            int confirmacion = JOptionPane.showConfirmDialog(this, 
                mensaje.toString(), "Confirmar Pago de Multas", 
                JOptionPane.YES_NO_OPTION);
            
            if (confirmacion == JOptionPane.YES_OPTION) {
                int multasPagadas = 0;
                for (Multa multa : multasPendientes) {
                    if (multa.pagarMulta()) {
                        multasPagadas++;
                    }
                }
                
                areaResultados.append(multasPagadas + " multas pagadas por " + 
                                    usuario.getNombre() + " - Total: $" + total + "\n");
                JOptionPane.showMessageDialog(this, 
                    "Pago realizado exitosamente.\n" +
                    "Multas pagadas: " + multasPagadas + "\n" +
                    "Total: $" + total);
            }
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BibliotecaGUI gui = new BibliotecaGUI();
            gui.setVisible(true);
        });
    }
}