package co.gov.runt.rna.carga.validador.jpa.repository;

import co.gov.runt.rna.carga.validador.jpa.entity.ValidacionContadorEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Repositorio que contiene todas las operaciones necesarias para gestionar solicitudes de automotor
 * nativo
 *
 * @since 1.0.0
 */
@Repository
public interface AutomotorNativoRepository extends JpaRepository<ValidacionContadorEntity, Long> {
  /**
   * Consultar que exista la placa en la solicitud
   *
   * @param placa Placa presente en la solicitud
   * @return Placa
   */
  @Query(
      value =
          """
            SELECT COUNT(DISTINCT PROPIETAR_AUTOMOTOR_NOREGVEHI)
            FROM RUNTPROD.RA_AUTOMOTOR AU,
            RUNTPROD.TR_PROPIETAR PRO
            WHERE AU.AUTOMOTOR_NROREGVEH = PRO.PROPIETAR_AUTOMOTOR_NOREGVEHI
            AND PROPIETAR_ESTADO_NOMBRE = 'ACTIVO'
            AND AU.AUTOMOTOR_PLACA_NUMPLACA =:placa
           """,
      nativeQuery = true)
  String validarExisteProp(String placa);

  /**
   * Consultar datos de la solicitud
   *
   * @param placa Placa presente en la solicitud
   * @param tipoDoc Tipo de documento
   * @param numDoc Numero de documento
   * @return Placa, tipoDoc, NumDoc
   */
  @Query(
      value =
          """
    SELECT COUNT(DISTINCT PROPIETAR_AUTOMOTOR_NOREGVEHI)
    FROM RUNTPROD.RA_AUTOMOTOR AU,
    RUNTPROD.TR_PROPIETAR PRO,
    RUNTPROD.TR_PERSONA PER
    WHERE AU.AUTOMOTOR_NROREGVEH = PRO.PROPIETAR_AUTOMOTOR_NOREGVEHI
    AND PER.PERSONA_IDPERSONA = PRO.PROPIETAR_PERSONA_IDPERSONA
    AND PROPIETAR_ESTADO_NOMBRE = 'ACTIVO'
    AND AU.AUTOMOTOR_PLACA_NUMPLACA = :placa
    AND PER.PERSONA_TIPOIDENT_IDTIPDOC = :tipoDoc
    AND PER.PERSONA_NRODOCUME = :numDoc
    """,
      nativeQuery = true)
  String validarPerteneceProp(String placa, String tipoDoc, String numDoc);

  /**
   * Consultar estado del vehículo
   *
   * @param placa Placa presente en la solicitud
   * @return conteo coincidencias
   */
  @Query(
      value =
          """
                SELECT COUNT(AU.AUTOMOTOR_NROREGVEH)
                FROM RUNTPROD.RA_AUTOMOTOR AU
                WHERE AU.AUTOMOTOR_PLACA_NUMPLACA = :placa
                  AND AU.AUTOMOTOR_ESTAVEHIC_NOMBRE = 'ACTIVO'
                """,
      nativeQuery = true)
  String validarEstadoVehiculo(String placa);

  /**
   * Consultar estado actual del vehículo
   *
   * @param placa Placa presente en la solicitud
   * @return nombre del estado actual
   */
  @Query(
      value =
          """
                SELECT AUTOMOTOR_ESTAVEHIC_NOMBRE
                FROM RUNTPROD.RA_AUTOMOTOR
                WHERE AUTOMOTOR_PLACA_NUMPLACA = :placa
                """,
      nativeQuery = true)
  String obtenerEstadoVehiculo(String placa);

  /**
   * Metodo para validar Modalidad
   *
   * @param placa Placa del vehiculo
   * @param valor Valor
   * @return String con informacion solicitada
   */
  @Query(
      value =
          """
SELECT COUNT(*) FROM RUNTPROD.RA_AUTOMOTOR WHERE AUTOMOTOR_PLACA_NUMPLACA = :placa AND AUTOMOTOR_MODASERVI_IDEMODSER IN (:valor)
""",
      nativeQuery = true)
  String validaModalidad(String placa, String valor);

  /**
   * Metodo para validar servicio carga exceptuada
   *
   * @param placa Placa del vehiculo
   * @return String con informacion solicitada
   */
  @Query(
      value =
          """
SELECT COUNT(DISTINCT AUTOMOTOR_PLACA_NUMPLACA) FROM RUNTPROD.RA_AUTOMOTOR WHERE AUTOMOTOR_PLACA_NUMPLACA = :placa AND AUTOMOTOR_TIPOSERVI_IDETIPSER IN (1,2)
""",
      nativeQuery = true)
  String validaServicioCargExcepT(String placa);

  /**
   * Metodo para validar propiedada del automotor
   *
   * @param idPersona idPropietario
   * @return String con informacion solicitada
   */
  @Query(
      value =
          """
SELECT COUNT(DISTINCT PRO.PROPIETAR_AUTOMOTOR_NOREGVEHI) FROM RUNTPROD.RA_AUTOMOTOR AU,RUNTPROD.TR_PROPIETAR PRO
WHERE AU.AUTOMOTOR_NROREGVEH = PRO.PROPIETAR_AUTOMOTOR_NOREGVEHI
AND PRO.PROPIETAR_PERSONA_IDPERSONA = :idPersona
AND PRO.PROPIETAR_ESTADO_NOMBRE = 'ACTIVO'
AND AU.AUTOMOTOR_TIPOSERVI_IDETIPSER = 2
AND REGEXP_LIKE(AU.AUTOMOTOR_PLACA_NUMPLACA, '[A-Z]{3}[0-9]{3}')
AND LENGTH(AU.AUTOMOTOR_PLACA_NUMPLACA) < 7
AND AU.AUTOMOTOR_ESTAVEHIC_NOMBRE IN ('INCONSISTENTE','ACTIVO','INACTIVO')
AND (AU.AUTOMOTOR_MODASERVI_IDEMODSER =1
OR AU.AUTOMOTOR_MODASERVI_IDEMODSER IS NULL)
AND AU.AUTOMOTOR_CLASVEHIC_IDCLASE IN (SELECT CLAGRUMOD_CLASVEHIC_IDCLASE FROM CSWPROC.PA_CLAGRUMOD CLA WHERE CLA.CLAGRUMOD_GRUMODEMP_IDENTIFIC IN (1,2,3))
""",
      nativeQuery = true)
  String validaMaxPropiedad(String idPersona);

  /**
   * Metodo para consultar propietarios activos de un vehiculo
   *
   * @param placa Placa del vehiculo
   * @return String con informacion solicitada
   */
  @Query(
      value =
          """
  SELECT DISTINCT TO_CHAR(PRO.PROPIETAR_PERSONA_IDPERSONA) FROM RUNTPROD.RA_AUTOMOTOR AU,RUNTPROD.TR_PROPIETAR PRO
  WHERE AU.AUTOMOTOR_NROREGVEH = PRO.PROPIETAR_AUTOMOTOR_NOREGVEHI
  AND PRO.PROPIETAR_ESTADO_NOMBRE = 'ACTIVO'
  AND AU.AUTOMOTOR_PLACA_NUMPLACA = :placa
""",
      nativeQuery = true)
  List<String> consultarPropActivos(String placa);

  /**
   * Metodo para contar número de tarjetas de operación por placa y fecha
   *
   * @param placa del vehiculo
   * @return conteo
   */
  @Query(
      value =
          """
                          SELECT COUNT(DISTINCT TAR.TARJOPERA_AUTOMOTOR_NUMREGVEH)
                          FROM RUNTPROD.EV_TARJOPERA TAR,
                          RUNTPROD.RA_AUTOMOTOR AU
                          WHERE AU.AUTOMOTOR_NROREGVEH = TAR.TARJOPERA_AUTOMOTOR_NUMREGVEH
                          AND TAR.TARJOPERA_FECHEXPED < SYSDATE
                          AND TAR.TARJOPERA_FECHVENCI > SYSDATE - :diasValido
                          AND AU.AUTOMOTOR_PLACA_NUMPLACA = :placa
                          """,
      nativeQuery = true)
  String consultarTotalTOPorPlaca(String placa, Integer diasValido);

  /**
   * Método para contar número de registros de vehículo por placa y tipo de servicio
   *
   * @param placa del vehiculo
   * @return conteo
   */
  @Query(
      value =
          """
                          SELECT COUNT(AU.AUTOMOTOR_NROREGVEH)
                          FROM RUNTPROD.RA_AUTOMOTOR AU
                          WHERE AU.AUTOMOTOR_PLACA_NUMPLACA = :placa
                          AND AU.AUTOMOTOR_TIPOSERVI_IDETIPSER = 2
                          """,
      nativeQuery = true)
  String validarTipoServicio(String placa);

  /**
   * Método para contar número de registros de vehículo por placa y modalidad de servicio
   *
   * @param placa del vehiculo
   * @return conteo
   */
  @Query(
      value =
          """
                          SELECT COUNT(AU.AUTOMOTOR_NROREGVEH)
                          FROM RUNTPROD.RA_AUTOMOTOR AU
                          WHERE AU.AUTOMOTOR_PLACA_NUMPLACA = :placa
                          AND AU.AUTOMOTOR_MODASERVI_IDEMODSER IN (1,3)
                          """,
      nativeQuery = true)
  String validarModalidadServicio(String placa);

  /**
   * Método para contar número de registros de vehículo por clase, grupo y placa
   *
   * @param placa del vehiculo
   * @return conteo
   */
  @Query(
      value =
          """
                          SELECT COUNT(DISTINCT CLAGRUMOD_CLASVEHIC_IDCLASE)
                          FROM RUNTPROD.RA_AUTOMOTOR AU, CSWPROC.PA_CLAGRUMOD CLA
                          WHERE AU.AUTOMOTOR_CLASVEHIC_IDCLASE = CLA.CLAGRUMOD_CLASVEHIC_IDCLASE
                          AND CLA.CLAGRUMOD_GRUMODEMP_IDENTIFIC IN (1,2,3)
                          AND AU.AUTOMOTOR_PLACA_NUMPLACA = :placa
                          """,
      nativeQuery = true)
  String validarClaseGrupo(String placa);

  /**
   * Metodo para obtener los propietarios activos de una placa (solo trae idPersona)
   *
   * @param placa placa del automotor
   * @return listado de propietarios
   */
  @Query(
      value =
          """
                  SELECT DISTINCT TO_CHAR(PRO.PROPIETAR_PERSONA_IDPERSONA)
                  FROM RUNTPROD.RA_AUTOMOTOR AU,RUNTPROD.TR_PROPIETAR PRO
                  WHERE AU.AUTOMOTOR_NROREGVEH = PRO.PROPIETAR_AUTOMOTOR_NOREGVEHI
                  AND PRO.PROPIETAR_ESTADO_NOMBRE = 'ACTIVO'
                  AND AU.AUTOMOTOR_PLACA_NUMPLACA =:placa
                  """,
      nativeQuery = true)
  List<String> obtenerPropietariosActivos(String placa);

  /**
   * Metodo para validar si un vehiculo posee otras solicitudes
   *
   * @param placa placa del vehiculo
   * @param idSolicitud id de la solicitud
   * @return Conteo de Solicitudes
   */
  @Query(
      value =
          """
                  SELECT COUNT(DISTINCT SOLPROCIUD_PLACA)
                  FROM CSWPROC.SC_SOLPROCIUD
                  WHERE SOLPROCIUD_TIPOPROCESO_ID = 12
                  AND SOLPROCIUD_PLACA =:placa
                  AND SOLPROCIUD_ID !=:idSolicitud
                  AND SOLPROCIUD_SUBTIPOPROC_ID IN (11,14,13)
                  AND SOLPROCIUD_ESTADO NOT IN ('RECHAZADA','VENCIDA','DESISTIDA')

                  """,
      nativeQuery = true)
  String validarOtrasSolicitudes(String placa, String idSolicitud);

  @Query(
      value =
          """
                SELECT COUNT(DISTINCT SOL.SOLPROCIUD_ID)
                FROM CSWPROC.SC_SOLPROCIUD SOL,RUNTPROD.TR_PERSONA PER,CSWPROC.SC_PERSONA SCPER
                WHERE SOL.SOLPROCIUD_PERSONA_ID=SCPER.PERSONA_ID
                AND PER.PERSONA_TIPOIDENT_IDTIPDOC = SCPER.PERSONA_TIPODOC
                AND PER.PERSONA_NRODOCUME = SCPER.PERSONA_NUMDOC
                AND PER.PERSONA_IDPERSONA =:idPersona
                AND SOL.SOLPROCIUD_TIPOPROCESO_ID = 12
                AND SOL.SOLPROCIUD_SUBTIPOPROC_ID IN (11,14)
                AND SOL.SOLPROCIUD_ESTADO NOT IN ('DESISTIDA','RECHAZADA','VENCIDA')
                """,
      nativeQuery = true)
  String cantidadMaxBeneficios(String idPersona);

  @Query(
      value =
          """
                  SELECT COUNT(DISTINCT PRO.PROPIETAR_AUTOMOTOR_NOREGVEHI)
                              FROM RUNTPROD.RA_AUTOMOTOR AU,RUNTPROD.TR_PROPIETAR PRO
                              WHERE AU.AUTOMOTOR_NROREGVEH = PRO.PROPIETAR_AUTOMOTOR_NOREGVEHI
                              AND PRO.PROPIETAR_PERSONA_IDPERSONA =:idProp
                              AND PRO.PROPIETAR_ESTADO_NOMBRE = 'ACTIVO'
                              AND AU.AUTOMOTOR_TIPOSERVI_IDETIPSER = 2
                              AND REGEXP_LIKE(AU.AUTOMOTOR_PLACA_NUMPLACA, '[A-Z]{3}[0-9]{3}')
                              AND (AU.AUTOMOTOR_ESTAVEHIC_NOMBRE IN ('INCONSISTENTE','ACTIVO','INACTIVO'))
                              AND AU.AUTOMOTOR_CLASVEHIC_IDCLASE IN (SELECT CLAGRUMOD_CLASVEHIC_IDCLASE
                              FROM CSWPROC.PA_CLAGRUMOD CLA
                              WHERE CLA.CLAGRUMOD_GRUMODEMP_IDENTIFIC IN (1,2,3));
                  """,
      nativeQuery = true)
  String validarMaxVehiculosCREIPasajerosMatriculaCancelada(String idProp);

  /**
   * CUR01339 - Validar estado del vehiculo matricula cancelada
   *
   * @param placa del vehiculo
   * @return conteo
   */
  @Query(
      value =
          """
                  SELECT COUNT(AU.AUTOMOTOR_NROREGVEH) FROM RUNTPROD.RA_AUTOMOTOR AU
                  WHERE AU.AUTOMOTOR_MOTIVO_NOMBRE = 'DESINTEGRACION_FISICA_TOTAL' AND AU.AUTOMOTOR_ESTAVEHIC_NOMBRE = 'CANCELADO'
                  AND AU.AUTOMOTOR_PLACA_NUMPLACA =  :placa
                  """,
      nativeQuery = true)
  String validarEstadoVehiculoCancelada(String placa);
}
