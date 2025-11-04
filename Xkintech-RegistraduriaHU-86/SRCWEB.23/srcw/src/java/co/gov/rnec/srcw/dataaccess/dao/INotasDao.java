package co.gov.rnec.srcw.dataaccess.dao;

import java.util.List;

import co.gov.rnec.srcw.model.Notas;

/**
 *
 * @author Mauricio Tascon
 */
public interface INotasDao {

    public List<Notas> obtenerNotasPorTipoDocAntecedente(String tipoDocAntecedente, String tipoRC, String tipoEventoRCx);
}
