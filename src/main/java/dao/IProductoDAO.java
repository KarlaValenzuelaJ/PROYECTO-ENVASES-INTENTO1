package dao;

import model.Producto;
import java.sql.SQLException;
import java.util.List;

public interface IProductoDAO {
    List<Producto> listarTodos() throws SQLException;
    boolean insertar(Producto producto) throws SQLException;
    boolean actualizarStock(int idProducto, int nuevoStock) throws SQLException;
    boolean eliminar(int idProducto) throws SQLException;
}