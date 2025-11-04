package co.gov.runt.rna.carga.entidades.jpa.entity;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedNativeQuery;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * La clase SolicitudPnvcDespostuladosEntity modela los datos de solicitudes modernizacion
 *
 * @author Carlos Tafur.
 */
@Entity
@NoArgsConstructor
@Getter
@Setter
@NamedNativeQuery(
    name = "SolicitudPnvcDespostuladosEntity.obtenerDespostuladosConSolicitudModernizacion",
    query = SolicitudPnvcDespostuladosEntity.SQL_DATOS,
    resultClass = SolicitudPnvcDespostuladosEntity.class)
public class SolicitudPnvcDespostuladosEntity {
  /** Sentencia sql para obtener los datos de las placas canceladas */
  public static final String SQL_DATOS =
      """
                SELECT
                     ROWNUM,
                     M.SMODERCARG_SOLPROCIUDID AS numero_solicitud,
                     E.ESTADO_NOMBRE AS nombre_estado,
                     SUB.SUBTIPOPROC_CODIGO AS subtipo_proceso_codigo
                     FROM CSWPROC.SM_DESPOSTULADOS D
                     INNER JOIN CSWPROC.SM_SOLMODERCARG M ON (D.SMDESP_SOLPROCIUD IS NOT NULL AND D.SMDESP_SOLPROCIUD = M.SMODERCARG_SOLPROCIUDID)
                     INNER JOIN CSWPROC.SM_PA_ESTADO E ON (E.ESTADO_ID = 1 AND E.ESTADO_ID = M.SMODERCARG_ESTADO)
                     INNER JOIN CSWPROC.SC_SOLPROCIUD SOL ON (SOL.SOLPROCIUD_ID = M.SMODERCARG_SOLPROCIUDID)
                     INNER JOIN CSWPROC.SC_PA_SUBTIPOPROC SUB ON (SUB.SUBTIPOPROC_ID = SOL.SOLPROCIUD_SUBTIPOPROC_ID)
                     WHERE D.SMDESP_ESTADO = 'ACTIVO' AND SUB.SUBTIPOPROC_CODIGO IN('RECON_ECO_CON_TRM_SOAT', 'DESINTF_REPOSC_RECON','RECON_ECO_SIN_TRM_SOAT')
                  """;

  @Id private int rownum;
  private String numeroSolicitud;
  private String nombreEstado;
  private String subtipoProcesoCodigo;
}
