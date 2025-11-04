package co.gov.runt.rna.carga.validador.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Subtipos de proceso para modernizacion
 *
 * @author Carlos Tafur
 */
@Getter
@AllArgsConstructor
public enum SubtiposProcesoPmvcEnum {

  /** RECON_ECO_CON_TRM_SOAT */
  RECON_ECO_CON_TRM_SOAT("RECON_ECO_CON_TRM_SOAT"),
  /** DESINTF_REPOSC_RECON */
  DESINTF_REPOSC_RECON("DESINTF_REPOSC_RECON"),
  /** RECON_ECO_SIN_TRM_SOAT */
  RECON_ECO_SIN_TRM_SOAT("RECON_ECO_SIN_TRM_SOAT"),
  /** DESINTF_REPO */
  DESINTF_REPO("DESINTF_REPO"),
  /** DESINTF_DESTR_PERD_ACC */
  DESINTF_DESTR_PERD_ACC("DESINTF_DESTR_PERD_ACC"),
  /** DESINTF_DESTR_PERD */
  DESINTF_DESTR_PERD("DESINTF_DESTR_PERD"),
  /** REPO_HURTO */
  REPO_HURTO("REPO_HURTO");

  private final String id;
}
