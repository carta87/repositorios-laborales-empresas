/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.config.sgr;

import co.gov.rnec.srcw.config.PropertyGetter;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.MissingCsrfTokenException;

/**
 * Manejador de acceso no permitido.
 * 
 * <p>Fecha de creación: 2019-04-24.</p>
 * 
 * @author Leonardo Reyes
 */
public class SRCWAccessDeniedHandler implements AccessDeniedHandler {
    private static final Logger LOG = Logger.getLogger(SRCWAccessDeniedHandler.class.getName());
    
    /** Mensaje a mostrar al redirección al formulario de inicio de sesión. */
    private static final String MENSAJE_INTENTE_NUEVAMENTE = PropertyGetter.getLanguegeProperty("signin.msg.intente.nuevamente");
    
    @Override
    public void handle(HttpServletRequest hsr, HttpServletResponse hsr1, AccessDeniedException ade) throws IOException, ServletException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        LOG.log(Level.INFO, "1");
        
        if (auth != null) {
            LOG.log(Level.WARNING, "Usuario: {0} intento ingresar a la URL protegida: {1}", new Object[]{auth.getName(), hsr.getRequestURI()});
        }
        
        if (ade instanceof MissingCsrfTokenException) {
            LOG.log(Level.INFO, "1.1");
            /* Handle as a session timeout (redirect, etc).
            Even better if you inject the InvalidSessionStrategy
            used by your SessionManagementFilter, like this:
            invalidSessionStrategy.onInvalidSessionDetected(request, response);
            */
            hsr.getSession(false).setAttribute("SesionInvalidada", MENSAJE_INTENTE_NUEVAMENTE);
            hsr1.sendRedirect("signin.jsp");
        } else {
            LOG.log(Level.INFO, "1.2");
            /* Redirect to a error page, send HTTP 403, etc. */
            hsr1.sendRedirect("403.jsp");
        }
        LOG.log(Level.INFO, "2");
    }
}
