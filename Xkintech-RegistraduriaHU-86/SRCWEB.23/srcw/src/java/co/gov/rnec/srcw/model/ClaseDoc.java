/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import java.io.Serializable;
import java.util.List;
import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * <p>
 * 
 * <br>
 * Fecha de Creación: 18/04/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Cache(usage=CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
@Table(name = "claseDoc")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "ClaseDoc.findAll", query = "SELECT c FROM ClaseDoc c"),
    @NamedQuery(name = "ClaseDoc.findByClaseDoc", query = "SELECT c FROM ClaseDoc c WHERE c.claseDoc = :claseDoc"),
    @NamedQuery(name = "ClaseDoc.findByDescripcion", query = "SELECT c FROM ClaseDoc c WHERE c.descripcion = :descripcion"),
    @NamedQuery(name = "ClaseDoc.findByClases", query = "SELECT c FROM ClaseDoc c WHERE c.claseDoc IN (:clases)")
})
public class ClaseDoc implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /**
     * Identificador de la clase de documento.
     */
    @Basic(optional = false)
    @Column(name = "Id")
    private long id;
    
    /**
     * Código de la clase de documento.
     */
    @Id
    @Basic(optional = false)
    @Column(name = "claseDoc")
    private String claseDoc;
    
    /**
     * Descripción de la clase de documento.
     */
    @Column(name = "descripcion")
    private String descripcion;
    
    /**
     * Listados de relaciones.
     */
    
    
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "tipoDoc", fetch = FetchType.LAZY)
    private List<TipoDocRCx> tipoDocRCxList;
    
    @OneToMany(mappedBy = "claseDocIdentidadDeclarante", fetch = FetchType.LAZY)
    private List<Rcn> rcnList;
    
    @OneToMany(mappedBy = "claseDocIdentidadInscrito", fetch = FetchType.LAZY)
    private List<Rcn> rcnList1;
    
    @OneToMany(mappedBy = "claseDocIdentidadMadre", fetch = FetchType.LAZY)
    private List<Rcn> rcnList2;
    
    @OneToMany(mappedBy = "claseDocIdentidadPadre", fetch = FetchType.LAZY)
    private List<Rcn> rcnList3;
    
    @OneToMany(mappedBy = "claseDocIdentidadTestigo1", fetch = FetchType.LAZY)
    private List<Rcn> rcnList4;
    
    @OneToMany(mappedBy = "claseDocIdentidadTestigo2", fetch = FetchType.LAZY)
    private List<Rcn> rcnList5;
    
    @OneToMany(mappedBy = "claseDocContrayente", fetch = FetchType.LAZY)
    private List<Rcm> rcmList;
    
    @OneToMany(mappedBy = "claseDocDeLaContrayente", fetch = FetchType.LAZY)
    private List<Rcm> rcmList1;
    
    @OneToMany(mappedBy = "claseDocDeclarante", fetch = FetchType.LAZY)
    private List<Rcm> rcmList2;
    
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "claseDocIdentidadDenunciante", fetch = FetchType.LAZY)
    private List<Rcd> rcdList;
    
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "claseDocIdentidadFallecido", fetch = FetchType.LAZY)
    private List<Rcd> rcdList1;
    
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "claseDocIdentidadTestigo1", fetch = FetchType.LAZY)
    private List<Rcd> rcdList2;
    
    @OneToMany(mappedBy = "claseDocIdentidadTestigo2", fetch = FetchType.LAZY)
    private List<Rcd> rcdList3;
    
    @OneToOne(cascade = CascadeType.ALL, mappedBy = "claseDoc", fetch = FetchType.LAZY)
    private TipoDocRD tipoDocRD;

    /**
     * Bandera que determina si el documento aplica para Usuarios del Sistema.
     */
    @Column(name = "aplicaUsuario")
    private String aplicaUsuario;
    
    /** Listado de usuarios */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idTipoDoc", fetch = FetchType.LAZY)
    private List<SgrUsuario> sgrUsuarioList;
    
    /**
     * Método constructor vacío
     */
    public ClaseDoc() {
    }

    public ClaseDoc(String claseDoc) {
        this.claseDoc = claseDoc;
    }

    public String getClaseDoc() {
        return claseDoc;
    }

    public void setClaseDoc(String claseDoc) {
        this.claseDoc = claseDoc;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @XmlTransient
    public List<TipoDocRCx> getTipoDocRCxList() {
        return tipoDocRCxList;
    }

    public void setTipoDocRCxList(List<TipoDocRCx> tipoDocRCxList) {
        this.tipoDocRCxList = tipoDocRCxList;
    }

    @XmlTransient
    public List<Rcn> getRcnList() {
        return rcnList;
    }

    public void setRcnList(List<Rcn> rcnList) {
        this.rcnList = rcnList;
    }

    @XmlTransient
    public List<Rcn> getRcnList1() {
        return rcnList1;
    }

    public void setRcnList1(List<Rcn> rcnList1) {
        this.rcnList1 = rcnList1;
    }

    @XmlTransient
    public List<Rcn> getRcnList2() {
        return rcnList2;
    }

    public void setRcnList2(List<Rcn> rcnList2) {
        this.rcnList2 = rcnList2;
    }

    @XmlTransient
    public List<Rcn> getRcnList3() {
        return rcnList3;
    }

    public void setRcnList3(List<Rcn> rcnList3) {
        this.rcnList3 = rcnList3;
    }

    @XmlTransient
    public List<Rcn> getRcnList4() {
        return rcnList4;
    }

    public void setRcnList4(List<Rcn> rcnList4) {
        this.rcnList4 = rcnList4;
    }

    @XmlTransient
    public List<Rcn> getRcnList5() {
        return rcnList5;
    }

    public void setRcnList5(List<Rcn> rcnList5) {
        this.rcnList5 = rcnList5;
    }

    @XmlTransient
    public List<Rcm> getRcmList() {
        return rcmList;
    }

    public void setRcmList(List<Rcm> rcmList) {
        this.rcmList = rcmList;
    }

    @XmlTransient
    public List<Rcm> getRcmList1() {
        return rcmList1;
    }

    public void setRcmList1(List<Rcm> rcmList1) {
        this.rcmList1 = rcmList1;
    }

    @XmlTransient
    public List<Rcm> getRcmList2() {
        return rcmList2;
    }

    public void setRcmList2(List<Rcm> rcmList2) {
        this.rcmList2 = rcmList2;
    }

    @XmlTransient
    public List<Rcd> getRcdList() {
        return rcdList;
    }

    public void setRcdList(List<Rcd> rcdList) {
        this.rcdList = rcdList;
    }

    @XmlTransient
    public List<Rcd> getRcdList1() {
        return rcdList1;
    }

    public void setRcdList1(List<Rcd> rcdList1) {
        this.rcdList1 = rcdList1;
    }

    @XmlTransient
    public List<Rcd> getRcdList2() {
        return rcdList2;
    }

    public void setRcdList2(List<Rcd> rcdList2) {
        this.rcdList2 = rcdList2;
    }

    @XmlTransient
    public List<Rcd> getRcdList3() {
        return rcdList3;
    }

    public void setRcdList3(List<Rcd> rcdList3) {
        this.rcdList3 = rcdList3;
    }

    public TipoDocRD getTipoDocRD() {
        return tipoDocRD;
    }

    public void setTipoDocRD(TipoDocRD tipoDocRD) {
        this.tipoDocRD = tipoDocRD;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (claseDoc != null ? claseDoc.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof ClaseDoc)) {
            return false;
        }
        ClaseDoc other = (ClaseDoc) object;
        if ((this.claseDoc == null && other.claseDoc != null) || (this.claseDoc != null && !this.claseDoc.equals(other.claseDoc))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.business.administrator.ClaseDoc[ claseDoc=" + claseDoc + " ]";
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getAplicaUsuario() {
        return aplicaUsuario;
    }

    public void setAplicaUsuario(String aplicaUsuario) {
        this.aplicaUsuario = aplicaUsuario;
    }

    @XmlTransient
    public List<SgrUsuario> getSgrUsuarioList() {
        return sgrUsuarioList;
    }

    public void setSgrUsuarioList(List<SgrUsuario> sgrUsuarioList) {
        this.sgrUsuarioList = sgrUsuarioList;
    }
}
