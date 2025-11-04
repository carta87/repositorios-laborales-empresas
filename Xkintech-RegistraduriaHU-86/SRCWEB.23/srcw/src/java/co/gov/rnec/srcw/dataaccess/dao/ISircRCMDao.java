/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.datamodel.FechaInvalidaDataModel;
import co.gov.rnec.srcw.model.SircRCM;
import java.util.Date;
import java.util.List;

/**
 *
 * @author Sergio
 */
public interface ISircRCMDao {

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
     * <code>parameterValues[2]</code></p>Arreglo con los estados
     * @return
     */
    public List<SircRCM> traerSircRCMPorTipoYNumeroDocumentoElContrayenteYEstado(Object[] parameterValues);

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
     * <code>parameterValues[2]</code></p>Arreglo con los estados
     * @return
     */
//    public List<SircRCM> traerSircRCMPorTipoYNumeroDocumentoLaContrayenteYEstado(Object[] parameterValues);

    /**
     * Trae los resultados de la consulta por serial, tipo y numero de documento
     * para Los contrayentes
     *
     * @param serial
     * @param fechaInscripcion
     * @param claseDocContrayente
     * @param numDocContrayente
     * @param claseDocLaContrayente
     * @param numDocLaContrayente
     * @return
     */
    public List<SircRCM> traerSircRcmsParaSerial(String serial, String fechaInscripcion,
            String claseDocContrayente, String numDocContrayente, String claseDocLaContrayente, String numDocLaContrayente);

    /**
     * Trae los resultados de la consulta por serial, tipo y numero de documento
     * para Los contrayentes
     *
     * @param parameterValues Un <code>Object[]</code> con los valores así:
     * <p>
     * <code>parameterValues[0]</code></p>Código que muestra el serial
     * <p>
     * <code>parameterValues[1]</code></p>Fecha inscripcion
     * @return
     */
    public List<SircRCM> traerSircRcmsParaSerialReemplazo(Object[] parameterValues);

    /**
     * Trae los resultados de la consulta por serial, tipo y numero de documento
     * para Los contrayentes
     *
     * @param nombreEl1
     * @param nombreEl2
     * @param apellidoEl1
     * @param apellidoEl2
     * @param nombreLa1
     * @param nombreLa2
     * @param apellidoLa1
     * @param apellidoLa2
     * @param codOficinaRCM
     * @param estadosList
     * @return
     */
    public List<SircRCM> traerSircRcmsParaTomoYFolioReemplazo(String nombreEl1, String nombreEl2, String apellidoEl1, String apellidoEl2,
            String nombreLa1, String nombreLa2, String apellidoLa1, String apellidoLa2, String codOficinaRCM, List<String> estadosList);
}
