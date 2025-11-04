package co.gov.runt.rna.carga.pmvc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Enumerador Codigos coordinar
 *
 * @author Kevin Hernandez
 */
@Getter
@AllArgsConstructor
public enum CodigosCoordinarPmvcEnum {
  /** Coordinar validaciones transversales PMVC */
  COOR_TRANS_SOL_PMVC(565),

  /** Coordinar validaciones alternativa 3 PMVC */
  COOR_RE_SIN_RTMSOAT(1113),

  /** Coordinar validaciones alternativa 1 PMVC */
  COOR_RE_CON_RTMSOAT(566),

  /** Coordinar validaciones alternativa 4 PMVC */
  COOR_FINES_REPOSICION(1114),

  /** Coordinar validaciones alternativa 6 PMVC */
  COOR_DESTRUC_TOTAL_O_PERDIDA(1115),

  /** Coordinar validaciones alternativa 2 PMVC */
  COOR_VAL_REPO_RECO(567),

  /** Coordinar validaciones alternativa 5 PMVC */
  COOR_DEST_TOTAL_REPO(568),

  /** Coordinar validaciones alternativa 7 PMVC */
  COOR_REPO_HURTO(1145),

  /** Coordinar validaciones CREI */
  COOR_VAL_IVA_CREI(1150);

  private final Integer codigo;
}
