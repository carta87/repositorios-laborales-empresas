/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.config.sgr;

/**
 * Clase que inicializa a Spring Security
 * 
 * @author José Polo - 03-10-2018
 */
import org.springframework.security.web.context.*;

public class SecurityWebApplicationInitializer
        extends AbstractSecurityWebApplicationInitializer {
    
    /**
     * Habilita la publicación de eventos de sesion, es necesario para informar el
     * cierre de la sesion.
     * @return true
     */
    @Override
    protected boolean enableHttpSessionEventPublisher() {
        return true;
    }

    /**
     * Constructor de la clase.
     */
    public SecurityWebApplicationInitializer() {
        super(SecurityConfig.class);
    }
}
