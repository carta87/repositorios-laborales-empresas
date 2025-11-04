/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.config;

import co.gov.rnec.srcw.dataaccess.dao.AuditoriaDAO;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.AudColumna;
import co.gov.rnec.srcw.model.AudTabla;
import co.gov.rnec.srcw.model.Auditoria;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import java.util.Date;
import javax.persistence.EntityManager;

/**
 * Clase control generica para el registro de auditoria.
 * 
 * @author Leonardo Reyes
 */
public class AuditoriaCtrl {
    /**
     * Generar un nuevo registro en la tabla {@code SIRCANI.AUDITORIA}
     * 
     * @param usuario
     *        objeto {code SgrUsuario} con la información del usuario que realizó un cambio.
     * 
     * @param valorAnterior
     *        valor anterior al cambio.
     * 
     * @param valorNuevo
     *        valor nuevo.
     * 
     * @param idTabla
     *        identificador de la tabla donde se registra la modificación.
     * 
     * @param idColumna
     *        identificador del registro en la columna donde se modifica el valor.
     * 
     * @param idRegistroModificado
     *        identificador del registro modificado en la tabla dada por 
     *        parámetro {@code idTabla}
     */
    public void crearAuditoria(SgrUsuario usuario, String valorAnterior, String valorNuevo, Long idTabla, Long idColumna, Long idRegistroModificado) throws Exception {
        AuditoriaDAO auditoriaDao = new AuditoriaDAO();
        JpaGenericController<AudTabla> audTablaDao = new JpaGenericController<>(AudTabla.class);
        JpaGenericController<AudColumna> audColumnaDao = new JpaGenericController<>(AudColumna.class);
        
        AudTabla audTabla;
        AudColumna audColumna;
        
        Auditoria a;
        
        EntityManager em = null;
        
        try {
            em = auditoriaDao.getEntityManager();
            
            audTabla = audTablaDao.find(em, idTabla);
            audColumna = audColumnaDao.find(em, idColumna);
            
            a = new Auditoria();
            a.setFechaCambio(new Date());
            a.setIdUsuario(usuario);
            a.setIdTabla(audTabla);
            a.setIdColumna(audColumna);
            a.setValorAnterior(valorAnterior);
            a.setValorNuevo(valorNuevo);
            a.setIdRegistroModificado(idRegistroModificado);
            
            auditoriaDao.create(em, a);
        } finally {
            a = null;
            audColumna = null;
            audTabla = null;
            
            audColumnaDao = null;
            audTablaDao = null;
            auditoriaDao = null;
            
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
}
