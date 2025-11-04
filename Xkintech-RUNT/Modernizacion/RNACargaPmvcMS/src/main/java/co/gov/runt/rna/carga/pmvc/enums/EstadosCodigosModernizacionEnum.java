package co.gov.runt.rna.carga.pmvc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Enumerador codigos modernizacion
 *
 * @author Samuel giraldo."
 */
@Getter
@AllArgsConstructor
public enum EstadosCodigosModernizacionEnum {
    /** ACEPTADA */
    ACEPTADA("A"),
    /** DESISTIDA */
    DESISTIDA("DES"),
    /** DEVUELTA */
    DEVUELTA("D"),
    /** DISPONIBILIDAD_EXISTENTE */
    DISPONIBILIDAD_EXISTENTE("DE"),
    /** DISPONIBILIDAD_PENDIENTE */
    DISPONIBILIDAD_PENDIENTE("DP"),
    /** INCENTIVO_PAGADO */
    INCENTIVO_PAGADO("IP"),
    /** INCENTIVO_RECONOCIDO */
    INCENTIVO_RECONOCIDO("IR"),
    /** RECHAZADA */
    RECHAZADA("REC"),
    /** REGISTRADA */
    REGISTRADA("REG"),
    /** REGISTRO_INICIAL */
    REGISTRO_INICIAL("RI"),
    /** VENCIDA */
    VENCIDA("V"),
    /** APROBADA */
    APROBADA("AP"),
    /** PENDIENTE_PAGO_CREI */
    PENDIENTE_PAGO_CREI("PPC"),
    /** ASOCIADO */
    ASOCIADO("AS"),
    /** PENDIENTE_VALIDAR_RUT */
    PENDIENTE_VALIDAR_RUT("PENRUT"),;

    private final String codigo;
}
