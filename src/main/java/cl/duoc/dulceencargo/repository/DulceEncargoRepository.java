package cl.duoc.dulceencargo.repository;

import cl.duoc.dulceencargo.dao.ClienteDAO;
import cl.duoc.dulceencargo.dao.ClienteDAOImpl;
import cl.duoc.dulceencargo.dao.PedidoDAO;
import cl.duoc.dulceencargo.dao.PedidoDAOImpl;
import cl.duoc.dulceencargo.dao.PersistenciaException;
import model.Cliente;
import model.Pedido;
import java.util.List;

public class DulceEncargoRepository {

    private final PedidoDAO pedidoDAO;
    private final ClienteDAO clienteDAO;

    public DulceEncargoRepository() {
        this(new PedidoDAOImpl(), new ClienteDAOImpl());
    }

    public DulceEncargoRepository(PedidoDAO pedidoDAO, ClienteDAO clienteDAO) {
        this.pedidoDAO = pedidoDAO;
        this.clienteDAO = clienteDAO;
    }

    public List<Pedido> listarPedidos() throws PersistenciaException {
        return pedidoDAO.obtenerTodos();
    }

    public String siguienteCodigo() throws PersistenciaException {
        return pedidoDAO.siguienteCodigo();
    }

    public void guardarPedido(Pedido pedido) throws PersistenciaException {
        guardarCliente(pedido.getCliente());
        pedidoDAO.insertar(pedido);
    }

    public void actualizarPedido(Pedido pedido) throws PersistenciaException {
        guardarCliente(pedido.getCliente());
        pedidoDAO.actualizar(pedido);
    }

    public void eliminarPedido(String codigo) throws PersistenciaException {
        pedidoDAO.eliminar(codigo);
    }

    public List<Cliente> listarClientes() throws PersistenciaException {
        return clienteDAO.obtenerTodos();
    }


    public void guardarCliente(Cliente cliente) throws PersistenciaException {
        if (clienteDAO.existe(cliente.getRut())) {
            clienteDAO.actualizar(cliente);
        } else {
            clienteDAO.insertar(cliente);
        }
    }

    public void eliminarCliente(String rut) throws PersistenciaException {
        clienteDAO.eliminar(rut);
    }
}