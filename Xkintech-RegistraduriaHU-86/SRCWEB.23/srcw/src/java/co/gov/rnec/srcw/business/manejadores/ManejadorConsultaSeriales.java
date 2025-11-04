package co.gov.rnec.srcw.business.manejadores;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import co.gov.rnec.srcw.business.dto.AniDTO;
import co.gov.rnec.srcw.business.dto.RcdDTO;
import co.gov.rnec.srcw.business.dto.RcmDTO;
import co.gov.rnec.srcw.business.dto.RcnDTO;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.AniDao;
import co.gov.rnec.srcw.dataaccess.dao.IAniDao;
import co.gov.rnec.srcw.dataaccess.dao.IOficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.IRcdDao;
import co.gov.rnec.srcw.dataaccess.dao.IRcmDao;
import co.gov.rnec.srcw.dataaccess.dao.IRcnDao;
import co.gov.rnec.srcw.dataaccess.dao.IViewLugarNacimientoDao;
import co.gov.rnec.srcw.dataaccess.dao.IVniprcnDao;
import co.gov.rnec.srcw.dataaccess.dao.IVrcdDao;
import co.gov.rnec.srcw.dataaccess.dao.IVrcmDao;
import co.gov.rnec.srcw.dataaccess.dao.IVrcnDao;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.OficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.RcdDao;
import co.gov.rnec.srcw.dataaccess.dao.RcmDao;
import co.gov.rnec.srcw.dataaccess.dao.RcnDao;
import co.gov.rnec.srcw.dataaccess.dao.ViewLugarNacimientoDao;
import co.gov.rnec.srcw.dataaccess.dao.VniprcnDao;
import co.gov.rnec.srcw.dataaccess.dao.VrcdDao;
import co.gov.rnec.srcw.dataaccess.dao.VrcmDao;
import co.gov.rnec.srcw.dataaccess.dao.VrcnDao;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.ViewLugarNacimiento;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;

/**
 * Clase encargada de hacer la lógica de negocio del módulo de Consulta de
 * Seriales
 *
 * <p>Modificación:</p>
 * <ul>
 * <li>Se añade el metodo {@link #completarZeros(java.lang.String, java.lang.String) completarZeros}</li>
 * </ul>
 * <p>José Polo - 2018-03-14.</p>
 *
 *
 * @author Mauricio Tascon
 */
public class ManejadorConsultaSeriales implements IManejadorConsultaSeriales, Serializable {

    /**
     * serialVersionUID
     */
    private static final long serialVersionUID = 11000011L;
    /**
     * Logger
     */
    private static final Logger LOG = Logger.getLogger(ManejadorConsultaSeriales.class.getName());
    /**
     * IOficinaDao
     */
    private IOficinaDao oficinaDAO;
    /**
     * IRcnDao
     */
    private IRcnDao rcnDAO;
    /**
     * IRcdDao
     */
    private IRcdDao rcdDAO;
    /**
     * IRcmDao
     */
    private IRcmDao rcmDAO;
    /**
     * IVrcmDao
     */
    private IVrcmDao vrcmDao;
    /**
     * IVrcnDao
     */
    private IVrcnDao vrcnDao;
    /**
     * IVrcdDao
     */
    private IVrcdDao vrcdDao;
    /**
     * IVniprcnDao
     */
    private IVniprcnDao vniprcnDao;
    /**
     * IViewLugarNacimientoDao
     */
    private IViewLugarNacimientoDao lugarDao;
    /**
     * Ani
     */
    private Ani ani;
    /**
     * IAniDao
     */
    private IAniDao aniDao;
    /**
     * AniDTO
     */
    private AniDTO aniDTO = null;

    private final String CEDULA_DE_CIUDADANIA = PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA");
    private final String TARJETA_DE_IDENTIDAD = PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD");
    private final int DIGITOS_CC = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_CC"));
    private final int DIGITOS_MIN_TI = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_MIN_TI"));

    /**
     * Constructor que inicializa los objetos de la clase
     *
     * @param oficinas
     * @param usuario
     */
    public ManejadorConsultaSeriales(Oficina oficinas, String usuario) {
        oficinaDAO = new OficinaDao();
        rcmDAO = new RcmDao();
        rcnDAO = new RcnDao();
        rcdDAO = new RcdDao();
        vrcmDao = new VrcmDao(oficinas, usuario);
        vrcnDao = new VrcnDao(oficinas, usuario);
        vrcdDao = new VrcdDao(oficinas, usuario);
        vniprcnDao = new VniprcnDao(oficinas, usuario);
        lugarDao = new ViewLugarNacimientoDao();
        ani = new Ani();
    }

    /**
     * valida la existencia de un inscrito por rcn por madre a partir de un nuip
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se modifica el método para que solo llame a
     * vniprcnDao.validarExistenciaDeUnInscritoPorMadre(nuip) cuando el
     * webservice no este activo</li>
     * </ul>
     * <p>José Polo - 2017-11-09.</p>
     *
     * @param nuip
     * @return
     */
    @Override
    public List<RcnDTO> validarExistenciaDeUnInscritoPorRcnPorMadre(String nuip) {
        Short codDepto = 0;

        List<RcnDTO> listRcnDTO = new ArrayList<RcnDTO>();
        List<Rcn> listRcn;
        List<SircRCNNuip> listVrcn;
        List<SircRCNNip> listVniprcn = null;

        try {
            listRcn = rcnDAO.validarExistenciaDeUnInscritoPorMadre(nuip);
            listVrcn = vrcnDao.validarExistenciaDeUnInscritoPorMadre(nuip);

            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                listVniprcn = vniprcnDao.validarExistenciaDeUnInscritoPorMadre(nuip);
            }
            if ((listRcn != null && listRcn.size() > 0) || (listVrcn != null && listVrcn.size() > 0) || (listVniprcn != null && listVniprcn.size() > 0)) {
                if (listRcn != null && listRcn.size() > 0) {
                    for (Rcn rcn : listRcn) {
                        try {
                            RcnDTO rcnDTO = new RcnDTO();
                            rcnDTO.setIdRCN(rcn.getIdRCN());
                            rcnDTO.setTomo(rcn.getTomo());
                            rcnDTO.setFolio(rcn.getFolio());
                            rcnDTO.setSerial(rcn.getSerial());
                            rcnDTO.setFechaInscripcion(rcn.getFechaInscripcion());

                            rcnDTO.setFechaNacimientoInscrito(rcn.getFechaNacimientoInscrito());

                            rcnDTO.setNumeroDocIdentidadInscrito(rcn.getNumeroDocIdentidadInscrito());
                            rcnDTO.setPrimerApellidoInscrito(rcn.getPrimerApellidoInscrito());
                            rcnDTO.setSegundoApellidoInscrito(rcn.getSegundoApellidoInscrito() != null ? rcn.getSegundoApellidoInscrito() : "");
                            rcnDTO.setPrimerNombreInscrito(rcn.getPrimerNombreInscrito());
                            rcnDTO.setSegundoNombreInscrito(rcn.getSegundoNombreInscrito() != null ? rcn.getSegundoNombreInscrito() : "");

                            rcnDTO.setSexo(rcn.getSexo() != null && rcn.getSexo().getDescripcion() != null ? rcn.getSexo().getDescripcion() : "");
                            rcnDTO.setDescripcionOficina(rcn.getCodOficina() != null ? rcn.getCodOficina().getDescripcion() : "");
                            rcnDTO.setTipoEventoRCX(rcn.getTipoEventoRCx() != null ? rcn.getTipoEventoRCx().getDescripcion() : "");
                            rcnDTO.setEstado(rcn.getEstadoProceso() != null ? rcn.getEstadoProceso().getDescripcion() : "");

                            rcnDTO.setNombresYApellidos(rcn.getPrimerNombreInscrito()
                                    + (rcn.getSegundoNombreInscrito() != null && !rcn.getSegundoNombreInscrito().isEmpty() ? "  " + rcn.getSegundoNombreInscrito() : "")
                                    + "  " + rcn.getPrimerApellidoInscrito()
                                    + (rcn.getSegundoApellidoInscrito() != null && !rcn.getSegundoApellidoInscrito().isEmpty() ? "  " + rcn.getSegundoApellidoInscrito() : ""));

                            rcnDTO.setDescPais(rcn.getPaisNacimientoInscrito().getCodPais() != null ? rcn.getPaisNacimientoInscrito().getDescripcion() : "");
                            rcnDTO.setDescDepto(rcn.getDeptoNacimientoInscrito() != null && rcn.getDeptoNacimientoInscrito().getCodDepto() > 0 ? rcn.getDeptoNacimientoInscrito().getDescripcion() : "");
                            rcnDTO.setDescMpio(rcn.getMpioNacimientoInscrito().getCodMpio() != null ? rcn.getMpioNacimientoInscrito().getDescripcion() : "");

                            rcnDTO.setLugarDeNacimiento(rcnDTO.getDescPais() + " " + rcnDTO.getDescDepto() + " " + rcnDTO.getDescMpio());
                            rcnDTO.setNotas(rcn.getNotas());

                            rcnDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.srcw"));

                            listRcnDTO.add(rcnDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo validarExistenciaDeUnInscritoPorRcnPorMadre listRcn", e);
                        }
                    }
                }

                if (listVrcn != null && listVrcn.size() > 0) {
                    int idRcnTemporal = 0;
                    JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
                    Sexo s;

                    for (SircRCNNuip vrcn : listVrcn) {
                        try {
                            RcnDTO rcnDTO = new RcnDTO();
                            IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                            ViewLugarNacimiento nacimiento;
                            Oficina oficina;

                            rcnDTO.setIdRCN(idRcnTemporal--);
                            rcnDTO.setSerial(vrcn.getSerial());
                            rcnDTO.setFechaInscripcion(vrcn.getFechaInscripcion());
                            rcnDTO.setCodOficina(vrcn.getCodOficina());

                            rcnDTO.setClaseDoc(vrcn.getClaseDoc());
                            rcnDTO.setNumeroDocIdentidadInscrito(vrcn.getNumDoc());
                            rcnDTO.setPrimerApellidoInscrito(vrcn.getApellido1());
                            rcnDTO.setSegundoApellidoInscrito(vrcn.getApellido2() != null ? vrcn.getApellido2() : "");
                            rcnDTO.setPrimerNombreInscrito(vrcn.getNombre1());
                            rcnDTO.setSegundoNombreInscrito(vrcn.getNombre2() != null ? vrcn.getNombre2() : "");

                            rcnDTO.setFechaNacimientoInscrito(vrcn.getFechaNacimiento());

                            s = vrcn.getSexo() != null ? daoSexo.find(vrcn.getSexo()) : null;

                            rcnDTO.setSexo(s != null ? s.getDescripcion() : "");
                            rcnDTO.setGrupoSanguineo(vrcn.getGrupoSang());
                            rcnDTO.setFactorRh(vrcn.getGrupoSang());

                            rcnDTO.setEstado(vrcn.getEstado());

                            rcnDTO.setNombresYApellidos(vrcn.getNombre1()
                                    + (vrcn.getNombre2() != null && !vrcn.getNombre2().isEmpty() ? "  " + vrcn.getNombre2() : "")
                                    + "  " + vrcn.getApellido1()
                                    + (vrcn.getApellido2() != null && !vrcn.getApellido2().isEmpty() ? "  " + vrcn.getApellido2() : ""));

                            oficina = oficinaDAO.obtenerOficinaporId(vrcn.getCodOficina());

                            if (oficina != null && oficina.getCodOficina() != null) {
                                rcnDTO.setDescripcionOficina(oficina.getDescripcion());
                            }

                            rcnDTO.setCodPais(vrcn.getPaisNacimiento());
                            rcnDTO.setCodDpto(vrcn.getDeptoNacimiento() != null ? vrcn.getDeptoNacimiento() : new Short("0"));
                            rcnDTO.setCodMpio(vrcn.getMpioNacimiento());
                            rcnDTO.setCodCorreg(vrcn.getCorregNacimiento());

                            codDepto = vrcn.getDeptoNacimiento();
                            nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vrcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vrcn.getMpioNacimiento());

                            if (nacimiento == null) {
                                nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vrcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vrcn.getMpioNacimiento());
                            }

                            if (nacimiento == null) {
                                Pais p = lugarNacimientoDao.consultarPais(vrcn.getPaisNacimiento());
                                Depto d = lugarNacimientoDao.consultarDepto(codDepto != null ? codDepto : 0);
                                Mpio m = lugarNacimientoDao.consultarMpio(vrcn.getMpioNacimiento());

                                if (m == null) {
                                    JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                                    daoMpio.find("Mpio.findByPaisMpioDepto",
                                            new String[]{"pais", "depto", "mpio"},
                                            vrcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vrcn.getMpioNacimiento());
                                }

                                if (p != null || d != null || m != null) {
                                    nacimiento = new ViewLugarNacimiento();
                                    nacimiento.setCodPais(p != null ? p.getCodPais() : null);
                                    nacimiento.setDescPais(p != null ? p.getDescripcion() : null);
                                    nacimiento.setCodDepto(d != null ? d.getCodDepto() : null);
                                    nacimiento.setDescDepto(d != null ? d.getDescripcion() : null);
                                    nacimiento.setCodMpio(m != null ? m.getCodMpio() : null);
                                    nacimiento.setDescMpio(m != null ? m.getDescripcion() : null);
                                }
                            }

                            rcnDTO.setDescPais(nacimiento != null && nacimiento.getDescPais() != null ? nacimiento.getDescPais() : "");
                            rcnDTO.setDescDepto(nacimiento != null && nacimiento.getCodDepto() != null && nacimiento.getCodDepto() > 0 ? nacimiento.getDescDepto() : "");
                            rcnDTO.setDescMpio(nacimiento != null && nacimiento.getDescMpio() != null ? nacimiento.getDescMpio() : "");

                            rcnDTO.setLugarDeNacimiento(rcnDTO.getDescPais() + " " + rcnDTO.getDescDepto() + " " + rcnDTO.getDescMpio());

                            rcnDTO.setClaseDocMadre(vrcn.getClaseDocMadre());
                            rcnDTO.setNumDocIdentidadMadre(vrcn.getNumDocMadre());
                            rcnDTO.setPrimerApellidoMadre(vrcn.getPrimerApellidoMadre());
                            rcnDTO.setSegundoApellidoMadre(vrcn.getSegundoApellidoMadre());
                            rcnDTO.setPrimerNombreMadre(vrcn.getPrimerNombreMadre());
                            rcnDTO.setSegundoNombreMadre(vrcn.getSegundoNombreMadre());
                            rcnDTO.setPrimeraNacionalidadMadre(vrcn.getPrimeraNacionalidadMadre());
                            rcnDTO.setSegundaNacionalidadMadre(vrcn.getSegundaNacionalidadMadre());

                            rcnDTO.setClaseDocPadre(vrcn.getClaseDocPadre());
                            rcnDTO.setNumeroDocIdentidadPadre(vrcn.getNumDocPadre());
                            rcnDTO.setPrimerApellidoPadre(vrcn.getPrimerApellidoPadre());
                            rcnDTO.setSegundoApellidoPadre(vrcn.getSegundoApellidoPadre());
                            rcnDTO.setPrimerNombrePadre(vrcn.getPrimerNombrePadre());
                            rcnDTO.setSegundoNombrePadre(vrcn.getSegundoNombrePadre());
                            rcnDTO.setPrimeraNacionalidadPadre(vrcn.getPrimeraNacionalidadPadre());
                            rcnDTO.setSegundaNacionalidadPadre(vrcn.getSegundaNacionalidadPadre());

                            rcnDTO.setTipoDeclarante(vrcn.getTipoDeclarante());
                            rcnDTO.setCodDeclaranteJuridico(vrcn.getTipoDeclaranteJuridico());
                            rcnDTO.setClaseDocDenunciante(vrcn.getClaseDocDeclarante());
                            rcnDTO.setNumDocIdentidadDeclarante(vrcn.getNumDocDeclarante());
                            rcnDTO.setPrimerApellidoDeclarante(vrcn.getPrimerApellidoDeclarante());
                            rcnDTO.setSegundoApellidoDeclarante(vrcn.getSegundoApellidoDeclarante());
                            rcnDTO.setPrimerNombreDeclarante(vrcn.getPrimerNombreDeclarante());
                            rcnDTO.setSegundoNombreDeclarante(vrcn.getSegundoNombreDeclarante());

                            rcnDTO.setClaseDocTestigo1(vrcn.getClaseDocTestigo1());
                            rcnDTO.setNumDocIdentidadTestigo1(vrcn.getNumDocTestigo1());
                            rcnDTO.setPrimerApellidoTestigo1(vrcn.getPrimerApellidoTestigo1());
                            rcnDTO.setSegundoApellidoTestigo1(vrcn.getSegundoApellidoTestigo1());
                            rcnDTO.setPrimerNombreTestigo1(vrcn.getPrimerNombreTestigo1());
                            rcnDTO.setSegundoNombreTestigo1(vrcn.getSegundoNombreTestigo1());

                            rcnDTO.setClaseDocTestigo2(vrcn.getClaseDocTestigo2());
                            rcnDTO.setNumDocIdentidadTestigo2(vrcn.getNumDocTestigo2());
                            rcnDTO.setPrimerApellidoTestigo2(vrcn.getPrimerApellidoTestigo2());
                            rcnDTO.setSegundoApellidoTestigo2(vrcn.getSegundoApellidoTestigo2());
                            rcnDTO.setPrimerNombreTestigo2(vrcn.getPrimerNombreTestigo2());
                            rcnDTO.setSegundoNombreTestigo2(vrcn.getSegundoNombreTestigo2());

                            rcnDTO.setTipoDocAntecedente(vrcn.getTipoDocAntecedente());
                            rcnDTO.setNumCertificadoNacidoVivo(vrcn.getNumCertificadoNacidoVivo());
                            rcnDTO.setNombreFuncionarioAutoriza(vrcn.getNombreFuncionarioAutoriza());

                            rcnDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.sirc"));

                            listRcnDTO.add(rcnDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo validarExistenciaDeUnInscritoPorRcnPorMadre listVrcn", e);
                        }
                    }
                }

                if (listVniprcn != null && listVniprcn.size() > 0) {
                    int idRcnTemporal = 0;
                    JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
                    Sexo s;

                    for (SircRCNNip vniprcn : listVniprcn) {
                        try {
                            RcnDTO rcnDTO = new RcnDTO();
                            IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                            ViewLugarNacimiento nacimiento;
                            Oficina oficina;

                            rcnDTO.setIdRCN(idRcnTemporal--);
                            rcnDTO.setSerial(vniprcn.getSerial());
                            rcnDTO.setFechaInscripcion(vniprcn.getFechaInscripcion());
                            rcnDTO.setCodOficina(vniprcn.getCodOficina());

                            rcnDTO.setClaseDoc(vniprcn.getClaseDoc());
                            rcnDTO.setNumeroDocIdentidadInscrito(vniprcn.getNip());
                            rcnDTO.setPrimerApellidoInscrito(vniprcn.getApellido1());
                            rcnDTO.setSegundoApellidoInscrito(vniprcn.getApellido2() != null ? vniprcn.getApellido2() : "");
                            rcnDTO.setPrimerNombreInscrito(vniprcn.getNombre1());
                            rcnDTO.setSegundoNombreInscrito(vniprcn.getNombre2() != null ? vniprcn.getNombre2() : "");

                            rcnDTO.setFechaNacimientoInscrito(vniprcn.getFechaNacimiento());

                            s = vniprcn.getSexo() != null ? daoSexo.find(vniprcn.getSexo()) : null;

                            rcnDTO.setSexo(s != null ? s.getDescripcion() : "");
                            rcnDTO.setGrupoSanguineo(vniprcn.getGrupoSang());
                            rcnDTO.setFactorRh(vniprcn.getGrupoSang());

                            rcnDTO.setEstado(vniprcn.getEstado());

                            rcnDTO.setNombresYApellidos(vniprcn.getNombre1()
                                    + (vniprcn.getNombre2() != null && !vniprcn.getNombre2().isEmpty() ? "  " + vniprcn.getNombre2() : "")
                                    + "  " + vniprcn.getApellido1()
                                    + (vniprcn.getApellido2() != null && !vniprcn.getApellido2().isEmpty() ? "  " + vniprcn.getApellido2() : ""));

                            oficina = oficinaDAO.obtenerOficinaporId(vniprcn.getCodOficina());

                            if (oficina != null && oficina.getCodOficina() != null) {
                                rcnDTO.setDescripcionOficina(oficina.getDescripcion());
                            }

                            rcnDTO.setCodPais(vniprcn.getPaisNacimiento());
                            rcnDTO.setCodDpto(vniprcn.getDeptoNacimiento() != null ? vniprcn.getDeptoNacimiento() : 0);
                            rcnDTO.setCodMpio(vniprcn.getMpioNacimiento());
                            rcnDTO.setCodCorreg(vniprcn.getCorregNacimiento());

                            codDepto = vniprcn.getDeptoNacimiento();
                            nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vniprcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vniprcn.getMpioNacimiento());

                            if (nacimiento == null) {
                                nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vniprcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vniprcn.getMpioNacimiento());
                            }

                            if (nacimiento == null) {
                                Pais p = lugarNacimientoDao.consultarPais(vniprcn.getPaisNacimiento());
                                Depto d = lugarNacimientoDao.consultarDepto(codDepto != null ? codDepto : 0);
                                Mpio m = lugarNacimientoDao.consultarMpio(vniprcn.getMpioNacimiento());

                                if (m == null) {
                                    JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                                    daoMpio.find("Mpio.findByPaisMpioDepto",
                                            new String[]{"pais", "depto", "mpio"},
                                            vniprcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vniprcn.getMpioNacimiento());
                                }

                                if (p != null || d != null || m != null) {
                                    nacimiento = new ViewLugarNacimiento();
                                    nacimiento.setCodPais(p != null ? p.getCodPais() : null);
                                    nacimiento.setDescPais(p != null ? p.getDescripcion() : null);
                                    nacimiento.setCodDepto(d != null ? d.getCodDepto() : null);
                                    nacimiento.setDescDepto(d != null ? d.getDescripcion() : null);
                                    nacimiento.setCodMpio(m != null ? m.getCodMpio() : null);
                                    nacimiento.setDescMpio(m != null ? m.getDescripcion() : null);
                                }
                            }

                            rcnDTO.setDescPais(nacimiento != null && nacimiento.getDescPais() != null ? nacimiento.getDescPais() : "");
                            rcnDTO.setDescDepto(nacimiento != null && nacimiento.getCodDepto() != null && nacimiento.getCodDepto() > 0 ? nacimiento.getDescDepto() : "");
                            rcnDTO.setDescMpio(nacimiento != null && nacimiento.getDescMpio() != null ? nacimiento.getDescMpio() : "");

                            rcnDTO.setLugarDeNacimiento(rcnDTO.getDescPais() + " " + rcnDTO.getDescDepto() + " " + rcnDTO.getDescMpio());

                            rcnDTO.setClaseDocMadre(vniprcn.getClaseDocMadre());
                            rcnDTO.setNumDocIdentidadMadre(vniprcn.getNumDocMadre());
                            rcnDTO.setPrimerApellidoMadre(vniprcn.getPrimerApellidoMadre());
                            rcnDTO.setSegundoApellidoMadre(vniprcn.getSegundoApellidoMadre());
                            rcnDTO.setPrimerNombreMadre(vniprcn.getPrimerNombreMadre());
                            rcnDTO.setSegundoNombreMadre(vniprcn.getSegundoNombreMadre());
                            rcnDTO.setPrimeraNacionalidadMadre(vniprcn.getPrimeraNacionalidadMadre());
                            rcnDTO.setSegundaNacionalidadMadre(vniprcn.getSegundaNacionalidadMadre());

                            rcnDTO.setClaseDocPadre(vniprcn.getClaseDocPadre());
                            rcnDTO.setNumeroDocIdentidadPadre(vniprcn.getNumDocPadre());
                            rcnDTO.setPrimerApellidoPadre(vniprcn.getPrimerApellidoPadre());
                            rcnDTO.setSegundoApellidoPadre(vniprcn.getSegundoApellidoPadre());
                            rcnDTO.setPrimerNombrePadre(vniprcn.getPrimerNombrePadre());
                            rcnDTO.setSegundoNombrePadre(vniprcn.getSegundoNombrePadre());
                            rcnDTO.setPrimeraNacionalidadPadre(vniprcn.getPrimeraNacionalidadPadre());
                            rcnDTO.setSegundaNacionalidadPadre(vniprcn.getSegundaNacionalidadPadre());

                            rcnDTO.setTipoDeclarante(vniprcn.getTipoDeclarante());
                            rcnDTO.setCodDeclaranteJuridico(vniprcn.getTipoDeclaranteJuridico());
                            rcnDTO.setClaseDocDenunciante(vniprcn.getClaseDocDeclarante());
                            rcnDTO.setNumDocIdentidadDeclarante(vniprcn.getNumDocDeclarante());
                            rcnDTO.setPrimerApellidoDeclarante(vniprcn.getPrimerApellidoDeclarante());
                            rcnDTO.setSegundoApellidoDeclarante(vniprcn.getSegundoApellidoDeclarante());
                            rcnDTO.setPrimerNombreDeclarante(vniprcn.getPrimerNombreDeclarante());
                            rcnDTO.setSegundoNombreDeclarante(vniprcn.getSegundoNombreDeclarante());

                            rcnDTO.setClaseDocTestigo1(vniprcn.getClaseDocTestigo1());
                            rcnDTO.setNumDocIdentidadTestigo1(vniprcn.getNumDocTestigo1());
                            rcnDTO.setPrimerApellidoTestigo1(vniprcn.getPrimerApellidoTestigo1());
                            rcnDTO.setSegundoApellidoTestigo1(vniprcn.getSegundoApellidoTestigo1());
                            rcnDTO.setPrimerNombreTestigo1(vniprcn.getPrimerNombreTestigo1());
                            rcnDTO.setSegundoNombreTestigo1(vniprcn.getSegundoNombreTestigo1());

                            rcnDTO.setClaseDocTestigo2(vniprcn.getClaseDocTestigo2());
                            rcnDTO.setNumDocIdentidadTestigo2(vniprcn.getNumDocTestigo2());
                            rcnDTO.setPrimerApellidoTestigo2(vniprcn.getPrimerApellidoTestigo2());
                            rcnDTO.setSegundoApellidoTestigo2(vniprcn.getSegundoApellidoTestigo2());
                            rcnDTO.setPrimerNombreTestigo2(vniprcn.getPrimerNombreTestigo2());
                            rcnDTO.setSegundoNombreTestigo2(vniprcn.getSegundoNombreTestigo2());

                            rcnDTO.setTipoDocAntecedente(vniprcn.getTipoDocAntecedente());
                            rcnDTO.setNumCertificadoNacidoVivo(vniprcn.getNumCertificadoNacidoVivo());
                            rcnDTO.setNombreFuncionarioAutoriza(vniprcn.getNombreFuncionarioAutoriza());

                            rcnDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.sirc"));

                            listRcnDTO.add(rcnDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo validarExistenciaDeUnInscritoPorRcnPorMadre listVniprcn", e);
                        }
                    }
                }
            } else {
                listRcnDTO = null;
            }
        } catch (Exception e) {
            Logger.getLogger(ManejadorPostGrabacionExpedicionRCN.class.getName()).log(Level.SEVERE,
                    null, e);
        }

        return listRcnDTO;
    }

    /**
     * validar existencia de un inscrito por rcn por padre
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se modifica el método para que solo llame a
     * vniprcnDao.validarExistenciaDeUnInscritoPorPadre(nuip) cuando el
     * webservice no este activo</li>
     * </ul>
     * <p>José Polo - 2017-11-09.</p>
     *
     * @param nuip
     * @return
     */
    @Override
    public List<RcnDTO> validarExistenciaDeUnInscritoPorRcnPorPadre(String nuip) {
        Short codDepto = 0;

        List<RcnDTO> listRcnDTO = new ArrayList<RcnDTO>();
        List<Rcn> listRcn;
        List<SircRCNNuip> listVrcn;
        List<SircRCNNip> listVniprcn = null;

        try {
            listRcn = rcnDAO.validarExistenciaDeUnInscritoPorPadre(nuip);
            listVrcn = vrcnDao.validarExistenciaDeUnInscritoPorPadre(nuip);
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                listVniprcn = vniprcnDao.validarExistenciaDeUnInscritoPorPadre(nuip);
            }

            if ((listRcn != null && listRcn.size() > 0) || (listVrcn != null && listVrcn.size() > 0) || (listVniprcn != null && listVniprcn.size() > 0)) {
                if (listRcn != null && listRcn.size() > 0) {
                    for (Rcn rcn : listRcn) {
                        try {
                            RcnDTO rcnDTO = new RcnDTO();
                            rcnDTO.setIdRCN(rcn.getIdRCN());
                            rcnDTO.setNotas(rcn.getNotas());
                            rcnDTO.setTomo(rcn.getTomo());
                            rcnDTO.setFolio(rcn.getFolio());
                            rcnDTO.setSerial(rcn.getSerial());
                            rcnDTO.setNumeroDocIdentidadInscrito(rcn.getNumeroDocIdentidadInscrito());
                            rcnDTO.setFechaInscripcion(rcn.getFechaInscripcion());
                            rcnDTO.setFechaNacimientoInscrito(rcn.getFechaNacimientoInscrito());
                            rcnDTO.setPrimerApellidoInscrito(rcn.getPrimerApellidoInscrito());
                            rcnDTO.setSegundoApellidoInscrito(rcn.getSegundoApellidoInscrito() != null ? rcn.getSegundoApellidoInscrito() : "");
                            rcnDTO.setPrimerNombreInscrito(rcn.getPrimerNombreInscrito());
                            rcnDTO.setSegundoNombreInscrito(rcn.getSegundoNombreInscrito() != null ? rcn.getSegundoNombreInscrito() : "");
                            rcnDTO.setSexo(rcn.getSexo() != null && rcn.getSexo().getDescripcion() != null ? rcn.getSexo().getDescripcion() : "");
                            rcnDTO.setDescripcionOficina(rcn.getCodOficina() != null ? rcn.getCodOficina().getDescripcion() : "");
                            rcnDTO.setTipoEventoRCX(rcn.getTipoEventoRCx() != null ? rcn.getTipoEventoRCx().getDescripcion() : "");
                            rcnDTO.setEstado(rcn.getEstadoProceso() != null ? rcn.getEstadoProceso().getDescripcion() : "");

                            rcnDTO.setNombresYApellidos(rcn.getPrimerNombreInscrito()
                                    + (rcn.getSegundoNombreInscrito() != null && !rcn.getSegundoNombreInscrito().isEmpty() ? "  " + rcn.getSegundoNombreInscrito() : "")
                                    + "  " + rcn.getPrimerApellidoInscrito()
                                    + (rcn.getSegundoApellidoInscrito() != null && !rcn.getSegundoApellidoInscrito().isEmpty() ? "  " + rcn.getSegundoApellidoInscrito() : ""));

                            rcnDTO.setDescPais(rcn.getPaisNacimientoInscrito().getCodPais() != null ? rcn.getPaisNacimientoInscrito().getDescripcion() : "");
                            rcnDTO.setDescDepto(rcn.getDeptoNacimientoInscrito() != null && rcn.getDeptoNacimientoInscrito().getCodDepto() > 0 ? rcn.getDeptoNacimientoInscrito().getDescripcion() : "");
                            rcnDTO.setDescMpio(rcn.getMpioNacimientoInscrito().getCodMpio() != null ? rcn.getMpioNacimientoInscrito().getDescripcion() : "");

                            rcnDTO.setLugarDeNacimiento(rcnDTO.getDescPais() + " " + rcnDTO.getDescDepto() + " " + rcnDTO.getDescMpio());

                            rcnDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.srcw"));

                            listRcnDTO.add(rcnDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo validarExistenciaDeUnInscritoPorRcnPorPadre listRcn", e);
                        }
                    }
                }

                if (listVrcn != null && listVrcn.size() > 0) {
                    int idRcnTemporal = 0;
                    JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
                    Sexo s;

                    for (SircRCNNuip vrcn : listVrcn) {
                        try {
                            RcnDTO rcnDTO = new RcnDTO();
                            IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                            ViewLugarNacimiento nacimiento;
                            Oficina oficina;

                            rcnDTO.setIdRCN(idRcnTemporal--);
                            rcnDTO.setSerial(vrcn.getSerial());
                            rcnDTO.setFechaInscripcion(vrcn.getFechaInscripcion());
                            rcnDTO.setCodOficina(vrcn.getCodOficina());

                            rcnDTO.setClaseDoc(vrcn.getClaseDoc());
                            rcnDTO.setNumeroDocIdentidadInscrito(vrcn.getNumDoc());
                            rcnDTO.setPrimerApellidoInscrito(vrcn.getApellido1());
                            rcnDTO.setSegundoApellidoInscrito(vrcn.getApellido2() != null ? vrcn.getApellido2() : "");
                            rcnDTO.setPrimerNombreInscrito(vrcn.getNombre1());
                            rcnDTO.setSegundoNombreInscrito(vrcn.getNombre2() != null ? vrcn.getNombre2() : "");

                            rcnDTO.setFechaNacimientoInscrito(vrcn.getFechaNacimiento());

                            s = vrcn.getSexo() != null ? daoSexo.find(vrcn.getSexo()) : null;

                            rcnDTO.setSexo(s != null ? s.getDescripcion() : "");
                            rcnDTO.setGrupoSanguineo(vrcn.getGrupoSang());
                            rcnDTO.setFactorRh(vrcn.getGrupoSang());

                            rcnDTO.setEstado(vrcn.getEstado());

                            rcnDTO.setNombresYApellidos(vrcn.getNombre1()
                                    + (vrcn.getNombre2() != null && !vrcn.getNombre2().isEmpty() ? "  " + vrcn.getNombre2() : "")
                                    + "  " + vrcn.getApellido1()
                                    + (vrcn.getApellido2() != null && !vrcn.getApellido2().isEmpty() ? "  " + vrcn.getApellido2() : ""));

                            oficina = oficinaDAO.obtenerOficinaporId(vrcn.getCodOficina());

                            if (oficina != null && oficina.getCodOficina() != null) {
                                rcnDTO.setDescripcionOficina(oficina.getDescripcion());
                            }

                            rcnDTO.setCodPais(vrcn.getPaisNacimiento());
                            rcnDTO.setCodDpto(vrcn.getDeptoNacimiento() != null ? vrcn.getDeptoNacimiento() : 0);
                            rcnDTO.setCodMpio(vrcn.getMpioNacimiento());
                            rcnDTO.setCodCorreg(vrcn.getCorregNacimiento());

                            codDepto = vrcn.getDeptoNacimiento();
                            nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vrcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vrcn.getMpioNacimiento());

                            if (nacimiento == null) {
                                nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vrcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vrcn.getMpioNacimiento());
                            }

                            if (nacimiento == null) {
                                Pais p = lugarNacimientoDao.consultarPais(vrcn.getPaisNacimiento());
                                Depto d = lugarNacimientoDao.consultarDepto(codDepto != null ? codDepto : 0);
                                Mpio m = lugarNacimientoDao.consultarMpio(vrcn.getMpioNacimiento());

                                if (m == null) {
                                    JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                                    daoMpio.find("Mpio.findByPaisMpioDepto",
                                            new String[]{"pais", "depto", "mpio"},
                                            vrcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vrcn.getMpioNacimiento());
                                }

                                if (p != null || d != null || m != null) {
                                    nacimiento = new ViewLugarNacimiento();
                                    nacimiento.setCodPais(p != null ? p.getCodPais() : null);
                                    nacimiento.setDescPais(p != null ? p.getDescripcion() : null);
                                    nacimiento.setCodDepto(d != null ? d.getCodDepto() : null);
                                    nacimiento.setDescDepto(d != null ? d.getDescripcion() : null);
                                    nacimiento.setCodMpio(m != null ? m.getCodMpio() : null);
                                    nacimiento.setDescMpio(m != null ? m.getDescripcion() : null);
                                }
                            }

                            rcnDTO.setDescPais(nacimiento != null && nacimiento.getDescPais() != null ? nacimiento.getDescPais() : "");
                            rcnDTO.setDescDepto(nacimiento != null && nacimiento.getCodDepto() != null && nacimiento.getCodDepto() > 0 ? nacimiento.getDescDepto() : "");
                            rcnDTO.setDescMpio(nacimiento != null && nacimiento.getDescMpio() != null ? nacimiento.getDescMpio() : "");

                            rcnDTO.setLugarDeNacimiento(rcnDTO.getDescPais() + " " + rcnDTO.getDescDepto() + " " + rcnDTO.getDescMpio());

                            rcnDTO.setClaseDocMadre(vrcn.getClaseDocMadre());
                            rcnDTO.setNumDocIdentidadMadre(vrcn.getNumDocMadre());
                            rcnDTO.setPrimerApellidoMadre(vrcn.getPrimerApellidoMadre());
                            rcnDTO.setSegundoApellidoMadre(vrcn.getSegundoApellidoMadre());
                            rcnDTO.setPrimerNombreMadre(vrcn.getPrimerNombreMadre());
                            rcnDTO.setSegundoNombreMadre(vrcn.getSegundoNombreMadre());
                            rcnDTO.setPrimeraNacionalidadMadre(vrcn.getPrimeraNacionalidadMadre());
                            rcnDTO.setSegundaNacionalidadMadre(vrcn.getSegundaNacionalidadMadre());

                            rcnDTO.setClaseDocPadre(vrcn.getClaseDocPadre());
                            rcnDTO.setNumeroDocIdentidadPadre(vrcn.getNumDocPadre());
                            rcnDTO.setPrimerApellidoPadre(vrcn.getPrimerApellidoPadre());
                            rcnDTO.setSegundoApellidoPadre(vrcn.getSegundoApellidoPadre());
                            rcnDTO.setPrimerNombrePadre(vrcn.getPrimerNombrePadre());
                            rcnDTO.setSegundoNombrePadre(vrcn.getSegundoNombrePadre());
                            rcnDTO.setPrimeraNacionalidadPadre(vrcn.getPrimeraNacionalidadPadre());
                            rcnDTO.setSegundaNacionalidadPadre(vrcn.getSegundaNacionalidadPadre());

                            rcnDTO.setTipoDeclarante(vrcn.getTipoDeclarante());
                            rcnDTO.setCodDeclaranteJuridico(vrcn.getTipoDeclaranteJuridico());
                            rcnDTO.setClaseDocDenunciante(vrcn.getClaseDocDeclarante());
                            rcnDTO.setNumDocIdentidadDeclarante(vrcn.getNumDocDeclarante());
                            rcnDTO.setPrimerApellidoDeclarante(vrcn.getPrimerApellidoDeclarante());
                            rcnDTO.setSegundoApellidoDeclarante(vrcn.getSegundoApellidoDeclarante());
                            rcnDTO.setPrimerNombreDeclarante(vrcn.getPrimerNombreDeclarante());
                            rcnDTO.setSegundoNombreDeclarante(vrcn.getSegundoNombreDeclarante());

                            rcnDTO.setClaseDocTestigo1(vrcn.getClaseDocTestigo1());
                            rcnDTO.setNumDocIdentidadTestigo1(vrcn.getNumDocTestigo1());
                            rcnDTO.setPrimerApellidoTestigo1(vrcn.getPrimerApellidoTestigo1());
                            rcnDTO.setSegundoApellidoTestigo1(vrcn.getSegundoApellidoTestigo1());
                            rcnDTO.setPrimerNombreTestigo1(vrcn.getPrimerNombreTestigo1());
                            rcnDTO.setSegundoNombreTestigo1(vrcn.getSegundoNombreTestigo1());

                            rcnDTO.setClaseDocTestigo2(vrcn.getClaseDocTestigo2());
                            rcnDTO.setNumDocIdentidadTestigo2(vrcn.getNumDocTestigo2());
                            rcnDTO.setPrimerApellidoTestigo2(vrcn.getPrimerApellidoTestigo2());
                            rcnDTO.setSegundoApellidoTestigo2(vrcn.getSegundoApellidoTestigo2());
                            rcnDTO.setPrimerNombreTestigo2(vrcn.getPrimerNombreTestigo2());
                            rcnDTO.setSegundoNombreTestigo2(vrcn.getSegundoNombreTestigo2());

                            rcnDTO.setTipoDocAntecedente(vrcn.getTipoDocAntecedente());
                            rcnDTO.setNumCertificadoNacidoVivo(vrcn.getNumCertificadoNacidoVivo());
                            rcnDTO.setNombreFuncionarioAutoriza(vrcn.getNombreFuncionarioAutoriza());

                            rcnDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.sirc"));

                            listRcnDTO.add(rcnDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo validarExistenciaDeUnInscritoPorRcnPorPadre listVrcn", e);
                        }
                    }
                }

                if (listVniprcn != null && listVniprcn.size() > 0) {
                    int idRcnTemporal = 0;
                    JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
                    Sexo s;

                    for (SircRCNNip vniprcn : listVniprcn) {
                        try {
                            RcnDTO rcnDTO = new RcnDTO();
                            IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                            ViewLugarNacimiento nacimiento;
                            Oficina oficina;

                            rcnDTO.setIdRCN(idRcnTemporal--);
                            rcnDTO.setSerial(vniprcn.getSerial());
                            rcnDTO.setFechaInscripcion(vniprcn.getFechaInscripcion());
                            rcnDTO.setCodOficina(vniprcn.getCodOficina());

                            rcnDTO.setClaseDoc(vniprcn.getClaseDoc());
                            rcnDTO.setNumeroDocIdentidadInscrito(vniprcn.getNip());
                            rcnDTO.setPrimerApellidoInscrito(vniprcn.getApellido1());
                            rcnDTO.setSegundoApellidoInscrito(vniprcn.getApellido2() != null ? vniprcn.getApellido2() : "");
                            rcnDTO.setPrimerNombreInscrito(vniprcn.getNombre1());
                            rcnDTO.setSegundoNombreInscrito(vniprcn.getNombre2() != null ? vniprcn.getNombre2() : "");

                            rcnDTO.setFechaNacimientoInscrito(vniprcn.getFechaNacimiento());

                            s = vniprcn.getSexo() != null ? daoSexo.find(vniprcn.getSexo()) : null;

                            rcnDTO.setSexo(s != null ? s.getDescripcion() : "");
                            rcnDTO.setGrupoSanguineo(vniprcn.getGrupoSang());
                            rcnDTO.setFactorRh(vniprcn.getGrupoSang());

                            rcnDTO.setEstado(vniprcn.getEstado());

                            rcnDTO.setNombresYApellidos(vniprcn.getNombre1()
                                    + (vniprcn.getNombre2() != null && !vniprcn.getNombre2().isEmpty() ? "  " + vniprcn.getNombre2() : "")
                                    + "  " + vniprcn.getApellido1()
                                    + (vniprcn.getApellido2() != null && !vniprcn.getApellido2().isEmpty() ? "  " + vniprcn.getApellido2() : ""));

                            oficina = oficinaDAO.obtenerOficinaporId(vniprcn.getCodOficina());

                            if (oficina != null && oficina.getCodOficina() != null) {
                                rcnDTO.setDescripcionOficina(oficina.getDescripcion());
                            }

                            rcnDTO.setCodPais(vniprcn.getPaisNacimiento());
                            rcnDTO.setCodDpto(vniprcn.getDeptoNacimiento() != null ? vniprcn.getDeptoNacimiento() : 0);
                            rcnDTO.setCodMpio(vniprcn.getMpioNacimiento());
                            rcnDTO.setCodCorreg(vniprcn.getCorregNacimiento());

                            codDepto = vniprcn.getDeptoNacimiento();
                            nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vniprcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vniprcn.getMpioNacimiento());

                            if (nacimiento == null) {
                                nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vniprcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vniprcn.getMpioNacimiento());
                            }

                            if (nacimiento == null) {
                                Pais p = lugarNacimientoDao.consultarPais(vniprcn.getPaisNacimiento());
                                Depto d = lugarNacimientoDao.consultarDepto(codDepto != null ? codDepto : 0);
                                Mpio m = lugarNacimientoDao.consultarMpio(vniprcn.getMpioNacimiento());

                                if (m == null) {
                                    JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                                    daoMpio.find("Mpio.findByPaisMpioDepto",
                                            new String[]{"pais", "depto", "mpio"},
                                            vniprcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vniprcn.getMpioNacimiento());
                                }

                                if (p != null || d != null || m != null) {
                                    nacimiento = new ViewLugarNacimiento();
                                    nacimiento.setCodPais(p != null ? p.getCodPais() : null);
                                    nacimiento.setDescPais(p != null ? p.getDescripcion() : null);
                                    nacimiento.setCodDepto(d != null ? d.getCodDepto() : null);
                                    nacimiento.setDescDepto(d != null ? d.getDescripcion() : null);
                                    nacimiento.setCodMpio(m != null ? m.getCodMpio() : null);
                                    nacimiento.setDescMpio(m != null ? m.getDescripcion() : null);
                                }
                            }

                            rcnDTO.setDescPais(nacimiento != null && nacimiento.getDescPais() != null ? nacimiento.getDescPais() : "");
                            rcnDTO.setDescDepto(nacimiento != null && nacimiento.getCodDepto() != null && nacimiento.getCodDepto() > 0 ? nacimiento.getDescDepto() : "");
                            rcnDTO.setDescMpio(nacimiento != null && nacimiento.getDescMpio() != null ? nacimiento.getDescMpio() : "");

                            rcnDTO.setLugarDeNacimiento(rcnDTO.getDescPais() + " " + rcnDTO.getDescDepto() + " " + rcnDTO.getDescMpio());

                            rcnDTO.setClaseDocMadre(vniprcn.getClaseDocMadre());
                            rcnDTO.setNumDocIdentidadMadre(vniprcn.getNumDocMadre());
                            rcnDTO.setPrimerApellidoMadre(vniprcn.getPrimerApellidoMadre());
                            rcnDTO.setSegundoApellidoMadre(vniprcn.getSegundoApellidoMadre());
                            rcnDTO.setPrimerNombreMadre(vniprcn.getPrimerNombreMadre());
                            rcnDTO.setSegundoNombreMadre(vniprcn.getSegundoNombreMadre());
                            rcnDTO.setPrimeraNacionalidadMadre(vniprcn.getPrimeraNacionalidadMadre());
                            rcnDTO.setSegundaNacionalidadMadre(vniprcn.getSegundaNacionalidadMadre());

                            rcnDTO.setClaseDocPadre(vniprcn.getClaseDocPadre());
                            rcnDTO.setNumeroDocIdentidadPadre(vniprcn.getNumDocPadre());
                            rcnDTO.setPrimerApellidoPadre(vniprcn.getPrimerApellidoPadre());
                            rcnDTO.setSegundoApellidoPadre(vniprcn.getSegundoApellidoPadre());
                            rcnDTO.setPrimerNombrePadre(vniprcn.getPrimerNombrePadre());
                            rcnDTO.setSegundoNombrePadre(vniprcn.getSegundoNombrePadre());
                            rcnDTO.setPrimeraNacionalidadPadre(vniprcn.getPrimeraNacionalidadPadre());
                            rcnDTO.setSegundaNacionalidadPadre(vniprcn.getSegundaNacionalidadPadre());

                            rcnDTO.setTipoDeclarante(vniprcn.getTipoDeclarante());
                            rcnDTO.setCodDeclaranteJuridico(vniprcn.getTipoDeclaranteJuridico());
                            rcnDTO.setClaseDocDenunciante(vniprcn.getClaseDocDeclarante());
                            rcnDTO.setNumDocIdentidadDeclarante(vniprcn.getNumDocDeclarante());
                            rcnDTO.setPrimerApellidoDeclarante(vniprcn.getPrimerApellidoDeclarante());
                            rcnDTO.setSegundoApellidoDeclarante(vniprcn.getSegundoApellidoDeclarante());
                            rcnDTO.setPrimerNombreDeclarante(vniprcn.getPrimerNombreDeclarante());
                            rcnDTO.setSegundoNombreDeclarante(vniprcn.getSegundoNombreDeclarante());

                            rcnDTO.setClaseDocTestigo1(vniprcn.getClaseDocTestigo1());
                            rcnDTO.setNumDocIdentidadTestigo1(vniprcn.getNumDocTestigo1());
                            rcnDTO.setPrimerApellidoTestigo1(vniprcn.getPrimerApellidoTestigo1());
                            rcnDTO.setSegundoApellidoTestigo1(vniprcn.getSegundoApellidoTestigo1());
                            rcnDTO.setPrimerNombreTestigo1(vniprcn.getPrimerNombreTestigo1());
                            rcnDTO.setSegundoNombreTestigo1(vniprcn.getSegundoNombreTestigo1());

                            rcnDTO.setClaseDocTestigo2(vniprcn.getClaseDocTestigo2());
                            rcnDTO.setNumDocIdentidadTestigo2(vniprcn.getNumDocTestigo2());
                            rcnDTO.setPrimerApellidoTestigo2(vniprcn.getPrimerApellidoTestigo2());
                            rcnDTO.setSegundoApellidoTestigo2(vniprcn.getSegundoApellidoTestigo2());
                            rcnDTO.setPrimerNombreTestigo2(vniprcn.getPrimerNombreTestigo2());
                            rcnDTO.setSegundoNombreTestigo2(vniprcn.getSegundoNombreTestigo2());

                            rcnDTO.setTipoDocAntecedente(vniprcn.getTipoDocAntecedente());
                            rcnDTO.setNumCertificadoNacidoVivo(vniprcn.getNumCertificadoNacidoVivo());
                            rcnDTO.setNombreFuncionarioAutoriza(vniprcn.getNombreFuncionarioAutoriza());

                            rcnDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.sirc"));

                            listRcnDTO.add(rcnDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo validarExistenciaDeUnInscritoPorRcnPorPadre listVniprcn", e);
                        }
                    }
                }
            } else {
                listRcnDTO = null;
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        }

        return listRcnDTO;
    }

    /**
     * validar existencia de un inscrito por rcn por nuip
     *
     * @param nuip
     * @return
     */
    @Override
    public List<RcnDTO> validarExistenciaDeUnInscritoPorRcn(String nuip) {
        Short codDepto = 0;

        List<RcnDTO> listRcnDTO = new ArrayList<RcnDTO>();
        List<Rcn> listRcn;
        List<SircRCNNuip> listVrcn;
        List<SircRCNNip> listVniprcn;

        try {
            listRcn = rcnDAO.validarExistenciaDeUnInscrito(nuip);
            listVrcn = vrcnDao.validarExistenciaDeUnInscrito(nuip);
            listVniprcn = vniprcnDao.buscarPorImplicadoInscritos(nuip);

            if ((listRcn != null && listRcn.size() > 0) || (listVrcn != null && listVrcn.size() > 0) || (listVniprcn != null && listVniprcn.size() > 0)) {
                if (listRcn != null && listRcn.size() > 0) {
                    for (Rcn rcn : listRcn) {
                        try {
                            RcnDTO rcnDTO = new RcnDTO();
                            rcnDTO.setIdRCN(rcn.getIdRCN());
                            rcnDTO.setNotas(rcn.getNotas());
                            rcnDTO.setTomo(rcn.getTomo());
                            rcnDTO.setFolio(rcn.getFolio());
                            rcnDTO.setSerial(rcn.getSerial());
                            rcnDTO.setFechaInscripcion(rcn.getFechaInscripcion());

                            rcnDTO.setNumeroDocIdentidadInscrito(rcn.getNumeroDocIdentidadInscrito());
                            rcnDTO.setFechaNacimientoInscrito(rcn.getFechaNacimientoInscrito());
                            rcnDTO.setPrimerApellidoInscrito(rcn.getPrimerApellidoInscrito());
                            rcnDTO.setSegundoApellidoInscrito(rcn.getSegundoApellidoInscrito() != null ? rcn.getSegundoApellidoInscrito() : "");
                            rcnDTO.setPrimerNombreInscrito(rcn.getPrimerNombreInscrito());
                            rcnDTO.setSegundoNombreInscrito(rcn.getSegundoNombreInscrito() != null ? rcn.getSegundoNombreInscrito() : "");

                            rcnDTO.setSexo(rcn.getSexo() != null && rcn.getSexo().getDescripcion() != null ? rcn.getSexo().getDescripcion() : "");

                            rcnDTO.setDescripcionOficina(rcn.getCodOficina() != null ? rcn.getCodOficina().getDescripcion() : "");
                            rcnDTO.setTipoEventoRCX(rcn.getTipoEventoRCx() != null ? rcn.getTipoEventoRCx().getDescripcion() : "");
                            rcnDTO.setEstado(rcn.getEstadoProceso() != null ? rcn.getEstadoProceso().getDescripcion() : "");

                            rcnDTO.setNombresYApellidos(rcn.getPrimerNombreInscrito()
                                    + (rcn.getSegundoNombreInscrito() != null && !rcn.getSegundoNombreInscrito().isEmpty() ? "  " + rcn.getSegundoNombreInscrito() : "")
                                    + "  " + rcn.getPrimerApellidoInscrito()
                                    + (rcn.getSegundoApellidoInscrito() != null && !rcn.getSegundoApellidoInscrito().isEmpty() ? "  " + rcn.getSegundoApellidoInscrito() : ""));

                            rcnDTO.setDescPais(rcn.getPaisNacimientoInscrito().getCodPais() != null ? rcn.getPaisNacimientoInscrito().getDescripcion() : "");
                            rcnDTO.setDescDepto(rcn.getDeptoNacimientoInscrito() != null && rcn.getDeptoNacimientoInscrito().getCodDepto() > 0 ? rcn.getDeptoNacimientoInscrito().getDescripcion() : "");
                            rcnDTO.setDescMpio(rcn.getMpioNacimientoInscrito().getCodMpio() != null ? rcn.getMpioNacimientoInscrito().getDescripcion() : "");

                            rcnDTO.setLugarDeNacimiento(rcnDTO.getDescPais() + " " + rcnDTO.getDescDepto() + " " + rcnDTO.getDescMpio());

                            rcnDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.srcw"));

                            listRcnDTO.add(rcnDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo validarExistenciaDeUnInscritoPorRcn listRcn", e);
                        }
                    }
                }

                if (listVrcn != null && listVrcn.size() > 0) {
                    int idRcnTemporal = 0;
                    JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
                    Sexo sexo;

                    for (SircRCNNuip vrcn : listVrcn) {
                        try {
                            RcnDTO rcnDTO = new RcnDTO();
                            IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                            ViewLugarNacimiento nacimiento;
                            Oficina oficina;

                            rcnDTO.setIdRCN(idRcnTemporal--);
                            rcnDTO.setSerial(vrcn.getSerial());
                            rcnDTO.setFechaInscripcion(vrcn.getFechaInscripcion());
                            rcnDTO.setCodOficina(vrcn.getCodOficina());

                            rcnDTO.setClaseDoc(vrcn.getClaseDoc());
                            rcnDTO.setNumeroDocIdentidadInscrito(vrcn.getNumDoc());
                            rcnDTO.setPrimerApellidoInscrito(vrcn.getApellido1());
                            rcnDTO.setSegundoApellidoInscrito(vrcn.getApellido2() != null ? vrcn.getApellido2() : "");
                            rcnDTO.setPrimerNombreInscrito(vrcn.getNombre1());
                            rcnDTO.setSegundoNombreInscrito(vrcn.getNombre2() != null ? vrcn.getNombre2() : "");

                            rcnDTO.setFechaNacimientoInscrito(vrcn.getFechaNacimiento());

                            sexo = vrcn.getSexo() != null ? daoSexo.find(vrcn.getSexo()) : null;

                            rcnDTO.setSexo(sexo != null ? sexo.getDescripcion() : "");
                            rcnDTO.setGrupoSanguineo(vrcn.getGrupoSang());
                            rcnDTO.setFactorRh(vrcn.getGrupoSang());

                            rcnDTO.setEstado(vrcn.getEstado());

                            rcnDTO.setNombresYApellidos(vrcn.getNombre1()
                                    + (vrcn.getNombre2() != null && !vrcn.getNombre2().isEmpty() ? "  " + vrcn.getNombre2() : "")
                                    + "  " + vrcn.getApellido1()
                                    + (vrcn.getApellido2() != null && !vrcn.getApellido2().isEmpty() ? "  " + vrcn.getApellido2() : ""));

                            oficina = oficinaDAO.obtenerOficinaporId(vrcn.getCodOficina());

                            if (oficina != null && oficina.getCodOficina() != null) {
                                rcnDTO.setDescripcionOficina(oficina.getDescripcion());
                            }

                            rcnDTO.setCodPais(vrcn.getPaisNacimiento());
                            rcnDTO.setCodDpto(vrcn.getDeptoNacimiento() != null ? vrcn.getDeptoNacimiento() : 0);
                            rcnDTO.setCodMpio(vrcn.getMpioNacimiento());
                            rcnDTO.setCodCorreg(vrcn.getCorregNacimiento());

                            codDepto = vrcn.getDeptoNacimiento();
                            nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vrcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vrcn.getMpioNacimiento());

                            if (nacimiento == null) {
                                nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vrcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vrcn.getMpioNacimiento());
                            }

                            if (nacimiento == null) {
                                Pais p = lugarNacimientoDao.consultarPais(vrcn.getPaisNacimiento());
                                Depto d = lugarNacimientoDao.consultarDepto(codDepto != null ? codDepto : 0);
                                Mpio m = lugarNacimientoDao.consultarMpio(vrcn.getMpioNacimiento());

                                if (m == null) {
                                    JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                                    daoMpio.find("Mpio.findByPaisMpioDepto",
                                            new String[]{"pais", "depto", "mpio"},
                                            vrcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vrcn.getMpioNacimiento());
                                }

                                if (p != null || d != null || m != null) {
                                    nacimiento = new ViewLugarNacimiento();
                                    nacimiento.setCodPais(p != null ? p.getCodPais() : null);
                                    nacimiento.setDescPais(p != null ? p.getDescripcion() : null);
                                    nacimiento.setCodDepto(d != null ? d.getCodDepto() : null);
                                    nacimiento.setDescDepto(d != null ? d.getDescripcion() : null);
                                    nacimiento.setCodMpio(m != null ? m.getCodMpio() : null);
                                    nacimiento.setDescMpio(m != null ? m.getDescripcion() : null);
                                }
                            }

                            rcnDTO.setDescPais(nacimiento != null && nacimiento.getDescPais() != null ? nacimiento.getDescPais() : "");
                            rcnDTO.setDescDepto(nacimiento != null && nacimiento.getCodDepto() != null && nacimiento.getCodDepto() > 0 ? nacimiento.getDescDepto() : "");
                            rcnDTO.setDescMpio(nacimiento != null && nacimiento.getDescMpio() != null ? nacimiento.getDescMpio() : "");

                            rcnDTO.setLugarDeNacimiento(rcnDTO.getDescPais() + " " + rcnDTO.getDescDepto() + " " + rcnDTO.getDescMpio());

                            rcnDTO.setClaseDocMadre(vrcn.getClaseDocMadre());
                            rcnDTO.setNumDocIdentidadMadre(vrcn.getNumDocMadre());
                            rcnDTO.setPrimerApellidoMadre(vrcn.getPrimerApellidoMadre());
                            rcnDTO.setSegundoApellidoMadre(vrcn.getSegundoApellidoMadre());
                            rcnDTO.setPrimerNombreMadre(vrcn.getPrimerNombreMadre());
                            rcnDTO.setSegundoNombreMadre(vrcn.getSegundoNombreMadre());
                            rcnDTO.setPrimeraNacionalidadMadre(vrcn.getPrimeraNacionalidadMadre());
                            rcnDTO.setSegundaNacionalidadMadre(vrcn.getSegundaNacionalidadMadre());

                            rcnDTO.setClaseDocPadre(vrcn.getClaseDocPadre());
                            rcnDTO.setNumeroDocIdentidadPadre(vrcn.getNumDocPadre());
                            rcnDTO.setPrimerApellidoPadre(vrcn.getPrimerApellidoPadre());
                            rcnDTO.setSegundoApellidoPadre(vrcn.getSegundoApellidoPadre());
                            rcnDTO.setPrimerNombrePadre(vrcn.getPrimerNombrePadre());
                            rcnDTO.setSegundoNombrePadre(vrcn.getSegundoNombrePadre());
                            rcnDTO.setPrimeraNacionalidadPadre(vrcn.getPrimeraNacionalidadPadre());
                            rcnDTO.setSegundaNacionalidadPadre(vrcn.getSegundaNacionalidadPadre());

                            rcnDTO.setTipoDeclarante(vrcn.getTipoDeclarante());
                            rcnDTO.setCodDeclaranteJuridico(vrcn.getTipoDeclaranteJuridico());
                            rcnDTO.setClaseDocDenunciante(vrcn.getClaseDocDeclarante());
                            rcnDTO.setNumDocIdentidadDeclarante(vrcn.getNumDocDeclarante());
                            rcnDTO.setPrimerApellidoDeclarante(vrcn.getPrimerApellidoDeclarante());
                            rcnDTO.setSegundoApellidoDeclarante(vrcn.getSegundoApellidoDeclarante());
                            rcnDTO.setPrimerNombreDeclarante(vrcn.getPrimerNombreDeclarante());
                            rcnDTO.setSegundoNombreDeclarante(vrcn.getSegundoNombreDeclarante());

                            rcnDTO.setClaseDocTestigo1(vrcn.getClaseDocTestigo1());
                            rcnDTO.setNumDocIdentidadTestigo1(vrcn.getNumDocTestigo1());
                            rcnDTO.setPrimerApellidoTestigo1(vrcn.getPrimerApellidoTestigo1());
                            rcnDTO.setSegundoApellidoTestigo1(vrcn.getSegundoApellidoTestigo1());
                            rcnDTO.setPrimerNombreTestigo1(vrcn.getPrimerNombreTestigo1());
                            rcnDTO.setSegundoNombreTestigo1(vrcn.getSegundoNombreTestigo1());

                            rcnDTO.setClaseDocTestigo2(vrcn.getClaseDocTestigo2());
                            rcnDTO.setNumDocIdentidadTestigo2(vrcn.getNumDocTestigo2());
                            rcnDTO.setPrimerApellidoTestigo2(vrcn.getPrimerApellidoTestigo2());
                            rcnDTO.setSegundoApellidoTestigo2(vrcn.getSegundoApellidoTestigo2());
                            rcnDTO.setPrimerNombreTestigo2(vrcn.getPrimerNombreTestigo2());
                            rcnDTO.setSegundoNombreTestigo2(vrcn.getSegundoNombreTestigo2());

                            rcnDTO.setTipoDocAntecedente(vrcn.getTipoDocAntecedente());
                            rcnDTO.setNumCertificadoNacidoVivo(vrcn.getNumCertificadoNacidoVivo());
                            rcnDTO.setNombreFuncionarioAutoriza(vrcn.getNombreFuncionarioAutoriza());

                            rcnDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.sirc"));

                            listRcnDTO.add(rcnDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo validarExistenciaDeUnInscritoPorRcn listVrcn", e);
                        }
                    }
                }

                if (listVniprcn != null && listVniprcn.size() > 0) {
                    int idRcnTemporal = 0;
                    JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
                    Sexo s;

                    for (SircRCNNip vniprcn : listVniprcn) {
                        try {
                            RcnDTO rcnDTO = new RcnDTO();
                            IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                            ViewLugarNacimiento nacimiento;
                            Oficina oficina;

                            rcnDTO.setIdRCN(idRcnTemporal--);
                            rcnDTO.setSerial(vniprcn.getSerial());
                            rcnDTO.setFechaInscripcion(vniprcn.getFechaInscripcion());
                            rcnDTO.setCodOficina(vniprcn.getCodOficina());

                            rcnDTO.setClaseDoc(vniprcn.getClaseDoc());
                            rcnDTO.setNumeroDocIdentidadInscrito(vniprcn.getNip());
                            rcnDTO.setPrimerApellidoInscrito(vniprcn.getApellido1());
                            rcnDTO.setSegundoApellidoInscrito(vniprcn.getApellido2() != null ? vniprcn.getApellido2() : "");
                            rcnDTO.setPrimerNombreInscrito(vniprcn.getNombre1());
                            rcnDTO.setSegundoNombreInscrito(vniprcn.getNombre2() != null ? vniprcn.getNombre2() : "");

                            rcnDTO.setFechaNacimientoInscrito(vniprcn.getFechaNacimiento());

                            s = vniprcn.getSexo() != null ? daoSexo.find(vniprcn.getSexo()) : null;

                            rcnDTO.setSexo(s != null ? s.getDescripcion() : "");
                            rcnDTO.setGrupoSanguineo(vniprcn.getGrupoSang());
                            rcnDTO.setFactorRh(vniprcn.getGrupoSang());

                            rcnDTO.setEstado(vniprcn.getEstado());

                            rcnDTO.setNombresYApellidos(vniprcn.getNombre1()
                                    + (vniprcn.getNombre2() != null && !vniprcn.getNombre2().isEmpty() ? "  " + vniprcn.getNombre2() : "")
                                    + "  " + vniprcn.getApellido1()
                                    + (vniprcn.getApellido2() != null && !vniprcn.getApellido2().isEmpty() ? "  " + vniprcn.getApellido2() : ""));

                            oficina = oficinaDAO.obtenerOficinaporId(vniprcn.getCodOficina());

                            if (oficina != null && oficina.getCodOficina() != null) {
                                rcnDTO.setDescripcionOficina(oficina.getDescripcion());
                            }

                            rcnDTO.setCodPais(vniprcn.getPaisNacimiento());
                            rcnDTO.setCodDpto(vniprcn.getDeptoNacimiento() != null ? vniprcn.getDeptoNacimiento() : 0);
                            rcnDTO.setCodMpio(vniprcn.getMpioNacimiento());
                            rcnDTO.setCodCorreg(vniprcn.getCorregNacimiento());

                            codDepto = vniprcn.getDeptoNacimiento();
                            nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vniprcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vniprcn.getMpioNacimiento());

                            if (nacimiento == null) {
                                nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vniprcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vniprcn.getMpioNacimiento());
                            }

                            if (nacimiento == null) {
                                Pais p = lugarNacimientoDao.consultarPais(vniprcn.getPaisNacimiento());
                                Depto d = lugarNacimientoDao.consultarDepto(codDepto != null ? codDepto : 0);
                                Mpio m = lugarNacimientoDao.consultarMpio(vniprcn.getMpioNacimiento());

                                if (m == null) {
                                    JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                                    daoMpio.find("Mpio.findByPaisMpioDepto",
                                            new String[]{"pais", "depto", "mpio"},
                                            vniprcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vniprcn.getMpioNacimiento());
                                }

                                if (p != null || d != null || m != null) {
                                    nacimiento = new ViewLugarNacimiento();
                                    nacimiento.setCodPais(p != null ? p.getCodPais() : null);
                                    nacimiento.setDescPais(p != null ? p.getDescripcion() : null);
                                    nacimiento.setCodDepto(d != null ? d.getCodDepto() : null);
                                    nacimiento.setDescDepto(d != null ? d.getDescripcion() : null);
                                    nacimiento.setCodMpio(m != null ? m.getCodMpio() : null);
                                    nacimiento.setDescMpio(m != null ? m.getDescripcion() : null);
                                }
                            }

                            rcnDTO.setDescPais(nacimiento != null && nacimiento.getDescPais() != null ? nacimiento.getDescPais() : "");
                            rcnDTO.setDescDepto(nacimiento != null && nacimiento.getCodDepto() != null && nacimiento.getCodDepto() > 0 ? nacimiento.getDescDepto() : "");
                            rcnDTO.setDescMpio(nacimiento != null && nacimiento.getDescMpio() != null ? nacimiento.getDescMpio() : "");

                            rcnDTO.setLugarDeNacimiento(rcnDTO.getDescPais() + " " + rcnDTO.getDescDepto() + " " + rcnDTO.getDescMpio());

                            rcnDTO.setClaseDocMadre(vniprcn.getClaseDocMadre());
                            rcnDTO.setNumDocIdentidadMadre(vniprcn.getNumDocMadre());
                            rcnDTO.setPrimerApellidoMadre(vniprcn.getPrimerApellidoMadre());
                            rcnDTO.setSegundoApellidoMadre(vniprcn.getSegundoApellidoMadre());
                            rcnDTO.setPrimerNombreMadre(vniprcn.getPrimerNombreMadre());
                            rcnDTO.setSegundoNombreMadre(vniprcn.getSegundoNombreMadre());
                            rcnDTO.setPrimeraNacionalidadMadre(vniprcn.getPrimeraNacionalidadMadre());
                            rcnDTO.setSegundaNacionalidadMadre(vniprcn.getSegundaNacionalidadMadre());

                            rcnDTO.setClaseDocPadre(vniprcn.getClaseDocPadre());
                            rcnDTO.setNumeroDocIdentidadPadre(vniprcn.getNumDocPadre());
                            rcnDTO.setPrimerApellidoPadre(vniprcn.getPrimerApellidoPadre());
                            rcnDTO.setSegundoApellidoPadre(vniprcn.getSegundoApellidoPadre());
                            rcnDTO.setPrimerNombrePadre(vniprcn.getPrimerNombrePadre());
                            rcnDTO.setSegundoNombrePadre(vniprcn.getSegundoNombrePadre());
                            rcnDTO.setPrimeraNacionalidadPadre(vniprcn.getPrimeraNacionalidadPadre());
                            rcnDTO.setSegundaNacionalidadPadre(vniprcn.getSegundaNacionalidadPadre());

                            rcnDTO.setTipoDeclarante(vniprcn.getTipoDeclarante());
                            rcnDTO.setCodDeclaranteJuridico(vniprcn.getTipoDeclaranteJuridico());
                            rcnDTO.setClaseDocDenunciante(vniprcn.getClaseDocDeclarante());
                            rcnDTO.setNumDocIdentidadDeclarante(vniprcn.getNumDocDeclarante());
                            rcnDTO.setPrimerApellidoDeclarante(vniprcn.getPrimerApellidoDeclarante());
                            rcnDTO.setSegundoApellidoDeclarante(vniprcn.getSegundoApellidoDeclarante());
                            rcnDTO.setPrimerNombreDeclarante(vniprcn.getPrimerNombreDeclarante());
                            rcnDTO.setSegundoNombreDeclarante(vniprcn.getSegundoNombreDeclarante());

                            rcnDTO.setClaseDocTestigo1(vniprcn.getClaseDocTestigo1());
                            rcnDTO.setNumDocIdentidadTestigo1(vniprcn.getNumDocTestigo1());
                            rcnDTO.setPrimerApellidoTestigo1(vniprcn.getPrimerApellidoTestigo1());
                            rcnDTO.setSegundoApellidoTestigo1(vniprcn.getSegundoApellidoTestigo1());
                            rcnDTO.setPrimerNombreTestigo1(vniprcn.getPrimerNombreTestigo1());
                            rcnDTO.setSegundoNombreTestigo1(vniprcn.getSegundoNombreTestigo1());

                            rcnDTO.setClaseDocTestigo2(vniprcn.getClaseDocTestigo2());
                            rcnDTO.setNumDocIdentidadTestigo2(vniprcn.getNumDocTestigo2());
                            rcnDTO.setPrimerApellidoTestigo2(vniprcn.getPrimerApellidoTestigo2());
                            rcnDTO.setSegundoApellidoTestigo2(vniprcn.getSegundoApellidoTestigo2());
                            rcnDTO.setPrimerNombreTestigo2(vniprcn.getPrimerNombreTestigo2());
                            rcnDTO.setSegundoNombreTestigo2(vniprcn.getSegundoNombreTestigo2());

                            rcnDTO.setTipoDocAntecedente(vniprcn.getTipoDocAntecedente());
                            rcnDTO.setNumCertificadoNacidoVivo(vniprcn.getNumCertificadoNacidoVivo());
                            rcnDTO.setNombreFuncionarioAutoriza(vniprcn.getNombreFuncionarioAutoriza());

                            rcnDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.sirc"));

                            listRcnDTO.add(rcnDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo validarExistenciaDeUnInscritoPorRcn listVniprcn", e);
                        }
                    }
                }
            } else {
                listRcnDTO = null;
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        }

        return listRcnDTO;
    }

    /**
     * validar existencia de un inscrito por rcd por nuip
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita la firma del método para que reciba la clase de
     * documento.</li>
     * <li>Se añade la clase de documento al llamado del método
     * vrcdDao.validarExistenciaDeUnFallecido.</li>
     * </ul>
     * <p>José Polo - 2017-10-30.</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se añade un llamado al método {@link #completarZeros(java.lang.String, java.lang.String) completarZeros}</li>
     * </ul>
     * <p>José Polo - 2018-03-14.</p>
     * 
     * @param nuip
     * @return
     */
    @Override
    public List<RcdDTO> validarExistenciaDeUnInscritoPorRcd(String nuip, String claseDoc) {
        Short codDepto = 0;
        List<RcdDTO> listRcdDTO = new ArrayList<RcdDTO>();
        List<Rcd> listRcd;
        List<SircRCD> listVrcd;

        nuip = completarZeros(nuip, claseDoc);

        try {
            listRcd = rcdDAO.validarExistenciaDeUnFallecido(nuip);
            listVrcd = vrcdDao.validarExistenciaDeUnFallecido(nuip, claseDoc);

            if ((listRcd != null && listRcd.size() > 0) || (listVrcd != null && listVrcd.size() > 0)) {
                if (listRcd != null && listRcd.size() > 0) {
                    for (Rcd rcd : listRcd) {
                        try {
                            RcdDTO rcdDTO = new RcdDTO();
                            rcdDTO.setIdRCD(rcd.getIdRCD());
                            rcdDTO.setNotas(rcd.getNotas());
                            rcdDTO.setSerial(rcd.getSerial());
                            rcdDTO.setClaseDoc(rcd.getClaseDocIdentidadFallecido() != null ? rcd.getClaseDocIdentidadFallecido().getDescripcion() : "");
                            rcdDTO.setNumeroDocIdentidadFallecido(nuip);
                            rcdDTO.setTomo(rcd.getTomo());
                            rcdDTO.setFolio(rcd.getFolio());
                            rcdDTO.setFechaInscripcion(rcd.getFechaInscripcion());
                            rcdDTO.setFechaDefuncion(rcd.getFechaDefuncion());
                            rcdDTO.setSexo(rcd.getSexo() != null ? (rcd.getSexo().getCodSexo() != null ? rcd.getSexo().getDescripcion() : "") : "");
                            rcdDTO.setEstado(rcd.getEstadoProceso() != null ? rcd.getEstadoProceso().getDescripcion() : "");
                            rcdDTO.setDescripcionOficina(rcd.getCodOficinaRCD() != null ? rcd.getCodOficinaRCD().getDescripcion() : "");
                            rcdDTO.setTipoEventoRCX(rcd.getTipoEventoRCx() != null ? rcd.getTipoEventoRCx().getDescripcion() : "");

                            rcdDTO.setDescPais(rcd.getPaisDefuncion() != null ? rcd.getPaisDefuncion().getDescripcion() : "");
                            rcdDTO.setDescDepto(rcd.getDeptoDefuncion() != null && rcd.getDeptoDefuncion().getCodDepto() > 0 ? rcd.getDeptoDefuncion().getDescripcion() : "");
                            rcdDTO.setDescMpio(rcd.getMpioDefuncion() != null ? rcd.getMpioDefuncion().getDescripcion() : "");

                            rcdDTO.setLugarDeDefuncion(rcdDTO.getDescPais() + " " + rcdDTO.getDescDepto() + " " + rcdDTO.getDescMpio());

                            rcdDTO.setNombresYApellidos(rcd.getNombre1Fallecido()
                                    + (rcd.getNombre2Fallecido() != null && !rcd.getNombre2Fallecido().isEmpty() ? " " + rcd.getNombre2Fallecido() : "")
                                    + " " + rcd.getApellido1Fallecido()
                                    + (rcd.getApellido2Fallecido() != null && !rcd.getApellido2Fallecido().isEmpty() ? " " + rcd.getApellido2Fallecido() : ""));

                            rcdDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.srcw"));

                            listRcdDTO.add(rcdDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo validarExistenciaDeUnInscritoPorRcd listRcd", e);
                        }
                    }
                }

                if (listVrcd != null && listVrcd.size() > 0) {
                    int idRcdTemporal = 0;
                    JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
                    Sexo s;

                    for (SircRCD vrcd : listVrcd) {
                        try {
                            RcdDTO rcdDTO = new RcdDTO();
                            IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                            ViewLugarNacimiento nacimiento;
                            Oficina oficina;
                            rcdDTO.setIdRCD(idRcdTemporal--);
                            rcdDTO.setClaseDoc(vrcd.getClaseDocIdentidadFallecido());
                            rcdDTO.setNumeroDocIdentidadFallecido(nuip);
                            rcdDTO.setSerial(vrcd.getSerial());
                            rcdDTO.setFechaInscripcion(vrcd.getFechaInscripcion());
                            rcdDTO.setFechaDefuncion(vrcd.getFechaDefuncion());

                            s = vrcd.getSexo() != null ? daoSexo.find(vrcd.getSexo()) : null;
                            rcdDTO.setSexo(s != null ? s.getDescripcion() : "");

                            rcdDTO.setEstado(vrcd.getEstado());

                            rcdDTO.setNombresYApellidos(vrcd.getNombre1Fallecido()
                                    + (vrcd.getNombre2Fallecido() != null && !vrcd.getNombre2Fallecido().isEmpty() ? " " + vrcd.getNombre2Fallecido() : "")
                                    + " " + vrcd.getApellido1Fallecido()
                                    + (vrcd.getApellido2Fallecido() != null && !vrcd.getApellido2Fallecido().isEmpty() ? " " + vrcd.getApellido2Fallecido() : ""));

                            oficina = oficinaDAO.obtenerOficinaporId(vrcd.getCodOficina());

                            if (oficina != null && oficina.getCodOficina() != null) {
                                rcdDTO.setDescripcionOficina(oficina.getDescripcion());
                            }

                            codDepto = (Short) vrcd.getDeptoDefuncion();
                            codDepto = codDepto == null ? 0 : codDepto;

                            nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vrcd.getPaisDefuncion(), codDepto, vrcd.getMpioDefuncion());

                            if (nacimiento == null) {
                                nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vrcd.getPaisDefuncion(), codDepto, vrcd.getMpioDefuncion());
                            }

                            if (nacimiento == null) {
                                Pais p = lugarNacimientoDao.consultarPais(vrcd.getPaisDefuncion());
                                Depto d = lugarNacimientoDao.consultarDepto(codDepto);
                                Mpio m = lugarNacimientoDao.consultarMpio(vrcd.getMpioDefuncion());

                                if (m == null) {
                                    JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                                    daoMpio.find("Mpio.findByPaisMpioDepto",
                                            new String[]{"pais", "depto", "mpio"},
                                            vrcd.getPaisDefuncion(), codDepto, vrcd.getMpioDefuncion());
                                }

                                if (p != null || d != null || m != null) {
                                    nacimiento = new ViewLugarNacimiento();
                                    nacimiento.setCodPais(p != null ? p.getCodPais() : null);
                                    nacimiento.setDescPais(p != null ? p.getDescripcion() : null);
                                    nacimiento.setCodDepto(d != null ? d.getCodDepto() : null);
                                    nacimiento.setDescDepto(d != null ? d.getDescripcion() : null);
                                    nacimiento.setCodMpio(m != null ? m.getCodMpio() : null);
                                    nacimiento.setDescMpio(m != null ? m.getDescripcion() : null);
                                }
                            }

                            rcdDTO.setCodPais(vrcd.getPaisDefuncion());
                            rcdDTO.setDeptoDefuncion(codDepto);
                            rcdDTO.setMpioDefuncion(vrcd.getMpioDefuncion());

                            rcdDTO.setDescPais(nacimiento != null && nacimiento.getDescPais() != null ? nacimiento.getDescPais() : "");
                            rcdDTO.setDescDepto(nacimiento != null && nacimiento.getCodDepto() != null && nacimiento.getCodDepto() > 0 ? nacimiento.getDescDepto() : "");
                            rcdDTO.setDescMpio(nacimiento != null && nacimiento.getDescMpio() != null ? nacimiento.getDescMpio() : "");

                            rcdDTO.setLugarDeDefuncion(rcdDTO.getDescPais() + " " + rcdDTO.getDescDepto() + " " + rcdDTO.getDescMpio());

                            rcdDTO.setHoraDefuncion(vrcd.getHoraDefuncion());
                            rcdDTO.setFechaSentencia(vrcd.getFechaSentencia());
                            rcdDTO.setCargoFuncionario(vrcd.getCargoFuncionario());
                            rcdDTO.setNombresFuncionario(vrcd.getNombresFuncionario());
                            rcdDTO.setTipoDeclarante(vrcd.getTipoDeclarante());
                            rcdDTO.setTipoDeclaranteJuridico(vrcd.getTipoDeclaranteJuridico());
                            rcdDTO.setClaseDocIdentidadDenunciante(vrcd.getClaseDocIdentidadDenunciante());
                            rcdDTO.setNumDocIdentidadDenunciante(vrcd.getNumDocIdentidadDenunciante());
                            rcdDTO.setClaseDocIdentidadTestigo1(vrcd.getClaseDocIdentidadTestigo1());
                            rcdDTO.setClaseDocIdentidadTestigo2(vrcd.getClaseDocIdentidadTestigo2());
                            rcdDTO.setNombresFuncionarioAutoriza(vrcd.getNombresFuncionarioAutoriza());
                            rcdDTO.setDocAntecedente(vrcd.getDocAntecedente());
                            rcdDTO.setNumCertificadoDefuncion(vrcd.getNumCertificadoDefuncion());
                            rcdDTO.setNotas(vrcd.getNotas());

                            rcdDTO.setCodOficina(vrcd.getCodOficina());
                            rcdDTO.setNombre1Fallecido(vrcd.getNombre1Fallecido());
                            rcdDTO.setNombre2Fallecido(vrcd.getNombre2Fallecido());
                            rcdDTO.setApellido1Fallecido(vrcd.getApellido1Fallecido());
                            rcdDTO.setApellido2Fallecido(vrcd.getApellido2Fallecido());
                            rcdDTO.setPrimerApellidoDeclarante(vrcd.getApellido1Denunciante());
                            rcdDTO.setPrimerNombreDeclarante(vrcd.getNombre1Denunciante());
                            rcdDTO.setSegundoApellidoDeclarante(vrcd.getApellido2Denunciante());
                            rcdDTO.setSegundoNombreDeclarante(vrcd.getNombre2Denunciante());
                            rcdDTO.setPrimerApellidoTestigo1(vrcd.getApellido1Testigo1());
                            rcdDTO.setPrimerApellidoTestigo2(vrcd.getApellido1Testigo2());
                            rcdDTO.setSegundoApellidoTestigo1(vrcd.getApellido2Testigo1());
                            rcdDTO.setSegundoApellidoTestigo2(vrcd.getApellido2Testigo2());
                            rcdDTO.setPrimerNombreTestigo1(vrcd.getNombre1Testigo1());
                            rcdDTO.setPrimerNombreTestigo2(vrcd.getNombre1Testigo2());
                            rcdDTO.setSegundoNombreTestigo1(vrcd.getNombre2Testigo1());
                            rcdDTO.setSegundoNombreTestigo2(vrcd.getNombre2Testigo2());
                            rcdDTO.setPaisDefuncion(vrcd.getPaisDefuncion());
                            rcdDTO.setMpioDefuncion(vrcd.getMpioDefuncion());
                            rcdDTO.setDeptoDefuncion(vrcd.getDeptoDefuncion());

                            rcdDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.sirc"));

                            listRcdDTO.add(rcdDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo validarExistenciaDeUnInscritoPorRcd listRcd", e);
                        }
                    }
                }
            } else {
                listRcdDTO = null;
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        }
        return listRcdDTO;
    }

    /**
     * valida la existencia de un inscrito por rcm del contrayente por numero
     * del contrayente
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita la firma del metodo para que reciba el tipo de documento del
     * contrayente</li>
     * <li>Se añade la clase de documento al llamado del método
     * vrcmDao.validarExistenciaDeUnInscritoPorRcmContrayente.</li>
     * </ul>
     * <p>José Polo - 2017-10-27.</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se modifica el método para que almacene los nombres y documentos de
     * ambos contrayentes.</li>
     * </ul>
     * <p>José Polo - 2018-03-15.</p>
     * 
     * @param numeroContrayente
     * @return
     */
    @Override
    public List<RcmDTO> validarExistenciaDeUnInscritoPorRcmContrayente(String numeroContrayente, String claseDocContrayente) {
        Short codDepto = 0;
        List<RcmDTO> listRcmDTO = new ArrayList<RcmDTO>();
        List<Rcm> listRcm;
        List<SircRCM> listVrcm;
        try {
            numeroContrayente = completarZeros(numeroContrayente, claseDocContrayente);
            listRcm = rcmDAO.validarExistenciaDeUnInscritoPorRcmContrayente(numeroContrayente);
            listVrcm = vrcmDao.validarExistenciaDeUnInscritoPorRcmContrayente(numeroContrayente, claseDocContrayente);

            if ((listRcm != null && listRcm.size() > 0) || (listVrcm != null && listVrcm.size() > 0)) {
                if (listRcm != null && listRcm.size() > 0) {
                    for (Rcm rcm : listRcm) {
                        try {
                            RcmDTO rcmDTO = new RcmDTO();
                            rcmDTO.setIdRCM(rcm.getIdRCM());
                            rcmDTO.setNotas(rcm.getNotas());
                            rcmDTO.setSerial(rcm.getSerial());
                            rcmDTO.setNumDocContrayente(rcm.getNumDocContrayente());
                            rcmDTO.setNumDocDeLaContrayente(rcm.getNumDocDeLaContrayente());
                            rcmDTO.setTomo(rcm.getTomo());
                            rcmDTO.setFolio(rcm.getFolio());

                            rcmDTO.setPrimerApellidoContrayente(rcm.getPrimerApellidoContrayente());
                            rcmDTO.setSegundoApellidoContrayente(rcm.getSegundoApellidoContrayente() != null ? rcm.getSegundoApellidoContrayente() : "");
                            rcmDTO.setPrimerNombreContrayente(rcm.getPrimerNombreContrayente());
                            rcmDTO.setSegundoNombreContrayente(rcm.getSegundoNombreContrayente() != null ? rcm.getSegundoNombreContrayente() : "");

                            rcmDTO.setDescripcionOficina(rcm.getCodOficinaRCM() != null ? rcm.getCodOficinaRCM().getDescripcion() : "");
                            rcmDTO.setFechaInscripcion(rcm.getFechaInscripcion());
                            rcmDTO.setFechaCelebracionMatrimonio(rcm.getFechaCelebracionMatrimonio());
                            rcmDTO.setTipoEventoRCX(rcm.getTipoEventoRCx() != null ? rcm.getTipoEventoRCx().getDescripcion() : "");

                            if (rcm.getEstadoProceso() != null) {
                                rcmDTO.setEstado(rcm.getEstadoProceso().getDescripcion());
                            }

                            rcmDTO.setNombresYApellidosContrayente(rcm.getPrimerNombreContrayente()
                                    + (rcm.getSegundoNombreContrayente() != null && !rcm.getSegundoNombreContrayente().isEmpty() ? " " + rcm.getSegundoNombreContrayente() : "")
                                    + " " + rcm.getPrimerApellidoContrayente()
                                    + (rcm.getSegundoApellidoContrayente() != null && !rcm.getSegundoApellidoContrayente().isEmpty() ? " " + rcm.getSegundoApellidoContrayente() : ""));
                            
                            rcmDTO.setNombresYApellidosDeLaContrayente(rcm.getPrimerNombreDeLaContrayente()
                                    + (rcm.getSegundoNombreDeLaContrayente() != null && !rcm.getSegundoNombreDeLaContrayente().isEmpty() ? " " + rcm.getSegundoNombreDeLaContrayente() : "")
                                    + " " + rcm.getPrimerApellidoDeLaContrayente()
                                    + (rcm.getSegundoApellidoDeLaContrayente() != null && !rcm.getSegundoApellidoDeLaContrayente().isEmpty() ? " " + rcm.getSegundoApellidoDeLaContrayente() : ""));

                            rcmDTO.setDescPais(rcm.getPaisCelebracion() != null ? rcm.getPaisCelebracion().getDescripcion() : "");
                            rcmDTO.setDescDepto(rcm.getDeptoCelebracion() != null && rcm.getDeptoCelebracion().getCodDepto() > 0 ? rcm.getDeptoCelebracion().getDescripcion() : "");
                            rcmDTO.setDescMpio(rcm.getMpioCelebracion() != null ? rcm.getMpioCelebracion().getDescripcion() : "");

                            rcmDTO.setLugarDeCelebracion(rcmDTO.getDescPais() + " " + rcmDTO.getDescDepto() + " " + rcmDTO.getDescMpio());

                            rcmDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.srcw"));

                            listRcmDTO.add(rcmDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo validarExistenciaDeUnInscritoPorRcmContrayente listRcm", e);
                        }
                    }
                }

                if (listVrcm != null && listVrcm.size() > 0) {
                    int idRcmTemporal = 0;
                    for (SircRCM vrcm : listVrcm) {
                        try {
                            RcmDTO rcmDTO = new RcmDTO();
                            IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                            ViewLugarNacimiento nacimiento;
                            Oficina oficina;

                            rcmDTO.setIdRCM(idRcmTemporal--);
                            rcmDTO.setSerial(vrcm.getSerial());
                            rcmDTO.setFechaInscripcion(vrcm.getFechaInscripcion());
                            rcmDTO.setCodOficina(vrcm.getCodOficina());

                            rcmDTO.setClaseDocDeLaContrayente(vrcm.getClaseDocDeLaContrayente());
                            rcmDTO.setNumDocDeLaContrayente(vrcm.getNumDocDeLaContrayente());
                            rcmDTO.setPrimerApellidoDeLaContrayente(vrcm.getPrimerApellidoDeLaContrayente());
                            rcmDTO.setSegundoApellidoDeLaContrayente(vrcm.getSegundoApellidoDeLaContrayente() != null ? vrcm.getSegundoApellidoDeLaContrayente() : "");
                            rcmDTO.setPrimerNombreDeLaContrayente(vrcm.getPrimerNombreDeLaContrayente());
                            rcmDTO.setSegundoNombreDeLaContrayente(vrcm.getSegundoNombreDeLaContrayente() != null ? vrcm.getSegundoNombreDeLaContrayente() : "");

                            rcmDTO.setClaseDocContrayente(vrcm.getClaseDocContrayente());
                            rcmDTO.setNumDocContrayente(vrcm.getNumDocContrayente());
                            rcmDTO.setPrimerApellidoContrayente(vrcm.getPrimerApellidoContrayente());
                            rcmDTO.setSegundoApellidoContrayente(vrcm.getSegundoApellidoContrayente() != null ? vrcm.getSegundoApellidoContrayente() : "");
                            rcmDTO.setPrimerNombreContrayente(vrcm.getPrimerNombreContrayente());
                            rcmDTO.setSegundoNombreContrayente(vrcm.getSegundoNombreContrayente() != null ? vrcm.getSegundoNombreContrayente() : "");

                            rcmDTO.setFechaCelebracionMatrimonio(vrcm.getFechaCelebracionMatrimonio());
                            rcmDTO.setClaseMatrimonio(vrcm.getClaseMatrimonio());
                            rcmDTO.setTipoDocAntecedente(vrcm.getTipoDocAntecedente());
                            rcmDTO.setNumDocAntecendente(vrcm.getNumDocAntecedente());
                            rcmDTO.setEntidadCapitulaciones(vrcm.getEntidadCapitulaciones());
                            rcmDTO.setEntidadCapitulacionesDescripcion(vrcm.getEntidadCapitulacionesDescripcion());
                            rcmDTO.setNumNotaria(vrcm.getNumNotaria());
                            rcmDTO.setNumEscritura(vrcm.getNumEscritura());

                            rcmDTO.setEstado(vrcm.getEstado());

                            rcmDTO.setNombresYApellidosContrayente(vrcm.getPrimerNombreContrayente()
                                    + (vrcm.getSegundoNombreContrayente() != null && !vrcm.getSegundoNombreContrayente().isEmpty() ? " " + vrcm.getSegundoNombreContrayente() : "")
                                    + " " + vrcm.getPrimerApellidoContrayente()
                                    + (vrcm.getSegundoApellidoContrayente() != null && !vrcm.getSegundoApellidoContrayente().isEmpty() ? " " + vrcm.getSegundoApellidoContrayente() : ""));
                            
                            rcmDTO.setNombresYApellidosDeLaContrayente(vrcm.getPrimerNombreDeLaContrayente()
                                    + (vrcm.getSegundoNombreDeLaContrayente() != null && !vrcm.getSegundoNombreDeLaContrayente().isEmpty() ? " " + vrcm.getSegundoNombreDeLaContrayente() : "")
                                    + " " + vrcm.getPrimerApellidoDeLaContrayente()
                                    + (vrcm.getSegundoApellidoDeLaContrayente() != null && !vrcm.getSegundoApellidoDeLaContrayente().isEmpty() ? " " + vrcm.getSegundoApellidoDeLaContrayente() : ""));

                            oficina = oficinaDAO.obtenerOficinaporId(vrcm.getCodOficina());

                            if (oficina != null && oficina.getCodOficina() != null) {
                                rcmDTO.setDescripcionOficina(oficina.getDescripcion());
                            }

                            codDepto = vrcm.getDepartamentoCelebracion();
                            nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vrcm.getPaisCelebracion(), codDepto != null ? codDepto : 0, vrcm.getMpioCelebracion());

                            if (nacimiento == null) {
                                nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vrcm.getPaisCelebracion(), codDepto != null ? codDepto : 0, vrcm.getMpioCelebracion());
                            }

                            if (nacimiento == null) {
                                Pais p = lugarNacimientoDao.consultarPais(vrcm.getPaisCelebracion());
                                Depto d = lugarNacimientoDao.consultarDepto(codDepto);
                                Mpio m = lugarNacimientoDao.consultarMpio(vrcm.getMpioCelebracion());

                                if (m == null) {
                                    JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                                    daoMpio.find("Mpio.findByPaisMpioDepto",
                                            new String[]{"pais", "depto", "mpio"},
                                            vrcm.getPaisCelebracion(), codDepto, vrcm.getMpioCelebracion());
                                }

                                if (p != null || d != null || m != null) {
                                    nacimiento = new ViewLugarNacimiento();
                                    nacimiento.setCodPais(p != null ? p.getCodPais() : null);
                                    nacimiento.setDescPais(p != null ? p.getDescripcion() : null);
                                    nacimiento.setCodDepto(d != null ? d.getCodDepto() : null);
                                    nacimiento.setDescDepto(d != null ? d.getDescripcion() : null);
                                    nacimiento.setCodMpio(m != null ? m.getCodMpio() : null);
                                    nacimiento.setDescMpio(m != null ? m.getDescripcion() : null);
                                }
                            }

                            rcmDTO.setDescPais(nacimiento != null && nacimiento.getDescPais() != null ? nacimiento.getDescPais() : "");
                            rcmDTO.setDescDepto(nacimiento != null && nacimiento.getCodDepto() != null && nacimiento.getCodDepto() > 0 ? nacimiento.getDescDepto() : "");
                            rcmDTO.setDescMpio(nacimiento != null && nacimiento.getDescMpio() != null ? nacimiento.getDescMpio() : "");

                            rcmDTO.setLugarDeCelebracion(rcmDTO.getDescPais() + " " + rcmDTO.getDescDepto() + " " + rcmDTO.getDescMpio());

                            rcmDTO.setTipoDeclarante(vrcm.getTipoDeclarante());
                            rcmDTO.setCodDeclaranteJuridico(vrcm.getTipoDeclaranteJuridico());
                            rcmDTO.setClaseDocDeclarante(vrcm.getClaseDocDenunciante());
                            rcmDTO.setNumDocIdentidadDeclarante(vrcm.getNumDocDenunciante());
                            rcmDTO.setPrimerApellidoDeclarante(vrcm.getPrimerApellidoDenunciante());
                            rcmDTO.setSegundoApellidoDeclarante(vrcm.getSegundoApellidoDenunciante());
                            rcmDTO.setPrimerNombreDeclarante(vrcm.getPrimerNombreDenunciante());
                            rcmDTO.setSegundoNombreDeclarante(vrcm.getSegundoNombreDenunciante());

                            rcmDTO.setFechaOtorgamiento(vrcm.getFechaOtorgamientoEscritura());
                            rcmDTO.setFuncionarioQueAutoriza(vrcm.getFuncionarioQueAutoriza());

                            rcmDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.sirc"));

                            listRcmDTO.add(rcmDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo validarExistenciaDeUnInscritoPorRcmContrayente  listVrcm", e);
                        }
                    }
                }
            } else {
                listRcmDTO = null;
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        }

        return listRcmDTO;
    }

    /**
     * validar la existencia de un inscrito por rcm de la contrayente, busca por
     * numero de la contrayente
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita la firma del metodo para que reciba el tipo de documento del
     * contrayente</li>
     * <li>Se añade la clase de documento al llamado del método
     * vrcmDao.validarExistenciaDeUnInscritoPorRcmDeLaContrayente.</li>
     * </ul>
     * <p>José Polo - 2017-10-27.</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se modifica el método para que almacene los nombres y documentos de
     * ambos contrayentes.</li>
     * </ul>
     * <p>José Polo - 2018-03-15.</p>
     * 
     * @param numeroDeLaContrayente
     * @return
     */
    @Override
    public List<RcmDTO> validarExistenciaDeUnInscritoPorRcmDeLaContrayente(String numeroDeLaContrayente, String claseDocContrayente) {
        Short codDepto = 0;
        List<RcmDTO> listRcmDTO = new ArrayList<RcmDTO>();
        List<Rcm> listRcm;
        List<SircRCM> listVrcm;

        try {
            numeroDeLaContrayente = completarZeros(numeroDeLaContrayente, claseDocContrayente);
            listRcm = rcmDAO.validarExistenciaDeUnInscritoPorRcmDeLaContrayente(numeroDeLaContrayente);
            listVrcm = vrcmDao.validarExistenciaDeUnInscritoPorRcmDeLaContrayente(numeroDeLaContrayente, claseDocContrayente);

            if ((listRcm != null && listRcm.size() > 0) || (listVrcm != null && listVrcm.size() > 0)) {
                if (listRcm != null && listRcm.size() > 0) {
                    for (Rcm rcm : listRcm) {
                        try {
                            RcmDTO rcmDTO = new RcmDTO();
                            rcmDTO.setIdRCM(rcm.getIdRCM());
                            rcmDTO.setNotas(rcm.getNotas());
                            rcmDTO.setSerial(rcm.getSerial());
                            rcmDTO.setFechaInscripcion(rcm.getFechaInscripcion());
                            rcmDTO.setTomo(rcm.getTomo());
                            rcmDTO.setFolio(rcm.getFolio());

                            rcmDTO.setNumDocContrayente(rcm.getNumDocContrayente());
                            rcmDTO.setNumDocDeLaContrayente(rcm.getNumDocDeLaContrayente());
                            rcmDTO.setPrimerApellidoDeLaContrayente(rcm.getPrimerApellidoDeLaContrayente());
                            rcmDTO.setSegundoApellidoDeLaContrayente(rcm.getSegundoApellidoDeLaContrayente() != null ? rcm.getSegundoApellidoDeLaContrayente() : "");
                            rcmDTO.setPrimerNombreDeLaContrayente(rcm.getPrimerNombreDeLaContrayente());
                            rcmDTO.setSegundoNombreDeLaContrayente(rcm.getSegundoNombreDeLaContrayente() != null ? rcm.getSegundoNombreDeLaContrayente() : "");

                            rcmDTO.setFechaCelebracionMatrimonio(rcm.getFechaCelebracionMatrimonio());
                            rcmDTO.setDescripcionOficina(rcm.getCodOficinaRCM() != null ? rcm.getCodOficinaRCM().getDescripcion() : "");
                            rcmDTO.setTipoEventoRCX(rcm.getTipoEventoRCx() != null ? rcm.getTipoEventoRCx().getDescripcion() : "");

                            if (rcm.getEstadoProceso() != null) {
                                rcmDTO.setEstado(rcm.getEstadoProceso().getDescripcion());
                            }

                            rcmDTO.setNombresYApellidosContrayente(rcm.getPrimerNombreContrayente()
                                    + (rcm.getSegundoNombreContrayente() != null && !rcm.getSegundoNombreContrayente().isEmpty() ? " " + rcm.getSegundoNombreContrayente() : "")
                                    + " " + rcm.getPrimerApellidoContrayente()
                                    + (rcm.getSegundoApellidoContrayente() != null && !rcm.getSegundoApellidoContrayente().isEmpty() ? " " + rcm.getSegundoApellidoContrayente() : ""));
                            
                            rcmDTO.setNombresYApellidosDeLaContrayente(rcm.getPrimerNombreDeLaContrayente()
                                    + (rcm.getSegundoNombreDeLaContrayente() != null && !rcm.getSegundoNombreDeLaContrayente().isEmpty() ? " " + rcm.getSegundoNombreDeLaContrayente() : "")
                                    + " " + rcm.getPrimerApellidoDeLaContrayente()
                                    + (rcm.getSegundoApellidoDeLaContrayente() != null && !rcm.getSegundoApellidoDeLaContrayente().isEmpty() ? " " + rcm.getSegundoApellidoDeLaContrayente() : ""));

                            rcmDTO.setDescPais(rcm.getPaisCelebracion() != null ? rcm.getPaisCelebracion().getDescripcion() : "");
                            rcmDTO.setDescDepto(rcm.getDeptoCelebracion() != null && rcm.getDeptoCelebracion().getCodDepto() > 0 ? rcm.getDeptoCelebracion().getDescripcion() : "");
                            rcmDTO.setDescMpio(rcm.getMpioCelebracion() != null ? rcm.getMpioCelebracion().getDescripcion() : "");

                            rcmDTO.setLugarDeCelebracion(rcmDTO.getDescPais() + " " + rcmDTO.getDescDepto() + " " + rcmDTO.getDescMpio());

                            rcmDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.srcw"));

                            listRcmDTO.add(rcmDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo validarExistenciaDeUnInscritoPorRcmDeLaContrayente listRcm", e);
                        }
                    }
                }

                if (listVrcm != null && listVrcm.size() > 0) {
                    int idRcmTemporal = 0;
                    for (SircRCM vrcm : listVrcm) {
                        try {
                            RcmDTO rcmDTO = new RcmDTO();
                            IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                            ViewLugarNacimiento nacimiento;
                            Oficina oficina;

                            rcmDTO.setIdRCM(idRcmTemporal--);
                            rcmDTO.setSerial(vrcm.getSerial());
                            rcmDTO.setFechaInscripcion(vrcm.getFechaInscripcion());
                            rcmDTO.setCodOficina(vrcm.getCodOficina());

                            rcmDTO.setClaseDocDeLaContrayente(vrcm.getClaseDocDeLaContrayente());
                            rcmDTO.setNumDocDeLaContrayente(vrcm.getNumDocDeLaContrayente());
                            rcmDTO.setPrimerApellidoDeLaContrayente(vrcm.getPrimerApellidoDeLaContrayente());
                            rcmDTO.setSegundoApellidoDeLaContrayente(vrcm.getSegundoApellidoDeLaContrayente() != null ? vrcm.getSegundoApellidoDeLaContrayente() : "");
                            rcmDTO.setPrimerNombreDeLaContrayente(vrcm.getPrimerNombreDeLaContrayente());
                            rcmDTO.setSegundoNombreDeLaContrayente(vrcm.getSegundoNombreDeLaContrayente() != null ? vrcm.getSegundoNombreDeLaContrayente() : "");

                            rcmDTO.setClaseDocContrayente(vrcm.getClaseDocContrayente());
                            rcmDTO.setNumDocContrayente(vrcm.getNumDocContrayente());
                            rcmDTO.setPrimerApellidoContrayente(vrcm.getPrimerApellidoContrayente());
                            rcmDTO.setSegundoApellidoContrayente(vrcm.getSegundoApellidoContrayente() != null ? vrcm.getSegundoApellidoContrayente() : "");
                            rcmDTO.setPrimerNombreContrayente(vrcm.getPrimerNombreContrayente());
                            rcmDTO.setSegundoNombreContrayente(vrcm.getSegundoNombreContrayente() != null ? vrcm.getSegundoNombreContrayente() : "");

                            rcmDTO.setFechaCelebracionMatrimonio(vrcm.getFechaCelebracionMatrimonio());
                            rcmDTO.setClaseMatrimonio(vrcm.getClaseMatrimonio());
                            rcmDTO.setTipoDocAntecedente(vrcm.getTipoDocAntecedente());
                            rcmDTO.setNumDocAntecendente(vrcm.getNumDocAntecedente());
                            rcmDTO.setEntidadCapitulaciones(vrcm.getEntidadCapitulaciones());
                            rcmDTO.setEntidadCapitulacionesDescripcion(vrcm.getEntidadCapitulacionesDescripcion());
                            rcmDTO.setNumNotaria(vrcm.getNumNotaria());
                            rcmDTO.setNumEscritura(vrcm.getNumEscritura());

                            rcmDTO.setEstado(vrcm.getEstado());

                            rcmDTO.setNombresYApellidosContrayente(vrcm.getPrimerNombreContrayente()
                                    + (vrcm.getSegundoNombreContrayente() != null && !vrcm.getSegundoNombreContrayente().isEmpty() ? " " + vrcm.getSegundoNombreContrayente() : "")
                                    + " " + vrcm.getPrimerApellidoContrayente()
                                    + (vrcm.getSegundoApellidoContrayente() != null && !vrcm.getSegundoApellidoContrayente().isEmpty() ? " " + vrcm.getSegundoApellidoContrayente() : ""));
                            
                            rcmDTO.setNombresYApellidosDeLaContrayente(vrcm.getPrimerNombreDeLaContrayente()
                                    + (vrcm.getSegundoNombreDeLaContrayente() != null && !vrcm.getSegundoNombreDeLaContrayente().isEmpty() ? " " + vrcm.getSegundoNombreDeLaContrayente() : "")
                                    + " " + vrcm.getPrimerApellidoDeLaContrayente()
                                    + (vrcm.getSegundoApellidoDeLaContrayente() != null && !vrcm.getSegundoApellidoDeLaContrayente().isEmpty() ? " " + vrcm.getSegundoApellidoDeLaContrayente() : ""));

                            oficina = oficinaDAO.obtenerOficinaporId(vrcm.getCodOficina());

                            if (oficina != null && oficina.getCodOficina() != null) {
                                rcmDTO.setDescripcionOficina(oficina.getDescripcion());
                            }

                            codDepto = vrcm.getDepartamentoCelebracion();
                            nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vrcm.getPaisCelebracion(), codDepto != null ? codDepto : 0, vrcm.getMpioCelebracion());

                            if (nacimiento == null) {
                                nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vrcm.getPaisCelebracion(), codDepto != null ? codDepto : 0, vrcm.getMpioCelebracion());
                            }

                            if (nacimiento == null) {
                                Pais p = lugarNacimientoDao.consultarPais(vrcm.getPaisCelebracion());
                                Depto d = lugarNacimientoDao.consultarDepto(codDepto);
                                Mpio m = lugarNacimientoDao.consultarMpio(vrcm.getMpioCelebracion());

                                if (m == null) {
                                    JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                                    daoMpio.find("Mpio.findByPaisMpioDepto",
                                            new String[]{"pais", "depto", "mpio"},
                                            vrcm.getPaisCelebracion(), codDepto, vrcm.getMpioCelebracion());
                                }

                                if (p != null || d != null || m != null) {
                                    nacimiento = new ViewLugarNacimiento();
                                    nacimiento.setCodPais(p != null ? p.getCodPais() : null);
                                    nacimiento.setDescPais(p != null ? p.getDescripcion() : null);
                                    nacimiento.setCodDepto(d != null ? d.getCodDepto() : null);
                                    nacimiento.setDescDepto(d != null ? d.getDescripcion() : null);
                                    nacimiento.setCodMpio(m != null ? m.getCodMpio() : null);
                                    nacimiento.setDescMpio(m != null ? m.getDescripcion() : null);
                                }
                            }

                            rcmDTO.setDescPais(nacimiento != null && nacimiento.getDescPais() != null ? nacimiento.getDescPais() : "");
                            rcmDTO.setDescDepto(nacimiento != null && nacimiento.getCodDepto() != null && nacimiento.getCodDepto() > 0 ? nacimiento.getDescDepto() : "");
                            rcmDTO.setDescMpio(nacimiento != null && nacimiento.getDescMpio() != null ? nacimiento.getDescMpio() : "");

                            rcmDTO.setLugarDeCelebracion(rcmDTO.getDescPais() + " " + rcmDTO.getDescDepto() + " " + rcmDTO.getDescMpio());

                            rcmDTO.setTipoDeclarante(vrcm.getTipoDeclarante());
                            rcmDTO.setCodDeclaranteJuridico(vrcm.getTipoDeclaranteJuridico());
                            rcmDTO.setClaseDocDeclarante(vrcm.getClaseDocDenunciante());
                            rcmDTO.setNumDocIdentidadDeclarante(vrcm.getNumDocDenunciante());
                            rcmDTO.setPrimerApellidoDeclarante(vrcm.getPrimerApellidoDenunciante());
                            rcmDTO.setSegundoApellidoDeclarante(vrcm.getSegundoApellidoDenunciante());
                            rcmDTO.setPrimerNombreDeclarante(vrcm.getPrimerNombreDenunciante());
                            rcmDTO.setSegundoNombreDeclarante(vrcm.getSegundoNombreDenunciante());

                            rcmDTO.setFechaOtorgamiento(vrcm.getFechaOtorgamientoEscritura());
                            rcmDTO.setFuncionarioQueAutoriza(vrcm.getFuncionarioQueAutoriza());

                            rcmDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.sirc"));

                            listRcmDTO.add(rcmDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo validarExistenciaDeUnInscritoPorRcmDeLaContrayente listVrcm", e);
                        }
                    }
                }
            } else {
                listRcmDTO = null;
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        }

        return listRcmDTO;
    }

    /**
     * Metodo que obtiene El NAFS del Inscrito Para un RCD Esta consulta se
     * realiza en la tabla "Rcd" Y en la vista "Vrcd" Las consulta Estan creadas
     * en los Daos "RcdDao y VrcdDao"
     *
     * @param apellido1
     * @param nombre1
     * @param apellido2
     * @param nombre2
     * @param fechaN
     * @param codSexo
     * @param codOficina
     * @return
     */
    @Override
    public List<RcdDTO> buscarPorNAFSRCD(String apellido1, String apellido2, String nombre1, String nombre2, Date fechaN,
            String codSexo, String codOficina) {
        String pais, departamento, municipio;
        Short codDepto = 0;
        IRcdDao rcdDAO = new RcdDao();
        List<RcdDTO> listRcdDTO = new ArrayList<RcdDTO>();

        List<Rcd> listRcd;
        List<SircRCD> listVrcd;

        try {
            listRcd = rcdDAO.buscarPorNAFS(apellido1.toUpperCase(), apellido2.toUpperCase(), nombre1.toUpperCase(), nombre2.toUpperCase(), fechaN, codSexo, codOficina);
            listVrcd = vrcdDao.buscarPorNAFS(apellido1.toUpperCase(), apellido2.toUpperCase(), nombre1.toUpperCase(), nombre2.toUpperCase(), fechaN, codSexo, codOficina);

            if ((listRcd != null && listRcd.size() > 0) || (listVrcd != null && listVrcd.size() > 0)) {
                if (listRcd != null && listRcd.size() > 0) {
                    for (Rcd rcd : listRcd) {
                        try {
                            RcdDTO rcdDTO = new RcdDTO();
                            rcdDTO.setNumeroDocIdentidadFallecido(rcd.getNumDocIdentidadFallecido());
                            rcdDTO.setSerial(rcd.getSerial());
                            rcdDTO.setNotas(rcd.getNotas());
                            rcdDTO.setTomo(rcd.getTomo());
                            rcdDTO.setFolio(rcd.getFolio());
                            rcdDTO.setApellido1Fallecido(rcd.getApellido1Fallecido());
                            rcdDTO.setApellido2Fallecido(rcd.getApellido2Fallecido());
                            rcdDTO.setNombre1Fallecido(rcd.getNombre1Fallecido());
                            rcdDTO.setNombre2Fallecido(rcd.getNombre2Fallecido());
                            rcdDTO.setFechaInscripcion(rcd.getFechaInscripcion());
                            rcdDTO.setFechaDefuncion(rcd.getFechaDefuncion());
                            rcdDTO.setSexo(rcd.getSexo() != null ? rcd.getSexo().getDescripcion() : "");
                            rcdDTO.setEstado(rcd.getEstadoProceso() != null ? rcd.getEstadoProceso().getDescripcion() : "");
                            rcdDTO.setDescripcionOficina(rcd.getCodOficinaRCD() != null ? rcd.getCodOficinaRCD().getDescripcion() : "");
                            rcdDTO.setTipoEventoRCX(rcd.getTipoEventoRCx() != null ? rcd.getTipoEventoRCx().getDescripcion() : "");

                            rcdDTO.setDescPais(rcd.getPaisDefuncion() != null ? rcd.getPaisDefuncion().getDescripcion() : "");
                            rcdDTO.setDescDepto(rcd.getDeptoDefuncion() != null && rcd.getDeptoDefuncion().getCodDepto() > 0 ? rcd.getDeptoDefuncion().getDescripcion() : "");
                            rcdDTO.setDescMpio(rcd.getMpioDefuncion() != null ? rcd.getMpioDefuncion().getDescripcion() : "");

                            rcdDTO.setLugarDeDefuncion(rcdDTO.getDescPais() + " " + rcdDTO.getDescDepto() + " " + rcdDTO.getDescMpio());

                            rcdDTO.setIdRCD(rcd.getIdRCD());

                            rcdDTO.setNombresYApellidos(rcd.getNombre1Fallecido()
                                    + (rcd.getNombre2Fallecido() != null && !rcd.getNombre2Fallecido().isEmpty() ? " " + rcd.getNombre2Fallecido() : "")
                                    + " " + rcd.getApellido1Fallecido()
                                    + (rcd.getApellido2Fallecido() != null && !rcd.getApellido2Fallecido().isEmpty() ? " " + rcd.getApellido2Fallecido() : ""));

                            rcdDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.srcw"));

                            listRcdDTO.add(rcdDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo buscarPorNAFSRCD listRcd", e);
                        }
                    }
                }

                if (listVrcd != null && listVrcd.size() > 0) {
                    int idRcdTemporal = 0;
                    JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
                    Sexo s;

                    for (SircRCD vrcd : listVrcd) {
                        try {
                            IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                            ViewLugarNacimiento nacimiento;
                            Oficina oficina;

                            RcdDTO rcdDTO = new RcdDTO();
                            rcdDTO.setIdRCD(idRcdTemporal--);
                            rcdDTO.setNumeroDocIdentidadFallecido(vrcd.getNumDocIdentidadFallecido());
                            rcdDTO.setSerial(vrcd.getSerial());
                            rcdDTO.setApellido1Fallecido(vrcd.getApellido1Fallecido());
                            rcdDTO.setApellido2Fallecido(vrcd.getApellido2Fallecido());
                            rcdDTO.setNombre1Fallecido(vrcd.getNombre1Fallecido());
                            rcdDTO.setNombre2Fallecido(vrcd.getNombre2Fallecido());
                            rcdDTO.setFechaInscripcion(vrcd.getFechaInscripcion());
                            rcdDTO.setFechaDefuncion(vrcd.getFechaDefuncion());

                            s = vrcd.getSexo() != null ? daoSexo.find(vrcd.getSexo()) : null;

                            rcdDTO.setSexo(s != null ? s.getDescripcion() : "");

                            rcdDTO.setEstado(vrcd.getEstado());

                            rcdDTO.setNombresYApellidos(vrcd.getNombre1Fallecido()
                                    + (vrcd.getNombre2Fallecido() != null && !vrcd.getNombre2Fallecido().isEmpty() ? " " + vrcd.getNombre2Fallecido() : "")
                                    + " " + vrcd.getApellido1Fallecido()
                                    + (vrcd.getApellido2Fallecido() != null && !vrcd.getApellido2Fallecido().isEmpty() ? " " + vrcd.getApellido2Fallecido() : ""));

                            oficina = oficinaDAO.obtenerOficinaporId(vrcd.getCodOficina());

                            if (oficina != null && oficina.getCodOficina() != null) {
                                rcdDTO.setDescripcionOficina(oficina.getDescripcion());
                            }

                            codDepto = (Short) vrcd.getDeptoDefuncion();
                            codDepto = codDepto == null ? 0 : codDepto;
                            nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vrcd.getPaisDefuncion(), codDepto, vrcd.getMpioDefuncion());

                            if (nacimiento == null) {
                                nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vrcd.getPaisDefuncion(), codDepto, vrcd.getMpioDefuncion());
                            }

                            if (nacimiento == null) {
                                Pais p = lugarNacimientoDao.consultarPais(vrcd.getPaisDefuncion());
                                Depto d = lugarNacimientoDao.consultarDepto(codDepto);
                                Mpio m = lugarNacimientoDao.consultarMpio(vrcd.getMpioDefuncion());

                                if (m == null) {
                                    JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                                    daoMpio.find("Mpio.findByPaisMpioDepto",
                                            new String[]{"pais", "depto", "mpio"},
                                            vrcd.getPaisDefuncion(), codDepto, vrcd.getMpioDefuncion());
                                }

                                if (p != null || d != null || m != null) {
                                    nacimiento = new ViewLugarNacimiento();
                                    nacimiento.setCodPais(p != null ? p.getCodPais() : null);
                                    nacimiento.setDescPais(p != null ? p.getDescripcion() : null);
                                    nacimiento.setCodDepto(d != null ? d.getCodDepto() : null);
                                    nacimiento.setDescDepto(d != null ? d.getDescripcion() : null);
                                    nacimiento.setCodMpio(m != null ? m.getCodMpio() : null);
                                    nacimiento.setDescMpio(m != null ? m.getDescripcion() : null);
                                }
                            }

                            pais = nacimiento != null && nacimiento.getDescPais() != null ? nacimiento.getDescPais() : "";
                            departamento = nacimiento != null && nacimiento.getDescDepto() != null
                                    && nacimiento.getCodDepto() != null && nacimiento.getCodDepto() > 0 ? nacimiento.getDescDepto() : "";
                            municipio = nacimiento != null && nacimiento.getDescMpio() != null ? nacimiento.getDescMpio() : "";

                            rcdDTO.setCodPais(vrcd.getPaisDefuncion());
                            rcdDTO.setDeptoDefuncion(codDepto);
                            rcdDTO.setMpioDefuncion(vrcd.getMpioDefuncion());

                            rcdDTO.setDescPais(pais);
                            rcdDTO.setDescDepto(departamento);
                            rcdDTO.setDescMpio(municipio);

                            rcdDTO.setLugarDeDefuncion(pais + " " + departamento + " " + municipio);

                            rcdDTO.setHoraDefuncion(vrcd.getHoraDefuncion());
                            rcdDTO.setFechaSentencia(vrcd.getFechaSentencia());
                            rcdDTO.setCargoFuncionario(vrcd.getCargoFuncionario());
                            rcdDTO.setNombresFuncionario(vrcd.getNombresFuncionario());
                            rcdDTO.setTipoDeclarante(vrcd.getTipoDeclarante());
                            rcdDTO.setTipoDeclaranteJuridico(vrcd.getTipoDeclaranteJuridico());
                            rcdDTO.setClaseDocIdentidadDenunciante(vrcd.getClaseDocIdentidadDenunciante());
                            rcdDTO.setNumDocIdentidadDenunciante(vrcd.getNumDocIdentidadDenunciante());
                            rcdDTO.setClaseDocIdentidadTestigo1(vrcd.getClaseDocIdentidadTestigo1());
                            rcdDTO.setClaseDocIdentidadTestigo2(vrcd.getClaseDocIdentidadTestigo2());
                            rcdDTO.setNombresFuncionarioAutoriza(vrcd.getNombresFuncionarioAutoriza());
                            rcdDTO.setDocAntecedente(vrcd.getDocAntecedente());
                            rcdDTO.setNumCertificadoDefuncion(vrcd.getNumCertificadoDefuncion());
                            rcdDTO.setNotas(vrcd.getNotas());

                            rcdDTO.setCodOficina(vrcd.getCodOficina());
                            rcdDTO.setNombre1Fallecido(vrcd.getNombre1Fallecido());
                            rcdDTO.setNombre2Fallecido(vrcd.getNombre2Fallecido());
                            rcdDTO.setApellido1Fallecido(vrcd.getApellido1Fallecido());
                            rcdDTO.setApellido2Fallecido(vrcd.getApellido2Fallecido());
                            rcdDTO.setPrimerApellidoDeclarante(vrcd.getApellido1Denunciante());
                            rcdDTO.setPrimerNombreDeclarante(vrcd.getNombre1Denunciante());
                            rcdDTO.setSegundoApellidoDeclarante(vrcd.getApellido2Denunciante());
                            rcdDTO.setSegundoNombreDeclarante(vrcd.getNombre2Denunciante());
                            rcdDTO.setPrimerApellidoTestigo1(vrcd.getApellido1Testigo1());
                            rcdDTO.setPrimerApellidoTestigo2(vrcd.getApellido1Testigo2());
                            rcdDTO.setSegundoApellidoTestigo1(vrcd.getApellido2Testigo1());
                            rcdDTO.setSegundoApellidoTestigo2(vrcd.getApellido2Testigo2());
                            rcdDTO.setPrimerNombreTestigo1(vrcd.getNombre1Testigo1());
                            rcdDTO.setPrimerNombreTestigo2(vrcd.getNombre1Testigo2());
                            rcdDTO.setSegundoNombreTestigo1(vrcd.getNombre2Testigo1());
                            rcdDTO.setSegundoNombreTestigo2(vrcd.getNombre2Testigo2());

                            rcdDTO.setPaisDefuncion(vrcd.getPaisDefuncion());
                            rcdDTO.setMpioDefuncion(vrcd.getMpioDefuncion());
                            rcdDTO.setDeptoDefuncion(vrcd.getDeptoDefuncion());

                            rcdDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.sirc"));

                            listRcdDTO.add(rcdDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo buscarPorNAFSRCD listVrcd", e);
                        }
                    }
                }
            } else {
                listRcdDTO = null;
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        }

        return listRcdDTO;
    }

    /**
     * Metodo que obtiene El NAFS del Contrayente Para un RCM Esta consulta se
     * realiza en la tabla "Rcm" Y en la vista "Vrcm Las consulta Estan creadas
     * en los Daos "RcmDao y VrcnDao".
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se añaden los datos de la contrayente para que se muestren en el formulario.</li>
     * </ul>
     * <p>José Polo - 2018-03-15.</p>
     * 
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaN
     * @param codOficina
     * @return
     */
    @Override
    public List<RcmDTO> buscarPorNAFSRCMDelContrayente(String apellido1, String apellido2, String nombre1, String nombre2, Date fechaN,
            String codOficina) {
        Short codDepto = 0;
        IRcmDao rcmDAO = new RcmDao();

        List<Rcm> listRcm;
        List<SircRCM> listVrcm;
        List<RcmDTO> listRcmDTO = new ArrayList<RcmDTO>();

        listRcm = rcmDAO.buscarPorNAFSContrayente(apellido1.toUpperCase(), apellido2.toUpperCase(), nombre1.toUpperCase(), nombre2.toUpperCase(), fechaN, codOficina);
        listVrcm = vrcmDao.buscarPorNAFSDelContrayente(apellido1.toUpperCase(), apellido2.toUpperCase(), nombre1.toUpperCase(), nombre2.toUpperCase(), fechaN, codOficina);

        if ((listRcm != null && listRcm.size() > 0) || (listVrcm != null && listVrcm.size() > 0)) {
            if (listRcm != null && listRcm.size() > 0) {
                for (Rcm rcm : listRcm) {
                    try {
                        RcmDTO rcmDTO = new RcmDTO();
                        rcmDTO.setNumDocContrayente(rcm.getNumDocContrayente());
                        rcmDTO.setNumDocDeLaContrayente(rcm.getNumDocDeLaContrayente());
                        rcmDTO.setTomo(rcm.getTomo());
                        rcmDTO.setNotas(rcm.getNotas());
                        rcmDTO.setFolio(rcm.getFolio());
                        rcmDTO.setPrimerApellidoContrayente(rcm.getPrimerApellidoContrayente());
                        rcmDTO.setSegundoApellidoContrayente(rcm.getSegundoApellidoContrayente() != null ? rcm.getSegundoApellidoContrayente() : "");
                        rcmDTO.setPrimerNombreContrayente(rcm.getPrimerNombreContrayente());
                        rcmDTO.setSegundoNombreContrayente(rcm.getSegundoNombreContrayente() != null ? rcm.getSegundoNombreContrayente() : "");
                        rcmDTO.setDescripcionOficina(rcm.getCodOficinaRCM() != null ? rcm.getCodOficinaRCM().getDescripcion() : "");
                        rcmDTO.setFechaInscripcion(rcm.getFechaInscripcion());
                        rcmDTO.setFechaCelebracionMatrimonio(rcm.getFechaCelebracionMatrimonio());
                        rcmDTO.setEstado(rcm.getEstadoProceso() != null ? rcm.getEstadoProceso().getDescripcion() : "");
                        rcmDTO.setTipoEventoRCX(rcm.getTipoEventoRCx() != null ? rcm.getTipoEventoRCx().getDescripcion() : "");

                        rcmDTO.setIdRCM(rcm.getIdRCM());

                        rcmDTO.setNombresYApellidosContrayente(rcm.getPrimerNombreContrayente()
                                    + (rcm.getSegundoNombreContrayente() != null && !rcm.getSegundoNombreContrayente().isEmpty() ? " " + rcm.getSegundoNombreContrayente() : "")
                                    + " " + rcm.getPrimerApellidoContrayente()
                                    + (rcm.getSegundoApellidoContrayente() != null && !rcm.getSegundoApellidoContrayente().isEmpty() ? " " + rcm.getSegundoApellidoContrayente() : ""));
                            
                        rcmDTO.setNombresYApellidosDeLaContrayente(rcm.getPrimerNombreDeLaContrayente()
                                + (rcm.getSegundoNombreDeLaContrayente() != null && !rcm.getSegundoNombreDeLaContrayente().isEmpty() ? " " + rcm.getSegundoNombreDeLaContrayente() : "")
                                + " " + rcm.getPrimerApellidoDeLaContrayente()
                                + (rcm.getSegundoApellidoDeLaContrayente() != null && !rcm.getSegundoApellidoDeLaContrayente().isEmpty() ? " " + rcm.getSegundoApellidoDeLaContrayente() : ""));

                        rcmDTO.setDescPais(rcm.getPaisCelebracion() != null ? rcm.getPaisCelebracion().getDescripcion() : "");
                        rcmDTO.setDescDepto(rcm.getDeptoCelebracion() != null && rcm.getDeptoCelebracion().getCodDepto() > 0 ? rcm.getDeptoCelebracion().getDescripcion() : "");
                        rcmDTO.setDescMpio(rcm.getMpioCelebracion() != null ? rcm.getMpioCelebracion().getDescripcion() : "");

                        rcmDTO.setLugarDeCelebracion(rcmDTO.getDescPais() + " " + rcmDTO.getDescDepto() + " " + rcmDTO.getDescMpio());

                        rcmDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.srcw"));

                        listRcmDTO.add(rcmDTO);
                    } catch (Exception e) {
                        LOG.log(Level.SEVERE, "Carga de datos en el ciclo buscarPorNAFSRCMDelContrayente listRcm", e);
                    }
                }
            }

            if (listVrcm != null && listVrcm.size() > 0) {
                int idRcmTemporal = 0;
                for (SircRCM vrcm : listVrcm) {
                    try {
                        RcmDTO rcmDTO = new RcmDTO();
                        IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                        ViewLugarNacimiento nacimiento;
                        Oficina oficina;

                        rcmDTO.setIdRCM(idRcmTemporal--);
                        rcmDTO.setSerial(vrcm.getSerial());
                        rcmDTO.setFechaInscripcion(vrcm.getFechaInscripcion());
                        rcmDTO.setCodOficina(vrcm.getCodOficina());

                        rcmDTO.setClaseDocDeLaContrayente(vrcm.getClaseDocDeLaContrayente());
                        rcmDTO.setNumDocDeLaContrayente(vrcm.getNumDocDeLaContrayente());
                        rcmDTO.setPrimerApellidoDeLaContrayente(vrcm.getPrimerApellidoDeLaContrayente());
                        rcmDTO.setSegundoApellidoDeLaContrayente(vrcm.getSegundoApellidoDeLaContrayente() != null ? vrcm.getSegundoApellidoDeLaContrayente() : "");
                        rcmDTO.setPrimerNombreDeLaContrayente(vrcm.getPrimerNombreDeLaContrayente());
                        rcmDTO.setSegundoNombreDeLaContrayente(vrcm.getSegundoNombreDeLaContrayente() != null ? vrcm.getSegundoNombreDeLaContrayente() : "");

                        rcmDTO.setClaseDocContrayente(vrcm.getClaseDocContrayente());
                        rcmDTO.setNumDocContrayente(vrcm.getNumDocContrayente());
                        rcmDTO.setPrimerApellidoContrayente(vrcm.getPrimerApellidoContrayente());
                        rcmDTO.setSegundoApellidoContrayente(vrcm.getSegundoApellidoContrayente() != null ? vrcm.getSegundoApellidoContrayente() : "");
                        rcmDTO.setPrimerNombreContrayente(vrcm.getPrimerNombreContrayente());
                        rcmDTO.setSegundoNombreContrayente(vrcm.getSegundoNombreContrayente() != null ? vrcm.getSegundoNombreContrayente() : "");

                        rcmDTO.setFechaCelebracionMatrimonio(vrcm.getFechaCelebracionMatrimonio());
                        rcmDTO.setClaseMatrimonio(vrcm.getClaseMatrimonio());
                        rcmDTO.setTipoDocAntecedente(vrcm.getTipoDocAntecedente());
                        rcmDTO.setNumDocAntecendente(vrcm.getNumDocAntecedente());
                        rcmDTO.setEntidadCapitulaciones(vrcm.getEntidadCapitulaciones());
                        rcmDTO.setEntidadCapitulacionesDescripcion(vrcm.getEntidadCapitulacionesDescripcion());
                        rcmDTO.setNumNotaria(vrcm.getNumNotaria());
                        rcmDTO.setNumEscritura(vrcm.getNumEscritura());

                        rcmDTO.setEstado(vrcm.getEstado());

                        rcmDTO.setNombresYApellidosContrayente(vrcm.getPrimerNombreContrayente()
                                    + (vrcm.getSegundoNombreContrayente() != null && !vrcm.getSegundoNombreContrayente().isEmpty() ? " " + vrcm.getSegundoNombreContrayente() : "")
                                    + " " + vrcm.getPrimerApellidoContrayente()
                                    + (vrcm.getSegundoApellidoContrayente() != null && !vrcm.getSegundoApellidoContrayente().isEmpty() ? " " + vrcm.getSegundoApellidoContrayente() : ""));
                            
                        rcmDTO.setNombresYApellidosDeLaContrayente(vrcm.getPrimerNombreDeLaContrayente()
                                + (vrcm.getSegundoNombreDeLaContrayente() != null && !vrcm.getSegundoNombreDeLaContrayente().isEmpty() ? " " + vrcm.getSegundoNombreDeLaContrayente() : "")
                                + " " + vrcm.getPrimerApellidoDeLaContrayente()
                                + (vrcm.getSegundoApellidoDeLaContrayente() != null && !vrcm.getSegundoApellidoDeLaContrayente().isEmpty() ? " " + vrcm.getSegundoApellidoDeLaContrayente() : ""));

                        oficina = oficinaDAO.obtenerOficinaporId(vrcm.getCodOficina());

                        if (oficina != null && oficina.getCodOficina() != null) {
                            rcmDTO.setDescripcionOficina(oficina.getDescripcion());
                        }

                        codDepto = vrcm.getDepartamentoCelebracion();
                        nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vrcm.getPaisCelebracion(), codDepto != null ? codDepto : 0, vrcm.getMpioCelebracion());

                        if (nacimiento == null) {
                            nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vrcm.getPaisCelebracion(), codDepto != null ? codDepto : 0, vrcm.getMpioCelebracion());
                        }

                        if (nacimiento == null) {
                            Pais p = lugarNacimientoDao.consultarPais(vrcm.getPaisCelebracion());
                            Depto d = lugarNacimientoDao.consultarDepto(codDepto);
                            Mpio m = lugarNacimientoDao.consultarMpio(vrcm.getMpioCelebracion());

                            if (m == null) {
                                JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                                daoMpio.find("Mpio.findByPaisMpioDepto",
                                        new String[]{"pais", "depto", "mpio"},
                                        vrcm.getPaisCelebracion(), codDepto, vrcm.getMpioCelebracion());
                            }

                            if (p != null || d != null || m != null) {
                                nacimiento = new ViewLugarNacimiento();
                                nacimiento.setCodPais(p != null ? p.getCodPais() : null);
                                nacimiento.setDescPais(p != null ? p.getDescripcion() : null);
                                nacimiento.setCodDepto(d != null ? d.getCodDepto() : null);
                                nacimiento.setDescDepto(d != null ? d.getDescripcion() : null);
                                nacimiento.setCodMpio(m != null ? m.getCodMpio() : null);
                                nacimiento.setDescMpio(m != null ? m.getDescripcion() : null);
                            }
                        }

                        rcmDTO.setDescPais(nacimiento != null && nacimiento.getDescPais() != null ? nacimiento.getDescPais() : "");
                        rcmDTO.setDescDepto(nacimiento != null && nacimiento.getCodDepto() != null && nacimiento.getCodDepto() > 0 ? nacimiento.getDescDepto() : "");
                        rcmDTO.setDescMpio(nacimiento != null && nacimiento.getDescMpio() != null ? nacimiento.getDescMpio() : "");

                        rcmDTO.setLugarDeCelebracion(rcmDTO.getDescPais() + " " + rcmDTO.getDescDepto() + " " + rcmDTO.getDescMpio());

                        rcmDTO.setTipoDeclarante(vrcm.getTipoDeclarante());
                        rcmDTO.setCodDeclaranteJuridico(vrcm.getTipoDeclaranteJuridico());
                        rcmDTO.setClaseDocDeclarante(vrcm.getClaseDocDenunciante());
                        rcmDTO.setNumDocIdentidadDeclarante(vrcm.getNumDocDenunciante());
                        rcmDTO.setPrimerApellidoDeclarante(vrcm.getPrimerApellidoDenunciante());
                        rcmDTO.setSegundoApellidoDeclarante(vrcm.getSegundoApellidoDenunciante());
                        rcmDTO.setPrimerNombreDeclarante(vrcm.getPrimerNombreDenunciante());
                        rcmDTO.setSegundoNombreDeclarante(vrcm.getSegundoNombreDenunciante());

                        rcmDTO.setFechaOtorgamiento(vrcm.getFechaOtorgamientoEscritura());
                        rcmDTO.setFuncionarioQueAutoriza(vrcm.getFuncionarioQueAutoriza());

                        rcmDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.sirc"));

                        listRcmDTO.add(rcmDTO);
                    } catch (Exception e) {
                        LOG.log(Level.SEVERE, "Carga de datos en el ciclo buscarPorNAFSRCMDelContrayente listVrcm", e);
                    }
                }
            }
        } else {
            return new ArrayList<RcmDTO>();
        }

        return listRcmDTO;
    }

    /**
     * Metodo que obtiene El NAFS de la Contrayente Para un RCM Esta consulta se
     * realiza en la tabla "Rcm" Y en la vista "Vrcm" Las consulta Estan creadas
     * en los Daos "RcmDao y VrcnDao"
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se añaden los datos del contrayente para que se muestren en el formulario.</li>
     * </ul>
     * <p>José Polo - 2018-03-15.</p>
     * 
     * 
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaN
     * @param codOficina
     * @return
     */
    @Override
    public List<RcmDTO> buscarPorNAFSRCMDeLaContrayente(String apellido1, String apellido2, String nombre1, String nombre2, Date fechaN,
            String codOficina) {
        Short codDepto = 0;
        IRcmDao rcmDAO = new RcmDao();

        List<Rcm> listRcm;
        List<SircRCM> listVrcm;
        List<RcmDTO> listRcmDTO = new ArrayList<RcmDTO>();

        listRcm = rcmDAO.buscarPorNAFSDeLaContrayente(apellido1.toUpperCase(), apellido2.toUpperCase(), nombre1.toUpperCase(), nombre2.toUpperCase(), fechaN, codOficina);
        listVrcm = vrcmDao.buscarPorNAFSDeLaContrayente(apellido1.toUpperCase(), apellido2.toUpperCase(), nombre1.toUpperCase(), nombre2.toUpperCase(), fechaN, codOficina);

        if ((listRcm != null && listRcm.size() > 0) || (listVrcm != null && listVrcm.size() > 0)) {
            if (listRcm != null && listRcm.size() > 0) {
                for (Rcm rcm : listRcm) {
                    try {
                        RcmDTO rcmDTO = new RcmDTO();
                        rcmDTO.setNumDocContrayente(rcm.getNumDocContrayente());
                        rcmDTO.setNumDocDeLaContrayente(rcm.getNumDocDeLaContrayente());
                        rcmDTO.setTomo(rcm.getTomo());
                        rcmDTO.setNotas(rcm.getNotas());
                        rcmDTO.setFolio(rcm.getFolio());
                        rcmDTO.setPrimerApellidoDeLaContrayente(rcm.getPrimerApellidoDeLaContrayente());
                        rcmDTO.setSegundoApellidoDeLaContrayente(rcm.getSegundoApellidoDeLaContrayente() != null ? rcm.getSegundoApellidoDeLaContrayente() : "");
                        rcmDTO.setPrimerNombreDeLaContrayente(rcm.getPrimerNombreDeLaContrayente());
                        rcmDTO.setSegundoNombreDeLaContrayente(rcm.getSegundoNombreDeLaContrayente() != null ? rcm.getSegundoNombreDeLaContrayente() : "");
                        rcmDTO.setDescripcionOficina(rcm.getCodOficinaRCM() != null ? rcm.getCodOficinaRCM().getDescripcion() : "");
                        rcmDTO.setFechaInscripcion(rcm.getFechaInscripcion());
                        rcmDTO.setFechaCelebracionMatrimonio(rcm.getFechaCelebracionMatrimonio());
                        rcmDTO.setEstado(rcm.getEstadoProceso() != null ? rcm.getEstadoProceso().getDescripcion() : "");
                        rcmDTO.setTipoEventoRCX(rcm.getTipoEventoRCx() != null ? rcm.getTipoEventoRCx().getDescripcion() : "");

                        rcmDTO.setIdRCM(rcm.getIdRCM());

                        rcmDTO.setNombresYApellidosContrayente(rcm.getPrimerNombreContrayente()
                                    + (rcm.getSegundoNombreContrayente() != null && !rcm.getSegundoNombreContrayente().isEmpty() ? " " + rcm.getSegundoNombreContrayente() : "")
                                    + " " + rcm.getPrimerApellidoContrayente()
                                    + (rcm.getSegundoApellidoContrayente() != null && !rcm.getSegundoApellidoContrayente().isEmpty() ? " " + rcm.getSegundoApellidoContrayente() : ""));
                            
                        rcmDTO.setNombresYApellidosDeLaContrayente(rcm.getPrimerNombreDeLaContrayente()
                                + (rcm.getSegundoNombreDeLaContrayente() != null && !rcm.getSegundoNombreDeLaContrayente().isEmpty() ? " " + rcm.getSegundoNombreDeLaContrayente() : "")
                                + " " + rcm.getPrimerApellidoDeLaContrayente()
                                + (rcm.getSegundoApellidoDeLaContrayente() != null && !rcm.getSegundoApellidoDeLaContrayente().isEmpty() ? " " + rcm.getSegundoApellidoDeLaContrayente() : ""));
                        
                        rcmDTO.setDescPais(rcm.getPaisCelebracion() != null ? rcm.getPaisCelebracion().getDescripcion() : "");
                        rcmDTO.setDescDepto(rcm.getDeptoCelebracion() != null && rcm.getDeptoCelebracion().getCodDepto() > 0 ? rcm.getDeptoCelebracion().getDescripcion() : "");
                        rcmDTO.setDescMpio(rcm.getMpioCelebracion() != null ? rcm.getMpioCelebracion().getDescripcion() : "");

                        rcmDTO.setLugarDeCelebracion(rcmDTO.getDescPais() + " " + rcmDTO.getDescDepto() + " " + rcmDTO.getDescMpio());

                        rcmDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.srcw"));

                        listRcmDTO.add(rcmDTO);
                    } catch (Exception e) {
                        LOG.log(Level.SEVERE, "Carga de datos en el ciclo buscarPorNAFSRCMDeLaContrayente listRcm", e);
                    }
                }
            }

            if (listVrcm != null && listVrcm.size() > 0) {
                int idRcmTemporal = 0;
                for (SircRCM vrcm : listVrcm) {
                    try {
                        RcmDTO rcmDTO = new RcmDTO();
                        IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                        ViewLugarNacimiento nacimiento;
                        Oficina oficina;

                        rcmDTO.setIdRCM(idRcmTemporal--);
                        rcmDTO.setSerial(vrcm.getSerial());
                        rcmDTO.setFechaInscripcion(vrcm.getFechaInscripcion());
                        rcmDTO.setCodOficina(vrcm.getCodOficina());

                        rcmDTO.setClaseDocDeLaContrayente(vrcm.getClaseDocDeLaContrayente());
                        rcmDTO.setNumDocDeLaContrayente(vrcm.getNumDocDeLaContrayente());
                        rcmDTO.setPrimerApellidoDeLaContrayente(vrcm.getPrimerApellidoDeLaContrayente());
                        rcmDTO.setSegundoApellidoDeLaContrayente(vrcm.getSegundoApellidoDeLaContrayente() != null ? vrcm.getSegundoApellidoDeLaContrayente() : "");
                        rcmDTO.setPrimerNombreDeLaContrayente(vrcm.getPrimerNombreDeLaContrayente());
                        rcmDTO.setSegundoNombreDeLaContrayente(vrcm.getSegundoNombreDeLaContrayente() != null ? vrcm.getSegundoNombreDeLaContrayente() : "");

                        rcmDTO.setClaseDocContrayente(vrcm.getClaseDocContrayente());
                        rcmDTO.setNumDocContrayente(vrcm.getNumDocContrayente());
                        rcmDTO.setPrimerApellidoContrayente(vrcm.getPrimerApellidoContrayente());
                        rcmDTO.setSegundoApellidoContrayente(vrcm.getSegundoApellidoContrayente() != null ? vrcm.getSegundoApellidoContrayente() : "");
                        rcmDTO.setPrimerNombreContrayente(vrcm.getPrimerNombreContrayente());
                        rcmDTO.setSegundoNombreContrayente(vrcm.getSegundoNombreContrayente() != null ? vrcm.getSegundoNombreContrayente() : "");

                        rcmDTO.setFechaCelebracionMatrimonio(vrcm.getFechaCelebracionMatrimonio());
                        rcmDTO.setClaseMatrimonio(vrcm.getClaseMatrimonio());
                        rcmDTO.setTipoDocAntecedente(vrcm.getTipoDocAntecedente());
                        rcmDTO.setNumDocAntecendente(vrcm.getNumDocAntecedente());
                        rcmDTO.setEntidadCapitulaciones(vrcm.getEntidadCapitulaciones());
                        rcmDTO.setEntidadCapitulacionesDescripcion(vrcm.getEntidadCapitulacionesDescripcion());
                        rcmDTO.setNumNotaria(vrcm.getNumNotaria());
                        rcmDTO.setNumEscritura(vrcm.getNumEscritura());

                        rcmDTO.setEstado(vrcm.getEstado());

                        rcmDTO.setNombresYApellidosContrayente(vrcm.getPrimerNombreContrayente()
                                    + (vrcm.getSegundoNombreContrayente() != null && !vrcm.getSegundoNombreContrayente().isEmpty() ? " " + vrcm.getSegundoNombreContrayente() : "")
                                    + " " + vrcm.getPrimerApellidoContrayente()
                                    + (vrcm.getSegundoApellidoContrayente() != null && !vrcm.getSegundoApellidoContrayente().isEmpty() ? " " + vrcm.getSegundoApellidoContrayente() : ""));
                            
                        rcmDTO.setNombresYApellidosDeLaContrayente(vrcm.getPrimerNombreDeLaContrayente()
                                + (vrcm.getSegundoNombreDeLaContrayente() != null && !vrcm.getSegundoNombreDeLaContrayente().isEmpty() ? " " + vrcm.getSegundoNombreDeLaContrayente() : "")
                                + " " + vrcm.getPrimerApellidoDeLaContrayente()
                                + (vrcm.getSegundoApellidoDeLaContrayente() != null && !vrcm.getSegundoApellidoDeLaContrayente().isEmpty() ? " " + vrcm.getSegundoApellidoDeLaContrayente() : ""));

                        oficina = oficinaDAO.obtenerOficinaporId(vrcm.getCodOficina());

                        if (oficina != null && oficina.getCodOficina() != null) {
                            rcmDTO.setDescripcionOficina(oficina.getDescripcion());
                        }

                        codDepto = vrcm.getDepartamentoCelebracion();
                        nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vrcm.getPaisCelebracion(), codDepto != null ? codDepto : 0, vrcm.getMpioCelebracion());

                        if (nacimiento == null) {
                            nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vrcm.getPaisCelebracion(), codDepto != null ? codDepto : 0, vrcm.getMpioCelebracion());
                        }

                        if (nacimiento == null) {
                            Pais p = lugarNacimientoDao.consultarPais(vrcm.getPaisCelebracion());
                            Depto d = lugarNacimientoDao.consultarDepto(codDepto);
                            Mpio m = lugarNacimientoDao.consultarMpio(vrcm.getMpioCelebracion());

                            if (m == null) {
                                JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                                daoMpio.find("Mpio.findByPaisMpioDepto",
                                        new String[]{"pais", "depto", "mpio"},
                                        vrcm.getPaisCelebracion(), codDepto, vrcm.getMpioCelebracion());
                            }

                            if (p != null || d != null || m != null) {
                                nacimiento = new ViewLugarNacimiento();
                                nacimiento.setCodPais(p != null ? p.getCodPais() : null);
                                nacimiento.setDescPais(p != null ? p.getDescripcion() : null);
                                nacimiento.setCodDepto(d != null ? d.getCodDepto() : null);
                                nacimiento.setDescDepto(d != null ? d.getDescripcion() : null);
                                nacimiento.setCodMpio(m != null ? m.getCodMpio() : null);
                                nacimiento.setDescMpio(m != null ? m.getDescripcion() : null);
                            }
                        }

                        rcmDTO.setDescPais(nacimiento != null && nacimiento.getDescPais() != null ? nacimiento.getDescPais() : "");
                        rcmDTO.setDescDepto(nacimiento != null && nacimiento.getCodDepto() != null && nacimiento.getCodDepto() > 0 ? nacimiento.getDescDepto() : "");
                        rcmDTO.setDescMpio(nacimiento != null && nacimiento.getDescMpio() != null ? nacimiento.getDescMpio() : "");

                        rcmDTO.setLugarDeCelebracion(rcmDTO.getDescPais() + " " + rcmDTO.getDescDepto() + " " + rcmDTO.getDescMpio());

                        rcmDTO.setTipoDeclarante(vrcm.getTipoDeclarante());
                        rcmDTO.setCodDeclaranteJuridico(vrcm.getTipoDeclaranteJuridico());
                        rcmDTO.setClaseDocDeclarante(vrcm.getClaseDocDenunciante());
                        rcmDTO.setNumDocIdentidadDeclarante(vrcm.getNumDocDenunciante());
                        rcmDTO.setPrimerApellidoDeclarante(vrcm.getPrimerApellidoDenunciante());
                        rcmDTO.setSegundoApellidoDeclarante(vrcm.getSegundoApellidoDenunciante());
                        rcmDTO.setPrimerNombreDeclarante(vrcm.getPrimerNombreDenunciante());
                        rcmDTO.setSegundoNombreDeclarante(vrcm.getSegundoNombreDenunciante());

                        rcmDTO.setFechaOtorgamiento(vrcm.getFechaOtorgamientoEscritura());
                        rcmDTO.setFuncionarioQueAutoriza(vrcm.getFuncionarioQueAutoriza());

                        rcmDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.sirc"));

                        listRcmDTO.add(rcmDTO);
                    } catch (Exception e) {
                        LOG.log(Level.SEVERE, "Carga de datos en el ciclo buscarPorNAFSRCMDeLaContrayente listVrcm", e);
                    }
                }
            }
        } else {
            listRcmDTO = null;
        }

        return listRcmDTO;
    }

    /**
     * Metodo que obtiene El NAFS del Inscrito Para un RCN Esta consulta se
     * realiza en la tabla "Rcn" Y en las vistas "Vrcn, Vniprcn" Las consulta
     * Estan creadas en los Daos "RcnDao, VniprcnDao VrcnDao"
     *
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
    public List<RcnDTO> buscarPorNAFSRCN(String apellido1, String apellido2, String nombre1, String nombre2, Date fechaN,
            String codSexo, String codOficina) {
        Short codDepto = 0;
        String estadoRCN = null;
        IRcnDao rcnDAO = new RcnDao();

        List<Rcn> listRcn;
        List<SircRCNNuip> listVrcn;
        List<SircRCNNip> listVniprcn;

        listRcn = rcnDAO.buscarPorNAFS(apellido1.toUpperCase(), apellido2.toUpperCase(), nombre1.toUpperCase(), nombre2.toUpperCase(), fechaN, codSexo, codOficina, estadoRCN);
        listVrcn = vrcnDao.buscarPorNAFSConsultaSeriales(apellido1.toUpperCase(), apellido2.toUpperCase(), nombre1.toUpperCase(), nombre2.toUpperCase(), fechaN, codSexo, codOficina);
        listVniprcn = vniprcnDao.buscarPorNAFSConsultaSeriales(apellido1.toUpperCase(), apellido2.toUpperCase(), nombre1.toUpperCase(), nombre2.toUpperCase(), fechaN, codSexo, codOficina);

        List<RcnDTO> listRcnDTO = new ArrayList<>();

        if ((listRcn != null && listRcn.size() > 0) || (listVrcn != null && listVrcn.size() > 0) || (listVniprcn != null && listVniprcn.size() > 0)) {
            if (listRcn != null && listRcn.size() > 0) {
                for (Rcn rcn : listRcn) {
                    try {
                        RcnDTO rcnDTO = new RcnDTO();
                        rcnDTO.setSerial(rcn.getSerial());
                        rcnDTO.setNotas(rcn.getNotas());
                        rcnDTO.setFechaInscripcion(rcn.getFechaInscripcion());
                        rcnDTO.setTomo(rcn.getTomo());
                        rcnDTO.setFolio(rcn.getFolio());
                        rcnDTO.setNumeroDocIdentidadInscrito(rcn.getNumeroDocIdentidadInscrito());
                        rcnDTO.setFechaNacimientoInscrito(rcn.getFechaNacimientoInscrito());
                        rcnDTO.setSexo(rcn.getSexo() != null && rcn.getSexo().getDescripcion() != null ? rcn.getSexo().getDescripcion() : "");
                        rcnDTO.setTipoEventoRCX(rcn.getTipoEventoRCx() != null ? rcn.getTipoEventoRCx().getDescripcion() : "");

                        rcnDTO.setIdRCN(rcn.getIdRCN());

                        rcnDTO.setNombresYApellidos(rcn.getPrimerNombreInscrito()
                                + (rcn.getSegundoNombreInscrito() != null && !rcn.getSegundoNombreInscrito().isEmpty() ? "  " + rcn.getSegundoNombreInscrito() : "")
                                + "  " + rcn.getPrimerApellidoInscrito()
                                + (rcn.getSegundoApellidoInscrito() != null && !rcn.getSegundoApellidoInscrito().isEmpty() ? "  " + rcn.getSegundoApellidoInscrito() : ""));

                        rcnDTO.setDescPais(rcn.getPaisNacimientoInscrito().getCodPais() != null ? rcn.getPaisNacimientoInscrito().getDescripcion() : "");
                        rcnDTO.setDescDepto(rcn.getDeptoNacimientoInscrito() != null && rcn.getDeptoNacimientoInscrito().getCodDepto() > 0 ? rcn.getDeptoNacimientoInscrito().getDescripcion() : "");
                        rcnDTO.setDescMpio(rcn.getMpioNacimientoInscrito().getCodMpio() != null ? rcn.getMpioNacimientoInscrito().getDescripcion() : "");

                        rcnDTO.setLugarDeNacimiento(rcnDTO.getDescPais() + " " + rcnDTO.getDescDepto() + " " + rcnDTO.getDescMpio());

                        rcnDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.srcw"));

                        listRcnDTO.add(rcnDTO);
                    } catch (Exception e) {
                        LOG.log(Level.SEVERE, "Carga de datos en el ciclo buscarPorNAFSRCN listRcn", e);
                    }
                }
            }

            if (listVrcn != null && listVrcn.size() > 0) {
                int idRcnTemporal = 0;

                JpaGenericController<Sexo> daoSexo = new JpaGenericController<>(Sexo.class);
                Sexo s;

                for (SircRCNNuip vrcn : listVrcn) {
                    try {
                        ViewLugarNacimiento nacimiento;
                        IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                        RcnDTO rcnDTO = new RcnDTO();

                        rcnDTO.setIdRCN(idRcnTemporal--);
                        rcnDTO.setSerial(vrcn.getSerial());
                        rcnDTO.setFechaInscripcion(vrcn.getFechaInscripcion());
                        rcnDTO.setCodOficina(vrcn.getCodOficina());

                        rcnDTO.setClaseDoc(vrcn.getClaseDoc());
                        rcnDTO.setNumeroDocIdentidadInscrito(vrcn.getNumDoc());
                        rcnDTO.setPrimerApellidoInscrito(vrcn.getApellido1());
                        rcnDTO.setSegundoApellidoInscrito(vrcn.getApellido2() != null ? vrcn.getApellido2() : "");
                        rcnDTO.setPrimerNombreInscrito(vrcn.getNombre1());
                        rcnDTO.setSegundoNombreInscrito(vrcn.getNombre2() != null ? vrcn.getNombre2() : "");

                        rcnDTO.setFechaNacimientoInscrito(vrcn.getFechaNacimiento());

                        s = vrcn.getSexo() != null ? daoSexo.find(vrcn.getSexo()) : null;

                        rcnDTO.setSexo(s != null ? s.getDescripcion() : "");
                        rcnDTO.setGrupoSanguineo(vrcn.getGrupoSang());
                        rcnDTO.setFactorRh(vrcn.getGrupoSang());

                        rcnDTO.setEstado(vrcn.getEstado());

                        rcnDTO.setNombresYApellidos(vrcn.getNombre1()
                                + (vrcn.getNombre2() != null && !vrcn.getNombre2().isEmpty() ? "  " + vrcn.getNombre2() : "")
                                + "  " + vrcn.getApellido1()
                                + (vrcn.getApellido2() != null && !vrcn.getApellido2().isEmpty() ? "  " + vrcn.getApellido2() : ""));

                        rcnDTO.setCodPais(vrcn.getPaisNacimiento());
                        rcnDTO.setCodDpto(vrcn.getDeptoNacimiento() != null ? vrcn.getDeptoNacimiento() : 0);
                        rcnDTO.setCodMpio(vrcn.getMpioNacimiento());
                        rcnDTO.setCodCorreg(vrcn.getCorregNacimiento());

                        codDepto = vrcn.getDeptoNacimiento();
                        nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vrcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vrcn.getMpioNacimiento());

                        if (nacimiento == null) {
                            nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vrcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vrcn.getMpioNacimiento());
                        }

                        if (nacimiento == null) {
                            Pais p = lugarNacimientoDao.consultarPais(vrcn.getPaisNacimiento());
                            Depto d = lugarNacimientoDao.consultarDepto(codDepto != null ? codDepto : 0);
                            Mpio m = lugarNacimientoDao.consultarMpio(vrcn.getMpioNacimiento());

                            if (m == null) {
                                JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                                daoMpio.find("Mpio.findByPaisMpioDepto",
                                        new String[]{"pais", "depto", "mpio"},
                                        vrcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vrcn.getMpioNacimiento());
                            }

                            if (p != null || d != null || m != null) {
                                nacimiento = new ViewLugarNacimiento();
                                nacimiento.setCodPais(p != null ? p.getCodPais() : null);
                                nacimiento.setDescPais(p != null ? p.getDescripcion() : null);
                                nacimiento.setCodDepto(d != null ? d.getCodDepto() : null);
                                nacimiento.setDescDepto(d != null ? d.getDescripcion() : null);
                                nacimiento.setCodMpio(m != null ? m.getCodMpio() : null);
                                nacimiento.setDescMpio(m != null ? m.getDescripcion() : null);
                            }
                        }

                        rcnDTO.setDescPais(nacimiento != null && nacimiento.getDescPais() != null ? nacimiento.getDescPais() : "");
                        rcnDTO.setDescDepto(nacimiento != null && nacimiento.getCodDepto() != null && nacimiento.getCodDepto() > 0 ? nacimiento.getDescDepto() : "");
                        rcnDTO.setDescMpio(nacimiento != null && nacimiento.getDescMpio() != null ? nacimiento.getDescMpio() : "");

                        rcnDTO.setLugarDeNacimiento(rcnDTO.getDescPais() + " " + rcnDTO.getDescDepto() + " " + rcnDTO.getDescMpio());

                        rcnDTO.setClaseDocMadre(vrcn.getClaseDocMadre());
                        rcnDTO.setNumDocIdentidadMadre(vrcn.getNumDocMadre());
                        rcnDTO.setPrimerApellidoMadre(vrcn.getPrimerApellidoMadre());
                        rcnDTO.setSegundoApellidoMadre(vrcn.getSegundoApellidoMadre());
                        rcnDTO.setPrimerNombreMadre(vrcn.getPrimerNombreMadre());
                        rcnDTO.setSegundoNombreMadre(vrcn.getSegundoNombreMadre());
                        rcnDTO.setPrimeraNacionalidadMadre(vrcn.getPrimeraNacionalidadMadre());
                        rcnDTO.setSegundaNacionalidadMadre(vrcn.getSegundaNacionalidadMadre());

                        rcnDTO.setClaseDocPadre(vrcn.getClaseDocPadre());
                        rcnDTO.setNumeroDocIdentidadPadre(vrcn.getNumDocPadre());
                        rcnDTO.setPrimerApellidoPadre(vrcn.getPrimerApellidoPadre());
                        rcnDTO.setSegundoApellidoPadre(vrcn.getSegundoApellidoPadre());
                        rcnDTO.setPrimerNombrePadre(vrcn.getPrimerNombrePadre());
                        rcnDTO.setSegundoNombrePadre(vrcn.getSegundoNombrePadre());
                        rcnDTO.setPrimeraNacionalidadPadre(vrcn.getPrimeraNacionalidadPadre());
                        rcnDTO.setSegundaNacionalidadPadre(vrcn.getSegundaNacionalidadPadre());

                        rcnDTO.setTipoDeclarante(vrcn.getTipoDeclarante());
                        rcnDTO.setCodDeclaranteJuridico(vrcn.getTipoDeclaranteJuridico());
                        rcnDTO.setClaseDocDenunciante(vrcn.getClaseDocDeclarante());
                        rcnDTO.setNumDocIdentidadDeclarante(vrcn.getNumDocDeclarante());
                        rcnDTO.setPrimerApellidoDeclarante(vrcn.getPrimerApellidoDeclarante());
                        rcnDTO.setSegundoApellidoDeclarante(vrcn.getSegundoApellidoDeclarante());
                        rcnDTO.setPrimerNombreDeclarante(vrcn.getPrimerNombreDeclarante());
                        rcnDTO.setSegundoNombreDeclarante(vrcn.getSegundoNombreDeclarante());

                        rcnDTO.setClaseDocTestigo1(vrcn.getClaseDocTestigo1());
                        rcnDTO.setNumDocIdentidadTestigo1(vrcn.getNumDocTestigo1());
                        rcnDTO.setPrimerApellidoTestigo1(vrcn.getPrimerApellidoTestigo1());
                        rcnDTO.setSegundoApellidoTestigo1(vrcn.getSegundoApellidoTestigo1());
                        rcnDTO.setPrimerNombreTestigo1(vrcn.getPrimerNombreTestigo1());
                        rcnDTO.setSegundoNombreTestigo1(vrcn.getSegundoNombreTestigo1());

                        rcnDTO.setClaseDocTestigo2(vrcn.getClaseDocTestigo2());
                        rcnDTO.setNumDocIdentidadTestigo2(vrcn.getNumDocTestigo2());
                        rcnDTO.setPrimerApellidoTestigo2(vrcn.getPrimerApellidoTestigo2());
                        rcnDTO.setSegundoApellidoTestigo2(vrcn.getSegundoApellidoTestigo2());
                        rcnDTO.setPrimerNombreTestigo2(vrcn.getPrimerNombreTestigo2());
                        rcnDTO.setSegundoNombreTestigo2(vrcn.getSegundoNombreTestigo2());

                        rcnDTO.setTipoDocAntecedente(vrcn.getTipoDocAntecedente());
                        rcnDTO.setNumCertificadoNacidoVivo(vrcn.getNumCertificadoNacidoVivo());
                        rcnDTO.setNombreFuncionarioAutoriza(vrcn.getNombreFuncionarioAutoriza());

                        rcnDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.sirc"));

                        listRcnDTO.add(rcnDTO);
                    } catch (Exception e) {
                        LOG.log(Level.SEVERE, "Carga de datos en el ciclo buscarPorNAFSRCN listVrcn", e);
                    }
                }
            }

            if (listVniprcn != null && listVniprcn.size() > 0) {
                int idRcnTemporal = 0;
                JpaGenericController<Sexo> daoSexo = new JpaGenericController<>(Sexo.class);
                Sexo s;

                for (SircRCNNip vniprcn : listVniprcn) {
                    try {
                        IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                        RcnDTO rcnDTO = new RcnDTO();
                        ViewLugarNacimiento nacimiento;

                        rcnDTO.setIdRCN(idRcnTemporal--);
                        rcnDTO.setSerial(vniprcn.getSerial());
                        rcnDTO.setFechaInscripcion(vniprcn.getFechaInscripcion());
                        rcnDTO.setCodOficina(vniprcn.getCodOficina());

                        rcnDTO.setClaseDoc(vniprcn.getClaseDoc());
                        rcnDTO.setNumeroDocIdentidadInscrito(vniprcn.getNip());
                        rcnDTO.setPrimerApellidoInscrito(vniprcn.getApellido1());
                        rcnDTO.setSegundoApellidoInscrito(vniprcn.getApellido2() != null ? vniprcn.getApellido2() : "");
                        rcnDTO.setPrimerNombreInscrito(vniprcn.getNombre1());
                        rcnDTO.setSegundoNombreInscrito(vniprcn.getNombre2() != null ? vniprcn.getNombre2() : "");

                        rcnDTO.setFechaNacimientoInscrito(vniprcn.getFechaNacimiento());

                        s = vniprcn.getSexo() != null ? daoSexo.find(vniprcn.getSexo()) : null;

                        rcnDTO.setSexo(s != null ? s.getDescripcion() : "");
                        rcnDTO.setGrupoSanguineo(vniprcn.getGrupoSang());
                        rcnDTO.setFactorRh(vniprcn.getGrupoSang());

                        rcnDTO.setEstado(vniprcn.getEstado());

                        rcnDTO.setNombresYApellidos(vniprcn.getNombre1()
                                + (vniprcn.getNombre2() != null && !vniprcn.getNombre2().isEmpty() ? "  " + vniprcn.getNombre2() : "")
                                + "  " + vniprcn.getApellido1()
                                + (vniprcn.getApellido2() != null && !vniprcn.getApellido2().isEmpty() ? "  " + vniprcn.getApellido2() : ""));

                        rcnDTO.setCodPais(vniprcn.getPaisNacimiento());
                        rcnDTO.setCodDpto(vniprcn.getDeptoNacimiento() != null ? vniprcn.getDeptoNacimiento() : 0);
                        rcnDTO.setCodMpio(vniprcn.getMpioNacimiento());
                        rcnDTO.setCodCorreg(vniprcn.getCorregNacimiento());

                        codDepto = vniprcn.getDeptoNacimiento();
                        nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vniprcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vniprcn.getMpioNacimiento());

                        if (nacimiento == null) {
                            nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vniprcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vniprcn.getMpioNacimiento());
                        }

                        if (nacimiento == null) {
                            Pais p = lugarNacimientoDao.consultarPais(vniprcn.getPaisNacimiento());
                            Depto d = lugarNacimientoDao.consultarDepto(codDepto != null ? codDepto : 0);
                            Mpio m = lugarNacimientoDao.consultarMpio(vniprcn.getMpioNacimiento());

                            if (m == null) {
                                JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                                daoMpio.find("Mpio.findByPaisMpioDepto",
                                        new String[]{"pais", "depto", "mpio"},
                                        vniprcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vniprcn.getMpioNacimiento());
                            }

                            if (p != null || d != null || m != null) {
                                nacimiento = new ViewLugarNacimiento();
                                nacimiento.setCodPais(p != null ? p.getCodPais() : null);
                                nacimiento.setDescPais(p != null ? p.getDescripcion() : null);
                                nacimiento.setCodDepto(d != null ? d.getCodDepto() : null);
                                nacimiento.setDescDepto(d != null ? d.getDescripcion() : null);
                                nacimiento.setCodMpio(m != null ? m.getCodMpio() : null);
                                nacimiento.setDescMpio(m != null ? m.getDescripcion() : null);
                            }
                        }

                        rcnDTO.setDescPais(nacimiento != null && nacimiento.getDescPais() != null ? nacimiento.getDescPais() : "");
                        rcnDTO.setDescDepto(nacimiento != null && nacimiento.getCodDepto() != null && nacimiento.getCodDepto() > 0 ? nacimiento.getDescDepto() : "");
                        rcnDTO.setDescMpio(nacimiento != null && nacimiento.getDescMpio() != null ? nacimiento.getDescMpio() : "");

                        rcnDTO.setLugarDeNacimiento(rcnDTO.getDescPais() + " " + rcnDTO.getDescDepto() + " " + rcnDTO.getDescMpio());

                        rcnDTO.setClaseDocMadre(vniprcn.getClaseDocMadre());
                        rcnDTO.setNumDocIdentidadMadre(vniprcn.getNumDocMadre());
                        rcnDTO.setPrimerApellidoMadre(vniprcn.getPrimerApellidoMadre());
                        rcnDTO.setSegundoApellidoMadre(vniprcn.getSegundoApellidoMadre());
                        rcnDTO.setPrimerNombreMadre(vniprcn.getPrimerNombreMadre());
                        rcnDTO.setSegundoNombreMadre(vniprcn.getSegundoNombreMadre());
                        rcnDTO.setPrimeraNacionalidadMadre(vniprcn.getPrimeraNacionalidadMadre());
                        rcnDTO.setSegundaNacionalidadMadre(vniprcn.getSegundaNacionalidadMadre());

                        rcnDTO.setClaseDocPadre(vniprcn.getClaseDocPadre());
                        rcnDTO.setNumeroDocIdentidadPadre(vniprcn.getNumDocPadre());
                        rcnDTO.setPrimerApellidoPadre(vniprcn.getPrimerApellidoPadre());
                        rcnDTO.setSegundoApellidoPadre(vniprcn.getSegundoApellidoPadre());
                        rcnDTO.setPrimerNombrePadre(vniprcn.getPrimerNombrePadre());
                        rcnDTO.setSegundoNombrePadre(vniprcn.getSegundoNombrePadre());
                        rcnDTO.setPrimeraNacionalidadPadre(vniprcn.getPrimeraNacionalidadPadre());
                        rcnDTO.setSegundaNacionalidadPadre(vniprcn.getSegundaNacionalidadPadre());

                        rcnDTO.setTipoDeclarante(vniprcn.getTipoDeclarante());
                        rcnDTO.setCodDeclaranteJuridico(vniprcn.getTipoDeclaranteJuridico());
                        rcnDTO.setClaseDocDenunciante(vniprcn.getClaseDocDeclarante());
                        rcnDTO.setNumDocIdentidadDeclarante(vniprcn.getNumDocDeclarante());
                        rcnDTO.setPrimerApellidoDeclarante(vniprcn.getPrimerApellidoDeclarante());
                        rcnDTO.setSegundoApellidoDeclarante(vniprcn.getSegundoApellidoDeclarante());
                        rcnDTO.setPrimerNombreDeclarante(vniprcn.getPrimerNombreDeclarante());
                        rcnDTO.setSegundoNombreDeclarante(vniprcn.getSegundoNombreDeclarante());

                        rcnDTO.setClaseDocTestigo1(vniprcn.getClaseDocTestigo1());
                        rcnDTO.setNumDocIdentidadTestigo1(vniprcn.getNumDocTestigo1());
                        rcnDTO.setPrimerApellidoTestigo1(vniprcn.getPrimerApellidoTestigo1());
                        rcnDTO.setSegundoApellidoTestigo1(vniprcn.getSegundoApellidoTestigo1());
                        rcnDTO.setPrimerNombreTestigo1(vniprcn.getPrimerNombreTestigo1());
                        rcnDTO.setSegundoNombreTestigo1(vniprcn.getSegundoNombreTestigo1());

                        rcnDTO.setClaseDocTestigo2(vniprcn.getClaseDocTestigo2());
                        rcnDTO.setNumDocIdentidadTestigo2(vniprcn.getNumDocTestigo2());
                        rcnDTO.setPrimerApellidoTestigo2(vniprcn.getPrimerApellidoTestigo2());
                        rcnDTO.setSegundoApellidoTestigo2(vniprcn.getSegundoApellidoTestigo2());
                        rcnDTO.setPrimerNombreTestigo2(vniprcn.getPrimerNombreTestigo2());
                        rcnDTO.setSegundoNombreTestigo2(vniprcn.getSegundoNombreTestigo2());

                        rcnDTO.setTipoDocAntecedente(vniprcn.getTipoDocAntecedente());
                        rcnDTO.setNumCertificadoNacidoVivo(vniprcn.getNumCertificadoNacidoVivo());
                        rcnDTO.setNombreFuncionarioAutoriza(vniprcn.getNombreFuncionarioAutoriza());

                        rcnDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.sirc"));

                        listRcnDTO.add(rcnDTO);
                    } catch (Exception e) {
                        LOG.log(Level.SEVERE, "Carga de datos en el ciclo buscarPorNAFSRCN listVniprcn", e);
                    }
                }
            }
        } else {
            listRcnDTO = null;
        }

        return listRcnDTO;
    }

    /**
     * Metodo que valida si ya exite un Registro expedido por medio del Serial y
     * la fecha de Inscripcion, esta consulta la realiza en la tabla Rcn La
     * consulta esta creada el el Dao RcnDao
     *
     * @param serial
     * @param fechaInscripcion
     * @param codOficina
     * @return
     */
    @Override
    public List<RcnDTO> validarRegistroExpedidoPorEdcionSeriales(String serial, Date fechaInscripcion, String codOficina) {
        Short codDepto;
        IRcnDao rcnDao = new RcnDao();

        List<RcnDTO> listRcnDTO = new ArrayList<RcnDTO>();
        List<Rcn> listRcn;
        List<SircRCNNuip> listVrcn;
        List<SircRCNNip> listVniprcn;

        listRcn = rcnDao.validarRegistroExpedidoPorEdcionSeriales(serial, fechaInscripcion, codOficina);
        listVrcn = vrcnDao.validarRegistroExpedidoPorConsultaSeriales(getSerialSIRC(serial), fechaInscripcion, codOficina);
        listVniprcn = vniprcnDao.validarRegistroExpedidoPorConsultaSeriales(getSerialSIRC(serial), fechaInscripcion, codOficina);

        try {
            if ((listRcn != null && listRcn.size() > 0) || (listVrcn != null && listVrcn.size() > 0) || (listVniprcn != null && listVniprcn.size() > 0)) {
                if (listRcn != null && listRcn.size() > 0) {
                    for (Rcn rcn : listRcn) {
                        try {
                            RcnDTO rcnDTO = new RcnDTO();
                            rcnDTO.setIdRCN(rcn.getIdRCN());
                            rcnDTO.setNotas(rcn.getNotas());
                            rcnDTO.setTomo(rcn.getTomo());
                            rcnDTO.setFolio(rcn.getFolio());
                            rcnDTO.setSerial(rcn.getSerial());
                            rcnDTO.setFechaInscripcion(rcn.getFechaInscripcion());

                            rcnDTO.setNumeroDocIdentidadInscrito(rcn.getNumeroDocIdentidadInscrito());
                            rcnDTO.setFechaNacimientoInscrito(rcn.getFechaNacimientoInscrito());
                            rcnDTO.setDescripcionOficina(rcn.getCodOficina() != null ? rcn.getCodOficina().getDescripcion() : "");
                            rcnDTO.setSexo(rcn.getSexo() != null && rcn.getSexo().getDescripcion() != null ? rcn.getSexo().getDescripcion() : "");

                            rcnDTO.setNombresYApellidos(rcn.getPrimerNombreInscrito()
                                    + (rcn.getSegundoNombreInscrito() != null && !rcn.getSegundoNombreInscrito().isEmpty() ? "  " + rcn.getSegundoNombreInscrito() : "")
                                    + "  " + rcn.getPrimerApellidoInscrito()
                                    + (rcn.getSegundoApellidoInscrito() != null && !rcn.getSegundoApellidoInscrito().isEmpty() ? "  " + rcn.getSegundoApellidoInscrito() : ""));

                            rcnDTO.setDescPais(rcn.getPaisNacimientoInscrito().getCodPais() != null ? rcn.getPaisNacimientoInscrito().getDescripcion() : "");
                            rcnDTO.setDescDepto(rcn.getDeptoNacimientoInscrito() != null && rcn.getDeptoNacimientoInscrito().getCodDepto() > 0 ? rcn.getDeptoNacimientoInscrito().getDescripcion() : "");
                            rcnDTO.setDescMpio(rcn.getMpioNacimientoInscrito().getCodMpio() != null ? rcn.getMpioNacimientoInscrito().getDescripcion() : "");

                            rcnDTO.setLugarDeNacimiento(rcnDTO.getDescPais() + " " + rcnDTO.getDescDepto() + " " + rcnDTO.getDescMpio());

                            rcnDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.srcw"));
                            rcnDTO.setEstado(rcn.getEstadoProceso().getDescripcion());
                            listRcnDTO.add(rcnDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo validarRegistroExpedidoPorEdcionSeriales listRcn", e);
                        }
                    }
                }

                if (listVrcn != null && listVrcn.size() > 0) {
                    int idRcnTemporal = 0;
                    JpaGenericController<Sexo> daoSexo = new JpaGenericController<>(Sexo.class);
                    Sexo s;

                    for (SircRCNNuip vrcn : listVrcn) {
                        try {
                            IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                            ViewLugarNacimiento nacimiento;
                            Oficina oficina;
                            RcnDTO rcnDTO = new RcnDTO();

                            rcnDTO.setIdRCN(idRcnTemporal--);
                            rcnDTO.setSerial(vrcn.getSerial());
                            rcnDTO.setFechaInscripcion(vrcn.getFechaInscripcion());
                            rcnDTO.setCodOficina(vrcn.getCodOficina());

                            rcnDTO.setClaseDoc(vrcn.getClaseDoc());
                            rcnDTO.setNumeroDocIdentidadInscrito(vrcn.getNumDoc());
                            rcnDTO.setPrimerApellidoInscrito(vrcn.getApellido1());
                            rcnDTO.setSegundoApellidoInscrito(vrcn.getApellido2() != null ? vrcn.getApellido2() : "");
                            rcnDTO.setPrimerNombreInscrito(vrcn.getNombre1());
                            rcnDTO.setSegundoNombreInscrito(vrcn.getNombre2() != null ? vrcn.getNombre2() : "");

                            rcnDTO.setFechaNacimientoInscrito(vrcn.getFechaNacimiento());

                            s = vrcn.getSexo() != null ? daoSexo.find(vrcn.getSexo()) : null;

                            rcnDTO.setSexo(s != null ? s.getDescripcion() : "");
                            rcnDTO.setGrupoSanguineo(vrcn.getGrupoSang());
                            rcnDTO.setFactorRh(vrcn.getGrupoSang());

                            rcnDTO.setEstado(vrcn.getEstado());

                            rcnDTO.setNombresYApellidos(vrcn.getNombre1()
                                    + (vrcn.getNombre2() != null && !vrcn.getNombre2().isEmpty() ? "  " + vrcn.getNombre2() : "")
                                    + "  " + vrcn.getApellido1()
                                    + (vrcn.getApellido2() != null && !vrcn.getApellido2().isEmpty() ? "  " + vrcn.getApellido2() : ""));

                            oficina = oficinaDAO.obtenerOficinaporId(vrcn.getCodOficina());

                            if (oficina != null && oficina.getCodOficina() != null) {
                                rcnDTO.setDescripcionOficina(oficina.getDescripcion());
                            }

                            rcnDTO.setCodPais(vrcn.getPaisNacimiento());
                            rcnDTO.setCodDpto(vrcn.getDeptoNacimiento() != null ? vrcn.getDeptoNacimiento() : 0);
                            rcnDTO.setCodMpio(vrcn.getMpioNacimiento());
                            rcnDTO.setCodCorreg(vrcn.getCorregNacimiento());

                            codDepto = vrcn.getDeptoNacimiento();
                            nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vrcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vrcn.getMpioNacimiento());

                            if (nacimiento == null) {
                                nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vrcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vrcn.getMpioNacimiento());
                            }

                            if (nacimiento == null) {
                                Pais p = lugarNacimientoDao.consultarPais(vrcn.getPaisNacimiento());
                                Depto d = lugarNacimientoDao.consultarDepto(codDepto != null ? codDepto : 0);
                                Mpio m = lugarNacimientoDao.consultarMpio(vrcn.getMpioNacimiento());

                                if (m == null) {
                                    JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                                    daoMpio.find("Mpio.findByPaisMpioDepto",
                                            new String[]{"pais", "depto", "mpio"},
                                            vrcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vrcn.getMpioNacimiento());
                                }

                                if (p != null || d != null || m != null) {
                                    nacimiento = new ViewLugarNacimiento();
                                    nacimiento.setCodPais(p != null ? p.getCodPais() : null);
                                    nacimiento.setDescPais(p != null ? p.getDescripcion() : null);
                                    nacimiento.setCodDepto(d != null ? d.getCodDepto() : null);
                                    nacimiento.setDescDepto(d != null ? d.getDescripcion() : null);
                                    nacimiento.setCodMpio(m != null ? m.getCodMpio() : null);
                                    nacimiento.setDescMpio(m != null ? m.getDescripcion() : null);
                                }
                            }

                            rcnDTO.setDescPais(nacimiento != null && nacimiento.getDescPais() != null ? nacimiento.getDescPais() : "");
                            rcnDTO.setDescDepto(nacimiento != null && nacimiento.getCodDepto() != null && nacimiento.getCodDepto() > 0 ? nacimiento.getDescDepto() : "");
                            rcnDTO.setDescMpio(nacimiento != null && nacimiento.getDescMpio() != null ? nacimiento.getDescMpio() : "");

                            rcnDTO.setLugarDeNacimiento(rcnDTO.getDescPais() + " " + rcnDTO.getDescDepto() + " " + rcnDTO.getDescMpio());

                            rcnDTO.setClaseDocMadre(vrcn.getClaseDocMadre());
                            rcnDTO.setNumDocIdentidadMadre(vrcn.getNumDocMadre());
                            rcnDTO.setPrimerApellidoMadre(vrcn.getPrimerApellidoMadre());
                            rcnDTO.setSegundoApellidoMadre(vrcn.getSegundoApellidoMadre());
                            rcnDTO.setPrimerNombreMadre(vrcn.getPrimerNombreMadre());
                            rcnDTO.setSegundoNombreMadre(vrcn.getSegundoNombreMadre());
                            rcnDTO.setPrimeraNacionalidadMadre(vrcn.getPrimeraNacionalidadMadre());
                            rcnDTO.setSegundaNacionalidadMadre(vrcn.getSegundaNacionalidadMadre());

                            rcnDTO.setClaseDocPadre(vrcn.getClaseDocPadre());
                            rcnDTO.setNumeroDocIdentidadPadre(vrcn.getNumDocPadre());
                            rcnDTO.setPrimerApellidoPadre(vrcn.getPrimerApellidoPadre());
                            rcnDTO.setSegundoApellidoPadre(vrcn.getSegundoApellidoPadre());
                            rcnDTO.setPrimerNombrePadre(vrcn.getPrimerNombrePadre());
                            rcnDTO.setSegundoNombrePadre(vrcn.getSegundoNombrePadre());
                            rcnDTO.setPrimeraNacionalidadPadre(vrcn.getPrimeraNacionalidadPadre());
                            rcnDTO.setSegundaNacionalidadPadre(vrcn.getSegundaNacionalidadPadre());

                            rcnDTO.setTipoDeclarante(vrcn.getTipoDeclarante());
                            rcnDTO.setCodDeclaranteJuridico(vrcn.getTipoDeclaranteJuridico());
                            rcnDTO.setClaseDocDenunciante(vrcn.getClaseDocDeclarante());
                            rcnDTO.setNumDocIdentidadDeclarante(vrcn.getNumDocDeclarante());
                            rcnDTO.setPrimerApellidoDeclarante(vrcn.getPrimerApellidoDeclarante());
                            rcnDTO.setSegundoApellidoDeclarante(vrcn.getSegundoApellidoDeclarante());
                            rcnDTO.setPrimerNombreDeclarante(vrcn.getPrimerNombreDeclarante());
                            rcnDTO.setSegundoNombreDeclarante(vrcn.getSegundoNombreDeclarante());

                            rcnDTO.setClaseDocTestigo1(vrcn.getClaseDocTestigo1());
                            rcnDTO.setNumDocIdentidadTestigo1(vrcn.getNumDocTestigo1());
                            rcnDTO.setPrimerApellidoTestigo1(vrcn.getPrimerApellidoTestigo1());
                            rcnDTO.setSegundoApellidoTestigo1(vrcn.getSegundoApellidoTestigo1());
                            rcnDTO.setPrimerNombreTestigo1(vrcn.getPrimerNombreTestigo1());
                            rcnDTO.setSegundoNombreTestigo1(vrcn.getSegundoNombreTestigo1());

                            rcnDTO.setClaseDocTestigo2(vrcn.getClaseDocTestigo2());
                            rcnDTO.setNumDocIdentidadTestigo2(vrcn.getNumDocTestigo2());
                            rcnDTO.setPrimerApellidoTestigo2(vrcn.getPrimerApellidoTestigo2());
                            rcnDTO.setSegundoApellidoTestigo2(vrcn.getSegundoApellidoTestigo2());
                            rcnDTO.setPrimerNombreTestigo2(vrcn.getPrimerNombreTestigo2());
                            rcnDTO.setSegundoNombreTestigo2(vrcn.getSegundoNombreTestigo2());

                            rcnDTO.setTipoDocAntecedente(vrcn.getTipoDocAntecedente());
                            rcnDTO.setNumCertificadoNacidoVivo(vrcn.getNumCertificadoNacidoVivo());
                            rcnDTO.setNombreFuncionarioAutoriza(vrcn.getNombreFuncionarioAutoriza());

                            rcnDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.sirc"));

                            listRcnDTO.add(rcnDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo validarRegistroExpedidoPorEdcionSeriales listVrcn", e);
                        }
                    }
                }

                if (listVniprcn != null && listVniprcn.size() > 0) {
                    int idRcnTemporal = 0;
                    JpaGenericController<Sexo> daoSexo = new JpaGenericController<>(Sexo.class);
                    Sexo s;

                    for (SircRCNNip vniprcn : listVniprcn) {
                        try {
                            IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                            RcnDTO rcnDTO = new RcnDTO();
                            Oficina oficina;
                            ViewLugarNacimiento nacimiento;

                            rcnDTO.setIdRCN(idRcnTemporal--);
                            rcnDTO.setSerial(vniprcn.getSerial());
                            rcnDTO.setFechaInscripcion(vniprcn.getFechaInscripcion());
                            rcnDTO.setCodOficina(vniprcn.getCodOficina());

                            rcnDTO.setClaseDoc(vniprcn.getClaseDoc());
                            rcnDTO.setNumeroDocIdentidadInscrito(vniprcn.getNip());
                            rcnDTO.setPrimerApellidoInscrito(vniprcn.getApellido1());
                            rcnDTO.setSegundoApellidoInscrito(vniprcn.getApellido2() != null ? vniprcn.getApellido2() : "");
                            rcnDTO.setPrimerNombreInscrito(vniprcn.getNombre1());
                            rcnDTO.setSegundoNombreInscrito(vniprcn.getNombre2() != null ? vniprcn.getNombre2() : "");

                            rcnDTO.setFechaNacimientoInscrito(vniprcn.getFechaNacimiento());

                            s = vniprcn.getSexo() != null ? daoSexo.find(vniprcn.getSexo()) : null;

                            rcnDTO.setSexo(s != null ? s.getDescripcion() : "");
                            rcnDTO.setGrupoSanguineo(vniprcn.getGrupoSang());
                            rcnDTO.setFactorRh(vniprcn.getGrupoSang());

                            rcnDTO.setEstado(vniprcn.getEstado());

                            rcnDTO.setNombresYApellidos(vniprcn.getNombre1()
                                    + (vniprcn.getNombre2() != null && !vniprcn.getNombre2().isEmpty() ? "  " + vniprcn.getNombre2() : "")
                                    + "  " + vniprcn.getApellido1()
                                    + (vniprcn.getApellido2() != null && !vniprcn.getApellido2().isEmpty() ? "  " + vniprcn.getApellido2() : ""));

                            oficina = oficinaDAO.obtenerOficinaporId(vniprcn.getCodOficina());

                            if (oficina != null && oficina.getCodOficina() != null) {
                                rcnDTO.setDescripcionOficina(oficina.getDescripcion());
                            }

                            rcnDTO.setCodPais(vniprcn.getPaisNacimiento());
                            rcnDTO.setCodDpto(vniprcn.getDeptoNacimiento() != null ? vniprcn.getDeptoNacimiento() : 0);
                            rcnDTO.setCodMpio(vniprcn.getMpioNacimiento());
                            rcnDTO.setCodCorreg(vniprcn.getCorregNacimiento());

                            codDepto = vniprcn.getDeptoNacimiento();
                            nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vniprcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vniprcn.getMpioNacimiento());

                            if (nacimiento == null) {
                                nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vniprcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vniprcn.getMpioNacimiento());
                            }

                            if (nacimiento == null) {
                                Pais p = lugarNacimientoDao.consultarPais(vniprcn.getPaisNacimiento());
                                Depto d = lugarNacimientoDao.consultarDepto(codDepto != null ? codDepto : 0);
                                Mpio m = lugarNacimientoDao.consultarMpio(vniprcn.getMpioNacimiento());

                                if (m == null) {
                                    JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                                    daoMpio.find("Mpio.findByPaisMpioDepto",
                                            new String[]{"pais", "depto", "mpio"},
                                            vniprcn.getPaisNacimiento(), codDepto != null ? codDepto : 0, vniprcn.getMpioNacimiento());
                                }

                                if (p != null || d != null || m != null) {
                                    nacimiento = new ViewLugarNacimiento();
                                    nacimiento.setCodPais(p != null ? p.getCodPais() : null);
                                    nacimiento.setDescPais(p != null ? p.getDescripcion() : null);
                                    nacimiento.setCodDepto(d != null ? d.getCodDepto() : null);
                                    nacimiento.setDescDepto(d != null ? d.getDescripcion() : null);
                                    nacimiento.setCodMpio(m != null ? m.getCodMpio() : null);
                                    nacimiento.setDescMpio(m != null ? m.getDescripcion() : null);
                                }
                            }

                            rcnDTO.setDescPais(nacimiento != null && nacimiento.getDescPais() != null ? nacimiento.getDescPais() : "");
                            rcnDTO.setDescDepto(nacimiento != null && nacimiento.getCodDepto() != null && nacimiento.getCodDepto() > 0 ? nacimiento.getDescDepto() : "");
                            rcnDTO.setDescMpio(nacimiento != null && nacimiento.getDescMpio() != null ? nacimiento.getDescMpio() : "");

                            rcnDTO.setLugarDeNacimiento(rcnDTO.getDescPais() + " " + rcnDTO.getDescDepto() + " " + rcnDTO.getDescMpio());

                            rcnDTO.setClaseDocMadre(vniprcn.getClaseDocMadre());
                            rcnDTO.setNumDocIdentidadMadre(vniprcn.getNumDocMadre());
                            rcnDTO.setPrimerApellidoMadre(vniprcn.getPrimerApellidoMadre());
                            rcnDTO.setSegundoApellidoMadre(vniprcn.getSegundoApellidoMadre());
                            rcnDTO.setPrimerNombreMadre(vniprcn.getPrimerNombreMadre());
                            rcnDTO.setSegundoNombreMadre(vniprcn.getSegundoNombreMadre());
                            rcnDTO.setPrimeraNacionalidadMadre(vniprcn.getPrimeraNacionalidadMadre());
                            rcnDTO.setSegundaNacionalidadMadre(vniprcn.getSegundaNacionalidadMadre());

                            rcnDTO.setClaseDocPadre(vniprcn.getClaseDocPadre());
                            rcnDTO.setNumeroDocIdentidadPadre(vniprcn.getNumDocPadre());
                            rcnDTO.setPrimerApellidoPadre(vniprcn.getPrimerApellidoPadre());
                            rcnDTO.setSegundoApellidoPadre(vniprcn.getSegundoApellidoPadre());
                            rcnDTO.setPrimerNombrePadre(vniprcn.getPrimerNombrePadre());
                            rcnDTO.setSegundoNombrePadre(vniprcn.getSegundoNombrePadre());
                            rcnDTO.setPrimeraNacionalidadPadre(vniprcn.getPrimeraNacionalidadPadre());
                            rcnDTO.setSegundaNacionalidadPadre(vniprcn.getSegundaNacionalidadPadre());

                            rcnDTO.setTipoDeclarante(vniprcn.getTipoDeclarante());
                            rcnDTO.setCodDeclaranteJuridico(vniprcn.getTipoDeclaranteJuridico());
                            rcnDTO.setClaseDocDenunciante(vniprcn.getClaseDocDeclarante());
                            rcnDTO.setNumDocIdentidadDeclarante(vniprcn.getNumDocDeclarante());
                            rcnDTO.setPrimerApellidoDeclarante(vniprcn.getPrimerApellidoDeclarante());
                            rcnDTO.setSegundoApellidoDeclarante(vniprcn.getSegundoApellidoDeclarante());
                            rcnDTO.setPrimerNombreDeclarante(vniprcn.getPrimerNombreDeclarante());
                            rcnDTO.setSegundoNombreDeclarante(vniprcn.getSegundoNombreDeclarante());

                            rcnDTO.setClaseDocTestigo1(vniprcn.getClaseDocTestigo1());
                            rcnDTO.setNumDocIdentidadTestigo1(vniprcn.getNumDocTestigo1());
                            rcnDTO.setPrimerApellidoTestigo1(vniprcn.getPrimerApellidoTestigo1());
                            rcnDTO.setSegundoApellidoTestigo1(vniprcn.getSegundoApellidoTestigo1());
                            rcnDTO.setPrimerNombreTestigo1(vniprcn.getPrimerNombreTestigo1());
                            rcnDTO.setSegundoNombreTestigo1(vniprcn.getSegundoNombreTestigo1());

                            rcnDTO.setClaseDocTestigo2(vniprcn.getClaseDocTestigo2());
                            rcnDTO.setNumDocIdentidadTestigo2(vniprcn.getNumDocTestigo2());
                            rcnDTO.setPrimerApellidoTestigo2(vniprcn.getPrimerApellidoTestigo2());
                            rcnDTO.setSegundoApellidoTestigo2(vniprcn.getSegundoApellidoTestigo2());
                            rcnDTO.setPrimerNombreTestigo2(vniprcn.getPrimerNombreTestigo2());
                            rcnDTO.setSegundoNombreTestigo2(vniprcn.getSegundoNombreTestigo2());

                            rcnDTO.setTipoDocAntecedente(vniprcn.getTipoDocAntecedente());
                            rcnDTO.setNumCertificadoNacidoVivo(vniprcn.getNumCertificadoNacidoVivo());
                            rcnDTO.setNombreFuncionarioAutoriza(vniprcn.getNombreFuncionarioAutoriza());

                            rcnDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.sirc"));

                            listRcnDTO.add(rcnDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo validarRegistroExpedidoPorEdcionSeriales listVniprcn", e);
                        }
                    }
                }
            } else {
                listRcnDTO = null;
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        }

        return listRcnDTO;
    }

    /**
     * Metodo que valida si ya exite un Registro expedido por medio del Serial y
     * la fecha de Inscripcion, esta consulta la realiza en la tabla Rcd y en la
     * Vista Vrcd La consulta esta creada el el Dao RcdDao
     *
     * @param serial
     * @param fechaInscripcion
     * @param codOficina
     * @return
     */
    @Override
    public List<RcdDTO> validarRegistroExpedidoPorEdcionSerialesRCD(String serial, Date fechaInscripcion, String codOficina) {
        String pais, departamento, municipio;

        Short codDepto;
        IRcdDao rcdDao = new RcdDao();

        List<RcdDTO> listRcdDTO = new ArrayList<RcdDTO>();

        List<Rcd> listRcd;
        List<SircRCD> listVrcd;

        listRcd = rcdDao.validarRegistroExpedidoPorEdcionSerialesRCD(serial, fechaInscripcion, codOficina);
        listVrcd = vrcdDao.validarRegistroExpedido(getSerialSIRC(serial), fechaInscripcion, codOficina);

        try {
            if ((listRcd != null && listRcd.size() > 0) || (listVrcd != null && listVrcd.size() > 0)) {
                if (listRcd != null && listRcd.size() > 0) {
                    for (Rcd rcd : listRcd) {
                        try {
                            RcdDTO rcdDTO = new RcdDTO();
                            rcdDTO.setNumeroDocIdentidadFallecido(rcd.getNumDocIdentidadFallecido());
                            rcdDTO.setIdRCD(rcd.getIdRCD());
                            rcdDTO.setNotas(rcd.getNotas());
                            rcdDTO.setTomo(rcd.getTomo());
                            rcdDTO.setFolio(rcd.getFolio());
                            rcdDTO.setApellido1Fallecido(rcd.getApellido1Fallecido());
                            rcdDTO.setApellido2Fallecido(rcd.getApellido2Fallecido());
                            rcdDTO.setNombre1Fallecido(rcd.getNombre1Fallecido());
                            rcdDTO.setNombre2Fallecido(rcd.getNombre2Fallecido());
                            rcdDTO.setFechaInscripcion(rcd.getFechaInscripcion());
                            rcdDTO.setFechaDefuncion(rcd.getFechaDefuncion());
                            rcdDTO.setSexo(rcd.getSexo() != null ? rcd.getSexo().getDescripcion() : "");
                            rcdDTO.setEstado(rcd.getEstadoProceso() != null ? rcd.getEstadoProceso().getDescripcion() : "");
                            rcdDTO.setDescripcionOficina(rcd.getCodOficinaRCD() != null ? rcd.getCodOficinaRCD().getDescripcion() : "");
                            rcdDTO.setTipoEventoRCX(rcd.getTipoEventoRCx() != null ? rcd.getTipoEventoRCx().getDescripcion() : "");

                            rcdDTO.setNombresYApellidos(rcd.getNombre1Fallecido()
                                    + (rcd.getNombre2Fallecido() != null && !rcd.getNombre2Fallecido().isEmpty() ? " " + rcd.getNombre2Fallecido() : "")
                                    + " " + rcd.getApellido1Fallecido()
                                    + (rcd.getApellido2Fallecido() != null && !rcd.getApellido2Fallecido().isEmpty() ? " " + rcd.getApellido2Fallecido() : ""));

                            pais = rcd.getPaisDefuncion().getCodPais() != null ? rcd.getPaisDefuncion().getDescripcion() : "";
                            departamento = rcd.getDeptoDefuncion() != null && rcd.getDeptoDefuncion().getCodDepto() > 0
                                    ? rcd.getDeptoDefuncion().getDescripcion() : "";
                            municipio = rcd.getMpioDefuncion().getCodMpio() != null ? rcd.getMpioDefuncion().getDescripcion() : "";

                            rcdDTO.setDescPais(pais);
                            rcdDTO.setDescDepto(departamento);
                            rcdDTO.setDescMpio(municipio);

                            rcdDTO.setLugarDeDefuncion(pais + " " + departamento + " " + municipio);

                            rcdDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.srcw"));
                            rcdDTO.setEstado(rcd.getEstadoProceso().getDescripcion());
                            listRcdDTO.add(rcdDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo validarRegistroExpedidoPorEdcionSerialesRCD listRcd", e);
                        }
                    }
                }

                if (listVrcd != null && listVrcd.size() > 0) {
                    int idRcdTemporal = 0;
                    JpaGenericController<Sexo> daoSexo = new JpaGenericController<>(Sexo.class);
                    Sexo s;

                    for (SircRCD vrcd : listVrcd) {
                        try {
                            RcdDTO rcdDTO = new RcdDTO();
                            IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                            ViewLugarNacimiento nacimiento;
                            Oficina oficina;

                            rcdDTO.setIdRCD(idRcdTemporal--);
                            rcdDTO.setNumeroDocIdentidadFallecido(vrcd.getNumDocIdentidadFallecido());
                            rcdDTO.setSerial(vrcd.getSerial());
                            rcdDTO.setApellido1Fallecido(vrcd.getApellido1Fallecido());
                            rcdDTO.setApellido2Fallecido(vrcd.getApellido2Fallecido());
                            rcdDTO.setNombre1Fallecido(vrcd.getNombre1Fallecido());
                            rcdDTO.setNombre2Fallecido(vrcd.getNombre2Fallecido());
                            rcdDTO.setFechaInscripcion(vrcd.getFechaInscripcion());
                            rcdDTO.setFechaDefuncion(vrcd.getFechaDefuncion());

                            s = vrcd.getSexo() != null ? daoSexo.find(vrcd.getSexo()) : null;

                            rcdDTO.setSexo(s != null ? s.getDescripcion() : "");

                            rcdDTO.setEstado(vrcd.getEstado());

                            rcdDTO.setNombresYApellidos(vrcd.getNombre1Fallecido()
                                    + (vrcd.getNombre2Fallecido() != null && !vrcd.getNombre2Fallecido().isEmpty() ? " " + vrcd.getNombre2Fallecido() : "")
                                    + " " + vrcd.getApellido1Fallecido()
                                    + (vrcd.getApellido2Fallecido() != null && !vrcd.getApellido2Fallecido().isEmpty() ? " " + vrcd.getApellido2Fallecido() : ""));

                            oficina = oficinaDAO.obtenerOficinaporId(vrcd.getCodOficina());

                            if (oficina != null && oficina.getCodOficina() != null) {
                                rcdDTO.setDescripcionOficina(oficina.getDescripcion());
                            }

                            codDepto = (Short) vrcd.getDeptoDefuncion();
                            codDepto = codDepto == null ? 0 : codDepto;
                            nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vrcd.getPaisDefuncion(), codDepto, vrcd.getMpioDefuncion());

                            if (nacimiento == null) {
                                nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vrcd.getPaisDefuncion(), codDepto, vrcd.getMpioDefuncion());
                            }

                            if (nacimiento == null) {
                                Pais p = lugarNacimientoDao.consultarPais(vrcd.getPaisDefuncion());
                                Depto d = lugarNacimientoDao.consultarDepto(codDepto);
                                Mpio m = lugarNacimientoDao.consultarMpio(vrcd.getMpioDefuncion());

                                if (m == null) {
                                    JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                                    daoMpio.find("Mpio.findByPaisMpioDepto",
                                            new String[]{"pais", "depto", "mpio"},
                                            vrcd.getPaisDefuncion(), codDepto, vrcd.getMpioDefuncion());
                                }

                                if (p != null || d != null || m != null) {
                                    nacimiento = new ViewLugarNacimiento();
                                    nacimiento.setCodPais(p != null ? p.getCodPais() : null);
                                    nacimiento.setDescPais(p != null ? p.getDescripcion() : null);
                                    nacimiento.setCodDepto(d != null ? d.getCodDepto() : null);
                                    nacimiento.setDescDepto(d != null ? d.getDescripcion() : null);
                                    nacimiento.setCodMpio(m != null ? m.getCodMpio() : null);
                                    nacimiento.setDescMpio(m != null ? m.getDescripcion() : null);
                                }
                            }

                            pais = nacimiento != null && nacimiento.getDescPais() != null ? nacimiento.getDescPais() : "";
                            departamento = nacimiento != null && nacimiento.getDescDepto() != null
                                    && nacimiento.getCodDepto() != null && nacimiento.getCodDepto() > 0
                                    ? nacimiento.getDescDepto() : "";
                            municipio = nacimiento != null && nacimiento.getDescMpio() != null ? nacimiento.getDescMpio() : "";

                            rcdDTO.setCodPais(vrcd.getPaisDefuncion());
                            rcdDTO.setDeptoDefuncion(codDepto);
                            rcdDTO.setMpioDefuncion(vrcd.getMpioDefuncion());

                            rcdDTO.setDescPais(pais);
                            rcdDTO.setDescDepto(departamento);
                            rcdDTO.setDescMpio(municipio);

                            rcdDTO.setLugarDeDefuncion(pais + " " + departamento + " " + municipio);

                            rcdDTO.setHoraDefuncion(vrcd.getHoraDefuncion());
                            rcdDTO.setFechaSentencia(vrcd.getFechaSentencia());
                            rcdDTO.setCargoFuncionario(vrcd.getCargoFuncionario());
                            rcdDTO.setNombresFuncionario(vrcd.getNombresFuncionario());
                            rcdDTO.setTipoDeclarante(vrcd.getTipoDeclarante());
                            rcdDTO.setTipoDeclaranteJuridico(vrcd.getTipoDeclaranteJuridico());
                            rcdDTO.setClaseDocIdentidadDenunciante(vrcd.getClaseDocIdentidadDenunciante());
                            rcdDTO.setNumDocIdentidadDenunciante(vrcd.getNumDocIdentidadDenunciante());
                            rcdDTO.setClaseDocIdentidadTestigo1(vrcd.getClaseDocIdentidadTestigo1());
                            rcdDTO.setClaseDocIdentidadTestigo2(vrcd.getClaseDocIdentidadTestigo2());
                            rcdDTO.setNombresFuncionarioAutoriza(vrcd.getNombresFuncionarioAutoriza());
                            rcdDTO.setDocAntecedente(vrcd.getDocAntecedente());
                            rcdDTO.setNumCertificadoDefuncion(vrcd.getNumCertificadoDefuncion());
                            rcdDTO.setNotas(vrcd.getNotas());

                            rcdDTO.setCodOficina(vrcd.getCodOficina());
                            rcdDTO.setNombre1Fallecido(vrcd.getNombre1Fallecido());
                            rcdDTO.setNombre2Fallecido(vrcd.getNombre2Fallecido());
                            rcdDTO.setApellido1Fallecido(vrcd.getApellido1Fallecido());
                            rcdDTO.setApellido2Fallecido(vrcd.getApellido2Fallecido());
                            rcdDTO.setPrimerApellidoDeclarante(vrcd.getApellido1Denunciante());
                            rcdDTO.setPrimerNombreDeclarante(vrcd.getNombre1Denunciante());
                            rcdDTO.setSegundoApellidoDeclarante(vrcd.getApellido2Denunciante());
                            rcdDTO.setSegundoNombreDeclarante(vrcd.getNombre2Denunciante());
                            rcdDTO.setPrimerApellidoTestigo1(vrcd.getApellido1Testigo1());
                            rcdDTO.setPrimerApellidoTestigo2(vrcd.getApellido1Testigo2());
                            rcdDTO.setSegundoApellidoTestigo1(vrcd.getApellido2Testigo1());
                            rcdDTO.setSegundoApellidoTestigo2(vrcd.getApellido2Testigo2());
                            rcdDTO.setPrimerNombreTestigo1(vrcd.getNombre1Testigo1());
                            rcdDTO.setPrimerNombreTestigo2(vrcd.getNombre1Testigo2());
                            rcdDTO.setSegundoNombreTestigo1(vrcd.getNombre2Testigo1());
                            rcdDTO.setSegundoNombreTestigo2(vrcd.getNombre2Testigo2());

                            rcdDTO.setPaisDefuncion(vrcd.getPaisDefuncion());
                            rcdDTO.setMpioDefuncion(vrcd.getMpioDefuncion());
                            rcdDTO.setDeptoDefuncion(vrcd.getDeptoDefuncion());

                            rcdDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.sirc"));

                            listRcdDTO.add(rcdDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo validarRegistroExpedidoPorEdcionSerialesRCD listVrcd", e);
                        }
                    }
                }
            } else {
                listRcdDTO = null;
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        }

        return listRcdDTO;
    }

    /**
     * Metodo que valida si ya exite un Registro expedido por medio del Serial y
     * la fecha de Inscripcion, esta consulta la realiza en la tabla Rcm y en la
     * vista Vrcm La consulta esta creada el el Dao RcmDao
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se renombra el parametro fechaCelebracionMatrimonio a
     * fechaInscripcionMatrimonio</li>
     * </ul>
     * <p>José Polo - 2017-11-20.</p>
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se modifica el método para que almacene los nombres y documentos de
     * ambos contrayentes.</li>
     * </ul>
     * <p>José Polo - 2018-03-15.</p>
     * 
     * @param serial
     * @param fechaInscripcionMatrimonio
     * @param codOficina
     * @return
     */
    @Override
    public List<RcmDTO> validarRegistroExpedidoPorEdcionSerialesRCM(String serial, Date fechaInscripcionMatrimonio, String codOficina) {
        String pais, departamento, municipio;
        Short codDepto;
        IRcmDao rcmDao = new RcmDao();

        List<RcmDTO> listRcmDTO = new ArrayList<RcmDTO>();

        List<Rcm> listRcm;
        List<SircRCM> listVrcm;

        try {
            listRcm = rcmDao.validarRegistroExpedidoPorEdcionSerialesRCM(serial, fechaInscripcionMatrimonio, codOficina);
            listVrcm = vrcmDao.validarRegistroExpedidoPorEdcionSerialesRCM(getSerialSIRC(serial), fechaInscripcionMatrimonio, codOficina);

            if ((listRcm != null && listRcm.size() > 0) || (listVrcm != null && listVrcm.size() > 0)) {
                if (listRcm != null && listRcm.size() > 0) {
                    for (Rcm rcm : listRcm) {
                        try {
                            RcmDTO rcmDTO = new RcmDTO();
                            rcmDTO.setNumDocContrayente(rcm.getNumDocContrayente());
                            rcmDTO.setNumDocDeLaContrayente(rcm.getNumDocDeLaContrayente());
                            rcmDTO.setIdRCM(rcm.getIdRCM());
                            rcmDTO.setNotas(rcm.getNotas());
                            rcmDTO.setTomo(rcm.getTomo());
                            rcmDTO.setFolio(rcm.getFolio());
                            rcmDTO.setPrimerApellidoDeLaContrayente(rcm.getPrimerApellidoDeLaContrayente());
                            rcmDTO.setSegundoApellidoDeLaContrayente(rcm.getSegundoApellidoDeLaContrayente() != null ? rcm.getSegundoApellidoDeLaContrayente() : "");
                            rcmDTO.setPrimerNombreDeLaContrayente(rcm.getPrimerNombreDeLaContrayente());
                            rcmDTO.setSegundoNombreDeLaContrayente(rcm.getSegundoNombreDeLaContrayente() != null ? rcm.getSegundoNombreDeLaContrayente() : "");
                            rcmDTO.setDescripcionOficina(rcm.getCodOficinaRCM() != null ? rcm.getCodOficinaRCM().getDescripcion() : "");
                            rcmDTO.setFechaInscripcion(rcm.getFechaInscripcion());
                            rcmDTO.setFechaCelebracionMatrimonio(rcm.getFechaCelebracionMatrimonio());
                            rcmDTO.setEstado(rcm.getEstadoProceso() != null ? rcm.getEstadoProceso().getDescripcion() : "");
                            rcmDTO.setTipoEventoRCX(rcm.getTipoEventoRCx() != null ? rcm.getTipoEventoRCx().getDescripcion() : "");

                            rcmDTO.setNombresYApellidosContrayente(rcm.getPrimerNombreContrayente()
                                    + (rcm.getSegundoNombreContrayente() != null && !rcm.getSegundoNombreContrayente().isEmpty() ? " " + rcm.getSegundoNombreContrayente() : "")
                                    + " " + rcm.getPrimerApellidoContrayente()
                                    + (rcm.getSegundoApellidoContrayente() != null && !rcm.getSegundoApellidoContrayente().isEmpty() ? " " + rcm.getSegundoApellidoContrayente() : ""));
                            
                            rcmDTO.setNombresYApellidosDeLaContrayente(rcm.getPrimerNombreDeLaContrayente()
                                    + (rcm.getSegundoNombreDeLaContrayente() != null && !rcm.getSegundoNombreDeLaContrayente().isEmpty() ? " " + rcm.getSegundoNombreDeLaContrayente() : "")
                                    + " " + rcm.getPrimerApellidoDeLaContrayente()
                                    + (rcm.getSegundoApellidoDeLaContrayente() != null && !rcm.getSegundoApellidoDeLaContrayente().isEmpty() ? " " + rcm.getSegundoApellidoDeLaContrayente() : ""));

                            pais = rcm.getPaisCelebracion().getCodPais() != null ? rcm.getPaisCelebracion().getDescripcion() : "";
                            departamento = rcm.getDeptoCelebracion() != null && rcm.getDeptoCelebracion().getCodDepto() > 0
                                    ? rcm.getDeptoCelebracion().getDescripcion() : "";
                            municipio = rcm.getMpioCelebracion().getCodMpio() != null ? rcm.getMpioCelebracion().getDescripcion() : "";

                            rcmDTO.setDescPais(pais);
                            rcmDTO.setDescDepto(departamento);
                            rcmDTO.setDescMpio(municipio);

                            rcmDTO.setLugarDeCelebracion(pais + " " + departamento + " " + municipio);

                            rcmDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.srcw"));
                            rcmDTO.setEstado(rcm.getEstadoProceso().getDescripcion());
                            listRcmDTO.add(rcmDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo validarRegistroExpedidoPorEdcionSerialesRCM listRcm", e);
                        }
                    }
                }

                if (listVrcm != null && listVrcm.size() > 0) {
                    int idRcmTemporal = 0;
                    for (SircRCM vrcm : listVrcm) {
                        try {
                            RcmDTO rcmDTO = new RcmDTO();
                            IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                            ViewLugarNacimiento nacimiento;
                            Oficina oficina;

                            rcmDTO.setIdRCM(idRcmTemporal--);
                            rcmDTO.setSerial(vrcm.getSerial());
                            rcmDTO.setFechaInscripcion(vrcm.getFechaInscripcion());
                            rcmDTO.setCodOficina(vrcm.getCodOficina());

                            rcmDTO.setClaseDocDeLaContrayente(vrcm.getClaseDocDeLaContrayente());
                            rcmDTO.setNumDocDeLaContrayente(vrcm.getNumDocDeLaContrayente());
                            rcmDTO.setPrimerApellidoDeLaContrayente(vrcm.getPrimerApellidoDeLaContrayente());
                            rcmDTO.setSegundoApellidoDeLaContrayente(vrcm.getSegundoApellidoDeLaContrayente() != null ? vrcm.getSegundoApellidoDeLaContrayente() : "");
                            rcmDTO.setPrimerNombreDeLaContrayente(vrcm.getPrimerNombreDeLaContrayente());
                            rcmDTO.setSegundoNombreDeLaContrayente(vrcm.getSegundoNombreDeLaContrayente() != null ? vrcm.getSegundoNombreDeLaContrayente() : "");

                            rcmDTO.setClaseDocContrayente(vrcm.getClaseDocContrayente());
                            rcmDTO.setNumDocContrayente(vrcm.getNumDocContrayente());
                            rcmDTO.setPrimerApellidoContrayente(vrcm.getPrimerApellidoContrayente());
                            rcmDTO.setSegundoApellidoContrayente(vrcm.getSegundoApellidoContrayente() != null ? vrcm.getSegundoApellidoContrayente() : "");
                            rcmDTO.setPrimerNombreContrayente(vrcm.getPrimerNombreContrayente());
                            rcmDTO.setSegundoNombreContrayente(vrcm.getSegundoNombreContrayente() != null ? vrcm.getSegundoNombreContrayente() : "");

                            rcmDTO.setFechaCelebracionMatrimonio(vrcm.getFechaCelebracionMatrimonio());
                            rcmDTO.setClaseMatrimonio(vrcm.getClaseMatrimonio());
                            rcmDTO.setTipoDocAntecedente(vrcm.getTipoDocAntecedente());
                            rcmDTO.setNumDocAntecendente(vrcm.getNumDocAntecedente());
                            rcmDTO.setEntidadCapitulaciones(vrcm.getEntidadCapitulaciones());
                            rcmDTO.setEntidadCapitulacionesDescripcion(vrcm.getEntidadCapitulacionesDescripcion());
                            rcmDTO.setNumNotaria(vrcm.getNumNotaria());
                            rcmDTO.setNumEscritura(vrcm.getNumEscritura());

                            rcmDTO.setEstado(vrcm.getEstado());

                            rcmDTO.setNombresYApellidosContrayente(vrcm.getPrimerNombreContrayente()
                                    + (vrcm.getSegundoNombreContrayente() != null && !vrcm.getSegundoNombreContrayente().isEmpty() ? " " + vrcm.getSegundoNombreContrayente() : "")
                                    + " " + vrcm.getPrimerApellidoContrayente()
                                    + (vrcm.getSegundoApellidoContrayente() != null && !vrcm.getSegundoApellidoContrayente().isEmpty() ? " " + vrcm.getSegundoApellidoContrayente() : ""));
                            
                            rcmDTO.setNombresYApellidosDeLaContrayente(vrcm.getPrimerNombreDeLaContrayente()
                                    + (vrcm.getSegundoNombreDeLaContrayente() != null && !vrcm.getSegundoNombreDeLaContrayente().isEmpty() ? " " + vrcm.getSegundoNombreDeLaContrayente() : "")
                                    + " " + vrcm.getPrimerApellidoDeLaContrayente()
                                    + (vrcm.getSegundoApellidoDeLaContrayente() != null && !vrcm.getSegundoApellidoDeLaContrayente().isEmpty() ? " " + vrcm.getSegundoApellidoDeLaContrayente() : ""));

                            oficina = oficinaDAO.obtenerOficinaporId(vrcm.getCodOficina());

                            if (oficina != null && oficina.getCodOficina() != null) {
                                rcmDTO.setDescripcionOficina(oficina.getDescripcion());
                            }

                            codDepto = vrcm.getDepartamentoCelebracion();
                            nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vrcm.getPaisCelebracion(), codDepto != null ? codDepto : 0, vrcm.getMpioCelebracion());

                            if (nacimiento == null) {
                                nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vrcm.getPaisCelebracion(), codDepto != null ? codDepto : 0, vrcm.getMpioCelebracion());
                            }

                            if (nacimiento == null) {
                                Pais p = lugarNacimientoDao.consultarPais(vrcm.getPaisCelebracion());
                                Depto d = lugarNacimientoDao.consultarDepto(codDepto);
                                Mpio m = lugarNacimientoDao.consultarMpio(vrcm.getMpioCelebracion());

                                if (m == null) {
                                    JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                                    daoMpio.find("Mpio.findByPaisMpioDepto",
                                            new String[]{"pais", "depto", "mpio"},
                                            vrcm.getPaisCelebracion(), codDepto, vrcm.getMpioCelebracion());
                                }

                                if (p != null || d != null || m != null) {
                                    nacimiento = new ViewLugarNacimiento();
                                    nacimiento.setCodPais(p != null ? p.getCodPais() : null);
                                    nacimiento.setDescPais(p != null ? p.getDescripcion() : null);
                                    nacimiento.setCodDepto(d != null ? d.getCodDepto() : null);
                                    nacimiento.setDescDepto(d != null ? d.getDescripcion() : null);
                                    nacimiento.setCodMpio(m != null ? m.getCodMpio() : null);
                                    nacimiento.setDescMpio(m != null ? m.getDescripcion() : null);
                                }
                            }

                            pais = nacimiento != null && nacimiento.getDescPais() != null ? nacimiento.getDescPais() : "";
                            departamento = nacimiento != null && nacimiento.getCodDepto() != null && nacimiento.getCodDepto() > 0
                                    ? nacimiento.getDescDepto() : "";
                            municipio = nacimiento != null && nacimiento.getDescMpio() != null ? nacimiento.getDescMpio() : "";

                            rcmDTO.setDescPais(pais);
                            rcmDTO.setDescDepto(departamento);
                            rcmDTO.setDescMpio(municipio);

                            rcmDTO.setLugarDeCelebracion(pais + " " + departamento + " " + municipio);

                            rcmDTO.setTipoDeclarante(vrcm.getTipoDeclarante());
                            rcmDTO.setCodDeclaranteJuridico(vrcm.getTipoDeclaranteJuridico());
                            rcmDTO.setClaseDocDeclarante(vrcm.getClaseDocDenunciante());
                            rcmDTO.setNumDocIdentidadDeclarante(vrcm.getNumDocDenunciante());
                            rcmDTO.setPrimerApellidoDeclarante(vrcm.getPrimerApellidoDenunciante());
                            rcmDTO.setSegundoApellidoDeclarante(vrcm.getSegundoApellidoDenunciante());
                            rcmDTO.setPrimerNombreDeclarante(vrcm.getPrimerNombreDenunciante());
                            rcmDTO.setSegundoNombreDeclarante(vrcm.getSegundoNombreDenunciante());

                            rcmDTO.setFechaOtorgamiento(vrcm.getFechaOtorgamientoEscritura());
                            rcmDTO.setFuncionarioQueAutoriza(vrcm.getFuncionarioQueAutoriza());

                            rcmDTO.setFuente(PropertyGetter.getConfigProperty("nombre.sistema.sirc"));

                            listRcmDTO.add(rcmDTO);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Carga de datos en el ciclo validarRegistroExpedidoPorEdcionSerialesRCM listVrcm", e);
                        }
                    }
                }
            } else {
                listRcmDTO = null;
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        }

        return listRcmDTO;
    }

    /**
     * busca en la tabla nuip por el campo con nombre nuip
     *
     * @param nuip
     * @return
     */
    @Override
    public AniDTO buscarporNuip(Long nuip) {
        aniDao = new AniDao();
        aniDTO = new AniDTO();
        Integer pais;
        Integer mpio;

        try {
            ani = aniDao.buscarAniPorNUIP(nuip);
            if (ani != null) {
                ViewLugarNacimiento lugar;
                pais = ani.getPais() != null ? (ani.getPais().intValue()) : 0;
                mpio = ani.getMpio() != null ? (ani.getMpio().intValue()) : 0;
                aniDTO.setaNIApellido1(ani.getANIApellido1());
                aniDTO.setaNIApellido2(ani.getANIApellido2());
                aniDTO.setaNINombre1(ani.getANINombre1());
                aniDTO.setaNINombre2(ani.getANINombre2());
                aniDTO.setaNISexo(ani.getANISexo());
                aniDTO.setGrupoSang(ani.getGrupoSang());
                aniDTO.setFactorRh(ani.getFactorRh());
                aniDTO.setaNIFchExpedicion(ani.getaNIFchExpedicion());
                aniDTO.setaNIFchNacimiento(ani.getANIFchNacimiento());

                lugar = lugarDao.obtenerLugardeNacimientoMpio(pais, ani.getDepto(), mpio);
                if (lugar == null) {
                    lugar = lugarDao.obtenerLugardeNacimientoCodMpio(pais, ani.getDepto(), mpio);
                }
                if (lugar != null && lugar.getDescPais() != null) {
                    aniDTO.setDescPais(lugar.getDescPais());
                }
                if (lugar != null && lugar.getDescDepto() != null) {
                    aniDTO.setDescDepto(lugar.getDescDepto());
                }
                if (lugar != null && lugar.getDescMpio() != null) {
                    aniDTO.setDescMpio(lugar.getDescMpio());
                }
            } else {
                aniDTO = null;
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        }

        return aniDTO;
    }

    /**
     * Agrega ceros al serial enviado
     *
     * @param serial
     * @return
     */
    public String getSerialSIRC(String serial) {
        String str = "";
        int cantDigitos = Integer.parseInt(
                PropertyGetter.getConfigProperty("DIGITOS_SERIAL_SIRC"));
        if (serial.length() < cantDigitos) {
            for (int i = 1; i <= (cantDigitos - serial.length()); i++) {
                str += "0";
            }
        }
        return str + serial;
    }

    /**
     * Completa el tamaño de los nuips cuando se trata de cedulas o tarjetas de
     * identidad.
     *
     * @param nuip el nuip a completar
     * @param claseDoc la clase de documento del nuip.
     * @return el nuip completo
     */
    private String completarZeros(String nuip, String claseDoc) {
        if (claseDoc != null && nuip != null) {
            if (claseDoc.equals(CEDULA_DE_CIUDADANIA)) {
                if (nuip.length() < DIGITOS_CC) {
                    nuip = String.format("%0" + DIGITOS_CC + "d", Integer.parseInt(nuip));
                }
            } else {
                if (claseDoc.equals(TARJETA_DE_IDENTIDAD)) {
                    if (nuip.length() < DIGITOS_MIN_TI) {
                        nuip = String.format("%0" + DIGITOS_MIN_TI + "d", Integer.parseInt(nuip));
                    }
                }
            }
        }
        return nuip;
    }
}
