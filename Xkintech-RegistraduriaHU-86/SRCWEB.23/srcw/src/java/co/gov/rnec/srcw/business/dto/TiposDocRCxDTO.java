/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.dto;

import co.gov.rnec.srcw.model.TipoDocRCx;
import java.util.List;

/**
 * Clase DTO utilizada para contener la informacion del listado de tipos de
 * documento con su respectivo impicado
 * <p>
 * 23/08/2019
 * <p>
 * @author carlos.escobar
 */
public class TiposDocRCxDTO {

    /**
     * Codigo del implicado 
     */
    private String codImplicado;
    /**
     * Listado de tipos de documento asociados al implicado
     */
    private List<TipoDocRCx> listadoTiposDoc;

    public String getCodImplicado() {
        return codImplicado;
    }

    public void setCodImplicado(String codImplicado) {
        this.codImplicado = codImplicado;
    }

    public List<TipoDocRCx> getListadoTiposDoc() {
        return listadoTiposDoc;
    }

    public void setListadoTiposDoc(List<TipoDocRCx> listadoTiposDoc) {
        this.listadoTiposDoc = listadoTiposDoc;
    }

}
