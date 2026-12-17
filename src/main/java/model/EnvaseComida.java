package model;

public class EnvaseComida extends Producto {
    private String tipoEnvase;
    private boolean permiteBlonda;
    private double precioBlonda;

    public EnvaseComida(int id, String nombre, String material, String medidaCapacidad,
                        double precioBase, int stock, String tipoEnvase,
                        boolean permiteBlonda, double precioBlonda) {
        super(id, nombre, material, medidaCapacidad, precioBase, stock);
        this.tipoEnvase = tipoEnvase;
        this.permiteBlonda = permiteBlonda;
        this.precioBlonda = precioBlonda;
    }

    @Override
    public double calcularTotal(int cantidad) throws ReglaNegocioException {
        validarCantidadYStock(cantidad, "La cantidad debe ser mayor a 0.");
        double subtotal = getPrecioBase() * cantidad;
        if (cantidad > 100) {
            subtotal *= 0.85;
        }
        return subtotal;
    }

    @Override
    public double calcularTotal(int cantidad, boolean incluyeBlonda) throws ReglaNegocioException {
        validarCantidadYStock(cantidad, "La cantidad debe ser mayor a 0.");
        double unitario = getPrecioBase();
        if (incluyeBlonda && permiteBlonda) {
            unitario += precioBlonda;
        }
        double subtotal = unitario * cantidad;
        if (cantidad > 100) {
            subtotal *= 0.85;
        }
        return subtotal;
    }

    @Override public String getCategoria() { return "Envase de Comida"; }
    @Override public String getSubtipo() { return tipoEnvase; }
    @Override public boolean isPermiteExtra() { return permiteBlonda; }
    @Override public double getPrecioExtra() { return precioBlonda; }
    @Override public boolean isVentaPorPaquete100() { return false; }
}