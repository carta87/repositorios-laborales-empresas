package co.gov.runt.rna.carga.validador.jpa.entity;

import javax.persistence.Entity;
import javax.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad que representa consultas nativas que solo retornan un número representando un contador de
 * registros utilizado para validaciones
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class ValidacionContadorEntity {
  @Id private Long contador;
}
