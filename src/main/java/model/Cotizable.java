package model;

public interface Cotizable {
    double calcularTotal(int cantidad) throws ReglaNegocioException;
    double calcularTotal(int cantidad, boolean incluirExtra) throws ReglaNegocioException; // Sobrecarga (IE 1.2.1)
}

