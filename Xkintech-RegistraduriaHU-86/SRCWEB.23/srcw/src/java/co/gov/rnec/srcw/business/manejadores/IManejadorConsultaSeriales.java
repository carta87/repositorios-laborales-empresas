package co.gov.rnec.srcw.business.manejadores;

import java.util.Date;
import java.util.List;

import co.gov.rnec.srcw.business.dto.AniDTO;
import co.gov.rnec.srcw.business.dto.RcdDTO;
import co.gov.rnec.srcw.business.dto.RcmDTO;
import co.gov.rnec.srcw.business.dto.RcnDTO;

public interface IManejadorConsultaSeriales {
    
    public List<RcnDTO> validarExistenciaDeUnInscritoPorRcnPorMadre(String nuip);
    public List<RcnDTO> validarExistenciaDeUnInscritoPorRcnPorPadre(String nuip);
    public List<RcnDTO> validarExistenciaDeUnInscritoPorRcn(String nuip);
    
    /**
     * Valida la existencia de un inscrito por RCD
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita la firma del metodo para que reciba la clase del documento del
     * inscrito</li>
     * </ul>
     * <p>José Polo - 2017-10-30.</p>
     * 
     * @param nuip 
     * @param claseDoc
     * @return 
     */
    public List<RcdDTO> validarExistenciaDeUnInscritoPorRcd(String nuip, String claseDoc);
    
    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita la firma del metodo para que reciba el tipo de documento
     * del contrayente</li>
     * </ul>
     * <p>José Polo - 2017-10-27.</p>
     * 
     * @param nuip
     * @param claseDocContrayente
     * @return 
     */
    public List<RcmDTO> validarExistenciaDeUnInscritoPorRcmContrayente(String nuip, String claseDocContrayente);
    
    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita la firma del metodo para que reciba el tipo de documento
     * de la contrayente</li>
     * </ul>
     * <p>José Polo - 2017-10-27.</p>
     * 
     * @param nuip
     * @param claseDocContrayente
     * @return 
     */
    public List<RcmDTO> validarExistenciaDeUnInscritoPorRcmDeLaContrayente(String nuip, String claseDocContrayente);
    public AniDTO buscarporNuip(Long aniNuip);
    
    public List<RcnDTO> validarRegistroExpedidoPorEdcionSeriales(String serial, Date fechaInscripcion, String codOficina);
    
    public List<RcdDTO> validarRegistroExpedidoPorEdcionSerialesRCD(String serial, Date fechaInscripcion, String codOficina);
    
    public List<RcmDTO> validarRegistroExpedidoPorEdcionSerialesRCM(String serial, Date fechaInscripcion, String codOficina);
    
    public List<RcdDTO> buscarPorNAFSRCD(String apellido1, String apellido2, String nombre1, String nombre2, Date fechaN, 
            String codSexo, String codOficina);
    
    public List<RcmDTO> buscarPorNAFSRCMDelContrayente(String apellido1, String apellido2, String nombre1, String nombre2, Date fechaN, 
            String codOficina);
    
    public List<RcmDTO> buscarPorNAFSRCMDeLaContrayente(String apellido1, String apellido2, String nombre1, String nombre2, Date fechaN, 
            String codOficina);
    
    public List<RcnDTO> buscarPorNAFSRCN(String apellido1, String apellido2, String nombre1, String nombre2, Date fechaN, 
            String codSexo, String codOficina);
}
