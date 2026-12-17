import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * Ventana principal: tiene una pestaña por cada parte del sistema.
 */
public class VentanaPrincipal extends JFrame implements ChangeListener {
    private Sistema sistema = new Sistema();

    private JTabbedPane pestanas = new JTabbedPane();
    private PanelParqueo panelParqueo = new PanelParqueo(sistema);
    private PanelReservas panelReservas = new PanelReservas(sistema);
    private PanelDisponibilidad panelDisponibilidad = new PanelDisponibilidad(sistema);
    private PanelEmpleados panelEmpleados = new PanelEmpleados(sistema);
    private PanelEspacios panelEspacios = new PanelEspacios(sistema);
    private PanelHistorial panelHistorial = new PanelHistorial(sistema);

    public VentanaPrincipal() {
        setTitle("Sistema de Reservas de Espacios de Trabajo");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        pestanas.addTab("Parqueos", panelParqueo);
        pestanas.addTab("Reservas", panelReservas);
        pestanas.addTab("Disponibilidad", panelDisponibilidad);
        pestanas.addTab("Empleados", panelEmpleados);
        pestanas.addTab("Espacios", panelEspacios);
        pestanas.addTab("Historial", panelHistorial);
        pestanas.addChangeListener(this);

        add(pestanas);
    }

    // Cada vez que se cambia de pestaña se actualiza su información
    public void stateChanged(ChangeEvent evento) {
        int pestana = pestanas.getSelectedIndex();
        if (pestana == 0) {
            panelParqueo.actualizar();
        } else if (pestana == 1) {
            panelReservas.actualizar();
        } else if (pestana == 2) {
            panelDisponibilidad.actualizar();
        } else if (pestana == 3) {
            panelEmpleados.actualizar();
        } else if (pestana == 4) {
            panelEspacios.actualizar();
        } else if (pestana == 5) {
            panelHistorial.actualizar();
        }
    }
}
