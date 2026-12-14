package model;

import java.time.LocalDate;

public class Galletas extends Pedido implements Personalizable {
    private int cantidad;
    private String tematica;
    private String dedicatoria;

    public Galletas(String codigo, String fechaEntregaStr, Cliente cliente, int cantidad, String tematica, String dedicatoria) {
        super(codigo, fechaEntregaStr, cliente);
        setCantidad(cantidad);
        setTematica(tematica);
        establecerDedicatoria(dedicatoria);
    }
        // Constructor para reconstrucción desde Base de Datos
    public Galletas(String codigo, LocalDate fechaEntrega, String estado, Cliente cliente, int cantidad, String tematica, String dedicatoria) {
            super(codigo, fechaEntrega, estado, cliente);
            setCantidad(cantidad);
            setTematica(tematica);
            establecerDedicatoria(dedicatoria);
        }

        public int getCantidad() {
            return cantidad;
        }

        public void setCantidad(int cantidad) {
            if (cantidad < 12 || cantidad > 200) {
                throw new IllegalArgumentException("La cantidad de galletas debe estar entre 12 y 200 unidades.");
            }
            this.cantidad = cantidad;
        }

        public String getTematica() {
            return tematica;
        }

        public void setTematica(String tematica) {
            if (tematica == null) {
                throw new IllegalArgumentException("La temática no puede ser nula.");
            }
            String t = tematica.trim();
            if (t.equalsIgnoreCase("Cumpleaños")) {
                this.tematica = "Cumpleaños";
            } else if (t.equalsIgnoreCase("Navidad")) {
                this.tematica = "Navidad";
            } else if (t.equalsIgnoreCase("Corporativa")) {
                this.tematica = "Corporativa";
            } else {
                throw new IllegalArgumentException("Temática inválida. Opciones permitidas: Cumpleaños, Navidad o Corporativa.");
            }
        }

        @Override
        public int calcularPrecio() {
            int valorUnitario = (cantidad >= 100) ? 750 : 900;
            return cantidad * valorUnitario;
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
                return "Galletas temáticas (" + tematica + ") sin dedicatoria.";
            }
            return "Galletas temáticas (" + tematica + ") con dedicatoria: \"" + dedicatoria + "\"";
        }

}
