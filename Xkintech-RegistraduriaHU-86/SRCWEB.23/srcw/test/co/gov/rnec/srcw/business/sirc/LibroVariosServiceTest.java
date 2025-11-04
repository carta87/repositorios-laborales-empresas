/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.sirc;

import co.gov.rnec.srcw.business.dto.LibroVariosDTO;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.OficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.RcnDao;
import co.gov.rnec.srcw.dataaccess.dao.SgrUsuarioDao;
import co.gov.rnec.srcw.model.ActoLibroVarios;
import co.gov.rnec.srcw.model.CodLibroVarios;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import java.util.Date;
import java.util.List;
import javax.naming.NamingException;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import resources.TestConfig;

/**
 *
 * @author cesar.cañas
 */
public class LibroVariosServiceTest {
    
    
    @BeforeClass
    public static void setUpClass() throws NamingException {
        TestConfig.setUpDBConnection();
        TestConfig.inicioPruebaClase("LibroVariosService");
    }
    
    @AfterClass
    public static void tearDownClass() {
    }
    private Oficina oficinaExistente;
    private Rcn rcnExistente;
    private ActoLibroVarios actoLibroVarios;
    private SgrUsuario usuario;
    
    @Before
    public void setUp() {
        OficinaDao oficinaCtrl = new OficinaDao();
        this.oficinaExistente = oficinaCtrl.buscarOficinaPorId("AYA").get(0);
        RcnDao rcnDao = new RcnDao();
        this.rcnExistente = rcnDao.buscarPorId(1000);
        
        JpaGenericController<ActoLibroVarios> actoLibroVariosDao = new JpaGenericController<>(ActoLibroVarios.class);
        this.actoLibroVarios = actoLibroVariosDao.findEntities(1, 1).get(0);
        
        SgrUsuarioDao usuarioDao = new SgrUsuarioDao();
        this.usuario = usuarioDao.buscarUsuario("CCAÑAS");
    }
    
    @After
    public void tearDown() {
    }

    /**
     * Test of consultarActos method, of class LibroVariosService.
     */
    @Test
    public void testConsultarActos() {
        System.out.println("consultarActos");
        LibroVariosService instance = new LibroVariosService();
        List<ActoLibroVarios> expResult = null;
        List<ActoLibroVarios> result = instance.consultarActos();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of validarDocumentoRegistrado method, of class LibroVariosService.
     */
    @Test
    public void testValidarDocumentoRegistrado() {
        System.out.println("validarDocumentoRegistrado");
        String claseDocReg = "";
        String numDocReg = "";
        String ofiDocReg = "";
        String fecDocReg = null;
        LibroVariosService instance = new LibroVariosService();
        String expResult = "";
        Boolean result = instance.validarDocumentoRegistrado(claseDocReg, numDocReg, ofiDocReg, fecDocReg);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of consultarConsecutivo method, of class LibroVariosService.
     */
    @Test
    public void testConsultarConsecutivo() throws Exception {
        System.out.println("consultarConsecutivo");
        Integer periodo = 2019;
        Oficina oficina = mock(Oficina.class);
        when(oficina.getCodOficina()).thenReturn("AHC");
        
        LibroVariosService instance = new LibroVariosService();
        Integer expResult = null;
        CodLibroVarios result = instance.consultarConsecutivo(periodo, oficina);
        assertNotNull(result);
    }

    /**
     * Test of getNombreDeclarante method, of class LibroVariosService.
     */
    @Test
    public void testGetNombreDeclarante() {
        System.out.println("getNombreDeclarante");
        Rcn registroRCN = null;
        LibroVariosService instance = new LibroVariosService();
        String expResult = "";
        String result = instance.getNombreDeclarante(registroRCN);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getDocDeclarante method, of class LibroVariosService.
     */
    @Test
    public void testGetDocDeclarante() {
        System.out.println("getDocDeclarante");
        Rcn registroRCN = null;
        LibroVariosService instance = new LibroVariosService();
        String expResult = "";
        String result = instance.getDocDeclarante(registroRCN);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getNombreInscrito method, of class LibroVariosService.
     */
    @Test
    public void testGetNombreInscrito() {
        System.out.println("getNombreInscrito");
        Rcn registroRCN = null;
        LibroVariosService instance = new LibroVariosService();
        String expResult = "";
        String result = instance.getNombreInscrito(registroRCN);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of guardar method, of class LibroVariosService.
     */
    @Test
    public void testGuardar() throws Exception {
        LibroVariosService instance = new LibroVariosService();

        System.out.println("guardar");
        LibroVariosDTO libroVariosDTO = new LibroVariosDTO();

        //Configuración de datos
        libroVariosDTO.setRegistroRcn(this.rcnExistente);
        libroVariosDTO.setTipoRegistro("RCN");
        libroVariosDTO.setInfoPersonasBeneficiadas("infoPersonasBeneficiadas");
        libroVariosDTO.setActoSeleccionado(this.actoLibroVarios);
        libroVariosDTO.setInfoObservaciones("Observaciones");
        libroVariosDTO.setUsuario(this.usuario);
        libroVariosDTO.setClaseDocumentoRegistrado("Biblia");
        libroVariosDTO.setNumeroDocumentoRegistrado("123");
        libroVariosDTO.setFechaDocumentoRegistrado(new Date());
        libroVariosDTO.setOficinaDocumentoRegistrado("Oficina documento registrado");
        
        Boolean expResult = null;
        Boolean result = instance.guardar(libroVariosDTO);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of validarDocumentoRegistrado method, of class LibroVariosService.
     */
    @Test
    public void testValidarDocumentoRegistrado_LibroVariosDTO() {
        System.out.println("validarDocumentoRegistrado");
        LibroVariosDTO libroVariosDTO = null;
        LibroVariosService instance = new LibroVariosService();
        boolean expResult = false;
        boolean result = instance.validarDocumentoRegistrado(libroVariosDTO);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of validarClaseDocumentoRegistrado method, of class LibroVariosService.
     */
    @Test
    public void testValidarClaseDocumentoRegistrado() {
        System.out.println("validarClaseDocumentoRegistrado");
        LibroVariosDTO libroVariosDTO = null;
        LibroVariosService instance = new LibroVariosService();
        boolean expResult = false;
        boolean result = instance.validarClaseDocumentoRegistrado(libroVariosDTO);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
