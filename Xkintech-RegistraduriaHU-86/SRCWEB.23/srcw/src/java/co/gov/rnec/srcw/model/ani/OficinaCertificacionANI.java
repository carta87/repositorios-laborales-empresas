/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model.ani;

import java.io.Serializable;
import java.util.List;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Transient;

/**
 * <p>
 * 
 * <br>
 * Fecha de Creación: 15/12/2012
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "oficinacertificacion")
public class OficinaCertificacionANI implements Serializable {
    private static final long serialVersionUID = -1L;
    
    /** Identificador de la oficina de certificación. */
    @Id
    @Basic(optional = false)
    @Column(name = "OFCId")
    private Integer ofCId;
    
    /** Identificador del funcionario, para una oficina. */
    @Transient
    private Integer oCFId;
    
    /** Descripción o nombre de la oficina de certificación. */
    @Column(name = "OFCDescripcion")
    private String ofCDescripcion;
    
    /** Encabezado de los certificados generados por la oficina. */
    @Column(name = "OFCEncabezado")
    private String ofCEncabezado;
    
    /** Cargo del funcionario que firma los certificados de atención ciudadana. */
    @Column(name = "OFCCargoFuncionario")
    private String ofCCargoFuncionario;
    
    /** Nombre de la ciudad de los certificados de atención ciudadana. */
    @Column(name = "OFCCiudad")
    private String ofCCiudad;
    
    /** Municipio de la oficina de certificación. */
    @Transient
    private Municipio municipio;
    
    /** Identificador del lugar donde se encuentra ubicada la oficina de certificación. */
    @Column(name = "OFCLUGId")
    private Long ofCLugId;
    
    /** Localidad donde se encuentra la oficina de certificación. */
    @Transient
    private Localidad localidad;
    
    /** Nombre del coordinador (persona que puede firmar certificados). */
    @Column(name = "OFCCoordinador")
    private String ofCCoordinador;
    
    /** Cargo del coordinador (persona que puede firmar certificados). */
    @Column(name = "OFCCargoCoordinador")
    private String ofCCargoCoordinador;
    
    /** Nombre del funcionario que firma el certificado en atención ciudadana. */
    @Transient
    private String ofCNombre;
    
    /** Dirección de la oficina de certificación. */
    @Column(name = "OFCDireccion")
    private String ofCDireccion;
    
    /** Número de teléfono de la oficina de certificación. */
    @Column(name = "OFCTelefono")
    private String ofCTelefono ;
    
    /***/
    @OneToMany(mappedBy = "oficinaCertificacion")
    private List<Usuario> usuarios;
    
    /**
     * <p>Crea un objeto {@code OficinaCertificacion} vacio.</p>
     */
    public OficinaCertificacionANI() {
        super();
    }
    
    /**
     * <p>
     * Crea un objeto {@code OficinaCertificacion} con el identificador y la 
     * descripción de la oficina de certificación.
     * </p>
     * 
     * @param ofCId código de la oficina.
     * @param ofCDescripcion descripción de la oficina.
     */
    public OficinaCertificacionANI(Integer ofCId, String ofCDescripcion) {
        this.ofCId = ofCId;
        this.ofCDescripcion = ofCDescripcion;
    }
    
    /**
     * Retorna la dirección de la oficina de certificación.
     * @return {@link #ofCDireccion}.
     */
    public String getOfCDireccion() {
        return this.ofCDireccion;
    }
    
    /**
     * Guarda en el objeto la dirección de la oficina de certificación.
     * @param ofCDireccion dirección de la oficina de certificación.
     */
    public void setOfCDireccion(String ofCDireccion) {
        this.ofCDireccion = ofCDireccion;
    }
    
    /**
     * Retorna el identificador del funcionario, para una oficina.
     * @return {@link #oCFId}.
     */
    public Integer getOCFId() {
        return oCFId;
    }
    
    /**
     * Guarda en el objeto el identificador del funcionario, para una oficina.
     * @param oCFId identificador del funcionario, para una oficina.
     */
    public void setOCFId(Integer oCFId) {
        this.oCFId = oCFId;
    }
    
    /**
     * Retorna el identificador de la oficina de certificación.
     * @return {@link #ofCId}.
     */
    public Integer getOfCId() {
        return ofCId;
    }
    
    /**
     * Guarda en el objeto el identificador de la oficina de certificación.
     * @param ofCId identificador de la oficina de certificación.
     */
    public void setOfCId(Integer ofCId) {
        this.ofCId = ofCId;
    }
    
    /**
     * Retorna el nombre o la descripción de la oficina de certificación.
     * @return {@link #ofCDescripcion}.
     */
    public String getOfCDescripcion() {
        return ofCDescripcion;
    }
    
    /**
     * Guarda en el objeto el nombre o la descripción de la oficina de certificación.
     * @param ofCDescripcion nombre o descripción de la oficina de certificación.
     */
    public void setOfCDescripcion(String ofCDescripcion) {
        this.ofCDescripcion = ofCDescripcion;
    }
    
    /**
     * Retorna el Encabezado de los certificados generados por la oficina.
     * @return {@link #ofCEncabezado}.
     */
    public String getOfCEncabezado() {
        return ofCEncabezado;
    }
    
    /**
     * Guarda en el objeto el encabezado de los certificados generados por la oficina.
     * @param ofCEncabezado encabezado de los certificados generados por la oficina.
     */
    public void setOfCEncabezado(String ofCEncabezado) {
        this.ofCEncabezado = ofCEncabezado;
    }
    
    /**
     * Retorna el cargo del funcionario que firma los certificados en atención ciudadana.
     * @return {@link #ofCCargoFuncionario}.
     */
    public String getOfCCargoFuncionario() {
        return ofCCargoFuncionario;
    }
    
    /**
     * Guarda en el objeto el cargo del funcionario que firma los certificados en atención ciudadana.
     * @param ofCCargoFuncionario cargo del funcionario.
     */
    public void setOfCCargoFuncionario(String ofCCargoFuncionario) {
        this.ofCCargoFuncionario = ofCCargoFuncionario;
    }
    
    /**
     * Retorna el nombre de la ciudad de los certificados de atención ciudadana.
     * @return {@link #ofCCiudad}.
     */
    public String getOfCCiudad() {
        return ofCCiudad;
    }
    
    /**
     * Guarda en el objeto el nombre de la ciudad de los certificados de atención ciudadana.
     * @param ofCCiudad ciudad de los certificados de atención ciudadana.
     */
    public void setOfCCiudad(String ofCCiudad) {
        this.ofCCiudad = ofCCiudad;
    }
    
    /**
     * Retorna el objeto que contiene el municipio de la oficina de certificación.
     * @return {@link #municipio}.
     */
    public Municipio getMunicipio() {
        return municipio;
    }
    
    /**
     * Guarda en el objeto el municipio de la oficina de certificación.
     * @param municipio municipio de la oficina de certificación.
     */
    public void setMunicipio(Municipio municipio) {
        this.municipio = municipio;
    }
    
    /**
     * Retorna el identificador del lugar de la oficina de certificación.
     * @return {@link #ofCLugId}.
     */
    public Long getOfCLugId() {
        return ofCLugId;
    }
    
    /**
     * Guarda en el objeto el identificador del lugar de la oficina de certificación.
     * @param ofCLugId lugar de la oficina de certificación.
     */
    public void setOfCLugId(Long ofCLugId) {
        this.ofCLugId = ofCLugId;
    }
    
    /**
     * Retorna el objeto que contiene la localidad de la oficina de certificación.
     * @return {@link #localidad}.
     */
    public Localidad getLocalidad() {
        return localidad;
    }
    
    /**
     * Guarda en el objeto la localidad de la oficina de certificación.
     * @param localidad localidad de la oficina de certificación.
     */
    public void setLocalidad(Localidad localidad) {
        this.localidad = localidad;
    }
    
    /**
     * Retorna el nombre del coordinador (quien puede firmar certificados).
     * @return {@link #ofCCoordinador}.
     */
    public String getOfCCoordinador() {
        return ofCCoordinador;
    }
    
    /**
     * Guarda en el objeto el nombre del coordinador (quien puede firmar certificados).
     * @param ofCCoordinador nombre del coordinador.
     */
    public void setOfCCoordinador(String ofCCoordinador) {
        this.ofCCoordinador = ofCCoordinador;
    }
    
    /**
     * Retorna el cargo del coordinador (quien puede firmar certificados).
     * @return {@link #ofCCargoCoordinador}.
     */
    public String getOfCCargoCoordinador() {
        return ofCCargoCoordinador;
    }
    
    /**
     * Guarda en el objeto el cargo del coordinador (quien puede firmar certificados).
     * @param ofCCargoCoordinador cargo del coordinador.
     */
    public void setOfCCargoCoordinador(String ofCCargoCoordinador) {
        this.ofCCargoCoordinador = ofCCargoCoordinador;
    }
    
    /**
     * Retorna el nombre de la oficina de certificación.
     * @return {@link #ofCNombre}.
     */
    public String getOfCNombre() {
        return ofCNombre;
    }
    
    /**
     * Guarda en el objeto el nombre de la oficina de certificación.
     * @param ofCNombre nombre de la oficina de certificación.
     */
    public void setOfCNombre(String ofCNombre) {
        this.ofCNombre = ofCNombre;
    }
    
    /**
     * Retorna el número de teléfono de la oficina de certificación.
     * @return {@link #ofCTelefono}.
     */
    public String getOfCTelefono() {
        return ofCTelefono;
    }
    
    /**
     * Guarda en el objeto el número de teléfono de la oficina de certificación.
     * @param ofCTelefono número de teléfono de la oficina de certificación.
     */
    public void setOfCTelefono(String ofCTelefono) {
        this.ofCTelefono = ofCTelefono;
    }
    
    /**
     * @return {@link #usuarios}
     */
    public List<Usuario> getUsuarios() {
        return usuarios;
    }
    
    /**
     * @param usuarios
     */
    public void setUsuarios(List<Usuario> usuarios) {
        this.usuarios = usuarios;
    }
}
