package com.fca.calidad;

import com.fca.calidad.unitcrud.dao.DAOUsuarioMySQL;
import com.fca.calidad.unitcrud.modelo.Usuario;
import com.fca.calidad.unitcrud.servicio.UsuarioServicio;

/**
 * Conexión a calidadSoftware2026 e inserción de un usuario.
 */
public class App {
    public static void main(String[] args) {
        DAOUsuarioMySQL dao = new DAOUsuarioMySQL();
        UsuarioServicio servicio = new UsuarioServicio(dao);

        String nombre = "Angeles Salas";
        String email = "Angeles@correo.com";
        String password = "segura123";

        System.out.println("Intentando crear usuario: " + email);
        Usuario creado = servicio.createUser(nombre, email, password);

        if (creado != null) {
            System.out.println("Usuario creado exitosamente:");
            System.out.println("  ID       : " + creado.getId());
            System.out.println("  Nombre   : " + creado.getNombre());
            System.out.println("  Email    : " + creado.getEmail());
        } else {
            System.out.println("No se pudo crear el usuario (validación fallida o email ya existe).");
        }

        dao.cerrarConexion();
        System.out.println("Conexión cerrada.");
    }
}
