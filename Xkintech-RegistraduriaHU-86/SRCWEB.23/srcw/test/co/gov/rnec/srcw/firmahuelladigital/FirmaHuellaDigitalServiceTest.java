/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.firmahuelladigital;

import co.gov.rnec.srcw.dataaccess.dao.FirmaHuellaDigitalDao;
import co.gov.rnec.srcw.dataaccess.dao.OficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.SgrUsuarioDao;
import co.gov.rnec.srcw.dataaccess.dao.exceptions.NonexistentEntityException;
import co.gov.rnec.srcw.model.Firmahuelladigital;
import co.gov.rnec.srcw.model.Oficina;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.naming.NamingException;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;
import resources.TestConfig;

/**
 *
 * @author cesar.cañas
 */
public class FirmaHuellaDigitalServiceTest {

    private SgrUsuarioDao usuarioDao;
    private FirmaHuellaDigitalDao firmaHuellaDigitalDao;
    private OficinaDao oficinaDao;
    private String documentoExistente;
    private Firmahuelladigital firmaExistente;
    private Oficina oficinaExistente;
    private Oficina oficinaSinFirma;
    private String codOficina;
    
    public FirmaHuellaDigitalServiceTest() {
    
    }
    
    @BeforeClass
    public static void setUpClass() throws NamingException {
        TestConfig.setUpDBConnection();
        TestConfig.inicioPruebaClase("FirmaHuellaDigitalService");
    }
    
    @AfterClass
    public static void tearDownClass() {
    }
    
    @Before
    public void setUp() {
        this.usuarioDao = new SgrUsuarioDao();
        this.firmaHuellaDigitalDao = new FirmaHuellaDigitalDao();
        this.oficinaDao = new OficinaDao();
        this.firmaExistente = this.firmaHuellaDigitalDao.findEntities().get(0);
        this.documentoExistente = this.usuarioDao.buscarUsuarioCedula(this.firmaExistente.getNumeroIdentificacion()).get(0).getNumeroDocumento();
        this.codOficina = this.firmaExistente.getCodOficina().getCodOficina();
        this.oficinaExistente = this.oficinaDao.obtenerOficinaporId(this.codOficina);
        this.oficinaSinFirma = this.oficinaDao.obtenerOficinaporId("ZYV");
    }

    @After
    public void tearDown() {
        this.firmaExistente.setCodOficina(this.oficinaExistente);
        this.firmaHuellaDigitalDao.actualizar(this.firmaExistente);
    }


    @Test
    public void testInhabilitarFirmasOficinas() throws NoSuchMethodException, IllegalAccessException, IllegalArgumentException, InvocationTargetException{
        TestConfig.inicioPruebaMetodo("InhabilitarFirmasOficinas (privado)");

        //Instancia de método privado
        Method metodo = FirmaHuellaDigitalService.class.getDeclaredMethod("inhabilitarFirmasOficina", Oficina.class);
        metodo.setAccessible(true);
        Boolean result1 = (Boolean) metodo.invoke(new FirmaHuellaDigitalService(), this.oficinaExistente);
        Boolean result2 = (Boolean) metodo.invoke(new FirmaHuellaDigitalService(), new Oficina());
        Boolean result3 = (Boolean) metodo.invoke(new FirmaHuellaDigitalService(), this.oficinaSinFirma);

        //Ejecución de pruebas
        assertTrue(TestConfig.logCondicion("Inhabilita las firmas activas de la oficina"), result1);
        assertFalse(TestConfig.logCondicion("No debe inhabilitar firmas debido a que no existe la oficina"), result2);
        assertTrue(TestConfig.logCondicion("Inhabilita siempre que la oficina tenga un codOficina asociado"), result3);

        TestConfig.finPruebaMetodo();
    }

    /**
     * Test del método cambiarOficina, de la clase FirmaHuellaDigitalService.
     */
    @Test
    public void testCambiarOficina() throws Exception {

        TestConfig.inicioPruebaMetodo("cambiarOficina");

        
        //Instancia de FirmaHuellaDigital
        FirmaHuellaDigitalService instance = new FirmaHuellaDigitalService();

        Boolean result1 = instance.cambiarOficina(this.documentoExistente, this.oficinaExistente);
        Boolean result2 = instance.cambiarOficina("", this.oficinaExistente);
        Boolean result3 = instance.cambiarOficina(null, this.oficinaExistente);
        Boolean result4 = instance.cambiarOficina(this.documentoExistente, new Oficina());
        Boolean result5 = instance.cambiarOficina(this.documentoExistente, null);
        Boolean result6 = instance.cambiarOficina(this.documentoExistente, this.oficinaSinFirma);

        //Ejecución de pruebas
        assertTrue(TestConfig.logCondicion("Realiza la operación sobre datos existentes"), result1);        
        assertFalse(TestConfig.logCondicion("No debe realizar la operación porque no existe documento del usuario"), result2);
        assertFalse(TestConfig.logCondicion("No debe realizar la operación porque el documento del usuario es null"), result3);
        assertFalse(TestConfig.logCondicion("No debe realizar la operación porque no existe oficina"), result4);
        assertFalse(TestConfig.logCondicion("No debe realizar la operación porque la oficina es null"), result5);
        assertTrue(TestConfig.logCondicion("Realiza la operación aunque la nueva oficina no tenga firmas asociadas"), result6);
        
        //Caso 7
        //Preparación de datos de prueba
        String documentoPrueba7 = "1000";
        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");
        Map<String, Object> argumentos = new HashMap();
        argumentos.put("codOficina", this.oficinaSinFirma.getCodOficina());
        
        List<Firmahuelladigital> result = firmaHuellaDigitalDao.findEntity("Firmahuelladigital.findByCodOficina", argumentos);
        for (int i = 0; i < 10 - result.size(); i++) {
            Firmahuelladigital firma = new Firmahuelladigital();
            firma.setCodOficina(this.oficinaSinFirma);
            firma.setNumeroIdentificacion(documentoPrueba7);
            if(i % 2 == 0){firma.setCargo("Encargo");}else{firma.setCargo("Encargo");}
            if(i % 2 == 0){firma.setFirmaActiva("SI");}else{firma.setFirmaActiva("NO");firma.setFechaHoraFinal(formato.parse("2017-12-31"));}
            Date fecha = formato.parse("2018-01-1" + i);
            firma.setFechaHoraCreacion(fecha);
            this.firmaHuellaDigitalDao.create(firma);
        }

        Boolean result7 = instance.cambiarOficina(documentoPrueba7, this.oficinaExistente);
        assertTrue(TestConfig.logCondicion("Si el usuario cuenta con mas de una firma digital, el sistema debe: "
                + "Si tiene almenos una firma activa en estado \"SI\" en alguna oficina, "
                + "tomar de esas la ultima por fecha de creación y al resto marcarlas en \"NO\""), result7);

        //Eliminación de firmas de la oficina de prueba
        firmaHuellaDigitalDao.getFirmasPorDocumento("1000")
                .forEach(new Consumer<Firmahuelladigital>(){
                    @Override
                    public void accept(Firmahuelladigital firma){
                        try {
                            firmaHuellaDigitalDao.destroy(firma.getIdfirmaHuellaDigital());
                        } catch (NonexistentEntityException ex) {
                            Logger.getLogger(FirmaHuellaDigitalServiceTest.class.getName()).log(Level.SEVERE, null, ex);
                        }
                    }
                });
        TestConfig.finPruebaMetodo();
    }
}
