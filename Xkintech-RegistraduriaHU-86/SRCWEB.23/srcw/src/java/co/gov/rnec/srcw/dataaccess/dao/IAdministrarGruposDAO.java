/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.sgr.SgrGrupo;
import co.gov.rnec.srcw.model.sgr.SgrRolesSistema;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import java.util.List;

/**
 * Interfaz para la declaración de métodos de consulta, 
 * edición, inserción y modificación de grupos.
 * <p>Fecha de creación: 04-10-2018.</p>
 * @author María Paredes
 */
public interface IAdministrarGruposDAO {
    
    
    /**
     * Busca todos los registros de grupos activos en la tabla SGR_GRUPO
     * @return La lista de los registros encontrados
     */
    public List<SgrGrupo> buscarGruposActivos();
    
    
    /**
     * Consulta un registro en la tabla SGR_GRUPO
     * @param idGrupo El id del grupo a consultar
     * @return El registro que se encontró
     */
    public SgrGrupo buscarGrupoCompleto(long idGrupo);
    
    /**
     * Consulta los registros en la tabla SGR_GRUPO
     * @return Lista registros encontrados.
     */
    public List<SgrGrupo> buscarGruposActivosCompletos();
    
    
    /**
     * Consulta todos los roles existentes en la tabla SGR_ROLES_SISTEMA
     * @return Lista de los registros encontrados
     */
    public List<SgrRolesSistema> buscarRoles();
    
    /**
     * Actualiza un registro en la tabla SGR_GRUPO
     * @param grupoEditado El registro a actualizar
     * @return El éxito de la operación realizada
     * @throws Exception 
     */
    public boolean editarGrupo(SgrGrupo grupoEditado) throws Exception;
    
    
    /**
     * Inserta un registro en la tabla SGR_GRUPO
     * @param grupoAGuardar El registro a insertar
     * @throws Exception 
     */
    public void guardarNuevoGrupo(SgrGrupo grupoAGuardar) throws Exception;
    
    
    /**
     * Consulta los registros de la tabla SGR_USUARIO
     * @param loginUser El login del usuario a consultar
     * @return El registro que se encontro con el criterio
     */
    public SgrUsuario buscarUsuario(String loginUser);
    
    
    /**
     * Actualiza un registro de la tabla SGR_GRUPO
     * @param grupoAEliminar El registro a actualizar
     * @return El éxito de la operación realizada
     */
    public boolean eliminarGrupo(SgrGrupo grupoAEliminar) throws Exception;
}
