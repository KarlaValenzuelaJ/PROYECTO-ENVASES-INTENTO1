package controller;

import dao.ProductoDAOImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Producto;
import model.ReglaNegocioException;
import repository.ProductoRepository;

import java.io.IOException;
import java.sql.SQLException;

public class CatalogoController {

    @FXML private ComboBox<String> cmbFiltroCategoria;
    @FXML private ComboBox<Producto> cmbProductoSeleccionado;
    @FXML private TextField txtEditarStock;
    @FXML private Label lblInfoProducto;

    @FXML private TextField txtCantidadCotizar;
    @FXML private CheckBox chkIncluirExtra;
    @FXML private Label lblResultadoCotizacion;

    @FXML private TableView<Producto> tablaProductos;
    @FXML private TableColumn<Producto, Integer> colId;
    @FXML private TableColumn<Producto, String> colCategoria;
    @FXML private TableColumn<Producto, String> colSubtipo;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, String> colMaterial;
    @FXML private TableColumn<Producto, String> colMedida;
    @FXML private TableColumn<Producto, Double> colPrecio;
    @FXML private TableColumn<Producto, Integer> colStock;

    private final ProductoRepository repository = new ProductoRepository(new ProductoDAOImpl());
    private final ObservableList<Producto> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<Producto> listaFiltrada;

    @FXML
    public void initialize() {
        configurarTabla();
        configurarComboBoxes();
        cargarDatosDesdeBD();
    }

    private void configurarTabla() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colSubtipo.setCellValueFactory(new PropertyValueFactory<>("subtipo"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colMaterial.setCellValueFactory(new PropertyValueFactory<>("material"));
        colMedida.setCellValueFactory(new PropertyValueFactory<>("medidaCapacidad"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioBase"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);
        tablaProductos.setItems(listaFiltrada);

        tablaProductos.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, nuevo) -> {
            if (nuevo != null) {
                cmbProductoSeleccionado.setValue(nuevo);
            }
        });
    }

    private void configurarComboBoxes() {
        ObservableList<String> categorias = FXCollections.observableArrayList(
                "Todas", "Envase de Comida", "Vaso", "Bolsa"
        );
        cmbFiltroCategoria.setItems(categorias);
        cmbFiltroCategoria.setValue("Todas");

        cmbFiltroCategoria.valueProperty().addListener((obs, oldVal, catSeleccionada) -> {
            listaFiltrada.setPredicate(p ->
                    catSeleccionada == null || "Todas".equals(catSeleccionada) || p.getCategoria().equals(catSeleccionada)
            );
            cmbProductoSeleccionado.setItems(listaFiltrada);
            if (!listaFiltrada.isEmpty()) {
                cmbProductoSeleccionado.getSelectionModel().selectFirst();
            } else {
                cmbProductoSeleccionado.setValue(null);
            }
        });

        cmbProductoSeleccionado.valueProperty().addListener((obs, oldVal, prod) -> {
            if (prod != null) {
                txtEditarStock.setText(String.valueOf(prod.getStock()));
                chkIncluirExtra.setDisable(!prod.isPermiteExtra());
                if (!prod.isPermiteExtra()) {
                    chkIncluirExtra.setSelected(false);
                }
                lblInfoProducto.setText("Precio base: $" + prod.getPrecioBase() +
                        (prod.isPermiteExtra() ? " | Extra (Blonda/Tapa): +$" + prod.getPrecioExtra() : ""));
            } else {
                txtEditarStock.clear();
                lblInfoProducto.setText("Sin productos en esta categoría.");
            }
        });
    }

    private void cargarDatosDesdeBD() {
        try {
            Producto seleccionadoPrevio = cmbProductoSeleccionado.getValue();
            listaMaestra.setAll(repository.obtenerTodos());
            cmbProductoSeleccionado.setItems(listaFiltrada);
            if (seleccionadoPrevio != null) {
                listaFiltrada.stream()
                        .filter(p -> p.getId() == seleccionadoPrevio.getId())
                        .findFirst()
                        .ifPresent(cmbProductoSeleccionado::setValue);
            } else if (!listaFiltrada.isEmpty()) {
                cmbProductoSeleccionado.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No fue posible cargar los productos desde la base de datos:\n" + e.getMessage());
        }
    }

    @FXML
    private void abrirVentanaNuevoProducto() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/AgregarProductoView.fxml"));
            Parent root = loader.load();

            AgregarProductoController controllerSecundario = loader.getController();
            controllerSecundario.inicializarDatos(repository, cmbFiltroCategoria.getValue());

            Stage stageSecundario = new Stage();
            stageSecundario.setTitle("Añadir Nuevo Producto al Catálogo");
            stageSecundario.setScene(new Scene(root));
            stageSecundario.initModality(Modality.APPLICATION_MODAL);
            stageSecundario.initOwner(tablaProductos.getScene().getWindow());
            stageSecundario.showAndWait();

            if (controllerSecundario.isProductoGuardado()) {
                cargarDatosDesdeBD();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir ventana", e.getMessage());
        }
    }

    @FXML
    private void actualizarStock() {
        Producto seleccionado = cmbProductoSeleccionado.getValue();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Seleccione un producto primero.");
            return;
        }
        try {
            String textoStock = txtEditarStock.getText() == null ? "" : txtEditarStock.getText().trim();
            if (textoStock.isEmpty()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Campo vacío", "Ingrese un valor entero para el stock.");
                return;
            }
            int nuevoStock = Integer.parseInt(textoStock);
            if (nuevoStock < 0) {
                mostrarAlerta(Alert.AlertType.WARNING, "Dato inválido", "El stock no puede ser negativo.");
                return;
            }
            if (repository.modificarStock(seleccionado.getId(), nuevoStock)) {
                cargarDatosDesdeBD();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Inventario Actualizado",
                        "Stock de '" + seleccionado.getNombre() + "' actualizado a " + nuevoStock + ".");
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "Sin cambios", "No se encontró el producto para actualizar.");
            }
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Formato inválido", "Ingrese un número entero para el stock.");
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error SQL", e.getMessage());
        }
    }

    @FXML
    private void eliminarProducto() {
        Producto seleccionado = cmbProductoSeleccionado.getValue();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Seleccione un producto para eliminar.");
            return;
        }
        try {
            String nombreEliminado = seleccionado.getNombre();
            if (repository.eliminarProducto(seleccionado.getId())) {
                cargarDatosDesdeBD();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Producto Eliminado",
                        "El producto '" + nombreEliminado + "' fue eliminado correctamente del catálogo.");
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "Sin cambios", "No se encontró el producto para eliminar.");
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
        }
    }

    @FXML
    private void cotizar() {
        Producto seleccionado = cmbProductoSeleccionado.getValue();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Seleccione un producto para cotizar.");
            return;
        }
        try {
            String textoCantidad = txtCantidadCotizar.getText() == null ? "" : txtCantidadCotizar.getText().trim();
            if (textoCantidad.isEmpty()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Cantidad requerida", "Ingrese una cantidad para cotizar.");
                return;
            }
            int cantidad = Integer.parseInt(textoCantidad);
            if (cantidad <= 0) {
                mostrarAlerta(Alert.AlertType.WARNING, "Cantidad inválida", "La cantidad debe ser mayor a 0.");
                return;
            }


            double total = seleccionado.isPermiteExtra()
                    ? seleccionado.calcularTotal(cantidad, chkIncluirExtra.isSelected())
                    : seleccionado.calcularTotal(cantidad);

            lblResultadoCotizacion.setText(String.format("Total cotizado: $%,.0f", total));
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Formato inválido", "Ingrese una cantidad numérica entera válida.");
        } catch (ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Regla de Negocio", e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}