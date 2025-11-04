package co.gov.rnec.srcw.filters;

import co.gov.rnec.srcw.config.PropertyGetter;
import java.io.IOException;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.web.filter.GenericFilterBean;

/**
 * Filtro que captura todas las peticiones que se hacen en la aplicacion.
 * 
 * <p>Listado de funcionalidades</p>
 * 
 * <ul>
 * <li>Verifica si la peticion enviada proviene de una llamada ajax y si la sesion
 * ya ha expirado envia el codigo de error 900.</li>
 * <li>Si el usuario tiene la bandera de cambio de clave activa lo redirecciona a
 * al formulario de cambio de clave primera vez.</li>
 * </ul>
 * 
 * @author Jose Polo - 26/02/2019
 */
public class SpringFilter extends GenericFilterBean {
    
    /**
     * Codigo 900 de la aplicacion que indica que la sesion ha expirado
     */
    private static final int SESION_EXPIRADA = Integer.parseInt(PropertyGetter.getConfigProperty("SESION_EXPIRADA"));
    /**
     * Mensaje que se enviara cuando la sesion ha expirado.
     */
    private static final String SESION_EXPIRADA_MENSAJE = PropertyGetter.getLanguegeProperty("sesion.expirada");

    @Override
    public void doFilter(ServletRequest servletRequest,
            ServletResponse servletResponse, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpServletRequest = (HttpServletRequest) servletRequest;
        HttpServletResponse httpServletResponse = (HttpServletResponse) servletResponse;
        
        httpServletRequest.setCharacterEncoding("iso-8859-1");
        
        boolean cambiaClave = false;
        String uri = httpServletRequest.getRequestURI();
        boolean esAjax = "XMLHttpRequest".equals(httpServletRequest.getHeader("X-Requested-With"));
        
        int extensionInicio = uri.lastIndexOf(".");
        String extension = (extensionInicio > 0) ? uri.substring(extensionInicio) : "";

        if (!extension.equalsIgnoreCase(".css") && !extension.equalsIgnoreCase(".js") && !extension.equalsIgnoreCase(".pdf")) {
            httpServletResponse.setContentType("text/html; charset=iso-8859-1");
        }
    
        
        if (esAjax && httpServletRequest.getSession().getAttribute("usuario") == null) {
                httpServletResponse.setStatus(SESION_EXPIRADA);
                httpServletResponse.sendError(SESION_EXPIRADA, SESION_EXPIRADA_MENSAJE);
                httpServletResponse.flushBuffer();
                return;
        }
        
        if (httpServletRequest.getSession().getAttribute("cambiaclave") != null) {
            cambiaClave = (Boolean) httpServletRequest.getSession().getAttribute("cambiaclave");
        }
        
        if (cambiaClave) {    
            if (uri.equals("/srcw/cambiaclavepv.jsf")
                    || uri.equals("/srcw/cambiaclavepv.xhtml")
                    || uri.equals("/srcw/logout.jsp")
                    || uri.contains("theme.css.jsf")
                    || uri.contains("theme.css.jsf?ln=primefaces-aristo")
                    || uri.contains("primefaces.css.jsf?ln=primefaces&v=4.0")
                    || uri.contains("jquery.js.jsf?ln=primefaces&v=4.0")
                    || uri.contains("primefaces.js.jsf?ln=primefaces&v=4.0")
                    || uri.contains("jquery-plugins.js.jsf?ln=primefaces&v=4.0")
                    || uri.contains("messages.png.jsf")
                    || extension.equalsIgnoreCase(".css")
                    || extension.equalsIgnoreCase(".js")
                    || extension.equalsIgnoreCase(".jpg")
                    || extension.equalsIgnoreCase(".png")) {
                chain.doFilter(servletRequest, servletResponse);
            } else {
                httpServletResponse.sendRedirect("cambiaclavepv.jsf");
            }
        } else {
            chain.doFilter(servletRequest, servletResponse);
        }
    }
}