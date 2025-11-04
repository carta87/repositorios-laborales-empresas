package co.gov.rnec.srcw.dataaccess.dao;

import java.util.Date;
import java.util.List;

import co.gov.rnec.srcw.model.SircRCD;

public interface IVrcdDao {

    /**
     * buscarPorNAFS
     *
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaN
     * @param codSexo
     * @param codiOficina
     * @return
     */
    public List<SircRCD> buscarPorNAFS(String apellido1, String apellido2, String nombre1, String nombre2, Date fechaN, String codSexo,
            String codiOficina);

    /**
     * validarRegistroExpedido
     *
     * @param serial
     * @param fechaInscripcion
     * @return
     */
    public List<SircRCD> validarRegistroExpedido(String serial, Date fechaInscripcion);

    /**
     * validarRegistroExpedido
     *
     * @param serial
     * @param fechaInscripcion
     * @param codOficina
     * @return
     */
    public List<SircRCD> validarRegistroExpedido(String serial, Date fechaInscripcion, String codOficina);

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita la firma del metodo para que reciba la clase del documento del
     * inscrito</li>
     * </ul>
     * <p>José Polo - 2017-10-30.</p>
     * 
     * validarExistenciaDeUnFallecido
     * @param nuip
     * @param claseDoc
     * @return 
     */
    public List<SircRCD> validarExistenciaDeUnFallecido(String nuip, String claseDoc);

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita la firma del metodo para que reciba la clase del documento del
     * inscrito</li>
     * </ul>
     * <p>José Polo - 2017-10-30.</p>
     * 
     * validarExistenciaDeUnFallecidoAlfaNumerico
     * @param nuip
     * @param claseDoc
     * @return 
     */
    public List<SircRCD> validarExistenciaDeUnFallecidoAlfaNumerico(String nuip, String claseDoc);
    
    /**
     * <p>
     * Hu-78
     * Metodo que consulta por NAF y obtiene el Inscrito, esta consulta se
     * realiza en Sirc por medio del webservice de rcd.</p>
     * <p>
     * Autor: Cristhian Pinillos Torres - 17/11/2023</p>
     * 
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaDefuncion
     * @param codSexo
     * 
     * @return La lista SircRCD con los datos encontrados.
     */
    public List<SircRCD> buscarPorNAF(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaDefuncion, String codSexo);

}
