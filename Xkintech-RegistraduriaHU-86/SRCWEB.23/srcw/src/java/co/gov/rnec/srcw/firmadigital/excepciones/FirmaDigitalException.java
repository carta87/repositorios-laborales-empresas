/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.firmadigital.excepciones;

/**
 *
 * @author ljreyes
 */
public class FirmaDigitalException extends Exception {
    public FirmaDigitalException(String message, Throwable cause) {
        super(message, cause);
    }
    public FirmaDigitalException(String message) {
        super(message);
    }
}
