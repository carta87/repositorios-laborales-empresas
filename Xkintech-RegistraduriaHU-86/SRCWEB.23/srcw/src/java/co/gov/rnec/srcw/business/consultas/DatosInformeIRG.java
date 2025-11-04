/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.consultas;

/**
 * <p>
 * Clase que almacena la información de los datos del informe IRG
 *
 * <p>
 * Fecha Creación: 27/06/2014.</p>
 *
 * @author Leonardo Herrera Rojas
 */
public class DatosInformeIRG {

    /**
     * Tipo de oficina
     */
    private String tipoOficina;

    /**
     * Total de oficinas
     */
    private Integer totalOficinas;

    /**
     * Total reemplazo RCD
     */
    private Integer totalRempRCD;

    /**
     * Total remplazo RCD
     */
    private Integer totalInscRCD;

    /**
     * Total inscripción RCN
     */
    private Integer totalInscRCN;

    /**
     * Total reemplazo RCN
     */
    private Integer totalRempRCN;

    /**
     * Total inscripción RCM
     */
    private Integer totalInscRCM;

    /**
     * Total remplazo RCM
     */
    private Integer totalRempRCM;

    /**
     * Getter de descripción de tipo de oficina
     *
     * @return tipoOficina Tipo de oficina
     */
    public String getTipoOficina() {
        return tipoOficina;
    }

    /**
     * Constructor de la clase
     */
    public DatosInformeIRG() {
    }

    /**
     * Setter de descripción de tipo de oficina
     *
     * @param tipoOficina Tipo de oficina
     */
    public void setTipoOficina(String tipoOficina) {
        this.tipoOficina = tipoOficina;
    }

    /**
     * Getter de total de oficinas con datos
     *
     * @return totalOficinas Total de oficinas
     */
    public Integer getTotalOficinas() {
        return totalOficinas;
    }

    /**
     * Setter de total de oficinas con datos
     *
     * @param totalOficinas Total de oficinas
     */
    public void setTotalOficinas(Integer totalOficinas) {
        this.totalOficinas = totalOficinas;
    }

    /**
     * Getter de total de registros en estado remplazo en RCD
     *
     * @return totalRempRCD Total remplazo RCD
     */
    public Integer getTotalRempRCD() {
        return totalRempRCD;
    }

    /**
     * Setter de total de registros en estado remplazo en RCD
     *
     * @param totalRempRCD Total remplazo RCD
     */
    public void setTotalRempRCD(Integer totalRempRCD) {
        this.totalRempRCD = totalRempRCD;
    }

    /**
     * Getter de total de registros en estado inscripción en RCD
     *
     * @return totalInscRCD Total inscripción RCD
     */
    public Integer getTotalInscRCD() {
        return totalInscRCD;
    }

    /**
     * Setter de total de registros en estado inscripción en RCD
     *
     * @param totalInscRCD Total inscripción RCD
     */
    public void setTotalInscRCD(Integer totalInscRCD) {
        this.totalInscRCD = totalInscRCD;
    }

    /**
     * Getter de total de registros en estado inscripción en RCN
     *
     * @return totalInscRCN Total inscripción RCN
     */
    public Integer getTotalInscRCN() {
        return totalInscRCN;
    }

    /**
     * Setter de total de registros en estado inscripción en RCN
     *
     * @param totalInscRCN Total inscripción RCN
     */
    public void setTotalInscRCN(Integer totalInscRCN) {
        this.totalInscRCN = totalInscRCN;
    }

    /**
     * Getter de total de registros en estado remplazo en RCN
     *
     * @return totalRempRCN Total remplazo RCN
     */
    public Integer getTotalRempRCN() {
        return totalRempRCN;
    }

    /**
     * Setter de total de registros en estado remplazo en RCN
     *
     * @param totalRempRCN Total remplazo RCN
     */
    public void setTotalRempRCN(Integer totalRempRCN) {
        this.totalRempRCN = totalRempRCN;
    }

    /**
     * Getter de total de registros en estado inscripción en RCM
     *
     * @return totalInscRCM Total inscripción RCM
     */
    public Integer getTotalInscRCM() {
        return totalInscRCM;
    }

    /**
     * Setter de total de registros en estado inscripción en RCM
     *
     * @param totalInscRCM Total inscripción RCM
     */
    public void setTotalInscRCM(Integer totalInscRCM) {
        this.totalInscRCM = totalInscRCM;
    }

    /**
     * Getter de total de registros en estado remplazo en RCM
     *
     * @return totalRempRCM Total remplazo RCM
     */
    public Integer getTotalRempRCM() {
        return totalRempRCM;
    }

    /**
     * Setter de total de registros en estado remplazo en RCM
     *
     * @param totalRempRCM Total remplazo RCM
     */
    public void setTotalRempRCM(Integer totalRempRCM) {
        this.totalRempRCM = totalRempRCM;
    }

}
