/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.reporteRCX.produccionRCX;

import co.gov.rnec.srcw.model.Mpio;
import java.util.List;

/**
 * <p>Clase control usada para la información por municipio en el reporte
 * estadístico de RCX .</p>
 *
 * <p>Fecha Creación: 06/03/2014.</p>
 *
 * @author Leonardo Herrera Rojas
 */
public class MunicipioRcx {

    private Mpio mpio;
    private List<TipoOficinaRcx> tipoOficina;
    private Integer sumaRegistrosGrabados;
    private Integer sumaTotalUtilizados;
    private Integer sumaSerialesImpresos;
    private Integer sumaOtorgamiento;
    private Integer sumaAutorizacion;
    private Integer sumaTotalAnulados;
    private Integer sumaDanoMaterial;
    private Integer sumaPerdida;
    private Integer sumaRobo;
    private Integer sumaIncursionViolenta;
    private Integer sumaFallaImpresion;

    public MunicipioRcx() {
        sumaRegistrosGrabados = 0;
        sumaTotalUtilizados = 0;
        sumaSerialesImpresos = 0;
        sumaOtorgamiento = 0;
        sumaAutorizacion = 0;
        sumaTotalAnulados = 0;
        sumaDanoMaterial = 0;
        sumaPerdida = 0;
        sumaRobo = 0;
        sumaIncursionViolenta = 0;
        sumaFallaImpresion = 0;
    }

    /*
     * Información del municipio
     */
    public Mpio getMpio() {
        return mpio;
    }

    /*
     * Información del municipio
     * @param mpio variable de información del municipio
     */
    public void setMpio(Mpio mpio) {
        this.mpio = mpio;
    }

    /*
     * Lista de tipos de oficina asociadas al municipio
     */
    public List<TipoOficinaRcx> getTipoOficina() {
        return tipoOficina;
    }

    /*
     * Lista de tipos de oficina asociadas al municipio
     * @param tipoOficina variable de oficina asociadas al municipio
     */
    public void setTipoOficina(List<TipoOficinaRcx> tipoOficina) {
        this.tipoOficina = tipoOficina;
    }

    /*
     * Suma de registros grabados
     */
    public Integer getSumaRegistrosGrabados() {
        return sumaRegistrosGrabados;
    }

    /*
     * Suma de registros grabados
     * @param sumaRegistrosGrabados variable de registros grabados
     */
    public void setSumaRegistrosGrabados(Integer sumaRegistrosGrabados) {
        this.sumaRegistrosGrabados = sumaRegistrosGrabados;
    }


    /*
     * Suma de registros utilizados
     */
    public Integer getSumaTotalUtilizados() {
        return sumaTotalUtilizados;
    }

    /*
     * Suma de registros utilizados
     * @param sumaTotalUtilizados variable de registros utilizados
     */
    public void setSumaTotalUtilizados(Integer sumaTotalUtilizados) {
        this.sumaTotalUtilizados = sumaTotalUtilizados;
    }

    /*
     * Suma seriales impresos
     */
    public Integer getSumaSerialesImpresos() {
        return sumaSerialesImpresos;
    }

    /*
     * Suma seriales impresos
     * @param sumaSerialesImpresos variable de seriales impresos
     */
    public void setSumaSerialesImpresos(Integer sumaSerialesImpresos) {
        this.sumaSerialesImpresos = sumaSerialesImpresos;
    }

    /*
     * Suma seriales en otorgamiento
     */
    public Integer getSumaOtorgamiento() {
        return sumaOtorgamiento;
    }

    /*
     * Suma seriales en otorgamiento
     * @param sumaOtorgamiento variable de seriales en otorgamiento
     */
    public void setSumaOtorgamiento(Integer sumaOtorgamiento) {
        this.sumaOtorgamiento = sumaOtorgamiento;
    }

    /*
     * Suma seriales en autorización
     */
    public Integer getSumaAutorizacion() {
        return sumaAutorizacion;
    }

    /*
     * Suma seriales en autorización
     * @param sumaAutorizacion variable de eriales en autorización
     */
    public void setSumaAutorizacion(Integer sumaAutorizacion) {
        this.sumaAutorizacion = sumaAutorizacion;
    }

    /*
     * Suma seriales anulados
     */
    public Integer getSumaTotalAnulados() {
        return sumaTotalAnulados;
    }

    /*
     * Suma seriales anulados
     * @param sumaTotalAnulados variable de seriales anulados
     */
    public void setSumaTotalAnulados(Integer sumaTotalAnulados) {
        this.sumaTotalAnulados = sumaTotalAnulados;
    }

    /*
     * Suma seriales en anulación de material
     */
    public Integer getSumaDanoMaterial() {
        return sumaDanoMaterial;
    }

    /*
     * Suma seriales en anulación de material
     * @param sumaDanoMaterial variable de seriales en anulación de material
     */
    public void setSumaDanoMaterial(Integer sumaDanoMaterial) {
        this.sumaDanoMaterial = sumaDanoMaterial;
    }

    /*
     * Suma seriales en pérdida
     */
    public Integer getSumaPerdida() {
        return sumaPerdida;
    }

    /*
     * Suma seriales en pérdida
     * @param sumaPerdida variable de seriales en pérdida
     */
    public void setSumaPerdida(Integer sumaPerdida) {
        this.sumaPerdida = sumaPerdida;
    }

    /*
     * Suma seriales en robo
     */
    public Integer getSumaRobo() {
        return sumaRobo;
    }

    /*
     * Suma seriales en robo
     * @param sumaRobo variable de seriales en robo
     */
    public void setSumaRobo(Integer sumaRobo) {
        this.sumaRobo = sumaRobo;
    }

    /*
     * Suma seriales en incursión violenta
     */
    public Integer getSumaIncursionViolenta() {
        return sumaIncursionViolenta;
    }

    /*
     * Suma seriales en incursión violenta
     * @param sumaIncursionViolenta variable de seriales en incursión violenta
     */
    public void setSumaIncursionViolenta(Integer sumaIncursionViolenta) {
        this.sumaIncursionViolenta = sumaIncursionViolenta;
    }

    /*
     * Suma seriales en falla de impresion
     */
    public Integer getSumaFallaImpresion() {
        return sumaFallaImpresion;
    }

    /*
     * Suma seriales en falla de impresion
     * @param sumaFallaImpresion variable de seriales en falla de impresion
     */
    public void setSumaFallaImpresion(Integer sumaFallaImpresion) {
        this.sumaFallaImpresion = sumaFallaImpresion;
    }
}