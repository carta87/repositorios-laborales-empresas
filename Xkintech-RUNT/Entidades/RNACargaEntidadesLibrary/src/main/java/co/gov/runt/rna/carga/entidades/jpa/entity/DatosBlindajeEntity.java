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
 * La clase DatosBlindajeEntity modela los datos para blindaje.
 *
 * @author Carlos Tafur.
 */
@Entity
@NoArgsConstructor
@Getter
@Setter
@Cacheable(false)
@NamedNativeQuery(
    name = "DatosBlindajeEntity.obtenerDatosBlindaje",
    query = DatosBlindajeEntity.SQL_DATOS_OBTENER_DATOS_BLINDAJE,
    resultClass = DatosBlindajeEntity.class)
@NamedNativeQuery(
    name = "DatosBlindajeEntity.obtenerDatosBlindajeMigrado",
    query = DatosBlindajeEntity.SQL_DATOS_OBTENER_DATOS_BLINDAJE_MIGRADO,
    resultClass = DatosBlindajeEntity.class)
public class DatosBlindajeEntity {

  /** Consulta para buscar blindaje por placa */
  public static final String SQL_DATOS_OBTENER_DATOS_BLINDAJE =
      "SELECT ROWNUM, NULL AS FECHA_DESBLINDAJE, ESTSOL.TRAESTSOL_FECHCAMBI AS FECHA_BLINDAJE,"
          + " NB.NIVEBLIND_DESCRIPCI AS NIVEL_BLINDAJE"
          + " FROM RUNTPROD.TM_TRACAMBLI TMCB,"
          + " RUNTPROD.GE_TRAMITE TM,"
          + " RUNTPROD.GE_SOLICITUD SOL,"
          + " RUNTPROD.GE_TRAESTSOL ESTSOL,"
          + " RUNTPROD.PA_NIVEBLIND NB,"
          + " RUNTPROD.RA_AUTOMOTOR AUT "
          + " WHERE TMCB.TRACAMBLI_TIPOBLIND_TIPOTRAMI = 'BLINDAJE'"
          + " AND TM.TRAMITE_IDTRAMITE = TMCB.TRACAMBLI_TRAMITE_IDTRAMITE"
          + " AND TM.TRAMITE_ESTATRAMI_NOMBRE = 'APROBADO'"
          + " AND TM.TRAMITE_SOLICITUD_IDENSOLIC = SOL.SOLICITUD_IDENSOLIC"
          + " and SOL.SOLICITUD_IDENSOLIC = ESTSOL.TRAESTSOL_SOLICITUD_IDENSOLIC"
          + " AND ESTSOL.TRAESTSOL_ESTADOSOL_NOMBRE = 'APROBADA'"
          + " AND NB.NIVEBLIND_NOMBRE = TMCB.TRACAMBLI_NIVEBLIND_NOMBRE"
          + " AND SOL.SOLICITUD_PLACA_NUMPLACA = AUT.AUTOMOTOR_PLACA_NUMPLACA"
          + " AND AUT.AUTOMOTOR_PLACA_NUMPLACA = :placa ORDER BY ESTSOL.TRAESTSOL_FECHCAMBI DESC";

  /** Consulta para buscar blindaje migrado por placa */
  public static final String SQL_DATOS_OBTENER_DATOS_BLINDAJE_MIGRADO =
      "SELECT ROWNUM, NULL AS FECHA_DESBLINDAJE,"
          + " BL.BLINDAJE_FECHRESOL AS FECHA_BLINDAJE ,"
          + " NB.NIVEBLIND_DESCRIPCI AS NIVEL_BLINDAJE"
          + " FROM RUNTPROD.RA_BLINDAJE BL,"
          + " RUNTPROD.PA_NIVEBLIND NB ,"
          + " RUNTPROD.GE_EMPRESA EM,"
          + " RUNTPROD.RA_AUTOMOTOR AUT "
          + " WHERE BL.BLINDAJE_NIVEBLIND_NOMBRE = NB.NIVEBLIND_NOMBRE"
          + " AND BL.BLINDAJE_EMPRESA_IDPERSONA = EM.EMPRESA_PERSONA_IDPERSONA(+)"
          + " AND BL.BLINDAJE_TIPOBLIND_NOMBRE ='BLINDAJE'"
          + " AND BL.BLINDAJE_AUTOMOTOR_NROREGVEH = AUT.AUTOMOTOR_NROREGVEH"
          + " AND AUT.AUTOMOTOR_PLACA_NUMPLACA = :placa ORDER BY BL.BLINDAJE_FECHRESOL DESC";

  @Id private int rownum;
  private String nivelBlindaje;
  private Date fechaBlindaje;
  private Date fechaDesblindaje;
}
