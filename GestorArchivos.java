package com.univalle.memoria.persistence;

import com.univalle.memoria.model.Partida;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class GestorArchivos {
    private static final String RUTA_ARCHIVO = "partida_guardada.bin";

    public static void guardarPartida(Partida partida) throws PartidaException {
        if (partida == null || !partida.puedeGuardarse()) {
            throw new PartidaException("La partida no está en un estado válido para guardarse.");
        }

        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(RUTA_ARCHIVO)))) {
            oos.writeObject(partida);
            oos.flush();
        } catch (IOException e) {
            throw new PartidaException("Error al guardar la partida en el archivo.", e);
        }
    }

    public static Partida cargarPartida() throws PartidaException {
        Path path = Path.of(RUTA_ARCHIVO);

        if (!Files.exists(path)) {
            throw new PartidaException("No hay una partida guardada");
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(RUTA_ARCHIVO)))) {
            
            Object objetoLeido = ois.readObject();

            // Comprobar el tipo del objeto recuperado antes de usarlo
            if (!(objetoLeido instanceof Partida partidaRecuperada)) {
                throw new PartidaException("El archivo guardado no contiene una partida válida.");
            }

            // Validar que los datos internos no estén corruptos
            if (!partidaRecuperada.esEstadoValido()) {
                throw new PartidaException("El estado de la partida guardada está corrupto o incompleto.");
            }

            return partidaRecuperada;

        } catch (ClassNotFoundException | InvalidClassException | StreamCorruptedException | EOFException e) {
            throw new PartidaException("El archivo guardado es inválido o está dañado.", e);
        } catch (IOException e) {
            throw new PartidaException("Error al leer el archivo de partida guardada.", e);
        }
    }
}