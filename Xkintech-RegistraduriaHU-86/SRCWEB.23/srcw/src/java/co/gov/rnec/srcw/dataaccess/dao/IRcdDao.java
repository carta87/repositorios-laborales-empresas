package co.gov.rnec.srcw.dataaccess.dao;

import java.util.Date;
import java.util.List;
import java.util.Set;

import co.gov.rnec.srcw.model.GrupoSang;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.ani.Particula;

/**
 *
 * @author Mauricio Tascon
 */
public interface IRcdDao {

    /**
     * buscarPorNAFS
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaN
     * @param sexo
     * @param codOficina
     * @return 
     */
    public List<Rcd> buscarPorNAFS(String apellido1, String apellido2, String nombre1, String nombre2, Date fechaN, String sexo, String codOficina);

    /**
     * obtenerGrupoSanguineo
     * @return 
     */
    public Set<GrupoSang> obtenerGrupoSanguineo();

    /**
     * obtenerFactorRH
     * @return 
     */
    public Set<GrupoSang> obtenerFactorRH();

    /**
     * obtenerParticula
     * @return 
     */
    List<Particula> obtenerParticula();

    /**
     * validarExistenciaDeUnFallecido
     * @param nuip
     * @return 
     */
    public List<Rcd> validarExistenciaDeUnFallecido(String nuip);

    /**
     * validarRegistroExpedido
     * @param serial
     * @param fechaInscripcion
     * @param estado
     * @return 
     */
    public List<Rcd> validarRegistroExpedido(String serial, Date fechaInscripcion, String estado);

    /**
     * validarRegistroExpedidoPorEdcionSerialesRCD
     * @param serial
     * @param fechaInscripcion
     * @param codOficina
     * @return 
     */
    public List<Rcd> validarRegistroExpedidoPorEdcionSerialesRCD(String serial, Date fechaInscripcion, String codOficina);

    /**
     * Cambia el estado de los registros indicados.
     * 
     * @param listaRCD listado registos RCD.
     * @param estado estado a asignar.
     */
    public void actualizarEstadosFecha(List<Integer> listaRCD, String estado);

    /**
     * HU-39
     * buscarPorNAFSRCD_GestionEstados
     * @param numDocIdentidadFallecido
     * @param apellido1Fallecido
     * @param apellido2Fallecido
     * @param nombre1Fallecido
     * @param nombre2Fallecido
     * @param fechaDefuncion
     * @param codSexo
     * @return 
     * * Raul Barrios 20221120.
     */
    public List<Rcd> buscarPorNAFSRCD_GestionEstados(String numDocIdentidadFallecido, String apellido1Fallecido, String apellido2Fallecido, String nombre1Fallecido, String nombre2Fallecido, Date fechaDefuncion,
            String codSexo);
    /**
     * HU-39
     * Actualizar campos cuando cambia de estado
     * @param idRCD
     * @param loginUser
     * @param nuevoEstado
     * * Raul Barrios 20221120
     */
  public void cambiarEstado(int idRCD, String nuevoEstado, String loginUser);
  
    /**
     * <p>
     * Hu-78:
     * Metodo que consulta por Nombres y Apellidos y obtiene el Inscrito, Esta consulta se
     * realiza en la tabla RCD de SRCWeb.</p>
     * <p>
     * Autor: Cristhian Pinillos Torres - 17/11/2023</p>
     *
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaDefuncion 
     * @param sexo
     * 
     * @return La lista Rcd con los datos encontrados.
     */
    public List<Rcd> buscarPorNAFSrcweb(String apellido1, String apellido2, String nombre1, String nombre2,
        Date fechaDefuncion, Sexo sexo) throws Exception;
 
}
