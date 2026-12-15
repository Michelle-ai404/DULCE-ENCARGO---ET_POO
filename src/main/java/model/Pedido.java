package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public abstract class Pedido {
    private int id;
    private final String codigo;
    private LocalDate fechaEntrega;
    private String estado;
    private Cliente cliente;

    private static final String[] ESTADOS_VALIDOS = {
            "Recibido", "En preparación", "Listo", "Entregado"
    };

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public Pedido(String codigo, String fechaEntregaStr, Cliente cliente) {
        this.codigo = validarCodigo(codigo);
        setFechaEntrega(fechaEntregaStr);
        setCliente(cliente);
        this.estado = ESTADOS_VALIDOS[0];
    }

    public Pedido(String codigo, LocalDate fechaEntrega, String estado, Cliente cliente) {
        this.codigo = validarCodigo(codigo);
        if (fechaEntrega == null) {
            throw new IllegalArgumentException("La fecha de entrega es obligatoria.");
        }
        this.fechaEntrega = fechaEntrega;
        setEstado(estado);
        setCliente(cliente);
    }

    public abstract int calcularPrecio();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    private String validarCodigo(String codigo) {
        if (codigo == null || codigo.length() != 8 || !codigo.startsWith("PED-")) {
            throw new IllegalArgumentException("El código debe tener el formato PED-0000 (ej. PED-0001).");
        }
        for (int i = 4; i < 8; i++) {
            if (!Character.isDigit(codigo.charAt(i))) {
                throw new IllegalArgumentException("El código debe tener el formato PED-0000 (ej. PED-0001).");
            }
        }
        return codigo;
    }

    public LocalDate getFechaEntrega() {
        return fechaEntrega;
    }

    public String getFechaEntregaFormateada() {
        return fechaEntrega.format(FORMATO_FECHA);
    }

    public void setFechaEntrega(String fechaEntregaStr) {
        if (fechaEntregaStr == null || fechaEntregaStr.isBlank()) {
            throw new IllegalArgumentException("La fecha de entrega no puede estar vacía.");
        }
        try {
            LocalDate fecha = LocalDate.parse(fechaEntregaStr.trim(), FORMATO_FECHA);
            validarFecha(fecha);
            this.fechaEntrega = fecha;
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Formato de fecha inválido. Use dd/mm/aaaa.");
        }
    }

    private void validarFecha(LocalDate fecha) {
        LocalDate hoy = LocalDate.now();
        LocalDate maxFecha = hoy.plusDays(60);
        if (fecha.isBefore(hoy) || fecha.isAfter(maxFecha)) {
            throw new IllegalArgumentException("La fecha de entrega debe estar entre hoy y máximo 60 días corridos.");
        }
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        for (String valido : ESTADOS_VALIDOS) {
            if (valido.equalsIgnoreCase(estado)) {
                this.estado = valido;
                return;
            }
        }
        throw new IllegalArgumentException("Estado inválido. Debe ser: Recibido, En preparación, Listo o Entregado.");
    }

    public void avanzarEstado() {
        for (int i = 0; i < ESTADOS_VALIDOS.length - 1; i++) {
            if (ESTADOS_VALIDOS[i].equals(this.estado)) {
                this.estado = ESTADOS_VALIDOS[i + 1];
                return;
            }
        }
        throw new IllegalStateException("El pedido ya se encuentra en estado Entregado y no puede avanzar más.");
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El pedido debe estar asociado a un cliente.");
        }
        this.cliente = cliente;
    }
}