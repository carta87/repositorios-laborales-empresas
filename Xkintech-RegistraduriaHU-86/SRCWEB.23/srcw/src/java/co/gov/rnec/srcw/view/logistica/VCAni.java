/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.view.logistica;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.ani.ParticulaDAO;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.ani.Particula;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * <p>Clase encargada de administrar las operaciones sobre la tabla ANI para la vista de la aplicación.</p>
 * <p>Fecha de Creación: 22/01/2013</p>
 * @author Leonardo Reyes - IDSYSTEM
 */
public class VCAni {
    /** Mensaje generado al realizar una operación. */
    private String msgResultado;
    
    /**
     * Crea un objeto {@code AniDao} vacio.
     */
    public VCAni() {
        super();
    }
    
    /**
     * Retorna el mensaje generado al realizar una operación.
     * @return {@link #msgResultado}.
     */
    public String getMensajeResultado() {
        return msgResultado;
    }
    
    /**
     * <p>Construye el una cadena con estructura json con las posibles partículas a usar en un nombre.</p>
     * @return una cadena String con el html del combo de selección.
     */
    public String getParticulaFormulario(Locale locale) {
        ParticulaDAO dao = new ParticulaDAO();
        
        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
        
        List<Particula> particulas = dao.buscarParticulas();
        
        StringBuilder json = new StringBuilder("{\"particulas\":[");
        
        if (particulas != null && !particulas.isEmpty()) {
            for (Particula p: particulas) {
                if (p.getPARDescr().trim().isEmpty()) {
                    p.setPARDescr(mensajesError.getString("cmb.sinparticula"));
                }
            }
            
            Particula p;
            
            for (int i = 0; i < particulas.size()-1; i++) {
                for (int j = i+1; j < particulas.size(); j++) {
                    if (particulas.get(i).getPARDescr().compareTo(particulas.get(j).getPARDescr()) > 0) {
                        p = particulas.get(i);
                        particulas.set(i, particulas.get(j));
                        particulas.set(j, p);
                    }
                }
            }
            
            String descripcion;
            
            for (int i = 0; i < particulas.size(); i++) {
                descripcion = particulas.get(i).getPARDescr();
                
                json.append("{\"v\":\"").append(particulas.get(i).getPARId()).append("\",");
                json.append("\"t\":\"").append(descripcion.toUpperCase()).append("\"}");
                json.append(i < (particulas.size()-1) ? "," : "");
            }
        }
        
        json.append("]}");
        
        return json.toString();
    }
    
    /**
     * <p>Construye el código html con los posibles sexos para un ciudadano.</p>
     * @param nombre nombre del campo html.
     * @param seleccionado valor a mostrar como seleccionado.
     * @param habilitado indica si el combo de selección esta habilitado o no.
     * @param locale identificación de lenguaje a usar.
     * @param orden orden de ingreso en el formulario.
     * @return una cadena String con el html del combo de selección.
     */
    public String getSexoHtml(String nombre, String seleccionado, boolean habilitado, Locale locale, int orden) {
        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
        
        JpaGenericController<Sexo> dao = new JpaGenericController<Sexo>(Sexo.class, JpaGenericController.SRCW);
        
        List<Sexo> sexos = dao.findEntities();
        
        StringBuilder html = new StringBuilder();
        
        html.append("<select name='").append(nombre).append("' class='ani-normalgrisdiez' id='").append(nombre).append("'");
        html.append(orden > 0 ? " tabindex='" + orden + "'" : "");
        html.append(!habilitado ? " disabled='disabled'" : "").append(">");
        
        html.append("<option value=\"\"");
                
        if (seleccionado.isEmpty()) {
            html.append("selected=\"selected\"");
        }
         
        html.append(">").append(mensajesError.getString("cmb.contenidobase")).append("</option>");
        
        if (sexos != null) {
            for (Sexo s: sexos) {
                if (s.getEstado()) {
                    html.append("<option value=\"").append(s.getCodSexo()).append("\"");
                    
                    if (s.getCodSexo().toString().equals(seleccionado)) {
                        html.append("selected=\"selected\"");
                    }
                    
                    html.append(">").append(s.getDescripcion()).append("</option>");
                }
            }
        }
        
        html.append("</select>");
        
        return html.toString();
    }
    
    /**
     * <p>Busca el listado de sexos de la aplicación.</p>
     * @return listado de sexos de la aplicación.
     */
    public List<Sexo> getListaSexos() {
        JpaGenericController<Sexo> dao = new JpaGenericController<Sexo>(Sexo.class, JpaGenericController.SRCW);
        List<Sexo> sexos = dao.findQuery("Sexo.findAll", null);
        
        return sexos;
    }
}
