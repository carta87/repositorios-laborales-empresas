/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import java.io.Serializable;

/**
 * <p>Clase que maneja el detalle de un registro en el estadístico según Sexo - 
 * Rango Edad.</p>
 * 
 * @author Leonardo Reyes
 */
public class EstadisticoSexoRangoEdadDetalle implements Serializable, Comparable<EstadisticoSexoRangoEdadDetalle> {
    private static final long serialVersionUID = 21000001L;
    
    /** Descripción del tipo de documento al cual pertenece registro estadístico. */
    private String tipoDocumento;
    
    /** Maneja el detalle del estadístico para los estados Grabado y Borrador Impreso. */
    private EstadisticoSexoRangoEdadDetalleEstado estadoGrabado;
    
    /** Maneja el detalle del estadístico para el estado Serial Impreso. */
    private EstadisticoSexoRangoEdadDetalleEstado estadoSerialImpreso;
    
    /** Maneja el detalle del estadístico para el estado Otorgado. */
    private EstadisticoSexoRangoEdadDetalleEstado estadoOtorgado;
    
    /** Maneja el detalle del estadístico para los estados Autorizado e Interface IRG. */
    private EstadisticoSexoRangoEdadDetalleEstado estadoSerialAutorizado;
    
    public EstadisticoSexoRangoEdadDetalle() {
    }
    
    public EstadisticoSexoRangoEdadDetalle(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }
    
    /**
     * <p>Retorna el tipo de documento del registro estadístico.</p>
     * 
     * @return {@link #tipoDocumento}.
     */
    public String getTipoDocumento() {
        return tipoDocumento;
    }
    
    /**
     * <p>Establece el tipo de documento del registro estadístico.</p>
     * 
     * @param tipoDocumento
     *        descripción del tipo de documento.
     */
    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }
    
    /**
     * <p>Retorna el detalle estadístico para los estados Grabado y Borrador Impreso.</p>
     * 
     * @return {@link #estadoGrabado}.
     */
    public EstadisticoSexoRangoEdadDetalleEstado getEstadoGrabado() {
        return estadoGrabado;
    }
    
    /**
     * <p>Establece el detalle estadístico para los estados Grabado y Borrador Impreso.</p>
     * 
     * @param estadoGrabado
     *        detalle de estado del estadístico.
     */
    public void setEstadoGrabado(EstadisticoSexoRangoEdadDetalleEstado estadoGrabado) {
        this.estadoGrabado = estadoGrabado;
    }
    
    /**
     * <p>Retorna el detalle estadístico para el estado Serial Impreso.</p>
     * 
     * @return {@link #estadoSerialImpreso}.
     */
    public EstadisticoSexoRangoEdadDetalleEstado getEstadoSerialImpreso() {
        return estadoSerialImpreso;
    }
    
    /**
     * <p>Establece el detalle estadístico para el estado Serial Impreso.</p>
     * 
     * @param estadoSerialImpreso
     *        detalle de estado del estadístico.
     */
    public void setEstadoSerialImpreso(EstadisticoSexoRangoEdadDetalleEstado estadoSerialImpreso) {
        this.estadoSerialImpreso = estadoSerialImpreso;
    }
    
    /**
     * <p>Retorna el detalle estadístico para el estado Otorgado.</p>
     * 
     * @return {@link #estadoOtorgado}.
     */
    public EstadisticoSexoRangoEdadDetalleEstado getEstadoOtorgado() {
        return estadoOtorgado;
    }
    
    /**
     * <p>Establece el detalle estadístico para el estado Otorgado.</p>
     * 
     * @param estadoOtorgado
     *        detalle de estado del estadístico.
     */
    public void setEstadoOtorgado(EstadisticoSexoRangoEdadDetalleEstado estadoOtorgado) {
        this.estadoOtorgado = estadoOtorgado;
    }
    
    /**
     * <p>Retorna el detalle estadístico para los estados Autorizado e Interface IRG.</p>
     * 
     * @return {@link #estadoSerialAutorizado}.
     */
    public EstadisticoSexoRangoEdadDetalleEstado getEstadoSerialAutorizado() {
        return estadoSerialAutorizado;
    }
    
    /**
     * <p>Establece el detalle estadístico para los estados Autorizado e Interface IRG.</p>
     * 
     * @param estadoSerialAutorizado
     *        detalle de estado del estadístico.
     */
    public void setEstadoSerialAutorizado(EstadisticoSexoRangoEdadDetalleEstado estadoSerialAutorizado) {
        this.estadoSerialAutorizado = estadoSerialAutorizado;
    }
    
    @Override
    public int compareTo(EstadisticoSexoRangoEdadDetalle o) {
        return this.tipoDocumento.compareTo(o.tipoDocumento);
    }
}
