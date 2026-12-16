package cl.duoc.dulceencargo.dao;

import cl.duoc.dulceencargo.conexion.ConexionBD;
import model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {

    private static final String SELECT_TODOS =
            "SELECT rut, nombre_completo, telefono FROM cliente ORDER BY nombre_completo";

    private static final String EXISTE = "SELECT 1 FROM cliente WHERE rut = ?";

    private static final String INSERT =
            "INSERT INTO cliente(rut, nombre_completo, telefono) VALUES (?, ?, ?)";

    private static final String UPDATE =
            "UPDATE cliente SET nombre_completo = ?, telefono = ? WHERE rut = ?";

    private static final String DELETE = "DELETE FROM cliente WHERE rut = ?";

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        List<Cliente> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_TODOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al leer los clientes. No fue posible conectarse a la base de datos.", e);
        }
        return lista;
    }

    @Override
    public boolean existe(String rut) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(EXISTE)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar el cliente " + rut + ".", e);

        }
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setInt(3, Integer.parseInt(cliente.getTelefono()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el cliente " + cliente.getRut() + ".", e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE)) {
            ps.setString(1, cliente.getNombreCompleto());
            ps.setInt(2, Integer.parseInt(cliente.getTelefono()));
            ps.setString(3, cliente.getRut());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo actualizar el cliente " + cliente.getRut()
                        + ": no existe en la base de datos.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el cliente " + cliente.getRut() + ".", e);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE)) {
            ps.setString(1, rut);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo eliminar el cliente: no existe en la base de datos.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo eliminar el cliente. Verifica que no tenga pedidos asociados.", e);
        }
    }
}