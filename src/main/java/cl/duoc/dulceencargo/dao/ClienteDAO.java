package cl.duoc.dulceencargo.dao;

import model.Cliente;

import java.util.List;

public interface ClienteDAO {

    List<Cliente> obtenerTodos() throws PersistenciaException;

    boolean existe(String rut) throws PersistenciaException;
    void insertar(Cliente cliente) throws PersistenciaException;
    void actualizar(Cliente cliente) throws PersistenciaException;
    void eliminar(String rut) throws PersistenciaException;
}