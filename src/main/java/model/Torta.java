package model;

import java.time.LocalDate;

public class Torta extends Pedido implements Personalizable {
    private int porciones;
    private String sabor;
    private String dedicatoria;

    public Torta(String codigo, String fechaEntregaStr, Cliente cliente, int porciones, String sabor, String dedicatoria) {
        super(codigo, fechaEntregaStr, cliente);
        setPorciones(porciones);
        setSabor(sabor);
        establecerDedicatoria(dedicatoria);
    }

    // Constructor para reconstrucción desde Base de Datos
    public Torta(String codigo, LocalDate fechaEntrega, String estado, Cliente cliente, int porciones, String sabor, String dedicatoria) {
        super(codigo, fechaEntrega, estado, cliente);
        setPorciones(porciones);
        setSabor(sabor);
        establecerDedicatoria(dedicatoria);
    }

    public int getPorciones() {
        return porciones;
    }

    public void setPorciones(int porciones) {
        if (porciones < 8 || porciones > 60) {
            throw new IllegalArgumentException("Las porciones de la torta deben estar entre 8 y 60.");
        }
        this.porciones = porciones;
    }

    public String getSabor() {
        return sabor;
    }

    public void setSabor(String sabor) {
        if (sabor == null) {
            throw new IllegalArgumentException("El sabor de la torta es obligatorio.");
        }
        String s = sabor.trim();
        if (s.equalsIgnoreCase("Chocolate")) {
            this.sabor = "Chocolate";
        } else if (s.equalsIgnoreCase("Vainilla")) {
            this.sabor = "Vainilla";
        } else if (s.equalsIgnoreCase("Frambuesa")) {
            this.sabor = "Frambuesa";
        } else if (s.equalsIgnoreCase("Lúcuma") || s.equalsIgnoreCase("Lucuma")) {
            this.sabor = "Lúcuma";
        } else {
            throw new IllegalArgumentException("Sabor inválido. Opciones permitidas: Chocolate, Vainilla, Frambuesa o Lúcuma.");
        }
    }

    @Override
    public int calcularPrecio() {
        int total = porciones * 1500;
        if ("Lúcuma".equalsIgnoreCase(sabor)) {
            total += 5000;
        }
        return total;
    }

    @Override
    public void establecerDedicatoria(String dedicatoria) {
        if (dedicatoria == null || dedicatoria.isBlank()) {
            this.dedicatoria = "";
            return;
        }
        String texto = dedicatoria.trim();
        if (texto.length() > 40) {
            throw new IllegalArgumentException("La dedicatoria no puede superar los 40 caracteres.");
        }
        this.dedicatoria = texto;
    }

    @Override
    public String obtenerDedicatoria() {
        return dedicatoria;
    }

    @Override
    public String describirPersonalizacion() {
        if (dedicatoria == null || dedicatoria.isEmpty()) {
            return "Torta sabor " + sabor + " (" + porciones + " porciones) sin dedicatoria.";
        }
        return "Torta sabor " + sabor + " (" + porciones + " porciones) con dedicatoria: \"" + dedicatoria + "\"";
    }
}