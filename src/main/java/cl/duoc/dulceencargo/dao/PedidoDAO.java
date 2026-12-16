package cl.duoc.dulceencargo.dao;

import model.Pedido;

import java.util.List;

public interface PedidoDAO {

    List<Pedido> obtenerTodos() throws PersistenciaException;

    void insertar(Pedido pedido) throws PersistenciaException;
    void actualizar(Pedido pedido) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;

    String siguienteCodigo() throws PersistenciaException;
    int contarActivosPorCliente(String rut) throws PersistenciaException;
    int contarActivosPorTipo(String tipo) throws PersistenciaException;
}