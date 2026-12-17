import javax.swing.*;
import java.awt.*;

/**
 * Muestra la disponibilidad de salas, cubículos, auditorio y espacios recreativos.
 */
public class PanelDisponibilidad extends JPanel {
    private Sistema sistema;
    private JTextArea texto = new JTextArea();

    public PanelDisponibilidad(Sistema sistema) {
        this.sistema = sistema;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        texto.setEditable(false);
        texto.setFont(new Font("Monospaced", Font.PLAIN, 12));
        texto.setLineWrap(true);
        JScrollPane scroll = new JScrollPane(texto);
        scroll.setBorder(BorderFactory.createTitledBorder("Disponibilidad de espacios"));
        add(scroll, BorderLayout.CENTER);
        actualizar();
    }

    public void actualizar() {
        texto.setText(sistema.disponibilidad());
        texto.setCaretPosition(0);
    }
}
