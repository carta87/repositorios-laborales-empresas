package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.model.sgr.SgrCatalogo;
import co.gov.rnec.srcw.model.sgr.SgrGrupo;
import co.gov.rnec.srcw.model.sgr.SgrRolesSistema;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.persistence.Query;

/**
 * Clase DAO para el manejo sobre la tabla SGR_GRUPO.
 *
 * <p> Fecha de creación: 04-10-2018.</p>
 * 
 * @author María Paredes
 */
public class AdministrarGruposDAO extends JpaGenericController<SgrGrupo> implements IAdministrarGruposDAO {
    SgrCatalogoDao catalogoDao = new SgrCatalogoDao();
    
    public AdministrarGruposDAO() {
        super(SgrGrupo.class);
    }

    @Override
    public List<SgrGrupo> buscarGruposActivos() {
        List<SgrGrupo> gruposActivos = new ArrayList<>();

        Query buscarGrupos = getEntityManager().createQuery("SELECT s FROM SgrGrupo s WHERE s.idEstado = :idEstado ORDER BY s.nombre");

        buscarGrupos.setParameter("idEstado", catalogoDao.buscarPorCodigo(PropertyGetter.getConfigProperty("SGR_CATALOGO_ESTADO_GRUPO_ACTIVO")));
        
        gruposActivos = buscarGrupos.getResultList();

        return gruposActivos;
    }

    @Override
    public SgrGrupo buscarGrupoCompleto(long idGrupo) {
        Query buscarRolesAsignados = getEntityManager().createQuery(
                "SELECT g FROM SgrGrupo g "
                + "LEFT JOIN FETCH g.idHorario "
                + "LEFT JOIN FETCH g.sgrRolesSistemaList "
                + "LEFT JOIN FETCH g.sgrUsuarioList WHERE g.id = :idGrupo ORDER BY g.nombre");

        buscarRolesAsignados.setParameter("idGrupo", idGrupo);

        SgrGrupo grupo = (SgrGrupo) buscarRolesAsignados.getResultList().get(0);

        return grupo;
    }
    
    @Override
    public List<SgrGrupo> buscarGruposActivosCompletos() {
        Query buscarRolesAsignados = getEntityManager().createQuery(
                "SELECT g FROM SgrGrupo g "
                        + "LEFT JOIN FETCH g.idHorario h "
                        + "LEFT JOIN FETCH g.sgrRolesSistemaList rs "
                        + "LEFT JOIN FETCH g.sgrUsuarioList ul "
                        + "WHERE g.idEstado = :idEstado ORDER BY g.nombre ASC"
        );
        
        buscarRolesAsignados.setParameter("idEstado", catalogoDao.buscarPorCodigo(PropertyGetter.getConfigProperty("SGR_CATALOGO_ESTADO_GRUPO_ACTIVO")));
        
        
        return buscarRolesAsignados.getResultList();

    }

    /**
     * Método que consulta todos los roles activos en la base de datos.
     *
     * @return Lista de los roles encontrados.
     */
    public List<SgrRolesSistema> buscarRoles() {
        List<SgrRolesSistema> roles = new ArrayList<>();

        Query buscarRoles = getEntityManager().createQuery(
                "SELECT rs FROM SgrRolesSistema rs  WHERE rs.idEstado = :idEstado ORDER BY rs.nombre");

        buscarRoles.setParameter("idEstado", catalogoDao.buscarPorCodigo(PropertyGetter.getConfigProperty("SGR_CATALOGO_ESTADO_ROL_ACTIVO")));
        roles = buscarRoles.getResultList();

        return roles;
    }

    /**
     * Método que ejecuta la modificación del registro del grupo que se editó.
     *
     * @param grupoEditado
     * @return Si el cambio fue realizado de manera exitosa.
     * @throws Exception
     */
    @Override
    public boolean editarGrupo(SgrGrupo grupoEditado) throws Exception {
        grupoEditado.setFechaModificacion(new Date());

        if (edit(grupoEditado, grupoEditado.getId())) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * Método encargado de crear un grupo nuevo
     *
     * @param grupoAGuardar
     * @throws Exception
     */
    @Override
    public void guardarNuevoGrupo(SgrGrupo grupoAGuardar) throws Exception {

        grupoAGuardar.setFechaCreacion(new Date());
        grupoAGuardar.setFechaModificacion(null);
        create(grupoAGuardar);
        grupoAGuardar.setCodigo("00" + grupoAGuardar.getId());
        edit(grupoAGuardar);
    }

    /**
     * Método encargado de buscar todos los datos de un usuario según su Login.
     *
     * @param loginUser
     * @return Objeto del usuario encontrado.
     */
    public SgrUsuario buscarUsuario(String loginUser) {

        Query buscarUsuario = getEntityManager().createQuery(
                "SELECT u FROM SgrUsuario u WHERE u.login = :loginUser");

        buscarUsuario.setParameter("loginUser", loginUser);

        SgrUsuario user = (SgrUsuario) buscarUsuario.getResultList().get(0);

        return user;
    }

    /**
     * Método encargado de modificar el estado de un grupo a "Inactivo" para la
     * funcionalidad de "Eliminar grupo"
     *
     * @param grupoAEliminar
     * @return verdadero si se eliminó correctamente, falso en caso contrario
     * @throws Exception
     */
    @Override
    public boolean eliminarGrupo(SgrGrupo grupoAEliminar) throws Exception {
        grupoAEliminar.setFechaModificacion(new Date());

        if (edit(grupoAEliminar, grupoAEliminar.getId())) {
            return true;
        } else {
            return false;
        }
    }
}
