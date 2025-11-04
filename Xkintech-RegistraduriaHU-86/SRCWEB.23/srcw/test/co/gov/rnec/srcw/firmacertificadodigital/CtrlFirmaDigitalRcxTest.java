/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.firmacertificadodigital;

import co.gov.rnec.srcw.asociararchivorcx.view.CtrlAsociarAntecedenteRcx;
import co.gov.rnec.srcw.business.cucomunes.JasperBean;
import co.gov.rnec.srcw.model.Actacomplementaria;
import co.gov.rnec.srcw.model.Firmahuelladigital;
import co.gov.rnec.srcw.model.HijoLegitimo;
import co.gov.rnec.srcw.model.LibroVarios;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.serialinterno.SerialRcxDigitalBean;
import co.gov.rnec.srcw.utilities.RcXDataModel;
import co.gov.rnec.srcw.utilities.TipoRegistros;
import java.io.File;
import java.io.InputStream;
import java.math.BigInteger;
import java.sql.Connection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
public class CtrlFirmaDigitalRcxTest {

    private CtrlFirmaDigitalRcx instance;
    
    public CtrlFirmaDigitalRcxTest() {
    }
    
    @BeforeClass
    public static void setUpClass() throws NamingException {
        TestConfig.setUpDBConnection();
        TestConfig.inicioPruebaClase("CtrlFirmaDigitalRcx");
    }
    
    @AfterClass
    public static void tearDownClass() {
    }
    
    @Before
    public void setUp() {
        this.instance = new CtrlFirmaDigitalRcx();
    }
    
    @After
    public void tearDown() {
    }

    /**
     * Test of getListaDatosTecnicos method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetListaDatosTecnicos() {
        System.out.println("getListaDatosTecnicos");
        List<CtrlFirmaDigitalRcx.DatosTecnicos> expResult = null;
        List<CtrlFirmaDigitalRcx.DatosTecnicos> result = instance.getListaDatosTecnicos();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setListaDatosTecnicos method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetListaDatosTecnicos() {
        System.out.println("setListaDatosTecnicos");
        List<CtrlFirmaDigitalRcx.DatosTecnicos> listaDatosTecnicos = null;
        instance.setListaDatosTecnicos(listaDatosTecnicos);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of init method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testInit() {
        System.out.println("init");
        
        instance.init();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of consultarRegistros method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testConsultarRegistros() {
        System.out.println("consultarRegistros");
        
        instance.consultarRegistros();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of presentarRegistro method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testPresentarRegistro() {
        System.out.println("presentarRegistro");
        RcXDataModel rcx = null;
        
        instance.presentarRegistro(rcx);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of validarContenido method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testValidarContenido() {
        System.out.println("validarContenido");
        
        instance.validarContenido();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getMensajeFinalizar method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    public void testGetMensajeFinalizar() {
        TestConfig.inicioPruebaMetodo("GetListaRangosSerialesSirc");
        String tipoFirmaVirtual = "V";
        String tipoFirmaFisico = "F";
        this.instance.setMensaje("Registro 1<br></br> registro 2");

        //Datos de seriales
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

        Map<String, Map<BigInteger, BigInteger>> serialesCaso1 = new HashMap<>();
        serialesCaso1.put(TipoRegistros.DEFUNCION.getTipo(), rcdCaso1);
        serialesCaso1.put(TipoRegistros.NACIMIENTO.getTipo(), rcnCaso1);
        serialesCaso1.put(TipoRegistros.MATRIMONIO.getTipo(),rcmCaso1);

        //Datos de nuip
        Map<BigInteger, BigInteger> nuipCaso1 = new HashMap<>();
        nuipCaso1.put(BigInteger.valueOf(121), BigInteger.valueOf(124));
        nuipCaso1.put(BigInteger.valueOf(335), BigInteger.valueOf(338));
        nuipCaso1.put(BigInteger.valueOf(1210), BigInteger.valueOf(1212));
        nuipCaso1.put(BigInteger.valueOf(1214), BigInteger.valueOf(1214));

        String caso1 = instance.getMensajeFinalizar(tipoFirmaFisico, serialesCaso1, nuipCaso1);
        String returnCaso1 = "El proceso finalizó satisfactoriamente. Finalice el proceso desde la "
                + "aplicación SRCWapp de firma digital de registros. Los seriales "
                + "<b>11 a 14, 18 a 19, 21 a 24, 26, 50, 53, 55, 57 a 64, 66, 178 a 182, 187 a 191, 194 a 195 </b> "
                + "y Los NUIP <b>121 a 124, 335 a 338, 1210 a 1212, 1214 </b> no se usaron ya que actualmente están asignados en el "
                + "<b>Sistema Integrado de Registro Civil &#9135; SIRC</b>. "
                + "Los seriales y NUIP generados fueron:";
        assertEquals(TestConfig.logCondicion("Se retorna el mensaje de token físico"), returnCaso1, caso1);

        String caso2 = instance.getMensajeFinalizar(tipoFirmaVirtual, serialesCaso1, nuipCaso1);
        String returnCaso2 = "El proceso finalizó satisfactoriamente. Los seriales "
                + "<b>11 a 14, 18 a 19, 21 a 24, 26, 50, 53, 55, 57 a 64, 66, 178 a 182, 187 a 191, 194 a 195 </b> "
                + "y Los NUIP <b>121 a 124, 335 a 338, 1210 a 1212, 1214 </b> no se usaron ya que actualmente están asignados "
                + "en el <b>Sistema Integrado de Registro Civil &#9135; SIRC</b>. "
                + "Los seriales y NUIP generados fueron:";
        assertEquals(TestConfig.logCondicion("Se retorna el mensaje de token virtual"), returnCaso2, caso2);

        //Caso3
        Map<BigInteger, BigInteger> rcnCaso3 = new HashMap<>();
        rcnCaso3.put(BigInteger.valueOf(178), BigInteger.valueOf(182));
        
        Map<BigInteger, BigInteger> rcmCaso3 = new HashMap<>();
        rcmCaso3.put(BigInteger.valueOf(200), BigInteger.valueOf(250));
        
        Map<BigInteger, BigInteger> rcdCaso3 = new HashMap<>();
        rcdCaso3.put(BigInteger.valueOf(3500), BigInteger.valueOf(3502));

        Map<String, Map<BigInteger, BigInteger>> serialesCaso3 = new HashMap<>();
        serialesCaso3.put(TipoRegistros.NACIMIENTO.getTipo(), rcnCaso3);
        serialesCaso3.put(TipoRegistros.MATRIMONIO.getTipo(), rcmCaso3);
        serialesCaso3.put(TipoRegistros.DEFUNCION.getTipo(), rcdCaso3);

        Map<BigInteger, BigInteger> nuipCaso3 = new HashMap<>();
        nuipCaso3.put(BigInteger.valueOf(121), BigInteger.valueOf(124));

        String caso3 = instance.getMensajeFinalizar(tipoFirmaFisico, serialesCaso3, nuipCaso3);

        String returnCaso3 =  "El proceso finalizó satisfactoriamente. Finalice el proceso desde la aplicación SRCWapp de firma digital de registros. "
                + "Los seriales <b>178 a 182, 200 a 250, 3500 a 3502 </b> y "
                + "Los NUIP <b>121 a 124 </b> no se usaron ya que actualmente están asignados en el "
                + "<b>Sistema Integrado de Registro Civil &#9135; SIRC</b>. "
                + "Los seriales y NUIP generados fueron:";

        assertEquals(TestConfig.logCondicion("Fisico: Genera mensaje con un solo rango de serial por tipo de registro y un rango para nuip"),returnCaso3, caso3);

        //Caso 4
        Map<String, Map<BigInteger, BigInteger>> serialesCaso4 = new HashMap<>();
        serialesCaso4.put(TipoRegistros.NACIMIENTO.getTipo(), rcnCaso3);
        
        String caso4 = instance.getMensajeFinalizar(tipoFirmaFisico, serialesCaso4, nuipCaso3);
        String returnCaso4 = "El proceso finalizó satisfactoriamente. "
                + "Finalice el proceso desde la aplicación SRCWapp de firma digital de registros. "
                + "Los seriales <b>178 a 182 </b> y Los NUIP <b>121 a 124 </b> "
                + "no se usaron ya que actualmente están asignados en el <b>Sistema Integrado de Registro Civil &#9135; SIRC</b>. "
                + "Los seriales y NUIP generados fueron:";

        assertEquals(TestConfig.logCondicion("Fisico: Recupera un mensaje apropiado con un solo rango de serial en un único tipo de registro y un rango NUIP"),returnCaso4, caso4);

        Map<String, Map<BigInteger, BigInteger>> serialesCaso5 = new HashMap<>();
        serialesCaso5.put(TipoRegistros.NACIMIENTO.getTipo(), rcnCaso3);
        
        Map<BigInteger, BigInteger> nuipCaso5 = new HashMap<>();
        
        String caso5 = instance.getMensajeFinalizar(tipoFirmaFisico, serialesCaso5, nuipCaso5);
        String returnCaso5 = "El proceso finalizó satisfactoriamente. "
                + "Finalice el proceso desde la aplicación SRCWapp de firma digital de registros. "
                + "Los seriales <b>178 a 182 </b> no se usaron ya que actualmente están asignados en el "
                + "<b>Sistema Integrado de Registro Civil &#9135; SIRC</b>. "
                + "Los seriales y NUIP generados fueron:";

        assertEquals(TestConfig.logCondicion("Fisico: Retorna el mensaje apropiado sin que existan rangos nuip usados, solo un rango serial usado en SIRC"), returnCaso5, caso5);
        
        //Caso 6
        Map<String, Map<BigInteger, BigInteger>> serialesCaso6 = new HashMap<>();
        Map<BigInteger, BigInteger> nuipCaso6 = new HashMap<>();
        nuipCaso6.put(BigInteger.ONE, BigInteger.TEN);
        
        String caso6 = instance.getMensajeFinalizar(tipoFirmaFisico, serialesCaso6, nuipCaso6);
        String returnCaso6 = "El proceso finalizó satisfactoriamente. "
                + "Finalice el proceso desde la aplicación SRCWapp de firma digital de registros. "
                + "Los NUIP <b>1 a 10 </b> no se usaron ya que actualmente están asignados en el "
                + "<b>Sistema Integrado de Registro Civil &#9135; SIRC</b>. "
                + "Los seriales y NUIP generados fueron:";
        
        assertEquals(TestConfig.logCondicion("Fisico: Imprime el mensaje apropiado cuando solo existe un rango NUIP, sin rangos de serial usados en SIRC"), returnCaso6, caso6);
        
        //Caso7
        Map<BigInteger, BigInteger> rcmCaso7 = new HashMap<>();
        rcmCaso7.put(BigInteger.ONE, BigInteger.ONE);
        Map<String, Map<BigInteger, BigInteger>> serialesCaso7 = new HashMap<>();
        serialesCaso7.put(TipoRegistros.MATRIMONIO.getTipo(), rcmCaso7);
        
        Map<BigInteger, BigInteger> nuipCaso7 = new HashMap<>();
        nuipCaso7.put(BigInteger.ONE, BigInteger.ONE);
        
        String caso7 = instance.getMensajeFinalizar(tipoFirmaFisico, serialesCaso7, nuipCaso7);
        String returnCaso7 = "El proceso finalizó satisfactoriamente. "
                + "Finalice el proceso desde la aplicación SRCWapp de firma digital de registros. "
                + "El serial <b>1 </b> y El NUIP <b>1 </b> no se usaron ya que actualmente están asignados en el "
                + "<b>Sistema Integrado de Registro Civil &#9135; SIRC</b>. "
                + "Los seriales y NUIP generados fueron:";
        
        assertEquals(TestConfig.logCondicion("Fisico: Se obtiene el mensaje adecuado cuando hay un solo valor de rango serial y de rango nuip"), returnCaso7, caso7);
        
        //Caso8
        Map<BigInteger, BigInteger> rcdCaso8 = new HashMap<>();
        rcdCaso8.put(BigInteger.ONE, BigInteger.ONE);
        Map<String, Map<BigInteger, BigInteger>> serialesCaso8 = new HashMap<>();
        serialesCaso8.put(TipoRegistros.DEFUNCION.getTipo(), rcdCaso8);
        Map<BigInteger, BigInteger> nuipCaso8 = new HashMap<>();
        
        String caso8 = instance.getMensajeFinalizar(tipoFirmaFisico, serialesCaso8, nuipCaso8);
        String returnCaso8 =  "El proceso finalizó satisfactoriamente. "
                + "Finalice el proceso desde la aplicación SRCWapp de firma digital de registros. "
                + "El serial <b>1 </b> no se usó ya que actualmente está asignado en el "
                + "<b>Sistema Integrado de Registro Civil &#9135; SIRC</b>. "
                + "Los seriales y NUIP generados fueron:";

        assertEquals(TestConfig.logCondicion("Fisico: Se obtiene el mensaje adecuado cuando hay un solo valor de rango serial sin rango NUIP"), returnCaso8, caso8);
        
        //Caso 9
        Map<String, Map<BigInteger, BigInteger>> serialesCaso9 = new HashMap<>();
        Map<BigInteger, BigInteger> nuipCaso9 = new HashMap<>();
        nuipCaso9.put(BigInteger.ONE, BigInteger.ONE);
        
        String caso9 = instance.getMensajeFinalizar(tipoFirmaFisico, serialesCaso9, nuipCaso9);
        String returnCaso9 = "El proceso finalizó satisfactoriamente. "
                + "Finalice el proceso desde la aplicación SRCWapp de firma digital de registros. "
                + "El NUIP <b>1 </b> no se usó ya que actualmente está asignado en el "
                + "<b>Sistema Integrado de Registro Civil &#9135; SIRC</b>. "
                + "Los seriales y NUIP generados fueron:";
        assertEquals(TestConfig.logCondicion("Fisico: Se obtiene el mensaje adecuado cuando hay un solo valor de rango NUIP, sin rango serial"), returnCaso9, caso9);
        
        //Caso 10
        Map<String, Map<BigInteger, BigInteger>> serialesCaso10 = new HashMap<>();
        Map<BigInteger, BigInteger> nuipCaso10 = new HashMap<>();
        
        String caso10 = instance.getMensajeFinalizar(tipoFirmaFisico, serialesCaso10, nuipCaso10);
        String returnCaso10 =  "El proceso finalizó satisfactoriamente. "
                + "Finalice el proceso desde la aplicación SRCWapp de firma digital de registros. "
                + "Los seriales y NUIP generados fueron:";
        
        assertEquals(TestConfig.logCondicion("Fisico: Se obtiene el mensaje apropiado cuando no existen rangos serial ni rangos nuip"), returnCaso10, caso10);
        
        //Caso 11
        Map<String, Map<BigInteger, BigInteger>> serialesCaso11 = null;
        Map<BigInteger, BigInteger> nuipCaso11 = null;
        
        String caso11 = instance.getMensajeFinalizar(tipoFirmaFisico, serialesCaso11, nuipCaso11);
        String returnCaso11 = "El proceso finalizó satisfactoriamente. "
                + "Finalice el proceso desde la aplicación SRCWapp de firma digital de registros. "
                + "Los seriales y NUIP generados fueron:";
        
        assertEquals(TestConfig.logCondicion("Fisico: Se obtiene el mensaje apropiado cuando los valores de rango serial y rango nuip son nulos"), returnCaso11, caso11);


        //firma virtual
        //Caso12 
        Map<BigInteger, BigInteger> rcnCaso12 = new HashMap<>();
        rcnCaso12.put(BigInteger.valueOf(178), BigInteger.valueOf(182));
        
        Map<BigInteger, BigInteger> rcmCaso12 = new HashMap<>();
        rcmCaso12.put(BigInteger.valueOf(200), BigInteger.valueOf(250));
        
        Map<BigInteger, BigInteger> rcdCaso12 = new HashMap<>();
        rcdCaso12.put(BigInteger.valueOf(3500), BigInteger.valueOf(3502));

        Map<String, Map<BigInteger, BigInteger>> serialesCaso12 = new HashMap<>();
        serialesCaso12.put(TipoRegistros.NACIMIENTO.getTipo(), rcnCaso3);
        serialesCaso12.put(TipoRegistros.MATRIMONIO.getTipo(), rcmCaso3);
        serialesCaso12.put(TipoRegistros.DEFUNCION.getTipo(), rcdCaso3);

        Map<BigInteger, BigInteger> nuipCaso12 = new HashMap<>();
        nuipCaso12.put(BigInteger.valueOf(121), BigInteger.valueOf(124));

        String caso12 = instance.getMensajeFinalizar(tipoFirmaVirtual, serialesCaso12, nuipCaso12);

        String returnCaso12 =  "El proceso finalizó satisfactoriamente. "
                + "Los seriales <b>178 a 182, 200 a 250, 3500 a 3502 </b> y "
                + "Los NUIP <b>121 a 124 </b> no se usaron ya que actualmente están asignados en el "
                + "<b>Sistema Integrado de Registro Civil &#9135; SIRC</b>. "
                + "Los seriales y NUIP generados fueron:";

        assertEquals(TestConfig.logCondicion("Virtual: Genera mensaje con un solo rango de serial por tipo de registro y un rango para nuip"),returnCaso12, caso12);

        //Caso 13
        Map<String, Map<BigInteger, BigInteger>> serialesCaso13 = new HashMap<>();
        
        Map<BigInteger, BigInteger> rcnCaso13 = new HashMap<>();
        rcnCaso13.put(BigInteger.valueOf(178), BigInteger.valueOf(182));
        serialesCaso13.put(TipoRegistros.NACIMIENTO.getTipo(), rcnCaso13);
        
        Map<BigInteger, BigInteger> nuipCaso13 = new HashMap<>();
        nuipCaso13.put(BigInteger.valueOf(121), BigInteger.valueOf(124));
        
        String caso13 = instance.getMensajeFinalizar(tipoFirmaVirtual, serialesCaso13, nuipCaso13);
        String returnCaso13 = "El proceso finalizó satisfactoriamente. "
                + "Los seriales <b>178 a 182 </b> y Los NUIP <b>121 a 124 </b> "
                + "no se usaron ya que actualmente están asignados en el <b>Sistema Integrado de Registro Civil &#9135; SIRC</b>. "
                + "Los seriales y NUIP generados fueron:";

        assertEquals(TestConfig.logCondicion("Virtual: Recupera un mensaje apropiado con un solo rango de serial en un único tipo de registro y un rango NUIP"),returnCaso13, caso13);

        //Caso 14
        Map<String, Map<BigInteger, BigInteger>> serialesCaso14 = new HashMap<>();
        serialesCaso14.put(TipoRegistros.NACIMIENTO.getTipo(), rcnCaso3);
        
        Map<BigInteger, BigInteger> nuipCaso14 = new HashMap<>();
        
        String caso14 = instance.getMensajeFinalizar(tipoFirmaVirtual, serialesCaso14, nuipCaso14);
        String returnCaso14 = "El proceso finalizó satisfactoriamente. "
                + "Los seriales <b>178 a 182 </b> no se usaron ya que actualmente están asignados en el "
                + "<b>Sistema Integrado de Registro Civil &#9135; SIRC</b>. "
                + "Los seriales y NUIP generados fueron:";

        assertEquals(TestConfig.logCondicion("Virtual: Retorna el mensaje apropiado sin que existan rangos nuip usados, solo un rango serial usado en SIRC"), returnCaso14, caso14);
        
        //Caso 15
        Map<String, Map<BigInteger, BigInteger>> serialesCaso15 = new HashMap<>();
        Map<BigInteger, BigInteger> nuipCaso15 = new HashMap<>();
        nuipCaso15.put(BigInteger.ONE, BigInteger.TEN);
        
        String caso15 = instance.getMensajeFinalizar(tipoFirmaVirtual, serialesCaso15, nuipCaso15);
        String returnCaso15 = "El proceso finalizó satisfactoriamente. "
                + "Los NUIP <b>1 a 10 </b> no se usaron ya que actualmente están asignados en el "
                + "<b>Sistema Integrado de Registro Civil &#9135; SIRC</b>. "
                + "Los seriales y NUIP generados fueron:";
        
        assertEquals(TestConfig.logCondicion("Virtual: Imprime el mensaje apropiado cuando solo existe un rango NUIP, sin rangos de serial usados en SIRC"), returnCaso15, caso15);

        //Caso16
        Map<BigInteger, BigInteger> rcmCaso16 = new HashMap<>();
        rcmCaso16.put(BigInteger.ONE, BigInteger.ONE);
        Map<String, Map<BigInteger, BigInteger>> serialesCaso16 = new HashMap<>();
        serialesCaso16.put(TipoRegistros.MATRIMONIO.getTipo(), rcmCaso7);
        
        Map<BigInteger, BigInteger> nuipCaso16 = new HashMap<>();
        nuipCaso16.put(BigInteger.ONE, BigInteger.ONE);
        
        String caso16 = instance.getMensajeFinalizar(tipoFirmaVirtual, serialesCaso16, nuipCaso16);
        String returnCaso16 = "El proceso finalizó satisfactoriamente. "
                + "El serial <b>1 </b> y El NUIP <b>1 </b> no se usaron ya que actualmente están asignados en el "
                + "<b>Sistema Integrado de Registro Civil &#9135; SIRC</b>. "
                + "Los seriales y NUIP generados fueron:";
        
        assertEquals(TestConfig.logCondicion("Virtual: Se obtiene el mensaje adecuado cuando hay un solo valor de rango serial y de rango nuip"), returnCaso16, caso16);

        //Caso17
        Map<BigInteger, BigInteger> rcdCaso17 = new HashMap<>();
        rcdCaso17.put(BigInteger.ONE, BigInteger.ONE);
        Map<String, Map<BigInteger, BigInteger>> serialesCaso17 = new HashMap<>();
        serialesCaso17.put(TipoRegistros.DEFUNCION.getTipo(), rcdCaso8);
        Map<BigInteger, BigInteger> nuipCaso17 = new HashMap<>();

        String caso17 = instance.getMensajeFinalizar(tipoFirmaVirtual, serialesCaso17, nuipCaso17);
        String returnCaso17 =  "El proceso finalizó satisfactoriamente. "
                + "El serial <b>1 </b> no se usó ya que actualmente está asignado en el "
                + "<b>Sistema Integrado de Registro Civil &#9135; SIRC</b>. "
                + "Los seriales y NUIP generados fueron:";

        assertEquals(TestConfig.logCondicion("Virtual: Se obtiene el mensaje adecuado cuando hay un solo valor de rango serial sin rango NUIP"), returnCaso17, caso17);
        
        //Caso 18
        Map<String, Map<BigInteger, BigInteger>> serialesCaso18 = new HashMap<>();
        Map<BigInteger, BigInteger> nuipCaso18 = new HashMap<>();
        nuipCaso18.put(BigInteger.ONE, BigInteger.ONE);
        
        String caso18 = instance.getMensajeFinalizar(tipoFirmaVirtual, serialesCaso18, nuipCaso18);
        String returnCaso18 = "El proceso finalizó satisfactoriamente. "
                + "El NUIP <b>1 </b> no se usó ya que actualmente está asignado en el "
                + "<b>Sistema Integrado de Registro Civil &#9135; SIRC</b>. "
                + "Los seriales y NUIP generados fueron:";
        assertEquals(TestConfig.logCondicion("Virtual: Se obtiene el mensaje adecuado cuando hay un solo valor de rango NUIP, sin rango serial"), returnCaso18, caso18);
        
        //Caso 19
        Map<String, Map<BigInteger, BigInteger>> serialesCaso19 = new HashMap<>();
        Map<BigInteger, BigInteger> nuipCaso19 = new HashMap<>();
        
        String caso19 = instance.getMensajeFinalizar(tipoFirmaVirtual, serialesCaso19, nuipCaso19);
        String returnCaso19 =  "El proceso finalizó satisfactoriamente. "
                + "Los seriales y NUIP generados fueron:";
        
        assertEquals(TestConfig.logCondicion("Virtual: Se obtiene el mensaje apropiado cuando no existen rangos serial ni rangos nuip"), returnCaso19, caso19);

        //Caso 20
        Map<String, Map<BigInteger, BigInteger>> serialesCaso20 = null;
        Map<BigInteger, BigInteger> nuipCaso20 = null;
        
        String caso20 = instance.getMensajeFinalizar(tipoFirmaVirtual, serialesCaso20, nuipCaso20);
        String returnCaso20 = "El proceso finalizó satisfactoriamente. "
                + "Los seriales y NUIP generados fueron:";

        assertEquals(TestConfig.logCondicion("Virtual: Se obtiene el mensaje apropiado cuando los valores de rango serial y rango nuip son nulos"), returnCaso20, caso20);
        
        //Caso 21
        Map<String, Map<BigInteger, BigInteger>> serialesCaso21 = new HashMap<>();
        Map<BigInteger, BigInteger> nuipCaso21 = new HashMap<>();
        nuipCaso21.put(BigInteger.ONE, BigInteger.ONE);
        nuipCaso21.put(new BigInteger("3"), new BigInteger("3"));
        nuipCaso21.put(new BigInteger("5"), new BigInteger("5"));
        
        String caso21 = instance.getMensajeFinalizar(tipoFirmaVirtual, serialesCaso21, nuipCaso21);
        String returnCaso21 = "El proceso finalizó satisfactoriamente. "
                + "Los NUIP <b>1, 3, 5 </b> no se usaron ya que actualmente están asignados en el "
                + "<b>Sistema Integrado de Registro Civil &#9135; SIRC</b>. "
                + "Los seriales y NUIP generados fueron:";
        assertEquals(TestConfig.logCondicion("Virtual: Se obtiene el mensaje adecuado cuando hay varios NUIP pero separados por mas de una unidad entre cada uno; sin rango serial"), returnCaso21, caso21);

        
        //Caso 22
        this.instance.setMensaje("registro 1<br></br>");
        Map<String, Map<BigInteger, BigInteger>> serialesCaso22 = null;
        Map<BigInteger, BigInteger> nuipCaso22 = null;
        
        String caso22 = instance.getMensajeFinalizar(tipoFirmaVirtual, serialesCaso22, nuipCaso22);
        String returnCaso22 = "El proceso finalizó satisfactoriamente. "
                + "El serial y NUIP generado fue:";

        assertEquals(TestConfig.logCondicion(
                "Virtual: Se obtiene el mensaje apropiado cuando los valores de "
                        + "rango serial y rango nuip son nulos. Se firma solo un registro"), 
                returnCaso22, 
                caso22);
        
        //Caso 23
        this.instance.setMensaje("Registro 1<br></br> registro 2");
        Map<BigInteger, BigInteger> rcdCaso23 = new HashMap<>();
        rcdCaso23.put(BigInteger.ONE, BigInteger.ONE);
        rcdCaso23.put(BigInteger.valueOf(2), BigInteger.valueOf(2));
        rcdCaso23.put(BigInteger.valueOf(3), BigInteger.valueOf(3));
        Map<String, Map<BigInteger, BigInteger>> serialesCaso23 = new HashMap<>();
        serialesCaso23.put(TipoRegistros.DEFUNCION.getTipo(), rcdCaso23);
        Map<BigInteger, BigInteger> nuipCaso23 = new HashMap<>();
        
        String caso23 = instance.getMensajeFinalizar(tipoFirmaVirtual, serialesCaso23, nuipCaso23);
        String returnCaso23 =  "El proceso finalizó satisfactoriamente. "
                + "Los seriales <b>1, 2, 3 </b> no se usaron ya que actualmente están asignados en el "
                + "<b>Sistema Integrado de Registro Civil &#9135; SIRC</b>. "
                + "Los seriales y NUIP generados fueron:";

        assertEquals(TestConfig.logCondicion(
                "Virtual: Se obtiene el mensaje adecuado cuando hay un solo valor de rango serial sin rango NUIP"),
                returnCaso23, caso23);
        

        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of agregarDificultad method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testAgregarDificultad() {
        System.out.println("agregarDificultad");
        String tipoRcx = "";
        Integer idRcx = null;
        String implicado = "";
        String imagen = "";
        String dificultad = "";
        
        instance.agregarDificultad(tipoRcx, idRcx, implicado, imagen, dificultad);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of validarDatos method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testValidarDatos() {
        System.out.println("validarDatos");
        
        boolean expResult = false;
        boolean result = instance.validarDatos();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
    /**
     * Test of validarDatosInicio method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testValidarDatosInicio() {
        System.out.println("validarDatosInicio");
        
        instance.validarDatosInicio();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
}

    /**
     * Test of validarConfrmar method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testValidarConfrmar() {
        System.out.println("validarConfrmar");
        
        instance.validarConfrmar();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of presentarConsolidadoTecnico method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testPresentarConsolidadoTecnico() {
        System.out.println("presentarConsolidadoTecnico");
        String tipo = "";
        
        instance.presentarConsolidadoTecnico(tipo);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of validarFirmaFuncionario method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testValidarFirmaFuncionario() {
        System.out.println("validarFirmaFuncionario");
        
        instance.validarFirmaFuncionario();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of validarCertificado method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testValidarCertificado() {
        System.out.println("validarCertificado");
        
        instance.validarCertificado();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of establecerPermisosArchivo method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testEstablecerPermisosArchivo() {
        System.out.println("establecerPermisosArchivo");
        File file = null;
        
        instance.establecerPermisosArchivo(file);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of throwError method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testThrowError() {
        System.out.println("throwError");
        
//        instance.throwError();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of generarDocumentos method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGenerarDocumentos() {
        System.out.println("generarDocumentos");
        
        instance.generarDocumentos();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of generarDocumentoRcd method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGenerarDocumentoRcd() {
        System.out.println("generarDocumentoRcd");
        Rcd rcd = null;
        Connection connection = null;
        
        Boolean expResult = null;
        Boolean result = instance.generarDocumentoRcd(rcd, connection);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of generarDocumentoRcm method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGenerarDocumentoRcm() {
        System.out.println("generarDocumentoRcm");
        Rcm rcm = null;
        Connection connection = null;
        
        Boolean expResult = null;
        Boolean result = instance.generarDocumentoRcm(rcm, connection);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of generarDocumentoRcn method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGenerarDocumentoRcn() {
        System.out.println("generarDocumentoRcn");
        Rcn rcn = null;
        Connection connection = null;
        
        Boolean expResult = null;
        Boolean result = instance.generarDocumentoRcn(rcn, connection);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of obtenerFirmaFuncionario method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testObtenerFirmaFuncionario() {
        System.out.println("obtenerFirmaFuncionario");
        
        InputStream expResult = null;
        InputStream result = instance.obtenerFirmaFuncionario();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of guardarImagenLibroVarios method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGuardarImagenLibroVarios() {
        System.out.println("guardarImagenLibroVarios");
        InputStream firmaDeclarante = null;
        InputStream huellaDeclarante = null;
        InputStream firmaAutorizado = null;
        String nombreFuncionario = "";
        String serial = "";
        Date fechaInscrpcion = null;
        String tipoRegistro = "";
        
        //instance.guardarImagenLibroVarios(firmaDeclarante, huellaDeclarante, firmaAutorizado, nombreFuncionario, serial, fechaInscrpcion, tipoRegistro);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of obtenerImagenImplicado method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testObtenerImagenImplicado() {
        System.out.println("obtenerImagenImplicado");
        String tipoRcx = "";
        Integer idRcx = null;
        String claseDoc = "";
        String numDoc = "";
        String tipoImagen = "";
        String tipoImplicado = "";
        Boolean huellaIzquierda = null;
        
        InputStream expResult = null;
        InputStream result = instance.obtenerImagenImplicado(tipoRcx, idRcx, claseDoc, numDoc, tipoImagen, tipoImplicado, huellaIzquierda);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of obtenerDificultadImplicado method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testObtenerDificultadImplicado() {
        System.out.println("obtenerDificultadImplicado");
        String tipoRcx = "";
        Integer idRcx = null;
        String claseDoc = "";
        String numDoc = "";
        String tipoImagen = "";
        String tipoImplicado = "";
        Boolean huellaIzquierda = null;
        
        String expResult = "";
        String result = instance.obtenerDificultadImplicado(tipoRcx, idRcx, claseDoc, numDoc, tipoImagen, tipoImplicado, huellaIzquierda);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of obtenerImagenFirmaRuego method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testObtenerImagenFirmaRuego() {
        System.out.println("obtenerImagenFirmaRuego");
        String tipoRcx = "";
        Integer idRcx = null;
        String tipoImagen = "";
        
        InputStream expResult = null;
        InputStream result = instance.obtenerImagenFirmaRuego(tipoRcx, idRcx, tipoImagen);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of obtenerInfoFirmaRuego method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testObtenerInfoFirmaRuego() {
        System.out.println("obtenerInfoFirmaRuego");
        String tipoRcx = "";
        Integer idRcx = null;
        
        String expResult = "";
        String result = instance.obtenerInfoFirmaRuego(tipoRcx, idRcx);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of obtenerParametroNotasJasper method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testObtenerParametroNotasJasper() {
        System.out.println("obtenerParametroNotasJasper");
        List<Notas> notas = null;
        
        String expResult = "";
        String result = instance.obtenerParametroNotasJasper(notas);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of edad method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testEdad() {
        System.out.println("edad");
        String fechaNac = "";
        
        int expResult = 0;
        int result = instance.edad(fechaNac);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of convertirANumero method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testConvertirANumero() {
        System.out.println("convertirANumero");
        String valor = "";
        
        String expResult = "";
        String result = instance.convertirANumero(valor);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of ajustarLongitud method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testAjustarLongitud() {
        System.out.println("ajustarLongitud");
        String codigo = "";
        Integer digitos = null;
        String relleno = "";
        Boolean izquierda = null;
        
        String expResult = "";
        String result = instance.ajustarLongitud(codigo, digitos, relleno, izquierda);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isEnabledSpace method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testIsEnabledSpace() {
        System.out.println("isEnabledSpace");
        int longitudNota = 0;
        int numLinea = 0;
        String tipoRcx = "";
        boolean firmanteRuego = false;
        
        boolean expResult = false;
        boolean result = instance.isEnabledSpace(longitudNota, numLinea, tipoRcx, firmanteRuego);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of existeNotas method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testExisteNotas() {
        System.out.println("existeNotas");
        String notas = "";
        
        boolean expResult = false;
        boolean result = instance.existeNotas(notas);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of consultarImagen method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testConsultarImagen() {
        System.out.println("consultarImagen");
        
        instance.consultarImagen();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of cerrarAntecedente method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testCerrarAntecedente() {
        System.out.println("cerrarAntecedente");
        
        instance.cerrarAntecedente();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getMensaje method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetMensaje() {
        System.out.println("getMensaje");
        
        String expResult = "";
        String result = instance.getMensaje();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setMensaje method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetMensaje() {
        System.out.println("setMensaje");
        String mensaje = "";
        
        instance.setMensaje(mensaje);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getProceso method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetProceso() {
        System.out.println("getProceso");
        
        String expResult = "";
        String result = instance.getProceso();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setProceso method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetProceso() {
        System.out.println("setProceso");
        String proceso = "";
        
        instance.setProceso(proceso);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getListaRcx method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetListaRcx() {
        System.out.println("getListaRcx");
        
        List<RcXDataModel> expResult = null;
        List<RcXDataModel> result = instance.getListaRcx();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setListaRcx method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetListaRcx() {
        System.out.println("setListaRcx");
        List<RcXDataModel> listaRcx = null;
        
        instance.setListaRcx(listaRcx);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getRcxSeleccionados method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetRcxSeleccionados() {
        System.out.println("getRcxSeleccionados");
        
        List<RcXDataModel> expResult = null;
        List<RcXDataModel> result = instance.getRcxSeleccionados();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setRcxSeleccionados method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetRcxSeleccionados() {
        System.out.println("setRcxSeleccionados");
        List<RcXDataModel> rcxSeleccionados = null;
        
        instance.setRcxSeleccionados(rcxSeleccionados);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getRcxActual method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetRcxActual() {
        System.out.println("getRcxActual");
        
        RcXDataModel expResult = null;
        RcXDataModel result = instance.getRcxActual();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setRcxActual method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetRcxActual() {
        System.out.println("setRcxActual");
        RcXDataModel rcxActual = null;
        
        instance.setRcxActual(rcxActual);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getAceptarContenido method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetAceptarContenido() {
        System.out.println("getAceptarContenido");
        
        String expResult = "";
        String result = instance.getAceptarContenido();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setAceptarContenido method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetAceptarContenido() {
        System.out.println("setAceptarContenido");
        String aceptarContenido = "";
        
        instance.setAceptarContenido(aceptarContenido);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getContinuarFirma method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetContinuarFirma() {
        System.out.println("getContinuarFirma");
        
        Boolean expResult = null;
        Boolean result = instance.getContinuarFirma();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setContinuarFirma method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetContinuarFirma() {
        System.out.println("setContinuarFirma");
        Boolean continuarFirma = null;
        
        instance.setContinuarFirma(continuarFirma);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getLibroVarios method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetLibroVarios() {
        System.out.println("getLibroVarios");
        
        LibroVarios expResult = null;
        LibroVarios result = instance.getLibroVarios();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setLibroVarios method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetLibroVarios() {
        System.out.println("setLibroVarios");
        LibroVarios libroVarios = null;
        
        instance.setLibroVarios(libroVarios);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getListaHijoLegitimo method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetListaHijoLegitimo() {
        System.out.println("getListaHijoLegitimo");
        
        List<HijoLegitimo> expResult = null;
        List<HijoLegitimo> result = instance.getListaHijoLegitimo();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setListaHijoLegitimo method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetListaHijoLegitimo() {
        System.out.println("setListaHijoLegitimo");
        List<HijoLegitimo> listaHijoLegitimo = null;
        
        instance.setListaHijoLegitimo(listaHijoLegitimo);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getObservacionFirmaDigital method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetObservacionFirmaDigital() {
        System.out.println("getObservacionFirmaDigital");
        
        String expResult = "";
        String result = instance.getObservacionFirmaDigital();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setObservacionFirmaDigital method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetObservacionFirmaDigital() {
        System.out.println("setObservacionFirmaDigital");
        String observacionFirmaDigital = "";
        
        instance.setObservacionFirmaDigital(observacionFirmaDigital);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getJasperBean method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetJasperBean() {
        System.out.println("getJasperBean");
        
        JasperBean expResult = null;
        JasperBean result = instance.getJasperBean();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setJasperBean method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetJasperBean() {
        System.out.println("setJasperBean");
        JasperBean jasperBean = null;
        
        instance.setJasperBean(jasperBean);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getSerialRcxDigitalBean method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetSerialRcxDigitalBean() {
        System.out.println("getSerialRcxDigitalBean");
        
        SerialRcxDigitalBean expResult = null;
        SerialRcxDigitalBean result = instance.getSerialRcxDigitalBean();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setSerialRcxDigitalBean method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetSerialRcxDigitalBean() {
        System.out.println("setSerialRcxDigitalBean");
        SerialRcxDigitalBean serialRcxDigitalBean = null;
        
        instance.setSerialRcxDigitalBean(serialRcxDigitalBean);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getPdfDinamico method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetPdfDinamico() {
        System.out.println("getPdfDinamico");
        
        String expResult = "";
        String result = instance.getPdfDinamico();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setPdfDinamico method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetPdfDinamico() {
        System.out.println("setPdfDinamico");
        String pdfDinamico = "";
        
        instance.setPdfDinamico(pdfDinamico);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getImagenAntecedentes method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetImagenAntecedentes() {
        System.out.println("getImagenAntecedentes");
        
        String expResult = "";
        String result = instance.getImagenAntecedentes();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setImagenAntecedentes method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetImagenAntecedentes() {
        System.out.println("setImagenAntecedentes");
        String imagenAntecedentes = "";
        
        instance.setImagenAntecedentes(imagenAntecedentes);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getFirmaFuncionario method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetFirmaFuncionario() {
        System.out.println("getFirmaFuncionario");
        
        Firmahuelladigital expResult = null;
        Firmahuelladigital result = instance.getFirmaFuncionario();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setFirmaFuncionario method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetFirmaFuncionario() {
        System.out.println("setFirmaFuncionario");
        Firmahuelladigital firmaFuncionario = null;
        
        instance.setFirmaFuncionario(firmaFuncionario);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getDescDocAntecedente method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetDescDocAntecedente() {
        System.out.println("getDescDocAntecedente");
        
        String expResult = "";
        String result = instance.getDescDocAntecedente();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setDescDocAntecedente method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetDescDocAntecedente() {
        System.out.println("setDescDocAntecedente");
        String descDocAntecedente = "";
        
        instance.setDescDocAntecedente(descDocAntecedente);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getAntecedenteRcxService method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetAntecedenteRcxService() {
        System.out.println("getAntecedenteRcxService");
        
        CtrlAsociarAntecedenteRcx expResult = null;
        CtrlAsociarAntecedenteRcx result = instance.getAntecedenteRcxService();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setAntecedenteRcxService method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetAntecedenteRcxService() {
        System.out.println("setAntecedenteRcxService");
        CtrlAsociarAntecedenteRcx antecedenteRcxService = null;
        
        instance.setAntecedenteRcxService(antecedenteRcxService);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getOficina method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetOficina() {
        System.out.println("getOficina");
        
        Oficina expResult = null;
        Oficina result = instance.getOficina();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setOficina method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetOficina() {
        System.out.println("setOficina");
        Oficina oficina = null;
        
        instance.setOficina(oficina);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getPresentarActa method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetPresentarActa() {
        System.out.println("getPresentarActa");
        
        Boolean expResult = null;
        Boolean result = instance.getPresentarActa();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setPresentarActa method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetPresentarActa() {
        System.out.println("setPresentarActa");
        Boolean presentarActa = null;
        
        instance.setPresentarActa(presentarActa);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getActaComplementaria method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetActaComplementaria() {
        System.out.println("getActaComplementaria");
        
        Actacomplementaria expResult = null;
        Actacomplementaria result = instance.getActaComplementaria();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setActaComplementaria method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetActaComplementaria() {
        System.out.println("setActaComplementaria");
        Actacomplementaria actaComplementaria = null;
        
        instance.setActaComplementaria(actaComplementaria);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isHabilitarFirma method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testIsHabilitarFirma() {
        System.out.println("isHabilitarFirma");
        
        boolean expResult = false;
        boolean result = instance.isHabilitarFirma();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setHabilitarFirma method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetHabilitarFirma() {
        System.out.println("setHabilitarFirma");
        boolean habilitarFirma = false;
        
        instance.setHabilitarFirma(habilitarFirma);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getVerAntecedente method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetVerAntecedente() {
        System.out.println("getVerAntecedente");
        
        Boolean expResult = null;
        Boolean result = instance.getVerAntecedente();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setVerAntecedente method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetVerAntecedente() {
        System.out.println("setVerAntecedente");
        Boolean verAntecedente = null;
        
        instance.setVerAntecedente(verAntecedente);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getPdfDinamicoActa method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetPdfDinamicoActa() {
        System.out.println("getPdfDinamicoActa");
        
        String expResult = "";
        String result = instance.getPdfDinamicoActa();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setPdfDinamicoActa method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetPdfDinamicoActa() {
        System.out.println("setPdfDinamicoActa");
        String pdfDinamicoActa = "";
        
        instance.setPdfDinamicoActa(pdfDinamicoActa);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getUsuarioCert method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetUsuarioCert() {
        System.out.println("getUsuarioCert");
        
        String expResult = "";
        String result = instance.getUsuarioCert();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setUsuarioCert method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetUsuarioCert() {
        System.out.println("setUsuarioCert");
        String usuarioCert = "";
        
        instance.setUsuarioCert(usuarioCert);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getClaveCert method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetClaveCert() {
        System.out.println("getClaveCert");
        
        String expResult = "";
        String result = instance.getClaveCert();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setClaveCert method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetClaveCert() {
        System.out.println("setClaveCert");
        String claveCert = "";
        
        instance.setClaveCert(claveCert);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getListaCertificados method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetListaCertificados() {
        System.out.println("getListaCertificados");
        
        List<Certificado> expResult = null;
        List<Certificado> result = instance.getListaCertificados();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setListaCertificados method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetListaCertificados() {
        System.out.println("setListaCertificados");
        List<Certificado> listaCertificados = null;
        
        instance.setListaCertificados(listaCertificados);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getCertificado method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetCertificado() {
        System.out.println("getCertificado");
        
        Certificado expResult = null;
        Certificado result = instance.getCertificado();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setCertificado method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetCertificado() {
        System.out.println("setCertificado");
        Certificado certificado = null;
        
        instance.setCertificado(certificado);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getIdCert method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetIdCert() {
        System.out.println("getIdCert");
        
        String expResult = "";
        String result = instance.getIdCert();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setIdCert method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetIdCert() {
        System.out.println("setIdCert");
        String idCert = "";
        
        instance.setIdCert(idCert);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getPdfDinamicoLibroVarios method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetPdfDinamicoLibroVarios() {
        System.out.println("getPdfDinamicoLibroVarios");
        
        String expResult = "";
        String result = instance.getPdfDinamicoLibroVarios();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setPdfDinamicoLibroVarios method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetPdfDinamicoLibroVarios() {
        System.out.println("setPdfDinamicoLibroVarios");
        String pdfDinamicoLibroVarios = "";
        
        instance.setPdfDinamicoLibroVarios(pdfDinamicoLibroVarios);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getPresentarConfirmacion method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetPresentarConfirmacion() {
        System.out.println("getPresentarConfirmacion");
        
        String expResult = "";
        String result = instance.getPresentarConfirmacion();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setPresentarConfirmacion method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetPresentarConfirmacion() {
        System.out.println("setPresentarConfirmacion");
        String presentarConfirmacion = "";
        
        instance.setPresentarConfirmacion(presentarConfirmacion);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTipoFirma method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetTipoFirma() {
        System.out.println("getTipoFirma");
        
        String expResult = "";
        String result = instance.getTipoFirma();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setTipoFirma method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testSetTipoFirma() {
        System.out.println("setTipoFirma");
        String tipoFirma = "";
        
        instance.setTipoFirma(tipoFirma);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getAdicionMensajeError method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    public void testGetAdicionMensajeError() {
        TestConfig.inicioPruebaMetodo("GetAdicionMensajeError");
        
        Map<String, Map<BigInteger, BigInteger>> serialesCaso1 = new HashMap<>();
        
        Map<BigInteger, BigInteger> rcnCaso1 = new HashMap<>();
        rcnCaso1.put(BigInteger.valueOf(178), BigInteger.valueOf(182));
        serialesCaso1.put(TipoRegistros.NACIMIENTO.getTipo(), rcnCaso1);
        
        Map<BigInteger, BigInteger> nuipCaso1 = new HashMap<>();
        nuipCaso1.put(BigInteger.valueOf(121), BigInteger.valueOf(124));
        
        CtrlFirmaDigitalRcx instance = new CtrlFirmaDigitalRcx();
        
        Object[] caso1 = instance.getAdicionMensajeError(serialesCaso1, nuipCaso1);
        String esperadoCaso1 = "Los seriales 178 a 182 y Los NUIP 121 a 124 "
                + "no se usaron ya que actualmente están asignados en el Sistema Integrado de Registro Civil - SIRC.";

        assertEquals(TestConfig.logCondicion("Recupera un mensaje apropiado con un solo rango de serial"
                + " en un único tipo de registro y un rango NUIP"),
                esperadoCaso1, 
                caso1[0]);

        //Caso 2
        Map<String, Map<BigInteger, BigInteger>> serialesCaso2 = new HashMap<>();
        Map<BigInteger, BigInteger> nuipCaso2 = new HashMap<>();
        
        Object[] caso2 = instance.getAdicionMensajeError(serialesCaso2, nuipCaso2);
        String esperadoCaso2 =  "";
        
        assertEquals(
                TestConfig.logCondicion("Se retorna un mensaje sin contenido"), 
                esperadoCaso2,
                caso2[0]);

        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of anular method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testAnular() {
        System.out.println("anular");
        CtrlFirmaDigitalRcx instance = new CtrlFirmaDigitalRcx();
        instance.anular();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of aprobar method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testAprobar() {
        System.out.println("aprobar");
        CtrlFirmaDigitalRcx instance = new CtrlFirmaDigitalRcx();
        instance.aprobar();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of presentarActaComplementaria method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testPresentarActaComplementaria() {
        System.out.println("presentarActaComplementaria");
        CtrlFirmaDigitalRcx instance = new CtrlFirmaDigitalRcx();
        instance.presentarActaComplementaria();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of presentarAntecedente method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testPresentarAntecedente() {
        System.out.println("presentarAntecedente");
        CtrlFirmaDigitalRcx instance = new CtrlFirmaDigitalRcx();
        instance.presentarAntecedente();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of presentarLibroVarios method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testPresentarLibroVarios() {
        System.out.println("presentarLibroVarios");
        CtrlFirmaDigitalRcx instance = new CtrlFirmaDigitalRcx();
        instance.presentarLibroVarios();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of informacionTecnica method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testInformacionTecnica() {
        System.out.println("informacionTecnica");
        RcXDataModel registro = null;
        Boolean presentarDatos = null;
        CtrlFirmaDigitalRcx instance = new CtrlFirmaDigitalRcx();
        instance.informacionTecnica(registro, presentarDatos);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of validarFirmas method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testValidarFirmas() {
        System.out.println("validarFirmas");
        RcXDataModel registro = null;
        CtrlFirmaDigitalRcx instance = new CtrlFirmaDigitalRcx();
        String expResult = "";
        String result = instance.validarFirmas(registro);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getMensajesFinalizarEnVista method, of class CtrlFirmaDigitalRcx.
     */
    @Test
    @Ignore
    public void testGetMensajesFinalizarEnVista() {
        System.out.println("getMensajesFinalizarEnVista");
        String tipoFirma = "";
        CtrlFirmaDigitalRcx instance = new CtrlFirmaDigitalRcx();
        String expResult = "";
        String result = instance.getMensajesFinalizarEnVista(tipoFirma);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
}
