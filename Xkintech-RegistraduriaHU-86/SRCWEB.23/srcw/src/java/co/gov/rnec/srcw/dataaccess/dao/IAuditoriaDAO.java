package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.Auditoria;
import co.gov.rnec.srcw.model.sgr.AuditoriaRoles;

/**
 * Interfaz para la declaración de métodos de manejo de auditorias.
 * <p>
 * Fecha de creación: 15-11-2018.</p>
 *
 * @author María Paredes
 */
public interface IAuditoriaDAO {

    /**
     * Método que inserta el registro de los cambios efectuados en la tabla AUDITORIA.
     * @param edicion Registro de auditoria a insertar.
     * @throws Exception
     */
    public void generarAuditoria(Auditoria edicion) throws Exception;

        /**
     * Método que inserta el registro de los cambios efectuados en la tabla AUDITORIA_ROLES.
     * @param cambiosRoles Registro de auditoria a insertar.
     * @throws Exception 
     */
    public void generarAuditoriaRoles(AuditoriaRoles cambiosRoles) throws Exception;
}
