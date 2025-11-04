package co.gov.rnec.srcw.dataaccess.dao;

import java.util.Date;
import java.util.List;

import co.gov.rnec.srcw.model.SircRCM;

public interface IVrcmDao {

    /**
     * buscarPorNAFSDelContrayente
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaC
     * @param codiOficina
     * @return 
     */
    public List<SircRCM> buscarPorNAFSDelContrayente(String apellido1, String apellido2, String nombre1, String nombre2, Date fechaC,
            String codiOficina);

    /**
     * validarRegistroExpedidoPorEdcionSerialesRCM
     * @param serial
     * @param fechaCelebracionMatrimonio
     * @param codiOficina
     * @return 
     */
    public List<SircRCM> validarRegistroExpedidoPorEdcionSerialesRCM(String serial,
            Date fechaCelebracionMatrimonio, String codiOficina);

    /**
     * buscarPorNAFSDeLaContrayente
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaC
     * @param codiOficina
     * @return 
     */
    public List<SircRCM> buscarPorNAFSDeLaContrayente(String apellido1, String apellido2, String nombre1, String nombre2, Date fechaC,
            String codiOficina);

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita la firma del metodo para que reciba el tipo de documento
     * del contrayente</li>
     * </ul>
     * <p>José Polo - 2017-10-27.</p>
     * 
     * validarExistenciaDeUnInscritoPorRcmContrayente
     * @param numeroContrayente
     * @param claseDocContrayente
     * @return 
     */
    public List<SircRCM> validarExistenciaDeUnInscritoPorRcmContrayente(String numeroContrayente, String claseDocContrayente);

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita la firma del metodo para que reciba el tipo de documento
     * de la contrayente</li>
     * </ul>
     * <p>José Polo - 2017-10-30.</p>
     * 
     * validarExistenciaDeUnInscritoPorRcmDeLaContrayente
     * @param numeroDeLaContrayente
     * @param claseDocContrayente
     * @return 
     */
    public List<SircRCM> validarExistenciaDeUnInscritoPorRcmDeLaContrayente(String numeroDeLaContrayente, String claseDocContrayente);

}
