package com.fca.calidad.unitcrud.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.util.List;

import org.dbunit.Assertion;
import org.dbunit.DBTestCase;
import org.dbunit.PropertiesBasedJdbcDatabaseTester;
import org.dbunit.database.DatabaseConfig;
import org.dbunit.dataset.IDataSet;
import org.dbunit.dataset.ITable;
import org.dbunit.dataset.filter.DefaultColumnFilter;
import org.dbunit.dataset.xml.FlatXmlDataSetBuilder;
import org.dbunit.ext.mysql.MySqlDataTypeFactory;
import org.dbunit.ext.mysql.MySqlMetadataHandler;
import org.dbunit.operation.DatabaseOperation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fca.calidad.unitcrud.dao.DAOUsuarioMySQL;
import com.fca.calidad.unitcrud.modelo.Usuario;

public class UsuarioServicioIT extends DBTestCase {

    private DAOUsuarioMySQL dao;
    private UsuarioServicio servicio;

    public UsuarioServicioIT() {
        super("UsuarioServicioIT");
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_DRIVER_CLASS, "com.mysql.cj.jdbc.Driver");
        System.setProperty(
                PropertiesBasedJdbcDatabaseTester.DBUNIT_CONNECTION_URL,
                "jdbc:mysql://localhost:3307/calidadSoftware2026?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&nullCatalogMeansCurrent=true");
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_USERNAME, "root");
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_PASSWORD, "123456");
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_SCHEMA, "calidadSoftware2026");
    }

    @Override
    protected void setUpDatabaseConfig(DatabaseConfig config) {
        config.setProperty(DatabaseConfig.PROPERTY_METADATA_HANDLER, new MySqlMetadataHandler());
        config.setProperty(DatabaseConfig.PROPERTY_DATATYPE_FACTORY, new MySqlDataTypeFactory());
        config.setProperty(DatabaseConfig.FEATURE_CASE_SENSITIVE_TABLE_NAMES, true);
    }

    private IDataSet cargarDataSet(String nombreArchivo) throws Exception {
        InputStream stream = getClass().getClassLoader().getResourceAsStream(nombreArchivo);
        assertNotNull(stream, "No se encontró el archivo " + nombreArchivo + " en src/test/resources");
        return new FlatXmlDataSetBuilder().build(stream);
    }

    @Override
    protected IDataSet getDataSet() throws Exception {
        return cargarDataSet("usuario_init.xml");
    }

    @Override
    protected DatabaseOperation getSetUpOperation() throws Exception {
        return DatabaseOperation.CLEAN_INSERT;
    }

    @Override
    protected DatabaseOperation getTearDownOperation() throws Exception {
        return DatabaseOperation.NONE;
    }

    @BeforeEach
    @Override
    protected void setUp() throws Exception {
        super.setUp();
        dao = new DAOUsuarioMySQL();
        servicio = new UsuarioServicio(dao);
    }

    @AfterEach
    @Override
    protected void tearDown() throws Exception {
        if (dao != null) {
            dao.cerrarConexion();
        }
        super.tearDown();
    }

    @Test
    public void testCreateUser() throws Exception {
        Usuario creado = servicio.createUser("Maria Garcia", "maria@correo.com", "password56");

        assertNotNull(creado);
        assertTrue(creado.getId() > 0);
        assertEquals("Maria Garcia", creado.getNombre());
        assertEquals("maria@correo.com", creado.getEmail());

        IDataSet databaseDataSet = getConnection().createDataSet();
        ITable actualTable = DefaultColumnFilter.excludedColumnsTable(
                databaseDataSet.getTable("Usuario"), new String[] { "id" });
        ITable expectedTable = cargarDataSet("usuario_create_expected.xml").getTable("Usuario");

        Assertion.assertEquals(expectedTable, actualTable);
    }

    @Test
    public void testCreateUserEmailExistente() throws Exception {
        Usuario resultado = servicio.createUser("Ana Duplicada", "ana@correo.com", "otraClave99");

        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        assertEquals("Ana Lopez", resultado.getNombre());

        ITable actualTable = getConnection().createDataSet().getTable("Usuario");
        ITable expectedTable = getDataSet().getTable("Usuario");

        Assertion.assertEquals(expectedTable, actualTable);
    }

    @Test
    public void testFindAllUsers() {
        List<Usuario> usuarios = servicio.findAllUsers();

        assertThat(usuarios).hasSize(2);
        assertThat(usuarios).extracting(Usuario::getEmail)
                .containsExactlyInAnyOrder("ana@correo.com", "luis@correo.com");
    }

    @Test
    public void testFindUserByEmail() {
        Usuario encontrado = servicio.findUserByEmail("luis@correo.com");

        assertNotNull(encontrado);
        assertEquals(2, encontrado.getId());
        assertEquals("Luis Perez", encontrado.getNombre());
        assertEquals("luis@correo.com", encontrado.getEmail());
    }

    @Test
    public void testFindUserById() {
        Usuario encontrado = servicio.findUserById(1);

        assertNotNull(encontrado);
        assertEquals(1, encontrado.getId());
        assertEquals("Ana Lopez", encontrado.getNombre());
        assertEquals("ana@correo.com", encontrado.getEmail());
    }

    @Test
    public void testUpdateUser() throws Exception {
        Usuario datosNuevos = new Usuario("Ana Actualizada", "ana@correo.com", "nuevaClave9", 1);

        Usuario actualizado = servicio.updateUser(datosNuevos);

        assertNotNull(actualizado);
        assertEquals("Ana Actualizada", actualizado.getNombre());
        assertEquals("nuevaClave9", actualizado.getPassword());

        ITable actualTable = getConnection().createDataSet().getTable("Usuario");
        ITable expectedTable = cargarDataSet("usuario_update_expected.xml").getTable("Usuario");

        Assertion.assertEquals(expectedTable, actualTable);
    }

    @Test
    public void testDeleteUser() throws Exception {
        boolean eliminado = servicio.deleteUser(1);

        assertTrue(eliminado);

        ITable actualTable = getConnection().createDataSet().getTable("Usuario");
        ITable expectedTable = cargarDataSet("usuario_delete_expected.xml").getTable("Usuario");

        Assertion.assertEquals(expectedTable, actualTable);
    }
}
