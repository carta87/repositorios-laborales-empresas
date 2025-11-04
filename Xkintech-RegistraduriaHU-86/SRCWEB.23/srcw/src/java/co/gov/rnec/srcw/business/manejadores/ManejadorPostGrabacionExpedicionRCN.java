package co.gov.rnec.srcw.business.manejadores;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import co.gov.rnec.srcw.business.dto.ObservacionesDTO;
import co.gov.rnec.srcw.business.dto.RcnDTO;
import co.gov.rnec.srcw.business.dto.TipoDocRCxDTO;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.CamposRCXDao;
import co.gov.rnec.srcw.dataaccess.dao.ICamposRCXDao;
import co.gov.rnec.srcw.dataaccess.dao.INotasDao;
import co.gov.rnec.srcw.dataaccess.dao.IObservacionesDao;
import co.gov.rnec.srcw.dataaccess.dao.IOficinaAntiguaDao;
import co.gov.rnec.srcw.dataaccess.dao.IOficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.IRcnDao;
import co.gov.rnec.srcw.dataaccess.dao.ITipoDocAntecedenteDao;
import co.gov.rnec.srcw.dataaccess.dao.ITipoDocRCxDao;
import co.gov.rnec.srcw.dataaccess.dao.IViewLugarNacimientoDao;
import co.gov.rnec.srcw.dataaccess.dao.IViewOficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.IVniprcnDao;
import co.gov.rnec.srcw.dataaccess.dao.IVrcnDao;
import co.gov.rnec.srcw.dataaccess.dao.NotasDao;
import co.gov.rnec.srcw.dataaccess.dao.ObservacionesDao;
import co.gov.rnec.srcw.dataaccess.dao.OficinaAntiguaDao;
import co.gov.rnec.srcw.dataaccess.dao.OficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.RcnDao;
import co.gov.rnec.srcw.dataaccess.dao.TipoDocAntecedentesDao;
import co.gov.rnec.srcw.dataaccess.dao.TipoDocRCxDao;
import co.gov.rnec.srcw.dataaccess.dao.ViewLugarNacimientoDao;
import co.gov.rnec.srcw.dataaccess.dao.ViewOficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.VniprcnDao;
import co.gov.rnec.srcw.dataaccess.dao.VrcnDao;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.CamposRCX;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Observaciones;
import co.gov.rnec.srcw.model.ObservacionesRCN;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Oficinaantiguo;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoDocRCx;
import co.gov.rnec.srcw.model.ViewLugarNacimiento;
import co.gov.rnec.srcw.model.ViewOficina;

/**
 *
 * @author Mauricio Tascon
 */
public class ManejadorPostGrabacionExpedicionRCN implements IManejadorPostGrabacionExpedicionRCN, Serializable {

    private static final long serialVersionUID = 11000011L;
    private List<Oficinaantiguo> listaOficinaAntigua;
    private List<Oficina> listOficina;
    private List<ViewOficina> listViewOficina;
    private List<TipoDocAntecedente> listTipoDocAntecedente;
    private List<Notas> listNotas;
    private RcnDTO rcnDTO;
    private SircRCNNuip vrcnImplicados;
    private SircRCNNip vniprcnImplicado;
    private List<Rcn> listRcn = null;
    private List<Correg> listCorregs;
    private List<TipoDocRCxDTO> listTipoDocRCxDTO = null;
    private List<ObservacionesDTO> listObservacionesDTO = null;
    private Oficina oficina = null;
    private Oficinaantiguo oficinaAntiguo = null;
    private IOficinaDao oficinaDAO;
    private IObservacionesDao observacionesDao;
    private IViewOficinaDao viewOficinaDAO;
    private ITipoDocAntecedenteDao tipoDocAntecedenteDao;
    private IViewLugarNacimientoDao lugarNacimientoDao;
    private IOficinaAntiguaDao oficinaAntiguaDAO;
    private INotasDao notasDao;
    private ViewLugarNacimiento viewLugarNacimientoMpio = null;
    private ICamposRCXDao camposRCXDao;
    private IRcnDao rcnDAO;

    private List<ViewLugarNacimiento> listLugarDeNacimientoMpios = null;
    private List<Observaciones> listObservaciones;
    private List<CamposRCX> listCamposRCX;
    private Mpio municipios;
    private Ani anis;
    private String error = null;
    private IVrcnDao vrcnDao;
    private IVniprcnDao vniprcnDao;
    List<ViewLugarNacimiento> listlugare = null;

    public ManejadorPostGrabacionExpedicionRCN(Oficina oficinas, String usuario) {
        oficinaDAO = new OficinaDao();
        vrcnDao = new VrcnDao(oficinas, usuario);
        vniprcnDao = new VniprcnDao(oficinas, usuario);
        tipoDocAntecedenteDao = new TipoDocAntecedentesDao();
        lugarNacimientoDao = new ViewLugarNacimientoDao();
        viewOficinaDAO = new ViewOficinaDao();
        oficinaAntiguaDAO = new OficinaAntiguaDao();
        rcnDAO = new RcnDao();
        observacionesDao = new ObservacionesDao();
        camposRCXDao = new CamposRCXDao();
        notasDao = new NotasDao();
        viewLugarNacimientoMpio = new ViewLugarNacimiento();

    }

    /**
     * Metodo que obtiene todas las oficinas, tanto las Nuevas como las oficinas
     * antiguas
     */
    @Override
    public List<ViewOficina> obtenerTodasOficinas() {

        listViewOficina = new ArrayList<ViewOficina>();
        listViewOficina = viewOficinaDAO.buscarTodos();
        return listViewOficina;
    }

    @Override
    public List<RcnDTO> obtenerTodosRcn() {
        List<RcnDTO> listRcnDTO = new ArrayList<RcnDTO>();
        List<Rcn> listRcn = new ArrayList<Rcn>();

        listRcn = rcnDAO.buscarTodosRcn();

        for (Rcn rcn : listRcn) {
            RcnDTO rcnDTO = new RcnDTO();
            rcnDTO.setPrimerNombreInscrito(rcn.getPrimerNombreInscrito());
            rcnDTO.setSegundoNombreInscrito(rcn.getSegundoNombreInscrito());
            rcnDTO.setPrimerApellidoInscrito(rcn.getPrimerApellidoInscrito());
            rcnDTO.setSegundoApellidoInscrito(rcn.getSegundoApellidoInscrito());
            rcnDTO.setFechaNacimientoInscrito(rcn.getFechaNacimientoInscrito());
            listRcnDTO.add(rcnDTO);

        }

        return listRcnDTO;
    }

    /**
     * Metodo que obtiene El NAFS del Inscrito Para un RCN Esta consulta se
     * realiza en la tabla "Rcn" con un estado autorizado Y en las vistas "Vrcn,
     * Vniprcn" en un estodo que contenga la expresion valido Las consulta Estan
     * creadas en los Daos "RcnDao, VniprcnDao VrcnDao"
     * 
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
        
    	Short codDepto = 0;
        List<Rcn> listRcn = new ArrayList<>();
        IRcnDao rcnDAO = new RcnDao();

        List<SircRCNNuip> listVrcn = new ArrayList<>();

        List<SircRCNNip> listVniprcn = new ArrayList<>();

        listRcn = rcnDAO.buscarPorNAFS(apellido1.toUpperCase(), apellido2.toUpperCase(), nombre1.toUpperCase(), nombre2.toUpperCase(), fechaN, codSexo, codOficina, estadoRCN);

        listVrcn = vrcnDao.buscarPorNAFS(apellido1.toUpperCase(), apellido2.toUpperCase(), nombre1.toUpperCase(), nombre2.toUpperCase(), fechaN, codSexo, codOficina);

        listVniprcn = vniprcnDao.buscarPorNAFS(apellido1.toUpperCase(), apellido2.toUpperCase(), nombre1.toUpperCase(), nombre2.toUpperCase(), fechaN, codSexo, codOficina);

        List<RcnDTO> listRcnDTO = new ArrayList<>();

        if ((listRcn != null && listRcn.size() > 0) || (listVrcn != null && listVrcn.size() > 0) || (listVniprcn != null && listVniprcn.size() > 0)) {

            if (listRcn != null && listRcn.size() > 0) {
                for (Rcn rcn : listRcn) {

                    RcnDTO rcnDTO = new RcnDTO();
                    rcnDTO.setSerial(rcn.getSerial());
                    rcnDTO.setFechaInscripcion(rcn.getFechaInscripcion());
                    rcnDTO.setTomo(rcn.getTomo());
                    rcnDTO.setFolio(rcn.getFolio());
                    rcnDTO.setClaseDoc(rcn.getClaseDocIdentidadInscrito().getClaseDoc());
                    rcnDTO.setNumeroDocIdentidadInscrito(rcn.getNumeroDocIdentidadInscrito());
                    rcnDTO.setFechaNacimientoInscrito(rcn.getFechaNacimientoInscrito());
                    rcnDTO.setSexo(rcn.getSexo().getCodSexo());
                    rcnDTO.setTipoEventoRCX(rcn.getTipoEventoRCx().getDescripcion());
                    rcnDTO.setFuente("Sistema Registro Civil Web");

                    if (rcn.getSegundoNombreInscrito() == null || "".equals(rcn.getSegundoNombreInscrito()) || rcn.getSegundoNombreInscrito().equals("")) {
                        rcnDTO.setNombresYApellidos(rcn.getPrimerNombreInscrito() + " " + rcn.getPrimerApellidoInscrito() + " " + rcn.getSegundoApellidoInscrito());
                    } else {
                        rcnDTO.setNombresYApellidos(rcn.getPrimerNombreInscrito() + " " + rcn.getSegundoNombreInscrito() + " " + rcn.getPrimerApellidoInscrito() + " " + rcn.getSegundoApellidoInscrito());
                    }

                    if (rcn.getPaisNacimientoInscrito().getCodPais() != null) {
                        rcnDTO.setDescPais(rcn.getPaisNacimientoInscrito().getDescripcion());
                    }

                    if (rcn.getDeptoNacimientoInscrito().getCodDepto() != null) {
                        rcnDTO.setDescDepto(rcn.getDeptoNacimientoInscrito().getDescripcion());
                    }

                    if (rcn.getMpioNacimientoInscrito().getCodMpio() != null) {
                        rcnDTO.setDescMpio(rcn.getMpioNacimientoInscrito().getDescripcion());
                    }

                    rcnDTO.setLugarDeNacimiento(rcnDTO.getDescPais() + " " + rcnDTO.getDescDepto() + " " + rcnDTO.getDescMpio());

                    listRcnDTO.add(rcnDTO);
                }
            } else if (listVrcn != null && listVrcn.size() > 0) {

                for (SircRCNNuip vrcn : listVrcn) {
                    ViewLugarNacimiento nacimiento = new ViewLugarNacimiento();
                    IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                    RcnDTO rcnDTO = new RcnDTO();
                    rcnDTO.setClaseDoc(vrcn.getClaseDoc()); 
                    rcnDTO.setNumeroDocIdentidadInscrito(vrcn.getNUIPNumerico()); 
                    rcnDTO.setSerial(vrcn.getSerial());
                    rcnDTO.setFechaInscripcion(vrcn.getFechaInscripcion());
                    rcnDTO.setFechaNacimientoInscrito(vrcn.getFechaNacimiento());
                    rcnDTO.setSexo(vrcn.getSexo());
                    rcnDTO.setFuente("Sistema SIRC");

                    if (vrcn.getNombre2() == null || "".equals(vrcn.getNombre2()) || vrcn.getNombre2().equals("")) {
                        rcnDTO.setNombresYApellidos(vrcn.getNombre1() + " " + vrcn.getApellido1() + " " + vrcn.getApellido2());
                    } else {
                        rcnDTO.setNombresYApellidos(vrcn.getNombre1() + " " + vrcn.getNombre2() + " " + vrcn.getApellido1() + " " + vrcn.getApellido2());
                    }

                    codDepto = (Short) vrcn.getDeptoNacimiento();
                    nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vrcn.getPaisNacimiento(), codDepto, vrcn.getMpioNacimiento());

                    if (nacimiento == null) {
                        nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vrcn.getPaisNacimiento(), codDepto, vrcn.getMpioNacimiento());
                    }

                    if (nacimiento != null && nacimiento.getDescPais() != null) {
                        rcnDTO.setDescPais(nacimiento.getDescPais());
                    }

                    if (nacimiento != null && nacimiento.getDescDepto() != null) {
                        rcnDTO.setDescDepto(nacimiento.getDescDepto());
                    }

                    if (nacimiento != null && nacimiento.getDescMpio() != null) {
                        rcnDTO.setDescMpio(nacimiento.getDescMpio());
                    }

                    rcnDTO.setLugarDeNacimiento(rcnDTO.getDescPais() + " " + rcnDTO.getDescDepto() + " " + rcnDTO.getDescMpio());

                    listRcnDTO.add(rcnDTO);

                }

            } else if (listVniprcn != null && listVniprcn.size() > 0) {

                for (SircRCNNip vniprcn : listVniprcn) {
                    IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                    RcnDTO rcnDTO = new RcnDTO();
                    ViewLugarNacimiento nacimiento = new ViewLugarNacimiento();
                    rcnDTO.setClaseDoc(vniprcn.getClaseDoc()); 
                    rcnDTO.setNumeroDocIdentidadInscrito(vniprcn.getNumDoc()); 
                    rcnDTO.setSerial(vniprcn.getSerial());
                    rcnDTO.setFechaInscripcion(vniprcn.getFechaInscripcion());
                    rcnDTO.setFechaNacimientoInscrito(vniprcn.getFechaNacimiento());
                    rcnDTO.setSexo(vniprcn.getSexo());
                    rcnDTO.setFuente("Sistema SIRC");

                    if (vniprcn.getNombre2() == null || "".equals(vniprcn.getNombre2()) || vniprcn.getNombre2().equals("")) {
                        rcnDTO.setNombresYApellidos(vniprcn.getNombre1() + "  " + vniprcn.getApellido1() + " " + vniprcn.getApellido2());
                    } else {
                        rcnDTO.setNombresYApellidos(vniprcn.getNombre1() + " " + vniprcn.getNombre2() + "  " + vniprcn.getApellido1() + " " + vniprcn.getApellido2());
                    }

                    codDepto = (Short) vniprcn.getDeptoNacimiento();

                    nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vniprcn.getPaisNacimiento(), codDepto, vniprcn.getMpioNacimiento());
                    if (nacimiento == null) {
                        nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vniprcn.getPaisNacimiento(), codDepto, vniprcn.getMpioNacimiento());
                    }
                    if (nacimiento != null && nacimiento.getDescPais() != null) {
                        rcnDTO.setDescPais(nacimiento.getDescPais());
                    }

                    if (nacimiento != null && nacimiento.getDescDepto() != null) {
                        rcnDTO.setDescDepto(nacimiento.getDescDepto());
                    }

                    if (nacimiento != null && nacimiento.getDescMpio() != null) {
                        rcnDTO.setDescMpio(nacimiento.getDescMpio());
                    }

                    rcnDTO.setLugarDeNacimiento(rcnDTO.getDescPais() + " " + rcnDTO.getDescDepto() + " " + rcnDTO.getDescMpio());

                    listRcnDTO.add(rcnDTO);
                }
            }

        } else {
            listRcnDTO = null;
        }

        return listRcnDTO;
    }

    /**
     * Metodo que compara si la oficina seleccionada ha sido Modificada
     *
     */
    @Override
    public Oficina compararOficinasPorId(String codOficina) {

        oficina = new Oficina();
        ViewLugarNacimiento nacimiento = new ViewLugarNacimiento();
        oficinaAntiguo = new Oficinaantiguo();
        try {
            oficinaAntiguo = oficinaAntiguaDAO.buscarOficinaAntiguaPorIds(codOficina);
            if (oficinaAntiguo != null && !oficinaAntiguo.equals("")) {

                oficina = oficinaDAO.obtenerOficinaporId(oficinaAntiguo.getCodOficinaE());
                nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(oficina.getPais().getCodPais(), oficina.getDepto().getCodDepto(), oficina.getMpio());
                oficina.setMpioDescripcion(nacimiento.getDescMpio());
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return oficina;

    }

    @Override
    public Oficina obtenerOficinaPorId(String codOficina) {

        oficina = new Oficina();
        ViewLugarNacimiento nacimiento = new ViewLugarNacimiento();
        oficinaAntiguo = new Oficinaantiguo();
        try {

            oficina = oficinaDAO.obtenerOficinaporId(codOficina);
            nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(oficina.getPais().getCodPais(), oficina.getDepto().getCodDepto(), oficina.getMpio());
            oficina.setMpioDescripcion(nacimiento.getDescMpio());

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return oficina;

    }

    /**
     * Metodo que valida la existencia del inscrito por medio de su Numero de
     * documento y un estado autorizado 'AU'
	 *
     */
    @Override
    public RcnDTO validarExistenciaDeUnInscrito(String nuip) {
        RcnDTO rcnDTO = new RcnDTO();
        List<Rcn> rcn = null;
        rcn = new ArrayList<Rcn>();

        List<SircRCNNuip> listVrcnNumerico = new ArrayList<SircRCNNuip>();
        List<SircRCNNuip> listvrcnAlfanumerico = new ArrayList<SircRCNNuip>();
        
        List<SircRCNNip> vniprcn = null;
        vniprcn = new ArrayList<SircRCNNip>();
        try {
            rcn = rcnDAO.validarExistenciaDeUnInscrito(nuip);
            listVrcnNumerico = vrcnDao.validarExistenciaDeUnInscrito(nuip);
            vniprcn = vniprcnDao.validarExistenciaDeUnInscrito(nuip);

            if (rcn != null && rcn.size() > 0) {
                rcnDTO.setNumeroDocIdentidadInscrito(nuip);
                
            } else if ( listVrcnNumerico != null &&  listVrcnNumerico.size() > 0) {
                rcnDTO.setNumeroDocIdentidadInscrito(nuip);
                
            } else if ( listvrcnAlfanumerico != null &&  listvrcnAlfanumerico.size() > 0) {
                rcnDTO.setNumeroDocIdentidadInscrito(nuip);

            } else if (vniprcn != null && vniprcn.size() > 0) {
                rcnDTO.setNumeroDocIdentidadInscrito(nuip);
            } else {
                rcnDTO = null;
            }

        } catch (Exception e) {
            Logger.getLogger(ManejadorPostGrabacionExpedicionRCN.class.getName()).log(Level.SEVERE,
                    null, e);
        }

        return rcnDTO;
    }

    @Override
    public RcnDTO validarExistenciaDeUnInscritoAlfaNumerico(String nuip) {
        RcnDTO rcnDTO = new RcnDTO();
        List<Rcn> rcn = null;
        rcn = new ArrayList<Rcn>();

        List<SircRCNNuip> vrcn = null;
        vrcn = new ArrayList<SircRCNNuip>();

        List<SircRCNNip> vniprcn = null;
        vniprcn = new ArrayList<SircRCNNip>();
        try {
            rcn = rcnDAO.validarExistenciaDeUnInscrito(nuip);
            vrcn = vrcnDao.validarExistenciaDeUnInscritoAlfaNumerico(nuip);
            vniprcn = vniprcnDao.validarExistenciaDeUnInscrito(nuip);

            if (rcn != null && rcn.size() > 0) {

                rcnDTO.setNumeroDocIdentidadInscrito(nuip);
            } else if (vrcn != null && vrcn.size() > 0) {
                rcnDTO.setNumeroDocIdentidadInscrito(nuip);

            } else if (vniprcn != null && vniprcn.size() > 0) {
                rcnDTO.setNumeroDocIdentidadInscrito(nuip);
            } else {
                rcnDTO = null;
            }

        } catch (Exception e) {
            Logger.getLogger(ManejadorPostGrabacionExpedicionRCN.class.getName()).log(Level.SEVERE,
                    null, e);
        }

        return rcnDTO;
    }

    @Override
    public ObservacionesDTO obtenerObservcionesPorId(Integer codObservacion) {
        ObservacionesDTO observacionesDTO = new ObservacionesDTO();
        Observaciones observaciones = new Observaciones();

        try {
            observaciones = observacionesDao.obtenerObservacionesPorId(codObservacion);
            if (observaciones != null && observaciones.getCodObservacion() != null) {
                observacionesDTO.setCodigoObservacion(observaciones.getCodObservacion());
                observacionesDTO.setDescrObservacion(observaciones.getDescrObservacion());

            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return observacionesDTO;
    }

    /**
     * Metodo que valida si ya exite un Registro expedido por medio del Serial y
     * la fecha de Inscripcion, esta consulta la realiza en la tabla Rcn La
     * consulta esta creada el el Dao RcnDao
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se depreca el método ya que la clase que lo usa: PostGrabacionRCNBeans esta
     * deprecada</li>
     * </ul>
     * <p>José Polo - 2017-11-09.</p>
     */
    @Deprecated
    @Override
    public List<RcnDTO> validarRegistroExpedido(String serial, Date fechaInscripcion, String numeroDocIdentidadInscrito) {
        Short codDepto = 0;
        List<Rcn> listRcn = new ArrayList<Rcn>();

        List<RcnDTO> listRcnDTO = new ArrayList<RcnDTO>();
        IRcnDao rcnDao = new RcnDao();
        List<SircRCNNuip> listVrcn = new ArrayList<SircRCNNuip>();
        
        List<SircRCNNuip> listVrcnNuipAlfaNumerico = new ArrayList<SircRCNNuip>();

        List<SircRCNNip> listVniprcn = new ArrayList<SircRCNNip>();;

        listRcn = rcnDao.validarRegistroExpedido(serial, fechaInscripcion, numeroDocIdentidadInscrito);

        listVrcn = vrcnDao.validarRegistroExpedidoNuipNumerico(getSerialSIRC(serial), fechaInscripcion, numeroDocIdentidadInscrito);
        
        listVrcnNuipAlfaNumerico = vrcnDao.validarRegistroExpedidoNuipAlfaNumerico(getSerialSIRC(serial), fechaInscripcion, numeroDocIdentidadInscrito);

        listVniprcn = vniprcnDao.validarRegistroExpedido(getSerialSIRC(serial), fechaInscripcion, numeroDocIdentidadInscrito);

        try {
            if ((listRcn != null && listRcn.size() > 0) || (listVrcn != null && listVrcn.size() > 0) || (listVrcnNuipAlfaNumerico != null && listVrcnNuipAlfaNumerico.size() > 0)
            		|| (listVniprcn != null && listVniprcn.size() > 0)) {
                if (listRcn != null && listRcn.size() > 0) {

                    for (Rcn rcn : listRcn) {
                        RcnDTO rcnDTO = new RcnDTO();
                        rcnDTO.setIdRCN(rcn.getIdRCN());
                        rcnDTO.setTomo(rcn.getTomo());
                        rcnDTO.setFolio(rcn.getFolio());
                        rcnDTO.setSerial(rcn.getSerial());
                        rcnDTO.setClaseDoc(rcn.getClaseDocIdentidadInscrito().getClaseDoc());
                        rcnDTO.setNumeroDocIdentidadInscrito(rcn.getNumeroDocIdentidadInscrito());
                        rcnDTO.setFechaInscripcion(rcn.getFechaInscripcion());
                        rcnDTO.setFechaNacimientoInscrito(rcn.getFechaNacimientoInscrito());
                        rcnDTO.setDescripcionOficina(rcn.getCodOficina().getDescripcion());
                        rcnDTO.setSexo(rcn.getSexo().getCodSexo());
                        rcnDTO.setFuente("Sistema Registro Civil Web");

                        if (rcn.getSegundoNombreInscrito() == null || rcn.getSegundoNombreInscrito() == "" || rcn.getSegundoNombreInscrito().equals("")) {
                            rcnDTO.setNombresYApellidos(rcn.getPrimerNombreInscrito() + " " + rcn.getPrimerApellidoInscrito() + "  " + rcn.getSegundoApellidoInscrito());
                        } else {
                            rcnDTO.setNombresYApellidos(rcn.getPrimerNombreInscrito() + " " + rcn.getSegundoNombreInscrito() + "  " + rcn.getPrimerApellidoInscrito() + "  " + rcn.getSegundoApellidoInscrito());
                        }

                        if (rcn.getPaisNacimientoInscrito().getCodPais() != null) {
                            rcnDTO.setDescPais(rcn.getPaisNacimientoInscrito().getDescripcion());
                        }

                        if (rcn.getDeptoNacimientoInscrito().getCodDepto() != null) {
                            rcnDTO.setDescDepto(rcn.getDeptoNacimientoInscrito().getDescripcion());
                        }

                        if (rcn.getMpioNacimientoInscrito().getCodMpio() != null) {
                            rcnDTO.setDescMpio(rcn.getMpioNacimientoInscrito().getDescripcion());
                        }

                        rcnDTO.setLugarDeNacimiento(rcnDTO.getDescPais() + " " + rcnDTO.getDescDepto() + " " + rcnDTO.getDescMpio());

                        listRcnDTO.add(rcnDTO);
                    }

                } else if (listVrcn != null && listVrcn.size() > 0) {

                    for (SircRCNNuip vrcn : listVrcn) {
                        IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                        ViewLugarNacimiento nacimiento = new ViewLugarNacimiento();
                        Oficina oficina = new Oficina();
                        RcnDTO rcnDTO = new RcnDTO();
                        rcnDTO.setSerial(vrcn.getSerial());
                        rcnDTO.setClaseDoc(vrcn.getClaseDoc()); 
                        rcnDTO.setNumeroDocIdentidadInscrito(vrcn.getNumDoc());
                        rcnDTO.setFechaInscripcion(vrcn.getFechaInscripcion());
                        rcnDTO.setFechaNacimientoInscrito(vrcn.getFechaNacimiento());
                        rcnDTO.setSexo(vrcn.getSexo());
                        rcnDTO.setFuente("Sistema SIRC");

                        if (vrcn.getNombre2() == null || vrcn.getNombre2() == "" || vrcn.getNombre2().equals("")) {
                            rcnDTO.setNombresYApellidos(vrcn.getNombre1() + " " + vrcn.getApellido1() + " " + vrcn.getApellido2());

                        } else {
                            rcnDTO.setNombresYApellidos(vrcn.getNombre1() + " " + vrcn.getNombre2() + " " + vrcn.getApellido1() + " - " + vrcn.getApellido2());
                        }

                        oficina = oficinaDAO.obtenerOficinaporId(vrcn.getCodOficina());

                        if (oficina != null && oficina.getCodOficina() != null) {
                            rcnDTO.setDescripcionOficina(oficina.getDescripcion());
                        }
                        codDepto = (Short) vrcn.getDeptoNacimiento();
                        nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vrcn.getPaisNacimiento(), codDepto, vrcn.getMpioNacimiento());

                        if (nacimiento == null) {
                            nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vrcn.getPaisNacimiento(), codDepto, vrcn.getMpioNacimiento());
                        }
                        if (nacimiento != null && nacimiento.getCodPais() != null) {
                            rcnDTO.setDescPais(nacimiento.getDescPais());
                        }

                        if (nacimiento != null && nacimiento.getCodDepto() != null) {
                            rcnDTO.setDescDepto(nacimiento.getDescDepto());
                        }

                        if (nacimiento != null && nacimiento.getDescMpio() != null) {
                            rcnDTO.setDescMpio(nacimiento.getDescMpio());
                        }

                        rcnDTO.setLugarDeNacimiento(rcnDTO.getDescPais() + " " + rcnDTO.getDescDepto() + " " + rcnDTO.getDescMpio());

                        listRcnDTO.add(rcnDTO);
                    }
                    
                    
                } else if (listVrcnNuipAlfaNumerico != null && listVrcnNuipAlfaNumerico.size() > 0) {

                    for (SircRCNNuip vrcn : listVrcnNuipAlfaNumerico) {
                        IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                        ViewLugarNacimiento nacimiento = new ViewLugarNacimiento();
                        Oficina oficina = new Oficina();
                        RcnDTO rcnDTO = new RcnDTO();
                        rcnDTO.setSerial(vrcn.getSerial());
                        rcnDTO.setClaseDoc(vrcn.getClaseDoc()); 
                        rcnDTO.setNumeroDocIdentidadInscrito(vrcn.getNumDoc());
                        rcnDTO.setFechaInscripcion(vrcn.getFechaInscripcion());
                        rcnDTO.setFechaNacimientoInscrito(vrcn.getFechaNacimiento());
                        rcnDTO.setSexo(vrcn.getSexo());
                        rcnDTO.setFuente("Sistema SIRC");

                        if (vrcn.getNombre2() == null || vrcn.getNombre2() == "" || vrcn.getNombre2().equals("")) {
                            rcnDTO.setNombresYApellidos(vrcn.getNombre1() + " " + vrcn.getApellido1() + " " + vrcn.getApellido2());

                        } else {
                            rcnDTO.setNombresYApellidos(vrcn.getNombre1() + " " + vrcn.getNombre2() + " " + vrcn.getApellido1() + " - " + vrcn.getApellido2());
                        }

                        oficina = oficinaDAO.obtenerOficinaporId(vrcn.getCodOficina());

                        if (oficina != null && oficina.getCodOficina() != null) {
                            rcnDTO.setDescripcionOficina(oficina.getDescripcion());
                        }
                        codDepto = (Short) vrcn.getDeptoNacimiento();
                        nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vrcn.getPaisNacimiento(), codDepto, vrcn.getMpioNacimiento());

                        if (nacimiento == null) {
                            nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vrcn.getPaisNacimiento(), codDepto, vrcn.getMpioNacimiento());
                        }
                        if (nacimiento != null && nacimiento.getCodPais() != null) {
                            rcnDTO.setDescPais(nacimiento.getDescPais());
                        }

                        if (nacimiento != null && nacimiento.getCodDepto() != null) {
                            rcnDTO.setDescDepto(nacimiento.getDescDepto());
                        }

                        if (nacimiento != null && nacimiento.getDescMpio() != null) {
                            rcnDTO.setDescMpio(nacimiento.getDescMpio());
                        }

                        rcnDTO.setLugarDeNacimiento(rcnDTO.getDescPais() + " " + rcnDTO.getDescDepto() + " " + rcnDTO.getDescMpio());

                        listRcnDTO.add(rcnDTO);
                    }
                    
                } else if (listVniprcn != null && listVniprcn.size() > 0) {

                    for (SircRCNNip vniprcn : listVniprcn) {
                        IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
                        RcnDTO rcnDTO = new RcnDTO();
                        Oficina oficina = new Oficina();
                        ViewLugarNacimiento nacimiento = new ViewLugarNacimiento();
                        rcnDTO.setSerial(vniprcn.getSerial());
                        rcnDTO.setClaseDoc(vniprcn.getClaseDoc()); 
                        rcnDTO.setFechaInscripcion(vniprcn.getFechaInscripcion());
                        rcnDTO.setNumeroDocIdentidadInscrito(vniprcn.getNumDoc());
                        rcnDTO.setFechaNacimientoInscrito(vniprcn.getFechaNacimiento());
                        rcnDTO.setSexo(vniprcn.getSexo());
                        rcnDTO.setFuente("Sistema SIRC");

                        if (vniprcn.getNombre2() == null || vniprcn.getNombre2() == "" || vniprcn.getNombre2().equals("")) {
                            rcnDTO.setNombresYApellidos(vniprcn.getNombre1() + " - " + vniprcn.getApellido1() + " - " + vniprcn.getApellido2());
                        } else {
                            rcnDTO.setNombresYApellidos(vniprcn.getNombre1() + " - " + vniprcn.getNombre2() + " - " + vniprcn.getApellido1() + " - " + vniprcn.getApellido2());
                        }

                        oficina = oficinaDAO.obtenerOficinaporId(vniprcn.getCodOficina());
                        if (oficina != null && oficina.getCodOficina() != null) {
                            rcnDTO.setDescripcionOficina(oficina.getDescripcion());
                        }

                        codDepto = (Short) vniprcn.getDeptoNacimiento();
                        nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoMpio(vniprcn.getPaisNacimiento(), codDepto, vniprcn.getMpioNacimiento());
                        if (nacimiento == null) {
                            nacimiento = lugarNacimientoDao.obtenerLugardeNacimientoCodMpio(vniprcn.getPaisNacimiento(), codDepto, vniprcn.getMpioNacimiento());
                        }
                        if (nacimiento != null && nacimiento.getCodPais() != null) {
                            rcnDTO.setDescPais(nacimiento.getDescPais());
                        }

                        if (nacimiento != null && nacimiento.getCodDepto() != null) {
                            rcnDTO.setDescDepto(nacimiento.getDescDepto());
                        }

                        if (nacimiento != null && nacimiento.getDescMpio() != null) {
                            rcnDTO.setDescMpio(nacimiento.getDescMpio());
                        }

                        rcnDTO.setLugarDeNacimiento(rcnDTO.getDescPais() + " " + rcnDTO.getDescDepto() + " " + rcnDTO.getDescMpio());

                        listRcnDTO.add(rcnDTO);
                    
                    }
                }

            } else {
                listRcnDTO = null;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return listRcnDTO;
    }

    /**
     * Metodo que consulta si existe un implicado en la tabla RCN por su NUIP Se
     * verifica la calse del documento del Implicado Si el tipo de documento es
     * "RC" Consulto las vistas VRC y VRCM Busco su numero de documento y un
     * estado con expresion Valido sí se encuentra el documento, muestro en
     * pantalla los datos correspondientes del NAFS.
     *
     *
     */
    @Override
    public RcnDTO buscarImplicadoMadre(String nuip, String estado) {

        RcnDTO rcnDTOS = new RcnDTO();
        List<Rcn> listRcnImplicados = null;
        listRcnImplicados = new ArrayList<Rcn>();

        List<SircRCNNuip> listVrcnImplicados = null;
        listVrcnImplicados = new ArrayList<SircRCNNuip>();

        List<SircRCNNip> listVniprcnImplicado = null;
        listVniprcnImplicado = new ArrayList< SircRCNNip>();
        try {
            listRcnImplicados = rcnDAO.buscarImplicadoMadre(nuip, estado);

            listVrcnImplicados = vrcnDao.buscarPorImplicadoMadre(nuip);
            listVniprcnImplicado = vniprcnDao.buscarPorImplicadoMadre(nuip);

            if (listRcnImplicados != null && listRcnImplicados.size() > 0) {

                for (Rcn rcnImplicados : listRcnImplicados) {
                    RcnDTO rcnDTO = new RcnDTO();
                    rcnDTO.setNumDocIdentidadMadre(nuip);
                    rcnDTO.setPrimerApellidoMadre(rcnImplicados.getPrimerApellidoInscrito());
                    rcnDTO.setSegundoApellidoMadre(rcnImplicados.getSegundoApellidoInscrito());
                    rcnDTO.setPrimerNombreMadre(rcnImplicados.getPrimerNombreInscrito());
                    rcnDTO.setSegundoNombreMadre(rcnImplicados.getSegundoNombreInscrito());
                    rcnDTO.setSexo(rcnImplicados.getSexo().getCodSexo());  
                    rcnDTO.setCodPaisPrimerNacionalidad(rcnImplicados.getPrimeraNacionalidadInscrito().getCodPais());
                    rcnDTOS = rcnDTO;
                }
            } else if (listVrcnImplicados != null && listVrcnImplicados.size() > 0) {
                for (SircRCNNuip vrcnImplicados : listVrcnImplicados) {
                    RcnDTO rcnDTO = new RcnDTO();
                    rcnDTO.setNumDocIdentidadMadre(nuip);
                    rcnDTO.setPrimerApellidoMadre(vrcnImplicados.getApellido1());
                    rcnDTO.setSegundoApellidoMadre(vrcnImplicados.getApellido2());
                    rcnDTO.setPrimerNombreMadre(vrcnImplicados.getNombre1());
                    rcnDTO.setSegundoNombreMadre(vrcnImplicados.getNombre2());
                    rcnDTO.setSexo(vrcnImplicados.getSexo());
                    rcnDTO.setCodPaisPrimerNacionalidad(vrcnImplicados.getPrimeraNacionalidadInscrito());
                    rcnDTOS = rcnDTO;
                }
            } else if (listVniprcnImplicado != null && listVniprcnImplicado.size() > 0) {
                for (SircRCNNip vniprcnImplicado : listVniprcnImplicado) {
                    RcnDTO rcnDTO = new RcnDTO();
                    rcnDTO.setNumDocIdentidadMadre(nuip);
                    rcnDTO.setPrimerApellidoMadre(vniprcnImplicado.getApellido1());
                    rcnDTO.setSegundoApellidoMadre(vniprcnImplicado.getApellido2());
                    rcnDTO.setPrimerNombreMadre(vniprcnImplicado.getNombre1());
                    rcnDTO.setSegundoNombreMadre(vniprcnImplicado.getNombre2());
                    rcnDTO.setSexo(vniprcnImplicado.getSexo());
                    rcnDTO.setCodPaisPrimerNacionalidad(vniprcnImplicado.getPrimeraNacionalidadInscrito());
                    rcnDTOS = rcnDTO;
                }
            } else {
                rcnDTOS = null;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return rcnDTOS;
    }

    @Override
    public RcnDTO buscarImplicadoPadre(String nuip, String estado) {

        RcnDTO rcnDTOS = new RcnDTO();

        List<Rcn> listRcnImplicados = null;
        listRcnImplicados = new ArrayList<Rcn>();

        List<SircRCNNuip> listVrcnImplicados = null;
        listVrcnImplicados = new ArrayList<SircRCNNuip>();

        List<SircRCNNip> listVniprcnImplicado = null;
        listVniprcnImplicado = new ArrayList< SircRCNNip>();
        try {
            listRcnImplicados = rcnDAO.buscarImplicadoPadre(nuip, estado);
            listVrcnImplicados = vrcnDao.buscarPorImplicadoPadre(nuip);
            listVniprcnImplicado = vniprcnDao.buscarPorImplicadoPadre(nuip);

            if (listRcnImplicados != null && listRcnImplicados.size() > 0) {
                for (Rcn rcnImplicados : listRcnImplicados) {
                    RcnDTO rcnDTO = new RcnDTO();
                    rcnDTO.setNumeroDocIdentidadPadre(nuip);
                    rcnDTO.setPrimerApellidoPadre(rcnImplicados.getPrimerApellidoInscrito());
                    rcnDTO.setSegundoApellidoPadre(rcnImplicados.getSegundoApellidoInscrito());
                    rcnDTO.setPrimerNombrePadre(rcnImplicados.getPrimerNombreInscrito());
                    rcnDTO.setSegundoNombrePadre(rcnImplicados.getSegundoNombreInscrito());
                    rcnDTO.setSexo(rcnImplicados.getSexo().getCodSexo());   
                    rcnDTO.setCodPaisPrimerNacionalidad(rcnImplicados.getPrimeraNacionalidadInscrito().getCodPais());
                    rcnDTOS = rcnDTO;
                }
            } else if (listVrcnImplicados != null && listVrcnImplicados.size() > 0) {
                for (SircRCNNuip vrcnImplicados : listVrcnImplicados) {
                    RcnDTO rcnDTO = new RcnDTO();
                    rcnDTO.setNumeroDocIdentidadPadre(nuip);
                    rcnDTO.setPrimerApellidoPadre(vrcnImplicados.getApellido1());
                    rcnDTO.setSegundoApellidoPadre(vrcnImplicados.getApellido2());
                    rcnDTO.setPrimerNombrePadre(vrcnImplicados.getNombre1());
                    rcnDTO.setSegundoNombrePadre(vrcnImplicados.getNombre2());
                    rcnDTO.setCodPaisPrimerNacionalidad(vrcnImplicados.getPrimeraNacionalidadInscrito());
                    rcnDTO.setSexo(vrcnImplicados.getSexo());
                    rcnDTOS = rcnDTO;
                }
            } else if (listVniprcnImplicado != null && listVniprcnImplicado.size() > 0) {
                for (SircRCNNip vniprcnImplicado : listVniprcnImplicado) {
                    RcnDTO rcnDTO = new RcnDTO();
                    rcnDTO.setNumeroDocIdentidadPadre(nuip);
                    rcnDTO.setPrimerApellidoPadre(vniprcnImplicado.getApellido1());
                    rcnDTO.setSegundoApellidoPadre(vniprcnImplicado.getApellido2());
                    rcnDTO.setPrimerNombrePadre(vniprcnImplicado.getNombre1());
                    rcnDTO.setSegundoNombrePadre(vniprcnImplicado.getNombre2());
                    rcnDTO.setSexo(vniprcnImplicado.getSexo());
                    rcnDTO.setCodPaisPrimerNacionalidad(vniprcnImplicado.getPrimeraNacionalidadInscrito());
                    rcnDTOS = rcnDTO;
                }
            } else {
                rcnDTOS = null;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return rcnDTOS;
    }

    @Override
    public RcnDTO buscarImplicadoInscrito(String nuip) {

        RcnDTO rcnDTOS = new RcnDTO();

        List<Rcn> listRcnImplicados = null;
        listRcnImplicados = new ArrayList<Rcn>();

        List<SircRCNNuip> listVrcnImplicados = null;
        listVrcnImplicados = new ArrayList<SircRCNNuip>();
        
        List<SircRCNNuip> listVrcnAlfaNumerico = new ArrayList<SircRCNNuip>();


        List<SircRCNNip> listVniprcnImplicado = null;
        listVniprcnImplicado = new ArrayList< SircRCNNip>();
        try {
            listRcnImplicados = rcnDAO.validarExistenciaDeUnInscrito(nuip);

            listVrcnImplicados = vrcnDao.validarExistenciaDeUnInscrito(nuip);
            
            listVrcnAlfaNumerico = vrcnDao.validarExistenciaDeUnInscritoAlfaNumerico(nuip);

            listVniprcnImplicado = vniprcnDao.validarExistenciaDeUnInscrito(nuip);

            
        if((listRcnImplicados != null && listRcnImplicados.size() > 0)
        		||(listVrcnImplicados != null && listVrcnImplicados.size() > 0)
        		||(listVrcnAlfaNumerico!=null && listVrcnAlfaNumerico.size()>0)
        		||(listVniprcnImplicado != null && listVniprcnImplicado.size() > 0)) {
        	
            if (listRcnImplicados != null && listRcnImplicados.size() > 0) {
                for (Rcn rcnImplicados : listRcnImplicados) {
                    RcnDTO rcnDTO = new RcnDTO();
                    rcnDTO.setNumeroDocIdentidadInscrito(nuip);
                    rcnDTO.setPrimerApellidoInscrito(rcnImplicados.getPrimerApellidoInscrito());
                    rcnDTO.setSegundoApellidoInscrito(rcnImplicados.getSegundoApellidoInscrito());
                    rcnDTO.setPrimerNombreInscrito(rcnImplicados.getPrimerNombreInscrito());
                    rcnDTO.setSegundoNombreInscrito(rcnImplicados.getSegundoNombreInscrito());
                    rcnDTO.setFechaNacimientoInscrito(rcnImplicados.getFechaNacimientoInscrito());
                    rcnDTO.setFechaInscripcion(rcnImplicados.getFechaInscripcion());
                    rcnDTO.setCodPais(rcnImplicados.getPaisNacimientoInscrito().getCodPais());
                    rcnDTO.setCodPaisPrimerNacionalidad(rcnImplicados.getPrimeraNacionalidadInscrito().getCodPais());
                    rcnDTO.setGrupoSanguineo(rcnImplicados.getGrupoSang().getGrupoSangPK().getGrupoSang());
                    rcnDTO.setFactorRh(rcnImplicados.getGrupoSang().getGrupoSangPK().getFactorRh());
                    rcnDTOS = rcnDTO;
                }
            } else if (listVrcnImplicados != null && listVrcnImplicados.size() > 0) {
                for (SircRCNNuip vrcnImplicados : listVrcnImplicados) {
                    RcnDTO rcnDTO = new RcnDTO();
                    rcnDTO.setNumeroDocIdentidadInscrito(nuip);
                    rcnDTO.setPrimerApellidoInscrito(vrcnImplicados.getApellido1());
                    rcnDTO.setSegundoApellidoInscrito(vrcnImplicados.getApellido2());
                    rcnDTO.setPrimerNombreInscrito(vrcnImplicados.getNombre1());
                    rcnDTO.setSegundoNombreInscrito(vrcnImplicados.getNombre2());
                    rcnDTOS = rcnDTO;
                }
                
            } else if (listVrcnAlfaNumerico != null && listVrcnAlfaNumerico.size() > 0) {
                for (SircRCNNuip  vrcnImplicados : listVrcnAlfaNumerico) {
                    RcnDTO rcnDTO = new RcnDTO();
                    rcnDTO.setNumeroDocIdentidadInscrito(nuip);
                    rcnDTO.setPrimerApellidoInscrito(vrcnImplicados.getApellido1());
                    rcnDTO.setSegundoApellidoInscrito(vrcnImplicados.getApellido2());
                    rcnDTO.setPrimerNombreInscrito(vrcnImplicados.getNombre1());
                    rcnDTO.setSegundoNombreInscrito(vrcnImplicados.getNombre2());
                    rcnDTOS = rcnDTO;
                }
                
            } else if (listVniprcnImplicado != null && listVniprcnImplicado.size() > 0) {
                for (SircRCNNip vniprcnImplicado : listVniprcnImplicado) {
                    RcnDTO rcnDTO = new RcnDTO();
                    rcnDTO.setNumeroDocIdentidadInscrito(nuip);
                    rcnDTO.setPrimerApellidoInscrito(vniprcnImplicado.getApellido1());
                    rcnDTO.setSegundoApellidoInscrito(vniprcnImplicado.getApellido2());
                    rcnDTO.setPrimerNombreInscrito(vniprcnImplicado.getNombre1());
                    rcnDTO.setSegundoNombreInscrito(vniprcnImplicado.getNombre2());
                    rcnDTOS = rcnDTO;
                }
            } else {
                rcnDTOS = null;
            }
            
        }else{
        	rcnDTOS = null;
        }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return rcnDTOS;
    }

    /**
     * Se obtine la lista del tipo de documento del padre que aplicada para RCN,
     * por medio de los parametros
     *
     * @param tipoRC(RCN)
     * @param codImplicados(EP)
     * @param codTipoEventoRCx(PI)
     * @param aplica(true) este query se obtiene del Dao TipoDocRCXDao invocando el
     * emtodo buscarTipoDocumentoPadreRCN el cual consulta la tabla TipoDocRCc
     * @return 
     */
    @Override
    public List<TipoDocRCxDTO> buscarTipoDocumentoPadreRCN(String tipoRC,
            String codImplicados, String codTipoEventoRCx, boolean aplica) {

        List<TipoDocRCx> listTipoDocRCx = new ArrayList<TipoDocRCx>();
        ITipoDocRCxDao tipoDocRCXDao = new TipoDocRCxDao();
        listTipoDocRCxDTO = new ArrayList<TipoDocRCxDTO>();

        try {
            listTipoDocRCx = tipoDocRCXDao.buscarTipoDocumentoPadreRCN(tipoRC, codImplicados, codTipoEventoRCx, aplica);

            for (TipoDocRCx tipoDoc : listTipoDocRCx) {
                TipoDocRCxDTO tipoDocRCxDTO = new TipoDocRCxDTO();
                tipoDocRCxDTO.setIdTipoDocRCx(tipoDoc.getIdTipoDocRCx());
                tipoDocRCxDTO.setTipoDoc(tipoDoc.getTipoDoc().getClaseDoc());
                tipoDocRCxDTO.setTipoEventoRCx(tipoDoc.getTipoEventoRCx().getCodTipoEventoRCx());
                tipoDocRCxDTO.setImplicado(tipoDoc.getImplicado().getCodImplicados());
                tipoDocRCxDTO.setAplica(tipoDoc.getAplica());
                tipoDocRCxDTO.setDescripcion(tipoDoc.getTipoDoc().getDescripcion());
                listTipoDocRCxDTO.add(tipoDocRCxDTO);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return listTipoDocRCxDTO;
    }

    /**
     * Se Consulta el tipo de documento del Declarante que aplicada para RCN,
     * por medio de los parametros
     *
     * @param tipoRC (RCN)
     * @param codImplicados (DE)
     * @param codTipoEventoRCx (PI)
     * @param aplica(true) este query se obtiene del Dao TipoDocRCXDao el cual
     * consulta la tabla TipoDocRCc
     * @return 
     */
    @Override
    public List<TipoDocRCxDTO> buscarTipoDocumentoInscritoRCN(String tipoRC,
            String codImplicados, String codTipoEventoRCx, boolean aplica) {

        List<TipoDocRCx> listTipoDocRCx = new ArrayList<TipoDocRCx>();
        ITipoDocRCxDao tipoDocRCXDao = new TipoDocRCxDao();
        listTipoDocRCxDTO = new ArrayList<TipoDocRCxDTO>();

        try {
            listTipoDocRCx = tipoDocRCXDao.buscarTipoDocumentoInscritoRCN(tipoRC, codImplicados, codTipoEventoRCx, aplica);

            for (TipoDocRCx tipoDoc : listTipoDocRCx) {
                TipoDocRCxDTO tipoDocRCxDTO = new TipoDocRCxDTO();
                tipoDocRCxDTO.setIdTipoDocRCx(tipoDoc.getIdTipoDocRCx());
                tipoDocRCxDTO.setTipoDoc(tipoDoc.getTipoDoc().getClaseDoc());
                tipoDocRCxDTO.setTipoEventoRCx(tipoDoc.getTipoEventoRCx().getCodTipoEventoRCx());
                tipoDocRCxDTO.setImplicado(tipoDoc.getImplicado().getCodImplicados());
                tipoDocRCxDTO.setAplica(tipoDoc.getAplica());
                tipoDocRCxDTO.setDescripcion(tipoDoc.getTipoDoc().getDescripcion());
                listTipoDocRCxDTO.add(tipoDocRCxDTO);
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return listTipoDocRCxDTO;
    }

    /**
     * Se obtine la lista del tipo de documento del padre que aplicada para RCN,
     * por medio de los parametros
     *
     * @param tipoRC(RCN)
     * @param codImplicados(ED)
     * @param codTipoEventoRCx(PI)
     * @param aplica(true) este query se obtiene del Dao TipoDocRCXDao invocando el
     * emtodo buscarTipoDocumentoDeclaranteRCN el cual consulta la tabla
     * TipoDocRCc
     * @return 
     */
    @Override
    public List<TipoDocRCxDTO> buscarTipoDocumentoDeclaranteRCN(String tipoRC,
            String codImplicados, String codTipoEventoRCx, boolean aplica) {

        List<TipoDocRCx> listTipoDocRCx = new ArrayList<TipoDocRCx>();
        ITipoDocRCxDao tipoDocRCXDao = new TipoDocRCxDao();
        listTipoDocRCxDTO = new ArrayList<TipoDocRCxDTO>();

        try {
            listTipoDocRCx = tipoDocRCXDao.buscarTipoDocumentoDeclaranteRCN(tipoRC, codImplicados, codTipoEventoRCx, aplica);

            for (TipoDocRCx tipoDoc : listTipoDocRCx) {
                TipoDocRCxDTO tipoDocRCxDTO = new TipoDocRCxDTO();
                tipoDocRCxDTO.setIdTipoDocRCx(tipoDoc.getIdTipoDocRCx());
                tipoDocRCxDTO.setTipoDoc(tipoDoc.getTipoDoc().getClaseDoc());
                tipoDocRCxDTO.setTipoEventoRCx(tipoDoc.getTipoEventoRCx().getCodTipoEventoRCx());
                tipoDocRCxDTO.setImplicado(tipoDoc.getImplicado().getCodImplicados());
                tipoDocRCxDTO.setAplica(tipoDoc.getAplica());
                tipoDocRCxDTO.setDescripcion(tipoDoc.getTipoDoc().getDescripcion());
                listTipoDocRCxDTO.add(tipoDocRCxDTO);
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return listTipoDocRCxDTO;
    }

    /**
     * Se obtine la lista del tipo de documento del padre que aplicada para RCN,
     * por medio de los parametros
     *
     * @param tipoRC(RCN)
     * @param codImplicados(TI)
     * @param codTipoEventoRCx(PI)
     * @param aplica(true) este query se obtiene del Dao TipoDocRCXDao invocando el
     * emtodo buscarTipoDocumentoTestigosRCN el cual consulta la tabla
     * TipoDocRCc
     * @return 
     */
    @Override
    public List<TipoDocRCxDTO> buscarTipoDocumentoTestigosRCN(String tipoRC,
            String codImplicados, String codTipoEventoRCx, boolean aplica) {

        List<TipoDocRCx> listTipoDocRCx = new ArrayList<TipoDocRCx>();
        ITipoDocRCxDao tipoDocRCXDao = new TipoDocRCxDao();
        listTipoDocRCxDTO = new ArrayList<TipoDocRCxDTO>();

        try {
            listTipoDocRCx = tipoDocRCXDao.buscarTipoDocumentoTestigosRCN(tipoRC, codImplicados, codTipoEventoRCx, aplica);

            for (TipoDocRCx tipoDoc : listTipoDocRCx) {
                TipoDocRCxDTO tipoDocRCxDTO = new TipoDocRCxDTO();
                tipoDocRCxDTO.setIdTipoDocRCx(tipoDoc.getIdTipoDocRCx());
                tipoDocRCxDTO.setTipoDoc(tipoDoc.getTipoDoc().getClaseDoc());
                tipoDocRCxDTO.setTipoEventoRCx(tipoDoc.getTipoEventoRCx().getCodTipoEventoRCx());
                tipoDocRCxDTO.setImplicado(tipoDoc.getImplicado().getCodImplicados());
                tipoDocRCxDTO.setAplica(tipoDoc.getAplica());
                tipoDocRCxDTO.setDescripcion(tipoDoc.getTipoDoc().getDescripcion());
                listTipoDocRCxDTO.add(tipoDocRCxDTO);
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return listTipoDocRCxDTO;
    }

    /**
     * Metodo que lista todas las observaciones que aplican para cada campo esta
     * busqueda la realiza en la tabla Observaciones A su vez este metodo lista
     * el id del campo al cual se le va a asignar una observacion en la tabla
     * camposRCx
     */
    @Override
    public List<ObservacionesDTO> obtenerObservaciones(Integer idCampo) {
        listObservacionesDTO = new ArrayList<ObservacionesDTO>();
        listObservaciones = new ArrayList<Observaciones>();
        listCamposRCX = new ArrayList<CamposRCX>();

        try {
            /**
             * Consulto las observaciones aplicables para los campos requeridos
             * en la tabla observaciones
             */
            listObservaciones = observacionesDao.obtenerObservaciones();

            /*Consulto los campos que serequieres asiganrle una observacion por su Id
             en la tabla camposRCx de la BD sircani*/
            listCamposRCX = camposRCXDao.buscarCamposPorId(idCampo);
            ObservacionesDTO obserDTOS = new ObservacionesDTO();

            /*Itero la consulta "buscarCamposPorId" y la lleno en la calse
             * ObservacionesDTO
             */
            for (CamposRCX campos : listCamposRCX) {
                obserDTOS.setIdCampo(campos.getIdCampo());
                obserDTOS.setNombreCamposRCX(campos.getNombre());
                obserDTOS.setTipoRCX(campos.getTipoRCX());

            }

            /*Itero la consulta "obtenerObservaciones" y la lleno en la calse
             * ObservacionesDTO
             */
            for (Observaciones obser : listObservaciones) {
                ObservacionesDTO obserDTO = new ObservacionesDTO();

                obserDTO.setCodigoObservacion(obser.getCodObservacion());
                obserDTO.setDescrObservacion(obser.getDescrObservacion());
                obserDTO.setIdCampo(obserDTOS.getIdCampo());
                obserDTO.setNombreCamposRCX(obserDTOS.getNombreCamposRCX());
                obserDTO.setTipoRCX(obserDTOS.getTipoRCX());

                /*
                 * Asigno las dos iteraciones en una lista de la clase ObservacionesDTO
                 * Para enviarla a la fachada y esta a su vez, se la envia al controlador
                 */
                listObservacionesDTO.add(obserDTO);
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return listObservacionesDTO;
    }

    @Override
    public ObservacionesDTO obtenerCampoPorId(Integer idCampo) {

        ObservacionesDTO observacionesDTO = new ObservacionesDTO();
        CamposRCX campos = new CamposRCX();

        try {
            campos = camposRCXDao.obtenerCampoPorId(idCampo);
            if (campos != null && campos.getIdCampo() != null) {
                observacionesDTO.setNombreCamposRCX(campos.getNombre());
                observacionesDTO.setTipoRCX(campos.getTipoRCX());

            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return observacionesDTO;

    }

    /**
     * Metodo que se encarga de persistir las observaciones seleccionadas por el
     * usuario y las observaciones asignadas por el sistema
     */
    @Override
    public boolean insertarObservacionesRCN(
            List<ObservacionesRCN> registrosObservacionesRCN) {
        boolean respuesta = false;

        for (ObservacionesRCN elemento : registrosObservacionesRCN) {
            respuesta = observacionesDao.insertarObservacionesRCN(elemento);
        }

        return respuesta;
    }

    /**
     * Metodo encargado de consultar el tipo de documento antecedente. Esta
     * consulta se realiza en las tablas "TipoDocAntecedente y
     * tipoAntecedenteRCx " haciendo un join en ambas. El flitro de la consulta
     * se realiza por "tipoRcx y tipoEventoRCx " en la tabla tipoAntecedenteRCx
     * esta consulta esta creada en el Dao TipoDocAntecedenteDao La lista
     * retornada se la envia a la fachada y esta a su vez, la envia al
     * controlador
     */
    @Override
    public List<TipoDocAntecedente> obtenerAntecedentesParaRCN(String tipoRC,
            String tipoEventoRCx) {
        List<TipoDocAntecedente> list = new ArrayList<TipoDocAntecedente>();
        listTipoDocAntecedente = new ArrayList<TipoDocAntecedente>();
        TipoDocAntecedente tipoDocAntecedente = null;

        try {
            list = tipoDocAntecedenteDao.obtenerAntecedentesParaRCN(tipoRC, tipoEventoRCx);

            /**
             * Itero la consulta "obtenerAntecedentesParaRCN" porque la lista
             * que retorno, es una Lista tipo "object" de la clase "Object"
             */
            if (list != null) {
                Object[] obj = null;
                for (Object object : list) {
                    obj = (Object[]) object;
                    String codTipoDocAntecedente = null;
                    String descripcion = null;
                    if (obj != null && obj.length > 0) {
                        if (obj[0] instanceof String) {
                            codTipoDocAntecedente = (String) obj[0];
                        }
                        if (obj[1] instanceof String) {
                            descripcion = (String) obj[1];
                        }
                        tipoDocAntecedente = new TipoDocAntecedente();

                        if (codTipoDocAntecedente != null) {
                            tipoDocAntecedente.setCodTipoDocAntecedente(codTipoDocAntecedente);
                        }

                        if (descripcion != null) {
                            tipoDocAntecedente.setDescripcion(descripcion);
                        }
                        listTipoDocAntecedente.add(tipoDocAntecedente);
                    }

                }
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
            listTipoDocAntecedente = null;

        }
        return listTipoDocAntecedente;

    }

    /**
     * Metodo encargado de consultar Las notas por medio de el tipo de documento
     * antecedente Esta consulta se realiza en las tablas "Notas y
     * tipoAntecedenteNotaRCx " haciendo un join en ambas. El flitro de la
     * consulta se realiza por medio de los parametros "TipoDocAntecedente,
     * tipoRcx y tipoEventoRCx " en la tabla tipoAntecedenteNotasRCx Esta
     * consulta esta creada en el Dao TipoDocAntecedenteDao La lista retornada
     * se la envia a la fachada y esta a su vez, la envia al controlador
     */
    @Override
    public List<Notas> obtenerNotasPorTipoDocAntecedente(String tipoDocAntecedente, String tipoRC, String tipoEventoRCx) {
        listNotas = new ArrayList<Notas>();

        try {
            listNotas = notasDao.obtenerNotasPorTipoDocAntecedente(tipoDocAntecedente, tipoRC, tipoEventoRCx);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return listNotas;
    }

    /**
     * Metodo encargado de consultar los departamentos por medio de un pais Esta
     * consulta se realiza en la vista "ViewLugarNacimiento " Esta vista tiene
     * una union de consultas entre las tablas "Pais-Mpio" "Mpio-Depto" El
     * flitro de la consulta se realiza por medio del parametro "codPais" Esta
     * consulta esta creada en el Dao ViewLugarNacimientoDao La lista retornada
     * se la envia a la fachada y esta a su vez, la envia al controlador
     */
    @Override
    public List<ViewLugarNacimiento> obtenerDeptoPorPais(Integer codiPais) {
        List<ViewLugarNacimiento> list = new ArrayList<ViewLugarNacimiento>();
        List<ViewLugarNacimiento> listLugarDeNacimiento = new ArrayList<ViewLugarNacimiento>();

        try {
            list = lugarNacimientoDao.obtenerDeptoPorPais(codiPais);

            /**
             * Itero la consulta "obtenerDeptoPorPais" porque la lista que
             * retorno, es una Lista tipo "object" de la clase "Object"
             */
            if (list != null && list.size() > 0) {
                Object[] obj = null;
                for (Object object : list) {
                    obj = (Object[]) object;
                    Integer codPais = 0;
                    Short codDepto = 0;
                    String descDepto = null;
                    Integer codMpio = 0;
                    String descMpio = null;
                    if (obj != null && obj.length > 0) {
                        if (obj[0] instanceof Integer) {
                            codPais = (Integer) obj[0];
                        }
                        if (obj[1] instanceof Short) {
                            codDepto = (Short) obj[1];
                        }

                        if (obj[2] instanceof String) {
                            descDepto = (String) obj[2];
                        }

                        if (obj[3] instanceof Integer) {
                            codMpio = (Integer) obj[3];
                        }

                        if (obj[4] instanceof String) {
                            descMpio = (String) obj[4];
                        }

                        ViewLugarNacimiento viewLugarNacimiento = new ViewLugarNacimiento();

                        if (codDepto != null && codDepto != 0) {
                            if (codPais != null) {
                                viewLugarNacimiento.setCodPais(codPais);
                            }

                            if (codDepto != null) {
                                viewLugarNacimiento.setCodDepto(codDepto);
                            }

                            if (descDepto != null) {
                                viewLugarNacimiento.setDescDepto(descDepto);
                            }

                            if (codMpio != null) {
                                viewLugarNacimiento.setCodMpio(codMpio);
                            }
                            if (descMpio != null) {
                                viewLugarNacimiento.setDescMpio(descMpio);
                            }

                            listLugarDeNacimiento.add(viewLugarNacimiento);
                        } else {
                            obtenerMunicipiosPorDepto(codPais, codDepto);
                        }
                    }

                }
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
            listLugarDeNacimiento = null;

        }
        return listLugarDeNacimiento;

    }

    /**
     * Metodo encargado de consultar los Municipios por medio de un departamento
     * Esta consulta se realiza en la vista "ViewLugarNacimiento " Esta vista
     * tiene una union de consultas entre las tablas "Pais-Mpio" "Mpio-Depto"
     * Esta consulta esta creada en el Dao ViewLugarNacimientoDao El flitro de
     * la consulta se realiza por medio del parametro "codDepto" La lista
     * retornada se la envia a la fachada y esta a su vez, la envia al
     * controlador
     */
    @Override
    public List<ViewLugarNacimiento> obtenerMunicipiosPorDepto(Integer codiPais, Short codiDepto) {
        List<ViewLugarNacimiento> list = new ArrayList<ViewLugarNacimiento>();
        List<ViewLugarNacimiento> listLugarDeNacimientoMpio = new ArrayList<ViewLugarNacimiento>();
        IViewLugarNacimientoDao lugarNacimientoDao = new ViewLugarNacimientoDao();
        listLugarDeNacimientoMpios = new ArrayList<ViewLugarNacimiento>();
        try {
            list = lugarNacimientoDao.obtenerMunicipiosPorDepto(codiPais, codiDepto);

            /**
             * Itero la consulta "obtenerDeptoPorPais" porque la lista que
             * retorno, es una Lista tipo "object" de la clase "Object"
             */
            if (list != null) {
                Object[] obj = null;
                for (Object object : list) {
                    obj = (Object[]) object;
                    Integer codPais = 0;
                    Short codDepto = 0;
                    String descDepto = null;
                    Integer codMpio = 0;
                    String descMpio = null;
                    if (obj != null && obj.length > 0) {
                        if (obj[0] instanceof Integer) {
                            codPais = (Integer) obj[0];
                        }
                        if (obj[1] instanceof Short) {
                            codDepto = (Short) obj[1];
                        }

                        if (obj[2] instanceof String) {
                            descDepto = (String) obj[2];
                        }

                        if (obj[3] instanceof Integer) {
                            codMpio = (Integer) obj[3];
                        }

                        if (obj[4] instanceof String) {
                            descMpio = (String) obj[4];
                        }

                        ViewLugarNacimiento viewLugarNacimientoMpio = new ViewLugarNacimiento();

                        if (codPais != null) {
                            viewLugarNacimientoMpio.setCodPais(codPais);
                        }

                        if (codDepto != null) {
                            viewLugarNacimientoMpio.setCodDepto(codDepto);
                        }

                        if (descDepto != null) {
                            viewLugarNacimientoMpio.setDescDepto(descDepto);
                        }

                        if (codMpio != null) {
                            viewLugarNacimientoMpio.setCodMpio(codMpio);
                        }

                        if (descMpio != null) {
                            viewLugarNacimientoMpio.setDescMpio(descMpio);
                        }

                        listLugarDeNacimientoMpio.add(viewLugarNacimientoMpio);
                        listLugarDeNacimientoMpios.add(viewLugarNacimientoMpio);

                    }

                }
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return listLugarDeNacimientoMpio;

    }

    public List<ViewLugarNacimiento> obtenerMnpios() {
        return listLugarDeNacimientoMpios;
    }

    /**
     * Metodo encargado de consultar los Corregimientos por medio de un
     * Municipio Esta consulta se realiza en la Tabla "corregs " El codigo del
     * municipio se obtine de la "viewLugarNacimiento" Esta vista tiene una
     * union de consultas entre las tablas "Pais-Mpio" "Mpio-Depto" El flitro de
     * la consulta se realiza por medio del parametro "codMpio" Esta consulta
     * esta creada en el Dao ViewLugarNacimientoDao La lista retornada se la
     * envia a la fachada y esta a su vez, la envia al controlador
     */
    @Override
    public List<Correg> obtenerCorregimientosPorMpio(int codMpio) {
        listCorregs = new ArrayList<Correg>();
        try {
            listCorregs = lugarNacimientoDao.obtenerCorregimientosPorMpio(codMpio);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return listCorregs;
    }

    @Override
    public List<ViewLugarNacimiento> obtenerLugardeNacimiento() {
        List<ViewLugarNacimiento> listLugarDeNacimiento = new ArrayList<ViewLugarNacimiento>();

        try {
            listLugarDeNacimiento = lugarNacimientoDao.obtenerLugardeNacimiento();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return listLugarDeNacimiento;
    }

    /**
     * Metodo que graba toda la informacion digitada por el usuario
     */
    @Override
    public boolean insertar(Rcn rcn) {
        boolean flag = false;
        try {
            rcnDAO.insertar(rcn);
            flag = true;
        } catch (Exception e) {
            System.out.println(e.getMessage());
            flag = false;
        }
        return flag;
    }
    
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

}
