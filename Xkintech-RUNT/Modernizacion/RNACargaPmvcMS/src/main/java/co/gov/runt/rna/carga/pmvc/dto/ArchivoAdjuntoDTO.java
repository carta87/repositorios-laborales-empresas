package co.gov.runt.rna.carga.pmvc.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO que contiene los atributos requeridos para el manejo de archivos adjuntos.
 *
 * @author Cindy Hernandez
 */
@Getter
@Setter
@Builder
public class ArchivoAdjuntoDTO {
  /** Archivo en base64 */
  private Integer id;
  /** Contenido del documento en base64 */
  private String documento;
  /** Nombre del archivo anterior */
  private String anterior;

  private String nombre;
  private TipoAnexoDTO tipoAnexo;
  /** Indica si elimina o no */
  private boolean eliminar;

  private String tipoPersona;
  private String estado;
  private boolean opcional;
  private boolean pedirPorPropietario;
  private String pantalla;
  private Integer tamano;
  private String extension;
  private String msjInformativo;
  private Integer cantidad;
  private String tipoModernizacion;
  private String fth;
  private String leasing;
}
