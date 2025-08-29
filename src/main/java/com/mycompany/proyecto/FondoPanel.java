package com.mycompany.proyecto;

import javax.swing.*;
import java.awt.*;

public class FondoPanel extends JPanel {

    private Image fondo;

    public FondoPanel(String ruta) {
        try {
            fondo = new ImageIcon(getClass().getResource(ruta)).getImage();
        } catch (Exception e) {
            System.out.println("❌ No se pudo cargar la imagen: " + ruta);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.decode("#003049"));
        g.fillRect(0, 0, getWidth(), getHeight());

        if (fondo != null) {
            int panelWidth = getWidth();
            int panelHeight = getHeight();
            int imgWidth = fondo.getWidth(this);
            int imgHeight = fondo.getHeight(this);

            double ratioImg = (double) imgWidth / imgHeight;
            double ratioPanel = (double) panelWidth / panelHeight;

            int drawWidth, drawHeight;
            if (ratioPanel > ratioImg) {
                drawHeight = panelHeight;
                drawWidth = (int) (drawHeight * ratioImg);
            } else {
                drawWidth = panelWidth;
                drawHeight = (int) (drawWidth / ratioImg);
            }

            int x = (panelWidth - drawWidth) / 2;
            int y = (panelHeight - drawHeight) / 2;

            g.drawImage(fondo, x, y, drawWidth, drawHeight, this);
        }
    }
}
