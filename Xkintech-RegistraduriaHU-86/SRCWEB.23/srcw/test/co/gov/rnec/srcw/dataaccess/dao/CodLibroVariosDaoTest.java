/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.CodLibroVarios;
import co.gov.rnec.srcw.model.Oficina;
import javax.naming.NamingException;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import resources.TestConfig;

/**
 *
 * @author cesar.cañas
 */
public class CodLibroVariosDaoTest {
    
    
    @BeforeClass
    public static void setUpClass() throws NamingException {
        TestConfig.setUpDBConnection();
        TestConfig.inicioPruebaClase("CodLibroVariosDao");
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
     * Test of consultarConsecutivo method, of class CodLibroVariosDao.
     */
    @Test
    public void testConsultarConsecutivo() throws Exception {
        System.out.println("consultarConsecutivo");
        Oficina oficina = Mockito.mock(Oficina.class);
        Mockito.when(oficina.getCodOficina()).thenReturn("AHC");
        
        CodLibroVariosDao instance = new CodLibroVariosDao();
        CodLibroVarios result = instance.consultarConsecutivo(oficina);
        assertNotNull(result);
    }
    
}
