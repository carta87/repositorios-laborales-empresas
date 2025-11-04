/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.cucomunes;

import co.gov.rnec.srcw.config.PropertyGetter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *
 * @author Sergio
 */
public class ValidacionDocumentoPorTipo {

    /**
     * Valida que el numero de documento del inscrito tenga el formato correcto
     *
     * @param claseDocumentoElegida El codigo de la clase del documento a
     * validar (Eje: TI, CC, RC, etc)
     * @param numeroDocumentoAValidar El numero de documento a validar
     * @return TRUE si el numero de documento es valido, FALSE en caso contrario
     */
    public static boolean validarNumeroDocumentoInscrito(String claseDocumentoElegida, String numeroDocumentoAValidar) {
        boolean numeroDocumentoEsValido = false;
        if (claseDocumentoElegida != null && numeroDocumentoAValidar != null) {
            boolean validacion1 = false;
            boolean validacion2 = false;

            if (claseDocumentoElegida.equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))
                    || claseDocumentoElegida.equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_REGISTRO_CIVIL"))
                    || claseDocumentoElegida.equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"))) {

                //Si la clase de documento elegida es cédula
                if (claseDocumentoElegida.equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                    Pattern patron1y10Digitos = Pattern.compile("^[0-9]{1,10}$");
                    Matcher comparador1y10Digitos = patron1y10Digitos.matcher(numeroDocumentoAValidar);
                    validacion1 = comparador1y10Digitos.matches();
                }
                //Si la clase de documento elegida es registro civil o tarjeta de identidad
                if (claseDocumentoElegida.equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_REGISTRO_CIVIL"))
                        || claseDocumentoElegida.equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"))) {
                    Pattern patron10y11Digitos = Pattern.compile("^[0-9]{10,11}$");
                    Matcher comparador10y11Digitos = patron10y11Digitos.matcher(numeroDocumentoAValidar);
                    validacion1 = comparador10y11Digitos.matches();
                }

                if (numeroDocumentoAValidar.length() == 10) {
                    //Verificar que los 3 primeros caracteres sean alfanumericos
                    String codOficina = numeroDocumentoAValidar.substring(0, 3);
                    Pattern patronAlfanumerico = Pattern.compile("^[a-zA-Z0-9]*$");
                    Matcher comparadorAlfaNumerico = patronAlfanumerico.matcher(codOficina);
                    boolean validacionInterna1 = comparadorAlfaNumerico.matches();

                    //Verificar que los 7 ultimos caracteres sean un consecutivo
                    //mayor que 3000000
                    String consecutivo = numeroDocumentoAValidar.substring(3, 10);
                    Pattern patronNumerico = Pattern.compile("^[0-9]*$");
                    Matcher comparadorNumerico = patronNumerico.matcher(consecutivo);
                    boolean validacionInterna2 = false;
                    if (comparadorNumerico.matches()) {
                        Integer consecutivoInt = Integer.parseInt(consecutivo);
                        if (consecutivoInt > 3000000) {
                            validacionInterna2 = true;
                        }
                    }
                    validacion2 = validacionInterna1 && validacionInterna2;
                }
                numeroDocumentoEsValido = validacion1 || validacion2;
            } else {
                numeroDocumentoEsValido = true;
            }
        }
        return numeroDocumentoEsValido;
    }
}
