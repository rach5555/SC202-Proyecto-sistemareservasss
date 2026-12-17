import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Catálogo de espacios (parqueos, salas, cubículos, auditorio y recreación):
 * agregar, consultar, modificar y eliminar.
 */
public class PanelEspacios extends JPanel implements ActionListener {
    private Sistema sistema;

    private JComboBox<String> cmbCategoria = new JComboBox<String>(Sistema.CATEGORIAS);
    private JComboBox<Espacio> cmbEspacio = new JComboBox<Espacio>();
    private JTextField txtNombre = new JTextField();
    private JTextField txtCapacidad = new JTextField();
    private JComboBox<String> cmbTipo = new JComboBox<String>(new String[] {"Ordinario", "Director", "Discapacitados"});

    private JButton btnAgregar = new JButton("Agregar");
    private JButton btnModificar = new JButton("Modificar");
    private JButton btnEliminar = new JButton("Eliminar");
    private JButton btnReactivar = new JButton("Reactivar");

    private JTextArea txtLista = new JTextArea();
    private boolean cargando = false;

    public PanelEspacios(Sistema sistema) {
        this.sistema = sistema;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formulario = new JPanel(new GridLayout(0, 2, 5, 8));
        formulario.add(new JLabel("Categoría:"));
        formulario.add(cmbCategoria);
        formulario.add(new JLabel("Espacio:"));
        formulario.add(cmbEspacio);
        formulario.add(new JLabel("Nombre:"));
        formulario.add(txtNombre);
        formulario.add(new JLabel("Capacidad (solo salas):"));
        formulario.add(txtCapacidad);
        formulario.add(new JLabel("Tipo (solo parqueos):"));
        formulario.add(cmbTipo);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(btnAgregar);
        botones.add(btnModificar);
        botones.add(btnEliminar);
        botones.add(btnReactivar);

        JLabel ayuda = new JLabel("<html>Agregar usa el nombre y la capacidad escritos.<br>"
                + "Modificar y Eliminar usan el espacio seleccionado.<br>"
                + "Eliminar deja el espacio inactivo; con Reactivar vuelve a estar disponible.<br>"
                + "Las salas pueden tener capacidad de 5, 10, 15 o 20.</html>");

        JPanel izquierda = new JPanel(new BorderLayout(0, 10));
        izquierda.setBorder(BorderFactory.createTitledBorder("Datos del espacio"));
        izquierda.add(formulario, BorderLayout.NORTH);
        JPanel centro = new JPanel(new BorderLayout());
        centro.add(botones, BorderLayout.NORTH);
        centro.add(ayuda, BorderLayout.CENTER);
        izquierda.add(centro, BorderLayout.CENTER);
        izquierda.setPreferredSize(new Dimension(430, 360));

        txtLista.setEditable(false);
        txtLista.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(txtLista);
        scroll.setBorder(BorderFactory.createTitledBorder("Espacios de la categoría"));

        add(izquierda, BorderLayout.WEST);
        add(scroll, BorderLayout.CENTER);

        cmbCategoria.addActionListener(this);
        cmbEspacio.addActionListener(this);
        btnAgregar.addActionListener(this);
        btnModificar.addActionListener(this);
        btnEliminar.addActionListener(this);
        btnReactivar.addActionListener(this);

        actualizar();
    }

    public void actualizar() {
        llenarEspacios(cmbEspacio.getSelectedIndex());
    }

    // Llena la lista de espacios y deja seleccionado el de la posición indicada
    private void llenarEspacios(int seleccionar) {
        cargando = true;
        cmbEspacio.removeAllItems();
        String categoria = (String) cmbCategoria.getSelectedItem();
        Espacio[] lista = sistema.getEspacios(categoria, true);
        for (int i = 0; i < lista.length; i++) {
            cmbEspacio.addItem(lista[i]);
        }
        if (seleccionar >= 0 && seleccionar < lista.length) {
            cmbEspacio.setSelectedIndex(seleccionar);
        }
        cargando = false;

        ajustarCampos();
        cargarCampos();
        txtLista.setText(sistema.catalogo(categoria));
        txtLista.setCaretPosition(0);
    }

    // Activa solo los campos que sirven para la categoría elegida
    private void ajustarCampos() {
        String categoria = (String) cmbCategoria.getSelectedItem();
        txtNombre.setEnabled(!categoria.equals("Parqueo"));
        txtCapacidad.setEnabled(categoria.equals("Sala"));
        cmbTipo.setEnabled(categoria.equals("Parqueo"));
        btnAgregar.setEnabled(!categoria.equals("Parqueo") && !categoria.equals("Auditorio"));
    }

    // Muestra los datos del espacio seleccionado
    private void cargarCampos() {
        Espacio e = (Espacio) cmbEspacio.getSelectedItem();
        if (e == null) {
            txtNombre.setText("");
            txtCapacidad.setText("");
            return;
        }
        txtNombre.setText(e.getNombre());
        txtCapacidad.setText("" + e.getCapacidad());
        if (e.getTipo() == 'D') {
            cmbTipo.setSelectedIndex(1);
        } else if (e.getTipo() == 'E') {
            cmbTipo.setSelectedIndex(2);
        } else {
            cmbTipo.setSelectedIndex(0);
        }
    }

    public void actionPerformed(ActionEvent evento) {
        if (cargando) {
            return;
        }
        Object origen = evento.getSource();
        if (origen == cmbCategoria) {
            llenarEspacios(0);
        } else if (origen == cmbEspacio) {
            cargarCampos();
        } else if (origen == btnAgregar) {
            agregar();
        } else if (origen == btnModificar) {
            modificar();
        } else if (origen == btnEliminar) {
            eliminar();
        } else if (origen == btnReactivar) {
            reactivar();
        }
    }

    private int leerCapacidad() {
        try {
            return Integer.parseInt(txtCapacidad.getText().trim());
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private void agregar() {
        String categoria = (String) cmbCategoria.getSelectedItem();
        String error = sistema.agregarEspacio(txtNombre.getText(), categoria, leerCapacidad());
        if (error != null) {
            mostrarError(error);
        } else {
            JOptionPane.showMessageDialog(this, "Espacio agregado.");
            // se selecciona el último, que es el nuevo
            llenarEspacios(sistema.getEspacios(categoria, true).length - 1);
        }
    }

    private void modificar() {
        Espacio e = (Espacio) cmbEspacio.getSelectedItem();
        if (e == null) {
            mostrarError("Seleccione un espacio.");
            return;
        }
        char[] tipos = {'O', 'D', 'E'};
        char tipo = tipos[cmbTipo.getSelectedIndex()];
        int capacidad = e.getCapacidad();
        if (e.getCategoria().equals("Sala")) {
            capacidad = leerCapacidad();
        }
        String error = sistema.modificarEspacio(e, txtNombre.getText(), capacidad, tipo);
        if (error != null) {
            mostrarError(error);
        } else {
            JOptionPane.showMessageDialog(this, "Espacio modificado.");
            llenarEspacios(cmbEspacio.getSelectedIndex());
        }
    }

    private void eliminar() {
        Espacio e = (Espacio) cmbEspacio.getSelectedItem();
        if (e == null) {
            mostrarError("Seleccione un espacio.");
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this, "¿Desea eliminar " + e.getNombre() + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        String error = sistema.eliminarEspacio(e);
        if (error != null) {
            mostrarError(error);
        } else {
            JOptionPane.showMessageDialog(this, "Espacio eliminado (quedó inactivo).");
            llenarEspacios(cmbEspacio.getSelectedIndex());
        }
    }

    private void reactivar() {
        Espacio e = (Espacio) cmbEspacio.getSelectedItem();
        if (e == null) {
            mostrarError("Seleccione un espacio.");
            return;
        }
        String error = sistema.reactivarEspacio(e);
        if (error != null) {
            mostrarError(error);
        } else {
            JOptionPane.showMessageDialog(this, "Espacio reactivado.");
            llenarEspacios(cmbEspacio.getSelectedIndex());
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "No se pudo completar", JOptionPane.WARNING_MESSAGE);
    }
}
