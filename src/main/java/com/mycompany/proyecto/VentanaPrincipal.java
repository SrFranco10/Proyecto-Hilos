package com.mycompany.proyecto;

import javax.swing.*;
import java.awt.*;
import java.util.Queue;
import java.util.LinkedList;
import java.util.concurrent.Semaphore;

public class VentanaPrincipal extends JFrame {

    private FondoPanel panelMesa;
    private JButton btnPlay, btnStop, btnCliente;
    private JTextArea areaMensajes;
    private JLabel lblContador;
    private int contador =1;

    final int CAPACIDAD_MESA = 5;
    Queue<JPanel> mesa = new LinkedList<>();

    Semaphore semLleno = new Semaphore(0);
    Semaphore semVacio = new Semaphore(CAPACIDAD_MESA);
    Semaphore mutex = new Semaphore(1);

    private Productor productor;

    public VentanaPrincipal() {
        setTitle("Puesto de Limonada");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Panel mesa
        panelMesa = new FondoPanel("/img/mesa.jpg");
        panelMesa.setPreferredSize(new Dimension(1000, 350));
        panelMesa.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.decode("#003049"), 3),
                "Mesa de Limonadas (máx 3)",
                0, 0, new Font("Arial", Font.BOLD, 16),
                Color.WHITE
        ));
        panelMesa.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 150));

        // Área de mensajes
        areaMensajes = new JTextArea(8, 40);
        areaMensajes.setEditable(false);
        JScrollPane scroll = new JScrollPane(areaMensajes);

        // Contador
        lblContador = new JLabel("Limonadas en mesa: 0 / " + CAPACIDAD_MESA);
        lblContador.setFont(new Font("Arial", Font.BOLD, 18));
        lblContador.setOpaque(true);
        lblContador.setBackground(Color.decode("#003049"));
        lblContador.setForeground(Color.WHITE);
        lblContador.setHorizontalAlignment(SwingConstants.CENTER);
        lblContador.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));

        // Botones
        JPanel panelBotones = new JPanel();
        panelBotones.setBackground(Color.decode("#9a031e"));
        
        btnPlay = new JButton("Play");
        btnStop = new JButton("Stop");
        btnCliente = new JButton("Cliente llega");

        Color fondoBoton = Color.decode("#fcbf49");
        Color letraBoton = Color.decode("#2b2d42");
        JButton[] botones = {btnPlay, btnStop, btnCliente};
        for (JButton boton : botones) {
            boton.setBackground(fondoBoton);
            boton.setForeground(letraBoton);
            boton.setFont(new Font("Arial", Font.BOLD, 14));
            boton.setFocusPainted(false);
        }

        panelBotones.add(btnPlay);
        panelBotones.add(btnStop);
        panelBotones.add(btnCliente);

        // Panel inferior
        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.add(lblContador, BorderLayout.NORTH);
        panelInferior.add(scroll, BorderLayout.CENTER);
        panelInferior.add(panelBotones, BorderLayout.SOUTH);

        add(panelMesa, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);

        // Inicializar Productor
        productor = new Productor(this);
        if(mesa.size() <5){
            productor.iniciar();
        }
      
        // Eventos
        btnPlay.addActionListener(e -> productor.iniciar());
        btnStop.addActionListener(e -> productor.pausar());
        btnCliente.addActionListener(e -> retirarVaso());
    }

    public void log(String mensaje) {
        SwingUtilities.invokeLater(() -> areaMensajes.append(mensaje + "\n"));
    }

    public void actualizarContador() {
        SwingUtilities.invokeLater(() -> lblContador.setText("Limonadas en mesa: " + mesa.size() + " / " + CAPACIDAD_MESA));
    }

    public void agregarProducto(JPanel producto) {
        SwingUtilities.invokeLater(() -> {
            panelMesa.add(producto);
            panelMesa.revalidate();
            panelMesa.repaint();
            actualizarContador();
        });
    }

    private void retirarVaso() {
        if (mesa.isEmpty()) {
            log("❌ No hay limonadas en la mesa.");
            return;
        }

        new Thread(() -> {
            try {
                mutex.acquire();

                JPanel productoPanel = mesa.peek();
                if (productoPanel != null) {

                    JProgressBar barra = (JProgressBar) productoPanel.getComponent(1);

                    if (barra.getValue() == 100) {

                        mesa.poll();
                        SwingUtilities.invokeLater(() -> {
                            panelMesa.remove(productoPanel);
                            panelMesa.revalidate();
                            panelMesa.repaint();
                            actualizarContador();
                        });
                        log("👤 Cliente tomó una limonada" );
                        if (mesa.size() == 4) {
                            productor.iniciar();
                        }
                        semVacio.release(); // libera espacio en la mesa
                        
                    } else {
                        // El vaso todavía se está llenando
                        log("⚠️ El vaso aún se está llenando, espera a que termine.");
                    }
                }

                mutex.release();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

}
