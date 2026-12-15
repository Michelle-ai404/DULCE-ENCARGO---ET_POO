package model;

public class Cliente {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT del cliente es obligatorio.");
        }
        String rutLimpio = rut.trim().toUpperCase();
        int largo = rutLimpio.length();
        if (largo < 9 || largo > 12 || rutLimpio.charAt(largo - 2) != '-') {
            throw new IllegalArgumentException("Formato de RUT inválido. Ejemplo válido: 12.345.678-9.");
        }
        this.rut = rutLimpio;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().length() < 3) {
            throw new IllegalArgumentException("El nombre completo debe tener al menos 3 caracteres.");
        }
        if (nombreCompleto.trim().length() > 100) {
            throw new IllegalArgumentException("El nombre completo no puede superar los 100 caracteres.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().length() != 9 || !soloDigitos(telefono.trim())) {
            throw new IllegalArgumentException("El teléfono debe contener exactamente 9 dígitos numéricos (ej: 912345678).");
        }
        this.telefono = telefono.trim();
    }

    private boolean soloDigitos(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            if (!Character.isDigit(texto.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}