package model;

public class Vaso extends Producto {
    private String tipoVaso;
    private double precioTapa;

    public Vaso(int id, String nombre, String material, String medidaCapacidad,
                double precioBase, int stock, String tipoVaso, double precioTapa) {
        super(id, nombre, material, medidaCapacidad, precioBase, stock);
        this.tipoVaso = tipoVaso;
        this.precioTapa = precioTapa;
    }

    @Override
    public double calcularTotal(int cantidadPaquetes25) throws ReglaNegocioException {
        validarCantidadYStock(cantidadPaquetes25, "Debe pedir al menos 1 paquete de 25 vasos.");
        return getPrecioBase() * cantidadPaquetes25;
    }

    @Override
    public double calcularTotal(int cantidadPaquetes25, boolean incluyeTapa) throws ReglaNegocioException {
        validarCantidadYStock(cantidadPaquetes25, "Debe pedir al menos 1 paquete de 25 vasos.");
        double precioPack = getPrecioBase();
        if (incluyeTapa && precioTapa > 0) {
            precioPack += precioTapa;
        }
        return precioPack * cantidadPaquetes25;
    }

    @Override public String getCategoria() { return "Vaso"; }
    @Override public String getSubtipo() { return tipoVaso; }
    @Override public boolean isPermiteExtra() { return precioTapa > 0; }
    @Override public double getPrecioExtra() { return precioTapa; }
    @Override public boolean isVentaPorPaquete100() { return false; }
}
