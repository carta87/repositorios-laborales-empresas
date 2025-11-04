package co.gov.runt.rna.carga.validador.utilities;

import java.util.List;

/**
 * Clase donde se definen las constantes que se van a utilizar en la lógica y peticiones del
 * aplicativo web.
 *
 * @since 1.0.0
 */
public final class ConstantesValidador {

  /** Formato de fecha simple */
  public static final String FORMATO_FECHA_SIMPLE = "dd/MM/yy";

  /** Mensaje registro o actualizacion satisfactoria */
  public static final String MSJ_REGISTRO_EXITOSO = "Registro/Actualizacion completa";

  /** Mensaje registro o actualizacion fallida */
  public static final String MSJ_REGISTRO_FALLIDO = "Registro/Actualizacion fallida";

  /** Constantes de la aplicación */
  private ConstantesValidador() {
    throw new IllegalStateException("Clase de constantes");
  }

  /** Mensaje de error de campos obligatorios */
  public static final String MSJ_ERROR_CAMPOS_OBLIGATORIOS =
      "No se recibieron campos obligatorios.";

  /** Mensaje validacion exitosa */
  public static final String MSJ_VALIDACION_EXITOSA = "Validacion exitosa";

  /** Mensaje general al generarse error en algun metodo de validacion */
  public static final String MSJ_ERROR_GENERAL = "Error general en ServiciosPNVC";
  /** Mensaje que se genera al no encontrar una solicitud de acuerdo a parametros de busqueda */
  public static final String MSJ_NO_ENCUENTRA_PNVC_SOLICITUD =
      "No se encuentra el tipo de PNVC por la solicitud: ";

  /** Mensaje de respuesta si no se encuentra la solicitud en el sistema. */
  public static final String MSJ_VAL_SOLICITUD =
      "La solicitud {0} no se encuentra registrada en el sistema";

  /** Constante para estado ACTIVO */
  public static final String MSJ_ESTADO_ACTIVO = "ACTIVO";

  /** Constante para estado INCONSISTENTE */
  public static final String MSJ_ESTADO_INCONSISTENTE = "INCONSISTENTE";

  /** Constante para estado CANCELADO */
  public static final String MSJ_ESTADO_CANCELADO = "CANCELADO";

  /** Constante para estado INACTIVO */
  public static final String MSJ_ESTADO_INACTIVO = "INACTIVO";

  /** Constante para estado REGISTRADO */
  public static final String MSJ_ESTADO_REGISTRADO = "REGISTRADO";

  /** Mensaje que se genera cuando no hay solicitudes crei exclusión */
  public static final String MSJ_NO_HAY_CREI_EXCLUSION = "No hay solicitudes crei exclusion";

  /** Mensaje no se encuentra vehiculo relacionado con un aplaca dada */
  public static final String MSJ_NO_ENCUENTRA_VEHICULO_PLACA =
      "No se encuentra el vehículo con placa: {0}";

  /** Mensaje el vehiculo no pertenece al tipo de servicio público o particular */
  public static final String MSJ_NO_SERVICIO_PUBLICO_O_PARTICULAR =
      "El vehículo no tiene un tipo de servicio público o particular";

  /** Constante Tipo de servicio CARGA */
  public static final String CARGA = "CARGA";

  /** Constante para Validacion Caracteristicas Fallida */
  public static final String MSJ_VALIDACION_CARACTERISTICAS_FALLIDA =
      "Validacion de caracteristicas basicas fallida, el automotor no cuenta con marca, linea o"
          + " clase";

  /** Constante Tipo de servicio PASAJEROS */
  public static final String PASAJEROS = "PASAJEROS";

  /** Mensaje de error general de validaciones de modernizacion */
  public static final String MSJ_ERROR_GENERAL_VALIDACIONES_MODERNIZACION =
      "Error general en Servicios Modernizacion";

  /** No se encontró la solicitud {0} */
  public static final String ERROR_NO_SOLICITUD = "No se encontró la solicitud {0}";
  /** Propietario Inactivo * */
  public static final String CONSULTA_PROPIETARIO_INACTIVO =
      "Uno de los propietarios del vehiculo a desintegrar no se enuentra en estado activo";

  /** Constante estado vehiculo propietario */
  public static final String CONST_ESTA_VEH_VAL_PROP = "ESTA_VEH_VAL_PROP";

  /** Enum codigos de respuesta servicios */
  public enum CodigoRespuesta {
    /** FALLIDO */
    FALLIDO,
    /** EXITOSO */
    EXITOSO
  }

  /** Grupo de constantes para normalizacion */
  public static final String CONSTANTES_GRUPO_NORMALIZACION = "NORMALIZACION";

  /** CONSTANTES_GRUPO para modernizacion */
  public static final String CONSTANTES_GRUPO_MODERNIZACION = "MODERNIZACION";

  /** DIAS_ANTIGUEDAD_PROPIETARIO para modernizacion */
  public static final String DIAS_ANTIGUEDAD_PROPIETARIO = "DIAS_ANTIGUEDAD_PROPIETARIO_VEHICULO_POSTULACION";

  /** Rangos de fechas matricula 2005 */
  public static final String CONST_RANGO_FECHA_MAT_INI = "RANGO_INICIO_VAL_MATRICULA_INICIAL";

  /** Rangos de fechas matricula 2015 */
  public static final String CONST_RANGO_FECHA_MAT_FIN = "RANGO_FIN_VAL_MATRICULA_INICIAL";

  /** Fecha cancelacion */
  public static final String CONST_FECHA_CANCELACION = "CONST_FECHA_CANCELACION";

  /** Error en validacion rago de fechas */
  public static final String MSJ_ERROR_RANGO_MATRICULAS =
      "El vehículo consultado NO se encuentra matriculado dentro del rango de años 2005-2015 ";

  /** Indica que un Automotor es reposicion */
  public static final String CONSTANTE_REPOSICION_AFIRMATIVO = "S";

  /** Indica que un Automotor NO es reposicion */
  public static final String CONSTANTE_REPOSICION_NEGATIVO = "N";

  /** Nombre de parametro para indicar desintegracion por perdida total */
  public static final String CONSTANTE_ESTADO_CANCELADO_MOT_RECHAZO_DESTRU_ACCI_REPO =
      "DESINT_FIS_DESTRUC_TOT_PERD_TOT_ACCID_TRANS_REPO";

  /** Nombre de parametro para indicar desintegracion por perdida total por accidente */
  public static final String CONSTANTE_ESTADO_CANCELADO_MOT_RECHAZO_DESTRU_FUER_MAYOR_REPO =
      "DESINT_FIS_DEST_TOT_PER_TOT_CAS_FORT_FUER_MAY_REPO";

  /** Nombre de parametro para indicar desintegracion por perdida total por caso fortuito */
  public static final String CONSTANTE_ESTADO_CANCELADO_MOT_RECHAZO_DESTRU_REPO =
      "DESINTEGRACION_FISICA_TOTAL_REPOSICION";

  /** Nombre de parametro para indicar desintegracion hurto */
  public static final String CONSTANTE_ESTADO_CANCELADO_MOT_RECHAZO_DESTRU_HURTO =
      "REPOSICION_HURTO";

  /** caso de uso validacion si el vehiculo es apto para normalizacion CCR */
  public static final String CUR01176 = "CUR01176";

  /** Mensaje cuando no se han registrado modivos de cancelación */
  public static final String NO_TIENE_MOTIVOS_CANCELACION =
      "EL automotor NO tiene motivos de cancelacion";

  /** Mensaje cuando el estado del automotor es diferente a Cancelado */
  public static final String ESTADO_DIFERENTE_CANCELADO =
      "El estado del automotor es diferente de CANCELADO";

  /**
   * Mensaje cuando no se encuentra un registro en la tabla RA_MOTSEDASO: motin, sedicion,
   * incineracion o asonada de vehiculos de carga
   */
  public static final String NO_HAY_DATOS_MOTIN = "No se encuentran datos en RA_MOTSEDASO";

  /** Constante CANCELADO */
  public static final String CONSTANTE_ESTADO_CANCELADO_AUTOMOTOR = "CANCELADO";

  /** Mensaje fecha no valida para marcar como CCR */
  public static final String MSJ_CCR_FEHCA_CANCELACION =
      "Fecha de hechos menor a la autorizada por el proceso";

  /** Mensjae cuando no se encuentran asociados datos de accidente a un automotor */
  public static final String NO_HAY_DATOS_ACCIDENTE = "No se encuentran datos en RI_AUTOINVOL";

  /** Mensaje Vehiculo marcado como repuesto */
  public static final String MSJ_MARCADO_REPUESTO =
      "El vehículo se encuentra marcado como repuesto";

  /** Mensaje Vehiculo marcado como hurtado */
  public static final String MSJ_CCR_HURTO =
      "El vehículo no se encuentra permitido para el proceso de normalización por CCR, ya que el"
          + " vehículo no se encuentra marcado por hurto por el Ministerio de Transporte para las"
          + " fechas establecidas.";

  /** Mensaje la solicitud no existe */
  public static final String MSJ_NO_EXISTE_SOLICITUD = "La solicitud no existe";

  /** Mensaje existe mas de una solicitud */
  public static final String MSJ_EXISTE_MAS_DE_UNA_SOLICITUD =
      "Existe más de una solicitud con placa ";

  /** SIN_LINEA_LIST */
  public static final List<String> SIN_LINEA_LIST = List.of("");

  /** SIN_MARCA_LIST */
  public static final List<String> SIN_MARCA_LIST = List.of("SIN MARCA");

  /** SIN_CLASE_LIST */
  public static final List<String> SIN_CLASE_LIST = List.of("SIN CLASE");

  /** Constatente Tipo de servicio INVC */
  public static final String MSJ_NO_ENCUENTRA_INVC_SOLICITUD =
      "No se encuentra el tipo de INVC por la solicitud: ";

  /** Constatente no se encuentra vin del vehiculo INVC */
  public static final String MSJ_NO_ENCUENTRA_VEHICULO_VIN =
      "No se encuentra el vehiculo con vin: {}";

  /** INVC_CONSTANTE_MODALIDAD_SERVICIO */
  public static final String INVC_CONSTANTE_MODALIDAD_SERVICIO =
      "INVC_CONSTANTE_MODALIDAD_SERVICIO";

  /** GRUPO_INVC */
  public static final String GRUPO_INVC = "INVC";

  /** Constante postulacion */
  public static final String CONSTANTES_GRUPO_POSTULACION = "POSTULACION";

  /** Constante validar blindaje postulacion */
  public static final String CONST_NOMB_VALIDAR_BLINDAJE_POSTULACION =
      "VALIDAR_BLINDAJE_POSTULACION";

  /** MSJ_PLACA_ASOCIADA */
  public static final String MSJ_PLACA_ASOCIADA =
      "La placa ya se encuentra asociada a la solicitud {0}";

  /** Mensaje de respuesta CUR0574-Validar tipo de servicio del vehículo */
  public static final String MSJ_NO_ENCUENTRA_PMVC_SOLICITUD =
      "No se encuentra el tipo de PMVC por la solicitud: ";

  /** Mensaje de respuesta si la solicitud no tiene placa registrada. */
  public static final String MSJ_VAL_PLACA = "La solicitud {0} no tiene placa registrada.";
  /** Mensaje de respuesta si la solicitud de Modernizacion no esta en estado APROBADA */
  public static final String MSJ_VAL_DESINTEGRACION =
      "El vehiculo no cuenta con una solicitud de Modernización en estado APROBADA";

  /** Constante fecha de inicio para validar pago caucion por capacidad de carga */
  public static final String FECHAINICIO_VALIDA_CAUCION = "FECHAINICIO_VALIDA_CAUCION";

  /** Constante fecha fin para validar pago caucion por capacidad de carga */
  public static final String FECHAFIN_VALIDA_CAUCION = "FECHAFIN_VALIDA_CAUCION";

  /** Item capacidad de carga FTH */
  public static final Long FTH_ITEM_CAPACIDAD_CARGA = 52L;

  /** Item ejes FTH */
  public static final Long FTH_ITEM_EJES = 110L;

  /** Mensaje de error por número de ejes */
  public static final String PNVC_MJS_ERROR_INFOTEC_EJES =
      "Señor usuario, no se encuentra registro de información de número de ejes en el sistema, por"
          + " favor dirigirse al Organismo de Transito correspondiente y solucionar el"
          + " inconveniente";

  /** Mensaje de error por configuracion de ejes y clase de vehículo */
  public static final String PNVC_MJS_ERROR_CLASE_VEHICULO =
      "Señor usuario la configuración de ejes y clase de la placa {0} no se encuentra en lo"
          + " parametrizado";

  /** Mensaje de error por configuracion de ejes y clase de vehículo */
  public static final String MJS_ERROR_CONSTANTE =
      "La constante {0} no se encuentra parametrizada en el sistema";

  /**
   * Mensaje de respuesta si no se obtienen valores de RTM en CUR01105 - Validar vigencia RTM para
   * PMVC.
   */
  public static final String MSJ_VALORES_RTM_NULL =
      "No se obtienen valores de RTM en los rangos de fechas indicadas";

  /** Mensaje de respuesta CUR01105 - Validar vigencia RTM para PMVC. */
  public static final String MSJ_SUMATORIA_MENOR_Y_NO_RECONOCIMIENTO_ECON =
      "La sumatoria de los valores de RTM es menor al parámetro {0} y el tipo de modernización no"
          + " corresponde a Reconocimiento económico sin RTM y SOAT";

  /** TIPO_TRANSFORM_CAMBIO_CARROCERIA */
  public static final String TIPO_TRANSFORM_CAMBIO_CARROCERIA = "CAMBIO CARROCERIA";

  /** VALOR_SI */
  public static final String VALOR_SI = "SI";

  /** ESTADO_IVA_CREI_CARGA_EXCEPTUADA */
  public static final String ESTADO_IVA_CREI_CARGA_EXCEPTUADA = "ESTADO_IVA_CREI_CARGA_EXCEPTUADA";
  /** MODALIDAD_IVA_CREI_CARGA_EXCEPTUADA */
  public static final String MODALIDAD_IVA_CREI_CARGA_EXCEPTUADA =
      "MODALIDAD_IVA_CREI_CARGA_EXCEPTUADA";
  /** ESTADO APROBADO */
  public static final String APROBADO = "APROBADO";

  /** CANTIDAD_DIAS_ANTERIORES_PARA_VALIDAR_TO */
  public static final String CANTIDAD_DIAS_ANTERIORES_PARA_VALIDAR_TO =
      "CANTIDAD_DIAS_ANTERIORES_PARA_VALIDAR_TO";

  /** VAR_VALIDACION_EXITOSA */
  public static final String VAR_VALIDACION_EXITOSA = "1";

  /** Mensaje automotor sin TO */
  public static final String MSJ_AUT_SIN_TO =
      "El automotor con placas {0} no tiene información de tarjeta de operación en la bases de"
          + " datos RUNT.";

  /** MAX_VEHICULOS_PROP_IVA_CREI */
  public static final String MAX_VEHICULOS_PROP_IVA_CREI = "MAX_VEHICULOS_PROP_IVA_CREI";

  /** MAX_BENEFICIOS_IVA_CREI */
  public static final String MAX_BENEFICIOS_IVA_CREI = "MAX_BENEFICIOS_IVA_CREI";

  /** MAX_VEHICULOS_PROP_IVA_CREI_PASAJEROS */
  public static final String MAX_VEHICULOS_PROP_IVA_CREI_PASAJEROS =
      "MAX_VEHICULOS_PROP_IVA_CREI_PASAJEROS";

  /** NO_VALIDO */
  public static final String NO_VALIDO = "NV";

  /** NO_EXISTE */
  public static final String NO_EXISTE = "NE";

  /** ENCONTRADO */
  public static final String ENCONTRADO = "OK";

  /** VALIDACION_RUT_DIAN  */
  public static final String VALIDACION_RUT_DIAN = "VALIDACION_RUT_DIAN";

  /** Estados retorno servicio Dian */
  public static final String ERROR_WS = "ES";

  /** ERROR_INT */
  public static final String ERROR_INT = "EI";

  /** ERROR_VALIDACION */
  public static final String ERROR_VALIDACION = "Error validacion";
}
