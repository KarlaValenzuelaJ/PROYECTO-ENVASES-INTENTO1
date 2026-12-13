package model;

public abstract class Producto implements Cotizable {
    private int id;
    private String nombre;
    private String material;
    private String medidaCapacidad;
    private double precioBase;
    private int stock;

    public Producto(int id, String nombre, String material, String medidaCapacidad, double precioBase, int stock) {
        this.id = id;
        this.nombre = nombre;
        this.material = material;
        this.medidaCapacidad = medidaCapacidad;
        this.precioBase = precioBase;
        this.stock = stock;
    }

    @Override
    public double calcularTotal(int cantidad) throws ReglaNegocioException {
        return calcularTotal(cantidad, false);
    }

    public abstract String getCategoria();
    public abstract String getSubtipo();
    public abstract boolean isPermiteExtra();
    public abstract double getPrecioExtra();
    public abstract boolean isVentaPorPaquete100();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }
    public String getMedidaCapacidad() { return medidaCapacidad; }
    public void setMedidaCapacidad(String medidaCapacidad) { this.medidaCapacidad = medidaCapacidad; }
    public double getPrecioBase() { return precioBase; }
    public void setPrecioBase(double precioBase) { this.precioBase = precioBase; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    @Override
    public String toString() {
        return nombre + " (" + medidaCapacidad + ") - Stock: " + stock;
    }
}
