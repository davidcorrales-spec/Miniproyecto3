package com.univalle.memoria.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Partida implements Serializable {
    private static final long serialVersionUID = 1L;

    // Banco de 12 símbolos distintos (suficientes para el nivel Avanzado de 12 parejas)
    private static final List<String> SIMBOLOS_BASE = List.of(
        "★", "♦", "♣", "♠", "♥", "☀",
        "☾", "⚡", "❄", "✿", "♫", "⚓"
    );

    private final Nivel nivel;
    private final Bloque[][] tablero;
    private int intentos;
    private int parejasEncontradas;

    // Variables transitorias de control de turno (no se guardan porque solo se permite guardar entre intentos)
    private transient int filaPrimero = -1;
    private transient int colPrimero = -1;
    private transient int filaSegundo = -1;
    private transient int colSegundo = -1;
    private transient boolean bloqueadoPorPausa = false;

    public Partida(Nivel nivel) {
        this.nivel = nivel;
        this.tablero = new Bloque[nivel.getFilas()][nivel.getColumnas()];
        this.intentos = 0;
        this.parejasEncontradas = 0;
        inicializarTablero();
    }

    private void inicializarTablero() {
        int totalParejas = nivel.getTotalParejas();
        List<String> mazo = new ArrayList<>();

        for (int i = 0; i < totalParejas; i++) {
            String simbolo = SIMBOLOS_BASE.get(i);
            mazo.add(simbolo);
            mazo.add(simbolo);
        }

        Collections.shuffle(mazo);

        int idx = 0;
        for (int f = 0; f < nivel.getFilas(); f++) {
            for (int c = 0; c < nivel.getColumnas(); c++) {
                tablero[f][c] = new Bloque(mazo.get(idx++));
            }
        }
    }

    /**
     * Resultado de intentar seleccionar un bloque.
     */
    public enum ResultadoJugada {
        IGNORADA,        // Clic en bloque ya volteado/emparejado o durante pausa
        PRIMER_BLOQUE,   // Se volteó el primer bloque del turno
        PAREJA_ACERTADA, // El segundo bloque coincidió con el primero
        PAREJA_FALLIDA   // El segundo bloque no coincidió (requiere pausa de 1s)
    }

    public ResultadoJugada seleccionarBloque(int fila, int col) {
        if (bloqueadoPorPausa || !esPosicionValida(fila, col)) {
            return ResultadoJugada.IGNORADA;
        }

        Bloque seleccionado = tablero[fila][col];
        // Ignorar si ya está visible o emparejado
        if (!seleccionado.estaOculto()) {
            return ResultadoJugada.IGNORADA;
        }

        seleccionado.setEstado(EstadoBloque.VOLTEADO);

        // Caso 1: Es el primer bloque del turno
        if (filaPrimero == -1) {
            filaPrimero = fila;
            colPrimero = col;
            return ResultadoJugada.PRIMER_BLOQUE;
        }

        // Caso 2: Es el segundo bloque del turno
        filaSegundo = fila;
        colSegundo = col;
        intentos++;

        Bloque primero = tablero[filaPrimero][colPrimero];

        if (primero.getSimbolo().equals(seleccionado.getSimbolo())) {
            primero.setEstado(EstadoBloque.EMPAREJADO);
            seleccionado.setEstado(EstadoBloque.EMPAREJADO);
            parejasEncontradas++;
            limpiarSeleccionTurno();
            return ResultadoJugada.PAREJA_ACERTADA;
        } else {
            bloqueadoPorPausa = true;
            return ResultadoJugada.PAREJA_FALLIDA;
        }
    }

    /**
     * Se llama desde el controlador cuando finaliza la PauseTransition de 1 segundo.
     */
    public void ocultarParejaFallida() {
        if (filaPrimero != -1 && filaSegundo != -1) {
            tablero[filaPrimero][colPrimero].setEstado(EstadoBloque.OCULTO);
            tablero[filaSegundo][colSegundo].setEstado(EstadoBloque.OCULTO);
        }
        limpiarSeleccionTurno();
        bloqueadoPorPausa = false;
    }

    private void limpiarSeleccionTurno() {
        filaPrimero = -1;
        colPrimero = -1;
        filaSegundo = -1;
        colSegundo = -1;
    }

    /**
     * Regla del enunciado: habilitar guardado solo mientras la partida esté en curso
     * y lista para un nuevo intento (sin selección pendiente ni pausa).
     */
    public boolean puedeGuardarse() {
        return !estaTerminada() && filaPrimero == -1 && !bloqueadoPorPausa;
    }

    public boolean estaTerminada() {
        return parejasEncontradas == nivel.getTotalParejas();
    }

    private boolean esPosicionValida(int f, int c) {
        return f >= 0 && f < nivel.getFilas() && c >= 0 && c < nivel.getColumnas();
    }

    // Valida integridad tras deserializar un archivo
    public boolean esEstadoValido() {
        if (nivel == null || tablero == null || intentos < 0 || parejasEncontradas < 0) {
            return false;
        }
        if (tablero.length != nivel.getFilas() || tablero[0].length != nivel.getColumnas()) {
            return false;
        }
        for (Bloque[] fila : tablero) {
            for (Bloque b : fila) {
                if (b == null || b.getSimbolo() == null || b.getEstado() == null) {
                    return false;
                }
            }
        }
        return true;
    }

    // Getters
    public Nivel getNivel() { return nivel; }
    public Bloque getBloque(int fila, int col) { return tablero[fila][col]; }
    public int getIntentos() { return intentos; }
    public int getParejasEncontradas() { return parejasEncontradas; }
    public int getTotalParejas() { return nivel.getTotalParejas(); }
}