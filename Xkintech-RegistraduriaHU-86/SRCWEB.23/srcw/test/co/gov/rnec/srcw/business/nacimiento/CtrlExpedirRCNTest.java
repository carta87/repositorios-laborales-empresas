/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.nacimiento;

import co.gov.rnec.srcw.business.dto.TiposDocRCxDTO;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.GrupoSang;
import co.gov.rnec.srcw.model.GrupoSangPK;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.TipoAntecedenteNotaRCx;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoDocRCx;
import co.gov.rnec.srcw.model.TipoFiliacion;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.model.sgr.SgrOpcionMenu;
import co.gov.rnec.srcw.model.sgr.SgrPerfil;
import co.gov.rnec.srcw.model.sgr.SgrRolesSistema;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import javax.naming.NamingException;
import javax.servlet.http.HttpSession;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;
import org.junit.Ignore;
import resources.TestConfig;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 *
 * @author cesar.cañas
 */
public class CtrlExpedirRCNTest {

    private Pais pais;
    private Depto depto;
    private Mpio mpio;
    private CtrlExpedirRCN instance;
    
    @BeforeClass
    public static void setUpClass() throws NamingException {
        TestConfig.setUpDBConnection();
        TestConfig.inicioPruebaClase("CtrlExpedirRCN");
    }
    
    @AfterClass
    public static void tearDownClass() {
    }
    
    @Before
    public void setUp() {
        this.instance = new CtrlExpedirRCN();
        //Datos de ubicación usados en las pruebas
        JpaGenericController<Pais> paisCtrl = new JpaGenericController<>(Pais.class);
        JpaGenericController<Depto> deptoCtrl = new JpaGenericController<>(Depto.class);
        JpaGenericController<Mpio> MpioCtrl = new JpaGenericController<>(Mpio.class);
        this.pais = paisCtrl.find(24400);
        this.depto = deptoCtrl.find(Short.valueOf("15"));
        this.mpio = MpioCtrl.find(15013);
    }
    
    @After
    public void tearDown() {
    }

    /**
     * Test of getMsgResultado method, of class CtrlExpedirRCN.
     */
    @Test
    @Ignore
    public void testGetMsgResultado() {
        System.out.println("getMsgResultado");
        
        String expResult = "";
        String result = instance.getMsgResultado();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getDocAntecedentes method, of class CtrlExpedirRCN.
     */
    @Test
    @Ignore
    public void testGetDocAntecedentes() {
        System.out.println("getDocAntecedentes");
        
        List<TipoDocAntecedente> expResult = null;
        List<TipoDocAntecedente> result = instance.getDocAntecedentes();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setLocale method, of class CtrlExpedirRCN.
     */
    @Test
    @Ignore
    public void testSetLocale() {
        System.out.println("setLocale");
        Locale locale = null;
        
        instance.setLocale(locale);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of existeInscrito method, of class CtrlExpedirRCN.
     */
    @Test
    @Ignore
    public void testExisteInscrito() {
        System.out.println("existeInscrito");
        Rcn rcn = null;
        int item = 0;
        Boolean reconfirmar = null;
        CtrlExpedirRCN instance = new CtrlExpedirRCN();
        boolean expResult = false;
        boolean result = instance.existeInscrito(rcn, item, reconfirmar);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of existeDenunciante method, of class CtrlExpedirRCN.
     */
    @Test
    @Ignore
    public void testExisteDenunciante() {
        System.out.println("existeDenunciante");
        Rcn rcn = null;
        int item = 0;
        
        Rcn expResult = null;
        Rcn result = instance.existeDenunciante(rcn, item);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of existePadres method, of class CtrlExpedirRCN.
     */
    @Test
    @Ignore
    public void testExistePadres() {
        System.out.println("existePadres");
        Rcn rcn = null;
        int item = 0;
        CtrlExpedirRCN instance = new CtrlExpedirRCN();
        Rcn expResult = null;
        Rcn result = instance.existePadres(rcn, item,"");
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of buscarPaisAni method, of class CtrlExpedirRCN.
     */
    @Test
    @Ignore
    public void testBuscarPaisAni() {
        System.out.println("buscarPaisAni");
        Integer codPais = null;
        CtrlExpedirRCN instance = new CtrlExpedirRCN();
        Pais expResult = null;
        Pais result = instance.buscarPaisAni(codPais);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of buscarPais method, of class CtrlExpedirRCN.
     */
    @Test
    @Ignore
    public void testBuscarPais() {
        System.out.println("buscarPais");
        Integer codPais = null;
        
        Pais expResult = null;
        Pais result = instance.buscarPais(codPais);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of existeTestigos method, of class CtrlExpedirRCN.
     */
    @Test
    @Ignore
    public void testExisteTestigos() {
        System.out.println("existeTestigos");
        Rcn rcn = null;
        int item = 0;
        
        Rcn expResult = null;
        Rcn result = instance.existeTestigos(rcn, item);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of validarImplicadosRCN method, of class CtrlExpedirRCN.
     */
    @Test
    @Ignore
    public void testValidarImplicadosRCN() {
        System.out.println("validarImplicadosRCN");
        Rcn rcn = null;
        int item = 0;
        HttpSession sesion = null;
        Boolean reconfirmar = null;
        
        boolean expResult = false;
        boolean result = instance.validarImplicadosRCN(rcn, item, sesion, reconfirmar);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of grabarRegistroRCN method, of class CtrlExpedirRCN.
     */
    @Test
    @Ignore
    public void testGrabarRegistroRCN() {
        System.out.println("grabarRegistroRCN");
        Rcn rcn = null;
        int item = 0;
        SgrUsuario sesion = null;
        
        boolean expResult = false;
        boolean result = instance.grabarRegistroRCN(rcn, item, sesion);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

   

    /**
     * Test of buscarDocumentoSircRCNNuip method, of class CtrlExpedirRCN.
     */
    @Test
    @Ignore
    public void testBuscarDocumentoSircRCNNuip() {
        System.out.println("buscarDocumentoSircRCNNuip");
        String clase = "";
        String nuip = "";
        
        SircRCNNuip expResult = null;
        SircRCNNuip result = instance.buscarDocumentoSircRCNNuip(clase, nuip);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of buscarDocumentoAni method, of class CtrlExpedirRCN.
     */
    @Test
    @Ignore
    public void testBuscarDocumentoAni() {
        System.out.println("buscarDocumentoAni");
        String nuip = "";
        
        Ani expResult = null;
        Ani result = instance.buscarDocumentoAni(nuip);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of buscaDocumentoSIRCTI method, of class CtrlExpedirRCN.
     */
    @Test
    @Ignore
    public void testBuscaDocumentoSIRCTI() {
        System.out.println("buscaDocumentoSIRCTI");
        String numDocIdentidad = "";
        
        SircTI expResult = null;
        SircTI result = instance.buscaDocumentoSIRCTI(numDocIdentidad);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of consultarOficina method, of class CtrlExpedirRCN.
     * @throws java.lang.Exception
     */
    @Test
    public void testConsultarOficina() throws Exception {
        TestConfig.inicioPruebaMetodo("consultarOficina");
        String codOficina = "AYA";

        Oficina result = instance.consultarOficina(codOficina);
        assertNotNull(TestConfig.logCondicion("Recupera datos de oficina AYA"), result);
        TestConfig.finPruebaMetodo();
        
    }

    /**
     * Test of consultarTipoDocumentoInscrito method, of class CtrlExpedirRCN.
     * @throws java.lang.Exception
     */
    @Test
    public void testConsultarTipoDocumentoInscrito() throws Exception {
        TestConfig.inicioPruebaMetodo("consultarTipoDocumentoInscrito");
        List<TipoDocRCx> result = instance.consultarTipoDocumentoInscrito();

        assertTrue(
                TestConfig.logCondicion("Se recupera un listado de tipos de documento inscrito"),
                !result.isEmpty());
        
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of consultarParticulas method, of class CtrlExpedirRCN.
     * @throws java.lang.Exception
     */
    @Test
    public void testConsultarParticulas() throws Exception {
        TestConfig.inicioPruebaMetodo("consultarParticulas");
        
        List<Particula> result = instance.consultarParticulas();
        assertTrue(
                TestConfig.logCondicion("Recupera datos de partículas de base de datos"),
                !result.isEmpty());
        
        TestConfig.finPruebaMetodo();
   }

    /**
     * Test of consultarGenero method, of class CtrlExpedirRCN.
     * @throws java.lang.Exception
     */
    @Test
    public void testConsultarGenero() throws Exception {
        TestConfig.inicioPruebaMetodo("consultarGenero");

        List<Sexo> result = instance.consultarGenero();
        assertTrue(
                TestConfig.logCondicion("Recupera un listado de generos de la base de datos"), !result.isEmpty());
        
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of consultarPaises method, of class CtrlExpedirRCN.
     * @throws java.lang.Exception
     */
    @Test
    public void testConsultarPaises() throws Exception {
        TestConfig.inicioPruebaMetodo("consultarPaises");
        
        List<Pais> result = instance.consultarPaises();
        assertTrue(
                TestConfig.logCondicion("Recupera información de los paises"), 
                !result.isEmpty());

        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of consultarDepartamento method, of class CtrlExpedirRCN.
     * @throws java.lang.Exception
     */
    @Test
    public void testConsultarDepartamento() throws Exception {
        TestConfig.inicioPruebaMetodo("consultarDepartamento");
        List<Depto> result = instance.consultarDepartamento(pais);
        assertTrue(
                TestConfig.logCondicion("Recupera una lista de departamentos de un país"),
                !result.isEmpty());
        
        
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of consultarDeptoPorCodigo method, of class CtrlExpedirRCN.
     * @throws java.lang.Exception
     */
    @Test
    public void testConsultarDeptoPorCodigo() throws Exception {
        TestConfig.inicioPruebaMetodo("consultarDeptoPorCodigo");

        //Caso 1
        Short codDepto = 15;
        Depto result = instance.consultarDeptoPorCodigo(codDepto);
        assertNotNull(
                TestConfig.logCondicion("Se recupera un departmento"), 
                result);
        
        //Caso 1
        codDepto = null;
        result = instance.consultarDeptoPorCodigo(codDepto);
        assertNull(
                TestConfig.logCondicion("La búsqueda retorna un valor null cuando el codDepto es null"), 
                result);
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of consultarListaMunicipios method, of class CtrlExpedirRCN.
     * @throws java.lang.Exception
     */
    @Test
    public void testConsultarListaMunicipios() throws Exception {
        TestConfig.inicioPruebaMetodo("consultarListaMunicipios");

        CtrlExpedirRCN instance = new CtrlExpedirRCN();

        List<Mpio> result = instance.consultarListaMunicipios(pais, depto);
        assertTrue(
                TestConfig.logCondicion(""),
                !result.isEmpty());

        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of consultarMunicipiosPorCodigo method, of class CtrlExpedirRCN.
     * @throws java.lang.Exception
     */
    @Test
    public void testConsultarMunicipiosPorCodigo() throws Exception {
        TestConfig.inicioPruebaMetodo("consultarMunicipiosPorCodigo");
        Integer codMunicipio = 15013;
        CtrlExpedirRCN instance = new CtrlExpedirRCN();
        Mpio result = instance.consultarMunicipiosPorCodigo(codMunicipio);
        assertEquals(
                TestConfig.logCondicion("Se obtiene el municio con ID 15013"),
                codMunicipio, 
                result.getCodMpio());
        TestConfig.finPruebaMetodo();
        
    }

    /**
     * Test of consultarListaCorregimientos method, of class CtrlExpedirRCN.
     * @throws java.lang.Exception
     */
    @Test
    public void testConsultarListaCorregimientos() throws Exception {
        TestConfig.inicioPruebaMetodo("consultarListaCorregimientos");
        CtrlExpedirRCN instance = new CtrlExpedirRCN();

        //Caso 1
        List<Correg> result = instance.consultarListaCorregimientos(depto, mpio);
        assertTrue(
                TestConfig.logCondicion("Se recupera una lista de registros dado un depto y mpio"),
                !result.isEmpty());

        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of consultarFactorSanguineo method, of class CtrlExpedirRCN.
     * @throws java.lang.Exception
     */
    @Test
    public void testConsultarFactorSanguineo() throws Exception {
        TestConfig.inicioPruebaMetodo("consultarFactorSanguineo");
        CtrlExpedirRCN instance = new CtrlExpedirRCN();
        List<GrupoSang> result = instance.consultarFactorSanguineo();
        assertTrue(TestConfig.logCondicion("Recupera una lista de tipos de factores sanguineos Rh"), !result.isEmpty());

        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of consultarGrupoSanguineo method, of class CtrlExpedirRCN.
     * @throws java.lang.Exception
     */
    @Test
    public void testConsultarGrupoSanguineo() throws Exception {
        TestConfig.inicioPruebaMetodo("consultarGrupoSanguineo");
        CtrlExpedirRCN instance = new CtrlExpedirRCN();
        List<GrupoSang> result = instance.consultarGrupoSanguineo();
        assertTrue(
                TestConfig.logCondicion("Se recupera una lista de grupos sanguineos de la base de datos"),
                !result.isEmpty());
        TestConfig.finPruebaMetodo();

    }

    /**
     * Test of consultarTipoFilacion method, of class CtrlExpedirRCN.
     * @throws java.lang.Exception
     */
    @Test
    public void testConsultarTipoFilacion() throws Exception {
        TestConfig.inicioPruebaMetodo("consultarTipoFilacion");
        CtrlExpedirRCN instancia = new CtrlExpedirRCN();
        
        List<TipoFiliacion> result = instancia.consultarTipoFilacion();
        assertTrue(
                TestConfig.logCondicion("Se recupera una lista de tipos de filiación de la base de datos"),
                !result.isEmpty());
        
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of validarSangre method, of class CtrlExpedirRCN.
     * @throws java.lang.Exception
     */
    @Test
    public void testValidarSangre() throws Exception {
        TestConfig.inicioPruebaMetodo("validarSangre");
        GrupoSang valor = new GrupoSang(new GrupoSangPK());
        
        //Caso 1
        valor.getGrupoSangPK().setFactorRh("+");
        valor.getGrupoSangPK().setGrupoSang("A");
        CtrlExpedirRCN instance = new CtrlExpedirRCN();
        
        boolean result = instance.validarSangre(valor);
        assertTrue(
                TestConfig.logCondicion("Define el grupo A+ como válido"),
                result);
        
        TestConfig.finPruebaMetodo();
        
    }

    /**
     * Test of consultarClaseDocFormulario method, of class CtrlExpedirRCN.
     * @throws java.lang.Exception
     */
    @Test
    public void testConsultarClaseDocFormulario() throws Exception {
        TestConfig.inicioPruebaMetodo("consultarClaseDocFormulario");

        //Datos de inicio
        String item = "7";
        SgrUsuario usuario = mock(SgrUsuario.class);

        List<SgrRolesSistema> listaRoles = new ArrayList<>();
        SgrRolesSistema rol1 = mock(SgrRolesSistema.class);
        SgrRolesSistema rol2 = mock(SgrRolesSistema.class);
        SgrRolesSistema rol3 = mock(SgrRolesSistema.class);
        SgrRolesSistema rol4 = mock(SgrRolesSistema.class);
        listaRoles.addAll(Arrays.asList(rol1, rol2, rol3, rol4));

        SgrOpcionMenu menu = mock(SgrOpcionMenu.class);
        when(menu.getId()).thenReturn(Long.valueOf("7"));

        when(rol1.getIdOpcionMenu()).thenReturn(menu);
        when(rol2.getIdOpcionMenu()).thenReturn(menu);
        when(rol3.getIdOpcionMenu()).thenReturn(menu);
        when(rol4.getIdOpcionMenu()).thenReturn(menu);
        
        SgrPerfil perfil = mock(SgrPerfil.class);
        when(perfil.getId()).thenReturn(Long.valueOf("8"));
        when(rol1.getIdPerfil1()).thenReturn(perfil);
        when(rol2.getIdPerfil1()).thenReturn(perfil);
        when(rol3.getIdPerfil1()).thenReturn(perfil);
        when(rol4.getIdPerfil1()).thenReturn(perfil);

        when(usuario.getSgrRolesSistemaList()).thenReturn(listaRoles);

        
        List<TiposDocRCxDTO> result = instance.consultarClaseDocFormulario(item, usuario);
        assertTrue(
                TestConfig.logCondicion("Recupera una lista de tipos de documento"),
                !result.isEmpty());
        
        TestConfig.finPruebaMetodo();

    }

    /**
     * Test of consultarDeclarantesJuridicos method, of class CtrlExpedirRCN.
     * @throws java.lang.Exception
     */
    @Test
    public void testConsultarDeclarantesJuridicos() throws Exception {
        TestConfig.inicioPruebaMetodo("consultarDeclarantesJuridicos");
        
        List<TipoDeclaranteJuridicoRCx> result = instance.consultarDeclarantesJuridicos();
        assertTrue(
                TestConfig.logCondicion("Recupera una lista de tipos de declarantes jurídicos"),
                !result.isEmpty());
        
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of consultarDocumentosAntecedente method, of class CtrlExpedirRCN.
     * @throws java.lang.Exception
     */
    @Test
    public void testConsultarDocumentosAntecedente(String a) throws Exception {
        TestConfig.inicioPruebaMetodo("consultarDocumentosAntecedente");
        
        List<TipoDocAntecedente> result = instance.consultarDocumentosAntecedente(a);
        assertTrue(
                TestConfig.logCondicion("Recupera el listado de tipos de documento antecedente"),
                !result.isEmpty());

        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of consultarNotas method, of class CtrlExpedirRCN.
     * @throws java.lang.Exception
     */
    @Test
    public void testConsultarNotas() throws Exception {
        TestConfig.inicioPruebaMetodo("consultarNotas");
        String codigoAntecedente = "RD";
        
        List<TipoAntecedenteNotaRCx> result = instance.consultarNotas(codigoAntecedente);
        assertTrue(
                TestConfig.logCondicion("Recupera lista de notas"), !result.isEmpty());

       TestConfig.finPruebaMetodo();
     }
}
