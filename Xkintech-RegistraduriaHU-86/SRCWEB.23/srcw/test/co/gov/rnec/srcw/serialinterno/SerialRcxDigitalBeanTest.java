/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.serialinterno;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Serialrcxdigital;
import co.gov.rnec.srcw.utilities.TipoRegistros;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import static java.util.Arrays.asList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import javax.naming.NamingException;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;
import org.junit.Ignore;
import resources.TestConfig;

/**
 *
 * @author cesar.cañas
 */
public class SerialRcxDigitalBeanTest {

    private SerialRcxDigitalBean instance;
    
    /**
     * Dao para modificar valores del rango de seriales
     */
    private static final JpaGenericController<Serialrcxdigital> daoSerialRcxDigital = new JpaGenericController<>(Serialrcxdigital.class);;
    
    public SerialRcxDigitalBeanTest() {
    }
    
    @BeforeClass
    public static void setUpClass() throws NamingException {
        TestConfig.setUpDBConnection();
        TestConfig.inicioPruebaClase("SerialRcxDigitalBean");
    }

    @AfterClass
    public static void tearDownClass() {
    }
    
    @Before
    public void setUp() {
       // Instancia de la clase
       this.instance = new SerialRcxDigitalBean();
       this.instance.init();
    }
    
    @After
    public void tearDown() {
    }

    /**
     * Test of getSerialesSirc method, of class SerialRcxDigitalBean.
     */
    @Test
    @Ignore("Getter de seriales encontrados en SIRC")
    public void testGetSerialesSirc() {
        System.out.println("getSerialesSirc");
        SerialRcxDigitalBean instance = new SerialRcxDigitalBean();
        HashMap<String, List<BigInteger>> expResult = null;
        HashMap<String, List<BigInteger>> result = instance.getSerialesSirc();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of init method, of class SerialRcxDigitalBean.
     */
    @Test
    @Ignore("Init del bean")
    public void testInit() {
        System.out.println("init");
        SerialRcxDigitalBean instance = new SerialRcxDigitalBean();
        instance.init();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of obtenerSerialInterno method, of class SerialRcxDigitalBean.
     */
    @Test
    public void testObtenerSerialInterno() {
        TestConfig.inicioPruebaMetodo("obtenerSerialInterno");
        String codOficina = "A1R";
        Boolean presentarMensajes = false;
        BigInteger expResult = new BigInteger("0");
        instance.limpiarSerialesSirc();
        
        //Caso 1
        BigInteger caso1 = instance.obtenerSerialInterno(TipoRegistros.NACIMIENTO.getTipo(), codOficina, presentarMensajes);
        assertTrue(TestConfig.logCondicion("Se recupera un valor de serial para RCN"), caso1.compareTo(expResult) > 0);
        
        //Caso 2
        BigInteger caso2 = instance.obtenerSerialInterno(TipoRegistros.MATRIMONIO.getTipo(), codOficina, presentarMensajes);
        assertTrue(TestConfig.logCondicion("Se recupera un valor de serial para RCM"), caso2.compareTo(expResult) > 0);
        
        //Caso 3
        BigInteger caso3 = instance.obtenerSerialInterno(TipoRegistros.DEFUNCION.getTipo(), codOficina, presentarMensajes);
        assertTrue(TestConfig.logCondicion("Se recupera un valor de serial para RCD"), caso3.compareTo(expResult) > 0);
        
        //Caso 4
        BigInteger caso4 = instance.obtenerSerialInterno(TipoRegistros.NACIMIENTO.getTipo(), "A18", presentarMensajes);
        assertTrue(TestConfig.logCondicion("No se debe recuperar serial RCN de una oficina sin rango asignado"), caso4 == null);
        
        //Caso 5
        BigInteger caso5 = instance.obtenerSerialInterno(TipoRegistros.MATRIMONIO.getTipo(), "A18", presentarMensajes);
        assertTrue(TestConfig.logCondicion("No se debe recuperar serial RCM de una oficina sin rango asignado"), caso5 == null);
        
        //Caso 6
        BigInteger caso6 = instance.obtenerSerialInterno(TipoRegistros.DEFUNCION.getTipo(), "A18", presentarMensajes);
        assertTrue(TestConfig.logCondicion("No se debe recuperar serial RCD de una oficina sin rango asignado"), caso6 == null);

        
        
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of asignarYObtenerSerialInterno method, of class SerialRcxDigitalBean.
     */
    @Test
    @Ignore
    public void testAsignarYObtenerSerialInterno() {
        System.out.println("asignarYObtenerSerialInterno");
        String tipoRegistro = "";
        SerialRcxDigitalBean instance = new SerialRcxDigitalBean();
        Serialrcxdigital expResult = null;
        Serialrcxdigital result = instance.asignarYObtenerSerialInterno(tipoRegistro);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of limpiarSerialesSirc method, of class SerialRcxDigitalBean.
     */
    @Test
    @Ignore
    public void testLimpiarSerialesSirc() {
        System.out.println("limpiarSerialesSirc");
        SerialRcxDigitalBean instance = new SerialRcxDigitalBean();
        Boolean expResult = null;
        Boolean result = instance.limpiarSerialesSirc();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getListaRangosSerialesSirc method, of class SerialRcxDigitalBean.
     */
    @Test
    public void testGetListaRangosSerialesSirc() {
        TestConfig.inicioPruebaMetodo("GetListaRangosSerialesSirc");

        List<BigInteger> listadoNacimiento = new ArrayList<>();
        listadoNacimiento.add(BigInteger.valueOf(11));
        listadoNacimiento.add(BigInteger.valueOf(12));
        listadoNacimiento.add(BigInteger.valueOf(13));
        listadoNacimiento.add(BigInteger.valueOf(14));
        listadoNacimiento.add(BigInteger.valueOf(18));
        listadoNacimiento.add(BigInteger.valueOf(19));
        listadoNacimiento.add(BigInteger.valueOf(21));
        listadoNacimiento.add(BigInteger.valueOf(22));
        listadoNacimiento.add(BigInteger.valueOf(23));
        listadoNacimiento.add(BigInteger.valueOf(24));
        listadoNacimiento.add(BigInteger.valueOf(26));

        List<BigInteger> listadoMatrimonio = new ArrayList<>();
        listadoMatrimonio.add(BigInteger.valueOf(178));
        listadoMatrimonio.add(BigInteger.valueOf(179));
        listadoMatrimonio.add(BigInteger.valueOf(180));
        listadoMatrimonio.add(BigInteger.valueOf(181));
        listadoMatrimonio.add(BigInteger.valueOf(182));
        listadoMatrimonio.add(BigInteger.valueOf(187));
        listadoMatrimonio.add(BigInteger.valueOf(188));
        listadoMatrimonio.add(BigInteger.valueOf(189));
        listadoMatrimonio.add(BigInteger.valueOf(190));
        listadoMatrimonio.add(BigInteger.valueOf(191));
        listadoMatrimonio.add(BigInteger.valueOf(194));
        listadoMatrimonio.add(BigInteger.valueOf(195));

        List<BigInteger> listadoDefuncion = new ArrayList<>();
        listadoDefuncion.add(BigInteger.valueOf(50));
        listadoDefuncion.add(BigInteger.valueOf(53));
        listadoDefuncion.add(BigInteger.valueOf(55));
        listadoDefuncion.add(BigInteger.valueOf(57));
        listadoDefuncion.add(BigInteger.valueOf(58));
        listadoDefuncion.add(BigInteger.valueOf(59));
        listadoDefuncion.add(BigInteger.valueOf(60));
        listadoDefuncion.add(BigInteger.valueOf(61));
        listadoDefuncion.add(BigInteger.valueOf(62));
        listadoDefuncion.add(BigInteger.valueOf(63));
        listadoDefuncion.add(BigInteger.valueOf(64));
        listadoDefuncion.add(BigInteger.valueOf(66));

        Map<String,List<BigInteger>> serialesSirc = new HashMap<>();
        serialesSirc.put(TipoRegistros.NACIMIENTO.getTipo(), listadoNacimiento);
        serialesSirc.put(TipoRegistros.MATRIMONIO.getTipo(), listadoMatrimonio);
        serialesSirc.put(TipoRegistros.DEFUNCION.getTipo(), listadoDefuncion);
        Map<String, Map<BigInteger, BigInteger>> caso1 = instance.getListaRangosSerialesSirc(serialesSirc);

        Map<String,List<BigInteger>> serialesSirc2 = new HashMap<>();
        serialesSirc2.put(TipoRegistros.DEFUNCION.getTipo(), listadoNacimiento);
        serialesSirc2.put(TipoRegistros.NACIMIENTO.getTipo(), listadoMatrimonio);
        serialesSirc2.put(TipoRegistros.MATRIMONIO.getTipo(),(List<BigInteger>) new ArrayList<BigInteger>());
        Map<String, Map<BigInteger, BigInteger>> caso2 = instance.getListaRangosSerialesSirc(serialesSirc2);

        //Inicio de pruebas
        Map<BigInteger, BigInteger> rcnCaso1 = new HashMap<>();
        rcnCaso1.put(BigInteger.valueOf(11), BigInteger.valueOf(14));
        rcnCaso1.put(BigInteger.valueOf(18), BigInteger.valueOf(19));
        rcnCaso1.put(BigInteger.valueOf(21), BigInteger.valueOf(24));
        rcnCaso1.put(BigInteger.valueOf(26), BigInteger.valueOf(26));
        
        Map<BigInteger, BigInteger> rcmCaso1 = new HashMap<>();
        rcmCaso1.put(BigInteger.valueOf(178), BigInteger.valueOf(182));
        rcmCaso1.put(BigInteger.valueOf(187), BigInteger.valueOf(191));
        rcmCaso1.put(BigInteger.valueOf(194), BigInteger.valueOf(195));
        
        Map<BigInteger, BigInteger> rcdCaso1 = new HashMap<>();
        rcdCaso1.put(BigInteger.valueOf(50), BigInteger.valueOf(50));
        rcdCaso1.put(BigInteger.valueOf(53), BigInteger.valueOf(53));
        rcdCaso1.put(BigInteger.valueOf(55), BigInteger.valueOf(55));
        rcdCaso1.put(BigInteger.valueOf(57), BigInteger.valueOf(57));
        rcdCaso1.put(BigInteger.valueOf(57), BigInteger.valueOf(64));
        rcdCaso1.put(BigInteger.valueOf(66), BigInteger.valueOf(66));

        Map<String, Map<BigInteger, BigInteger>> retornoCaso1 = new HashMap<>();
        retornoCaso1.put(TipoRegistros.DEFUNCION.getTipo(), rcdCaso1);
        retornoCaso1.put(TipoRegistros.NACIMIENTO.getTipo(), rcnCaso1);
        retornoCaso1.put(TipoRegistros.MATRIMONIO.getTipo(),rcmCaso1);
        assertEquals(TestConfig.logCondicion("Agrupa el conjunto de seriales en rangos, para cada uno de los tipos de registro"), retornoCaso1, caso1);

        //Caso2
        assertEquals(TestConfig.logCondicion("No debe retornar lista de rangos para un tipo de registro cuya lista de seriales SIRC no contiene elementos"), null, caso2.get(TipoRegistros.MATRIMONIO.getTipo()));
        
        //Caso 3
        serialesSirc.put(TipoRegistros.MATRIMONIO.getTipo(), null);
        Map<String, Map<BigInteger, BigInteger>> caso3 = instance.getListaRangosSerialesSirc(serialesSirc);
        assertEquals(TestConfig.logCondicion("No debe retornar lista de rangos para un tipo de registro cuya lista de seriales SIRC es nula"), null, caso3.get(TipoRegistros.MATRIMONIO.getTipo()));
        
        //Caso 4
        Map<String,Map<BigInteger,BigInteger>> caso4 = instance.getListaRangosSerialesSirc(null);
        assertEquals(TestConfig.logCondicion("Retorna un objeto Map sin elementos cuando el Map de seriales SIRC es nulo"), new HashMap<>(), caso4);
        
        //Caso 5
        List<BigInteger> listadoNacimiento5 = new ArrayList<>();
        listadoNacimiento5.add(BigInteger.valueOf(18));
        listadoNacimiento5.add(BigInteger.valueOf(19));
        listadoNacimiento5.add(BigInteger.valueOf(21));
        listadoNacimiento5.add(BigInteger.valueOf(22));
        listadoNacimiento5.add(BigInteger.valueOf(23));
        listadoNacimiento5.add(BigInteger.valueOf(24));
        listadoNacimiento5.add(BigInteger.valueOf(26));
        listadoNacimiento5.add(BigInteger.valueOf(11));
        listadoNacimiento5.add(BigInteger.valueOf(12));
        listadoNacimiento5.add(BigInteger.valueOf(13));
        listadoNacimiento5.add(BigInteger.valueOf(14));

        List<BigInteger> listadoMatrimonio5 = new ArrayList<>();
        listadoMatrimonio5.add(BigInteger.valueOf(178));
        listadoMatrimonio5.add(BigInteger.valueOf(179));
        listadoMatrimonio5.add(BigInteger.valueOf(180));
        listadoMatrimonio5.add(BigInteger.valueOf(181));
        listadoMatrimonio5.add(BigInteger.valueOf(182));
        listadoMatrimonio5.add(BigInteger.valueOf(187));
        listadoMatrimonio5.add(BigInteger.valueOf(188));
        listadoMatrimonio5.add(BigInteger.valueOf(189));
        listadoMatrimonio5.add(BigInteger.valueOf(190));
        listadoMatrimonio5.add(BigInteger.valueOf(191));
        listadoMatrimonio5.add(BigInteger.valueOf(194));
        listadoMatrimonio5.add(BigInteger.valueOf(195));

        List<BigInteger> listadoDefuncion5 = new ArrayList<>();
        listadoDefuncion5.add(BigInteger.valueOf(50));
        listadoDefuncion5.add(BigInteger.valueOf(53));
        listadoDefuncion5.add(BigInteger.valueOf(55));
        listadoDefuncion5.add(BigInteger.valueOf(66));
        listadoDefuncion5.add(BigInteger.valueOf(57));
        listadoDefuncion5.add(BigInteger.valueOf(58));
        listadoDefuncion5.add(BigInteger.valueOf(59));
        listadoDefuncion5.add(BigInteger.valueOf(60));
        listadoDefuncion5.add(BigInteger.valueOf(61));
        listadoDefuncion5.add(BigInteger.valueOf(62));
        listadoDefuncion5.add(BigInteger.valueOf(63));
        listadoDefuncion5.add(BigInteger.valueOf(64));

        Map<String,List<BigInteger>> serialesSirc5 = new HashMap<>();
        serialesSirc5.put(TipoRegistros.NACIMIENTO.getTipo(), listadoNacimiento5);
        serialesSirc5.put(TipoRegistros.MATRIMONIO.getTipo(), listadoMatrimonio5);
        serialesSirc5.put(TipoRegistros.DEFUNCION.getTipo(), listadoDefuncion5);
        Map<String, Map<BigInteger, BigInteger>> caso5 = instance.getListaRangosSerialesSirc(serialesSirc5);

        //Prueba 5
        Map<BigInteger, BigInteger> rcnCaso5 = new HashMap<>();
        rcnCaso5.put(BigInteger.valueOf(11), BigInteger.valueOf(14));
        rcnCaso5.put(BigInteger.valueOf(18), BigInteger.valueOf(19));
        rcnCaso5.put(BigInteger.valueOf(21), BigInteger.valueOf(24));
        rcnCaso5.put(BigInteger.valueOf(26), BigInteger.valueOf(26));
        
        Map<BigInteger, BigInteger> rcmCaso5 = new HashMap<>();
        rcmCaso5.put(BigInteger.valueOf(178), BigInteger.valueOf(182));
        rcmCaso5.put(BigInteger.valueOf(187), BigInteger.valueOf(191));
        rcmCaso5.put(BigInteger.valueOf(194), BigInteger.valueOf(195));
        
        Map<BigInteger, BigInteger> rcdCaso5 = new HashMap<>();
        rcdCaso5.put(BigInteger.valueOf(50), BigInteger.valueOf(50));
        rcdCaso5.put(BigInteger.valueOf(53), BigInteger.valueOf(53));
        rcdCaso5.put(BigInteger.valueOf(55), BigInteger.valueOf(55));
        rcdCaso5.put(BigInteger.valueOf(57), BigInteger.valueOf(57));
        rcdCaso5.put(BigInteger.valueOf(57), BigInteger.valueOf(64));
        rcdCaso5.put(BigInteger.valueOf(66), BigInteger.valueOf(66));

        Map<String, Map<BigInteger, BigInteger>> retornoCaso5 = new HashMap<>();
        retornoCaso5.put(TipoRegistros.DEFUNCION.getTipo(), rcdCaso5);
        retornoCaso5.put(TipoRegistros.NACIMIENTO.getTipo(), rcnCaso5);
        retornoCaso5.put(TipoRegistros.MATRIMONIO.getTipo(),rcmCaso5);
        assertEquals(TestConfig.logCondicion(
                "Agrupa el conjunto de seriales en rangos, cuando salta ed un rango mayor a uno menor"),
                retornoCaso5,
                caso5);

    }

    /**
     * Test of consultarSerialSrcw method, of class SerialRcxDigitalBean.
     */
    @Test
    public void testConsultarSerialSrcw() {
        System.out.println("consultarSerialSrcw");
        String tipoRegistro = "";
        String codOficina = "";
        SerialRcxDigitalBean instance = new SerialRcxDigitalBean();
        Serialrcxdigital expResult = null;
        Serialrcxdigital result = instance.consultarSerialSrcw(tipoRegistro, codOficina);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of consultarSerialInterno method, of class SerialRcxDigitalBean.
     */
    @Test
    public void testConsultarSerialInterno() throws Exception {
        TestConfig.inicioPruebaMetodo("ConsultarSerialInterno");
        String codOficina = "A1R";
        Boolean presentarMensajes = false;
        BigInteger expResult = new BigInteger("0");
        instance.limpiarSerialesSirc();
        /*BigInteger caso1 = instance.consultarSerialInterno(TipoRegistros.NACIMIENTO.getTipo(), codOficina);
        BigInteger caso2 = instance.consultarSerialInterno(TipoRegistros.MATRIMONIO.getTipo(), codOficina);
        BigInteger caso3 = instance.consultarSerialInterno(TipoRegistros.DEFUNCION.getTipo(), codOficina);
        BigInteger caso4 = instance.consultarSerialInterno(TipoRegistros.NACIMIENTO.getTipo(), "A18");
        BigInteger caso5 = instance.consultarSerialInterno(TipoRegistros.MATRIMONIO.getTipo(), "A18");
        BigInteger caso6 = instance.consultarSerialInterno(TipoRegistros.DEFUNCION.getTipo(), "A18");

        //assertTrue(TestConfig.logCondicion("Se recupera un valor de serial para RCN"), caso1.compareTo(expResult) > 0);
        assertTrue(TestConfig.logCondicion("Se recupera un valor de serial para RCM"), caso2.compareTo(expResult) > 0);
        assertTrue(TestConfig.logCondicion("Se recupera un valor de serial para RCD"), caso3.compareTo(expResult) > 0);
        assertTrue(TestConfig.logCondicion("No se debe recuperar serial RCN de una oficina sin rango asignado"), caso4 == null);
        assertTrue(TestConfig.logCondicion("No se debe recuperar serial RCM de una oficina sin rango asignado"), caso5 == null);
        assertTrue(TestConfig.logCondicion("No se debe recuperar serial RCD de una oficina sin rango asignado"), caso6 == null);
        */
        //Caso 7
        final List<BigInteger> listado = new ArrayList<>();
        
        Boolean rangoEnUso = this.setRangosSerial(53, 3611099, 3611116, 0, "EN USO");
        Boolean rangoDisponible = this.setRangosSerial(45, 11, 300, 0, "DISPONIBLE");
        //Si logra configurar los rangos
        if(rangoEnUso && rangoDisponible){
            IntStream.range(0, 3).forEach((val)->{
                listado.add(instance.consultarSerialInterno(TipoRegistros.MATRIMONIO.getTipo(), "A1R"));
                instance.obtenerSerialInterno(TipoRegistros.MATRIMONIO.getTipo(), "A1R", true);
            });
 
            assertTrue(TestConfig.logCondicion("Recupera una lista de seriales SIRC validos cuando el rango en uso tiene valores superiores al "
                    + "rango rango disponible"),
                    //Listado de seriales a asignar
                    listado.stream().noneMatch((sirc)->{
                        //Listado de seriales que se encuentran en SIRC
                        return instance
                                .getSerialesSirc()
                                .get(TipoRegistros.MATRIMONIO.getTipo())
                                .stream()
                                .anyMatch((srcw)->{
                                    return srcw.compareTo(sirc) == 0;
                                });
                    }));
        }

        TestConfig.finPruebaMetodo();
    }
    
    private Boolean setRangosSerial(Integer idRango, Integer valorInicial, Integer valorFinal, Integer ultimoSerial, String estado ) throws Exception{
        Serialrcxdigital serial = daoSerialRcxDigital.find(Long.valueOf(idRango));
        
        serial.setValorInicial(BigInteger.valueOf(valorInicial));
        serial.setValorFinal(BigInteger.valueOf(valorFinal));
        serial.setUltimoSerialUtilizado(BigInteger.valueOf(ultimoSerial));
        serial.setEstadoRango(estado);
        
        return daoSerialRcxDigital.edit(serial, BigInteger.valueOf(idRango));
    }
}

