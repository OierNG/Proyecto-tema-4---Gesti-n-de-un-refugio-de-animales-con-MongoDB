package org.example.repository;

import org.example.exception.RefugioException;
import org.example.model.Usuario;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Usuarios en un fichero binario: número de usuarios y, por cada uno, nombre + salt + hash
public class UsuarioRepository {

    private final Path fichero;

    public UsuarioRepository() {
        this(Path.of("datos", "usuarios.dat"));
    }

    // Los tests usan un fichero en una carpeta temporal
    public UsuarioRepository(Path fichero) {
        this.fichero = fichero;
    }

    public List<Usuario> cargar() {
        List<Usuario> usuarios = new ArrayList<>();
        if (!Files.exists(fichero)) {
            return usuarios;
        }
        try (DataInputStream entrada = new DataInputStream(new FileInputStream(fichero.toFile()))) {
            int total = entrada.readInt();
            for (int i = 0; i < total; i++) {
                String nombre = entrada.readUTF();
                byte[] salt = leerBytes(entrada);
                byte[] hash = leerBytes(entrada);
                usuarios.add(new Usuario(nombre, salt, hash));
            }
        } catch (EOFException e) {
            throw new RefugioException("El fichero de usuarios está dañado: " + fichero.toAbsolutePath(), e);
        } catch (IOException e) {
            throw new RefugioException("No se pudo leer el fichero de usuarios.", e);
        }
        return usuarios;
    }

    // Se reescribe el fichero entero: son pocos usuarios
    public void guardar(List<Usuario> usuarios) {
        try {
            Files.createDirectories(fichero.toAbsolutePath().getParent());
            try (DataOutputStream salida = new DataOutputStream(new FileOutputStream(fichero.toFile()))) {
                salida.writeInt(usuarios.size());
                for (Usuario usuario : usuarios) {
                    salida.writeUTF(usuario.getNombre());
                    escribirBytes(salida, usuario.getSalt());
                    escribirBytes(salida, usuario.getHash());
                }
            }
        } catch (IOException e) {
            throw new RefugioException("No se pudo guardar el fichero de usuarios.", e);
        }
    }

    // Primero la longitud y luego los bytes, para saber cuántos leer
    private static void escribirBytes(DataOutputStream salida, byte[] bytes) throws IOException {
        salida.writeInt(bytes.length);
        salida.write(bytes);
    }

    private static byte[] leerBytes(DataInputStream entrada) throws IOException {
        int longitud = entrada.readInt();
        if (longitud < 0 || longitud > 1024) {
            throw new EOFException("Longitud no válida");
        }
        byte[] bytes = new byte[longitud];
        entrada.readFully(bytes);
        return bytes;
    }
}
