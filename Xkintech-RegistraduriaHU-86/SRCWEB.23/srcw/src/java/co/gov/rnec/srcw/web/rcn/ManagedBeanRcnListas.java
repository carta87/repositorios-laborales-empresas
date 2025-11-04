/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web.rcn;

import co.gov.rnec.srcw.model.GrupoSang;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.TipoDocRCx;
import co.gov.rnec.srcw.model.TipoFiliacion;
import co.gov.rnec.srcw.model.ani.Particula;
import java.util.List;
import javax.faces.bean.ApplicationScoped;
import javax.faces.bean.ManagedBean;

/**
 * Clase encargada de recuperar las listas de selección de común uso en la aplicación
 * @author cesar.cañas
 */
@ManagedBean
@ApplicationScoped
public class ManagedBeanRcnListas {

    private List<TipoDocRCx> documentosConsulta;
    private List<Particula> consultarParticulas;
    private List<Sexo> listadoGenero;
    private List<Pais> listadoPaises;
    private List<GrupoSang> factorSanguineo;
    private List<GrupoSang> grupoSanguineo;
    private List<TipoFiliacion> listadoTiposFiliacion;

    public void setDocumentosConsulta(List<TipoDocRCx> documentosConsulta) {
        this.documentosConsulta = documentosConsulta;
    }

    public List<TipoDocRCx> getDocumentosConsulta() {
        return this.documentosConsulta;
    }

    List<Particula> getListadoParticulas() {
        return this.consultarParticulas;
    }

    void setListadosParticulas(List<Particula> consultarParticulas) {
        this.consultarParticulas = consultarParticulas;
    }

    List<Sexo> getListadoGenero() {
        return this.listadoGenero;
    }

    void setListadoGenero(List<Sexo> listadoGenero) {
        this.listadoGenero = listadoGenero;
    }

    List<Pais> getListadoPaises() {
        return listadoPaises;
    }

    void setListadoPaises(List<Pais> listadoPaises) {
        this.listadoPaises = listadoPaises;
    }

    List<GrupoSang> getFactorSanguineo() {
        return this.factorSanguineo;
    }

    void setFactorSanguineo(List<GrupoSang> factorSanguineo) {
        this.factorSanguineo = factorSanguineo;
    }

    void setGrupoSanguineo(List<GrupoSang> grupoSanguineo) {
        this.grupoSanguineo = grupoSanguineo;
    }

    List<GrupoSang> getGrupoSanguineo() {
        return grupoSanguineo;
    }

    List<TipoFiliacion> getListadoTipoFiliacion() {
        return this.listadoTiposFiliacion;
    }

    void setListadoTipoFilicion(List<TipoFiliacion> listadoTiposFiliacion) {
        this.listadoTiposFiliacion = listadoTiposFiliacion;
    }
}
