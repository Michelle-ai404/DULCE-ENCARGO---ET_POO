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

    private static final int ERROR_DUPLICADO = 1062;
    private static final int ERROR_CLAVE_FORANEA = 1451;

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT rut, nombre_completo, telefono FROM cliente ORDER BY nombre_completo";
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(new Cliente(rs.getString("rut"),
                        rs.getString("nombre_completo"), rs.getString("telefono")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo obtener la lista de clientes.", e);
        }
        return clientes;
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setInt(3, Integer.parseInt(cliente.getTelefono()));
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == ERROR_DUPLICADO) {
                throw new PersistenciaException("Ya existe un cliente con el RUT " + cliente.getRut() + ".", e);
            }
            throw new PersistenciaException("No se pudo guardar el cliente.", e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        // El RUT es la clave: solo se usa para ubicar al cliente.
        String sql = "UPDATE cliente SET nombre_completo = ?, telefono = ? WHERE rut = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombreCompleto());
            ps.setInt(2, Integer.parseInt(cliente.getTelefono()));
            ps.setString(3, cliente.getRut());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el cliente.", e);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        String sql = "DELETE FROM cliente WHERE rut = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == ERROR_CLAVE_FORANEA) {
                throw new PersistenciaException("No se puede eliminar: el cliente tiene pedidos asociados.", e);
            }
            throw new PersistenciaException("No se pudo eliminar el cliente.", e);
        }
    }
    @Override
    public boolean existe(String rut) throws PersistenciaException {
        String sql = "SELECT 1 FROM cliente WHERE rut = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar el cliente.", e);
        }
    }


}
