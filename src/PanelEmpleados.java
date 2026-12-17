import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Catálogo de empleados: agregar, consultar, modificar y eliminar.
 */
public class PanelEmpleados extends JPanel implements ActionListener {
    private Sistema sistema;

    private JTextField txtId = new JTextField();
    private JTextField txtNombre = new JTextField();
    private JCheckBox chkDirector = new JCheckBox("Es director");
    private JCheckBox chkDiscapacidad = new JCheckBox("Tiene discapacidad");

    private JButton btnAgregar = new JButton("Agregar");
    private JButton btnConsultar = new JButton("Consultar ID");
    private JButton btnModificar = new JButton("Modificar");
    private JButton btnEliminar = new JButton("Eliminar");

    private JTextArea txtLista = new JTextArea();

    public PanelEmpleados(Sistema sistema) {
        this.sistema = sistema;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formulario = new JPanel(new GridLayout(0, 2, 5, 8));
        formulario.add(new JLabel("ID:"));
        formulario.add(txtId);
        formulario.add(new JLabel("Nombre:"));
        formulario.add(txtNombre);
        formulario.add(chkDirector);
        formulario.add(chkDiscapacidad);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(btnAgregar);
        botones.add(btnConsultar);
        botones.add(btnModificar);
        botones.add(btnEliminar);

        JLabel ayuda = new JLabel("<html>Para consultar, modificar o eliminar escriba el ID del empleado.</html>");

        JPanel izquierda = new JPanel(new BorderLayout(0, 10));
        izquierda.setBorder(BorderFactory.createTitledBorder("Datos del empleado"));
        izquierda.add(formulario, BorderLayout.NORTH);
        JPanel centro = new JPanel(new BorderLayout());
        centro.add(botones, BorderLayout.NORTH);
        centro.add(ayuda, BorderLayout.CENTER);
        izquierda.add(centro, BorderLayout.CENTER);
        izquierda.setPreferredSize(new Dimension(430, 300));

        txtLista.setEditable(false);
        txtLista.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(txtLista);
        scroll.setBorder(BorderFactory.createTitledBorder("Empleados registrados"));

        add(izquierda, BorderLayout.WEST);
        add(scroll, BorderLayout.CENTER);

        btnAgregar.addActionListener(this);
        btnConsultar.addActionListener(this);
        btnModificar.addActionListener(this);
        btnEliminar.addActionListener(this);

        actualizar();
    }

    public void actualizar() {
        String texto = "";
        for (int i = 0; i < sistema.getTotalEmpleados(); i++) {
            Empleado e = sistema.getEmpleado(i);
            texto += e.getId() + " - " + e.getNombre();
            texto += " | Director: " + (e.isDirector() ? "Sí" : "No");
            texto += " | Discapacidad: " + (e.isDiscapacidad() ? "Sí" : "No") + "\n";
        }
        txtLista.setText(texto);
        txtLista.setCaretPosition(0);
    }

    public void actionPerformed(ActionEvent evento) {
        Object origen = evento.getSource();
        int id = leerId();
        if (id < 0) {
            return;
        }

        if (origen == btnConsultar) {
            Empleado e = sistema.buscarEmpleado(id);
            if (e == null) {
                JOptionPane.showMessageDialog(this, "No existe un empleado con ese ID.",
                        "No encontrado", JOptionPane.WARNING_MESSAGE);
            } else {
                txtNombre.setText(e.getNombre());
                chkDirector.setSelected(e.isDirector());
                chkDiscapacidad.setSelected(e.isDiscapacidad());
            }
            return;
        }

        String error = null;
        String exito = "";
        if (origen == btnAgregar) {
            error = sistema.agregarEmpleado(id, txtNombre.getText(), chkDirector.isSelected(), chkDiscapacidad.isSelected());
            exito = "Empleado agregado.";
        } else if (origen == btnModificar) {
            error = sistema.modificarEmpleado(id, txtNombre.getText(), chkDirector.isSelected(), chkDiscapacidad.isSelected());
            exito = "Empleado modificado.";
        } else if (origen == btnEliminar) {
            int respuesta = JOptionPane.showConfirmDialog(this, "¿Desea eliminar al empleado con ID " + id + "?",
                    "Confirmar", JOptionPane.YES_NO_OPTION);
            if (respuesta != JOptionPane.YES_OPTION) {
                return;
            }
            error = sistema.eliminarEmpleado(id);
            exito = "Empleado eliminado.";
        }

        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "No se pudo completar", JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, exito);
            actualizar();
        }
    }

    // Lee el ID escrito. Devuelve -1 si no es válido.
    private int leerId() {
        try {
            int id = Integer.parseInt(txtId.getText().trim());
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException ex) {
            // se muestra el mensaje de abajo
        }
        JOptionPane.showMessageDialog(this, "El ID debe ser un número entero mayor que 0.",
                "ID inválido", JOptionPane.WARNING_MESSAGE);
        return -1;
    }
}
