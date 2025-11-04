/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.sirc;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Oficina;
import java.math.BigInteger;
import java.util.Locale;
import static org.junit.Assert.*;
import org.junit.Test;

/**
 * Pruebas unitarias Caso de Uso Asignar Serial.
 * @author Leonardo Reyes - IDSYSTEM
 */
public class CtrlAsignarSerialTest {
    /** Oficina que tiene rangos de serial. */
    private Oficina oficinaConRango;
    
    /** Oficina sin rangos de de serial. */
    private Oficina oficinaSinRango;
    
    /** Instacia de la clase {@link co.gov.rnec.srcw.model.CtrlAsignarSerial CtrlAsignarSerial} a probar. */
    private CtrlAsignarSerial instance;
    
    /** Objeto de localización usado en la internacionalización. */
    private Locale locale;
    
    /**
     * Constructor vacio de la clase de pruebas.
     */
    public CtrlAsignarSerialTest() {
        JpaGenericController.initEntityManagerFactorySRCW();
        
        JpaGenericController<Oficina> oDao = new JpaGenericController<Oficina>(Oficina.class);
        oficinaConRango = oDao.find("EEL");
        oficinaSinRango = oDao.find("A1B");
        
        instance = CtrlAsignarSerial.getAsignacionSerial(new Oficina("A1B"));
        
        locale = new Locale("ES");
    }

    /**
     * <p>Prueba para el método asignarSerial de la clase CtrlAsignarSerial.</p>
     * <p>Se prueba la falta de parámetros requeridos para la realización de la asignación de serial.</p>
     */
    @Test
    public void testAsignarSerialFallosSinDatos() {
        System.out.println("testAsignarSerialFallosSinDatos");
        
        String tipoRegistro = "RCD";
        BigInteger result;
        
        //Fallos por falta de datos
        result = instance.asignarSerial(null, null, null, locale, "usuario");
        assertNull(result);
        assertEquals("No se tiene información de la oficina en donde se asignara el serial. Oficina: null.", instance.getMsgResultado());
        instance.terminar(false);
        
        result = instance.asignarSerial(oficinaConRango, null, null, locale, "usuario");
        assertNull(result);
        assertEquals("Debe indicar el tipo de registro civil. Registro Civil: null.", instance.getMsgResultado());
        instance.terminar(false);
        
        result = instance.asignarSerial(oficinaConRango, "", null, locale, "usuario");
        assertNull(result);
        assertEquals("Debe indicar el tipo de registro civil. Registro Civil: null.", instance.getMsgResultado());
        instance.terminar(false);
        
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, null, locale, "usuario");
        assertNull(result);
        assertEquals("Serial ingresado por el usuario faltante. Serial: null.", instance.getMsgResultado());
        instance.terminar(false);
    }

    /**
     * <p>Prueba para el método asignarSerial de la clase CtrlAsignarSerial.</p>
     * <p>Pruebas para RCD.</p>
     */
    @Test
    public void testAsignarSerialRCD() {
        System.out.println("testAsignarSerialRCD");
        
        String tipoRegistro = "RCD";
        BigInteger serial;
        BigInteger result;
        
        /************************************** FALLOS **************************************/
        //Sin rangos en uso o disponibles para la oficina.
        serial = new BigInteger("1");
        result = instance.asignarSerial(oficinaSinRango, tipoRegistro, serial, locale, "usuario");
        assertNull(result);
        assertEquals("No existe un Rango de Serial asignado a la Oficina: " 
                + oficinaSinRango.getDescripcion() + ", para Tipo de Registro: " + tipoRegistro 
                + ", en estado \"Disponible\" o \"En Uso\", por lo cual no es posible efectuar asignación de Serial.", instance.getMsgResultado());
        instance.terminar(false);
        
        //Rango en uso: serial fuera del rango en uso.
        serial = new BigInteger("54310");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertNull(result);
        assertEquals("El Serial: " + serial.longValue() + ", no corresponde al rango En Uso: " 
                + "54311 – 54320 de la Oficina: " + oficinaConRango.getDescripcion() 
                + ", para Tipo de Registro: " + tipoRegistro + ", por lo cual no es posible efectuar asignación de este Serial.", instance.getMsgResultado());
        instance.terminar(false);
        
        //Rango en uso: serial fuera del rango en uso.
        serial = new BigInteger("54321");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertNull(result);
        assertEquals("El Serial: " + serial.longValue() + ", no corresponde al rango En Uso: " 
                + "54311 – 54320 de la Oficina: " + oficinaConRango.getDescripcion() 
                + ", para Tipo de Registro: " + tipoRegistro + ", por lo cual no es posible efectuar asignación de este Serial.", instance.getMsgResultado());
        instance.terminar(false);
        
        /************************************************************************************/
        
        
        /******************************** ASIGNACION  SERIAL ********************************/
        //Se cierra el rango en uso.
        serial = new BigInteger("54311");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertEquals(serial, result);
        assertEquals("", instance.getMsgResultado());
        instance.terminar(true);
        
        /************************************************************************************/
        
        
        /************************************** FALLOS **************************************/
        //Rangos disponibles: serial diferente del valor inicial.
        serial = new BigInteger("54335");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertNull(result);
        assertEquals("El Serial: " + serial.longValue() + ", de la Oficina: " 
                + oficinaConRango.getDescripcion() + ", para Tipo de Registro: " + tipoRegistro 
                + ", no corresponde al valor inicial en los rangos disponibles, por lo cual no es posible efectuar asignación de este Serial.", instance.getMsgResultado());
        instance.terminar(false);
        
        /************************************************************************************/
        
        
        /******************************** ASIGNACION  SERIAL ********************************/
        //Se asigna el primer serial del rango disponible.
        serial = new BigInteger("54331");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertEquals(serial, result);
        assertEquals("", instance.getMsgResultado());
        instance.terminar(true);
        
        /************************************************************************************/
        
        
        /************************************** FALLOS **************************************/
        //Serial esta en uso en la tabla SircRCD
        serial = new BigInteger("54332");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertNull(result);
        assertEquals("El Serial: " + serial.longValue() + ", de la Oficina: " 
                + oficinaConRango.getDescripcion() + ", para Tipo de Registro: " + tipoRegistro 
                + ", existe en la base de datos, por lo cual no es posible efectuar asignación de este Serial.", instance.getMsgResultado());
        instance.terminar(false);
        
        //Serial esta en uso en la tabla RCD
        serial = new BigInteger("54333");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertNull(result);
        assertEquals("El Serial: " + serial.longValue() + ", de la Oficina: " 
                + oficinaConRango.getDescripcion() + ", para Tipo de Registro: " + tipoRegistro 
                + ", existe en la base de datos, por lo cual no es posible efectuar asignación de este Serial.", instance.getMsgResultado());
        instance.terminar(false);
        
        //Serial anulado.
        serial = new BigInteger("54334");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertNull(result);
        assertEquals("El Serial: " + serial.longValue() + ", de la Oficina: " 
                + oficinaConRango.getDescripcion() + ", para Tipo de Registro: " + tipoRegistro 
                + ", se encuentra en la base de datos de seriales anulados, por lo cual no es posible efectuar asignación de este Serial.", instance.getMsgResultado());
        instance.terminar(false);
        
        /************************************************************************************/
        
        
        /******************************** ASIGNACION  SERIAL ********************************/
        //Se asigna serial y el rango se mantiene en uso.
        serial = new BigInteger("54335");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertEquals(serial, result);
        assertEquals("", instance.getMsgResultado());
        instance.terminar(true);
        
        /************************************************************************************/
    }

    /**
     * <p>Prueba para el método asignarSerial de la clase CtrlAsignarSerial.</p>
     * <p>Pruebas para RCM.</p>
     */
    @Test
    public void testAsignarSerialRCM() {
        System.out.println("testAsignarSerialRCM");
        
        String tipoRegistro = "RCM";
        BigInteger serial;
        BigInteger result;
        
        /************************************** FALLOS **************************************/
        //Sin rangos en uso o disponibles para la oficina.
        serial = new BigInteger("1");
        result = instance.asignarSerial(oficinaSinRango, tipoRegistro, serial, locale, "usuario");
        assertNull(result);
        assertEquals("No existe un Rango de Serial asignado a la Oficina: " 
                + oficinaSinRango.getDescripcion() + ", para Tipo de Registro: " + tipoRegistro 
                + ", en estado \"Disponible\" o \"En Uso\", por lo cual no es posible efectuar asignación de Serial.", instance.getMsgResultado());
        instance.terminar(false);
        
        //Rango en uso: serial fuera del rango en uso.
        serial = new BigInteger("44310");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertNull(result);
        assertEquals("El Serial: " + serial.longValue() + ", no corresponde al rango En Uso: " 
                + "44311 – 44320 de la Oficina: " + oficinaConRango.getDescripcion() 
                + ", para Tipo de Registro: " + tipoRegistro + ", por lo cual no es posible efectuar asignación de este Serial.", instance.getMsgResultado());
        instance.terminar(false);
        
        //Rango en uso: serial fuera del rango en uso.
        serial = new BigInteger("44321");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertNull(result);
        assertEquals("El Serial: " + serial.longValue() + ", no corresponde al rango En Uso: " 
                + "44311 – 44320 de la Oficina: " + oficinaConRango.getDescripcion() 
                + ", para Tipo de Registro: " + tipoRegistro + ", por lo cual no es posible efectuar asignación de este Serial.", instance.getMsgResultado());
        instance.terminar(false);
        
        /************************************************************************************/
        
        
        /******************************** ASIGNACION  SERIAL ********************************/
        //Se cierra el rango en uso.
        serial = new BigInteger("44311");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertEquals(serial, result);
        assertEquals("", instance.getMsgResultado());
        instance.terminar(true);
        
        /************************************************************************************/
        
        
        /************************************** FALLOS **************************************/
        //Rangos disponibles: serial diferente del valor inicial.
        serial = new BigInteger("44335");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertNull(result);
        assertEquals("El Serial: " + serial.longValue() + ", de la Oficina: " 
                + oficinaConRango.getDescripcion() + ", para Tipo de Registro: " + tipoRegistro 
                + ", no corresponde al valor inicial en los rangos disponibles, por lo cual no es posible efectuar asignación de este Serial.", instance.getMsgResultado());
        instance.terminar(false);
        
        /************************************************************************************/
        
        
        /******************************** ASIGNACION  SERIAL ********************************/
        //Se asigna el primer serial del rango disponible.
        serial = new BigInteger("44331");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertEquals(serial, result);
        assertEquals("", instance.getMsgResultado());
        instance.terminar(true);
        
        /************************************************************************************/
        
        
        /************************************** FALLOS **************************************/
        //Serial esta en uso en la tabla SircRCM
        serial = new BigInteger("44332");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertNull(result);
        assertEquals("El Serial: " + serial.longValue() + ", de la Oficina: " 
                + oficinaConRango.getDescripcion() + ", para Tipo de Registro: " + tipoRegistro 
                + ", existe en la base de datos, por lo cual no es posible efectuar asignación de este Serial.", instance.getMsgResultado());
        instance.terminar(false);
        
        //Serial esta en uso en la tabla RCM
        serial = new BigInteger("44333");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertNull(result);
        assertEquals("El Serial: " + serial.longValue() + ", de la Oficina: " 
                + oficinaConRango.getDescripcion() + ", para Tipo de Registro: " + tipoRegistro 
                + ", existe en la base de datos, por lo cual no es posible efectuar asignación de este Serial.", instance.getMsgResultado());
        instance.terminar(false);
        
        //Serial anulado.
        serial = new BigInteger("44334");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertNull(result);
        assertEquals("El Serial: " + serial.longValue() + ", de la Oficina: " 
                + oficinaConRango.getDescripcion() + ", para Tipo de Registro: " + tipoRegistro 
                + ", se encuentra en la base de datos de seriales anulados, por lo cual no es posible efectuar asignación de este Serial.", instance.getMsgResultado());
        instance.terminar(false);
        
        /************************************************************************************/
        
        
        /******************************** ASIGNACION  SERIAL ********************************/
        //Se asigna serial y el rango se mantiene en uso.
        serial = new BigInteger("44335");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertEquals(serial, result);
        assertEquals("", instance.getMsgResultado());
        instance.terminar(true);
        
        /************************************************************************************/
    }

    /**
     * <p>Prueba para el método asignarSerial de la clase CtrlAsignarSerial.</p>
     * <p>Pruebas para RCN.</p>
     */
    @Test
    public void testAsignarSerialRCN() {
        System.out.println("testAsignarSerialRCN");
        
        String tipoRegistro = "RCN";
        BigInteger serial;
        BigInteger result;
        
        /************************************** FALLOS **************************************/
        //Sin rangos en uso o disponibles para la oficina.
        serial = new BigInteger("1");
        result = instance.asignarSerial(oficinaSinRango, tipoRegistro, serial, locale, "usuario");
        assertNull(result);
        assertEquals("No existe un Rango de Serial asignado a la Oficina: " 
                + oficinaSinRango.getDescripcion() + ", para Tipo de Registro: " + tipoRegistro 
                + ", en estado \"Disponible\" o \"En Uso\", por lo cual no es posible efectuar asignación de Serial.", instance.getMsgResultado());
        instance.terminar(false);
        
        //Rango en uso: serial fuera del rango en uso.
        serial = new BigInteger("34310");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertNull(result);
        assertEquals("El Serial: " + serial.longValue() + ", no corresponde al rango En Uso: " 
                + "34311 – 34320 de la Oficina: " + oficinaConRango.getDescripcion() 
                + ", para Tipo de Registro: " + tipoRegistro + ", por lo cual no es posible efectuar asignación de este Serial.", instance.getMsgResultado());
        instance.terminar(false);
        
        //Rango en uso: serial fuera del rango en uso.
        serial = new BigInteger("34321");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertNull(result);
        assertEquals("El Serial: " + serial.longValue() + ", no corresponde al rango En Uso: " 
                + "34311 – 34320 de la Oficina: " + oficinaConRango.getDescripcion() 
                + ", para Tipo de Registro: " + tipoRegistro + ", por lo cual no es posible efectuar asignación de este Serial.", instance.getMsgResultado());
        instance.terminar(false);
        
        /************************************************************************************/
        
        
        /******************************** ASIGNACION  SERIAL ********************************/
        //Se cierra el rango en uso.
        serial = new BigInteger("34311");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertEquals(serial, result);
        assertEquals("", instance.getMsgResultado());
        instance.terminar(true);
        
        /************************************************************************************/
        
        
        /************************************** FALLOS **************************************/
        //Rangos disponibles: serial diferente del valor inicial.
        serial = new BigInteger("34336");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertNull(result);
        assertEquals("El Serial: " + serial.longValue() + ", de la Oficina: " 
                + oficinaConRango.getDescripcion() + ", para Tipo de Registro: " + tipoRegistro 
                + ", no corresponde al valor inicial en los rangos disponibles, por lo cual no es posible efectuar asignación de este Serial.", instance.getMsgResultado());
        instance.terminar(false);
        
        /************************************************************************************/
        
        
        /******************************** ASIGNACION  SERIAL ********************************/
        //Se asigna el primer serial del rango disponible.
        serial = new BigInteger("34331");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertEquals(serial, result);
        assertEquals("", instance.getMsgResultado());
        instance.terminar(true);
        
        /************************************************************************************/
        
        
        /************************************** FALLOS **************************************/
        //Serial esta en uso en la tabla SircRCNNuip
        serial = new BigInteger("34332");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertNull(result);
        assertEquals("El Serial: " + serial.longValue() + ", de la Oficina: " 
                + oficinaConRango.getDescripcion() + ", para Tipo de Registro: " + tipoRegistro 
                + ", existe en la base de datos, por lo cual no es posible efectuar asignación de este Serial.", instance.getMsgResultado());
        instance.terminar(false);
        
        //Serial esta en uso en la tabla SircRCNNip
        serial = new BigInteger("34333");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertNull(result);
        assertEquals("El Serial: " + serial.longValue() + ", de la Oficina: " 
                + oficinaConRango.getDescripcion() + ", para Tipo de Registro: " + tipoRegistro 
                + ", existe en la base de datos, por lo cual no es posible efectuar asignación de este Serial.", instance.getMsgResultado());
        instance.terminar(false);
        
        //Serial esta en uso en la tabla RCN
        serial = new BigInteger("34334");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertNull(result);
        assertEquals("El Serial: " + serial.longValue() + ", de la Oficina: " 
                + oficinaConRango.getDescripcion() + ", para Tipo de Registro: " + tipoRegistro 
                + ", existe en la base de datos, por lo cual no es posible efectuar asignación de este Serial.", instance.getMsgResultado());
        instance.terminar(false);
        
        //Serial anulado.
        serial = new BigInteger("34335");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertNull(result);
        assertEquals("El Serial: " + serial.longValue() + ", de la Oficina: " 
                + oficinaConRango.getDescripcion() + ", para Tipo de Registro: " + tipoRegistro 
                + ", se encuentra en la base de datos de seriales anulados, por lo cual no es posible efectuar asignación de este Serial.", instance.getMsgResultado());
        instance.terminar(false);
        
        /************************************************************************************/
        
        
        /******************************** ASIGNACION  SERIAL ********************************/
        //Se asigna serial y el rango se mantiene en uso.
        serial = new BigInteger("34336");
        result = instance.asignarSerial(oficinaConRango, tipoRegistro, serial, locale, "usuario");
        assertEquals(serial, result);
        assertEquals("", instance.getMsgResultado());
        instance.terminar(true);
        
        /************************************************************************************/
    }
}
