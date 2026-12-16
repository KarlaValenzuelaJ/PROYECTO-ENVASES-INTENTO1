package controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.*;
import repository.ProductoRepository;

import java.sql.SQLException;

public class AgregarProductoController {

    @FXML private ComboBox<String> cmbNuevaCategoria;
    @FXML private TextField txtNuevoSubtipo;
    @FXML private TextField txtNuevoNombre;
    @FXML private TextField txtNuevoMaterial;
    @FXML private ComboBox<String> cmbTipoMedida;
    @FXML private TextField txtMedidaUnica;
    @FXML private TextField txtAnchoCm;
    @FXML private TextField txtAltoCm;
    @FXML private TextField txtNuevoPrecio;
    @FXML private TextField txtNuevoStock;
    @FXML private Label lblErrorValidacion;
    @FXML private CheckBox chkNuevoPermiteBlonda;
    @FXML private CheckBox chkNuevoPermiteTapa;
    @FXML private TextField txtNuevoPrecioExtra;
    @FXML private CheckBox chkNuevoPack100;

    private ProductoRepository repository;
    private boolean productoGuardado = false;

    @FXML
    public void initialize() {
        configurarReglasFormularioNuevo();
    }

    public void inicializarDatos(ProductoRepository repository, String categoriaPreseleccionada) {
        this.repository = repository;
        if (categoriaPreseleccionada != null && !"Todas".equals(categoriaPreseleccionada)) {
            cmbNuevaCategoria.setValue(categoriaPreseleccionada);
        }
    }

    public boolean isProductoGuardado() {
        return productoGuardado;
    }

    private void configurarReglasFormularioNuevo() {
        cmbTipoMedida.valueProperty().addListener((obs, oldVal, unidad) -> {
            if (unidad == null) return;
            boolean esCentimetros = "Centímetros (cm x cm)".equals(unidad);
            boolean esEstandar = "Estándar (Sin número)".equals(unidad);

            txtMedidaUnica.setDisable(esCentimetros || esEstandar);
            txtAnchoCm.setDisable(!esCentimetros);
            txtAltoCm.setDisable(!esCentimetros);

            if (esCentimetros || esEstandar) txtMedidaUnica.clear();
            if (!esCentimetros) {
                txtAnchoCm.clear();
                txtAltoCm.clear();
            }

            actualizarEstadoBlondaYTapa();
            validarCamposNumericosEnVivo();
        });

        cmbNuevaCategoria.setItems(FXCollections.observableArrayList("Envase de Comida", "Vaso", "Bolsa"));
        cmbNuevaCategoria.valueProperty().addListener((obs, oldVal, cat) -> {
            if (cat == null) return;
            if ("Envase de Comida".equals(cat)) {
                cmbTipoMedida.setItems(FXCollections.observableArrayList(
                        "Onzas (oz)", "Centímetros (cm x cm)", "Número (N°)", "Estándar (Sin número)"
                ));
                chkNuevoPack100.setSelected(false);
                chkNuevoPack100.setDisable(true);
            } else if ("Vaso".equals(cat)) {
                cmbTipoMedida.setItems(FXCollections.observableArrayList("Onzas (oz)"));
                chkNuevoPack100.setSelected(false);
                chkNuevoPack100.setDisable(true);
            } else if ("Bolsa".equals(cat)) {
                cmbTipoMedida.setItems(FXCollections.observableArrayList("Centímetros (cm x cm)", "Kilos (kg)"));
                chkNuevoPack100.setSelected(true);
                chkNuevoPack100.setDisable(false);
            }
            cmbTipoMedida.getSelectionModel().selectFirst();
            actualizarEstadoBlondaYTapa();
        });

        chkNuevoPermiteBlonda.selectedProperty().addListener((obs, oldVal, marcado) -> {
            if (marcado) chkNuevoPermiteTapa.setSelected(false);
            actualizarCampoPrecioExtra();
        });

        chkNuevoPermiteTapa.selectedProperty().addListener((obs, oldVal, marcado) -> {
            if (marcado) chkNuevoPermiteBlonda.setSelected(false);
            actualizarCampoPrecioExtra();
        });

        TextField[] camposNumericos = {
                txtMedidaUnica, txtAnchoCm, txtAltoCm, txtNuevoPrecio, txtNuevoStock, txtNuevoPrecioExtra
        };
        for (TextField campo : camposNumericos) {
            campo.textProperty().addListener((obs, oldVal, newVal) -> validarCamposNumericosEnVivo());
        }

        cmbNuevaCategoria.getSelectionModel().selectFirst();
    }

    private void actualizarEstadoBlondaYTapa() {
        String cat = cmbNuevaCategoria.getValue();
        String unidad = cmbTipoMedida.getValue();

        boolean permitirBlonda = false;
        boolean permitirTapa = false;

        if ("Envase de Comida".equals(cat)) {
            if ("Onzas (oz)".equals(unidad)) {
                permitirTapa = true;
            } else if ("Número (N°)".equals(unidad) || "Centímetros (cm x cm)".equals(unidad)) {
                permitirBlonda = true;
            }
        } else if ("Vaso".equals(cat)) {
            permitirTapa = true;
        }

        chkNuevoPermiteBlonda.setDisable(!permitirBlonda);
        if (!permitirBlonda) chkNuevoPermiteBlonda.setSelected(false);

        chkNuevoPermiteTapa.setDisable(!permitirTapa);
        if (!permitirTapa) chkNuevoPermiteTapa.setSelected(false);

        actualizarCampoPrecioExtra();
    }

    private void actualizarCampoPrecioExtra() {
        boolean tieneExtra = chkNuevoPermiteBlonda.isSelected() || chkNuevoPermiteTapa.isSelected();
        txtNuevoPrecioExtra.setDisable(!tieneExtra);
        if (!tieneExtra) {
            txtNuevoPrecioExtra.setText("0");
        }
    }

    private void validarCamposNumericosEnVivo() {
        String error = "";
        if (!txtMedidaUnica.isDisabled() && !esNumeroValido(txtMedidaUnica.getText())) {
            error = "Aviso: El campo 'Valor (oz/kg/N°)' debe ser un número, no palabras.";
        } else if (!txtAnchoCm.isDisabled() && (!esNumeroValido(txtAnchoCm.getText()) || !esNumeroValido(txtAltoCm.getText()))) {
            error = "Aviso: Las medidas en centímetros deben ser números, no palabras.";
        } else if (!esNumeroValido(txtNuevoPrecio.getText())) {
            error = "Aviso: El precio debe ser un número válido.";
        } else if (!esEnteroValido(txtNuevoStock.getText())) {
            error = "Aviso: El stock debe ser un número entero.";
        } else if (!txtNuevoPrecioExtra.isDisabled() && !esNumeroValido(txtNuevoPrecioExtra.getText())) {
            error = "Aviso: El precio extra debe ser un número válido.";
        }
        lblErrorValidacion.setText(error);
    }

    private boolean esNumeroValido(String texto) {
        if (texto == null || texto.trim().isEmpty()) return true;
        try {
            double valor = Double.parseDouble(texto.trim());
            return Double.isFinite(valor) && valor >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean esEnteroValido(String texto) {
        if (texto == null || texto.trim().isEmpty()) return true;
        try {
            return Integer.parseInt(texto.trim()) >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean estaVacio(TextField campo) {
        return campo == null || campo.getText() == null || campo.getText().trim().isEmpty();
    }

    @FXML
    private void agregarProducto() {
        if (repository == null) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de inicialización",
                    "No se recibió la instancia del repositorio de productos.");
            return;
        }
        try {
            String cat = cmbNuevaCategoria.getValue();
            String subtipo = txtNuevoSubtipo.getText().trim();
            String nombre = txtNuevoNombre.getText().trim();
            String material = txtNuevoMaterial.getText().trim();

            if (cat == null || subtipo.isEmpty() || nombre.isEmpty() || material.isEmpty()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Campos incompletos",
                        "Complete Categoría, Tipo, Descripción y Material.");
                return;
            }

            if (estaVacio(txtNuevoPrecio) || estaVacio(txtNuevoStock)) {
                mostrarAlerta(Alert.AlertType.WARNING, "Campos numéricos requeridos",
                        "Debe ingresar Precio ($) y Stock.");
                return;
            }

            String unidad = cmbTipoMedida.getValue();
            String medidaFinal;
            if ("Centímetros (cm x cm)".equals(unidad)) {
                if (estaVacio(txtAnchoCm) || estaVacio(txtAltoCm)) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Medidas incompletas",
                            "Ingrese el ancho y el alto en centímetros.");
                    return;
                }
                double ancho = Double.parseDouble(txtAnchoCm.getText().trim());
                double alto = Double.parseDouble(txtAltoCm.getText().trim());
                if (ancho <= 0 || alto <= 0) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Medidas inválidas",
                            "El ancho y el alto deben ser mayores a 0.");
                    return;
                }
                medidaFinal = formatearNum(ancho) + "x" + formatearNum(alto) + " cm";
            } else if ("Onzas (oz)".equals(unidad)) {
                if (estaVacio(txtMedidaUnica)) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Medida incompleta",
                            "Ingrese el valor en onzas (oz).");
                    return;
                }
                double oz = Double.parseDouble(txtMedidaUnica.getText().trim());
                if (oz <= 0) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Medida inválida",
                            "Las onzas deben ser mayores a 0.");
                    return;
                }
                medidaFinal = formatearNum(oz) + " oz";
            } else if ("Kilos (kg)".equals(unidad)) {
                if (estaVacio(txtMedidaUnica)) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Medida incompleta",
                            "Ingrese el valor en kilos (kg).");
                    return;
                }
                double kg = Double.parseDouble(txtMedidaUnica.getText().trim());
                if (kg <= 0) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Medida inválida",
                            "Los kilos deben ser mayores a 0.");
                    return;
                }
                medidaFinal = formatearNum(kg) + " kg";
            } else if ("Número (N°)".equals(unidad)) {
                if (estaVacio(txtMedidaUnica)) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Medida incompleta",
                            "Ingrese el número (N°).");
                    return;
                }
                int num = Integer.parseInt(txtMedidaUnica.getText().trim());
                if (num <= 0) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Medida inválida",
                            "El número (N°) debe ser mayor a 0.");
                    return;
                }
                medidaFinal = "N° " + num;
            } else {
                medidaFinal = "Estándar";
            }

            double precio = Double.parseDouble(txtNuevoPrecio.getText().trim());
            int stock = Integer.parseInt(txtNuevoStock.getText().trim());
            if (precio < 0 || stock < 0) {
                mostrarAlerta(Alert.AlertType.WARNING, "Valores inválidos",
                        "El precio y el stock no pueden ser negativos.");
                return;
            }

            boolean permiteExtra = chkNuevoPermiteBlonda.isSelected() || chkNuevoPermiteTapa.isSelected();
            double precioExtra = 0.0;
            if (permiteExtra) {
                if (estaVacio(txtNuevoPrecioExtra)) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Precio extra requerido",
                            "Ingrese el precio extra para el adicional seleccionado.");
                    return;
                }
                precioExtra = Double.parseDouble(txtNuevoPrecioExtra.getText().trim());
                if (precioExtra < 0) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Precio extra inválido",
                            "El precio extra no puede ser negativo.");
                    return;
                }
            }

            boolean pack100 = chkNuevoPack100.isSelected();

            Producto nuevo;
            if ("Envase de Comida".equals(cat)) {
                nuevo = new EnvaseComida(0, nombre, material, medidaFinal, precio, stock, subtipo, permiteExtra, precioExtra);
            } else if ("Vaso".equals(cat)) {
                nuevo = new Vaso(0, nombre, material, medidaFinal, precio, stock, subtipo, precioExtra);
            } else {
                nuevo = new Bolsa(0, nombre, material, medidaFinal, precio, stock, subtipo, pack100);
            }

            if (repository.agregarProducto(nuevo)) {
                productoGuardado = true;
                mostrarAlerta(Alert.AlertType.INFORMATION, "Guardado", "Producto agregado correctamente al catálogo.");
                cerrarVentana();
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "No guardado", "No se pudo insertar el registro en la base de datos.");
            }

        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "solo deben ser numeros",
                    "Verifique que las medidas, el precio, el stock y el precio extra contengan números no palabras.");
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar", e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) cmbNuevaCategoria.getScene().getWindow();
        stage.close();
    }

    private String formatearNum(double valor) {
        return (valor % 1 == 0) ? String.valueOf((int) valor) : String.valueOf(valor);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}