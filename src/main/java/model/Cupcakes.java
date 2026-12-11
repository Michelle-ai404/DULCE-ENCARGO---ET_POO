package model;

import java.time.LocalDate;

public class Cupcakes extends Pedido {
    private int docenas;
    private String glaseado;

    public Cupcakes(String codigo, String fechaEntregaStr, Cliente cliente, int docenas, String glaseado) {
        super(codigo, fechaEntregaStr, cliente);
        setDocenas(docenas);
        setGlaseado(glaseado);
    }

    // Constructor para reconstrucción desde Base de Datos
    public Cupcakes(String codigo, LocalDate fechaEntrega, String estado, Cliente cliente, int docenas, String glaseado) {
        super(codigo, fechaEntrega, estado, cliente);
        setDocenas(docenas);
        setGlaseado(glaseado);
    }

    public int getDocenas() {
        return docenas;
    }
    //Valida el rango de docenas (1 a 20)
    public void setDocenas(int docenas) {
        if (docenas < 1 || docenas > 20) {
            throw new IllegalArgumentException("La cantidad de cupcakes debe estar entre 1 y 20 docenas.");
        }
        this.docenas = docenas;
    }

    public String getGlaseado() {
        return glaseado;
    }
    //Valida el glaseado permitido
    public void setGlaseado(String glaseado) {
        if (glaseado == null) {
            throw new IllegalArgumentException("El glaseado no puede ser nulo.");
        }
        String g = glaseado.trim();
        if (g.equalsIgnoreCase("Crema")) {
            this.glaseado = "Crema";
        } else if (g.equalsIgnoreCase("Fondant")) {
            this.glaseado = "Fondant";
        } else if (g.equalsIgnoreCase("Chocolate")) {
            this.glaseado = "Chocolate";
        } else {
            throw new IllegalArgumentException("Glaseado inválido. Opciones permitidas: Crema, Fondant o Chocolate.");
        }
    }
    //Calculo del recargo si lleva fondant
    @Override
    public int calcularPrecio() {
        int total = docenas * 9000;
        if ("Fondant".equalsIgnoreCase(glaseado)) {
            total += docenas * 2000;
        }
        return total;
    }
}