package repository;

import dao.IProductoDAO;
import model.Producto;
import java.sql.SQLException;
import java.util.List;

public class ProductoRepository {
    private final IProductoDAO dao;

    public ProductoRepository(IProductoDAO dao) {
        this.dao = dao;
    }

    public List<Producto> obtenerTodos() throws SQLException {
        return dao.listarTodos();
    }

    public boolean agregarProducto(Producto p) throws SQLException {
        return dao.insertar(p);
    }

    public boolean modificarStock(int idProducto, int nuevoStock) throws SQLException {
        return dao.actualizarStock(idProducto, nuevoStock);
    }

    public boolean eliminarProducto(int idProducto) throws SQLException {
        return dao.eliminar(idProducto);
    }
}
