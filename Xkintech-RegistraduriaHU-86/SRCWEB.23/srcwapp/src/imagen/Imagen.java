package imagen;

import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

public class Imagen extends javax.swing.JPanel {

    private String ruta;

    public String getRuta() {
        return ruta;
    }

    public void setRuta(String ruta) {
        this.ruta = ruta;
    }

    public Imagen() {
        super();
    }

    public Imagen(int width, int height, String ruta) {

        this.setSize(width, height);
        this.setRuta(ruta);
    }

    @Override
    public void paint(Graphics grafico) {

        if (this.getRuta().endsWith(".png") || this.getRuta().endsWith(".jpg")) {
            Dimension height = getSize();
            ImageIcon Img = new ImageIcon(getClass().getResource(this.getRuta()));
            grafico.drawImage(Img.getImage(), 0, 0, height.width, height.height, null);
            setOpaque(false);
            super.paintComponent(grafico);

        } else if (this.getRuta().endsWith(".bmp")
                || this.getRuta().endsWith(".jpeg")) {

        }

    }

    public void cargarImagenPanel(JPanel panel, Imagen imagen) {
        panel.removeAll();
        panel.add(imagen);
        panel.repaint();
    }

}
