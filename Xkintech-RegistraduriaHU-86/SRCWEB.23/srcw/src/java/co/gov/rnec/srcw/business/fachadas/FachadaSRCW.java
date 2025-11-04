/*HU-39
Incluye lógica para Gestión de estados
Se referencia al manejarod de gestión de estados RCX 
con su respectiva interfaz. 
Raul Barrios - 20220921.

*/
package co.gov.rnec.srcw.business.fachadas;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import co.gov.rnec.srcw.business.dto.AniDTO;
import co.gov.rnec.srcw.business.dto.ObservacionesDTO;
import co.gov.rnec.srcw.business.dto.OficinaDTO;
import co.gov.rnec.srcw.business.dto.RcdDTO;
import co.gov.rnec.srcw.business.dto.RcmDTO;
import co.gov.rnec.srcw.business.dto.RcnDTO;
import co.gov.rnec.srcw.business.dto.TipoDocRCxDTO;
import co.gov.rnec.srcw.business.manejadores.IManejadorConsultaSeriales;
import co.gov.rnec.srcw.business.manejadores.IManejadorOficina;
import co.gov.rnec.srcw.business.manejadores.IManejadorPostGrabacionExpedicionRCN;
import co.gov.rnec.srcw.business.manejadores.IManejadorTipoOficina;
import co.gov.rnec.srcw.business.manejadores.IManejadorGestionEstadosRCX;
import co.gov.rnec.srcw.business.manejadores.ManejadorConsultaSeriales;
import co.gov.rnec.srcw.business.manejadores.ManejadorOficina;
import co.gov.rnec.srcw.business.manejadores.ManejadorPostGrabacionExpedicionRCN;
import co.gov.rnec.srcw.business.manejadores.ManejadorTipoOficina;
import co.gov.rnec.srcw.business.manejadores.ManejadorGestionEstadosRCX;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.ObservacionesRCN;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.ViewLugarNacimiento;
import co.gov.rnec.srcw.model.ViewOficina;

/**
 * Fachada de la lógica de negocio de sircani
 *
 * @author Mauricio
 */
public class FachadaSRCW implements IFachadaSRCW, Serializable {

    /**
     * serialVersionUID
     */
    private static final long serialVersionUID = 1L;

    /**
     * IManejadorOficina
     */
    private IManejadorOficina manejadorOficina;
    /**
     * IManejadorTipoOficina
     */
    private IManejadorTipoOficina manejadorTipoOficina;
    /**
     * IManejadorPostGrabacionExpedicionRCN
     */
    private IManejadorPostGrabacionExpedicionRCN manejadorPostGrabacionExpedicionRCN;
    /**
     * IManejadorConsultaSeriales
     */
    private IManejadorConsultaSeriales manejadorConsultaSeriales;

    /**
     * IManejadorGestionEstadosRCX
     */
    private IManejadorGestionEstadosRCX manejadorGestionEstadosRCX;

    /**
     * Constructor
     * @param oficina
     * @param usuario 
     */
    public FachadaSRCW(Oficina oficina, String usuario) {
        manejadorOficina = new ManejadorOficina();
        manejadorTipoOficina = new ManejadorTipoOficina();
        manejadorPostGrabacionExpedicionRCN = new ManejadorPostGrabacionExpedicionRCN(oficina, usuario);
        manejadorConsultaSeriales = new ManejadorConsultaSeriales(oficina, usuario);
        manejadorGestionEstadosRCX = new ManejadorGestionEstadosRCX();
        
    }

    /**
     * Obtiene todas las oficinas
     * @return 
     */
    @Override
    public List<OficinaDTO> obtenerTodos() {
        return manejadorOficina.obtenerTodos();
    }

    /**
     * Obtiene lista de oficinas por tipo
     * @return 
     */
    @Override
    public List<OficinaDTO> obtenerTiposDeOficinas() {
        return manejadorTipoOficina.obtenerTiposDeOficinas();
    }

    /**
     * obtenerTodosRcn
     * @return 
     */
    @Override
    public List<RcnDTO> obtenerTodosRcn() {
        // TODO Auto-generated method stub
        return null;
    }

    /**
     * buscarPorNAFS
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaN
     * @param codSexo
     * @param codOficina
     * @param estadoRCN
     * @param estdoVRCN
     * @param estadoVNIPRCN
     * @return 
     */
    @Override
    public List<RcnDTO> buscarPorNAFS(String apellido1, String apellido2, String nombre1, String nombre2, Date fechaN,
            String codSexo, String codOficina, String estadoRCN, String estdoVRCN, String estadoVNIPRCN) {
        return manejadorPostGrabacionExpedicionRCN.buscarPorNAFS(apellido1, apellido2, nombre1, nombre2, fechaN, codSexo,
                codOficina, estadoRCN, estdoVRCN, estadoVNIPRCN);
    }

    /**
     * insertar
     * @param rcn
     * @return 
     */
    @Override
    public boolean insertar(Rcn rcn) {
        return manejadorPostGrabacionExpedicionRCN.insertar(rcn);
    }

    /**
     * obtenerTodasOficinas
     * @return 
     */
    @Override
    public List<ViewOficina> obtenerTodasOficinas() {
        return manejadorPostGrabacionExpedicionRCN.obtenerTodasOficinas();
    }

    /**
     * compararOficinasPorId
     * @param codOficina
     * @return 
     */
    @Override
    public Oficina compararOficinasPorId(String codOficina) {

        return manejadorPostGrabacionExpedicionRCN.compararOficinasPorId(codOficina);
    }

    /**
     * validarExistenciaDeUnInscrito
     * @param nuip
     * @return 
     */
    @Override
    public RcnDTO validarExistenciaDeUnInscrito(String nuip) {
        return manejadorPostGrabacionExpedicionRCN.validarExistenciaDeUnInscrito(nuip);
    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se depreca el método ya que la clase que lo usa: PostGrabacionRCNBeans esta
     * deprecada</li>
     * </ul>
     * <p>José Polo - 2017-11-09.</p>
     * 
     * validarRegistroExpedido
     * @param serial
     * @param fechaInscripcion
     * @param estado
     * @return 
     */
    @Deprecated
    @Override
    public List<RcnDTO> validarRegistroExpedido(String serial, Date fechaInscripcion, String estado) {
        return manejadorPostGrabacionExpedicionRCN.validarRegistroExpedido(serial, fechaInscripcion, estado);
    }

    /**
     * buscarTipoDocumentoPadreRCN
     * @param tipoRC
     * @param codImplicados
     * @param codTipoEventoRCx
     * @param aplica
     * @return 
     */
    @Override
    public List<TipoDocRCxDTO> buscarTipoDocumentoPadreRCN(String tipoRC,
            String codImplicados, String codTipoEventoRCx, boolean aplica) {

        return manejadorPostGrabacionExpedicionRCN.buscarTipoDocumentoPadreRCN(tipoRC, codImplicados, codTipoEventoRCx, aplica);
    }

    /**
     * buscarTipoDocumentoInscritoRCN
     * @param tipoRC
     * @param codImplicados
     * @param codTipoEventoRCx
     * @param aplica
     * @return 
     */
    @Override
    public List<TipoDocRCxDTO> buscarTipoDocumentoInscritoRCN(String tipoRC,
            String codImplicados, String codTipoEventoRCx, boolean aplica) {
        return manejadorPostGrabacionExpedicionRCN.buscarTipoDocumentoInscritoRCN(tipoRC, codImplicados, codTipoEventoRCx, aplica);
    }

    /**
     * buscarTipoDocumentoDeclaranteRCN
     * @param tipoRC
     * @param codImplicados
     * @param codTipoEventoRCx
     * @param aplica
     * @return 
     */
    @Override
    public List<TipoDocRCxDTO> buscarTipoDocumentoDeclaranteRCN(String tipoRC,
            String codImplicados, String codTipoEventoRCx, boolean aplica) {
        return manejadorPostGrabacionExpedicionRCN.buscarTipoDocumentoDeclaranteRCN(tipoRC, codImplicados, codTipoEventoRCx, aplica);
    }

    /**
     * buscarTipoDocumentoTestigosRCN
     * @param tipoRC
     * @param codImplicados
     * @param codTipoEventoRCx
     * @param aplica
     * @return 
     */
    @Override
    public List<TipoDocRCxDTO> buscarTipoDocumentoTestigosRCN(String tipoRC,
            String codImplicados, String codTipoEventoRCx, boolean aplica) {
        return manejadorPostGrabacionExpedicionRCN.buscarTipoDocumentoTestigosRCN(tipoRC, codImplicados, codTipoEventoRCx, aplica);
    }

    /**
     * obtenerObservaciones
     * @param idCampo
     * @return 
     */
    @Override
    public List<ObservacionesDTO> obtenerObservaciones(Integer idCampo) {
        // TODO Auto-generated method stub
        return manejadorPostGrabacionExpedicionRCN.obtenerObservaciones(idCampo);
    }

    /**
     * insertarObservacionesRCN
     * @param registrosObservacionesRCN
     * @return 
     */
    @Override
    public boolean insertarObservacionesRCN(List<ObservacionesRCN> registrosObservacionesRCN) {
        return manejadorPostGrabacionExpedicionRCN.insertarObservacionesRCN(registrosObservacionesRCN);
    }

    /**
     * obtenerAntecedentesParaRCN
     * @param tipoRC
     * @param tipoEventoRCx
     * @return 
     */
    @Override
    public List<TipoDocAntecedente> obtenerAntecedentesParaRCN(String tipoRC,
            String tipoEventoRCx) {
        // TODO Auto-generated method stub
        return manejadorPostGrabacionExpedicionRCN.obtenerAntecedentesParaRCN(tipoRC, tipoEventoRCx);
    }

    /**
     * obtenerNotasPorTipoDocAntecedente
     * @param tipoDocAntecedente
     * @param tipoRC
     * @param tipoEventoRCx
     * @return 
     */
    @Override
    public List<Notas> obtenerNotasPorTipoDocAntecedente(
            String tipoDocAntecedente, String tipoRC, String tipoEventoRCx) {
        // TODO Auto-generated method stub
        return manejadorPostGrabacionExpedicionRCN.obtenerNotasPorTipoDocAntecedente(tipoDocAntecedente, tipoRC, tipoEventoRCx);
    }

    /**
     * obtenerLugardeNacimiento
     * @return 
     */
    @Override
    public List<ViewLugarNacimiento> obtenerLugardeNacimiento() {
        // TODO Auto-generated method stub
        return manejadorPostGrabacionExpedicionRCN.obtenerLugardeNacimiento();
    }

    /**
     * obtenerDeptoPorPais
     * @param codiPais
     * @return 
     */
    @Override
    public List<ViewLugarNacimiento> obtenerDeptoPorPais(Integer codiPais) {
        // TODO Auto-generated method stub
        return manejadorPostGrabacionExpedicionRCN.obtenerDeptoPorPais(codiPais);
    }

    /**
     * obtenerMunicipiosPorDepto
     * @param codiPais
     * @param codDepto
     * @return 
     */
    @Override
    public List<ViewLugarNacimiento> obtenerMunicipiosPorDepto(Integer codiPais, Short codDepto) {
        // TODO Auto-generated method stub
        return manejadorPostGrabacionExpedicionRCN.obtenerMunicipiosPorDepto(codiPais, codDepto);
    }

    /**
     * obtenerCorregimientosPorMpio
     * @param codMpio
     * @return 
     */
    @Override
    public List<Correg> obtenerCorregimientosPorMpio(int codMpio) {
        // TODO Auto-generated method stub
        return manejadorPostGrabacionExpedicionRCN.obtenerCorregimientosPorMpio(codMpio);
    }

    /**
     * buscarImplicadoInscrito
     * @param nuip
     * @return 
     */
    @Override
    public RcnDTO buscarImplicadoInscrito(String nuip) {
        // TODO Auto-generated method stub
        return manejadorPostGrabacionExpedicionRCN.buscarImplicadoInscrito(nuip);
    }

    /**
     * buscarImplicadoMadre
     * @param nuip
     * @param estado
     * @return 
     */
    @Override
    public RcnDTO buscarImplicadoMadre(String nuip, String estado) {
        // TODO Auto-generated method stub
        return manejadorPostGrabacionExpedicionRCN.buscarImplicadoMadre(nuip, estado);
    }

    /**
     * buscarImplicadoPadre
     * @param nuip
     * @param estado
     * @return 
     */
    @Override
    public RcnDTO buscarImplicadoPadre(String nuip, String estado) {
        // TODO Auto-generated method stub
        return manejadorPostGrabacionExpedicionRCN.buscarImplicadoPadre(nuip, estado);
    }

    /**
     * obtenerMnpios
     * @return 
     */
    @Override
    public List<ViewLugarNacimiento> obtenerMnpios() {
        // TODO Auto-generated method stub
        return manejadorPostGrabacionExpedicionRCN.obtenerMnpios();
    }

    /**
     * obtenerObservcionesPorId
     * @param codObservacion
     * @return 
     */
    @Override
    public ObservacionesDTO obtenerObservcionesPorId(Integer codObservacion) {
        // TODO Auto-generated method stub
        return manejadorPostGrabacionExpedicionRCN.obtenerObservcionesPorId(codObservacion);
    }

    /**
     * obtenerCampoPorId
     * @param idCampo
     * @return 
     */
    @Override
    public ObservacionesDTO obtenerCampoPorId(Integer idCampo) {
        // TODO Auto-generated method stub
        return manejadorPostGrabacionExpedicionRCN.obtenerCampoPorId(idCampo);
    }

    /**
     * validarExistenciaDeUnInscritoPorRcn
     * @param nuip
     * @return 
     */
    @Override
    public List<RcnDTO> validarExistenciaDeUnInscritoPorRcn(String nuip) {
        // TODO Auto-generated method stub
        return manejadorConsultaSeriales.validarExistenciaDeUnInscritoPorRcn(nuip);
    }

    /**
     * validarExistenciaDeUnInscritoPorRcd
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se la firma del método para que reciba la clase de documento</li>
     * </ul>
     * <p>José Polo - 2017-10-30.</p>
     * 
     * @param nuip
     * @return 
     */
    @Override
    public List<RcdDTO> validarExistenciaDeUnInscritoPorRcd(String nuip, String claseDoc) {
        // TODO Auto-generated method stub
        return manejadorConsultaSeriales.validarExistenciaDeUnInscritoPorRcd(nuip, claseDoc);
    }

    /**
     * validarExistenciaDeUnInscritoPorRcmContrayente
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se la firma del método para que reciba la clase de documento</li>
     * </ul>
     * <p>José Polo - 2017-10-30.</p>
     * 
     * @param numeroContrayente
     * @param tipoDocumentoContrayente
     * @return 
     */
    @Override
    public List<RcmDTO> validarExistenciaDeUnInscritoPorRcmContrayente(String numeroContrayente, String tipoDocumentoContrayente) {
        // TODO Auto-generated method stub
        return manejadorConsultaSeriales.validarExistenciaDeUnInscritoPorRcmContrayente(numeroContrayente,tipoDocumentoContrayente);
    }

    /**
     * validarExistenciaDeUnInscritoPorRcmDeLaContrayente
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se la firma del método para que reciba la clase de documento</li>
     * </ul>
     * <p>José Polo - 2017-10-30.</p>
     * 
     * @param numeroDeLaContrayente
     * @param claseDocContrayente
     * @return 
     */
    @Override
    public List<RcmDTO> validarExistenciaDeUnInscritoPorRcmDeLaContrayente(String numeroDeLaContrayente, String claseDocContrayente) {
        // TODO Auto-generated method stub
        return manejadorConsultaSeriales.validarExistenciaDeUnInscritoPorRcmDeLaContrayente(numeroDeLaContrayente, claseDocContrayente);
    }

    /**
     * buscarPorNAFSRCD
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaN
     * @param codSexo
     * @param codOficina
     * @return 
     */
    @Override
    public List<RcdDTO> buscarPorNAFSRCD(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaN, String codSexo,
            String codOficina) {
        // TODO Auto-generated method stub
        return manejadorConsultaSeriales.buscarPorNAFSRCD(apellido1, apellido2, nombre1, nombre2, fechaN, codSexo, codOficina);
    }

    /**
     * buscarPorNAFSRCMDelContrayente
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaC
     * @param codOficina
     * @return 
     */
    @Override
    public List<RcmDTO> buscarPorNAFSRCMDelContrayente(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaC, String codOficina) {
        // TODO Auto-generated method stub
        return manejadorConsultaSeriales.buscarPorNAFSRCMDelContrayente(apellido1, apellido2, nombre1, nombre2, fechaC, codOficina);
    }

    /**
     * buscarPorNAFSRCMDeLaContrayente
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaC
     * @param codOficina
     * @return 
     */
    @Override
    public List<RcmDTO> buscarPorNAFSRCMDeLaContrayente(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaC, String codOficina) {
        // TODO Auto-generated method stub
        return manejadorConsultaSeriales.buscarPorNAFSRCMDeLaContrayente(apellido1, apellido2, nombre1, nombre2, fechaC, codOficina);
    }

    /**
     * buscarPorNAFSRCN
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaN
     * @param codSexo
     * @param codOficina
     * @return 
     */
    @Override
    public List<RcnDTO> buscarPorNAFSRCN(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaN, String codSexo,
            String codOficina) {
        // TODO Auto-generated method stub
        return manejadorConsultaSeriales.buscarPorNAFSRCN(apellido1, apellido2, nombre1, nombre2, fechaN, codSexo, codOficina);
    }

    /**
     * validarRegistroExpedidoPorEdcionSeriales
     * @param serial
     * @param fechaInscripcion
     * @param codOficina
     * @return 
     */
    @Override
    public List<RcnDTO> validarRegistroExpedidoPorEdcionSeriales(String serial,
            Date fechaInscripcion, String codOficina) {
        // TODO Auto-generated method stub
        return manejadorConsultaSeriales.validarRegistroExpedidoPorEdcionSeriales(serial, fechaInscripcion, codOficina);
    }

    /**
     * validarRegistroExpedidoPorEdcionSerialesRCD
     * @param serial
     * @param fechaInscripcion
     * @param codOficina
     * @return 
     */
    @Override
    public List<RcdDTO> validarRegistroExpedidoPorEdcionSerialesRCD(
            String serial, Date fechaInscripcion, String codOficina) {
        // TODO Auto-generated method stub
        return manejadorConsultaSeriales.validarRegistroExpedidoPorEdcionSerialesRCD(serial, fechaInscripcion, codOficina);
    }

    /**
     * validarRegistroExpedidoPorEdcionSerialesRCM
     * @param serial
     * @param fechaInscripcion
     * @param codOficina
     * @return 
     */
    @Override
    public List<RcmDTO> validarRegistroExpedidoPorEdcionSerialesRCM(
            String serial, Date fechaInscripcion, String codOficina) {
        // TODO Auto-generated method stub
        return manejadorConsultaSeriales.validarRegistroExpedidoPorEdcionSerialesRCM(serial, fechaInscripcion, codOficina);
    }

    /**
     * obtenerOficinaPorId
     * @param codOficina
     * @return 
     */
    @Override
    public Oficina obtenerOficinaPorId(String codOficina) {
        return manejadorPostGrabacionExpedicionRCN.obtenerOficinaPorId(codOficina);

    }

    /**
     * validarExistenciaDeUnInscritoPorRcnPorMadre
     * @param nuip
     * @return 
     */
    @Override
    public List<RcnDTO> validarExistenciaDeUnInscritoPorRcnPorMadre(String nuip) {
        // TODO Auto-generated method stub
        return manejadorConsultaSeriales.validarExistenciaDeUnInscritoPorRcnPorMadre(nuip);
    }

    /**
     * validarExistenciaDeUnInscritoPorRcnPorPadre
     * @param nuip
     * @return 
     */
    @Override
    public List<RcnDTO> validarExistenciaDeUnInscritoPorRcnPorPadre(String nuip) {
        // TODO Auto-generated method stub
        return manejadorConsultaSeriales.validarExistenciaDeUnInscritoPorRcnPorPadre(nuip);
    }

    /**
     * buscarporNuip
     * @param aniNuip
     * @return 
     */
    @Override
    public AniDTO buscarporNuip(Long aniNuip) {
        // TODO Auto-generated method stub
        return manejadorConsultaSeriales.buscarporNuip(aniNuip);
    }

    /**
     * validarExistenciaDeUnInscritoAlfaNumerico
     * @param nuip
     * @return 
     */
    @Override
    public RcnDTO validarExistenciaDeUnInscritoAlfaNumerico(String nuip) {
        // TODO Auto-generated method stub
        return manejadorPostGrabacionExpedicionRCN.validarExistenciaDeUnInscritoAlfaNumerico(nuip);
    }

    
    
    /**
     * buscarPorNAFSRCD_GestionEstados
     * HU-39
     * @param numDocIdentidadFallecido
     * @param apellido1Fallecido
     * @param apellido2Fallecido
     * @param nombre1Fallecido
     * @param nombre2Fallecido
     * @param fechaDefuncion
     * @param codSexo
     * @return 
     */
    @Override
    public List<RcdDTO> buscarPorNAFSRCD_GestionEstados(String numDocIdentidadFallecido, String apellido1Fallecido, String apellido2Fallecido, String nombre1Fallecido, String nombre2Fallecido, Date fechaDefuncion, String codSexo) {
        return manejadorGestionEstadosRCX.buscarPorNAFSRCD_GestionEstados(numDocIdentidadFallecido,  apellido1Fallecido,  apellido2Fallecido,  nombre1Fallecido,  nombre2Fallecido,  fechaDefuncion, codSexo);
    }
     

    /**
     * buscarPorNAFSRCM_GestionEstados
     * HU-39
     * @param numDocContrayente
     * @param primerApellidoContrayente
     * @param segundoApellidoContrayente
     * @param primerNombreContrayente
     * @param segundoNombreContrayente
     * @param fechaCelebracion
     * @return 
     */
    @Override
    public List<RcmDTO> buscarPorNAFSRCM_GestionEstados(String numDocContrayente, String primerApellidoContrayente, String segundoApellidoContrayente, String primerNombreContrayente, String segundoNombreContrayente, Date fechaCelebracion) {
        return manejadorGestionEstadosRCX.buscarPorNAFSRCM_GestionEstados(numDocContrayente, primerApellidoContrayente, segundoApellidoContrayente, primerNombreContrayente, segundoNombreContrayente, fechaCelebracion);
    }

             /**
     * buscarPorNAFSRCN_GestionEstados
     * HU-39
     * @param numeroDocIdentidadInscrito
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaN
     * @param codSexo
     * @return 
     */
    @Override
    public List<RcnDTO> buscarPorNAFSRCN_GestionEstados(String numeroDocIdentidadInscrito, String apellido1, String apellido2, 
            String nombre1, String nombre2, Date fechaN, String codSexo) {
        return manejadorGestionEstadosRCX.buscarPorNAFSRCN_GestionEstados(numeroDocIdentidadInscrito, apellido1, apellido2, nombre1, nombre2, fechaN, codSexo);
    }

/**
     * cambiarEstadoRCN
     * @param idRCN
     * @param estadoActual
     * @param estadoNuevo
     * @param loginUsuarioActual
     */

    @Override
    public void cambiarEstadoRCN(int idRCN, String estadoActual, String estadoNuevo, String loginUsuarioActual)
    {
        manejadorGestionEstadosRCX.cambiarEstadoRCN(idRCN, estadoActual,  estadoNuevo,  loginUsuarioActual);
    };


    /**
     * cambiarEstadoRCM
     * @param idRCM
     * @param estadoActual
     * @param estadoNuevo
     * @param loginUsuarioActual
     */
    @Override
    public void cambiarEstadoRCM(int idRCM, String estadoActual, String estadoNuevo, String loginUsuarioActual)
    {
        manejadorGestionEstadosRCX.cambiarEstadoRCM(idRCM, estadoActual,  estadoNuevo,  loginUsuarioActual);
    };

    /**
     * cambiarEstadoRCN
     * @param idRCD
     * @param estadoActual
     * @param estadoNuevo
     * @param loginUsuarioActual
     */

    @Override
    public void cambiarEstadoRCD(int idRCD, String estadoActual, String estadoNuevo, String loginUsuarioActual)
    {
        manejadorGestionEstadosRCX.cambiarEstadoRCD(idRCD, estadoActual,  estadoNuevo,  loginUsuarioActual);
    };
}
