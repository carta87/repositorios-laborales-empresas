/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.modelos;

import java.math.BigInteger;
import java.util.List;

/**
 * Resultado de consumo de web service de consulta de estado.
 *
 * @author ljreyes
 */
public class WSResultadoConsultaEstadoProceso {
    /** Número Único de Transacción IDEMIA al que se le consultó el estado. */
    private Long NUT;
    /** Estado de la solicitud consultada. */
    private String estadoIRG;
    /** Resultado de la solicitud consultada. */
    private String resultadoIRG;
    /** Código de error en caso que el estado del trámite corresponda a un error o a un rechazo. */
    private BigInteger codigoErrorIRG;
    /** Descripción del código de error. */
    private String descripcionErrorIRG;
    /** Listado de anomalías (código, descripción) en caso que el trámite presente Anomalías. */
    private List<WSAnomalia> IRGAnomalias;

    /**
     * Retorna el número unico de transacción IDEMIA consultado.
     * @return {@link #nuip}.
     */
    public Long getNUT() {
        return NUT;
    }

    /**
     * Establece el valor del número unico de transacción IDEMIA consultado.
     * @param NUT
     *        Nmero unico de transacción IDEMIA.
     */
    public void setNUT(Long NUT) {
        this.NUT = NUT;
    }

    /**
     * Retorna el estado de la solicitud consultada
     * @return {@link #estadoIRG}.
     */
    public String getEstadoIRG() {
        return estadoIRG;
    }

    /**
     * Establece el valor del estado de la solicitud consultada.
     * @param estadoIRG
     *        estado de la solicitud consultada.
     */
    public void setEstadoIRG(String estadoIRG) {
        this.estadoIRG = estadoIRG;
    }
    
    /**
     * Retorna el resultado de la solicitud consultada
     * @return {@link #resultadoIRG}.
     */
    public String getResultadoIRG() {
        return resultadoIRG;
    }
    
    /**
     * Establece el valor del resultado de la solicitud consultada.
     * @param resultadoIRG
     *        resultado de la resultado consultada.
     */
    public void setResultadoIRG(String resultadoIRG) {
        this.resultadoIRG = resultadoIRG;
    }

    /**
     * Retorna el código de error en caso que el estado del trámite corresponda 
     * a un error o a un rechazo.
     * @return {@link #codigoErrorIRG}.
     */
    public BigInteger getCodigoErrorIRG() {
        return codigoErrorIRG;
    }

    /**
     * Establece el valor del código de error en caso que el estado del trámite 
     * corresponda a un error o a un rechazo.
     * @param codigoErrorIRG
     *        código de error en caso que el estado del trámite corresponda a un 
     *        error o a un rechazo.
     */
    public void setCodigoErrorIRG(BigInteger codigoErrorIRG) {
        this.codigoErrorIRG = codigoErrorIRG;
    }

    /**
     * Retorna la descripción del código de error.
     * @return {@link #descripcionErrorIRG}.
     */
    public String getDescripcionErrorIRG() {
        return descripcionErrorIRG;
    }

    /**
     * Establece el valor de la descripción del código de error.
     * @param descripcionErrorIRG
     *        descripción del código de error.
     */
    public void setDescripcionErrorIRG(String descripcionErrorIRG) {
        this.descripcionErrorIRG = descripcionErrorIRG;
    }

    /**
     * Retorna el listado de anomalías en caso que el trámite 
     * presente Anomalías.
     * @return {@link #IRGAnomalias}.
     */
    public List<WSAnomalia> getIRGAnomalias() {
        return IRGAnomalias;
    }

    /**
     * Establece el valor del listado de anomalías en caso 
     * que el trámite presente Anomalías.
     * @param IRGAnomalias
     *        listado de anomalías presentes en el trámite.
     */
    public void setIRGAnomalias(List<WSAnomalia> IRGAnomalias) {
        this.IRGAnomalias = IRGAnomalias;
    }
}
