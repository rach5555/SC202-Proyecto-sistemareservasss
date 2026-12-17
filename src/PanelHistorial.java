import javax.swing.*;
import java.awt.*;

/**
 * Muestra el historial de las acciones realizadas.
 */
public class PanelHistorial extends JPanel {
    private Sistema sistema;
    private JTextArea texto = new JTextArea();

    public PanelHistorial(Sistema sistema) {
        this.sistema = sistema;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        texto.setEditable(false);
        texto.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(texto);
        scroll.setBorder(BorderFactory.createTitledBorder("Historial de acciones"));
        add(scroll, BorderLayout.CENTER);
        actualizar();
    }

    public void actualizar() {
        texto.setText(sistema.getHistorial());
    }
}
