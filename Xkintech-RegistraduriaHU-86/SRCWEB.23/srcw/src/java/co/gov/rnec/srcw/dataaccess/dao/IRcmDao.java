/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.Rcm;

import java.util.Date;
import java.util.List;

/**
 * Interfaz del Dao de Rcm
 *
 * @author Sergio
 */
public interface IRcmDao {

    public List<Rcm> traerRcmsParaTomoYFolio(String apellidoEl1, String apellidoEl2, String nombreEl1, String nombreEl2,
            String apellidoLa1, String apellidoLa2, String nombreLa1, String nombreLa2, String codOficinaRCM, List<String> estadosList);

    public List<Rcm> traerRcmsParaSerial(String serial, String fechaInscripcion,
            String claseDocContrayente, String numDocContrayente, String claseDocLaContrayente, String numDocLaContrayente);

    public List<Rcm> traerRcmsParaEdicionSeriales(String serial, String fechaInscripcion,
            String claseDocContrayente, String numDocContrayente, String claseDocLaContrayente, String numDocLaContrayente, Integer idRcm);

    public List<Rcm> traerRcmsParaSerialContrayente(String serial, String fechaInscripcion,
            String claseDocContrayente, String numDocContrayente);

    public List<Rcm> traerRcmsParaSerialContrayenteEdicionSeriales(String serial, String fechaInscripcion,
            String claseDocContrayente, String numDocContrayente, Integer idRcm);

    public List<Rcm> traerRcmsParaSerialaContrayente(String serial, String fechaInscripcion,
            String claseDocLaContrayente, String numDocLaContrayente);

    public List<Rcm> traerRcmsParaSerialaContrayenteEdicionSeriales(String serial, String fechaInscripcion,
            String claseDocLaContrayente, String numDocLaContrayente, Integer idRcm);

    public List<Rcm> validarRegistroExpedidoPorEdcionSerialesRCM(String serial, Date fechaInscripcion, String codOficina);

    public List<Rcm> buscarPorNAFSContrayente(String apellido1, String apellido2, String nombre1, String nombre2, Date fechaC, String codOficina);

    public List<Rcm> buscarPorNAFSDeLaContrayente(String apellido1, String apellido2, String nombre1, String nombre2, Date fechaC, String codOficina);

    public List<Rcm> validarExistenciaDeUnInscritoPorRcmContrayente(String numeroContrayente);

    public List<Rcm> validarExistenciaDeUnInscritoPorRcmDeLaContrayente(String numeroDeLaContrayente);

    /**
     * Trae los resultados de la consulta por tipo y número de documento y por
     * estados para El Contrayente
     *
     * @param parameterValues Un <code>Object[]</code> con los valores así:
     * <p>
     * <code>parameterValues[0]</code></p>Código de clase de documento
     * <p>
     * <code>parameterValues[1]</code></p>Número de documento
     * <p>
     * <code>parameterValues[2]</code></p>El código de estado
     * @return
     */
    public List<Rcm> traerRcmsPorTipoYNumeroDocumentoElContrayenteEstadoAutorizado(Object[] parameterValues);

    /**
     * Trae los resultados de la consulta por tipo y número de documento y por
     * estados para La Contrayente
     *
     * @param parameterValues Un <code>Object[]</code> con los valores así:
     * <p>
     * <code>parameterValues[0]</code></p>Código de clase de documento
     * <p>
     * <code>parameterValues[1]</code></p>Número de documento
     * <p>
     * <code>parameterValues[2]</code></p>El código de estado
     * @return
     */
    public List<Rcm> traerRcmsPorTipoYNumeroDocumentoLaContrayenteEstadoAutorizado(Object[] parameterValues);

    /**
     * Persiste el Rcm en base de datos
     *
     * @param rcm Rcm que se desea persistir
     * @return El <code>Rcm</code> persistido
     * @throws java.lang.Exception Cuando se genera algún error en la
     * persistencia
     */
    public Rcm guardarRcm(Rcm rcm) throws Exception;

    /**
     * Trae los resultados de la consulta por serial y fecha inscripcion
     *
     * @param parameterValues Un <code>Object[]</code> con los valores así:
     * <p>
     * <code>parameterValues[0]</code></p>Serial
     * <p>
     * <code>parameterValues[1]</code></p>Fecha inscripcion
     * @return
     */
    public List<Rcm> traerPorSerialYFechaInscripcionReemplazo(Object[] parameterValues);

    /**
     * Actulaiza estadoProceso en RCm
     *
     * @param rcm
     * @return El Rcm editado
     */
    public Rcm actualizarRCM(Rcm rcm);

    /**
     * Consult apor id la tabla RCM
     *
     * @param id
     * @return
     */
    public Rcm consultaPorIdRCM(Integer id);
    
	    /**
     * Cambia el estado de los registros indicados.
     * 
     * @param listaRCM listado registos RCM.
     * @param estado estado a asignar.
     */
    public void actualizarEstadosFecha(List<Integer> listaRCM, String estado);
	
    /**
     * HU-39
     * buscarPorNAFSRCM_GestionEstados
     * @param numDocContrayente
     * @param primerApellidoContrayente
     * @param segundoApellidoContrayente
     * @param primerNombreContrayente
     * @param segundoNombreContrayente
     * @param fechaCelebracion
     * @return List 
     * Raul Barrios 20221120.
     */
 public List<Rcm> buscarPorNAFSRCM_GestionEstados(String numDocContrayente, String primerApellidoContrayente, String segundoApellidoContrayente,
            String primerNombreContrayente, String segundoNombreContrayente, Date fechaCelebracion );
 
    /**
     * HU-39
     * CambiarEstado de geristro.
     * @param idRCM
     * @param nuevoEstado
     * @param loginUsuarioActual
     * * Raul Barrios 20221120
     */
 public void cambiarEstado(int idRCM, String nuevoEstado, String loginUsuarioActual);

}
