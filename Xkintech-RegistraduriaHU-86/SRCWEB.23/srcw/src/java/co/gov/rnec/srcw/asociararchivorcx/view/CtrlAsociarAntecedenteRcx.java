/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.asociararchivorcx.view;

import co.gov.rnec.srcw.asociararchivorcx.service.ArchivoAntecedenteRcxService;
import co.gov.rnec.srcw.asociararchivorcx.service.IArchivoAntecedenteRcx;
import co.gov.rnec.srcw.model.DocumentoAntecedente;
import java.io.Serializable;
import java.util.List;
import javax.faces.bean.ApplicationScoped;
import javax.faces.bean.ManagedBean;

/**
 * La clase <code>AsociarAntecedenteRcxView</code> representa y controla los componentes para realizar, deshacer y consultar
 * la vinculacion de un archivo documento antecedente a un registro civil segun el perfil del usuario logeado. 
 * <p>Fecha de creación: 09/12/2016</p>
 * 
 * <p>Modificacion</p>
 * <p>Se elimina el metodo {@code cargarGrupoUsuario}</p>
 * <p>Jose Polo - 25/10/2018</p>
 * 
 * @author Jaime Aguilar
 */
@ManagedBean(name = "ctrlAsociarAntecedenteRcx")
@ApplicationScoped
public class CtrlAsociarAntecedenteRcx implements Serializable{
    private final IArchivoAntecedenteRcx service = new ArchivoAntecedenteRcxService();
    
    /**
     * Busca los registro civiles de acuerdo al conjunto de parametros proporcionado
     * 
     * <p>Modificacion<p>
     * <p>Se cambia el nombre del parametro {@code tipoGrupoUsuario} a {@code tipoPerfilUsuario}</p>
     * <p>Jose Polo - 26/10/2018</p>
     * 
     * @param tipoRcx Tipo de registro civil
     * @param tipoPerfilUsuario el perfil asociado al grupo del usuario.
     * @param codOficina el codigo de la oficina.
     * @return 
     */
    public List<ArchivoAntecedenteRcxBean> cargarTablaRegistroRcx(String tipoRcx, int tipoPerfilUsuario, String codOficina) {
        return service.cargarTablaRcxList(tipoRcx, tipoPerfilUsuario, codOficina);
    }
    
    public DocumentoAntecedente cargarArchivoTransferido(String tipoRcx, String codOficina, String codTipoAntecedente) {
        return service.cargarArchivoTransferido(tipoRcx, codOficina, codTipoAntecedente);
        
    }   
    
    public boolean asociarArchivoSeleccionado(DocumentoAntecedente antecedente) {
        return service.asociarArchivo(antecedente);
        
    }

    public DocumentoAntecedente cargarArchivoAsociado(Integer idRcx, String tipoRcx) {
        return service.cargarArchivoAsociado(idRcx, tipoRcx);
        
    }

    boolean eliminarArchivoAsociado(int idRcx, String tipoRcx) {
        return service.eliminarArchivoAsociado(idRcx, tipoRcx);
        
    }

      
    
}
