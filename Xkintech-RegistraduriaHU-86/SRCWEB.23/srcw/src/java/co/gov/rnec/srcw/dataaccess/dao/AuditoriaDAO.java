/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.AudColumna;
import co.gov.rnec.srcw.model.AudTabla;
import co.gov.rnec.srcw.model.Auditoria;
import co.gov.rnec.srcw.model.Parametro;
import co.gov.rnec.srcw.model.sgr.AuditoriaRoles;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.LOG;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import javax.persistence.TypedQuery;

/**
 * Clase DAO para el manejo sobre las auditorias.
 *
 * <p>
 * Fecha de creación: 15-11-2018.</p>
 *
 * @author María Paredes.
 */
public class AuditoriaDAO extends JpaGenericController<Auditoria> implements IAuditoriaDAO{

    @Override
    public void generarAuditoria(Auditoria edicion) throws Exception {
        create(edicion);
    }

    @Override
    public void generarAuditoriaRoles(AuditoriaRoles cambiosRoles) throws Exception {
        JpaGenericController<AuditoriaRoles> audRoles = new JpaGenericController<AuditoriaRoles>(AuditoriaRoles.class);

        audRoles.create(cambiosRoles);
    }
    /**
     * Recupera el registro de la auditoria por el ID del registro que se está modificando
     * @param idTabla Objeto 1 para consultar
     * @param idColumna  Objeto 2 para consultar
     * @param idRegistro Objeto 3 id de la tabla para consultar 
     * @return Registro de tipo {@code Auditoria}
     */
    public Auditoria consultaAuditoriaPorIdTablaIdColumnaIdModificado(AudTabla idTabla, AudColumna idColumna, Long idRegistro) {
        TypedQuery<Auditoria> q = this.getEntityManager().createQuery(""
                + "SELECT a FROM Auditoria a "
                + "WHERE idTabla = :idTabla "
                + "AND idColumna = :idColumna "
                + "AND idRegistroModificado = :idRegistroModificado", Auditoria.class);
        q.setParameter("idTabla", idTabla);
        q.setParameter("idColumna", idColumna);
        q.setParameter("idRegistroModificado", idRegistro);

        return q.getResultList().stream().findFirst().orElse(null);
    }

    /**
     * HU-39 
     * Recupera el ultimo usuario que actualiza una columna en
     * específico para un RCX.
	 * Autor - Raul Barrios - Nitolo
     *
     * @param idTabla Objeto 1 para consultar
     * @param idColumna Objeto 2 para consultar
     * @param idRegistro Objeto 3 id de la tabla para consultar
     * @return List String
     */
    public List<String> consultarUltimoUsuario(AudTabla idTabla, AudColumna idColumna, long idRegistro) {
        String consulta;
        Query query;
        EntityManager em = this.getEntityManager();

        try {

            consulta = "SELECT u.Login "
                    + " FROM AUDITORIA a, "
                    + " SGR_USUARIO u "
                    + "WHERE idTabla = :idTabla "
                    + "AND idColumna = :idColumna "
                    + "AND a.idUsuario = u.Id "
                    + "AND idRegistroModificado = :idRegistroModificado "
                    + "AND a.fechaCambio = (select max(a1.fechaCambio ) "
                    + "from AUDITORIA a1 "
                    + "WHERE a.idTabla = a1.idTabla "
                    + "and a.idColumna = a1.idColumna "
                    + "and a.idRegistroModificado = a1.idRegistroModificado ) ";

            query = em.createNativeQuery(consulta);
            query.setParameter("idTabla", idTabla);
            query.setParameter("idColumna", idColumna);
            query.setParameter("idRegistroModificado", idRegistro);

            return query.getResultList();

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            return null;
        } finally {
            em.close();
        }
    }

}
