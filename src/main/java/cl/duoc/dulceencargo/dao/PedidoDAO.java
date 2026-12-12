package cl.duoc.dulceencargo.dao;

import cl.duoc.dulceencargo.model.Pedido;

import java.util.List;

public interface PedidoDAO {


    List<Pedido> obtenerTodos() throws PersistenciaException;

    void insertar(Pedido pedido) throws PersistenciaException;
    void actualizar(Pedido pedido) throws PersistenciaException;
    void eliminar(int idPedido) throws PersistenciaException;
}