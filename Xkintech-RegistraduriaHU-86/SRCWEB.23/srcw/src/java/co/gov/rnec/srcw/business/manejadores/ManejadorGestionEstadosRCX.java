package co.gov.rnec.srcw.business.manejadores;

import co.gov.rnec.srcw.business.dto.RcnDTO;
import co.gov.rnec.srcw.business.dto.RcdDTO;
import co.gov.rnec.srcw.business.dto.RcmDTO;
import co.gov.rnec.srcw.config.Audit;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.AdministrarGruposDAO;
import co.gov.rnec.srcw.dataaccess.dao.AuditoriaDAO;
import co.gov.rnec.srcw.dataaccess.dao.IRcmDao;
import co.gov.rnec.srcw.dataaccess.dao.IRcnDao;
import co.gov.rnec.srcw.dataaccess.dao.IRcdDao;
import co.gov.rnec.srcw.dataaccess.dao.RcdDao;
import co.gov.rnec.srcw.dataaccess.dao.RcmDao;
import co.gov.rnec.srcw.dataaccess.dao.RcnDao;
import co.gov.rnec.srcw.model.AudColumna;
import co.gov.rnec.srcw.model.AudTabla;
import co.gov.rnec.srcw.model.Auditoria;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;

/**
 * Clase encargada de hacer la lógica de negocio del módulo de Consulta de
 * Registros con estados
 *
 * @author Rau; Barrios HU-39
 */
public class ManejadorGestionEstadosRCX implements IManejadorGestionEstadosRCX, Serializable {

    private static final long serialVersionUID = 11000011L;
    private static final Logger LOG = Logger.getLogger(ManejadorGestionEstadosRCX.class.getName());
    private IRcmDao rcmDAO;
    private IRcdDao rcdDAO;
    private IRcnDao rcnDAO;

    private static final long ID_TABLA_RCD = Long.parseLong(PropertyGetter.getConfigProperty("ID_TABLA_RCD"));
    private static final long ID_TABLA_RCM = Long.parseLong(PropertyGetter.getConfigProperty("ID_TABLA_RCM"));
    private static final long ID_TABLA_RCN = Long.parseLong(PropertyGetter.getConfigProperty("ID_TABLA_RCN"));
    private static final long ID_COLUMNA_ESTADO_RCD = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_ESTADO_RCD"));
    private static final long ID_COLUMNA_ESTADO_RCM = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_ESTADO_RCM"));
    private static final long ID_COLUMNA_ESTADO_RCN = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_ESTADO_RCN"));

    /*Control de auditoria*/
    private AuditoriaDAO daoAuditoria = new AuditoriaDAO();
    private AdministrarGruposDAO daoGrupos = new AdministrarGruposDAO();

    /**
     * Constructor que inicializa los objetos de la clase
     *
     */
    public ManejadorGestionEstadosRCX() {
        rcmDAO = new RcmDao();
        rcnDAO = new RcnDao();
        rcdDAO = new RcdDao();
    }

    /**
     * HU-39 UltimoUsuario Determina cual es el ultimo usuario que modifica el
     * estado.
     */
    private String ultimoUsuario(String typeRC, Long idRCx, String lastUser) {
        List<String> histAudit = new ArrayList<>();
        switch (typeRC) {
            case "RCD":
                histAudit = daoAuditoria.consultarUltimoUsuario(new AudTabla(ID_TABLA_RCD), new AudColumna(ID_COLUMNA_ESTADO_RCD), idRCx);
                break;
            case "RCM":
                histAudit = daoAuditoria.consultarUltimoUsuario(new AudTabla(ID_TABLA_RCM), new AudColumna(ID_COLUMNA_ESTADO_RCM), idRCx);
                break;
            case "RCN":
                histAudit = daoAuditoria.consultarUltimoUsuario(new AudTabla(ID_TABLA_RCN), new AudColumna(ID_COLUMNA_ESTADO_RCN), idRCx);
                break;
        }
        if (histAudit.size() > 0) {
            //Toma el ultimo usuario que modificó el estado del RCN
            lastUser = histAudit.get(0);
            //Toma el usuario registrado de la tabla RCX
        }
        return lastUser;
    }

    /**
     * Metodo que obtiene El NAFS del Inscrito Para un RCN Esta consulta se
     * realiza en la tabla "Rcn" ; HU-39
     *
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
    public List<RcnDTO> buscarPorNAFSRCN_GestionEstados(String numeroDocIdentidadInscrito, String apellido1, String apellido2, String nombre1, String nombre2, Date fechaN, String codSexo) {
        List<Rcn> listRcn;
        listRcn = rcnDAO.buscarPorNAFSRCN_GestionEstados(numeroDocIdentidadInscrito, apellido1.toUpperCase(), apellido2.toUpperCase(), nombre1.toUpperCase(), nombre2.toUpperCase(), fechaN, codSexo);
        List<RcnDTO> listRcnDTO = new ArrayList<>();

        if ((listRcn != null && listRcn.size() > 0)) {
            for (Rcn rcn : listRcn) {
                try {
                    RcnDTO rcnDTO = new RcnDTO();
                    rcnDTO.setSerial(rcn.getSerial());
                    rcnDTO.setFechaInscripcion(rcn.getFechaInscripcion());
                    rcnDTO.setIdRCN(rcn.getIdRCN());
                    rcnDTO.setNumeroDocIdentidadInscrito(rcn.getNumeroDocIdentidadInscrito());
                    rcnDTO.setFechaNacimientoInscrito(rcn.getFechaNacimientoInscrito());
                    rcnDTO.setFechaHoraFirmaDigital(rcn.getFechaHoraFirmaDigital());
                    rcnDTO.setDescripcionEstado(rcn.getEstadoProceso().getDescripcion());
                    rcnDTO.setEstado(rcn.getEstadoProceso().getCodEstados());
                    rcnDTO.setSexo(rcn.getSexo() != null && rcn.getSexo().getDescripcion() != null ? rcn.getSexo().getDescripcion() : "");
                    rcnDTO.setTipoEventoRCX(rcn.getTipoEventoRCx() != null ? rcn.getTipoEventoRCx().getDescripcion() : "");
                    rcnDTO.setCodTipoEventoRCX(rcn.getTipoEventoRCx() != null ? rcn.getTipoEventoRCx().getCodTipoEventoRCx() : "");
                    rcnDTO.setIdRCN(rcn.getIdRCN());
                    rcnDTO.setNombresYApellidos(rcn.getPrimerNombreInscrito()
                            + (rcn.getSegundoNombreInscrito() != null && !rcn.getSegundoNombreInscrito().isEmpty() ? "  " + rcn.getSegundoNombreInscrito() : "")
                            + "  " + rcn.getPrimerApellidoInscrito()
                            + (rcn.getSegundoApellidoInscrito() != null && !rcn.getSegundoApellidoInscrito().isEmpty() ? "  " + rcn.getSegundoApellidoInscrito() : ""));
                    rcnDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.srcw"));
                    rcnDTO.setUsuarioModificacion(ultimoUsuario("RCN", Long.valueOf(rcn.getIdRCN()), rcn.getUsuarioActualizacion()));
                    listRcnDTO.add(rcnDTO);
                } catch (Exception e) {
                    LOG.log(Level.SEVERE, "Gestion estados::Carga de datos en el ciclo buscarPorNAFSRCN listRcn", e);
                }
            }
        } else {
            listRcnDTO = null;
        }

        return listRcnDTO;
    }

    /**
     * Metodo que obtiene El NAFS del Inscrito Para un RCD Esta consulta se
     * realiza en la tabla "Rcd" ; HU-39
     *
     * @param numDocIdentidadFallecido
     * @param apellido1Fallecido
     * @param apellido2Fallecido
     * @param codSexo
     * @param nombre2Fallecido
     * @param fechaDefuncion
     * @param nombre1Fallecido
     * @return
     */
    @Override
    public List<RcdDTO> buscarPorNAFSRCD_GestionEstados(String numDocIdentidadFallecido, String apellido1Fallecido, String apellido2Fallecido, String nombre1Fallecido, String nombre2Fallecido, Date fechaDefuncion,
            String codSexo) {
        List<Rcd> listRcd;
        listRcd = rcdDAO.buscarPorNAFSRCD_GestionEstados(numDocIdentidadFallecido, apellido1Fallecido.toUpperCase(), apellido2Fallecido.toUpperCase(), nombre1Fallecido.toUpperCase(), nombre2Fallecido.toUpperCase(),
                fechaDefuncion, codSexo);
        List<RcdDTO> listRcdDTO = new ArrayList<>();

        if ((listRcd != null && listRcd.size() > 0)) {
            for (Rcd rcd : listRcd) {
                try {
                    RcdDTO rcdDTO = new RcdDTO();
                    rcdDTO.setSerial(rcd.getSerial());
                    rcdDTO.setFechaInscripcion(rcd.getFechaInscripcion());
                    rcdDTO.setNumeroDocIdentidadFallecido(rcd.getNumDocIdentidadFallecido());
                    rcdDTO.setFechaDefuncion(rcd.getFechaDefuncion());
                    rcdDTO.setFechaHoraFirmaDigital(rcd.getFechaHoraFirmaDigital());
                    rcdDTO.setEstado(rcd.getEstadoProceso().getCodEstados());
                    rcdDTO.setDescripcionEstado(rcd.getEstadoProceso().getDescripcion());
                    rcdDTO.setSexo(rcd.getSexo() != null && rcd.getSexo().getDescripcion() != null ? rcd.getSexo().getDescripcion() : "");
                    rcdDTO.setTipoEventoRCX(rcd.getTipoEventoRCx() != null ? rcd.getTipoEventoRCx().getDescripcion() : "");
                    rcdDTO.setCodTipoEventoRCX(rcd.getTipoEventoRCx() != null ? rcd.getTipoEventoRCx().getCodTipoEventoRCx() : "");
                    rcdDTO.setIdRCD(rcd.getIdRCD());
                    rcdDTO.setNombresYApellidos(rcd.getNombre1Fallecido()
                            + (rcd.getNombre2Fallecido() != null && !rcd.getNombre1Fallecido().isEmpty() ? "  " + rcd.getNombre2Fallecido() : "")
                            + "  " + rcd.getApellido1Fallecido()
                            + (rcd.getApellido2Fallecido() != null && !rcd.getApellido2Fallecido().isEmpty() ? "  " + rcd.getApellido2Fallecido() : ""));
                    rcdDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.srcw"));
                    rcdDTO.setUsuarioModificacion(ultimoUsuario("RCD", Long.valueOf(rcd.getIdRCD()), rcd.getUsuarioActualizacion()));
                    listRcdDTO.add(rcdDTO);
                } catch (Exception e) {
                    LOG.log(Level.SEVERE, "Gestion estados::Carga de datos en el ciclo buscarPorNAFSRCD_GestionEstados listRcd", e);
                }
            }
        } else {
            listRcdDTO = null;
        }
        return listRcdDTO;
    }

    /**
     * Metodo que obtiene El NAFS del Inscrito Para un RCM Esta consulta se
     * realiza en la tabla "Rcm" ; HU-39
     *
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
        List<Rcm> listRcm;
        listRcm = rcmDAO.buscarPorNAFSRCM_GestionEstados(numDocContrayente, primerApellidoContrayente.toUpperCase(), segundoApellidoContrayente.toUpperCase(), primerNombreContrayente.toUpperCase(), segundoNombreContrayente.toUpperCase(), fechaCelebracion);
        List<RcmDTO> listRcmDTO = new ArrayList<>();

        if ((listRcm != null && listRcm.size() > 0)) {
            for (Rcm rcm : listRcm) {
                try {
                    RcmDTO rcmDTO = new RcmDTO();
                    rcmDTO.setSerial(rcm.getSerial());
                    rcmDTO.setFechaInscripcion(rcm.getFechaInscripcion());
                    rcmDTO.setNumDocContrayente(rcm.getNumDocContrayente());
                    rcmDTO.setNumDocDeLaContrayente(rcm.getNumDocDeLaContrayente());
                    rcmDTO.setFechaCelebracionMatrimonio(rcm.getFechaCelebracionMatrimonio());
                    rcmDTO.setFechaHoraFirmaDigital(rcm.getFechaHoraFirmaDigital());
                    rcmDTO.setDescripcionEstado(rcm.getEstadoProceso().getDescripcion());
                    rcmDTO.setEstado(rcm.getEstadoProceso().getCodEstados());
                    rcmDTO.setTipoEventoRCX(rcm.getTipoEventoRCx() != null ? rcm.getTipoEventoRCx().getDescripcion() : "");
                    rcmDTO.setCodTipoEventoRCX(rcm.getTipoEventoRCx() != null ? rcm.getTipoEventoRCx().getCodTipoEventoRCx() : "");
                    rcmDTO.setIdRCM(rcm.getIdRCM());
                    rcmDTO.setNombresYApellidosContrayente(rcm.getPrimerNombreContrayente()
                            + (rcm.getSegundoNombreContrayente() != null && !rcm.getSegundoNombreContrayente().isEmpty() ? "  " + rcm.getSegundoNombreContrayente() : "")
                            + "  " + rcm.getPrimerApellidoContrayente()
                            + (rcm.getSegundoApellidoContrayente() != null && !rcm.getSegundoApellidoContrayente().isEmpty() ? "  " + rcm.getSegundoApellidoContrayente() : ""));
                    rcmDTO.setNombresYApellidosDeLaContrayente(rcm.getPrimerNombreDeLaContrayente()
                            + (rcm.getSegundoNombreDeLaContrayente() != null && !rcm.getSegundoNombreDeLaContrayente().isEmpty() ? "  " + rcm.getSegundoNombreDeLaContrayente() : "")
                            + "  " + rcm.getPrimerApellidoDeLaContrayente()
                            + (rcm.getSegundoApellidoContrayente() != null && !rcm.getSegundoApellidoContrayente().isEmpty() ? "  " + rcm.getSegundoApellidoContrayente() : ""));
                    rcmDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.srcw"));
                    rcmDTO.setUsuarioModificacion(ultimoUsuario("RCM", Long.valueOf(rcm.getIdRCM()), rcm.getUsuarioActualizacion()));
                    listRcmDTO.add(rcmDTO);
                } catch (Exception e) {
                    LOG.log(Level.SEVERE, "Gestión estados::Carga de datos en el ciclo buscarPorNAFSRCN listRcm", e);
                }
            }

        } else {
            listRcmDTO = null;
        }

        return listRcmDTO;
    }

    private void insertarAuditoria(String loginUser, AudTabla idTabla, AudColumna idColumn, String oldValue, String newValue, Long recordId) {
        SgrUsuario user;
        user = daoGrupos.buscarUsuario(loginUser);
        Auditoria a = new Auditoria();
        a.setFechaCambio(new Date());
        a.setIdUsuario(user);
        a.setIdTabla(idTabla);
        a.setIdColumna(idColumn);
        a.setValorAnterior(oldValue);
        a.setValorNuevo(newValue);
        a.setIdRegistroModificado(recordId);
        try {
            daoAuditoria.create(a);
        } catch (Exception ex) {
            Logger.getLogger(Audit.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @Override
    public void cambiarEstadoRCN(int idRCN, String estadoActual, String nuevoEstado, String loginUsuarioActual) {
        try {
            insertarAuditoria(loginUsuarioActual, new AudTabla(ID_TABLA_RCN), new AudColumna(ID_COLUMNA_ESTADO_RCN), estadoActual, nuevoEstado, Long.valueOf(idRCN));
            rcnDAO.cambiarEstado(idRCN, nuevoEstado, loginUsuarioActual);
        } catch (Exception ex) {
            Logger.getLogger(Audit.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @Override
    public void cambiarEstadoRCD(int idRCD, String estadoActual, String nuevoEstado, String loginUsuarioActual) {
        try {
            insertarAuditoria(loginUsuarioActual, new AudTabla(ID_TABLA_RCD), new AudColumna(ID_COLUMNA_ESTADO_RCD), estadoActual, nuevoEstado, Long.valueOf(idRCD));
            rcdDAO.cambiarEstado(idRCD, nuevoEstado, loginUsuarioActual);
        } catch (Exception ex) {
            Logger.getLogger(Audit.class
                    .getName()).log(Level.SEVERE, null, ex);
        }
    }

    @Override
    public void cambiarEstadoRCM(int idRCM, String estadoActual, String nuevoEstado, String loginUsuarioActual) {
        try {
            if (nuevoEstado != null) {
                insertarAuditoria(loginUsuarioActual, new AudTabla(ID_TABLA_RCM), new AudColumna(ID_COLUMNA_ESTADO_RCM), estadoActual, nuevoEstado, Long.valueOf(idRCM));
                rcmDAO.cambiarEstado(idRCM, nuevoEstado, loginUsuarioActual);
            }
        } catch (Exception ex) {
            Logger.getLogger(Audit.class
                    .getName()).log(Level.SEVERE, null, ex);
        }
    }
}
