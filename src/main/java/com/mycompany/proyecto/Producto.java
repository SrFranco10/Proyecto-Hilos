package com.mycompany.proyecto;

import javax.swing.*;
import java.awt.*;

public class Producto {

    private JPanel panel;
    private JProgressBar barra;

    public Producto(int numero) {
        panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(80, 100));
        panel.setBackground(new Color(255, 255, 255, 200));
        panel.setBorder(BorderFactory.createLineBorder(Color.ORANGE, 2));

        ImageIcon vasoIcon = new ImageIcon(getClass().getResource("/img/vasito.png"));
        JLabel etiqueta = new JLabel(vasoIcon);
        etiqueta.setHorizontalAlignment(SwingConstants.CENTER);

        barra = new JProgressBar(0, 100);
        barra.setStringPainted(true);
        barra.setValue(0);

        panel.add(etiqueta, BorderLayout.CENTER);
        panel.add(barra, BorderLayout.SOUTH);
    }

    public JPanel getPanel() {
        return panel;
    }

    public JProgressBar getBarra() {
        return barra;
    }
}
