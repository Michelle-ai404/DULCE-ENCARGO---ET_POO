package cl.duoc.dulceencargo.repository;

import cl.duoc.dulceencargo.dao.ClienteDAO;
import cl.duoc.dulceencargo.dao.ClienteDAOImpl;
import cl.duoc.dulceencargo.dao.PedidoDAO;
import cl.duoc.dulceencargo.dao.PedidoDAOImpl;
import cl.duoc.dulceencargo.dao.PersistenciaException;
import model.Cliente;
import model.Cupcakes;
import model.Galletas;
import model.Pedido;
import model.Torta;
import java.util.List;

public class DulceEncargoRepository {


    static final int MAX_PEDIDOS_POR_CLIENTE = 3;
    static final int MAX_TORTAS = 4;
    static final int MAX_CUPCAKES = 4;
    static final int MAX_GALLETAS = 6;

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

    public void guardarPedido(Pedido pedido) throws PersistenciaException, ReglaNegocioException {
        validarReglasDeNegocio(pedido);
        guardarCliente(pedido.getCliente());
        pedidoDAO.insertar(pedido);
    }

    private void validarReglasDeNegocio(Pedido pedido) throws PersistenciaException, ReglaNegocioException {
        // R2: limite de pedidos simultaneos por cliente
        int delCliente = pedidoDAO.contarActivosPorCliente(pedido.getCliente().getRut());
        if (delCliente >= MAX_PEDIDOS_POR_CLIENTE) {
            throw new ReglaNegocioException("El cliente ya tiene " + delCliente
                    + " pedidos sin entregar. El maximo permitido es " + MAX_PEDIDOS_POR_CLIENTE + ".");
        }
        String tipo;
        String nombre;
        int maximo;
        if (pedido instanceof Torta) {
            tipo = "Torta";
            nombre = "tortas";
            maximo = MAX_TORTAS;
        } else if (pedido instanceof Cupcakes) {
            tipo = "Cupcakes";
            nombre = "cupcakes";
            maximo = MAX_CUPCAKES;
        } else if (pedido instanceof Galletas) {
            tipo = "Galletas";
            nombre = "galletas decoradas";
            maximo = MAX_GALLETAS;
        } else {
            return;
        }
        int activos = pedidoDAO.contarActivosPorTipo(tipo);
        if (activos >= maximo) {
            throw new ReglaNegocioException("Ya hay " + activos + " pedidos de " + nombre
                    + " sin entregar. La capacidad maxima es " + maximo + ".");
        }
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