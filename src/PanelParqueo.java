import javax.swing.*;
import java.awt.*;

/**
 * Muestra los tres niveles del parqueo como matrices de colores.
 */
public class PanelParqueo extends JPanel {
    private Sistema sistema;
    private JPanel contenedor = new JPanel(new GridLayout(1, 3, 15, 0));

    public PanelParqueo(Sistema sistema) {
        this.sistema = sistema;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel leyenda = new JLabel("P = Ocupado   |   O = Libre   |   D = Director   |   E = Discapacitados   |   X = Inactivo"
                + "   (pase el mouse sobre un espacio para ver quién lo reservó)", SwingConstants.CENTER);

        add(contenedor, BorderLayout.CENTER);
        add(leyenda, BorderLayout.SOUTH);
        actualizar();
    }

    public void actualizar() {
        contenedor.removeAll();
        contenedor.add(crearNivel(sistema.getNivel(1), "Nivel S1 (4x5)"));
        contenedor.add(crearNivel(sistema.getNivel(2), "Nivel S2 (5x5)"));
        contenedor.add(crearNivel(sistema.getNivel(3), "Nivel S3 (6x5)"));
        contenedor.revalidate();
        contenedor.repaint();
    }

    // Dibuja una matriz de celdas para un nivel
    private JPanel crearNivel(Espacio[][] nivel, String titulo) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(new JLabel(titulo, SwingConstants.CENTER), BorderLayout.NORTH);

        int filas = nivel.length;
        int columnas = nivel[0].length;
        JPanel cuadricula = new JPanel(new GridLayout(filas + 1, columnas + 1, 3, 3));

        // Fila con los números de columna
        cuadricula.add(new JLabel(""));
        for (int c = 0; c < columnas; c++) {
            cuadricula.add(new JLabel("" + (c + 1), SwingConstants.CENTER));
        }

        // Una fila por cada letra
        for (int f = 0; f < filas; f++) {
            cuadricula.add(new JLabel("" + (char) ('A' + f), SwingConstants.CENTER));
            for (int c = 0; c < columnas; c++) {
                Espacio e = nivel[f][c];
                char simbolo = e.simbolo();
                JLabel celda = new JLabel("" + simbolo, SwingConstants.CENTER);
                celda.setOpaque(true);
                celda.setBackground(colorDe(simbolo));
                celda.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
                if (simbolo == 'P') {
                    celda.setToolTipText(e.getNombre() + " - " + sistema.nombreEmpleado(e.getIdEn(0, 0)));
                } else {
                    celda.setToolTipText(e.getNombre());
                }
                cuadricula.add(celda);
            }
        }
        panel.add(cuadricula, BorderLayout.CENTER);
        return panel;
    }

    private Color colorDe(char simbolo) {
        if (simbolo == 'P') {
            return new Color(240, 128, 128);    // rojo
        }
        if (simbolo == 'D') {
            return new Color(135, 180, 240);    // azul
        }
        if (simbolo == 'E') {
            return new Color(250, 200, 110);    // naranja
        }
        if (simbolo == 'X') {
            return Color.LIGHT_GRAY;
        }
        return new Color(150, 220, 150);        // verde (libre)
    }
}
