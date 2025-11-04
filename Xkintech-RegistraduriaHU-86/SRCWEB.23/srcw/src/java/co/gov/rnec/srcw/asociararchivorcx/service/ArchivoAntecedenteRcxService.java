/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.asociararchivorcx.service;

import co.gov.rnec.srcw.asociararchivorcx.view.ArchivoAntecedenteRcxBean;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.DocumentoAntecedenteDao;
import co.gov.rnec.srcw.dataaccess.dao.IDocumentoAntecedenteDao;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.DocumentoAntecedente;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.utilities.TipoRegistros;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.Query;

/**
 * Implementacion de Servicio Documento Antecedente
 * <p>Fecha de creación: 09/12/2016</p>
 * 
 * <p>Modificacion</p>
 * <p>Se elimina el metodo {@code cargarGrupoUsuarioService}</p>
 * <p>Jose Polo - 25/10/2018</p>
 * 
 * @author Jaime Aguilar
 */
public class ArchivoAntecedenteRcxService implements IArchivoAntecedenteRcx, Serializable{
    
    private static final Logger log = Logger.getLogger(ArchivoAntecedenteRcxService.class.getName());
    
    //Inicial los JPA
    private static JpaGenericController<Rcn> jpaRcn;
    private static JpaGenericController<Rcd> jpaRcd;
    private static JpaGenericController<Rcm> jpaRcm;
    private static IDocumentoAntecedenteDao antecedenteDao;
    
    public ArchivoAntecedenteRcxService() {
        jpaRcn = new JpaGenericController<>(Rcn.class);
        jpaRcd = new JpaGenericController<>(Rcd.class);
        jpaRcm = new JpaGenericController<>(Rcm.class);
        antecedenteDao = new DocumentoAntecedenteDao();
    }
    
    @Override
    public List<ArchivoAntecedenteRcxBean> cargarTablaRcxList(String tipoRcx, int tipoGrupoUsuario, String codOficina) {
        if(log.isLoggable(Level.INFO)) log.info("*** Cargando Tabla... " + tipoRcx);
        List<ArchivoAntecedenteRcxBean> list = new ArrayList<>();
        String inscritoContrayentes;
        DocumentoAntecedente antecedente;
        List<DocumentoAntecedente> archTransfList;
        
        if (TipoRegistros.NACIMIENTO.getTipo().equals(tipoRcx)) {
            List<Rcn> rcxList =  consultarRcx(tipoGrupoUsuario, codOficina, tipoRcx);
            archTransfList = cargarArchivoTransferidoList(tipoRcx);
            
            for (Rcn rcxRecord : rcxList) {
                inscritoContrayentes = "";
                ArchivoAntecedenteRcxBean aRcxBean = new ArchivoAntecedenteRcxBean();
                aRcxBean.setIdRcx(rcxRecord.getIdRCN());
                
                aRcxBean.setEvento(rcxRecord.getTipoEventoRCx().getDescripcion());
                aRcxBean.setCodOficina(rcxRecord.getCodOficina().getCodOficina());
                aRcxBean.setTipoDocAntecedente(rcxRecord.getTipoDocAntecedente());
                aRcxBean.setFechaInscripcion(rcxRecord.getFechaInscripcion());
                inscritoContrayentes += rcxRecord.getPrimerNombreInscrito() != null ? rcxRecord.getPrimerNombreInscrito() + " " : " ";
                inscritoContrayentes += rcxRecord.getSegundoNombreInscrito() != null ? rcxRecord.getSegundoNombreInscrito() + " " : " ";
                inscritoContrayentes += rcxRecord.getPrimerApellidoInscrito() != null ? rcxRecord.getPrimerApellidoInscrito() + " " : " ";
                inscritoContrayentes += rcxRecord.getSegundoApellidoInscrito() != null ? rcxRecord.getSegundoApellidoInscrito() + " " : " ";
                aRcxBean.setInscritoContrayente(inscritoContrayentes);
                
                antecedente = buscarAntecedente(rcxRecord.getIdRCN(), archTransfList);
                if(antecedente != null){
                    aRcxBean.setImgAsociada(true);
                    archTransfList.remove(antecedente);
                }
                
                list.add(aRcxBean);
            }
        } else if (TipoRegistros.MATRIMONIO.getTipo().equals(tipoRcx)) {
            List<Rcm> rcxList = consultarRcx(tipoGrupoUsuario, codOficina, tipoRcx);
            archTransfList = cargarArchivoTransferidoList(tipoRcx);
            
            for (Rcm rcxRecord : rcxList) {
                inscritoContrayentes = "";
                ArchivoAntecedenteRcxBean aRcxBean = new ArchivoAntecedenteRcxBean();
                aRcxBean.setIdRcx(rcxRecord.getIdRCM());
                
                aRcxBean.setEvento(rcxRecord.getTipoEventoRCx().getDescripcion());
                aRcxBean.setCodOficina(rcxRecord.getCodOficinaRCM().getCodOficina());
                aRcxBean.setTipoDocAntecedente(rcxRecord.getTipoDocAntecedente());
                aRcxBean.setFechaInscripcion(rcxRecord.getFechaInscripcion());
                inscritoContrayentes += rcxRecord.getPrimerNombreContrayente() != null ? rcxRecord.getPrimerNombreContrayente() + " " : " ";
                inscritoContrayentes += rcxRecord.getSegundoNombreContrayente() != null ? rcxRecord.getSegundoNombreContrayente() + " " : " ";
                inscritoContrayentes += rcxRecord.getPrimerApellidoContrayente() != null ? rcxRecord.getPrimerApellidoContrayente() + " " : " ";
                inscritoContrayentes += rcxRecord.getSegundoApellidoContrayente() != null ? rcxRecord.getSegundoApellidoContrayente() + " " : " ";
                inscritoContrayentes += " y ";
                inscritoContrayentes += rcxRecord.getPrimerNombreDeLaContrayente() != null ? rcxRecord.getPrimerNombreDeLaContrayente() + " " : " ";
                inscritoContrayentes += rcxRecord.getSegundoNombreDeLaContrayente() != null ? rcxRecord.getSegundoNombreDeLaContrayente() + " " : " ";
                inscritoContrayentes += rcxRecord.getPrimerApellidoDeLaContrayente() != null ? rcxRecord.getPrimerApellidoDeLaContrayente() + " " : " ";
                inscritoContrayentes += rcxRecord.getSegundoApellidoDeLaContrayente() != null ? rcxRecord.getSegundoApellidoDeLaContrayente() + " " : " ";

                aRcxBean.setInscritoContrayente(inscritoContrayentes);
                
                antecedente = buscarAntecedente(rcxRecord.getIdRCM(), archTransfList);
                if(antecedente != null){
                    aRcxBean.setImgAsociada(true);
                    archTransfList.remove(antecedente);
                }
                
                list.add(aRcxBean);
            }
        } else if (TipoRegistros.DEFUNCION.getTipo().equals(tipoRcx)) {
            List<Rcd> rcxList = consultarRcx(tipoGrupoUsuario, codOficina, tipoRcx);
            archTransfList = cargarArchivoTransferidoList(tipoRcx);
            
            for (Rcd rcxRecord : rcxList) {
                inscritoContrayentes = "";
                ArchivoAntecedenteRcxBean aRcxBean = new ArchivoAntecedenteRcxBean();
                aRcxBean.setIdRcx(rcxRecord.getIdRCD());
                
                aRcxBean.setEvento(rcxRecord.getTipoEventoRCx().getDescripcion());
                aRcxBean.setCodOficina(rcxRecord.getCodOficinaRCD().getCodOficina());
                aRcxBean.setTipoDocAntecedente(rcxRecord.getDocAntecedente());
                aRcxBean.setFechaInscripcion(rcxRecord.getFechaInscripcion());
                inscritoContrayentes += rcxRecord.getNombre1Fallecido() != null ? rcxRecord.getNombre1Fallecido() + " " : " ";
                inscritoContrayentes += rcxRecord.getNombre2Fallecido() != null ? rcxRecord.getNombre2Fallecido() + " " : " ";
                inscritoContrayentes += rcxRecord.getApellido1Fallecido() != null ? rcxRecord.getApellido1Fallecido() + " " : " ";
                inscritoContrayentes += rcxRecord.getApellido2Fallecido() != null ? rcxRecord.getApellido2Fallecido() + " " : " ";

                aRcxBean.setInscritoContrayente(inscritoContrayentes);
                
                antecedente = buscarAntecedente(rcxRecord.getIdRCD(), archTransfList);
                if(antecedente != null){
                    aRcxBean.setImgAsociada(true);
                    archTransfList.remove(antecedente);
                }
                
                list.add(aRcxBean);
            }
        }

        return list;
    }

    @Override
    public List<DocumentoAntecedente> cargarArchivoTransferidoList(String tipoRcx) {
        return antecedenteDao.getDocAntecedenteTrasnferido(tipoRcx, null, null);
    }
    
    
    /**
     * Busca los registros civiles de acuerdo a los parametros brindados
     * 
     * @param tipoGrupo
     * @param codOficina
     * @param tipoRcx
     * @return Lista ordenada segun el tipo de registro proporcionado
     */
    private List consultarRcx(int tipoGrupo, String codOficina, String tipoRcx) {
        List listaRcx;
        Integer idGrupoHospitales = Integer.parseInt(PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES"));
        //Integer idGrupoFuncionarioRcx = Integer.parseInt(PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_RCX"));
        List estadoProceso = new ArrayList();
        Query query;
        
        if (tipoGrupo == idGrupoHospitales) {
            if (TipoRegistros.NACIMIENTO.getTipo().equals(tipoRcx)) {
                query = jpaRcn.getEntityManager().createNamedQuery("Rcn.findByOficinaEstadoList");
            }else if (TipoRegistros.MATRIMONIO.getTipo().equals(tipoRcx)) {
                query = jpaRcm.getEntityManager().createNamedQuery("Rcm.findByOficinaEstadoList");
            }else{
                query = jpaRcd.getEntityManager().createNamedQuery("Rcd.findByOficinaEstadoList");
            }
        }else{
            if (TipoRegistros.NACIMIENTO.getTipo().equals(tipoRcx)) {
                query = jpaRcn.getEntityManager().createNamedQuery("Rcn.findByOficinaAuEstadoList");
            }else if (TipoRegistros.MATRIMONIO.getTipo().equals(tipoRcx)) {
                query = jpaRcm.getEntityManager().createNamedQuery("Rcm.findByOficinaAuEstadoList");
            }else{
                query = jpaRcd.getEntityManager().createNamedQuery("Rcd.findByOficinaAuEstadoList");
            }
        }
        
        estadoProceso.add(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO"));
        
        if (tipoGrupo == idGrupoHospitales) {
            estadoProceso.add(PropertyGetter.getConfigProperty("ESTADO_GRABADO")); 
        }

        query.setParameter("estados", estadoProceso);
        query.setParameter("codOficina", codOficina);
        

        listaRcx = query.getResultList();

        return listaRcx;
    }

    @Override
    public DocumentoAntecedente cargarArchivoTransferido(String tipoRcx, String codOficina, String codTipoAntecedente) {
        List<DocumentoAntecedente> docAntecedenteTrasnferido = antecedenteDao.getDocAntecedenteTrasnferido(tipoRcx, codOficina, codTipoAntecedente);
        if (docAntecedenteTrasnferido.isEmpty()) {
            return null;
        } else {
            return docAntecedenteTrasnferido.get(0);
        }
    }
    
    @Override
    public DocumentoAntecedente cargarArchivoAsociado(int idRcx, String tipoRcx) {
        return antecedenteDao.getDocVinculado(idRcx, tipoRcx);
    }
    
    
    @Override
    public boolean guardarActualizarArchivo(DocumentoAntecedente docAntecedente) {
        return antecedenteDao.guardarActualizar(docAntecedente);
    }

    @Override
    public boolean eliminarArchivoAsociado(int idRcx, String tipoRcx) {
        return antecedenteDao.eliminar(idRcx, tipoRcx);
        
    }
  
    @Override
    public boolean asociarArchivo(DocumentoAntecedente docAntecedente) {
        return guardarActualizarArchivo(docAntecedente);
    }

    /**
     * Verifica si un registro civil se encuenta vinculado con un archivo documento antecedente
     * 
     * @param idRcx
     * @param archTransfList
     * @return 
     */
    private DocumentoAntecedente buscarAntecedente(Integer idRcx, List<DocumentoAntecedente> archTransfList) {
        DocumentoAntecedente da = null;
        for(DocumentoAntecedente dar : archTransfList){
            if(Objects.equals(idRcx, dar.getIdRcx())){
                return dar;
            }
         }
        return da;
    }
    
    
    
    
    
}
