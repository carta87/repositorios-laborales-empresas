package co.gov.rnec.srcw.dataaccess.dao;

import java.util.Date;
import java.util.List;
import java.util.Set;

import co.gov.rnec.srcw.model.GrupoSang;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.ani.Particula;

/**
 *
 * @author Mauricio Tascon
 */
public interface IRcnDao {

    /**
     * buscarTodosRcn
     *
     * @return
     */
    public List<Rcn> buscarTodosRcn();

    /**
     * buscarPorNAFS
     *
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaN
     * @param sexo
     * @param codOficina
     * @param estado
     * @return
     */
    public List<Rcn> buscarPorNAFS(String apellido1, String apellido2, String nombre1, String nombre2, Date fechaN, String sexo, String codOficina, String estado);

    /**
     * buscarImplicadoInscrito
     *
     * @param nuip
     * @param estado
     * @return
     */
    public List<Rcn> buscarImplicadoInscrito(String nuip, String estado);

    /**
     * buscarImplicadoMadre
     *
     * @param nuip
     * @param estado
     * @return
     */
    public List<Rcn> buscarImplicadoMadre(String nuip, String estado);

    /**
     * buscarImplicadoPadre
     *
     * @param nuip
     * @param estado
     * @return
     */
    public List<Rcn> buscarImplicadoPadre(String nuip, String estado);

    /**
     * buscarImplicadoTestigo1
     *
     * @param nuip
     * @param estado
     * @return
     */
    public List<Rcn> buscarImplicadoTestigo1(String nuip, String estado);

    /**
     * buscarImplicadoTestigo2
     *
     * @param nuip
     * @param estado
     * @return
     */
    public List<Rcn> buscarImplicadoTestigo2(String nuip, String estado);

    /**
     * buscarImplicadoDeclarante
     *
     * @param nuip
     * @param estado
     * @return
     */
    public List<Rcn> buscarImplicadoDeclarante(String nuip, String estado);

    /**
     * buscarPorId
     *
     * @param Id
     * @return
     */
    public Rcn buscarPorId(Integer Id);

    /**
     * insertar
     *
     * @param rcn
     * @return
     */
    public boolean insertar(Rcn rcn);

    /**
     * update
     * @param rcn
     * @return 
     */
    public boolean update(Rcn rcn);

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
    public List<Particula> obtenerParticula();

    /**
     * validarExistenciaDeUnInscrito
     * @param nuip
     * @return 
     */
    public List<Rcn> validarExistenciaDeUnInscrito(String nuip);

    /**
     * validarExistenciaDeUnInscritoPorMadre
     * @param nuip
     * @return 
     */
    public List<Rcn> validarExistenciaDeUnInscritoPorMadre(String nuip);

    /**
     * validarExistenciaDeUnInscritoPorPadre
     * @param nuip
     * @return 
     */
    public List<Rcn> validarExistenciaDeUnInscritoPorPadre(String nuip);

    /**
     * validarRegistroExpedido
     * @param serial
     * @param fechaInscripcion
     * @param estado
     * @return 
     */
    public List<Rcn> validarRegistroExpedido(String serial, Date fechaInscripcion, String estado);

    /**
     * validarRegistroExpedidoPorEdcionSeriales
     * @param serial
     * @param fechaInscripcion
     * @param codOficina
     * @return 
     */
    public List<Rcn> validarRegistroExpedidoPorEdcionSeriales(String serial, Date fechaInscripcion, String codOficina);

    /**
     * buscarPorNumeroDocumento
     * @param Numero
     * @return 
     */
    public Rcn buscarPorNumeroDocumento(String Numero);

    /**
     * Cambia el estado de los registros indicados.
     * 
     * @param listaRCN listado registos RCN.
     * @param estado estado a asignar.
     */
    public void actualizarEstadosFecha(List<Integer> listaRCN, String estado);

    /**
     * HU-39
     * buscarPorNAFSRCN_GestionEstados
     * @param numeroDocIdentidadInscrito
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaN
     * @param codSexo
     * @return List
     * * Raul Barrios 20221120.
     */
     public List<Rcn> buscarPorNAFSRCN_GestionEstados(String numeroDocIdentidadInscrito, String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaN, String codSexo );

	/**
     * HU-39
     * @param idRCN
     * @param nuevoEstado
     * @param loginUser
	 */
     public void cambiarEstado(int idRCN, String nuevoEstado, String loginUser);
     
    /**
     * <p>
     * Hu-78:
     * Metodo que consulta por Nombres y Apellidos y obtiene el Inscrito, Esta consulta se
     * realiza en la tabla RCN de SRCWeb.</p>
     * <p>
     * Autor: Cristhian Pinillos Torres - 17/11/2023</p>
     * 
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaNacimiento 
     * @param sexo
     * 
     * @return La lista Rcn con los datos encontrados.
     */
    public List<Rcn> buscarPorNAFSSrcweb(String apellido1, String apellido2, String nombre1, 
            String nombre2, Date fechaNacimiento, Sexo sexo) throws Exception;

}
