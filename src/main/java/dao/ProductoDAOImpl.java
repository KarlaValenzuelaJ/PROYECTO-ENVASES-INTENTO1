package dao;

import model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAOImpl implements IProductoDAO {

    @Override
    public List<Producto> listarTodos() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT p.*, c.nombre AS categoria_nombre FROM productos p " +
                "INNER JOIN categorias c ON p.id_categoria = c.id_categoria ORDER BY p.id";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String cat = rs.getString("categoria_nombre");
                String subtipo = rs.getString("subtipo");
                String nombre = rs.getString("nombre");
                String material = rs.getString("material");
                String medida = rs.getString("medida_capacidad");
                double precio = rs.getDouble("precio_base");
                int stock = rs.getInt("stock");
                boolean permiteExtra = rs.getBoolean("permite_extra");
                double precioExtra = rs.getDouble("precio_extra");
                boolean pack100 = rs.getBoolean("venta_paquete_100");

                if ("Envase de Comida".equals(cat)) {
                    lista.add(new EnvaseComida(id, nombre, material, medida, precio, stock, subtipo, permiteExtra, precioExtra));
                } else if ("Vaso".equals(cat)) {
                    lista.add(new Vaso(id, nombre, material, medida, precio, stock, subtipo, precioExtra));
                } else {
                    lista.add(new Bolsa(id, nombre, material, medida, precio, stock, subtipo, pack100));
                }
            }
        }
        return lista;
    }

    @Override
    public boolean insertar(Producto p) throws SQLException {
        String sql = "INSERT INTO productos (id_categoria, subtipo, nombre, material, medida_capacidad, " +
                "precio_base, stock, permite_extra, precio_extra, venta_paquete_100) " +
                "VALUES ((SELECT id_categoria FROM categorias WHERE nombre = ?), ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getCategoria());
            ps.setString(2, p.getSubtipo());
            ps.setString(3, p.getNombre());
            ps.setString(4, p.getMaterial());
            ps.setString(5, p.getMedidaCapacidad());
            ps.setDouble(6, p.getPrecioBase());
            ps.setInt(7, p.getStock());
            ps.setBoolean(8, p.isPermiteExtra());
            ps.setDouble(9, p.getPrecioExtra());
            ps.setBoolean(10, p.isVentaPorPaquete100());
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        }
    }

    @Override
    public boolean actualizarStock(int idProducto, int nuevoStock) throws SQLException {
        String sql = "UPDATE productos SET stock = ? WHERE id = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nuevoStock);
            ps.setInt(2, idProducto);
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        }
    }

    @Override
    public boolean eliminar(int idProducto) throws SQLException {
        String sql = "DELETE FROM productos WHERE id = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        }
    }
}