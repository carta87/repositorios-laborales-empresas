/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.reporteRCX.produccionRCX;

/**
 * <p>Clase control usada para la información por periodo en el reporte
 * estadístico de RCX .</p>
 *
 * <p>Fecha Creación: 06/03/2014.</p>
 *
 * @author Leonardo Herrera Rojas
 */
public class PeriodoRcx {

    private Integer ano;
    private String mes;
    private Integer registrosGrabados;
    private Integer totalUtilizados;
    private Integer serialesImpresos;
    private Integer otorgamiento;
    private Integer autorizacion;
    private Integer totalAnulados;
    private Integer danoMaterial;
    private Integer perdida;
    private Integer robo;
    private Integer incursionViolenta;
    private Integer fallaImpresion;

    public PeriodoRcx() {
    }

    /*
     * Año del reporte
     */
    public Integer getAno() {
        return ano;
    }

    /*
     * Año del reporte
     */
    public void setAno(Integer ano) {
        this.ano = ano;
    }

    /*
     * Mes del reporte
     */
    public String getMes() {
        return mes;
    }

    /*
     * Mes del reporte
     */
    public void setMes(String mes) {
        this.mes = mes;
    }

    /*
     * Suma de registros grabados
     */
    public Integer getRegistrosGrabados() {
        return registrosGrabados;
    }

    /*
     * Suma de registros grabados
     * @param registrosGrabados variable de registros grabados
     */
    public void setRegistrosGrabados(Integer registrosGrabados) {
        this.registrosGrabados = registrosGrabados;
    }

    /*
     * Suma de registros utilizados
     */
    public Integer getTotalUtilizados() {
        return totalUtilizados;
    }

    /*
     * Suma de registros utilizados
     * @param totalUtilizados variable de registros utilizados
     */
    public void setTotalUtilizados(Integer totalUtilizados) {
        this.totalUtilizados = totalUtilizados;
    }

    /*
     * Suma seriales impresos
     */
    public Integer getSerialesImpresos() {
        return serialesImpresos;
    }

    /*
     * Suma seriales impresos
     * @param serialesImpresos variable de seriales impresos
     */
    public void setSerialesImpresos(Integer serialesImpresos) {
        this.serialesImpresos = serialesImpresos;
    }

    /*
     * Suma seriales en otorgamiento
     */
    public Integer getOtorgamiento() {
        return otorgamiento;
    }

    /*
     * Suma seriales en otorgamiento
     * @param otorgamiento variable de seriales en otorgamiento
     */
    public void setOtorgamiento(Integer otorgamiento) {
        this.otorgamiento = otorgamiento;
    }

    /*
     * Suma seriales en autorización
     */
    public Integer getAutorizacion() {
        return autorizacion;
    }

    /*
     * Suma seriales en autorización
     * @param autorizacion variable de seriales en autorización
     */
    public void setAutorizacion(Integer autorizacion) {
        this.autorizacion = autorizacion;
    }

    /*
     * Suma seriales anulados
     */
    public Integer getTotalAnulados() {
        return totalAnulados;
    }

    /*
     * Suma seriales anulados
     * @param totalAnulados variable de seriales anulados
     */
    public void setTotalAnulados(Integer totalAnulados) {
        this.totalAnulados = totalAnulados;
    }

    /*
     * Suma seriales en anulación de material
     */
    public Integer getDanoMaterial() {
        return danoMaterial;
    }

    /*
     * Suma seriales en anulación de material
     * @param danoMaterial variable de anulación de material
     */
    public void setDanoMaterial(Integer danoMaterial) {
        this.danoMaterial = danoMaterial;
    }


    /*
     * Suma seriales en pérdida
     */
    public Integer getPerdida() {
        return perdida;
    }

    /*
     * Suma seriales en pérdida
     * @param perdida seriales en pérdida
     */
    public void setPerdida(Integer perdida) {
        this.perdida = perdida;
    }

    /*
     * Suma seriales en robo
     */
    public Integer getRobo() {
        return robo;
    }

    /*
     * Suma seriales en robo
     * @param robo variable de seriales en robo
     */
    public void setRobo(Integer robo) {
        this.robo = robo;
    }

    /*
     * Suma seriales en incursión violenta
     */
    public Integer getIncursionViolenta() {
        return incursionViolenta;
    }

    /*
     * Suma seriales en incursión violenta
     * @param incursionViolenta incursión violenta
     */
    public void setIncursionViolenta(Integer incursionViolenta) {
        this.incursionViolenta = incursionViolenta;
    }

    /*
     * Suma seriales en falla de impresion
     */
    public Integer getFallaImpresion() {
        return fallaImpresion;
    }

    /*
     * Suma seriales en falla de impresion
     * @param fallaImpresion falla de impresion
     */
    public void setFallaImpresion(Integer fallaImpresion) {
        this.fallaImpresion = fallaImpresion;
    }
}
