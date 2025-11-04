package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * <p>
 * Clase que representa los documentos antecedentes de un Registro Civil
 * <p>
 * Fecha Creación: 29/11/2016.</p>
 *
 * @author Jaime Aguilar
 */

@Entity
@Table(name = "documentoAntecedente")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "DocAnt.findAll", query = "SELECT d FROM DocumentoAntecedente d"),
    @NamedQuery(name = "DocAnt.findByIdTipoRcx", query = "SELECT d FROM DocumentoAntecedente d WHERE d.idRcx = :idRcx AND d.tipoRcx = :tipoRcx"),
    @NamedQuery(name = "DocAnt.findByTipoRcx", query = "SELECT d FROM DocumentoAntecedente d WHERE d.tipoRcx = :tipoRcx AND d.idRcx is not null"),
    @NamedQuery(name = "DocAnt.findByTipoRcxCodOficTipoAntec", query = "SELECT d FROM DocumentoAntecedente d WHERE d.tipoRcx = :tipoRcx AND d.codOficina = :codOficina AND d.tipoDocAntecedente.codTipoDocAntecedente = :codTipoAntecedente AND d.idRcx IS NULL ORDER BY d.fechaDocCreacion")
})

public class DocumentoAntecedente implements Serializable{
    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idDocAntecedente")
    private Integer idDocAntecedente;
    
    @Column(name = "idRcx")
    private Integer idRcx;
    
    @Column(name = "codOficina")
    private String codOficina;
    
    @Column(name = "tipoRcx")
    private String tipoRcx;
    
    @JoinColumn(name = "codTipoDocAntecedente", referencedColumnName = "codTipoDocAntecedente")
    @OneToOne(fetch = FetchType.EAGER)
    private TipoDocAntecedente tipoDocAntecedente;
    
    @Column(name = "fechaDocCreacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaDocCreacion;
    
    @Column(name = "fechaDocVinculacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaDocVinculacion;
    
    @Column(name = "archivo", columnDefinition="BLOB")
    @Lob
    private byte[] archivo;

    public Integer getIdDocAntecedente() {
        return idDocAntecedente;
    }

    public void setIdDocAntecedente(Integer idDocAntecedente) {
        this.idDocAntecedente = idDocAntecedente;
    }

    public Integer getIdRcx() {
        return idRcx;
    }

    public void setIdRcx(Integer idRcx) {
        this.idRcx = idRcx;
    }

    public String getCodOficina() {
        return codOficina;
    }

    public void setCodOficina(String codOficina) {
        this.codOficina = codOficina;
    }

    public String getTipoRcx() {
        return tipoRcx;
    }

    public void setTipoRcx(String tipoRcx) {
        this.tipoRcx = tipoRcx;
    }

    public TipoDocAntecedente getTipoDocAntecedente() {
        return tipoDocAntecedente;
    }

    public void setTipoDocAntecedente(TipoDocAntecedente tipoDocAntecedente) {
        this.tipoDocAntecedente = tipoDocAntecedente;
    }

    public Date getFechaDocCreacion() {
        return fechaDocCreacion;
    }

    public void setFechaDocCreacion(Date fechaDocCreacion) {
        this.fechaDocCreacion = fechaDocCreacion;
    }

    public Date getFechaDocVinculacion() {
        return fechaDocVinculacion;
    }

    public void setFechaDocVinculacion(Date fechaDocVinculacion) {
        this.fechaDocVinculacion = fechaDocVinculacion;
    }
   

    public byte[] getArchivo() {
        return archivo;
    }

    public void setArchivo(byte[] archivo) {
        this.archivo = archivo;
    }
  
    
}
