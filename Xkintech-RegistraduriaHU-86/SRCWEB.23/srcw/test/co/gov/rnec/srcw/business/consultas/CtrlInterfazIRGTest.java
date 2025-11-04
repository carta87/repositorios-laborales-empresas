/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.consultas;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author cesar.cañas
 */
public class CtrlInterfazIRGTest {
    
    public CtrlInterfazIRGTest() {
    }
    
    @BeforeClass
    public static void setUpClass() {
    }
    
    @AfterClass
    public static void tearDownClass() {
    }
    
    @Before
    public void setUp() {
    }
    
    @After
    public void tearDown() {
    }

    /**
     * Test of crearArchivo method, of class CtrlInterfazIRG.
     */
    @Test
    public void testCrearArchivo() {
        System.out.println("crearArchivo");
        String tipoOficina = "";
        CtrlInterfazIRG instance = new CtrlInterfazIRG();
        instance.crearArchivo(tipoOficina);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of procesarInscripcionRCN method, of class CtrlInterfazIRG.
     */
    @Test
    public void testProcesarInscripcionRCN() {
        System.out.println("procesarInscripcionRCN");
        String tipoOficina = "";
        CtrlInterfazIRG instance = new CtrlInterfazIRG();
        instance.procesarInscripcionRCN(tipoOficina);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of procesarRemplazoRCN method, of class CtrlInterfazIRG.
     */
    @Test
    public void testProcesarRemplazoRCN() {
        System.out.println("procesarRemplazoRCN");
        String tipoOficina = "";
        CtrlInterfazIRG instance = new CtrlInterfazIRG();
        instance.procesarRemplazoRCN(tipoOficina);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of procesarInscripcionRCM method, of class CtrlInterfazIRG.
     */
    @Test
    public void testProcesarInscripcionRCM() {
        System.out.println("procesarInscripcionRCM");
        String tipoOficina = "";
        CtrlInterfazIRG instance = new CtrlInterfazIRG();
        instance.procesarInscripcionRCM(tipoOficina);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of procesarRemplazoRCM method, of class CtrlInterfazIRG.
     */
    @Test
    public void testProcesarRemplazoRCM() {
        System.out.println("procesarRemplazoRCM");
        String tipoOficina = "";
        CtrlInterfazIRG instance = new CtrlInterfazIRG();
        instance.procesarRemplazoRCM(tipoOficina);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of procesarInscripcionRCD method, of class CtrlInterfazIRG.
     */
    @Test
    public void testProcesarInscripcionRCD() {
        System.out.println("procesarInscripcionRCD");
        String tipoOficina = "";
        CtrlInterfazIRG instance = new CtrlInterfazIRG();
        instance.procesarInscripcionRCD(tipoOficina);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of procesarRemplazoRCD method, of class CtrlInterfazIRG.
     */
    @Test
    public void testProcesarRemplazoRCD() {
        System.out.println("procesarRemplazoRCD");
        String tipoOficina = "";
        CtrlInterfazIRG instance = new CtrlInterfazIRG();
        instance.procesarRemplazoRCD(tipoOficina);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of enviarCorreo method, of class CtrlInterfazIRG.
     */
    @Test
    public void testEnviarCorreo() {
        System.out.println("enviarCorreo");
        CtrlInterfazIRG instance = new CtrlInterfazIRG();
        instance.enviarCorreo();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of limpiarHistórico method, of class CtrlInterfazIRG.
     */
    @Test
    public void testLimpiarHistórico() {
        System.out.println("limpiarHist\u00f3rico");
        CtrlInterfazIRG instance = new CtrlInterfazIRG();
        instance.limpiarHistórico();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getArchivoGenerado method, of class CtrlInterfazIRG.
     */
    @Test
    public void testGetArchivoGenerado() {
        System.out.println("getArchivoGenerado");
        CtrlInterfazIRG instance = new CtrlInterfazIRG();
        boolean expResult = false;
        boolean result = instance.getArchivoGenerado();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setArchivoGenerado method, of class CtrlInterfazIRG.
     */
    @Test
    public void testSetArchivoGenerado() {
        System.out.println("setArchivoGenerado");
        boolean archivoGenerado = false;
        CtrlInterfazIRG instance = new CtrlInterfazIRG();
        instance.setArchivoGenerado(archivoGenerado);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
