/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web.rcn;

import co.gov.rnec.srcw.business.dto.NotasRCNDTO;
import co.gov.rnec.srcw.business.dto.OficinaCompletoDTO;
import co.gov.rnec.srcw.business.nacimiento.CtrlExpedirRCN;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.GrupoSang;
import co.gov.rnec.srcw.model.GrupoSangPK;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoDocRCx;
import co.gov.rnec.srcw.model.TipoFiliacion;
import co.gov.rnec.srcw.model.ani.Particula;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ValueChangeEvent;
import javax.naming.NamingException;
import org.junit.After;
import org.junit.AfterClass;
import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.primefaces.event.FlowEvent;
import resources.ContextMocker;
import resources.TestConfig;

/**
 *
 * @author cesar.cañas
 */
public class ManageBeanRCNTest {

    private ManageBeanRCN instance;
    private Pais pais;
    private Depto depto;
    private Mpio mpio;
    
    public ManageBeanRCNTest() {
    }
 
    @BeforeClass
    public static void setUpClass() throws NamingException {
        TestConfig.setUpDBConnection();
        TestConfig.inicioPruebaClase("ManageBeanRcn");
    }
    
    @AfterClass
    public static void tearDownClass() {
    }
    
    @Before
    public void setUp() throws NoSuchFieldException, IllegalArgumentException, IllegalAccessException {
        this.instance = new ManageBeanRCN();
        
        //Campo expedirRcnServicio
        Field expedirRCNServicioField = this.instance.getClass().getDeclaredField("expedirRCNServicio");
        expedirRCNServicioField.setAccessible(true);
        CtrlExpedirRCN servicioExpedirRcn = new CtrlExpedirRCN();
        servicioExpedirRcn.setLocale(new Locale(CtrlExpedirRCN.IDIOMA_BASE));
        expedirRCNServicioField.set(this.instance, servicioExpedirRcn);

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
     * Test of getListadoNotasDTO method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testGetListadoNotasDTO() {
        System.out.println("getListadoNotasDTO");
        
        List<NotasRCNDTO> expResult = null;
        List<NotasRCNDTO> result = instance.getListadoNotasDTO();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setListadoNotasDTO method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetListadoNotasDTO() {
        System.out.println("setListadoNotasDTO");
        List<NotasRCNDTO> listadoNotasDTO = null;
        instance.setListadoNotasDTO(listadoNotasDTO);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getExpresionRegularDocumentoPadre method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testGetExpresionRegularDocumentoPadre() {
        System.out.println("getExpresionRegularDocumentoPadre");
        String expResult = "";
        String result = instance.getTipoInputNumeroDocPadre();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getExpresionRegularDocumentoDenunciante method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testGetExpresionRegularDocumentoDenunciante() {
        System.out.println("getExpresionRegularDocumentoDenunciante");
        String expResult = "";
        String result = instance.getTipoInputNumeroDocDeclarante();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setExpresionRegularDocumentoDenunciante method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetExpresionRegularDocumentoDenunciante() {
        System.out.println("setExpresionRegularDocumentoDenunciante");
        String expresionRegularDocumentoDenunciante = "";
        instance.setTipoInputNumeroDocDeclarante(expresionRegularDocumentoDenunciante);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setExpresionRegularDocumentoPadre method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetExpresionRegularDocumentoPadre() {
        System.out.println("setExpresionRegularDocumentoPadre");
        String expresionRegularDocumentoPadre = "";
        instance.setTipoInputNumeroDocPadre(expresionRegularDocumentoPadre);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getExpresionRegularDocumentoMadre method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testGetExpresionRegularDocumentoMadre() {
        System.out.println("getExpresionRegularDocumentoMadre");
        String expResult = "";
        String result = instance.getTipoInputNumeroDocMadre();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setExpresionRegularDocumentoMadre method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetExpresionRegularDocumentoMadre() {
        System.out.println("setExpresionRegularDocumentoMadre");
        String expresionRegularDocumentoMadre = "";
        instance.setTipoInputNumeroDocMadre(expresionRegularDocumentoMadre);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getExpresionRegularDocumentoTestigo2 method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testGetExpresionRegularDocumentoTestigo2() {
        System.out.println("getExpresionRegularDocumentoTestigo2");
        String expResult = "";
        String result = instance.getTipoInputNumeroDocTestigo2();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setExpresionRegularDocumentoTestigo2 method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetExpresionRegularDocumentoTestigo2() {
        System.out.println("setExpresionRegularDocumentoTestigo2");
        String expresionRegularDocumentoTestigo2 = "";
        instance.setTipoInputNumeroDocTestigo2(expresionRegularDocumentoTestigo2);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getExpresionRegularDocumentoTestigo1 method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testGetExpresionRegularDocumentoTestigo1() {
        System.out.println("getExpresionRegularDocumentoTestigo1");
        ManageBeanRCN instance = new ManageBeanRCN();
        String expResult = "";
        String result = instance.getTipoInputNumeroDocTestigo1();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setExpresionRegularDocumentoTestigo1 method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetExpresionRegularDocumentoTestigo1() {
        System.out.println("setExpresionRegularDocumentoTestigo1");
        String expresionRegularDocumentoTestigo1 = "";
        instance.setTipoInputNumeroDocTestigo1(expresionRegularDocumentoTestigo1);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isBloquearDatosT1 method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testIsBloquearDatosT1() {
        System.out.println("isBloquearDatosT1");
        
        boolean expResult = false;
        boolean result = instance.isBloquearDatosT1();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setBloquearDatosT1 method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetBloquearDatosT1() {
        System.out.println("setBloquearDatosT1");
        boolean bloquearDatosT1 = false;
        
        instance.setBloquearDatosT1(bloquearDatosT1);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isBloquearDatosT2 method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testIsBloquearDatosT2() {
        System.out.println("isBloquearDatosT2");
       
        boolean expResult = false;
        boolean result = instance.isBloquearDatosT2();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setBloquearDatosT2 method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetBloquearDatosT2() {
        System.out.println("setBloquearDatosT2");
        boolean bloquearDatosT2 = false;
        instance.setBloquearDatosT2(bloquearDatosT2);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTiposDocumentosTestigo1 method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testGetTiposDocumentosTestigo1() {
        System.out.println("getTiposDocumentosTestigo1");
        List<TipoDocRCx> expResult = null;
        List<TipoDocRCx> result = instance.getTiposDocumentosTestigo1();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setTiposDocumentosTestigo1 method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetTiposDocumentosTestigo1() {
        System.out.println("setTiposDocumentosTestigo1");
        List<TipoDocRCx> tiposDocumentosTestigo1 = null;
        instance.setTiposDocumentosTestigo1(tiposDocumentosTestigo1);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTiposDocumentosTestigo2 method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testGetTiposDocumentosTestigo2() {
        System.out.println("getTiposDocumentosTestigo2");
        List<TipoDocRCx> expResult = null;
        List<TipoDocRCx> result = instance.getTiposDocumentosTestigo2();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setTiposDocumentosTestigo2 method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetTiposDocumentosTestigo2() {
        System.out.println("setTiposDocumentosTestigo2");
        List<TipoDocRCx> tiposDocumentosTestigo2 = null;
        instance.setTiposDocumentosTestigo2(tiposDocumentosTestigo2);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getListadoTipoDocAntecentes method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testGetListadoTipoDocAntecentes() {
        System.out.println("getListadoTipoDocAntecentes");
       
        List<TipoDocAntecedente> expResult = null;
        List<TipoDocAntecedente> result = instance.getListadoTipoDocAntecentes();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setListadoTipoDocAntecentes method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetListadoTipoDocAntecentes() {
        System.out.println("setListadoTipoDocAntecentes");
        List<TipoDocAntecedente> listadoTipoDocAntecentes = null;

        instance.setListadoTipoDocAntecentes(listadoTipoDocAntecentes);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isBloquearNacionalidadMadre method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testIsBloquearNacionalidadMadre() {
        System.out.println("isBloquearNacionalidadMadre");
        
        boolean expResult = false;
        boolean result = instance.isBloquearNacionalidadMadre();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setBloquearNacionalidadMadre method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetBloquearNacionalidadMadre() {
        System.out.println("setBloquearNacionalidadMadre");
        boolean bloquearNacionalidadMadre = false;
        
        instance.setBloquearNacionalidadMadre(bloquearNacionalidadMadre);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isBloquearNacionalidadPadre method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testIsBloquearNacionalidadPadre() {
        System.out.println("isBloquearNacionalidadPadre");
        boolean expResult = false;
        boolean result = instance.isBloquearNacionalidadPadre();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setBloquearNacionalidadPadre method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetBloquearNacionalidadPadre() {
        System.out.println("setBloquearNacionalidadPadre");
        boolean bloquearNacionalidadPadre = false;
        instance.setBloquearNacionalidadPadre(bloquearNacionalidadPadre);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTiposDocumentosDenunciante method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testGetTiposDocumentosDenunciante() {
        System.out.println("getTiposDocumentosDenunciante");
        List<TipoDocRCx> expResult = null;
        List<TipoDocRCx> result = instance.getTiposDocumentosDenunciante();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setTiposDocumentosDenunciante method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetTiposDocumentosDenunciante() {
        System.out.println("setTiposDocumentosDenunciante");
        List<TipoDocRCx> tiposDocumentosDenunciante = null;
        instance.setTiposDocumentosDenunciante(tiposDocumentosDenunciante);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getListadoDeclarantesJuridicos method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testGetListadoDeclarantesJuridicos() {
        System.out.println("getListadoDeclarantesJuridicos");
        List<TipoDeclaranteJuridicoRCx> expResult = null;
        List<TipoDeclaranteJuridicoRCx> result = instance.getListadoDeclarantesJuridicos();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setListadoDeclarantesJuridicos method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetListadoDeclarantesJuridicos() {
        System.out.println("setListadoDeclarantesJuridicos");
        List<TipoDeclaranteJuridicoRCx> listadoDeclarantesJuridicos = null;

        instance.setListadoDeclarantesJuridicos(listadoDeclarantesJuridicos);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isDenuncianteNatural method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testIsDenuncianteNatural() {
        System.out.println("isDenuncianteNatural");
        boolean expResult = false;
        boolean result = instance.isDenuncianteNatural();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setDenuncianteNatural method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetDenuncianteNatural() {
        System.out.println("setDenuncianteNatural");
        boolean denuncianteNatural = false;
        instance.setDenuncianteNatural(denuncianteNatural);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isDenuncianteJuridico method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testIsDenuncianteJuridico() {
        System.out.println("isDenuncianteJuridico");
        boolean expResult = false;
        boolean result = instance.isDenuncianteJuridico();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setDenuncianteJuridico method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetDenuncianteJuridico() {
        System.out.println("setDenuncianteJuridico");
        boolean denuncianteJuridico = false;
        instance.setDenuncianteJuridico(denuncianteJuridico);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTiposDocumentosMadre method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testGetTiposDocumentosMadre() {
        System.out.println("getTiposDocumentosMadre");
        List<TipoDocRCx> expResult = null;
        List<TipoDocRCx> result = instance.getTiposDocumentosMadre();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setTiposDocumentosMadre method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetTiposDocumentosMadre() {
        System.out.println("setTiposDocumentosMadre");
        List<TipoDocRCx> tiposDocumentosMadre = null;
        instance.setTiposDocumentosMadre(tiposDocumentosMadre);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTiposDocumentosPadre method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testGetTiposDocumentosPadre() {
        System.out.println("getTiposDocumentosPadre");
        List<TipoDocRCx> expResult = null;
        List<TipoDocRCx> result = instance.getTiposDocumentosPadre();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setTiposDocumentosPadre method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetTiposDocumentosPadre() {
        System.out.println("setTiposDocumentosPadre");
        List<TipoDocRCx> tiposDocumentosPadre = null;
        instance.setTiposDocumentosPadre(tiposDocumentosPadre);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isBloquearNumeroInscrito method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testIsBloquearNumeroInscrito() {
        System.out.println("isBloquearNumeroInscrito");
        boolean expResult = false;
        boolean result = instance.isBloquearNumeroInscrito();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setBloquearNumeroInscrito method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetBloquearNumeroInscrito() {
        System.out.println("setBloquearNumeroInscrito");
        boolean bloquearNumeroInscrito = false;
        instance.setBloquearNumeroInscrito(bloquearNumeroInscrito);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isBloquearInformacionInscrito method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testIsBloquearInformacionInscrito() {
        System.out.println("isBloquearInformacionInscrito");
        boolean expResult = false;
        boolean result = instance.isBloquearInformacionInscrito();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setBloquearInformacionInscrito method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetBloquearInformacionInscrito() {
        System.out.println("setBloquearInformacionInscrito");
        boolean bloquearInformacionInscrito = false;
        instance.setBloquearInformacionInscrito(bloquearInformacionInscrito);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getExpresionRegularSinNumeros method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testGetExpresionRegularSinNumeros() {
        System.out.println("getExpresionRegularSinNumeros");
        String expResult = "";
        String result = instance.getExpresionRegularSinNumeros();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setExpresionRegularSinNumeros method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetExpresionRegularSinNumeros() {
        System.out.println("setExpresionRegularSinNumeros");
        String expresionRegularSinNumeros = "";
        instance.setExpresionRegularSinNumeros(expresionRegularSinNumeros);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isBloquearFuncionarioReconocimiento method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testIsBloquearFuncionarioReconocimiento() {
        System.out.println("isBloquearFuncionarioReconocimiento");
        boolean expResult = false;
        boolean result = instance.isBloquearFuncionarioReconocimiento();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setBloquearFuncionarioReconocimiento method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetBloquearFuncionarioReconocimiento() {
        System.out.println("setBloquearFuncionarioReconocimiento");
        boolean bloquearFuncionarioReconocimiento = false;
        instance.setBloquearFuncionarioReconocimiento(bloquearFuncionarioReconocimiento);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of cargarTipoDocumentoMadre method, of class ManageBeanRCN.
     */
    @Test
    public void testCargarTipoDocumentoMadre() {
        TestConfig.inicioPruebaMetodo("CargarTipoDocumentoMadre");
        Rcn registroRcn = mock(Rcn.class);
        ClaseDoc doc = mock(ClaseDoc.class);
        ValueChangeEvent evento = mock(ValueChangeEvent.class);

        //Configuración interna del regostro de nacimiento
        instance.setRegistroRCN(registroRcn);

        //Métodos internos usados en el método
        when(evento.getNewValue()).thenReturn(doc);
        when(registroRcn.getClaseDocIdentidadMadre()).thenReturn(doc);

        //Datos del caso 1
        when(doc.getClaseDoc()).thenReturn(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_CEDULA);
        instance.cargarTipoDocumentoMadre(evento);
       
        
        //Caso 2
        when(doc.getClaseDoc()).thenReturn(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_TARJETA_DE_IDENTIDAD);
        instance.cargarTipoDocumentoMadre(evento);
       
        //Caso 3
        when(doc.getClaseDoc()).thenReturn(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION);
        instance.cargarTipoDocumentoMadre(evento);
        
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of cargarTipoDocumentoDeclarante method, of class ManageBeanRCN.
     */
    @Test
    public void testCargarTipoDocumentoDeclarante() {
        TestConfig.inicioPruebaMetodo("CargarTipoDocumentoDeclarante");
        Rcn registroRcn = mock(Rcn.class);
        ClaseDoc doc = mock(ClaseDoc.class);
        ValueChangeEvent evento = mock(ValueChangeEvent.class);

        //Configuración interna del regostro de nacimiento
        instance.setRegistroRCN(registroRcn);

        //Métodos internos usados en el método
        when(evento.getNewValue()).thenReturn(doc);
        when(registroRcn.getClaseDocIdentidadDeclarante()).thenReturn(doc);

        //Caso 1
        when(doc.getClaseDoc()).thenReturn(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_CEDULA);
        instance.cargarTipoDocumentoDeclarante(evento);

        //Caso 2
        when(doc.getClaseDoc()).thenReturn(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_TARJETA_DE_IDENTIDAD);
        instance.cargarTipoDocumentoDeclarante(evento);

        //Caso 3
        when(doc.getClaseDoc()).thenReturn(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION);
        instance.cargarTipoDocumentoDeclarante(evento);

        TestConfig.finPruebaMetodo();

    }

    /**
     * Test of cargarTipoDocumentoPadre method, of class ManageBeanRCN.
     */
    @Test
    public void testCargarTipoDocumentoPadre() {
        TestConfig.inicioPruebaMetodo("CargarTipoDocumentoPadre");
        Rcn registroRcn = mock(Rcn.class);
        ClaseDoc doc = mock(ClaseDoc.class);
        ValueChangeEvent evento = mock(ValueChangeEvent.class);

        //Configuración interna del regostro de nacimiento
        instance.setRegistroRCN(registroRcn);

        //Métodos internos usados en el método
        when(evento.getNewValue()).thenReturn(doc);
        when(registroRcn.getClaseDocIdentidadPadre()).thenReturn(doc);

        //Caso 1
        when(doc.getClaseDoc()).thenReturn(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_CEDULA);
        instance.cargarTipoDocumentoPadre(evento);
        assertEquals(TestConfig.logCondicion(
                "Configura expresión regular unicamente números para tipo de documento cédula"),
                instance.getTipoInputNumeroDocPadre());

        //Caso 2
        when(doc.getClaseDoc()).thenReturn(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_TARJETA_DE_IDENTIDAD);
        instance.cargarTipoDocumentoPadre(evento);
        assertEquals(TestConfig.logCondicion(
                "Configura expresión regular unicamente números para tipo de documento tarjeta de identidad"),
                instance.getTipoInputNumeroDocPadre());

        //Caso 3
        when(doc.getClaseDoc()).thenReturn(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION);
        instance.cargarTipoDocumentoPadre(evento);

        TestConfig.finPruebaMetodo();

    }

    /**
     * Test of cargarTipoDocumentoTestigo1 method, of class ManageBeanRCN.
     */
    @Test
    public void testCargarTipoDocumentoTestigo1() {
        TestConfig.inicioPruebaMetodo("CargarTipoDocumentoTestigo1");
        Rcn registroRcn = mock(Rcn.class);
        ClaseDoc doc = mock(ClaseDoc.class);
        ValueChangeEvent evento = mock(ValueChangeEvent.class);

        //Configuración interna del regostro de nacimiento
        instance.setRegistroRCN(registroRcn);

        //Métodos internos usados en el método
        when(evento.getNewValue()).thenReturn(doc);
        when(registroRcn.getClaseDocIdentidadTestigo1()).thenReturn(doc);

        //Caso 1
        when(doc.getClaseDoc()).thenReturn(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_CEDULA);
        instance.cargarTipoDocumentoTestigo1(evento);

        //Caso 2
        when(doc.getClaseDoc()).thenReturn(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_TARJETA_DE_IDENTIDAD);
        instance.cargarTipoDocumentoTestigo1(evento);

        //Caso 3
        when(doc.getClaseDoc()).thenReturn(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION);
        instance.cargarTipoDocumentoTestigo1(evento);

        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of cargarTipoDocumentoTestigo2 method, of class ManageBeanRCN.
     */
    @Test
    public void testCargarTipoDocumentoTestigo2() {
        TestConfig.inicioPruebaMetodo("cargarTipoDocumentoTestigo2");
        Rcn registroRcn = mock(Rcn.class);
        ClaseDoc doc = mock(ClaseDoc.class);
        ValueChangeEvent evento = mock(ValueChangeEvent.class);

        //Configuración interna del regostro de nacimiento
        instance.setRegistroRCN(registroRcn);

        //Métodos internos usados en el método
        when(evento.getNewValue()).thenReturn(doc);
        when(registroRcn.getClaseDocIdentidadTestigo2()).thenReturn(doc);

        //Caso 1
        when(doc.getClaseDoc()).thenReturn(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_CEDULA);
        instance.cargarTipoDocumentoTestigo2(evento);
        assertEquals(TestConfig.logCondicion(
                "Configura expresión regular unicamente números para tipo de documento cédula"),
                instance.getTipoInputNumeroDocTestigo2());

        //Caso 2
        when(doc.getClaseDoc()).thenReturn(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_TARJETA_DE_IDENTIDAD);
        instance.cargarTipoDocumentoTestigo2(evento);
        assertEquals(TestConfig.logCondicion(
                "Configura expresión regular unicamente números para tipo de documento tarjeta de identidad"),
                instance.getTipoInputNumeroDocTestigo2());

        //Caso 3
        when(doc.getClaseDoc()).thenReturn(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION);
        instance.cargarTipoDocumentoTestigo2(evento);
        assertEquals(TestConfig.logCondicion(
                "Configura expresión regular vacia para documento diferente a tarjeta de identidad o cédula"),
                instance.getTipoInputNumeroDocTestigo2());

        TestConfig.finPruebaMetodo();

    }

    /**
     * Test of isUsarMadreDenunciante method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testIsUsarMadreDenunciante() {
        System.out.println("isUsarMadreDenunciante");
        ManageBeanRCN instance = new ManageBeanRCN();
        boolean expResult = false;
        boolean result = instance.isUsarMadreDenunciante();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setUsarMadreDenunciante method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetUsarMadreDenunciante() {
        System.out.println("setUsarMadreDenunciante");
        boolean usarMadreDenunciante = false;
        ManageBeanRCN instance = new ManageBeanRCN();
        instance.setUsarMadreDenunciante(usarMadreDenunciante);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isUsarPadreDenunciante method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testIsUsarPadreDenunciante() {
        System.out.println("isUsarPadreDenunciante");
        ManageBeanRCN instance = new ManageBeanRCN();
        boolean expResult = false;
        boolean result = instance.isUsarPadreDenunciante();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setUsarPadreDenunciante method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetUsarPadreDenunciante() {
        System.out.println("setUsarPadreDenunciante");
        boolean usarPadreDenunciante = false;
        ManageBeanRCN instance = new ManageBeanRCN();
        instance.setUsarPadreDenunciante(usarPadreDenunciante);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getListadoTipoFilacion method, of class ManageBeanRCN.
     */
    @Test
    public void testGetListadoTipoFilacion(){
        
        TestConfig.inicioPruebaMetodo("getListadoTipoFilacion");
        List<TipoFiliacion> result = this.instance.getListadoTipoFilacion();
        assertTrue(TestConfig.logCondicion("Consulta que recupera una lista de registros"), !result.isEmpty());
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of setListadoTipoFilacion method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetListadoTipoFilacion() {
        System.out.println("setListadoTipoFilacion");
        List<TipoFiliacion> listadoTipoFilacion = null;
        ManageBeanRCN instance = new ManageBeanRCN();
        instance.setListadoTipoFilacion(listadoTipoFilacion);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getListadoGrupoSanguineo method, of class ManageBeanRCN.
     */
    @Test
    public void testGetListadoGrupoSanguineo() {
        
        TestConfig.inicioPruebaMetodo("getListadoGrupoSanguineo");
        List<GrupoSang> result = this.instance.getListadoGrupoSanguineo();
        assertTrue(TestConfig.logCondicion(
                "Recupera una lista de grupos sanguineos de una consulta a la base de datos"),
                !result.isEmpty());
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of setListadoGrupoSanguineo method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetListadoGrupoSanguineo() {
        System.out.println("setListadoGrupoSanguineo");
        List<GrupoSang> listadoGrupoSanguineo = null;
        ManageBeanRCN instance = new ManageBeanRCN();
        instance.setListadoGrupoSanguineo(listadoGrupoSanguineo);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getListadoFactorSanguineo method, of class ManageBeanRCN.
     */
    @Test
    public void testGetListadoFactorSanguineo() {
        TestConfig.inicioPruebaMetodo("getListadoFactorSanguineo");
        List<GrupoSang> result = this.instance.getListadoFactorSanguineo();
        assertTrue(TestConfig.logCondicion(
                "Recupera una lista de factores sanguineos a partir de una consulta a la base de datos"),
                !result.isEmpty());
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of setListadoFactorSanguineo method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetListadoFactorSanguineo() {
        System.out.println("setListadoFactorSanguineo");
        List<GrupoSang> listadoFactorSanguineo = null;
        ManageBeanRCN instance = new ManageBeanRCN();
        instance.setListadoFactorSanguineo(listadoFactorSanguineo);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getListadoCorregimiento method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testGetListadoCorregimiento() {
        TestConfig.inicioPruebaMetodo("getListadoCorregimiento");

        List<Correg> result = instance.getListadoCorregimiento();
        assertTrue(TestConfig.logCondicion(
                "Recupera una lista de corregimientos a partir de una consulta a la base de datos"),
                !result.isEmpty());
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of setListadoCorregimiento method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetListadoCorregimiento() {
        System.out.println("setListadoCorregimiento");
        List<Correg> listadoCorregimiento = null;
        ManageBeanRCN instance = new ManageBeanRCN();
        instance.setListadoCorregimiento(listadoCorregimiento);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getListadoMunicipios method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testGetListadoMunicipios() {
        System.out.println("getListadoMunicipios");
        ManageBeanRCN instance = new ManageBeanRCN();
        List<Mpio> expResult = null;
        List<Mpio> result = instance.getListadoMunicipios();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setListadoMunicipios method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetListadoMunicipios() {
        System.out.println("setListadoMunicipios");
        List<Mpio> listadoMunicipios = null;
        ManageBeanRCN instance = new ManageBeanRCN();
        instance.setListadoMunicipios(listadoMunicipios);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getRegistroRCN method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testGetRegistroRCN() {
        System.out.println("getRegistroRCN");
        ManageBeanRCN instance = new ManageBeanRCN();
        Rcn expResult = null;
        Rcn result = instance.getRegistroRCN();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setRegistroRCN method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetRegistroRCN() {
        System.out.println("setRegistroRCN");
        Rcn registroRCN = null;
        ManageBeanRCN instance = new ManageBeanRCN();
        instance.setRegistroRCN(registroRCN);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getListadoDepartamentos method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testGetListadoDepartamentos() {
        System.out.println("getListadoDepartamentos");
        ManageBeanRCN instance = new ManageBeanRCN();
        List<Depto> expResult = null;
        List<Depto> result = instance.getListadoDepartamentos();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setListadoDepartamentos method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetListadoDepartamentos() {
        System.out.println("setListadoDepartamentos");
        List<Depto> listadoDepartamentos = null;
        ManageBeanRCN instance = new ManageBeanRCN();
        instance.setListadoDepartamentos(listadoDepartamentos);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getListadoPaises method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testGetListadoPaises() {
        System.out.println("getListadoPaises");
        ManageBeanRCN instance = new ManageBeanRCN();
        List<Pais> expResult = null;
        List<Pais> result = instance.getListadoPaises();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getListadoParticulas method, of class ManageBeanRCN.
     */
    @Test
    public void testGetListadoParticulas() {
        TestConfig.inicioPruebaMetodo("getListadoParticulas");
        List<Particula> result = instance.getListadoParticulas();
        assertTrue(
                TestConfig.logCondicion("Se recupera un lista de particula desde una consulta a la base de datos"),
                !result.isEmpty());
        
        TestConfig.finPruebaMetodo();
        
    }

    /**
     * Test of getListadoGeneros method, of class ManageBeanRCN.
     */
    @Test
    public void testGetListadoGeneros() {
        TestConfig.inicioPruebaMetodo("getListadoGeneros");
        
        List<Sexo> result = instance.getListadoGeneros();
        assertTrue(
                TestConfig.logCondicion("Se recupera un lista de generos desde una consulta a la base de datos"),
                !result.isEmpty());
        
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of getDatosOficina method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testGetDatosOficina() {
        System.out.println("getDatosOficina");
        ManageBeanRCN instance = new ManageBeanRCN();
        OficinaCompletoDTO expResult = null;
        OficinaCompletoDTO result = instance.getDatosOficina();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setDatosOficina method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetDatosOficina() {
        System.out.println("setDatosOficina");
        OficinaCompletoDTO datosOficina = null;
        ManageBeanRCN instance = new ManageBeanRCN();
        instance.setDatosOficina(datosOficina);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTiposDocumentosInscrito method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testGetTiposDocumentosInscrito() {
        System.out.println("getTiposDocumentosInscrito");
        ManageBeanRCN instance = new ManageBeanRCN();
        List<TipoDocRCx> expResult = null;
        List<TipoDocRCx> result = instance.getTiposDocumentosInscrito();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setTiposDocumentosInscrito method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testSetTiposDocumentosInscrito() {
        System.out.println("setTiposDocumentosInscrito");
        List<TipoDocRCx> tiposDocumentosInscrito = null;
        ManageBeanRCN instance = new ManageBeanRCN();
        instance.setTiposDocumentosInscrito(tiposDocumentosInscrito);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getFechaFormateada method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testGetFechaFormateada() {
        TestConfig.inicioPruebaMetodo("getFechaFormateada");
        ManageBeanRCN instance = new ManageBeanRCN();
        String expResult = "";
        String result = instance.getFechaFormateada();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of init method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testInit() {
        System.out.println("init");
        ManageBeanRCN instance = new ManageBeanRCN();
        instance.init();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of handleFlow method, of class ManageBeanRCN.
     */
    @Test
    public void testHandleFlow() {
        TestConfig.inicioPruebaMetodo("handleFlow");
        FlowEvent eventoMock = mock(FlowEvent.class);
        NotasRCNDTO notaRcn1Mock = mock(NotasRCNDTO.class);
        NotasRCNDTO notaRcn2Mock = mock(NotasRCNDTO.class);
        NotasRCNDTO notaRcn3Mock = mock(NotasRCNDTO.class);
        Notas nota1Mock = mock(Notas.class);
        Notas nota2Mock = mock(Notas.class);
        Notas nota3Mock = mock(Notas.class);
        List<NotasRCNDTO> listadoNotasDTOMock = new ArrayList<>();
        listadoNotasDTOMock.add(notaRcn1Mock);
        listadoNotasDTOMock.add(notaRcn2Mock);
        listadoNotasDTOMock.add(notaRcn3Mock);
        Rcn registroRcn = new Rcn();

        //Datos de prueba
        when(eventoMock.getOldStep()).thenReturn("datosNacimiento");
        when(eventoMock.getNewStep()).thenReturn("NuevoPaso");
        when(notaRcn1Mock.isSeleccionado()).thenReturn(Boolean.TRUE);
        when(notaRcn2Mock.isSeleccionado()).thenReturn(Boolean.TRUE);
        when(notaRcn3Mock.isSeleccionado()).thenReturn(Boolean.TRUE);
        when(notaRcn1Mock.getNota()).thenReturn(nota1Mock);
        when(notaRcn2Mock.getNota()).thenReturn(nota2Mock);
        when(notaRcn3Mock.getNota()).thenReturn(nota3Mock);
        
        this.instance.setListadoNotasDTO(listadoNotasDTOMock);
        this.instance.setRegistroRCN(registroRcn);
        
        //Caso 1
        String result = instance.handleFlow(eventoMock);
        assertEquals(TestConfig.logCondicion(
                "Retorna un valor de siguiente paso válido"), 
                eventoMock.getNewStep(), 
                result);
        
        //Caso 2
        when(eventoMock.getOldStep()).thenReturn("notas");
        result = instance.handleFlow(eventoMock);
        assertTrue(TestConfig.logCondicion(
                "Ingresa al caso (switch) notas, generando una lista de notas"),
                !registroRcn.getNotas().isEmpty() && !registroRcn.getNotasIRG().isEmpty());
        
        TestConfig.finPruebaMetodo();
        
        
    }

    /**
     * Test of mostrarNaturalJuridico method, of class ManageBeanRCN.
     */
    @Test
    public void testMostrarNaturalJuridico() {
        TestConfig.inicioPruebaMetodo("mostrarNaturalJuridico");
        ValueChangeEvent e = mock(ValueChangeEvent.class);
        ManageBeanRCN instance = new ManageBeanRCN();
        Rcn registroRcn = new Rcn();
        instance.setRegistroRCN(registroRcn);

        //Caso 1
        instance.mostrarNaturalJuridico(e);
        assertFalse(TestConfig.logCondicion(
                "Configura los denunciantes natural y jurídico como false"),
                instance.isDenuncianteJuridico() && instance.isDenuncianteNatural());

        //Caso 2
        when(e.getNewValue()).thenReturn("N");
        instance.mostrarNaturalJuridico(e);
        assertTrue(TestConfig.logCondicion(
                "Configura los denunciantes natural como true y jurídico como false"),
                !instance.isDenuncianteJuridico() && instance.isDenuncianteNatural());
        
        //Caso 3
        when(e.getNewValue()).thenReturn("J");
        instance.mostrarNaturalJuridico(e);
        assertTrue(TestConfig.logCondicion(
                "Configura los denunciantes natural como false y jurídico como true"),
                instance.isDenuncianteJuridico() && !instance.isDenuncianteNatural());
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of cargarUbicacionNacimiento method, of class ManageBeanRCN.
     */
    @Test
    public void testCargarUbicacionNacimiento() {
        TestConfig.inicioPruebaMetodo("cargarUbicacionNacimiento");
        OficinaCompletoDTO oficinaMock = mock( OficinaCompletoDTO.class);
        Rcn registroRcnMock = new Rcn();

        when(oficinaMock.getCodPais()).thenReturn(24400);
        when(oficinaMock.getCodDepto()).thenReturn(Short.valueOf("15"));
        when(oficinaMock.getCodMunicipio()).thenReturn(15001);

        this.instance.setDatosOficina(oficinaMock);
        this.instance.setRegistroRCN(registroRcnMock);
        this.instance.cargarUbicacionNacimiento();

        assertNotNull(TestConfig.logCondicion(
                "Se cargan datos de país de nacimiento en el registro"),
                registroRcnMock.getPaisNacimientoInscrito());

        assertNotNull(TestConfig.logCondicion(
                "Se cargan datos de departamento de nacimiento en el registro"),
                registroRcnMock.getDeptoNacimientoInscrito());

        assertNotNull(TestConfig.logCondicion(
                "Se cargan datos de municipio de nacimiento en el registro"),
                registroRcnMock.getMpioNacimientoInscrito());
        
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of consultarListadoPaises method, of class ManageBeanRCN.
     */
    @Test
    public void testConsultarListadoPaises() {
        TestConfig.inicioPruebaMetodo("consultarListadoPaises");
        this.instance.setListadoPaises(null);
        
        instance.consultarListadoPaises();
        
        assertTrue(
                TestConfig.logCondicion("Recupera el listado completo de paises desde base de datos"),
                !this.instance.getListadoPaises().isEmpty());
        
        TestConfig.finPruebaMetodo();
        
        
    }

    /**
     * Test of consultarDptos method, of class ManageBeanRCN.
     */
    @Test
    public void testConsultarDptos_ValueChangeEvent() {
        TestConfig.inicioPruebaMetodo("consultarDptos");
        ValueChangeEvent e = mock(ValueChangeEvent.class);
        this.instance.setListadoDepartamentos(null);
        when(e.getNewValue()).thenReturn(this.pais);
        
        //Caso 1
        instance.consultarDptos(e);
        assertFalse(TestConfig.logCondicion(
                "Recupera un listado de departamentos para un país, desde la base de datos"),
                this.instance.getListadoDepartamentos().isEmpty());
        
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of consultarDptos method, of class ManageBeanRCN.
     */
    @Test
    public void testConsultarDptos_Pais() {
        TestConfig.inicioPruebaMetodo("consultarDptos");
        this.instance.setListadoDepartamentos(null);

        instance.consultarDptos(this.pais);
        
        assertTrue(
                TestConfig.logCondicion("Consulta los departamentos de un país, desde base de datos"), 
                !this.instance.getListadoDepartamentos().isEmpty());
        
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of consultarMunicipio method, of class ManageBeanRCN.
     */
    @Test
    public void testConsultarMunicipio_ValueChangeEvent() {
        TestConfig.inicioPruebaMetodo("consultarMunicipio");
        Rcn rcn = new Rcn();
        this.instance.setRegistroRCN(rcn);
        rcn.setPaisNacimientoInscrito(this.pais);
        this.instance.setListadoMunicipios(null);

        ValueChangeEvent e = mock(ValueChangeEvent.class);

        when(e.getNewValue()).thenReturn(this.depto);

        this.instance.consultarMunicipio(e);
        assertTrue(TestConfig.logCondicion(
                "Se recupera una lista de municipíos, dado un país y un departamento, desde base de datos"),
                !this.instance.getListadoMunicipios().isEmpty());

        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of consultarMunicipio method, of class ManageBeanRCN.
     */
    @Test
    public void testConsultarMunicipio_Pais_Depto() {
        TestConfig.inicioPruebaMetodo("consultarMunicipio");
        instance.consultarMunicipio(this.pais, this.depto);
        
        assertTrue(
                TestConfig.logCondicion("Retorna una lista de municipios de una consulta a la base de datos"),
                !instance.getListadoMunicipios().isEmpty());
        
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of consultarCorregimiento method, of class ManageBeanRCN.
     */
    @Test
    public void testConsultarCorregimiento_ValueChangeEvent() {
        TestConfig.inicioPruebaMetodo("consultarCorregimiento");
        this.instance.setListadoCorregimiento(null);
        ValueChangeEvent e = mock(ValueChangeEvent.class);
        Rcn rcn = new Rcn();
        this.instance.setRegistroRCN(rcn);
        rcn.setDeptoNacimientoInscrito(this.depto);
        
        when(e.getNewValue()).thenReturn(this.mpio);
        
        instance.consultarCorregimiento(e);
        
        assertTrue(
                TestConfig.logCondicion("Se recupera un lista de corregimientos, dado un país y un municipio, desde la base de datos"),
                !this.instance.getListadoCorregimiento().isEmpty());
        
        TestConfig.finPruebaMetodo();
        
    }

    /**
     * Test of consultarCorregimiento method, of class ManageBeanRCN.
     */
    @Test
    public void testConsultarCorregimiento_Depto_Mpio() {
        TestConfig.inicioPruebaMetodo("consultarCorregimiento");
        
        this.instance.consultarCorregimiento(this.depto, this.mpio);
        
        assertTrue(TestConfig.logCondicion(
                "Se recupera una lista de corregimientos dados el departamento y el municipio, desde la base de datos"),
                !this.instance.getListadoCorregimiento().isEmpty());
        
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of buscarTipoDocumento method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testBuscarTipoDocumento_String() {
        System.out.println("buscarTipoDocumento");
        String implicado = "";
        ManageBeanRCN instance = new ManageBeanRCN();
        List<TipoDocRCx> expResult = null;
        List<TipoDocRCx> result = instance.buscarTipoDocumento(implicado);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of buscarTipoDocumento method, of class ManageBeanRCN.
     */
    @Test
    @Ignore
    public void testBuscarTipoDocumento_String_List() {
        System.out.println("buscarTipoDocumento");
        FacesContext context ;
        String codDoc = "";
        List<TipoDocRCx> listado = null;
        ManageBeanRCN instance = new ManageBeanRCN();
        ClaseDoc expResult = null;
        ClaseDoc result = instance.buscarTipoDocumento(codDoc, listado);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of cargarDatosAni method, of class ManageBeanRCN.
     */
    @Test
    public void testCargarDatosAni() {
        TestConfig.inicioPruebaMetodo("cargarDatosAni");

        //Configuración del requestContext mocking
        ContextMocker.mockRequestContext();

        //Configuración del facesContext usado en la prueba
        FacesContext facesContext = ContextMocker.mockFacesContext();

        //Datos de configuración
        ClaseDoc claseDoc = mock(ClaseDoc.class);
        Sexo sexo = mock(Sexo.class);
        Rcn rcn = new Rcn();
        this.instance.setRegistroRCN(rcn);

        //Caso 1
        String origen = "inscrito";
        when(claseDoc.getClaseDoc()).thenReturn("CC");
        when(sexo.getCodSexo()).thenReturn("M");
        rcn.setClaseDocIdentidadInscrito(claseDoc);
        rcn.setNumeroDocIdentidadInscrito("1023864306");
        rcn.setSexo(sexo);
        instance.cargarDatosAni(origen);
        FacesMessage mensaje = ContextMocker.getFacesMessage();
        assertTrue(
                TestConfig.logCondicion("Origen inscrito: Configura un mensaje de error FacesContext cuando este se encuentra registrado en SIRC/SIRCW"), 
                mensaje.getSeverity().equals(FacesMessage.SEVERITY_ERROR) &&
                mensaje.getSummary().equals("El inscrito por tener número de identificación con NUIP, debe tener RCN."));
        
        facesContext.release();
        
        //Caso 2
        when(claseDoc.getClaseDoc()).thenReturn("CC");
        when(sexo.getCodSexo()).thenReturn("F");
        rcn.setNumeroDocIdentidadInscrito("860");
        facesContext = ContextMocker.mockFacesContext();
        instance.cargarDatosAni(origen);
        mensaje = ContextMocker.getFacesMessage();
        assertNull(
                TestConfig.logCondicion("Origen inscrito: No se ingresa a la configuración del mensaje porque no existe un registro con tipoDoc CC, sexo F y DocId 860"), 
                mensaje);
        
        facesContext.release();
        
        //Caso 3
        origen = "padre";
        rcn = new Rcn();
        rcn.setClaseDocIdentidadPadre(claseDoc);
        rcn.setNumeroDocIdentidadPadre("19308581");
        when(claseDoc.getClaseDoc()).thenReturn("CC");
        this.instance.setRegistroRCN(rcn);
        facesContext = ContextMocker.mockFacesContext();
        this.instance.cargarDatosAni(origen);
        mensaje = ContextMocker.getFacesMessage();
        assertNotNull(
                TestConfig.logCondicion("Origen padre: Se recuperan y configuran datos de un padre"), 
                rcn.getPrimerNombrePadre());

        facesContext.release();

        //Caso 4
        origen = "madre";
        rcn = new Rcn();
        rcn.setClaseDocIdentidadMadre(claseDoc);
        rcn.setNumDocIdentidadMadre("51646071");
        when(claseDoc.getClaseDoc()).thenReturn("CC");
        this.instance.setRegistroRCN(rcn);
        facesContext = ContextMocker.mockFacesContext();
        this.instance.cargarDatosAni(origen);
        mensaje = ContextMocker.getFacesMessage();
        assertNotNull(
                TestConfig.logCondicion("Origen padre: Se recuperan y configuran datos de un padre"), 
                rcn.getPrimerNombreMadre());

        facesContext.release();
        
        //Caso 5
        origen = "denunciante";
        rcn = new Rcn();
        rcn.setClaseDocIdentidadDeclarante(claseDoc);
        rcn.setNumDocIdentidadDeclarante("19308581");
        when(claseDoc.getClaseDoc()).thenReturn("CC");
        this.instance.setRegistroRCN(rcn);
        facesContext = ContextMocker.mockFacesContext();
        this.instance.cargarDatosAni(origen);
        mensaje = ContextMocker.getFacesMessage();
        assertNotNull(
                TestConfig.logCondicion("Origen denunciante: Se recuperan y configuran datos de un denunciante"), 
                rcn.getPrimerNombreDeclarante());

        facesContext.release();
        
        //Caso 6
        origen = "testigo1";
        rcn = new Rcn();
        rcn.setClaseDocIdentidadTestigo1(claseDoc);
        rcn.setNumDocIdentidadTestigo1("144");
        when(claseDoc.getClaseDoc()).thenReturn("CC");
        this.instance.setRegistroRCN(rcn);
        facesContext = ContextMocker.mockFacesContext();
        this.instance.cargarDatosAni(origen);
        mensaje = ContextMocker.getFacesMessage();
        assertNotNull(
                TestConfig.logCondicion("Origen denunciante: Se recuperan y configuran datos de un testigo1"), 
                rcn.getPrimerNombreTestigo1());

        facesContext.release();
        
        //Caso 7
        origen = "testigo2";
        rcn = new Rcn();
        rcn.setClaseDocIdentidadTestigo2(claseDoc);
        rcn.setNumDocIdentidadTestigo2("150");
        when(claseDoc.getClaseDoc()).thenReturn("CC");
        this.instance.setRegistroRCN(rcn);
        facesContext = ContextMocker.mockFacesContext();
        this.instance.cargarDatosAni(origen);
        mensaje = ContextMocker.getFacesMessage();
        assertNotNull(
                TestConfig.logCondicion("Origen denunciante: Se recuperan y configuran datos de un testigo2"), 
                rcn.getPrimerNombreTestigo2());

        facesContext.release();
        
        TestConfig.finPruebaMetodo();
        
    }

    /**
     * Test of validarGrupoSangre method, of class ManageBeanRCN.
     */
    @Test
    public void testValidarGrupoSangre() throws NoSuchFieldException, IllegalArgumentException, IllegalAccessException {
        TestConfig.inicioPruebaMetodo("validarGrupoSangre");
        Rcn registroRcn= new Rcn();
        instance.setRegistroRCN(registroRcn);

        ValueChangeEvent e = mock(ValueChangeEvent.class);

        //Configuración del grupo sanguineo
        Field sangreInscritoField = this.instance.getClass().getDeclaredField("sangreInscrito");
        GrupoSang grupoSanguineo = new GrupoSang(new GrupoSangPK());
        sangreInscritoField.setAccessible(true);
        sangreInscritoField.set(this.instance, grupoSanguineo);

        registroRcn.setGrupoSang(grupoSanguineo);

        //Caso 1
        when(e.getNewValue()).thenReturn("O");
        grupoSanguineo.getGrupoSangPK().setFactorRh("+");
        instance.validarGrupoSangre(e);
        assertTrue(
                TestConfig.logCondicion("Se mantiene el factor Rh para el grupo sanguineo O+"),
                registroRcn.getGrupoSang().getGrupoSangPK().getFactorRh().equals("+") &&
                registroRcn.getGrupoSang().getGrupoSangPK().getGrupoSang().equals("O"));

        //Caso 2
        when(e.getNewValue()).thenReturn("O");
        grupoSanguineo.getGrupoSangPK().setFactorRh("-");
        instance.validarGrupoSangre(e);
        assertTrue(
                TestConfig.logCondicion("Se mantiene el factor Rh para el grupo sanguineo O-"),
                registroRcn.getGrupoSang().getGrupoSangPK().getFactorRh().equals("-") &&
                registroRcn.getGrupoSang().getGrupoSangPK().getGrupoSang().equals("O"));

        //Caso 3
        when(e.getNewValue()).thenReturn("NA");
        grupoSanguineo.getGrupoSangPK().setFactorRh("+");
        instance.validarGrupoSangre(e);
        assertNull(
                TestConfig.logCondicion("Se configura un valor NA para un tipo de grupo sanguineo NA+"),
                registroRcn.getGrupoSang().getGrupoSangPK().getFactorRh());

        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of validarFactorSangre method, of class ManageBeanRCN.
     */
    @Test
    public void testValidarFactorSangre() throws NoSuchFieldException, IllegalArgumentException, IllegalAccessException {
        TestConfig.inicioPruebaMetodo("validarFactorSangre");
        
        Rcn registroRcn= new Rcn();
        this.instance.setRegistroRCN(registroRcn);

        ValueChangeEvent e = mock(ValueChangeEvent.class);

        //Configuración del campo grupo sanguineo
        Field sangreInscritoField = this.instance.getClass().getDeclaredField("sangreInscrito");
        GrupoSang grupoSanguineo = new GrupoSang(new GrupoSangPK());
        sangreInscritoField.setAccessible(true);
        sangreInscritoField.set(this.instance, grupoSanguineo);

        registroRcn.setGrupoSang(grupoSanguineo);
        
        //Caso 1
        when(e.getNewValue()).thenReturn("+");
        grupoSanguineo.getGrupoSangPK().setGrupoSang("A");
        
        this.instance.validarFactorSangre(e);
        
        assertNotNull(
                TestConfig.logCondicion("Se obtiene un valor de grupo sanguineo cuando el valor de grupo sanguineo es A+"), 
                this.instance.getRegistroRCN().getGrupoSang().getGrupoSangPK().getGrupoSang());
        
        //Caso 2
        when(e.getNewValue()).thenReturn("");
        grupoSanguineo.getGrupoSangPK().setGrupoSang("A");
        
        this.instance.validarFactorSangre(e);
        
        assertNull(
                TestConfig.logCondicion("Se obtiene un valor de grupo sanguineo null cuando el factorRh es una cadena vacia"), 
                this.instance.getRegistroRCN().getGrupoSang().getGrupoSangPK().getGrupoSang());
        
        //Caso 2
        when(e.getNewValue()).thenReturn(null);
        grupoSanguineo.getGrupoSangPK().setGrupoSang("A");
        
        this.instance.validarFactorSangre(e);
        
        assertNull(
                TestConfig.logCondicion("Se obtiene un valor de grupo sanguineo null cuando el factorRh es null"), 
                this.instance.getRegistroRCN().getGrupoSang().getGrupoSangPK().getGrupoSang());
        
        TestConfig.finPruebaMetodo();
        
    }

    /**
     * Test of validarPrimeraNacionalidadInscrito method, of class ManageBeanRCN.
     */
    @Test
    public void testValidarPrimeraNacionalidadInscrito() {
        TestConfig.inicioPruebaMetodo("validarPrimeraNacionalidadInscrito");
        ValueChangeEvent e = mock(ValueChangeEvent.class);
        Rcn rcn = new Rcn();
        this.instance.setRegistroRCN(rcn);
        Pais pais1 = mock(Pais.class);
        Pais pais2 = mock(Pais.class);

        //Caso 1
        rcn.setSegundaNacionalidadInscrito(pais2);
        when(e.getNewValue()).thenReturn(pais1);
        when(pais1.getCodPais()).thenReturn(10);
        when(pais2.getCodPais()).thenReturn(10);

        this.instance.validarPrimeraNacionalidadInscrito(e);
        
        assertNull(
                TestConfig.logCondicion("Se configura el valor segundaNacionalidadInscrito como null"),
                this.instance.getRegistroRCN().getSegundaNacionalidadInscrito());
        
        
        //Caso 2
        rcn.setSegundaNacionalidadInscrito(pais2);
        when(e.getNewValue()).thenReturn(pais1);
        when(pais1.getCodPais()).thenReturn(10);
        when(pais2.getCodPais()).thenReturn(11);

        this.instance.validarPrimeraNacionalidadInscrito(e);
        
        assertTrue(
                TestConfig.logCondicion(
                        "Conserva el valor del código del país en las variables del registro de nacimiento "
                        + "primeraNacionalidadInscrito y segundaNacionalidadInscrito, diferentes a null"),
                this.instance.getRegistroRCN().getPrimeraNacionalidadInscrito() != null &&
                this.instance.getRegistroRCN().getSegundaNacionalidadInscrito() != null);
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of validarSegundaNacionalidadInscrito method, of class ManageBeanRCN.
     */
    @Test
    public void testValidarSegundaNacionalidadInscrito() {
        TestConfig.inicioPruebaMetodo("validarSegundaNacionalidadInscrito");
        ValueChangeEvent e = mock(ValueChangeEvent.class);
        Rcn rcn = new Rcn();
        this.instance.setRegistroRCN(rcn);
        Pais pais1 = mock(Pais.class);
        Pais pais2 = mock(Pais.class);

        //Caso 1
        rcn.setPrimeraNacionalidadInscrito(pais1);
        when(e.getNewValue()).thenReturn(pais2);
        when(pais1.getCodPais()).thenReturn(10);
        when(pais2.getCodPais()).thenReturn(10);

        this.instance.validarSegundaNacionalidadInscrito(e);
        
        assertNull(
                TestConfig.logCondicion("Se configura el valor primeraNacionalidadInscrito como null"),
                this.instance.getRegistroRCN().getPrimeraNacionalidadInscrito());
        
        
        //Caso 2
        rcn.setPrimeraNacionalidadInscrito(pais1);
        when(e.getNewValue()).thenReturn(pais2);
        when(pais1.getCodPais()).thenReturn(10);
        when(pais2.getCodPais()).thenReturn(11);

        this.instance.validarSegundaNacionalidadInscrito(e);
        
        assertTrue(
                TestConfig.logCondicion(
                        "Conserva el valor del código del país en las variables del registro de nacimiento "
                        + "primeraNacionalidadInscrito y segundaNacionalidadInscrito, diferentes a null"),
                this.instance.getRegistroRCN().getPrimeraNacionalidadInscrito() != null &&
                this.instance.getRegistroRCN().getSegundaNacionalidadInscrito() != null);
        TestConfig.finPruebaMetodo();
        
    }

    /**
     *No se prueba porque solo cambia el estado de las propiedades del registro de nacimiento
     */
    @Test
    @Ignore
    public void testCargarTipoDocumentoInscrito() {
        TestConfig.inicioPruebaMetodo("cargarTipoDocumentoInscrito");
        ValueChangeEvent e = mock(ValueChangeEvent.class);

        instance.cargarTipoDocumentoInscrito(e);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of consultarJuridico method, of class ManageBeanRCN.
     */
    @Test
    public void testConsultarJuridico() {
        TestConfig.inicioPruebaMetodo("consultarJuridico");
        this.instance.setListadoDeclarantesJuridicos(null);
        instance.consultarJuridico();
        
        assertTrue(
        TestConfig.logCondicion("Recupera el listado de declarantes jurídicos, desde base de datos"),
        !this.instance.getListadoDeclarantesJuridicos().isEmpty());
        
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of consultarDocAntecedentes method, of class ManageBeanRCN.
     */
    @Test
    public void testConsultarDocAntecedentes() {
        TestConfig.inicioPruebaMetodo("consultarDocAntecedentes");
        instance.consultarDocAntecedentes(null);
        assertTrue(
                TestConfig.logCondicion("Recupera una lista de tipos de documento antecedente desde la base de datos"),
                !this.instance.getListadoTipoDocAntecentes().isEmpty());
        
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of mostrarFuncionarioReconocimiento method, of class ManageBeanRCN.
     */
    @Test
    public void testMostrarFuncionarioReconocimiento() {
        TestConfig.inicioPruebaMetodo("mostrarFuncionarioReconocimiento");
        Rcn rcn = new Rcn();
        this.instance.setRegistroRCN(rcn);
        
        ValueChangeEvent e = mock(ValueChangeEvent.class);
        TipoFiliacion tipoFiliacion = mock(TipoFiliacion.class);
        
        when(e.getNewValue()).thenReturn(tipoFiliacion);
        
        //Caso 1
        when(tipoFiliacion.getCodTipoFiliacion()).thenReturn('L');
        this.instance.mostrarFuncionarioReconocimiento(e);
        
        assertFalse(TestConfig.logCondicion(
                "Se obtiene valor falso de bloquearFuncionarioReconocimiento cuando el codTipoFiliacion es diferente a R"),
                this.instance.isBloquearFuncionarioReconocimiento());
        
        //Caso 2
        when(tipoFiliacion.getCodTipoFiliacion()).thenReturn('R');
        this.instance.mostrarFuncionarioReconocimiento(e);
        
        assertTrue(TestConfig.logCondicion(
                "Se obtiene valor verdadero de bloquearFuncionarioReconocimiento cuando el codTipoFiliacion es igual a R"),
                this.instance.isBloquearFuncionarioReconocimiento());
    
        TestConfig.finPruebaMetodo();
    }
    
    /**
     * Test of mostrarNotas method, of class ManageBeanRCN.
     */
    @Test
    public void testMostrarNotas() {
        TestConfig.inicioPruebaMetodo("mostrarNotas");

        Rcn registroRcn = mock(Rcn.class);
        TipoDocAntecedente tipoDoc = mock(TipoDocAntecedente.class);
        ValueChangeEvent ev = mock(ValueChangeEvent.class);

        //Datos de inicio
        when(registroRcn.getTipoDocAntecedente()).thenReturn(tipoDoc);
        when(tipoDoc.getCodTipoDocAntecedente()).thenReturn("CC");
        instance.setRegistroRCN(registroRcn);

        instance.mostrarNotas(ev);
        assertTrue(TestConfig.logCondicion(
                "Se recuperan las notas de la base de datos"),
                !instance.getListadoNotasDTO().isEmpty());
        
        TestConfig.finPruebaMetodo();
    }

    /**
     * Test of setListadoPaises method, of class ManageBeanRCN.
     */
    @Test
    public void testSetListadoPaises() {
        System.out.println("setListadoPaises");
        List<Pais> paises = null;
        ManageBeanRCN instance = new ManageBeanRCN();
        instance.setListadoPaises(paises);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
}
