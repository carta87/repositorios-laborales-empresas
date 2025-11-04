package co.gov.rnec.srcw.asociararchivorcx.service;

import co.gov.rnec.srcw.asociararchivorcx.view.ArchivoAntecedenteRcxBean;
import co.gov.rnec.srcw.model.DocumentoAntecedente;
import java.util.List;

/**
 * Brinda las operaciones a realizar en el proceso de vinculacion, eliminacion y consulta de un archivo 
 * documento antecedente con un registo civil
 * <p>Fecha de creación: 09/12/2016</p>
 * 
 * <p>Modificacion</p>
 * <p>Se elimina la definicion del metodo {@code cargarGrupoUsuarioService}</p>
 * <p>Jose Polo - 25/10/2018</p>
 * 
 * @author Jaime Aguilar
 */
public interface IArchivoAntecedenteRcx {
    
    /**
     * Busca los registro civiles de acuerdo al conjunto de parametros proporcionado
     * 
     * @param tipoRcx Tipo de registro civil
     * @param tipoGrupoUsuario Tipo grupo usuario
     * @param codOficina Codigo de oficina
     * @return lista de registro civil ordenados por la fecha de creacion
     */
    public List<ArchivoAntecedenteRcxBean> cargarTablaRcxList(String tipoRcx, int tipoGrupoUsuario, String codOficina);
    
    /**
     * Busca los archivod documento antecedente de acuerdo al conjunto de parametros proporcionado
     * 
     * @param tipoRcx Tipo de registro civil
     * @return lista de <code>DocumentoAntecedente</code> 
     */
    public List<DocumentoAntecedente> cargarArchivoTransferidoList(String tipoRcx);
    
    /**
     * Guarda o actualiza el objeto especificado
     * 
     * @param docAntecedente Archivo documento actecedente
     * @return <tt>true</tt> si la operacion es exitosa, de lo contrario <tt>false</tt>
     */
    public boolean guardarActualizarArchivo(DocumentoAntecedente docAntecedente);
    
    /**
     * Elimina el objeto <code>DocumentoAntecedente</code> que coincida con los parametros proporcionado
     * 
     * @param idRcx Identificado del registro civil asociado
     * @param tipoRcx Tipo de registro civil asociado
     * @return <tt>true</tt> si la operacion es exitosa, de lo contrario <tt>false</tt>
     */
    public boolean eliminarArchivoAsociado(int idRcx, String tipoRcx);
    
    /**
     * Busca el objeto <code>DocumentoAntecedente</code> que coincida con los parametros proporcionado
     * 
     * @param idRcx Identificado del registro civil asociado
     * @param tipoRcx Tipo de registro civil asociado
     * @return Un objeto <code>DocumentoAntecedente</code> si la operacion es exitosa
     */
    public DocumentoAntecedente cargarArchivoAsociado(int idRcx, String tipoRcx);
    
    /**
     * Busca el objeto <code>DocumentoAntecedente</code> que coincida con los parametros proporcionado
     * 
     * @param tipoRcx Tipo de registro civil transferido
     * @param codOficina Tipo de registro civil transferido
     * @param codTipoAntecedente Tipo de documento antecedente transferido
     * @return Un objeto <code>DocumentoAntecedente</code> si la operacion es exitosa
     */
    public DocumentoAntecedente cargarArchivoTransferido(String tipoRcx, String codOficina, String codTipoAntecedente);
    
    /**
     * Asocia un documento antecedente con un registro civil
     * 
     * @param docAntecedente
     * @return <tt>true</tt> si la operacion es exitosa, de lo contrario <tt>false</tt>
     */
    public boolean asociarArchivo(DocumentoAntecedente docAntecedente);

}
