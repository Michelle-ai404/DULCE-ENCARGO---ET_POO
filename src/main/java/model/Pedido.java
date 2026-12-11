package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public abstract class Pedido {
    private final String codigo;
    private LocalDate fechaEntrega;
    private String estado;
    private Cliente cliente;

    private static final String[] ESTADOS_VALIDOS = {
            "Recibido", "En preparación", "Listo", "Entregado"

    };

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

}


