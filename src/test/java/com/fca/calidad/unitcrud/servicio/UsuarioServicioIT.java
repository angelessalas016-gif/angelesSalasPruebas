package com.fca.calidad.unitcrud.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.util.Comparator;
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

    /**
     * Compara un Usuario devuelto por el servicio contra una fila de un archivo XML.
     */
    private void compararUsuarioConFila(Usuario usuario, ITable tablaEsperada, int fila) throws Exception {
        assertNotNull(usuario);
        assertEquals(Integer.parseInt(tablaEsperada.getValue(fila, "id").toString()), usuario.getId());
        assertEquals(tablaEsperada.getValue(fila, "nombre"), usuario.getNombre());
        assertEquals(tablaEsperada.getValue(fila, "email"), usuario.getEmail());
        assertEquals(tablaEsperada.getValue(fila, "password"), usuario.getPassword());
    }

    /**
     * Verifica que la tabla Usuario de la base sigue igual que usuario_init.xml
     * (las busquedas no deben modificar datos).
     */
    private void verificarTablaSinCambios() throws Exception {
        ITable actualTable = getConnection().createDataSet().getTable("Usuario");
        ITable expectedTable = getDataSet().getTable("Usuario");
        Assertion.assertEquals(expectedTable, actualTable);
    }

    @Test
    public void testFindAllUsers() throws Exception {
        List<Usuario> usuarios = servicio.findAllUsers();
        usuarios.sort(Comparator.comparingInt(Usuario::getId));

        ITable expectedTable = cargarDataSet("usuario_find_all_expected.xml").getTable("Usuario");

        assertThat(usuarios).hasSize(expectedTable.getRowCount());
        for (int i = 0; i < expectedTable.getRowCount(); i++) {
            compararUsuarioConFila(usuarios.get(i), expectedTable, i);
        }
        verificarTablaSinCambios();
    }

    @Test
    public void testFindUserByEmail() throws Exception {
        Usuario encontrado = servicio.findUserByEmail("luis@correo.com");

        ITable expectedTable = cargarDataSet("usuario_find_email_expected.xml").getTable("Usuario");

        compararUsuarioConFila(encontrado, expectedTable, 0);
        verificarTablaSinCambios();
    }

    @Test
    public void testFindUserById() throws Exception {
        Usuario encontrado = servicio.findUserById(1);

        ITable expectedTable = cargarDataSet("usuario_find_id_expected.xml").getTable("Usuario");

        compararUsuarioConFila(encontrado, expectedTable, 0);
        verificarTablaSinCambios();
    }

    @Test
    public void testUpdatePassword() throws Exception {
        // Nombre vacio: el servicio solo debe actualizar el password
        Usuario datosNuevos = new Usuario("", "ana@correo.com", "nuevaClave9", 1);

        Usuario actualizado = servicio.updateUser(datosNuevos);

        assertNotNull(actualizado);
        assertEquals("Ana Lopez", actualizado.getNombre());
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
