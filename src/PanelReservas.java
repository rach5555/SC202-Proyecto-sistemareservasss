import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Pestaña para reservar, modificar y liberar espacios.
 * A la derecha se muestran todas las reservas activas.
 */
public class PanelReservas extends JPanel implements ActionListener {
    private Sistema sistema;

    private JComboBox<String> cmbCategoria = new JComboBox<String>(Sistema.CATEGORIAS);
    private JComboBox<Espacio> cmbEspacio = new JComboBox<Espacio>();
    private JComboBox<String> cmbTurno = new JComboBox<String>();
    private JComboBox<Empleado> cmbEmpleado = new JComboBox<Empleado>();
    private JTextField txtCantidad = new JTextField("1");
    private JLabel lblInfo = new JLabel(" ");

    private JButton btnReservar = new JButton("Reservar");
    private JButton btnModificar = new JButton("Cambiar cantidad");
    private JButton btnLiberar = new JButton("Liberar");

    private JTextArea txtReservas = new JTextArea();

    // Evita que los listeners se ejecuten mientras se llenan las listas
    private boolean cargando = false;

    public PanelReservas(Sistema sistema) {
        this.sistema = sistema;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formulario = new JPanel(new GridLayout(0, 2, 5, 8));
        formulario.add(new JLabel("Categoría:"));
        formulario.add(cmbCategoria);
        formulario.add(new JLabel("Espacio:"));
        formulario.add(cmbEspacio);
        formulario.add(new JLabel("Turno / horario:"));
        formulario.add(cmbTurno);
        formulario.add(new JLabel("Empleado:"));
        formulario.add(cmbEmpleado);
        formulario.add(new JLabel("Cantidad de espacios:"));
        formulario.add(txtCantidad);
        formulario.add(new JLabel("Disponibilidad:"));
        formulario.add(lblInfo);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(btnReservar);
        botones.add(btnModificar);
        botones.add(btnLiberar);

        JLabel ayuda = new JLabel("<html>Reservar: cantidad que desea reservar.<br>"
                + "Cambiar cantidad: nueva cantidad total del empleado.<br>"
                + "Liberar: cantidad que desea liberar.</html>");

        JPanel izquierda = new JPanel(new BorderLayout(0, 10));
        izquierda.setBorder(BorderFactory.createTitledBorder("Reservar o liberar"));
        izquierda.add(formulario, BorderLayout.NORTH);
        JPanel centro = new JPanel(new BorderLayout());
        centro.add(botones, BorderLayout.NORTH);
        centro.add(ayuda, BorderLayout.CENTER);
        izquierda.add(centro, BorderLayout.CENTER);
        izquierda.setPreferredSize(new Dimension(430, 300));

        txtReservas.setEditable(false);
        txtReservas.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(txtReservas);
        scroll.setBorder(BorderFactory.createTitledBorder("Reservas activas"));

        add(izquierda, BorderLayout.WEST);
        add(scroll, BorderLayout.CENTER);

        cmbCategoria.addActionListener(this);
        cmbEspacio.addActionListener(this);
        cmbTurno.addActionListener(this);
        btnReservar.addActionListener(this);
        btnModificar.addActionListener(this);
        btnLiberar.addActionListener(this);

        actualizar();
    }

    // Vuelve a cargar las listas (se llama al entrar a la pestaña)
    public void actualizar() {
        int indEmpleado = cmbEmpleado.getSelectedIndex();
        int indEspacio = cmbEspacio.getSelectedIndex();
        int indTurno = cmbTurno.getSelectedIndex();

        llenarEmpleados();
        llenarEspacios();

        if (indEmpleado >= 0 && indEmpleado < cmbEmpleado.getItemCount()) {
            cmbEmpleado.setSelectedIndex(indEmpleado);
        }
        if (indEspacio >= 0 && indEspacio < cmbEspacio.getItemCount()) {
            cmbEspacio.setSelectedIndex(indEspacio);
        }
        if (indTurno >= 0 && indTurno < cmbTurno.getItemCount()) {
            cmbTurno.setSelectedIndex(indTurno);
        }
        mostrarInfo();
        txtReservas.setText(sistema.listarReservas());
        txtReservas.setCaretPosition(0);
    }

    private void llenarEmpleados() {
        cargando = true;
        cmbEmpleado.removeAllItems();
        for (int i = 0; i < sistema.getTotalEmpleados(); i++) {
            cmbEmpleado.addItem(sistema.getEmpleado(i));
        }
        cargando = false;
    }

    private void llenarEspacios() {
        cargando = true;
        cmbEspacio.removeAllItems();
        String categoria = (String) cmbCategoria.getSelectedItem();
        Espacio[] lista = sistema.getEspacios(categoria, false);
        for (int i = 0; i < lista.length; i++) {
            cmbEspacio.addItem(lista[i]);
        }
        cargando = false;
        llenarTurnos();
    }

    private void llenarTurnos() {
        cargando = true;
        cmbTurno.removeAllItems();
        Espacio e = (Espacio) cmbEspacio.getSelectedItem();
        if (e != null) {
            for (int t = 0; t < e.getTurnos(); t++) {
                cmbTurno.addItem(e.horario(t));
            }
        }
        cargando = false;
        mostrarInfo();
    }

    private void mostrarInfo() {
        Espacio e = (Espacio) cmbEspacio.getSelectedItem();
        int turno = cmbTurno.getSelectedIndex();
        if (e == null || turno < 0) {
            lblInfo.setText("No hay espacios activos");
        } else {
            lblInfo.setText(e.libres(turno) + " libres de " + e.getCapacidad());
        }
    }

    public void actionPerformed(ActionEvent evento) {
        if (cargando) {
            return;
        }
        Object origen = evento.getSource();
        if (origen == cmbCategoria) {
            llenarEspacios();
        } else if (origen == cmbEspacio) {
            llenarTurnos();
        } else if (origen == cmbTurno) {
            mostrarInfo();
        } else if (origen == btnReservar) {
            reservar();
        } else if (origen == btnModificar) {
            modificar();
        } else if (origen == btnLiberar) {
            liberar();
        }
    }

    private boolean hayDatos() {
        if (cmbEspacio.getSelectedItem() == null || cmbTurno.getSelectedIndex() < 0
                || cmbEmpleado.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Seleccione categoría, espacio, turno y empleado.",
                    "Faltan datos", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    // Si el espacio es de 1 solo puesto, la cantidad siempre es 1
    private int leerCantidad(Espacio e) {
        if (e.getCapacidad() == 1) {
            return 1;
        }
        try {
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            if (cantidad >= 1) {
                return cantidad;
            }
        } catch (NumberFormatException ex) {
            // se muestra el mensaje de abajo
        }
        JOptionPane.showMessageDialog(this, "Escriba un número entero mayor que 0 en la cantidad.",
                "Cantidad inválida", JOptionPane.WARNING_MESSAGE);
        return -1;
    }

    private void reservar() {
        if (!hayDatos()) {
            return;
        }
        Espacio e = (Espacio) cmbEspacio.getSelectedItem();
        Empleado emp = (Empleado) cmbEmpleado.getSelectedItem();
        int cantidad = leerCantidad(e);
        if (cantidad < 0) {
            return;
        }
        String error = sistema.reservar(e, cmbTurno.getSelectedIndex(), cantidad, emp.getId());
        terminar(error, "Reserva guardada.");
    }

    private void modificar() {
        if (!hayDatos()) {
            return;
        }
        Espacio e = (Espacio) cmbEspacio.getSelectedItem();
        Empleado emp = (Empleado) cmbEmpleado.getSelectedItem();
        int cantidad = leerCantidad(e);
        if (cantidad < 0) {
            return;
        }
        String error = sistema.modificarReserva(e, cmbTurno.getSelectedIndex(), cantidad, emp.getId());
        terminar(error, "Reserva modificada.");
    }

    private void liberar() {
        if (!hayDatos()) {
            return;
        }
        Espacio e = (Espacio) cmbEspacio.getSelectedItem();
        Empleado emp = (Empleado) cmbEmpleado.getSelectedItem();
        int cantidad = leerCantidad(e);
        if (cantidad < 0) {
            return;
        }
        String error = sistema.liberar(e, cmbTurno.getSelectedIndex(), cantidad, emp.getId());
        terminar(error, "Espacios liberados.");
    }

    // Muestra el resultado y refresca la información en pantalla
    private void terminar(String error, String exito) {
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "No se pudo completar", JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, exito);
        }
        mostrarInfo();
        txtReservas.setText(sistema.listarReservas());
        txtReservas.setCaretPosition(0);
    }
}
