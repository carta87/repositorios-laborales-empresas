/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.ani;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.OficinaDao;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.RangosNUIP;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.naming.NamingException;
import org.junit.After;
import org.junit.AfterClass;
import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;
import resources.TestConfig;

/**
 * Pruebas unitarias Caso de Uso Asignar Nuip.
 * @author Leonardo Reyes - IDSYSTEM
 */
public class CtrlAsignarNUIPTest {
    private CtrlAsignarNUIP instance;
    private OficinaDao oficinaCtrl;
    private Oficina oficina;

    @BeforeClass
    public static void setUpClass() throws Exception {
        TestConfig.setUpDBConnection();
        TestConfig.inicioPruebaClase("CtrlAsignarNUIP");
    }

    @AfterClass
    public static void tearDownClass() throws Exception {
    }
    private Oficina oficinaSinRango;
    private Thread hilo;

    /**
     * Constructor vacio de la clase de pruebas.
     */
    @Before
    public void before() throws NamingException{
        this.instance = CtrlAsignarNUIP.getAsignacionNuip();
        this.oficinaCtrl = new OficinaDao();
        this.oficina = this.oficinaCtrl.buscarOficinaPorId("AYA").get(0);
        this.oficinaSinRango = this.oficinaCtrl.buscarOficinaPorId("A01").get(0);
    }

    @After
    public void tearDown() throws Exception {
    }

    /**
     * <p>Prueba para el método asignarNuip de la clase CtrlAsignarNUIP.</p>
     */
    @Test
    public void testAsignarNuip() throws Exception {
        TestConfig.inicioPruebaMetodo("AsignarNuip");

        Oficina oficina = this.oficinaCtrl.buscarOficinaPorId("A01").get(0);

        //Pruebas
        //Caso 1
        RangosNUIP rangoEnUso = new RangosNUIP();
        rangoEnUso.setCodOficina(oficina);
        rangoEnUso.setValorInicial(new BigInteger("1065203746"));
        rangoEnUso.setValorFinal(new BigInteger("1065203751"));
        rangoEnUso.setEstadoRango("EN USO");
        rangoEnUso.setUltimoNUIPUtilizado(new BigInteger("1065203749"));
        
        RangosNUIP rangoDisponible = new RangosNUIP();
        rangoDisponible.setCodOficina(oficina);
        rangoDisponible.setValorInicial(new BigInteger("4294800"));
        rangoDisponible.setValorFinal(new BigInteger("4294831"));
        rangoDisponible.setEstadoRango("DISPONIBLE");
        rangoDisponible.setUltimoNUIPUtilizado(new BigInteger("0"));
        
        JpaGenericController<RangosNUIP> rangoDao = new  JpaGenericController<>(RangosNUIP.class);
        rangoDao.create(rangoEnUso);
        rangoDao.create(rangoDisponible);

        List<BigInteger> rangosNuip = new ArrayList<>();
        BigInteger caso1 = this.instance.asignarNuip(oficina, new Locale("ES"), rangosNuip, "");
        this.instance.terminar(true);
        assertTrue(
                TestConfig.logCondicion("Se recupera un valor de nuip válido cuando se cierra el rango actualmente en uso y se toma uno nuevo"), 
                caso1 != null &&
                caso1.compareTo(new BigInteger("4294800")) == 0);

        rangoDao.<BigInteger>destroy(rangoEnUso.getIdRangosNUIP());
        rangoDao.<BigInteger>destroy(rangoDisponible.getIdRangosNUIP());

        //Caso 2
        BigInteger caso2 = this.instance.asignarNuip(this.oficinaSinRango, Locale.ITALY, rangosNuip, "");
        this.instance.terminar(true);
        assertFalse(TestConfig.logCondicion("No debe recuperar rango de una oficina sin rango asociado"), caso2 instanceof BigInteger);
    }

    /**
     * Test of getMsgResultado method, of class CtrlAsignarNUIP.
     */
    @Test
    @Ignore
    public void testGetMsgResultado() {
        System.out.println("getMsgResultado");
        CtrlAsignarNUIP instance = null;
        String expResult = "";
        String result = instance.getMsgResultado();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getAsignacionNuip method, of class CtrlAsignarNUIP.
     */
    @Test
    @Ignore
    public void testGetAsignacionNuip() {
        System.out.println("getAsignacionNuip");
        CtrlAsignarNUIP expResult = null;
        CtrlAsignarNUIP result = CtrlAsignarNUIP.getAsignacionNuip();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of terminar method, of class CtrlAsignarNUIP.
     */
    @Test
    @Ignore
    public void testTerminar() {
        System.out.println("terminar");
        boolean procesoExitoso = false;
        CtrlAsignarNUIP instance = null;
        instance.terminar(procesoExitoso);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getListaNuipSirc method, of class CtrlAsignarNUIP.
     */
    @Test
    @Ignore
    public void testGetListaNuipSirc() {
        System.out.println("getListaNuipSirc");
        CtrlAsignarNUIP instance = null;
        List<BigInteger> expResult = null;
        //assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getListaRangosNuipEnSirc method, of class CtrlAsignarNUIP.
     */
    @Test
    public void testGetListaRangosNuipEnSirc() {
        TestConfig.inicioPruebaMetodo("GetListaRangosNuipEnSirc");
        List<BigInteger> nuipSirc = new ArrayList<>();
        nuipSirc.add(BigInteger.valueOf(121));
        nuipSirc.add(BigInteger.valueOf(122));
        nuipSirc.add(BigInteger.valueOf(123));
        nuipSirc.add(BigInteger.valueOf(124));
        nuipSirc.add(BigInteger.valueOf(335));
        nuipSirc.add(BigInteger.valueOf(336));
        nuipSirc.add(BigInteger.valueOf(337));
        nuipSirc.add(BigInteger.valueOf(338));
        nuipSirc.add(BigInteger.valueOf(1210));
        nuipSirc.add(BigInteger.valueOf(1211));
        nuipSirc.add(BigInteger.valueOf(1212));
        nuipSirc.add(BigInteger.valueOf(1214));

        Map<BigInteger, BigInteger> caso1 = instance.getListaRangosNuipEnSirc(nuipSirc);

        //Primer prueba
        Map<BigInteger, BigInteger> returnCaso1 = new HashMap<>();
        returnCaso1.put(BigInteger.valueOf(121), BigInteger.valueOf(124));
        returnCaso1.put(BigInteger.valueOf(335), BigInteger.valueOf(338));
        returnCaso1.put(BigInteger.valueOf(1210), BigInteger.valueOf(1212));
        returnCaso1.put(BigInteger.valueOf(1214), BigInteger.valueOf(1214));

        assertEquals(TestConfig.logCondicion("Recupera el objeto de lista de rangos adecuadamente"), returnCaso1, caso1);
        
        //Caso 2
        List<BigInteger>nuipSirc2 = new ArrayList<>();
        Map<BigInteger, BigInteger> returnCaso2 = new HashMap<>();
        nuipSirc.add(BigInteger.valueOf(121));
        returnCaso1.put(BigInteger.valueOf(121), BigInteger.valueOf(121));
        
        Map<BigInteger, BigInteger> caso2 = instance.getListaRangosNuipEnSirc(nuipSirc2);
        assertEquals(
                TestConfig.logCondicion("Retorna el Map esperado cuando hay un único número de NUIP usado en SIRC"), 
                returnCaso2, 
                caso2);
        
        //Caso 3
        List<BigInteger> nuipSirc3 = new ArrayList<>();
        Map<BigInteger, BigInteger> returnCaso3 = new HashMap<>();
        nuipSirc3.add(BigInteger.valueOf(121));
        nuipSirc3.add(BigInteger.valueOf(122));
        nuipSirc3.add(BigInteger.valueOf(123));
        nuipSirc3.add(BigInteger.valueOf(124));
        nuipSirc3.add(BigInteger.valueOf(335));
        nuipSirc3.add(BigInteger.valueOf(336));
        nuipSirc3.add(BigInteger.valueOf(337));
        nuipSirc3.add(BigInteger.valueOf(338));
        nuipSirc3.add(BigInteger.valueOf(11));
        nuipSirc3.add(BigInteger.valueOf(12));
        nuipSirc3.add(BigInteger.valueOf(13));
        nuipSirc3.add(BigInteger.valueOf(14));
        
        returnCaso3.put(BigInteger.valueOf(121), BigInteger.valueOf(124));
        returnCaso3.put(BigInteger.valueOf(335), BigInteger.valueOf(338));
        returnCaso3.put(BigInteger.valueOf(11), BigInteger.valueOf(14));
        
        Map<BigInteger, BigInteger> caso3 = instance.getListaRangosNuipEnSirc(nuipSirc3);
        assertEquals(
                TestConfig.logCondicion("Retorna el Map esperado cuando en la secuencia se salta a un rango de valor menor"), 
                returnCaso3, 
                caso3);
       
        TestConfig.finPruebaMetodo();

    }
}
