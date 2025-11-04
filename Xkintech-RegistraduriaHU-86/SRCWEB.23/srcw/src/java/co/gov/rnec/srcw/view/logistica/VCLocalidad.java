/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.view.logistica;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Pais;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * <p>
 * Clase encargada de administrar las consultas de país, departamento, municipio y corregimientos.
 * <br>
 * Fecha de Creación: 14/01/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
public class VCLocalidad {
    /**
     * Retorna el listado de países activos como un combo de selección html.
     * @param nombreFrm nombre del combo de selección en el formulario.
     * @param orden orden del combo de selección en el formulario.
     * @param seleccionado que registro se colocara como seleccionado por defecto.
     * @return objeto <code>String</code> con el listado.
     */
    public String getPaisHtml(String nombreFrm, int orden, int seleccionado) {
        StringBuilder html = new StringBuilder();
        
        //LocalidadJpaController dao = new LocalidadJpaController();
        //List<Pais> paises = dao.buscarPaises();
        
        JpaGenericController<Pais> dao = new JpaGenericController<Pais>(Pais.class);
        List<Pais> paises = dao.findQuery("Pais.findAll", null);
        
        html.append("<select name=\"pais").append(nombreFrm).append("\" class=\"ani-normalgrisdiez\" id=\"pais").append(nombreFrm).append("\" ");
        
        if (orden > 0) {
            html.append("tabindex=\"").append(orden).append("\" ");
        }
        
        html.append(">");
        
        html.append("<option value=\"\">Seleccione...</option>");
        
        if (paises != null) {
            for (Pais p: paises) {
                html.append("<option value=\"").append(p.getCodPais()).append("\"");
                
                if (p.getCodPais() == seleccionado) {
                    html.append("selected=\"selected\"");
                }
                
                html.append(">").append(p.getDescripcion()).append(" - ");
                html.append(p.getCodPais()).append("</option>");
            }
        }
        
        html.append("</select>");
        
        return html.toString();
    }
    
    /**
     * Retorna el listado de departamentos activos como un combo de selección html.
     * @param nombreFrm nombre del combo de selección en el formulario.
     * @param orden orden del combo de selección en el formulario.
     * @param codPais código de un país para filtrar los departamentos por país.
     * @param seleccionado que registro se colocara como seleccionado por defecto.
     * @return objeto <code>String</code> con el listado.
     */
    public String getDepartamentoHtml(String nombreFrm, int orden, int codPais, int seleccionado) {
        StringBuilder html = new StringBuilder();
        
        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais> (Pais.class, JpaGenericController.SRCW);
        Pais pais = daoPais.find(codPais);
        
        //LocalidadJpaController dao = new LocalidadJpaController();
        //List<Depto> dptos;
        
        JpaGenericController<Depto> dao = new JpaGenericController<Depto>(Depto.class);
        List<Depto> dptos = dao.findQuery("Pais.findAll", null);
        
        if (pais != null) {
            if (pais.getTieneDpto()) {
                dptos = dao.findQuery("Depto.findByColombia", null);
            } else {
                dptos = dao.findQuery("Depto.findByExterior", null);
            }
        } else {
            dptos = new ArrayList<Depto>();
        }
        
        html.append("<select name=\"departamento").append(nombreFrm).append("\" class=\"ani-normalgrisdiez\" id=\"departamento").append(nombreFrm).append("\" ");
        
        if (orden > 0) {
            html.append("tabindex=\"").append(orden).append("\" ");
        }
        
        html.append(">");
        
        if ((dptos != null && dptos.size() > 0) || pais == null) {
            html.append("<option value=\"\">Seleccione...</option>");
        }
        
        if (dptos != null) {
            for (Depto d: dptos) {
                html.append("<option value=\"").append(d.getCodDepto()).append("\" ");
                
                if (d.getCodDepto() == seleccionado) {
                    html.append("selected=\"selected\" ");
                }
                
                html.append(">");
                
                html.append(d.getDescripcion()).append(" - ").append(d.getCodDepto()).append("</option>");
            }
        }
        
        html.append("</select>");
        
        return html.toString();
    }
    
    /**
     * Retorna el listado de municipios activos como un combo de selección html.
     * @param sName nombre del combo de selección en el formulario.
     * @param orden orden del combo de selección en el formulario.
     * @param codPais código de un país para filtrar los municipios por país.
     * @param codDepto código de un país para filtrar los municipios por departamento.
     * @param seleccionado que registro se colocara como seleccionado por defecto.
     * @return objeto <code>String</code> con el listado de municipios en un combo de selección.
     */
    public String getMunicipioHtml(String sName, int orden, 
            int codPais, short codDepto, int seleccionado) {
        StringBuilder select = new StringBuilder();
        List<Mpio> municipios;
        
        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais> (Pais.class);
        Pais pais = daoPais.find(codPais);
        
        JpaGenericController<Depto> daoDepto = new JpaGenericController<Depto> (Depto.class);
        Depto depto = daoDepto.find(codDepto);
        
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio> (Mpio.class);
        municipios = daoMpio.findQuery("Mpio.findByPaisDepto", 
                new String[]{"pais", "depto"},
                pais, depto);
        
        try {
            select.append("<select name=\"municipio").append(sName).append("\" id=\"municipio");
            select.append(sName).append("\" class=\"ani-normalgrisdiez\" tabindex=\"").append(orden).append("\"  ");
            
            select.append("> ");
            select.append("<option value=\"\" class=\"ani-normalgrisdiez\">Seleccione...</option>");
            
            for (Mpio m: municipios) {
                select.append("<option value=\"").append(m.getCodMpio()).append("\" ");
                
                if (m.getCodMpio() == seleccionado) {
                    select.append("selected=\"selected\" ");
                }
                
                select.append(">");
                
                select.append(m.getDescripcion()).append(" - ").append(m.getCodMpio()).append("</option>");
            }
            
            select.append("</select>");
        } catch (Exception e) {
            Logger.getLogger(VCLocalidad.class.getName()).log(Level.SEVERE, "getMunicipioHtml - Error al consultar los municipios", e);
        }
        
        return select.toString();
    }
    
    /**
     * Retorna el listado de corregimientos de un municipio activos como un combo de selección html.
     * @param nombreFrm nombre del combo de selección en el formulario.
     * @param orden orden del combo de selección en el formulario.
     * @param dpto código de un departamento correspondiente al país.
     * @param mun código de un municipio.
     * @param seleccionado que registro se colocara como seleccionado por defecto.
     * @return objeto <code>String</code> con el listado.
     */
    public String getCorregimientosHtml(String nombreFrm, int orden, short dpto, int mun, int seleccionado) {
        StringBuilder html = new StringBuilder();
        
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
        Mpio mpio = daoMpio.find(mun);
        
        JpaGenericController<Correg> dao = new JpaGenericController<Correg>(Correg.class);
        
        List<Correg> corregimientos = dao.findQuery("Correg.findByIdDeptoMpio",
                new String[]{"depto", "mpio"},
                dpto, mpio != null ? mpio.getMpio() : mun);
        
        html.append("<select name=\"corregimiento").append(nombreFrm).append("\" class=\"ani-normalgrisdiez\" id=\"corregimiento").append(nombreFrm).append("\" ");
        
        if (orden > 0) {
            html.append("tabindex=\"").append(orden).append("\" ");
        }
        
        html.append(">");
        
        html.append("<option value=\"\">Seleccione...</option>");
        
        if (corregimientos != null) {
            for (Correg c: corregimientos) {
                html.append("<option value=\"").append(c.getIdCorreg()).append("\" ");
                
                if (c.getIdCorreg() == seleccionado) {
                    html.append("selected=\"selected\" ");
                }
                
                html.append(">");
                html.append(c.getDescripcion()).append(" - ").append(c.getCodCorreg()).append("</option>");
            }
        }
        
        html.append("</select>");
        
        return html.toString();
    }
}
