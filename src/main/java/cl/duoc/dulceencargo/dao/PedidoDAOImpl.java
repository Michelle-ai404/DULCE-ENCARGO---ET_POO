package cl.duoc.dulceencargo.dao;

import cl.duoc.dulceencargo.conexion.ConexionBD;
import model.Cliente;
import model.Cupcakes;
import model.Galletas;
import model.Pedido;
import model.Torta;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAOImpl implements PedidoDAO {

    private static final String SQL_SELECT =
            "SELECT p.codigo, p.fecha_entrega, e.nombre AS estado, "
                    + "       c.rut, c.nombre_completo, c.telefono, "
                    + "       t.porciones, t.sabor, t.dedicatoria AS ded_torta, "
                    + "       cu.docenas, cu.glaseado, "
                    + "       g.cantidad, g.tematica, g.dedicatoria AS ded_galleta "
                    + "FROM pedido p "
                    + "JOIN estado e ON e.id_estado = p.id_estado "
                    + "JOIN cliente c ON c.rut = p.rut_cliente "
                    + "LEFT JOIN torta t ON t.id_pedido = p.id_pedido "
                    + "LEFT JOIN cupcake cu ON cu.id_pedido = p.id_pedido "
                    + "LEFT JOIN galleta g ON g.id_pedido = p.id_pedido "
                    + "ORDER BY p.id_pedido";

    private static final String ID_POR_CODIGO =
            "(SELECT id_pedido FROM pedido WHERE codigo = ?)";

    @Override
    public List<Pedido> obtenerTodos() throws PersistenciaException {
        List<Pedido> pedidos = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                pedidos.add(armarPedido(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo obtener la lista de pedidos.", e);
        }
        return pedidos;
    }

    @Override
    public void insertar(Pedido pedido) throws PersistenciaException {
        String sql = "INSERT INTO pedido (codigo, fecha_entrega, id_estado, rut_cliente) "
                + "VALUES (?, ?, (SELECT id_estado FROM estado WHERE nombre = ?), ?)";
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, pedido.getCodigo());
                ps.setDate(2, Date.valueOf(pedido.getFechaEntrega()));
                ps.setString(3, pedido.getEstado());
                ps.setString(4, pedido.getCliente().getRut());
                ps.executeUpdate();
                int idGenerado;
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No se obtuvo el id del pedido.");
                    }
                    idGenerado = keys.getInt(1);
                }
                insertarTipo(con, pedido, idGenerado);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el pedido " + pedido.getCodigo() + ".", e);
        }
    }

    @Override
    public void actualizar(Pedido pedido) throws PersistenciaException {
        // El código no es editable: se usa solo para ubicar el pedido.
        String sql = "UPDATE pedido SET fecha_entrega = ?, "
                + "id_estado = (SELECT id_estado FROM estado WHERE nombre = ?), "
                + "rut_cliente = ? WHERE codigo = ?";
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(pedido.getFechaEntrega()));
                ps.setString(2, pedido.getEstado());
                ps.setString(3, pedido.getCliente().getRut());
                ps.setString(4, pedido.getCodigo());
                ps.executeUpdate();
                actualizarTipo(con, pedido);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el pedido " + pedido.getCodigo() + ".", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try {
                borrar(con, "DELETE FROM torta WHERE id_pedido = " + ID_POR_CODIGO, codigo);
                borrar(con, "DELETE FROM cupcake WHERE id_pedido = " + ID_POR_CODIGO, codigo);
                borrar(con, "DELETE FROM galleta WHERE id_pedido = " + ID_POR_CODIGO, codigo);
                borrar(con, "DELETE FROM pedido WHERE codigo = ?", codigo);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el pedido " + codigo + ".", e);
        }
    }

    private void borrar(Connection con, String sql, String codigo) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }

    private void insertarTipo(Connection con, Pedido pedido, int id) throws SQLException {
        if (pedido instanceof Torta) {
            Torta t = (Torta) pedido;
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO torta (id_pedido, porciones, sabor, dedicatoria) VALUES (?, ?, ?, ?)")) {
                ps.setInt(1, id);
                ps.setInt(2, t.getPorciones());
                ps.setString(3, t.getSabor());
                ps.setString(4, aNulo(t.obtenerDedicatoria()));
                ps.executeUpdate();
            }
        } else if (pedido instanceof Cupcakes) {
            Cupcakes c = (Cupcakes) pedido;
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO cupcake (id_pedido, docenas, glaseado) VALUES (?, ?, ?)")) {
                ps.setInt(1, id);
                ps.setInt(2, c.getDocenas());
                ps.setString(3, c.getGlaseado());
                ps.executeUpdate();
            }
        } else if (pedido instanceof Galletas) {
            Galletas g = (Galletas) pedido;
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO galleta (id_pedido, cantidad, tematica, dedicatoria) VALUES (?, ?, ?, ?)")) {
                ps.setInt(1, id);
                ps.setInt(2, g.getCantidad());
                ps.setString(3, g.getTematica());
                ps.setString(4, aNulo(g.obtenerDedicatoria()));
                ps.executeUpdate();
            }
        } else {
            throw new SQLException("Tipo de pedido no reconocido.");
        }
    }

    private void actualizarTipo(Connection con, Pedido pedido) throws SQLException {
        if (pedido instanceof Torta) {
            Torta t = (Torta) pedido;
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE torta SET porciones = ?, sabor = ?, dedicatoria = ? WHERE id_pedido = " + ID_POR_CODIGO)) {
                ps.setInt(1, t.getPorciones());
                ps.setString(2, t.getSabor());
                ps.setString(3, aNulo(t.obtenerDedicatoria()));
                ps.setString(4, t.getCodigo());
                ps.executeUpdate();
            }
        } else if (pedido instanceof Cupcakes) {
            Cupcakes c = (Cupcakes) pedido;
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE cupcake SET docenas = ?, glaseado = ? WHERE id_pedido = " + ID_POR_CODIGO)) {
                ps.setInt(1, c.getDocenas());
                ps.setString(2, c.getGlaseado());
                ps.setString(3, c.getCodigo());
                ps.executeUpdate();
            }
        } else if (pedido instanceof Galletas) {
            Galletas g = (Galletas) pedido;
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE galleta SET cantidad = ?, tematica = ?, dedicatoria = ? WHERE id_pedido = " + ID_POR_CODIGO)) {
                ps.setInt(1, g.getCantidad());
                ps.setString(2, g.getTematica());
                ps.setString(3, aNulo(g.obtenerDedicatoria()));
                ps.setString(4, g.getCodigo());
                ps.executeUpdate();
            }
        }
    }
    private String aNulo(String texto) {
        return (texto == null || texto.isEmpty()) ? null : texto;
    }

    private Pedido armarPedido(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(rs.getString("rut"),
                rs.getString("nombre_completo"), rs.getString("telefono"));
        String codigo = rs.getString("codigo");
        LocalDate fecha = rs.getDate("fecha_entrega").toLocalDate();
        String estado = rs.getString("estado");
        if (rs.getObject("porciones") != null) {
            return new Torta(codigo, fecha, estado, cliente,
                    rs.getInt("porciones"), rs.getString("sabor"), rs.getString("ded_torta"));
        } else if (rs.getObject("docenas") != null) {
            return new Cupcakes(codigo, fecha, estado, cliente,
                    rs.getInt("docenas"), rs.getString("glaseado"));
        } else {
            return new Galletas(codigo, fecha, estado, cliente,
                    rs.getInt("cantidad"), rs.getString("tematica"), rs.getString("ded_galleta"));
        }
    }

    @Override
    public String siguienteCodigo() throws PersistenciaException {
        String sql = "SELECT MAX(CAST(SUBSTRING(codigo, 5) AS UNSIGNED)) FROM pedido";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int ultimo = rs.next() ? rs.getInt(1) : 0;   // sin pedidos devuelve 0
            return String.format("PED-%04d", ultimo + 1);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo generar el código del pedido.", e);
        }
    }

    @Override
    public int contarActivosPorCliente(String rut) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM pedido p "
                + "JOIN estado e ON e.id_estado = p.id_estado "
                + "WHERE p.rut_cliente = ? AND e.nombre <> 'Entregado'";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo contar los pedidos del cliente.", e);
        }
    }

    @Override
    public int contarActivosPorTipo(String tipo) throws PersistenciaException {
        String tabla;
        if (tipo.equals("Torta")) {
            tabla = "torta";
        } else if (tipo.equals("Cupcakes")) {
            tabla = "cupcake";
        } else if (tipo.equals("Galletas")) {
            tabla = "galleta";
        } else {
            throw new PersistenciaException("Tipo de pedido no reconocido.");
        }
        String sql = "SELECT COUNT(*) FROM " + tabla + " t "
                + "JOIN pedido p ON p.id_pedido = t.id_pedido "
                + "JOIN estado e ON e.id_estado = p.id_estado "
                + "WHERE e.nombre <> 'Entregado'";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo contar los pedidos por tipo.", e);
        }
    }
}