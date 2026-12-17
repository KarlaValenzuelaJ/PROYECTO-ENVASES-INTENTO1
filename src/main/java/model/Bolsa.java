package model;

public class Bolsa extends Producto {
    private String tipoBolsa;
    private boolean ventaPorPaquete100;

    public Bolsa(int id, String nombre, String material, String medidaCapacidad,
                 double precioBase, int stock, String tipoBolsa, boolean ventaPorPaquete100) {
        super(id, nombre, material, medidaCapacidad, precioBase, stock);
        this.tipoBolsa = tipoBolsa;
        this.ventaPorPaquete100 = ventaPorPaquete100;
    }

    @Override
    public double calcularTotal(int cantidadPacks100) throws ReglaNegocioException {
        validarCantidadYStock(cantidadPacks100, "La venta mínima es de 1 paquete de 100 bolsas.");
        return getPrecioBase() * cantidadPacks100;
    }

    @Override
    public double calcularTotal(int cantidadPacks100, boolean incluirExtra) throws ReglaNegocioException {
        validarCantidadYStock(cantidadPacks100, "La venta mínima es de 1 paquete de 100 bolsas.");
        if (incluirExtra) {
            throw new ReglaNegocioException("Las bolsas no admiten adicionales extra.");
        }
        return getPrecioBase() * cantidadPacks100;
    }

    @Override public String getCategoria() { return "Bolsa"; }
    @Override public String getSubtipo() { return tipoBolsa; }
    @Override public boolean isPermiteExtra() { return false; }
    @Override public double getPrecioExtra() { return 0.0; }
    @Override public boolean isVentaPorPaquete100() { return ventaPorPaquete100; }
}