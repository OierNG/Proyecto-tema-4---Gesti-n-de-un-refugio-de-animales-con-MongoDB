package org.example.service;

import org.example.exception.RefugioException;
import org.example.exception.ValidacionException;
import org.example.model.Usuario;
import org.example.repository.SesionRepository;
import org.example.repository.UsuarioRepository;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;

// Alta de usuarios, login y registro de sesiones
public class UsuarioService {

    public static final String PATRON_NOMBRE = "[a-zA-Z0-9_]{3,20}";
    public static final int LONGITUD_MINIMA = 6;

    // PBKDF2: aplica el hash muchas veces para que probar contraseñas por fuerza bruta sea lento
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACIONES = 65536;
    private static final int BITS_HASH = 256;

    private final UsuarioRepository repository;
    private final SesionRepository sesionRepository;

    public UsuarioService(UsuarioRepository repository, SesionRepository sesionRepository) {
        this.repository = repository;
        this.sesionRepository = sesionRepository;
    }

    public boolean hayUsuarios() {
        return !repository.cargar().isEmpty();
    }

    public List<Usuario> listar() {
        return repository.cargar();
    }

    public void crear(String nombre, char[] contrasena) {
        if (nombre == null || !nombre.matches(PATRON_NOMBRE)) {
            throw new ValidacionException("Nombre de usuario no válido: de 3 a 20 letras, números o _.");
        }
        validarContrasena(contrasena);
        List<Usuario> usuarios = repository.cargar();
        if (buscar(usuarios, nombre).isPresent()) {
            throw new ValidacionException("Ya existe el usuario " + nombre + ".");
        }
        byte[] salt = nuevoSalt();
        usuarios.add(new Usuario(nombre, salt, hash(contrasena, salt)));
        repository.guardar(usuarios);
    }

    // Se registra tanto el acceso correcto como el fallido. Si es correcto devuelve el usuario
    public Optional<Usuario> iniciarSesion(String nombre, char[] contrasena) {
        Optional<Usuario> usuario = buscar(repository.cargar(), nombre).filter(u -> comprobar(u, contrasena));
        if (usuario.isPresent()) {
            sesionRepository.registrar(usuario.get().getNombre(), "INICIO DE SESIÓN");
        } else {
            sesionRepository.registrar(nombre, "INTENTO FALLIDO");
        }
        return usuario;
    }

    public void cerrarSesion(String nombre) {
        sesionRepository.registrar(nombre, "CIERRE DE SESIÓN");
    }

    public void cambiarContrasena(String nombre, char[] actual, char[] nueva) {
        List<Usuario> usuarios = repository.cargar();
        Usuario usuario = buscar(usuarios, nombre)
                .orElseThrow(() -> new ValidacionException("No existe el usuario " + nombre + "."));
        if (!comprobar(usuario, actual)) {
            throw new ValidacionException("La contraseña actual no es correcta.");
        }
        validarContrasena(nueva);
        byte[] salt = nuevoSalt();
        usuario.cambiarCredenciales(salt, hash(nueva, salt));
        repository.guardar(usuarios);
        sesionRepository.registrar(nombre, "CAMBIO DE CONTRASEÑA");
    }

    public List<String> registroSesiones() {
        return sesionRepository.leerTodas();
    }

    private static Optional<Usuario> buscar(List<Usuario> usuarios, String nombre) {
        return usuarios.stream().filter(u -> u.getNombre().equalsIgnoreCase(nombre)).findFirst();
    }

    private static void validarContrasena(char[] contrasena) {
        if (contrasena == null || contrasena.length < LONGITUD_MINIMA) {
            throw new ValidacionException("La contraseña debe tener al menos " + LONGITUD_MINIMA + " caracteres.");
        }
    }

    // Se vuelve a calcular el hash con el salt guardado y se compara con el guardado
    private static boolean comprobar(Usuario usuario, char[] contrasena) {
        return MessageDigest.isEqual(usuario.getHash(), hash(contrasena, usuario.getSalt()));
    }

    // Salt aleatorio: dos usuarios con la misma contraseña tienen hashes distintos
    private static byte[] nuevoSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    private static byte[] hash(char[] contrasena, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(contrasena, salt, ITERACIONES, BITS_HASH);
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new RefugioException("No se pudo calcular el hash de la contraseña.", e);
        }
    }
}
