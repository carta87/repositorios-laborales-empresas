package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.DocumentoAntecedente;
import java.util.List;

/**
 * <p>Brinda las operaciones a realizar en el proceso de vinculacion, eliminacion y consulta de un archivo 
 * documento antecedente con un registo civil en la Base de Datos
 * <br>Fecha creación: 09/12/2016</p>
 * 
 * @author Jaime Aguilar
 */
public interface IDocumentoAntecedenteDao {
    
    public boolean guardarActualizar(DocumentoAntecedente docAntecedente);
    
    public boolean eliminar(int idRcx, String tipoRcx);
    
    public DocumentoAntecedente getDocVinculado(int idRcx, String tipoRcx);
    
    public List<DocumentoAntecedente> getDocAntecedenteTrasnferido(String tipoRcx, String codOficina, String codTipoAntecedente);
    
}
