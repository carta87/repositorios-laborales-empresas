package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.util.Date;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedNativeQuery;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** La clase PlacasCanceladasEntity modela los datos de las placas canceladas */
@Entity
@NoArgsConstructor
@Getter
@Setter
@NamedNativeQuery(
    name = "PlacasCanceladasEntity.obtenerPlacasCanceladas",
    query = PlacasCanceladasEntity.SQL_DATOS,
    resultClass = PlacasCanceladasEntity.class)
public class PlacasCanceladasEntity {

  /** Sentencia sql para obtener los datos de las placas canceladas */
  public static final String SQL_DATOS =
      """
                        SELECT
                                       ROWNUM,
                                       SOL.SMODERCARG_ID         as id_solmodercarg,
                                       C.CERLICTRA_NROCERTIF     as numero_certificado,
                                       MOT.MOTIVO_DESCRIPCI as motivo_cancelacion,
                                       C.CERLICTRA_FECHEXPED    as fecha_expedicion,
                                       AU.AUTOMOTOR_PLACA_NUMPLACA as placa,
                                       EMP.EMPRESA_RAZOSOCIA as nombre_empresa,
                                       AU.AUTOMOTOR_NROREGVEH as numero_registro_vehicular,
                                       AU.AUTOMOTOR_MOTIVO_NOMBRE as motivo_cancelacion_nombre
                                FROM RUNTPROD.CE_CERLICTRA C
                                         JOIN RUNTPROD.GE_SOLICITUD S ON C.CERLICTRA_SOLICITUD_IDENSOLIC = S.SOLICITUD_IDENSOLIC
                                         JOIN RUNTPROD.RA_AUTOMOTOR AU ON S.SOLICITUD_PLACA_NUMPLACA = AU.AUTOMOTOR_PLACA_NUMPLACA
                                         JOIN CSWPROC.SM_SOLMODERCARG SOL ON SOL.SMODERCARG_NROREGVEH = AU.AUTOMOTOR_NROREGVEH
                                         LEFT JOIN CSWPROC.SM_RA_CERCUMREQ SMC ON SMC.CERCUMREQ_SMODERCARG_ID = SOL.SMODERCARG_ID
                                         JOIN RUNTPROD.GE_AUTOTRANS AT ON AT.AUTOTRANS_IDAUTTRA = C.CERLICTRA_AUTOTRANS_IDAUTTRA
                                         JOIN RUNTPROD.GE_EMPRESA EMP ON EMP.EMPRESA_PERSONA_IDPERSONA = AT.AUTOTRANS_EMPRESA_PERSONA
                                         JOIN RUNTPROD.PA_MOTIVO MOT ON MOT.MOTIVO_NOMBRE = AU.AUTOMOTOR_MOTIVO_NOMBRE
                                WHERE
                                AU.AUTOMOTOR_ESTAVEHIC_NOMBRE = 'CANCELADO'
                                AND AU.AUTOMOTOR_MOTIVO_NOMBRE in ('DESINTEGRACION_FISICA_TOTAL_RECONOCI_ECONO', 'DESINTEGRACION_FISICA_TOTAL_REPOSI_RECONOCI_ECONO', 'DESINTEGRACION_FISICA_TOTAL_REPOSICION', 'DESINT_FIS_DESTRUC_TOT_PERD_TOT_ACCID_TRANS_REPOS','DESIN_FIS_DEST_TOT_PERD_TOT_CAS_FORT_FUER_MAY_REPO')
                                AND SOL.SMODERCARG_ESTADO = 12 AND (SOL.SMODERCARG_NOTIFPLACACANCEL is null or SOL.SMODERCARG_NOTIFPLACACANCEL = 0)
                  """;

  @Id private int rownum;
  private Long idSolmodercarg;
  private String numeroCertificado;
  private String motivoCancelacion;
  private Date fechaExpedicion;
  private String placa;
  private String nombreEmpresa;
  private Long numeroRegistroVehicular;
  private String motivoCancelacionNombre;
}
