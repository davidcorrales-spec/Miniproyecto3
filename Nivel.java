package com.univalle.memoria.model;

public enum Nivel {
    FACIL("Fácil", 2, 4),
    INTERMEDIO("Intermedio", 4, 4),
    AVANZADO("Avanzado", 4, 6);

    private final String nombre;
    private final int filas;
    private final int columnas;

    Nivel(String nombre, int filas, int columnas) {
        this.nombre = nombre;
        this.filas = filas;
        this.columnas = columnas;
    }

    public String getNombre() { return nombre; }
    public int getFilas() { return filas; }
    public int getColumnas() { return columnas; }
    public int getTotalBloques() { return filas * columnas; }
    public int getTotalParejas() { return getTotalBloques() / 2; }

    @Override
    public String toString() {
        return nombre; // Útil para mostrar directamente en el ComboBox de JavaFX
    }
}