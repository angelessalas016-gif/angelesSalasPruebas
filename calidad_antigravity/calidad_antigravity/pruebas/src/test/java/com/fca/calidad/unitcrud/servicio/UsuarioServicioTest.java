package com.fca.calidad.unitcrud.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import com.fca.calidad.unitcrud.dao.IDAOUsuario;
import com.fca.calidad.unitcrud.modelo.Usuario;

public class UsuarioServicioTest {

    private IDAOUsuario dao;
    private UsuarioServicio servicio;
    private HashMap<Integer, Usuario> baseDatos;
    private int secuenciaId;

    @BeforeEach
    public void setUp() {
        baseDatos = new HashMap<>();
        secuenciaId = 1;
        dao = mock(IDAOUsuario.class);
        configurarMockBaseDatos();
        servicio = new UsuarioServicio(dao);
    }

    /**
     * Simula las operaciones CRUD del DAO sobre un HashMap en memoria
     * utilizando la estructura when(...).thenAnswer(...).
     */
    private void configurarMockBaseDatos() {
        when(dao.findUserByEmail(anyString())).thenAnswer(new Answer<Usuario>() {
            @Override
            public Usuario answer(InvocationOnMock invocation) {
                String email = invocation.getArgument(0);
                for (Usuario usuario : baseDatos.values()) {
                    if (usuario.getEmail().equals(email)) {
                        return usuario;
                    }
                }
                return null;
            }
        });

        when(dao.save(any(Usuario.class))).thenAnswer(new Answer<Integer>() {
            @Override
            public Integer answer(InvocationOnMock invocation) {
                Usuario u = invocation.getArgument(0);
                int idGenerado = secuenciaId++;
                Usuario guardado = new Usuario(u.getNombre(), u.getEmail(), u.getPassword(), idGenerado);
                baseDatos.put(idGenerado, guardado);
                return idGenerado;
            }
        });

        when(dao.findAll()).thenAnswer(new Answer<List<Usuario>>() {
            @Override
            public List<Usuario> answer(InvocationOnMock invocation) {
                return new ArrayList<>(baseDatos.values());
            }
        });

        when(dao.findById(anyInt())).thenAnswer(new Answer<Usuario>() {
            @Override
            public Usuario answer(InvocationOnMock invocation) {
                int id = invocation.getArgument(0);
                return baseDatos.get(id);
            }
        });

        when(dao.update(any(Usuario.class))).thenAnswer(new Answer<Usuario>() {
            @Override
            public Usuario answer(InvocationOnMock invocation) {
                Usuario u = invocation.getArgument(0);
                baseDatos.put(u.getId(), u);
                return baseDatos.get(u.getId());
            }
        });

        when(dao.deleteById(anyInt())).thenAnswer(new Answer<Boolean>() {
            @Override
            public Boolean answer(InvocationOnMock invocation) {
                int id = invocation.getArgument(0);
                return baseDatos.remove(id) != null;
            }
        });
    }

    // ================= CREATE USER =================
    // Intentamos crear un usario con el mismo email de uno que ya existe
    @Test
    public void testCreateUserCaminoFeliz() {
        String nombre = "Ana Lopez";
        String email = "ana@correo.com";
        String password = "password12";

        Usuario resultado = servicio.createUser(nombre, email, password);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1);
        assertThat(resultado.getNombre()).isEqualTo(nombre);
        assertThat(resultado.getEmail()).isEqualTo(email);
        assertThat(resultado.getPassword()).isEqualTo(password);

        assertThat(baseDatos).hasSize(1);
        assertThat(baseDatos.get(1).getEmail()).isEqualTo(email);
        verify(dao).findUserByEmail(email);
        verify(dao).save(any(Usuario.class));
    }

    @Test
    public void testCreateUserEmailYaExistenteRetornaExistenteSinDuplicar() {
        Usuario existente = new Usuario("Ana Original", "ana@correo.com", "password12", 1);
        baseDatos.put(1, existente);
        secuenciaId = 2;

        Usuario resultado = servicio.createUser("Ana Nueva", "ana@correo.com", "otraClave99");

        assertThat(resultado).isSameAs(existente);
        assertThat(resultado.getNombre()).isEqualTo("Ana Original");
        assertThat(baseDatos).hasSize(1);
        verify(dao).findUserByEmail("ana@correo.com");
        verify(dao, never()).save(any(Usuario.class));
    }

    @Test
    public void testCreateUserNombreNuloOVacioRetornaNull() {
        assertThat(servicio.createUser(null, "ana@correo.com", "password12")).isNull();
        assertThat(servicio.createUser("", "ana@correo.com", "password12")).isNull();
        assertThat(servicio.createUser("   ", "ana@correo.com", "password12")).isNull();

        assertThat(baseDatos).isEmpty();
        verifyNoInteractions(dao);
    }

    @Test
    public void testCreateUserEmailInvalidoRetornaNull() {
        assertThat(servicio.createUser("Ana", null, "password12")).isNull();
        assertThat(servicio.createUser("Ana", "correo-sin-arroba.com", "password12")).isNull();

        assertThat(baseDatos).isEmpty();
        verifyNoInteractions(dao);
    }

    @Test
    public void testCreateUserPasswordFueraDeLongitudRetornaNull() {
        assertThat(servicio.createUser("Ana", "ana@correo.com", null)).isNull();
        assertThat(servicio.createUser("Ana", "ana@correo.com", "1234567")).isNull();
        assertThat(servicio.createUser("Ana", "ana@correo.com", "12345678901234567")).isNull();

        assertThat(baseDatos).isEmpty();
        verifyNoInteractions(dao);
    }

    @Test
    public void testCreateUserPasswordEnLimitesPermitidos() {
        Usuario u8 = servicio.createUser("User Ocho", "ocho@correo.com", "12345678");
        Usuario u16 = servicio.createUser("User Dieciseis", "dieciseis@correo.com", "1234567890123456");

        assertThat(u8).isNotNull();
        assertThat(u8.getId()).isEqualTo(1);
        assertThat(u16).isNotNull();
        assertThat(u16.getId()).isEqualTo(2);
        assertThat(baseDatos).hasSize(2);
    }

    // ================= FIND ALL USERS =================
    // camino feliz de find all users
    @Test
    public void testFindAllUsersCaminoFeliz() {
        servicio.createUser("Ana", "ana@correo.com", "password12");
        servicio.createUser("Luis", "luis@correo.com", "password34");
        servicio.createUser("Maria", "maria@correo.com", "password56");

        List<Usuario> usuarios = servicio.findAllUsers();

        assertThat(usuarios).hasSize(3);
        assertThat(usuarios).extracting(Usuario::getEmail)
                .containsExactlyInAnyOrder("ana@correo.com", "luis@correo.com", "maria@correo.com");
        verify(dao).findAll();
    }

    @Test
    public void testFindAllUsersBaseVacia() {
        List<Usuario> usuarios = servicio.findAllUsers();

        assertThat(usuarios).isNotNull().isEmpty();
    }

    @Test
    public void testFindAllUsersCuandoDaoRetornaNull() {
        when(dao.findAll()).thenAnswer(new Answer<List<Usuario>>() {
            @Override
            public List<Usuario> answer(InvocationOnMock invocation) {
                return null;
            }
        });

        List<Usuario> usuarios = servicio.findAllUsers();

        assertThat(usuarios).isNotNull().isEmpty();
    }

    // ================= FIND BY EMAIL & ID =================

    @Test
    public void testFindUserByEmailCaminoFeliz() {
        servicio.createUser("Ana", "ana@correo.com", "password12");
        Usuario luis = servicio.createUser("Luis", "luis@correo.com", "password34");
        servicio.createUser("Maria", "maria@correo.com", "password56");

        Usuario encontrado = servicio.findUserByEmail("luis@correo.com");

        assertThat(encontrado).isNotNull();
        assertThat(encontrado.getId()).isEqualTo(luis.getId());
        assertThat(encontrado.getNombre()).isEqualTo("Luis");
        assertThat(encontrado.getEmail()).isEqualTo("luis@correo.com");
        // createUser ya invocó findUserByEmail internamente para validar duplicados,
        // por eso usamos times(2): 1 de createUser + 1 de findUserByEmail explícito
        verify(dao, org.mockito.Mockito.times(2)).findUserByEmail("luis@correo.com");
    }

    @Test
    public void testFindUserByEmailNoExistenteRetornaNull() {
        servicio.createUser("Ana", "ana@correo.com", "password12");

        Usuario noEncontrado = servicio.findUserByEmail("nadie@correo.com");

        assertThat(noEncontrado).isNull();
        verify(dao).findUserByEmail("nadie@correo.com");
    }

    @Test
    public void testFindUserByIdCaminoFeliz() {
        servicio.createUser("Ana", "ana@correo.com", "password12");
        Usuario luis = servicio.createUser("Luis", "luis@correo.com", "password34");
        servicio.createUser("Maria", "maria@correo.com", "password56");

        Usuario encontrado = servicio.findUserById(luis.getId());

        assertThat(encontrado).isNotNull();
        assertThat(encontrado.getId()).isEqualTo(luis.getId());
        assertThat(encontrado.getNombre()).isEqualTo("Luis");
        assertThat(encontrado.getEmail()).isEqualTo("luis@correo.com");
        verify(dao).findById(luis.getId());
    }

    @Test
    public void testFindUserByIdInexistenteRetornaNull() {
        servicio.createUser("Ana", "ana@correo.com", "password12");

        Usuario noEncontrado = servicio.findUserById(99);

        assertThat(noEncontrado).isNull();
        verify(dao).findById(99);
    }

    // ================= UPDATE USER =================
    // Camino feliz de update
    @Test
    public void testUpdateUserCaminoFeliz() {
        Usuario creado = servicio.createUser("Ana", "ana@correo.com", "password12");
        Usuario datosNuevos = new Usuario("Ana Actualizada", "ana@correo.com", "nuevaClave9", creado.getId());

        Usuario actualizado = servicio.updateUser(datosNuevos);

        assertThat(actualizado).isNotNull();
        assertThat(actualizado.getId()).isEqualTo(creado.getId());
        assertThat(actualizado.getNombre()).isEqualTo("Ana Actualizada");
        assertThat(actualizado.getPassword()).isEqualTo("nuevaClave9");

        Usuario enBaseDatos = baseDatos.get(creado.getId());
        assertThat(enBaseDatos).isNotNull();
        assertThat(enBaseDatos.getNombre()).isEqualTo("Ana Actualizada");
        assertThat(enBaseDatos.getPassword()).isEqualTo("nuevaClave9");
        assertThat(enBaseDatos.getEmail()).isEqualTo("ana@correo.com");

        verify(dao).findById(creado.getId());
        verify(dao).update(any(Usuario.class));
    }

    // otras pruebas de update no felices
    @Test
    public void testUpdateUserSoloNombreCuandoPasswordEsInvalida() {
        Usuario creado = servicio.createUser("Ana", "ana@correo.com", "password12");
        Usuario datosNuevos = new Usuario("Ana Renombrada", "ana@correo.com", "corta", creado.getId());

        Usuario actualizado = servicio.updateUser(datosNuevos);

        assertThat(actualizado.getNombre()).isEqualTo("Ana Renombrada");
        assertThat(actualizado.getPassword()).isEqualTo("password12");
    }

    @Test
    public void testUpdateUserSoloPasswordCuandoNombreEsVacioONulo() {
        Usuario creado = servicio.createUser("Ana", "ana@correo.com", "password12");
        Usuario datosNuevos = new Usuario("   ", "ana@correo.com", "claveValida1", creado.getId());

        Usuario actualizado = servicio.updateUser(datosNuevos);

        assertThat(actualizado.getNombre()).isEqualTo("Ana");
        assertThat(actualizado.getPassword()).isEqualTo("claveValida1");

        Usuario datosNombreNulo = new Usuario(null, "ana@correo.com", "otraValida2", creado.getId());
        Usuario actualizadoNulo = servicio.updateUser(datosNombreNulo);

        assertThat(actualizadoNulo.getNombre()).isEqualTo("Ana");
        assertThat(actualizadoNulo.getPassword()).isEqualTo("otraValida2");
    }

    // Camino no feliz de update
    @Test
    public void testUpdateUserInexistenteLanzaIllegalArgumentException() {
        Usuario inexistente = new Usuario("Fantasma", "ghost@correo.com", "password12", 99);

        assertThatThrownBy(() -> servicio.updateUser(inexistente))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("No existe un usuario con id: 99");

        assertThat(baseDatos).isEmpty();
        verify(dao).findById(99);
        verify(dao, never()).update(any(Usuario.class));
    }

    // ================= DELETE USER =================

    @Test
    public void testDeleteUserCaminoFeliz() {
        Usuario u1 = servicio.createUser("Ana", "ana@correo.com", "password12");
        Usuario u2 = servicio.createUser("Luis", "luis@correo.com", "password34");
        assertThat(baseDatos).hasSize(2);

        boolean eliminado = servicio.deleteUser(u1.getId());

        assertThat(eliminado).isTrue();
        assertThat(baseDatos).hasSize(1);
        assertThat(baseDatos).doesNotContainKey(u1.getId());
        assertThat(baseDatos).containsKey(u2.getId());
        verify(dao).findById(u1.getId());
        verify(dao).deleteById(u1.getId());
    }

    // Camino no feliz de delete
    @Test
    public void testDeleteUserInexistenteRetornaFalse() {
        servicio.createUser("Ana", "ana@correo.com", "password12");
        servicio.createUser("Luis", "luis@correo.com", "password34");
        assertThat(baseDatos).hasSize(2);

        boolean eliminado = servicio.deleteUser(99);

        assertThat(eliminado).isFalse();
        assertThat(baseDatos).hasSize(2);
        verify(dao).findById(99);
        verify(dao, never()).deleteById(anyInt());
    }
}
