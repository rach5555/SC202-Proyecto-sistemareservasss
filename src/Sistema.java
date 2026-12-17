/**
 * Guarda todos los datos del programa (empleados, espacios y parqueos)
 * y tiene la lógica de las reservas.
 *
 * Los métodos que pueden fallar devuelven un texto con el error.
 * Si todo salió bien, devuelven null.
 */
public class Sistema {

    public static final String[] CATEGORIAS = {
        "Parqueo", "Sala", "Cubículo", "Auditorio", "Ping-pong",
        "Billar", "Fútbol", "Baloncesto", "Tenis"
    };

    // Arreglos (no se usan List ni Collection)
    private Empleado[] empleados = new Empleado[100];
    private int totalEmpleados = 0;

    private Espacio[] espacios = new Espacio[200];   // aquí está TODO: parqueos, salas, cubículos...
    private int totalEspacios = 0;

    // Matrices del parqueo (apuntan a los mismos objetos que están en el arreglo espacios)
    private Espacio[][] s1 = new Espacio[4][5];
    private Espacio[][] s2 = new Espacio[5][5];
    private Espacio[][] s3 = new Espacio[6][5];

    private String historial = "";
    private int totalAcciones = 0;

    public Sistema() {
        cargarDatos();
    }

    // ------------------------------------------------------------------
    // Datos pre-cargados
    // ------------------------------------------------------------------
    private void cargarDatos() {
        empleados[0] = new Empleado(1, "Ana Mora", true, false);
        empleados[1] = new Empleado(2, "Luis Rojas", false, false);
        empleados[2] = new Empleado(3, "María Solís", false, true);
        empleados[3] = new Empleado(4, "Carlos Vega", false, false);
        empleados[4] = new Empleado(5, "Sofía Castro", false, false);
        empleados[5] = new Empleado(6, "Jorge Salas", true, false);
        totalEmpleados = 6;

        crearNivel(s1, "S1");
        crearNivel(s2, "S2");
        crearNivel(s3, "S3");

        Espacio sala1 = nuevoEspacio("Sala 1", "Sala", 5);
        nuevoEspacio("Sala 2", "Sala", 10);
        Espacio sala3 = nuevoEspacio("Sala 3", "Sala", 15);
        nuevoEspacio("Sala 4", "Sala", 20);

        Espacio cubiculo1 = nuevoEspacio("Cubículo 1", "Cubículo", 1);
        nuevoEspacio("Cubículo 2", "Cubículo", 1);
        nuevoEspacio("Cubículo 3", "Cubículo", 1);

        Espacio auditorio = nuevoEspacio("Auditorio", "Auditorio", 50);

        Espacio pingpong1 = nuevoEspacio("Mesa 1", "Ping-pong", 1);
        nuevoEspacio("Mesa 2", "Ping-pong", 1);
        nuevoEspacio("Mesa 1", "Billar", 1);
        nuevoEspacio("Mesa 2", "Billar", 1);

        Espacio futbol1 = nuevoEspacio("Cancha 1", "Fútbol", 12);
        nuevoEspacio("Cancha 2", "Fútbol", 12);
        nuevoEspacio("Cancha 1", "Baloncesto", 10);
        nuevoEspacio("Cancha 1", "Tenis", 2);
        nuevoEspacio("Cancha 2", "Tenis", 2);

        // Algunas reservas de ejemplo
        s1[0][1].reservar(0, 1, 2);     // S1 A2
        s1[2][1].reservar(0, 1, 4);     // S1 C2
        s2[0][0].reservar(0, 1, 5);     // S2 A1
        s2[3][4].reservar(0, 1, 2);     // S2 D5
        s3[0][1].reservar(0, 1, 4);     // S3 A2
        s3[4][0].reservar(0, 1, 5);     // S3 E1
        sala1.reservar(0, 3, 1);
        sala3.reservar(0, 8, 2);
        cubiculo1.reservar(1, 1, 3);    // 10:00 - 11:00
        auditorio.reservar(0, 20, 6);
        pingpong1.reservar(2, 1, 5);
        futbol1.reservar(0, 6, 4);

        registrar("Sistema iniciado con datos de ejemplo");
    }

    private void crearNivel(Espacio[][] nivel, String nombreNivel) {
        int filas = nivel.length;
        int columnas = nivel[0].length;
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                String nombre = nombreNivel + " " + (char) ('A' + f) + (c + 1);
                Espacio e = nuevoEspacio(nombre, "Parqueo", 1);
                if (f == filas - 1 && c < 3) {
                    e.setTipo('E');                        // 3 campos de discapacitados por piso
                } else if ((f == 0 && c == 0) || (f == filas - 1 && c == columnas - 1)) {
                    e.setTipo('D');                        // 2 campos de directores por piso
                }
                nivel[f][c] = e;
            }
        }
    }

    // Crea un espacio y lo guarda en el arreglo. Devuelve null si el arreglo está lleno.
    private Espacio nuevoEspacio(String nombre, String categoria, int capacidad) {
        if (totalEspacios == espacios.length) {
            return null;
        }
        Espacio e = new Espacio(nombre, categoria, capacidad, turnosDe(categoria));
        espacios[totalEspacios] = e;
        totalEspacios++;
        return e;
    }

    private int turnosDe(String categoria) {
        if (categoria.equals("Cubículo")) {
            return 9;       // de 9:00 a 18:00
        }
        if (categoria.equals("Auditorio")) {
            return 2;       // 10:00 y 15:00
        }
        if (categoria.equals("Ping-pong") || categoria.equals("Billar")) {
            return 18;      // turnos de 30 minutos, de 9:00 a 18:00
        }
        return 1;
    }

    private int capacidadFija(String categoria) {
        if (categoria.equals("Auditorio")) {
            return 50;
        }
        if (categoria.equals("Fútbol")) {
            return 12;
        }
        if (categoria.equals("Baloncesto")) {
            return 10;
        }
        if (categoria.equals("Tenis")) {
            return 2;
        }
        return 1;
    }

    private boolean capacidadSalaValida(int capacidad) {
        return capacidad == 5 || capacidad == 10 || capacidad == 15 || capacidad == 20;
    }

    // ------------------------------------------------------------------
    // Parqueo
    // ------------------------------------------------------------------
    public Espacio[][] getNivel(int numero) {
        if (numero == 1) {
            return s1;
        }
        if (numero == 2) {
            return s2;
        }
        return s3;
    }

    // ------------------------------------------------------------------
    // Empleados
    // ------------------------------------------------------------------
    public int getTotalEmpleados() {
        return totalEmpleados;
    }

    public Empleado getEmpleado(int posicion) {
        return empleados[posicion];
    }

    public Empleado buscarEmpleado(int id) {
        for (int i = 0; i < totalEmpleados; i++) {
            if (empleados[i].getId() == id) {
                return empleados[i];
            }
        }
        return null;
    }

    // En las consultas se muestra el nombre, aunque se guarde el ID
    public String nombreEmpleado(int id) {
        Empleado e = buscarEmpleado(id);
        if (e == null) {
            return "Empleado eliminado";
        }
        return e.getNombre();
    }

    public String agregarEmpleado(int id, String nombre, boolean director, boolean discapacidad) {
        if (id <= 0) {
            return "El ID debe ser un número mayor que 0.";
        }
        if (nombre.trim().isEmpty()) {
            return "Escriba el nombre del empleado.";
        }
        if (buscarEmpleado(id) != null) {
            return "Ese ID ya existe.";
        }
        if (totalEmpleados == empleados.length) {
            return "Ya no hay espacio para más empleados.";
        }
        empleados[totalEmpleados] = new Empleado(id, nombre.trim(), director, discapacidad);
        totalEmpleados++;
        registrar("Empleado agregado: " + id + " - " + nombre.trim());
        return null;
    }

    public String modificarEmpleado(int id, String nombre, boolean director, boolean discapacidad) {
        Empleado emp = buscarEmpleado(id);
        if (emp == null) {
            return "No existe un empleado con ese ID.";
        }
        if (nombre.trim().isEmpty()) {
            return "Escriba el nombre del empleado.";
        }
        // No se le puede quitar el permiso si tiene un parqueo exclusivo reservado
        for (int i = 0; i < totalEspacios; i++) {
            Espacio e = espacios[i];
            if (e.getCategoria().equals("Parqueo") && e.tieneEmpleado(id)) {
                if (e.getTipo() == 'D' && !director) {
                    return "El empleado tiene un parqueo de director reservado. Libérelo primero.";
                }
                if (e.getTipo() == 'E' && !discapacidad) {
                    return "El empleado tiene un parqueo de discapacitados reservado. Libérelo primero.";
                }
            }
        }
        emp.setNombre(nombre.trim());
        emp.setDirector(director);
        emp.setDiscapacidad(discapacidad);
        registrar("Empleado modificado: " + id + " - " + nombre.trim());
        return null;
    }

    public String eliminarEmpleado(int id) {
        int posicion = -1;
        for (int i = 0; i < totalEmpleados; i++) {
            if (empleados[i].getId() == id) {
                posicion = i;
            }
        }
        if (posicion == -1) {
            return "No existe un empleado con ese ID.";
        }
        for (int i = 0; i < totalEspacios; i++) {
            if (espacios[i].tieneEmpleado(id)) {
                return "El empleado tiene reservas. Libérelas primero.";
            }
        }
        String nombre = empleados[posicion].getNombre();
        // Se corren los empleados una posición para no dejar huecos
        for (int i = posicion; i < totalEmpleados - 1; i++) {
            empleados[i] = empleados[i + 1];
        }
        empleados[totalEmpleados - 1] = null;
        totalEmpleados--;
        registrar("Empleado eliminado: " + id + " - " + nombre);
        return null;
    }

    // ------------------------------------------------------------------
    // Espacios (catálogo)
    // ------------------------------------------------------------------
    public Espacio[] getEspacios(String categoria, boolean incluirInactivos) {
        int cantidad = 0;
        for (int i = 0; i < totalEspacios; i++) {
            if (espacios[i].getCategoria().equals(categoria) && (incluirInactivos || espacios[i].isActivo())) {
                cantidad++;
            }
        }
        Espacio[] lista = new Espacio[cantidad];
        int posicion = 0;
        for (int i = 0; i < totalEspacios; i++) {
            if (espacios[i].getCategoria().equals(categoria) && (incluirInactivos || espacios[i].isActivo())) {
                lista[posicion] = espacios[i];
                posicion++;
            }
        }
        return lista;
    }

    public String catalogo(String categoria) {
        Espacio[] lista = getEspacios(categoria, true);
        if (lista.length == 0) {
            return "No hay espacios en esta categoría.";
        }
        String texto = "";
        for (int i = 0; i < lista.length; i++) {
            Espacio e = lista[i];
            texto += (i + 1) + ". " + e.getNombre() + " | capacidad " + e.getCapacidad();
            if (categoria.equals("Parqueo")) {
                texto += " | tipo " + e.getTipo();
            }
            if (e.isActivo()) {
                texto += " | Activo\n";
            } else {
                texto += " | Inactivo\n";
            }
        }
        return texto;
    }

    private boolean existeNombre(String categoria, String nombre, Espacio excepto) {
        for (int i = 0; i < totalEspacios; i++) {
            Espacio e = espacios[i];
            if (e != excepto && e.getCategoria().equals(categoria) && e.getNombre().equalsIgnoreCase(nombre)) {
                return true;
            }
        }
        return false;
    }

    public String agregarEspacio(String nombre, String categoria, int capacidad) {
        if (categoria.equals("Parqueo") || categoria.equals("Auditorio")) {
            return "En esta categoría no se pueden agregar espacios nuevos.";
        }
        if (nombre.trim().isEmpty()) {
            return "Escriba el nombre del espacio.";
        }
        if (existeNombre(categoria, nombre.trim(), null)) {
            return "Ya existe un espacio con ese nombre en esta categoría.";
        }
        if (categoria.equals("Sala")) {
            if (!capacidadSalaValida(capacidad)) {
                return "La capacidad de una sala debe ser 5, 10, 15 o 20.";
            }
        } else {
            capacidad = capacidadFija(categoria);
        }
        Espacio nuevo = nuevoEspacio(nombre.trim(), categoria, capacidad);
        if (nuevo == null) {
            return "Se alcanzó el límite de espacios.";
        }
        registrar("Espacio agregado: " + categoria + " " + nombre.trim());
        return null;
    }

    public String modificarEspacio(Espacio e, String nombre, int capacidad, char tipo) {
        if (e.tieneReservas()) {
            return "Libere las reservas de este espacio antes de modificarlo.";
        }
        if (e.getCategoria().equals("Parqueo")) {
            if (tipo != e.getTipo() && (tipo == 'E' || e.getTipo() == 'E')) {
                return "Los 3 campos de discapacitados por piso son fijos.";
            }
            e.setTipo(tipo);
            registrar("Parqueo modificado: " + e.getNombre());
            return null;
        }
        if (nombre.trim().isEmpty()) {
            return "Escriba el nombre del espacio.";
        }
        if (existeNombre(e.getCategoria(), nombre.trim(), e)) {
            return "Ya existe un espacio con ese nombre en esta categoría.";
        }
        if (e.getCategoria().equals("Sala")) {
            if (!capacidadSalaValida(capacidad)) {
                return "La capacidad de una sala debe ser 5, 10, 15 o 20.";
            }
            e.setCapacidad(capacidad);
        }
        e.setNombre(nombre.trim());
        registrar("Espacio modificado: " + e.getCategoria() + " " + e.getNombre());
        return null;
    }

    // "Eliminar" desactiva el espacio para no perder el historial
    public String eliminarEspacio(Espacio e) {
        if (!e.isActivo()) {
            return "El espacio ya está inactivo.";
        }
        if (e.tieneReservas()) {
            return "Libere las reservas de este espacio antes de eliminarlo.";
        }
        if (e.getCategoria().equals("Parqueo") && e.getTipo() == 'E') {
            return "Deben mantenerse 3 campos de discapacitados por piso.";
        }
        e.setActivo(false);
        registrar("Espacio eliminado (inactivo): " + e.getCategoria() + " " + e.getNombre());
        return null;
    }

    public String reactivarEspacio(Espacio e) {
        if (e.isActivo()) {
            return "El espacio ya está activo.";
        }
        e.setActivo(true);
        registrar("Espacio reactivado: " + e.getCategoria() + " " + e.getNombre());
        return null;
    }

    // ------------------------------------------------------------------
    // Reservas
    // ------------------------------------------------------------------
    public String reservar(Espacio e, int turno, int cantidad, int idEmpleado) {
        Empleado emp = buscarEmpleado(idEmpleado);
        if (emp == null) {
            return "El empleado no existe.";
        }
        if (!e.isActivo()) {
            return "Ese espacio está inactivo.";
        }
        if (e.getCategoria().equals("Parqueo")) {
            if (e.getTipo() == 'D' && !emp.isDirector()) {
                return "Este campo es exclusivo para directores.";
            }
            if (e.getTipo() == 'E' && !emp.isDiscapacidad()) {
                return "Este campo es exclusivo para personas con discapacidad.";
            }
        }
        if (cantidad < 1) {
            return "La cantidad debe ser al menos 1.";
        }
        if (cantidad > e.libres(turno)) {
            return "No hay suficientes espacios. Libres: " + e.libres(turno);
        }
        e.reservar(turno, cantidad, idEmpleado);
        registrar("Reserva creada: " + emp.getNombre() + " | " + e.getCategoria() + " " + e.getNombre()
                + " | " + e.horario(turno) + " | cantidad " + cantidad);
        return null;
    }

    public String liberar(Espacio e, int turno, int cantidad, int idEmpleado) {
        int tiene = e.cantidadDe(turno, idEmpleado);
        if (tiene == 0) {
            return "Ese empleado no tiene reservas en ese espacio y turno.";
        }
        if (cantidad < 1 || cantidad > tiene) {
            return "La cantidad a liberar debe estar entre 1 y " + tiene + ".";
        }
        e.liberar(turno, cantidad, idEmpleado);
        registrar("Espacios liberados: " + nombreEmpleado(idEmpleado) + " | " + e.getCategoria() + " "
                + e.getNombre() + " | " + e.horario(turno) + " | cantidad " + cantidad);
        return null;
    }

    // Cambia la cantidad total que tiene reservada un empleado
    public String modificarReserva(Espacio e, int turno, int nuevaCantidad, int idEmpleado) {
        int actual = e.cantidadDe(turno, idEmpleado);
        if (actual == 0) {
            return "Ese empleado no tiene reservas en ese espacio y turno.";
        }
        if (nuevaCantidad < 1) {
            return "La cantidad debe ser al menos 1. Para quitar la reserva use Liberar.";
        }
        if (nuevaCantidad == actual) {
            return "La reserva ya tiene esa cantidad.";
        }
        if (nuevaCantidad > actual) {
            int extra = nuevaCantidad - actual;
            if (extra > e.libres(turno)) {
                return "No hay suficientes espacios. Libres: " + e.libres(turno);
            }
            e.reservar(turno, extra, idEmpleado);
        } else {
            e.liberar(turno, actual - nuevaCantidad, idEmpleado);
        }
        registrar("Reserva modificada: " + nombreEmpleado(idEmpleado) + " | " + e.getCategoria() + " "
                + e.getNombre() + " | " + e.horario(turno) + " | de " + actual + " a " + nuevaCantidad);
        return null;
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------
    public String listarReservas() {
        String texto = "";
        int numero = 0;
        for (int i = 0; i < totalEspacios; i++) {
            Espacio e = espacios[i];
            for (int t = 0; t < e.getTurnos(); t++) {
                for (int p = 0; p < e.getCapacidad(); p++) {
                    int id = e.getIdEn(t, p);
                    // Cada empleado se muestra una sola vez por turno
                    if (id != 0 && !aparecioAntes(e, t, p, id)) {
                        numero++;
                        texto += numero + ". " + nombreEmpleado(id) + " | " + e.getCategoria() + " "
                                + e.getNombre() + " | " + e.horario(t) + " | Cantidad: "
                                + e.cantidadDe(t, id) + "\n";
                    }
                }
            }
        }
        if (numero == 0) {
            return "No hay reservas activas.";
        }
        return texto;
    }

    private boolean aparecioAntes(Espacio e, int turno, int puesto, int id) {
        for (int q = 0; q < puesto; q++) {
            if (e.getIdEn(turno, q) == id) {
                return true;
            }
        }
        return false;
    }

    // Muestra P (ocupado) y O (libre) por cada puesto de cada turno
    public String disponibilidad() {
        int libres = 0;
        int total = 0;
        for (int i = 0; i < totalEspacios; i++) {
            Espacio e = espacios[i];
            if (e.getCategoria().equals("Parqueo") && e.isActivo()) {
                total++;
                if (e.ocupados(0) == 0) {
                    libres++;
                }
            }
        }
        String texto = "PARQUEOS: " + libres + " libres de " + total + " (ver pestaña Parqueos)\n\n";
        texto += "P = ocupado, O = libre\n\n";
        for (int i = 0; i < totalEspacios; i++) {
            Espacio e = espacios[i];
            if (!e.isActivo() || e.getCategoria().equals("Parqueo")) {
                continue;
            }
            texto += e.getCategoria() + " - " + e.getNombre() + " (capacidad " + e.getCapacidad() + ")\n";
            for (int t = 0; t < e.getTurnos(); t++) {
                texto += "   " + e.horario(t) + "   ";
                for (int p = 0; p < e.getCapacidad(); p++) {
                    if (e.getIdEn(t, p) == 0) {
                        texto += "O ";
                    } else {
                        texto += "P ";
                    }
                }
                texto += " (" + e.libres(t) + " libres)\n";
            }
            texto += "\n";
        }
        return texto;
    }

    // ------------------------------------------------------------------
    // Historial
    // ------------------------------------------------------------------
    private void registrar(String accion) {
        totalAcciones++;
        historial += totalAcciones + ". " + accion + "\n";
    }

    public String getHistorial() {
        return historial;
    }
}
