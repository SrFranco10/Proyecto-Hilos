package com.mycompany.proyecto;

import javax.swing.*;
import java.util.concurrent.Semaphore;

public class Productor {

    private VentanaPrincipal ventana;
    private Thread hiloProductor;
    private volatile boolean running = false;
    private volatile boolean paused = false;
    private final Object lock = new Object();

    public Productor(VentanaPrincipal ventana) {
        this.ventana = ventana;
    }

    public void iniciar() {
        if (hiloProductor != null && hiloProductor.isAlive()) {
            synchronized (lock) {
                paused = false;
                lock.notifyAll();
            }
            ventana.log("▶️ Reanudando carga...");
            return;
        }

        running = true;
        paused = false;

        hiloProductor = new Thread(() -> {
            int contador = 1;
            try {
                while (running && ventana.mesa.size() < ventana.CAPACIDAD_MESA) {
                    ventana.semVacio.acquire();
                    ventana.mutex.acquire();

                    Producto producto = new Producto(contador);
                    ventana.mesa.add(producto.getPanel());
                    ventana.agregarProducto(producto.getPanel());

                    ventana.mutex.release();
                    ventana.semLleno.release();

                    // Animación de llenado
                    JProgressBar barra = producto.getBarra();
                    for (int i = barra.getValue(); i <= 100; i += 5) {
                        synchronized (lock) {
                            while (paused) lock.wait();
                        }
                        barra.setValue(i);
                        Thread.sleep(200);
                    }

                    ventana.log("🍹 Producto listo: Limonada " + contador);
                    contador++;
                }
                running = false;
                ventana.log("✅ Mesa llena, espera clientes...");
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        });

        hiloProductor.start();
    }

    public void pausar() {
        paused = true;
        ventana.log("⏸️ Simulación pausada.");
    }
}
