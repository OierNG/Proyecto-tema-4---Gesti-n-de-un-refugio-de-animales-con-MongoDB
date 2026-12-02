package org.example.model;

// La contraseña nunca se guarda: solo su hash y el salt con el que se calculó
public class Usuario {

    private final String nombre;
    private byte[] salt;
    private byte[] hash;

    public Usuario(String nombre, byte[] salt, byte[] hash) {
        this.nombre = nombre;
        this.salt = salt;
        this.hash = hash;
    }

    public String getNombre() { return nombre; }

    public byte[] getSalt() { return salt; }

    public byte[] getHash() { return hash; }

    public void cambiarCredenciales(byte[] salt, byte[] hash) {
        this.salt = salt;
        this.hash = hash;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
