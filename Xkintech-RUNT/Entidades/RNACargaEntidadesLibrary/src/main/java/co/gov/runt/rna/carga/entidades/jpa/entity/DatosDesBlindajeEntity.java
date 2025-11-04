package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.util.Date;
import javax.persistence.Cacheable;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedNativeQuery;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * La clase DatosDesBlindajeEntity modela los datos para desblindaje.
 *
 * @author Carlos Tafur.
 */
@Entity
@NoArgsConstructor
@Getter
@Setter
@Cacheable(false)
@NamedNativeQuery(
    name = "DatosDesBlindajeEntity.obtenerDatosDesblindaje",
    query = DatosDesBlindajeEntity.SQL_DATOS_OBTENER_DATOS_DES_BLINDAJE,
    resultClass = DatosDesBlindajeEntity.class)
@NamedNativeQuery(
    name = "DatosDesBlindajeEntity.obtenerDatosDesblindajeMigrado",
    query = DatosDesBlindajeEntity.SQL_DATOS_OBTENER_DATOS_DES_BLINDAJE_MIGRADO,
    resultClass = DatosDesBlindajeEntity.class)
public class DatosDesBlindajeEntity {

  /** Consulta para buscar desblindaje por placa */
  public static final String SQL_DATOS_OBTENER_DATOS_DES_BLINDAJE =
      "SELECT ROWNUM, ESTSOL.TRAESTSOL_FECHCAMBI AS FECHA_DESBLINDAJE,"
          + " NULL AS FECHA_BLINDAJE,"
          + " NULL AS NIVEL_BLINDAJE"
          + " FROM RUNTPROD.TM_TRACAMBLI TMCB,"
          + " RUNTPROD.GE_TRAMITE TM,"
          + " RUNTPROD.GE_SOLICITUD SOL,"
          + " RUNTPROD.GE_TRAESTSOL ESTSOL,"
          + " RUNTPROD.PA_NIVEBLIND NB,"
          + " RUNTPROD.RA_AUTOMOTOR AUT"
          + " WHERE TMCB.TRACAMBLI_TIPOBLIND_TIPOTRAMI = 'DESBLINDAJE'"
          + " AND TM.TRAMITE_IDTRAMITE = TMCB.TRACAMBLI_TRAMITE_IDTRAMITE"
          + " AND TM.TRAMITE_ESTATRAMI_NOMBRE = 'APROBADO'"
          + " AND TM.TRAMITE_SOLICITUD_IDENSOLIC = SOL.SOLICITUD_IDENSOLIC"
          + " AND SOL.SOLICITUD_IDENSOLIC = ESTSOL.TRAESTSOL_SOLICITUD_IDENSOLIC"
          + " AND ESTSOL.TRAESTSOL_ESTADOSOL_NOMBRE = 'APROBADA'"
          + " AND NB.NIVEBLIND_NOMBRE = TMCB.TRACAMBLI_NIVEBLIND_NOMBRE"
          + " AND SOL.SOLICITUD_PLACA_NUMPLACA = AUT.AUTOMOTOR_PLACA_NUMPLACA"
          + " AND AUT.AUTOMOTOR_PLACA_NUMPLACA = :placa ORDER BY FECHA_BLINDAJE DESC";

  /** Consulta para buscar desblindaje migrado por placa */
  public static final String SQL_DATOS_OBTENER_DATOS_DES_BLINDAJE_MIGRADO =
      "SELECT ROWNUM, DBL.BLINDAJE_FECHRESOL AS FECHA_DESBLINDAJE,"
          + " NULL AS FECHA_BLINDAJE,"
          + " NULL AS NIVEL_BLINDAJE"
          + " FROM RUNTPROD.RA_BLINDAJE DBL,"
          + " RUNTPROD.RA_AUTOMOTOR AUT"
          + " WHERE DBL.BLINDAJE_TIPOBLIND_NOMBRE ='DESBLINDAJE'"
          + " AND AUT.AUTOMOTOR_NROREGVEH = DBL.BLINDAJE_AUTOMOTOR_NROREGVEH"
          + " AND AUT.AUTOMOTOR_PLACA_NUMPLACA = :placa ORDER BY DBL.BLINDAJE_FECHRESOL DESC";

  @Id private int rownum;
  private String nivelBlindaje;
  private Date fechaBlindaje;
  private Date fechaDesblindaje;
}
