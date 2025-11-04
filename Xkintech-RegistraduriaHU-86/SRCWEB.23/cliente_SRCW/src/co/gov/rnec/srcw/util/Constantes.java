/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.util;

import java.util.ResourceBundle;

/**
 * Clase creada para manejar las constantes definidas en el archivo
 * properties_srcw_cliente y demás constantes usadas por la libreria.
 *
 * @author José Polo
 */
public class Constantes {

    public static final ResourceBundle PROPERTIES = ResourceBundle.getBundle("srcw_cliente");
    /**
     * Acronimo de registro civil de defuncion
     */
    public final static String RCD = "RCD";
    /**
     * Acronimo de registro civil de matrimonio
     */
    public final static String RCM = "RCM";
    /**
     * Acronimo de registro civil de nacimiento
     */
    public final static String RCN = "RCN";
    /**
     * Tarjeta de identidad
     */
    public final static String VTI = "VTI";
    /**
     * Identificacion por NIP
     */
    public final static String VNIPRCN = "VNIPRCN";
    public final static String OK = "OK";
    /**
     * URL a la base de datos con la informacion del cliente
     */
    public static final String DB_URL = PROPERTIES.getString("DB_URL");
    /**
     * Usuario de la base de datos con la informacion del cliente
     */
    public static final String DB_USUARIO = PROPERTIES.getString("DB_USUARIO");
    /**
     * Contraseña de la base de datos con la informacion del cliente
     */
    public static final String DB_CONTRASENA = PROPERTIES.getString("DB_CONTRASENA");
    /**
     * Id del parametro que contiene la ip del host
     */
    public static final String IP_HOST_PARAM = PROPERTIES.getString("IP_HOST_PARAM");
    /**
     * Id del parametro que contiene la ip del cliente
     */
    public static final String IP_CLIENTE_PARAM = PROPERTIES.getString("IP_CLIENTE_PARAM");
    /**
     * Id del parametro que contiene la mac del host
     */
    public static final String MAC_HOST_PARAM = PROPERTIES.getString("MAC_HOST_PARAM");
    /**
     * Id del parametro que contiene la MAC del cliente
     */
    public static final String MAC_CLIENTE_PARAM = PROPERTIES.getString("MAC_CLIENTE_PARAM");
    /**
     * Id del parametro que contiene el nombre usuario del cliente
     */
    public static final String ID_CLIENTE_PARAM = PROPERTIES.getString("ID_CLIENTE_PARAM");
    /**
     * Id del parametro que contiene la clave del cliente
     */
    public static final String CLAVE_CLIENTE_PARAM = PROPERTIES.getString("CLAVE_CLIENTE_PARAM");
    /**
     * Caracter usado por el sistema SRCW para representar el sexo vacio
     */
    public final static String SEXO_VACIO = PROPERTIES.getString("SEXO_VACIO");
    /**
     * Caracter usado por el web service para representar el sexo vacio
     */
    public final static String SEXO_VACIO_WS = PROPERTIES.getString("SEXO_VACIO_WS");
    public static final String ERROR_CONSULTA_DATOS_CLIENTE = PROPERTIES.getString("ERROR_CONSULTA_DATOS_CLIENTE");
    public static final String CASO_NO_SOPORTADO = PROPERTIES.getString("CASO_NO_SOPORTADO");
    public static final String RESPUESTA_NULA = PROPERTIES.getString("RESPUESTA_NULA");
    public final static String FALTAN_DATOS_OBLIGATORIOS = "FALTAN_DATOS_OBLIGATORIOS";
    public static final String TAMANO_SERIAL = PROPERTIES.getString("TAMANO_SERIAL");
    public static final String TAMANO_NUMERO_DOCUMENTO = PROPERTIES.getString("TAMANO_NUMERO_DOCUMENTO");
    public static final String TAMANO_NUMERO_NIP = PROPERTIES.getString("TAMANO_NUMERO_NIP");
    /**
     * Tipo de documento cedula
     */
    public static final String CEDULA_DE_CIUDADANIA = PROPERTIES.getString("CEDULA_DE_CIUDADANIA");
    /**
     * Tipo de documento registro civil
     */
    public static final String REGISTRO_CIVIL = PROPERTIES.getString("REGISTRO_CIVIL");
    /**
     * Tipo de documento tarjeta de identidad
     */
    public static final String TARJETA_DE_IDENTIDAD = PROPERTIES.getString("TARJETA_DE_IDENTIDAD");
    /**
     * Mensaje de error que se envia cuando el formato de la fecha es invalido
     */
    public static final String FECHA_INVALIDA = PROPERTIES.getString("FECHA_INVALIDA");
    /**
     * Mensaje de error que se envia cuando ocurre error al actualizar la clave
     */
    public static final String ERROR_ACTUALIZAR_CLAVE = PROPERTIES.getString("ERROR_ACTUALIZAR_CLAVE");
    /**
     * id del parametro contenido en la tabla SIRCANI.SICARNI_PARAMETRO con el
     * valor de la llave usada para cifrar la clave del cliente
     */
    public static final String LLAVE_CLIENTE_PARAM = PROPERTIES.getString("LLAVE_CLIENTE_PARAM");
    /**
     * Error de registro no encontrado al consultar el estado de un proceso de vinculación, complementación o corrección.
     */
    public static final String ERROR_NUT_NO_EXISTE = PROPERTIES.getString("ERROR_NUT_NO_EXISTE");
}
