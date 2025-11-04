/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.config.sgr;

import org.springframework.security.core.AuthenticationException;

/**
 *
 * Clase para el envio de excepciones relacionadas con el inicio de sesion.
 * 
 * @author Jose Polo - 12/10/2018
 */
public class SignInException extends AuthenticationException{
    
    /**
     * Constructor de la clase
     * @param msg El mensaje a mostrar en la excepcion.
     */
    public SignInException(String msg) {
        super(msg);
    }
    
}
