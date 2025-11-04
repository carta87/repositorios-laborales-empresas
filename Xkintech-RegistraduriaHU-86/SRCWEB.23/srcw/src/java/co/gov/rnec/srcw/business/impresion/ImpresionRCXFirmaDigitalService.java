/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.impresion;

import co.gov.rnec.srcw.business.dto.ImprimirRCXFirmaDigitalDTO;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCD;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCM;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceTI;
import co.gov.rnec.srcw.config.PropertyGetter;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.AutOficinaImpresion;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.ImpresionRCXFirmaDigital;
import co.gov.rnec.srcw.model.InformacionPago;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import java.text.MessageFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WARNING_MULTIPLE_RESULTADOS;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;

/**
 * <p>
 * Clase control para las validaciones a realizar sobre la impresión de firma
 * digital.</p>
 * <p>
 * Fecha de creación: 2016-04-22.</p>
 *
 * @author Leonardo Reyes.
 */
public class ImpresionRCXFirmaDigitalService {

    private static final Logger LOG = Logger.getLogger(ImpresionRCXFirmaDigitalService.class.getName());
    private static final String SIRC_ESTADO_INVALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_INVALIDO");
    private static final String SIRC_ESTADO_INVALIDO_TILDE = PropertyGetter.getConfigProperty("SIRC_ESTADO_INVALIDO_TILDE");
    private static final String TIPO_DOCUMENTO_CEDULA = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA");
    private static final String TIPO_DOCUMENTO_TARJETA_IDENTIDAD = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD");
    /**
     * Datos de la oficina del usuario que realiza la impresión.
     */
    private final Oficina oficinaUsuario;
    /**
     * Nombre de usuario que realiza la impresión.
     */
    private final String usuario;

    /**
     * Constructor para inicializar los atributos requeridos.
     *
     * @param oficinaUsuario Datos de la oficina del usuario que realiza la
     * impresión.
     *
     * @param usuario Nombre de usuario que realiza la impresión.
     */
    public ImpresionRCXFirmaDigitalService(Oficina oficinaUsuario, String usuario) {
        this.oficinaUsuario = oficinaUsuario;
        this.usuario = usuario;
    }

    /**
     * <p>
     * Procesa la petición de consultar los registros civiles aptos para
     * impresión por primera vez.</p>
     *
     * @param perfilClinica indica el prefil del usuario es de clínicas y
     * hospitales.
     *
     * @return una lista con los registros civiles aptos para impresión.
     */
    public List<ImprimirRCXFirmaDigitalDTO> buscarRegistrosCiviles(Boolean perfilClinica) {
        List<ImprimirRCXFirmaDigitalDTO> registrosImprimir = new ArrayList<ImprimirRCXFirmaDigitalDTO>();
        ImprimirRCXFirmaDigitalDTO dto;

        JpaGenericController<Rcd> daoRCD = new JpaGenericController<Rcd>(Rcd.class);
        JpaGenericController<Rcm> daoRCM = new JpaGenericController<Rcm>(Rcm.class);
        JpaGenericController<Rcn> daoRCN = new JpaGenericController<Rcn>(Rcn.class);
        JpaGenericController<ImpresionRCXFirmaDigital> daoImpresion = new JpaGenericController<ImpresionRCXFirmaDigital>(ImpresionRCXFirmaDigital.class);

        ImpresionRCXFirmaDigital imp;

        List<Rcd> rcds;
        List<Rcm> rcms;
        List<Rcn> rcns;

        List<String> estados = new ArrayList<String>();
        estados.add(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"));
        estados.add(PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG"));

        List<String> eventos = new ArrayList<String>();
        eventos.add(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"));
        eventos.add(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"));

        //Se consultan los registros civiles.
        if (perfilClinica) {
            rcds = daoRCD.findQuery("Rcd.findByFirmaDigitalCH",
                    new String[]{"codOficina", "estados", "eventos"},
                    this.oficinaUsuario.getCodOficina(), estados, eventos);
            rcns = daoRCN.findQuery("Rcn.findByFirmaDigitalCH",
                    new String[]{"codOficina", "estados", "eventos"},
                    this.oficinaUsuario.getCodOficina(), estados, eventos);
        } else {
            rcds = daoRCD.findQuery("Rcd.findByFirmaDigitalF",
                    new String[]{"codOficina", "codOficinaAU", "estados", "eventos"},
                    this.oficinaUsuario.getCodOficina(), this.oficinaUsuario.getCodOficina(), estados, eventos);
            rcns = daoRCN.findQuery("Rcn.findByFirmaDigitalF",
                    new String[]{"codOficina", "codOficinaAU", "estados", "eventos"},
                    this.oficinaUsuario.getCodOficina(), this.oficinaUsuario.getCodOficina(), estados, eventos);
        }

        rcms = daoRCM.findQuery("Rcm.findByFirmaDigital",
                new String[]{"codOficina", "estados", "eventos"},
                this.oficinaUsuario.getCodOficina(), estados, eventos);

        //Se busca si los registros encontrados han sido impresos o no.
        String tipoRC;

        if (rcds != null && !rcds.isEmpty()) {
            tipoRC = Rcd.class.getSimpleName().toUpperCase();

            for (Rcd r : rcds) {
                imp = daoImpresion.find("ImpresionRCXFirmaDigital.findByRegistroResultado",
                        new String[]{"tipoRegistro", "serial", "fechaInscripcion", "impresionSatisfactoria"},
                        tipoRC, r.getSerial(), r.getFechaInscripcion(),
                        PropertyGetter.getConfigProperty("OPCION_SI").toUpperCase());

                if (imp == null) {
                    String nombreInscrito = r.getNombre1Fallecido()
                            + (r.getNombre2Fallecido() != null && !r.getNombre2Fallecido().trim().isEmpty() ? " " + r.getNombre2Fallecido() : "")
                            + " " + r.getApellido1Fallecido()
                            + (r.getApellido2Fallecido() != null && !r.getApellido2Fallecido().trim().isEmpty() ? " " + r.getApellido2Fallecido() : "");

                    dto = new ImprimirRCXFirmaDigitalDTO();
                    dto.setIdRC(r.getIdRCD());
                    dto.setCodOficinaRegistro(r.getCodOficinaRCD().getCodOficina());
                    dto.setDescripcionOficinaRegistro(r.getCodOficinaRCD().getDescripcion());
                    dto.setTipoRegistro(tipoRC);
                    dto.setSerial(r.getSerial());
                    dto.setFechaInscripcion(r.getFechaInscripcion());
                    dto.setFechaFirma(r.getFechaHoraFirmaDigital());
                    dto.setInscritoOContrayentes(nombreInscrito);
                    dto.setCodEvento(r.getTipoEventoRCx().getCodTipoEventoRCx());
                    dto.setDescripcionEvento(r.getTipoEventoRCx().getDescripcion());
                    dto.setResultado(null);
                    dto.setPrimeraVez(Boolean.TRUE);
                    dto.setOficinaAdscritaAutorizada(r.getCodOficinaAutorizaRCD() != null
                            && r.getCodOficinaAutorizaRCD().getCodOficina().equals(this.oficinaUsuario.getCodOficina())
                            && !r.getCodOficinaRCD().getCodOficina().equals(this.oficinaUsuario.getCodOficina())
                    );

                    registrosImprimir.add(dto);
                }
            }
        }

        if (rcms != null && !rcms.isEmpty()) {
            tipoRC = Rcm.class.getSimpleName().toUpperCase();

            for (Rcm r : rcms) {
                imp = daoImpresion.find("ImpresionRCXFirmaDigital.findByRegistroResultado",
                        new String[]{"tipoRegistro", "serial", "fechaInscripcion", "impresionSatisfactoria"},
                        tipoRC, r.getSerial(), r.getFechaInscripcion(),
                        PropertyGetter.getConfigProperty("OPCION_SI").toUpperCase());

                if (imp == null) {
                    String nombreContrayentes = r.getPrimerNombreContrayente()
                            + (r.getSegundoNombreContrayente() != null && !r.getSegundoNombreContrayente().trim().isEmpty() ? " " + r.getSegundoNombreContrayente() : "")
                            + " " + r.getPrimerApellidoContrayente()
                            + (r.getSegundoApellidoContrayente() != null && !r.getSegundoApellidoContrayente().trim().isEmpty() ? " " + r.getSegundoApellidoContrayente() : "")
                            + " - " + r.getPrimerNombreDeLaContrayente()
                            + (r.getSegundoNombreDeLaContrayente() != null && !r.getSegundoNombreDeLaContrayente().trim().isEmpty() ? " " + r.getSegundoNombreDeLaContrayente() : "")
                            + " " + r.getPrimerApellidoDeLaContrayente()
                            + (r.getSegundoApellidoContrayente() != null && !r.getSegundoApellidoContrayente().trim().isEmpty() ? " " + r.getSegundoApellidoDeLaContrayente() : "");

                    dto = new ImprimirRCXFirmaDigitalDTO();
                    dto.setIdRC(r.getIdRCM());
                    dto.setCodOficinaRegistro(r.getCodOficinaRCM().getCodOficina());
                    dto.setDescripcionOficinaRegistro(r.getCodOficinaRCM().getDescripcion());
                    dto.setTipoRegistro(tipoRC);
                    dto.setSerial(r.getSerial());
                    dto.setFechaInscripcion(r.getFechaInscripcion());
                    dto.setFechaFirma(r.getFechaHoraFirmaDigital());
                    dto.setInscritoOContrayentes(nombreContrayentes);
                    dto.setCodEvento(r.getTipoEventoRCx().getCodTipoEventoRCx());
                    dto.setDescripcionEvento(r.getTipoEventoRCx().getDescripcion());
                    dto.setResultado(null);
                    dto.setPrimeraVez(Boolean.TRUE);
                    dto.setOficinaAdscritaAutorizada(Boolean.FALSE);

                    registrosImprimir.add(dto);
                }
            }
        }

        if (rcns != null && !rcns.isEmpty()) {
            tipoRC = Rcn.class.getSimpleName().toUpperCase();

            for (Rcn r : rcns) {
                imp = daoImpresion.find("ImpresionRCXFirmaDigital.findByRegistroResultado",
                        new String[]{"tipoRegistro", "serial", "fechaInscripcion", "impresionSatisfactoria"},
                        tipoRC, r.getSerial(), r.getFechaInscripcion(),
                        PropertyGetter.getConfigProperty("OPCION_SI").toUpperCase());

                if (imp == null) {
                    dto = new ImprimirRCXFirmaDigitalDTO();
                    dto.setIdRC(r.getIdRCN());
                    dto.setCodOficinaRegistro(r.getCodOficina().getCodOficina());
                    dto.setDescripcionOficinaRegistro(r.getCodOficina().getDescripcion());
                    dto.setTipoRegistro(tipoRC);
                    dto.setSerial(r.getSerial());
                    dto.setFechaInscripcion(r.getFechaInscripcion());
                    dto.setFechaFirma(r.getFechaHoraFirmaDigital());
                    dto.setInscritoOContrayentes(r.getNombreCompletoInscrito());
                    dto.setCodEvento(r.getTipoEventoRCx().getCodTipoEventoRCx());
                    dto.setDescripcionEvento(r.getTipoEventoRCx().getDescripcion());
                    dto.setResultado(null);
                    dto.setPrimeraVez(Boolean.TRUE);
                    dto.setOficinaAdscritaAutorizada(r.getCodOficinaAutoriza() != null
                            && r.getCodOficinaAutoriza().getCodOficina().equals(this.oficinaUsuario.getCodOficina())
                            && !r.getCodOficina().getCodOficina().equals(this.oficinaUsuario.getCodOficina())
                    );

                    registrosImprimir.add(dto);
                }
            }
        }

        return registrosImprimir;
    }

    /**
     * <p>
     * Procesa la petición de consultar los registros civiles aptos para
     * impresión.</p>
     *
     * @param tipoRegistro tipo de registro a consultar.
     *
     * @param serial número de serial a consultar
     *
     * @param fechaInscripcion fecha de inscripción a consultar
     *
     * @param apellido1 primer apellido a consultar.
     *
     * @param apellido2 segundo apellido a consultar.
     *
     * @param nombre1 primer nombre a consultar.
     *
     * @param nombre2 segundo nombre a consultar.
     *
     * @param sexo sexo a buscar.
     *
     * @param fechaActo fecha del acto o hecho a buscar.
     *
     * @return listado de registros encontrados.
     */
    public List<ImprimirRCXFirmaDigitalDTO> buscarRegistroCivil(String tipoRegistro,
            String serial, Date fechaInscripcion,
            String apellido1, String apellido2, String nombre1, String nombre2, String sexo, Date fechaActo) {
        List<ImprimirRCXFirmaDigitalDTO> registros = new ArrayList<ImprimirRCXFirmaDigitalDTO>();

        ImprimirRCXFirmaDigitalDTO registro;

        //Se consultan los registros civiles.
        if (Rcd.class.getSimpleName().equalsIgnoreCase(tipoRegistro)) {
            JpaGenericController<Rcd> daoRCD = new JpaGenericController<Rcd>(Rcd.class);

            List<Rcd> rcds;

            if (serial != null && !serial.trim().isEmpty() && fechaInscripcion != null) {
                rcds = daoRCD.findQuery("Rcd.findBySerialFecha",
                        new String[]{"serial", "fechaInscripcion"},
                        serial, fechaInscripcion);
            } else if (serial != null && !serial.trim().isEmpty()) {
                rcds = daoRCD.findQuery("Rcd.findBySerial",
                        new String[]{"serial"},
                        serial);
            } else if (fechaInscripcion != null) {
                rcds = daoRCD.findQuery("Rcd.findByFechaInscripcion",
                        new String[]{"fechaInscripcion"},
                        fechaInscripcion);
            } else {
                //Se busca por nasf
                if (apellido2 != null && !apellido2.isEmpty()
                        && nombre2 != null && !nombre2.isEmpty()) {
                    rcds = daoRCD.findQuery("Rcd.findByNAFSSinParticula",
                            new String[]{"apellido1Fallecido", "apellido2Fallecido", "nombre1Fallecido", "nombre2Fallecido", "codSexo", "fechaDefuncion"},
                            apellido1, apellido2, nombre1, nombre2, sexo, fechaActo);
                } else if (apellido2 != null && !apellido2.isEmpty()) {
                    rcds = daoRCD.findQuery("Rcd.findByN1A1A2FSSinParticula",
                            new String[]{"apellido1Fallecido", "apellido2Fallecido", "nombre1Fallecido", "codSexo", "fechaDefuncion"},
                            apellido1, apellido2, nombre1, sexo, fechaActo);
                } else if (nombre2 != null && !nombre2.isEmpty()) {
                    rcds = daoRCD.findQuery("Rcd.findByN1N2A1FSSinParticula",
                            new String[]{"apellido1Fallecido", "nombre1Fallecido", "nombre2Fallecido", "codSexo", "fechaDefuncion"},
                            apellido1, nombre1, nombre2, sexo, fechaActo);
                } else {
                    rcds = daoRCD.findQuery("Rcd.findByN1A1FSSinParticula",
                            new String[]{"apellido1Fallecido", "nombre1Fallecido", "codSexo", "fechaDefuncion"},
                            apellido1, nombre1, sexo, fechaActo);
                }
            }

            if (rcds != null && !rcds.isEmpty()) {
                for (Rcd r : rcds) {
                    String nombreInscrito = r.getNombre1Fallecido()
                            + (r.getNombre2Fallecido() != null && !r.getNombre2Fallecido().trim().isEmpty() ? " " + r.getNombre2Fallecido() : "")
                            + " " + r.getApellido1Fallecido()
                            + (r.getApellido2Fallecido() != null && !r.getApellido2Fallecido().trim().isEmpty() ? " " + r.getApellido2Fallecido() : "");

                    registro = new ImprimirRCXFirmaDigitalDTO();
                    registro.setIdRC(r.getIdRCD());
                    registro.setCodOficinaRegistro(r.getCodOficinaRCD().getCodOficina());
                    registro.setDescripcionOficinaRegistro(r.getCodOficinaRCD().getDescripcion());
                    registro.setTipoRegistro(tipoRegistro.toUpperCase());
                    registro.setSerial(r.getSerial());
                    registro.setFechaInscripcion(r.getFechaInscripcion());
                    registro.setFechaFirma(r.getFechaHoraFirmaDigital());
                    registro.setFechaActoHecho(r.getFechaDefuncion());
                    registro.setInscritoOContrayentes(nombreInscrito);
                    registro.setSexo(r.getSexo() != null ? r.getSexo().getDescripcion() : "");
                    registro.setCodEvento(r.getTipoEventoRCx().getCodTipoEventoRCx());
                    registro.setDescripcionEvento(r.getTipoEventoRCx().getDescripcion());

                    registros.add(registro);
                }
            }
        } else if (Rcm.class.getSimpleName().equalsIgnoreCase(tipoRegistro)) {
            JpaGenericController<Rcm> daoRCM = new JpaGenericController<Rcm>(Rcm.class);

            List<Rcm> rcms = null;

            if (serial != null && !serial.trim().isEmpty() && fechaInscripcion != null) {
                rcms = daoRCM.findQuery("Rcm.findBySerialFecha",
                        new String[]{"serial", "fechaInscripcion"},
                        serial, fechaInscripcion);
            } else if (serial != null && !serial.trim().isEmpty()) {
                rcms = daoRCM.findQuery("Rcm.findBySerial",
                        new String[]{"serial"},
                        serial);
            } else if (fechaInscripcion != null) {
                rcms = daoRCM.findQuery("Rcm.findByFechaInscripcion",
                        new String[]{"fechaInscripcion"},
                        fechaInscripcion);
            } else {
                if (sexo.equals(PropertyGetter.getConfigProperty("SEXO_MASCULINO"))) {
                    //Se busca por nasf
                    if (apellido2 != null && !apellido2.isEmpty()
                            && nombre2 != null && !nombre2.isEmpty()) {
                        rcms = daoRCM.findQuery("Rcm.findByNAFSElContrayente",
                                new String[]{"primerApellidoContrayente", "segundoApellidoContrayente", "primerNombreContrayente", "segundoNombreContrayente", "fechaCelebracionMatrimonio"},
                                apellido1, apellido2, nombre1, nombre2, fechaActo);
                    } else if (apellido2 != null && !apellido2.isEmpty()) {
                        rcms = daoRCM.findQuery("Rcm.findByN1A1A2FSElContrayente",
                                new String[]{"primerApellidoContrayente", "segundoApellidoContrayente", "primerNombreContrayente", "fechaCelebracionMatrimonio"},
                                apellido1, apellido2, nombre1, fechaActo);
                    } else if (nombre2 != null && !nombre2.isEmpty()) {
                        rcms = daoRCM.findQuery("Rcm.findByN1N2A1FSElContrayente",
                                new String[]{"primerApellidoContrayente", "primerNombreContrayente", "segundoNombreContrayente", "fechaCelebracionMatrimonio"},
                                apellido1, nombre1, nombre2, fechaActo);
                    } else {
                        rcms = daoRCM.findQuery("Rcm.findByN1A1FSElContrayente",
                                new String[]{"primerApellidoContrayente", "primerNombreContrayente", "fechaCelebracionMatrimonio"},
                                apellido1, nombre1, fechaActo);
                    }
                } else if (sexo.equals(PropertyGetter.getConfigProperty("SEXO_FEMENINO"))) {
                    //Se busca por nasf
                    if (apellido2 != null && !apellido2.isEmpty()
                            && nombre2 != null && !nombre2.isEmpty()) {
                        rcms = daoRCM.findQuery("Rcm.findByNAFSLaContrayente",
                                new String[]{"primerApellidoDeLaContrayente", "segundoApellidoDeLaContrayente", "primerNombreDeLaContrayente", "segundoNombreDeLaContrayente", "fechaCelebracionMatrimonio"},
                                apellido1, apellido2, nombre1, nombre2, fechaActo);
                    } else if (apellido2 != null && !apellido2.isEmpty()) {
                        rcms = daoRCM.findQuery("Rcm.findByN1A1A2FSLaContrayente",
                                new String[]{"primerApellidoDeLaContrayente", "segundoApellidoDeLaContrayente", "primerNombreDeLaContrayente", "fechaCelebracionMatrimonio"},
                                apellido1, apellido2, nombre1, fechaActo);
                    } else if (nombre2 != null && !nombre2.isEmpty()) {
                        rcms = daoRCM.findQuery("Rcm.findByN1N2A1FSLaContrayente",
                                new String[]{"primerApellidoDeLaContrayente", "primerNombreDeLaContrayente", "segundoNombreDeLaContrayente", "fechaCelebracionMatrimonio"},
                                apellido1, nombre1, nombre2, fechaActo);
                    } else {
                        rcms = daoRCM.findQuery("Rcm.findByN1A1FSLaContrayente",
                                new String[]{"primerApellidoDeLaContrayente", "primerNombreDeLaContrayente", "fechaCelebracionMatrimonio"},
                                apellido1, nombre1, fechaActo);
                    }
                }
            }

            if (rcms != null && !rcms.isEmpty()) {
                for (Rcm r : rcms) {
                    String nombreContrayentes = r.getPrimerNombreContrayente()
                            + (r.getSegundoNombreContrayente() != null && !r.getSegundoNombreContrayente().trim().isEmpty() ? " " + r.getSegundoNombreContrayente() : "")
                            + " " + r.getPrimerApellidoContrayente()
                            + (r.getSegundoApellidoContrayente() != null && !r.getSegundoApellidoContrayente().trim().isEmpty() ? " " + r.getSegundoApellidoContrayente() : "")
                            + " - " + r.getPrimerNombreDeLaContrayente()
                            + (r.getSegundoNombreDeLaContrayente() != null && !r.getSegundoNombreDeLaContrayente().trim().isEmpty() ? " " + r.getSegundoNombreDeLaContrayente() : "")
                            + " " + r.getPrimerApellidoDeLaContrayente()
                            + (r.getSegundoApellidoContrayente() != null && !r.getSegundoApellidoContrayente().trim().isEmpty() ? " " + r.getSegundoApellidoDeLaContrayente() : "");

                    registro = new ImprimirRCXFirmaDigitalDTO();
                    registro.setIdRC(r.getIdRCM());
                    registro.setCodOficinaRegistro(r.getCodOficinaRCM().getCodOficina());
                    registro.setDescripcionOficinaRegistro(r.getCodOficinaRCM().getDescripcion());
                    registro.setTipoRegistro(tipoRegistro.toUpperCase());
                    registro.setSerial(r.getSerial());
                    registro.setFechaInscripcion(r.getFechaInscripcion());
                    registro.setFechaFirma(r.getFechaHoraFirmaDigital());
                    registro.setFechaActoHecho(r.getFechaCelebracionMatrimonio());
                    registro.setInscritoOContrayentes(nombreContrayentes);
                    registro.setSexo("");
                    registro.setCodEvento(r.getTipoEventoRCx().getCodTipoEventoRCx());
                    registro.setDescripcionEvento(r.getTipoEventoRCx().getDescripcion());
                    registro.setOficinaAdscritaAutorizada(Boolean.FALSE);

                    registros.add(registro);
                }
            }
        } else if (Rcn.class.getSimpleName().equalsIgnoreCase(tipoRegistro)) {
            JpaGenericController<Rcn> daoRCN = new JpaGenericController<Rcn>(Rcn.class);

            List<Rcn> rcns;

            if (serial != null && !serial.trim().isEmpty() && fechaInscripcion != null) {
                rcns = daoRCN.findQuery("Rcn.findBySerialFecha",
                        new String[]{"serial", "fechaInscripcion"},
                        serial, fechaInscripcion);
            } else if (serial != null && !serial.trim().isEmpty()) {
                rcns = daoRCN.findQuery("Rcn.findBySerial",
                        new String[]{"serial"},
                        serial);
            } else if (fechaInscripcion != null) {
                rcns = daoRCN.findQuery("Rcn.findByFechaInscripcion",
                        new String[]{"fechaInscripcion"},
                        fechaInscripcion);
            } else {
                //Se busca por nasf
                if (apellido2 != null && !apellido2.isEmpty()
                        && nombre2 != null && !nombre2.isEmpty()) {
                    rcns = daoRCN.findQuery("Rcn.findByNAFSSinParticula",
                            new String[]{"primerNombreInscrito", "segundoNombreInscrito", "primerApellidoInscrito", "segundoApellidoInscrito", "codSexo", "fechaNacimientoInscrito"},
                            nombre1, nombre2, apellido1, apellido2, sexo, fechaActo);
                } else if (apellido2 != null && !apellido2.isEmpty()) {
                    rcns = daoRCN.findQuery("Rcn.findByN1A1A2FSSinParticula",
                            new String[]{"primerNombreInscrito", "primerApellidoInscrito", "segundoApellidoInscrito", "codSexo", "fechaNacimientoInscrito"},
                            nombre1, apellido1, apellido2, sexo, fechaActo);
                } else if (nombre2 != null && !nombre2.isEmpty()) {
                    rcns = daoRCN.findQuery("Rcn.findByN1N2A1FSSinParticula",
                            new String[]{"primerNombreInscrito", "segundoNombreInscrito", "primerApellidoInscrito", "codSexo", "fechaNacimientoInscrito"},
                            nombre1, nombre2, apellido1, sexo, fechaActo);
                } else {
                    rcns = daoRCN.findQuery("Rcn.findByN1A1FSSinParticula",
                            new String[]{"primerNombreInscrito", "primerApellidoInscrito", "codSexo", "fechaNacimientoInscrito"},
                            nombre1, apellido1, sexo, fechaActo);
                }
            }

            if (rcns != null && !rcns.isEmpty()) {
                for (Rcn r : rcns) {
                    registro = new ImprimirRCXFirmaDigitalDTO();
                    registro.setIdRC(r.getIdRCN());
                    registro.setCodOficinaRegistro(r.getCodOficina().getCodOficina());
                    registro.setDescripcionOficinaRegistro(r.getCodOficina().getDescripcion());
                    registro.setTipoRegistro(tipoRegistro.toUpperCase());
                    registro.setSerial(r.getSerial());
                    registro.setFechaInscripcion(r.getFechaInscripcion());
                    registro.setFechaFirma(r.getFechaHoraFirmaDigital());
                    registro.setFechaActoHecho(r.getFechaNacimientoInscrito());
                    registro.setInscritoOContrayentes(r.getNombreCompletoInscrito());
                    registro.setSexo(r.getSexo() != null ? r.getSexo().getDescripcion() : "");
                    registro.setCodEvento(r.getTipoEventoRCx().getCodTipoEventoRCx());
                    registro.setDescripcionEvento(r.getTipoEventoRCx().getDescripcion());

                    registros.add(registro);
                }
            }
        }

        return registros;
    }

    /**
     * <p>
     * Procesa la petición de consultar los registros civiles aptos para
     * impresión.</p>
     *
     * @param copiaRegistrador
     * @param registro tipo de registro a consultar.
     *
     * @param currentLocale archivo de localización
     *
     * @return los datos básicos del registro a imprimir.
     */
    public Boolean validarRegistro(Boolean copiaRegistrador, ImprimirRCXFirmaDigitalDTO registro, Locale currentLocale) {
        ResourceBundle mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
        MessageFormat formatter = new MessageFormat("", currentLocale);

        String estadoRegistro = "";
        String eventoRegistro = "";

        boolean validarAutorizaImpresion = false;

        registro.setValidoImpresion(Boolean.FALSE);

        //Se consultan los registros civiles.
        if (Rcd.class.getSimpleName().equalsIgnoreCase(registro.getTipoRegistro())) {
            JpaGenericController<Rcd> daoRCD = new JpaGenericController<Rcd>(Rcd.class);

            Rcd rcd = daoRCD.find(registro.getIdRC());

            if (rcd.getFechaHoraFirmaDigital() == null) {
                registro.setResultado(mensajes.getString("impresion.error.sin.firma.digital"));
                //impresion.error.estado.evento.invalido
                return false;
            }

            registro.setOficinaAdscritaAutorizada(rcd.getCodOficinaAutorizaRCD() != null
                    && rcd.getCodOficinaAutorizaRCD().getCodOficina().equals(this.oficinaUsuario.getCodOficina())
                    && !rcd.getCodOficinaRCD().getCodOficina().equals(this.oficinaUsuario.getCodOficina())
            );

            //Si la oficina del registro no es la oficina del usuario, o una oficina adscrita a la oficina del usuario
            if (!((this.oficinaUsuario.getCodOficina().equalsIgnoreCase(rcd.getCodOficinaRCD().getCodOficina()))
                    || (rcd.getCodOficinaAutorizaRCD() != null
                    && this.oficinaUsuario.getCodOficina().equalsIgnoreCase(rcd.getCodOficinaAutorizaRCD().getCodOficina())))) {
                validarAutorizaImpresion = true;
            }

            estadoRegistro = rcd.getEstadoProceso().getCodEstados().trim();
            eventoRegistro = rcd.getTipoEventoRCx().getCodTipoEventoRCx().trim();
        } else if (Rcm.class.getSimpleName().equalsIgnoreCase(registro.getTipoRegistro())) {
            JpaGenericController<Rcm> daoRCM = new JpaGenericController<Rcm>(Rcm.class);

            Rcm rcm = daoRCM.find(registro.getIdRC());

            if (rcm.getFechaHoraFirmaDigital() == null) {
                registro.setResultado(mensajes.getString("impresion.error.sin.firma.digital"));
                //impresion.error.estado.evento.invalido
                return false;
            }

            registro.setOficinaAdscritaAutorizada(Boolean.FALSE);

            //Si la oficina del registro no es la oficina del usuario, o una oficina adscrita a la oficina del usuario
            if (!this.oficinaUsuario.getCodOficina().equalsIgnoreCase(rcm.getCodOficinaRCM().getCodOficina())) {
                validarAutorizaImpresion = true;
            }

            estadoRegistro = rcm.getEstadoProceso().getCodEstados().trim();
            eventoRegistro = rcm.getTipoEventoRCx().getCodTipoEventoRCx().trim();
        } else if (Rcn.class.getSimpleName().equalsIgnoreCase(registro.getTipoRegistro())) {
            JpaGenericController<Rcn> daoRCN = new JpaGenericController<Rcn>(Rcn.class);

            Rcn rcn = daoRCN.find(registro.getIdRC());

            if (rcn.getFechaHoraFirmaDigital() == null) {
                registro.setResultado(mensajes.getString("impresion.error.sin.firma.digital"));
                //impresion.error.estado.evento.invalido
                return false;
            }

            registro.setOficinaAdscritaAutorizada(rcn.getCodOficinaAutoriza() != null
                    && rcn.getCodOficinaAutoriza().getCodOficina().equals(this.oficinaUsuario.getCodOficina())
                    && !rcn.getCodOficina().getCodOficina().equals(this.oficinaUsuario.getCodOficina())
            );

            //Si la oficina del registro no es la oficina del usuario, o una oficina adscrita a la oficina del usuario
            if (!((this.oficinaUsuario.getCodOficina().equalsIgnoreCase(rcn.getCodOficina().getCodOficina()))
                    || (rcn.getCodOficinaAutoriza() != null
                    && this.oficinaUsuario.getCodOficina().equalsIgnoreCase(rcn.getCodOficinaAutoriza().getCodOficina())))) {
                validarAutorizaImpresion = true;
            }

            estadoRegistro = rcn.getEstadoProceso().getCodEstados().trim();
            eventoRegistro = rcn.getTipoEventoRCx().getCodTipoEventoRCx().trim();
        }

        //Si la oficina del registro no es la oficina del usuario o una adscrita a la oficina del usuario, 
        //se valida si esta autorizado para impresión.
        if (validarAutorizaImpresion) {
            //TODO Pendiente por definir por requerimiento.
            JpaGenericController<AutOficinaImpresion> dao = new JpaGenericController<AutOficinaImpresion>(AutOficinaImpresion.class);
            JpaGenericController<Oficina> daoOficina = new JpaGenericController<Oficina>(Oficina.class);

            AutOficinaImpresion aut;
            Oficina oficinaReg = daoOficina.find(registro.getCodOficinaRegistro());

            //Se busca oficina-oficina:
            aut = dao.find("AutOficinaImpresion.findByCodOficinaAutorizadaProduccion",
                    new String[]{"codOficinaAutorizada", "codOficinaProduccion", "modalidad"},
                    this.oficinaUsuario.getCodOficina(), registro.getCodOficinaRegistro(),
                    PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_AUTORIZADO")
            );

            //Si no se encontro registros se busca por oficina-(tipo registro/total):
            if (aut == null) {
                List<String> tipos = new ArrayList<String>();
                tipos.add(PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_TOTAL"));
                tipos.add(oficinaReg.getTipoOficina().getTipoOficina());

                aut = dao.find("AutOficinaImpresion.findByCodOficinaAutorizadaMasivoProduccion",
                        new String[]{"codOficinaAutorizada", "tiposProduccion", "modalidad"},
                        this.oficinaUsuario.getCodOficina(), tipos,
                        PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_AUTORIZADO")
                );
            }

            //Si no se encontro registros se busca por (tipo registro/total)-(tipo registro/total):
            if (aut == null) {
                List<String> tiposAutorizados = new ArrayList<String>();
                tiposAutorizados.add(PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_TOTAL"));
                tiposAutorizados.add(this.oficinaUsuario.getTipoOficina().getTipoOficina());

                List<String> tiposProduccion = new ArrayList<String>();
                tiposProduccion.add(PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_TOTAL"));
                tiposProduccion.add(oficinaReg.getTipoOficina().getTipoOficina());

                aut = dao.find("AutOficinaImpresion.findByAutorizadoMasivoProduccion",
                        new String[]{"tiposAutorizados", "tiposProduccion", "modalidad"},
                        tiposAutorizados, tiposProduccion,
                        PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_AUTORIZADO")
                );
            }

            //Si no se encontro registros, el usuario no esta autorizado para imprimir registros de la oficina del registro civil.
            if (aut == null) {
                formatter.applyPattern(mensajes.getString("impresion.error.oficina.no.autorizada"));
                registro.setResultado(formatter.format(new Object[]{this.oficinaUsuario.getCodOficina(), registro.getCodOficinaRegistro()}));

                return false;
            }
        }

        List<String> estados = new ArrayList<String>();
        estados.add(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"));
        estados.add(PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG"));

        List<String> eventos = new ArrayList<String>();
        eventos.add(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"));
        eventos.add(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"));

        if (!estados.contains(estadoRegistro)
                && !eventos.contains(eventoRegistro)) {
            registro.setResultado(mensajes.getString("impresion.error.estado.evento.invalido"));
            return false;
        } else if (!estados.contains(estadoRegistro)) {
            registro.setResultado(mensajes.getString("impresion.error.estado.invalido"));
            return false;
        } else if (!eventos.contains(eventoRegistro)) {
            registro.setResultado(mensajes.getString("impresion.error.evento.invalido"));
            return false;
        }

        JpaGenericController<ImpresionRCXFirmaDigital> daoImpresion = new JpaGenericController<ImpresionRCXFirmaDigital>(ImpresionRCXFirmaDigital.class);

        ImpresionRCXFirmaDigital imp = daoImpresion.find("ImpresionRCXFirmaDigital.findByRegistroResultado",
                new String[]{"tipoRegistro", "serial", "fechaInscripcion", "impresionSatisfactoria"},
                registro.getTipoRegistro(), registro.getSerial(), registro.getFechaInscripcion(),
                PropertyGetter.getConfigProperty("OPCION_SI").toUpperCase());

        registro.setPrimeraVez(imp == null);

        if (!validarSirc(registro)) {
            registro.setResultado(mensajes.getString("impresion.firma.digital.error.irg.estado.invalido"));
            return false;
        }

        if (registro.getPrimeraVez() && !copiaRegistrador) {
            if (registro.getOficinaAdscritaAutorizada()
                    && (Rcd.class.getSimpleName().equalsIgnoreCase(registro.getTipoRegistro())
                    || Rcn.class.getSimpleName().equalsIgnoreCase(registro.getTipoRegistro()))) {
                registro.setResultado(mensajes.getString("impresion.firma.digital.alerta.oficina.autorizada"));
            }
        }

        registro.setValidoImpresion(Boolean.TRUE);

        return true;
    }

    /**
     * <p>
     * Valida la existencia y estado del registro en a imprimir es la tabla sirc
     * correspondiente.</p>
     * <p>
     * Si el registro no existe en la tabla sirc correspondiente el registro es
     * valido para imprimir.</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en la validación de
     * RCM</li>
     * </ul>
     * <p>José Polo - 2017-09-18.</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en la validación de
     * RCN</li>
     * </ul>
     * <p>José Polo - 2017-09-21.</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en la validación de
     * RCD</li>
     * </ul>
     * <p>José Polo - 2017-10-02.</p>
     *
     * @param registro datos básicos del registro civil a validar.
     *
     * @return {@code true} si el registro es valido para imprimir
     */
    public boolean validarSirc(ImprimirRCXFirmaDigitalDTO registro) {
        boolean valido = true;

        if (Rcd.class.getSimpleName().equalsIgnoreCase(registro.getTipoRegistro())) {

            SircRCD r = null;
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                SircGenericController<SircRCD> dao = new SircGenericController<SircRCD>(SircRCD.class, this.oficinaUsuario, this.usuario);

                r = dao.find("SircRCD.findBySerialAndFechaInscripcion",
                        new String[]{"serial", "fechaInscripcion"},
                        String.format("%10s", registro.getSerial()).replace(" ", "0"),
                        registro.getFechaInscripcion());
            } else {
                try {
                    List<SircRCD> sircRCDList = ConsultarWebServiceRCD.buscarSerialSircRCD(registro.getSerial(),
                            registro.getFechaInscripcion());
                    if (sircRCDList != null && !sircRCDList.isEmpty()) {
                        if (sircRCDList.size() > 1) {
                            Object[] messageArguments = {"ImpresionRCXFirmaDigitalService.validarSirc", registro.getSerial()
                                + " " + registro.getFechaInscripcion()};
                            LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                        }
                        r = sircRCDList.get(0);
                    }
                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }
            }
            if (r != null
                    && (r.getEstado().toUpperCase().contains(SIRC_ESTADO_INVALIDO.toUpperCase())
                    || r.getEstado().toUpperCase().contains(SIRC_ESTADO_INVALIDO_TILDE.toUpperCase()))) {
                valido = false;
            }
        } else if (Rcm.class.getSimpleName().equalsIgnoreCase(registro.getTipoRegistro())) {
            SircRCM r = null;

            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                SircGenericController<SircRCM> dao = new SircGenericController<SircRCM>(SircRCM.class, this.oficinaUsuario, this.usuario);

                r = dao.find("SircRCM.findBySerialAndFechaInscripcion",
                        new String[]{"serial", "fechaInscripcion"},
                        String.format("%10s", registro.getSerial()).replace(" ", "0"),
                        registro.getFechaInscripcion());

            } else {
                List<SircRCM> sircList = null;
                try {
                    sircList = ConsultarWebServiceRCM.buscarSerialSircRCM(registro.getSerial(),
                            registro.getFechaInscripcion());

                    if (sircList != null && !sircList.isEmpty()) {
                        if (sircList.size() > 1) {
                            Object[] messageArguments = {"ImpresionRCXFirmaDigitalService.validarSirc", registro.getSerial()
                                + " " + registro.getFechaInscripcion()};
                            LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                        }
                        r = sircList.get(0);
                    }
                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }
            }
            if (r != null
                    && (r.getEstado().toUpperCase().contains(SIRC_ESTADO_INVALIDO.toUpperCase())
                    || r.getEstado().toUpperCase().contains(SIRC_ESTADO_INVALIDO_TILDE.toUpperCase()))) {
                valido = false;
            }
        } else if (Rcn.class.getSimpleName().equalsIgnoreCase(registro.getTipoRegistro())) {
            SircRCNNuip r = null;
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

                SircGenericController<SircRCNNuip> dao = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, this.oficinaUsuario,
                        this.usuario);

                r = dao.find("SircRCNNuip.findBySerialAndFechaInscripcion",
                        new String[]{"serial", "fechaInscripcion"},
                        String.format("%10s", registro.getSerial()).replace(" ", "0"),
                        registro.getFechaInscripcion());

            } else {
                try {
                    List<SircRCNNuip> sircRCNNuipList = ConsultarWebServiceRCN.buscarSerialSircRCN(registro.getSerial(),
                            registro.getFechaInscripcion());

                    if (sircRCNNuipList != null && !sircRCNNuipList.isEmpty()) {
                        if (sircRCNNuipList.size() > 1) {
                            Object[] messageArguments = {"ImpresionRCXFirmaDigitalService.validarSirc", registro.getSerial()
                                + " " + registro.getFechaInscripcion()};
                            LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                        }
                        r = sircRCNNuipList.get(0);
                    }
                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }
            }
            if (r != null
                    && (r.getEstado().toUpperCase().contains(SIRC_ESTADO_INVALIDO.toUpperCase())
                    || r.getEstado().toUpperCase().contains(SIRC_ESTADO_INVALIDO_TILDE.toUpperCase()))) {
                valido = false;
            }
        }

        return valido;
    }

    /**
     * <p>
     * Guarda los datos de la impresión realizada.</p>
     *
     * <p>
     * Si hay información de pago (parámetro {@code informacionPago} diferente
     * de nulo) se graba la información del pago en la tabla
     * correspondiente.</p>
     *
     * @param tipoRegistro Tipo de registro civil impreso.
     *
     * @param oficinaRegistro Código de la oficina del registro civil impreso.
     *
     * @param serial Número de serial del registro civil impreso.
     *
     * @param fechaInscription Fecha de inscripción del registro civil impreso.
     *
     * @param tipoSolicitante Tipo de solicitante (Natural o Jurídico).
     *
     * @param claseDocSolitante Clase de documento de identidad del solicitante.
     *
     * @param numDocSolicitante Número de documento de identidad del
     * solicitante.
     *
     * @param apellido1Solicitante Primer apellido del solicitante.
     *
     * @param apellido2Solicitante Segundo apellido del solicitante.
     *
     * @param nombre1Solicitante Primer nombre del solicitante.
     *
     * @param nombre2Solicitante Segundo nombre del solicitante.
     *
     * @param empresaSolicitante Nombre de la empresa solicitante.
     *
     * @param motivoSolicitud Motivo de solicitud de impresión.
     *
     * @param primeraVez Indica si la impresión es de primera vez o no.
     *
     * @param resultadoSatisfactorio Indica si la impresión fue exitosa o no.
     *
     * @param comentario Comentario del usuario sobre la impresión.
     *
     * @param usuario Usuario que realizó la impresión.
     *
     * @param oficinaUsuario Código de la oficina del usuario que realizó la
     * impresión.
     *
     * @param informacionPago objeto con la información del pago de la
     * impresión. {@code null} si no hay información de pago.
     *
     * @return {@code true} si la impresión fue exitosa.
     * @throws java.lang.Exception
     */
    public boolean grabarImpresion(String tipoRegistro, String oficinaRegistro,
            String serial, Date fechaInscription, Character tipoSolicitante,
            String claseDocSolitante, String numDocSolicitante,
            String apellido1Solicitante, String apellido2Solicitante, String nombre1Solicitante, String nombre2Solicitante,
            String empresaSolicitante, String motivoSolicitud, boolean primeraVez, boolean resultadoSatisfactorio,
            String comentario, String usuario, String oficinaUsuario, InformacionPago informacionPago) throws Exception {
        boolean hecho;

        ImpresionRCXFirmaDigital imp = new ImpresionRCXFirmaDigital();
        imp.setTipoRegistro(tipoRegistro);
        imp.setCodOficinaRegistro(oficinaRegistro);
        imp.setSerial(serial);
        imp.setFechaInscripcion(fechaInscription);
        imp.setTipoSolicitante(tipoSolicitante);
        imp.setClaseDocSolicitante(claseDocSolitante);
        imp.setNumDocSolicitante(numDocSolicitante);
        imp.setPrimerApellidoSolicitante(apellido1Solicitante != null ? apellido1Solicitante.toUpperCase() : null);
        imp.setSegundoApellidoSolicitante(apellido2Solicitante != null ? apellido2Solicitante.toUpperCase() : null);
        imp.setPrimerNombreSolicitante(nombre1Solicitante != null ? nombre1Solicitante.toUpperCase() : null);
        imp.setSegundoNombreSolicitante(nombre2Solicitante != null ? nombre2Solicitante.toUpperCase() : null);
        imp.setNombreEmpresa(empresaSolicitante != null ? empresaSolicitante.toUpperCase() : null);
        imp.setMotivoSolicitud(motivoSolicitud != null ? motivoSolicitud.toUpperCase() : null);
        imp.setPrimeraVez(primeraVez ? PropertyGetter.getConfigProperty("OPCION_SI") : PropertyGetter.getConfigProperty("OPCION_NO"));
        imp.setImpresionSatisfactoria(resultadoSatisfactorio ? PropertyGetter.getConfigProperty("OPCION_SI") : PropertyGetter.getConfigProperty("OPCION_NO"));
        imp.setFechaYHora(new Date());
        imp.setComentario(comentario != null ? comentario.toUpperCase() : null);
        imp.setUsuario(usuario);
        imp.setCodOficinaUsuario(oficinaUsuario);

        JpaGenericController<ImpresionRCXFirmaDigital> dao = new JpaGenericController<ImpresionRCXFirmaDigital>(ImpresionRCXFirmaDigital.class);

        hecho = dao.create(imp);

        if (informacionPago != null) {
            informacionPago.setIdRegistro(imp.getId());

            JpaGenericController<InformacionPago> daoPago = new JpaGenericController<InformacionPago>(InformacionPago.class);
            daoPago.create(informacionPago);
        }

        return hecho;
    }

    /**
     * <p>
     * Busca los nombres y apellidos asociados a la clase y número de documento
     * de identidad dados.</p>
     *
     * <p>
     * Los nombres y apellidos los retorna de acuerdo a la siguiente estructura:
     * apellido1;apellido2;nombre1;nombre2.</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircTI</li>
     * </ul>
     * <p>José Polo - 2017-11-08.</p>
     * 
     * @param claseDoc clase de documento a buscar.
     *
     * @param numDoc número de documento a buscar.
     *
     * @param currentLocale archivo de localización
     *
     * @return una string con los nombres y apellidos del document consultado,
     * nulo cuando el tipo de documento no aplica.
     * @throws java.lang.Exception
     */
    public String buscarDatosSolicitante(String claseDoc, String numDoc, Locale currentLocale) throws Exception {
        ResourceBundle mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
        MessageFormat formatter = new MessageFormat("", currentLocale);

        String resultado = null;

        if (TIPO_DOCUMENTO_CEDULA.equals(claseDoc)
                || TIPO_DOCUMENTO_TARJETA_IDENTIDAD.equals(claseDoc)) {
            NumDocValidations n = new NumDocValidations(currentLocale);

            if (!n.validarNumDocClase(claseDoc, numDoc)) {
                JpaGenericController<ClaseDoc> daoClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                ClaseDoc c = daoClaseDoc.find(claseDoc);

                formatter.applyPattern(mensajes.getString("error.validar.numdoc.digitos"));

                throw new Exception(formatter.format(new Object[]{numDoc, c.getDescripcion().trim()}));
            }

            if (TIPO_DOCUMENTO_CEDULA.equals(claseDoc)) {
                JpaGenericController<Ani> dao = new JpaGenericController<Ani>(Ani.class);
                Ani a = dao.find(new Long(numDoc));

                if (a == null) {
                    JpaGenericController<ClaseDoc> daoClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                    ClaseDoc c = daoClaseDoc.find(claseDoc);

                    formatter.applyPattern(mensajes.getString("num.doc.error.clase.no.encontrado"));

                    throw new Exception(formatter.format(new Object[]{c.getDescripcion().trim(), numDoc}));
                }

                if (!(new Integer(PropertyGetter.getConfigProperty("VIGENCIA_VIGENTE"))).equals(a.getVIGId())
                        && !(new Integer(PropertyGetter.getConfigProperty("VIGENCIA_BAJA_POR_PERDIDA_O_SUSPENSION_DE_LOS_DERECHOS_POLITICOS"))).equals(a.getVIGId())) {
                    throw new Exception(mensajes.getString("num.doc.error.vigecia.invalida"));
                }

                resultado = a.getANIApellido1() + ";"
                        + (a.getANIApellido2() != null && !a.getANIApellido2().trim().isEmpty() ? a.getANIApellido2() : "") + ";"
                        + a.getANINombre1() + ";"
                        + (a.getANINombre2() != null && !a.getANINombre2().trim().isEmpty() ? a.getANINombre2() : "");
            } else if (TIPO_DOCUMENTO_TARJETA_IDENTIDAD.equals(claseDoc)) {
                SircTI ti = null;
                if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                    SircGenericController<SircTI> daoTI = new SircGenericController<SircTI>(SircTI.class, this.oficinaUsuario, this.usuario);
                    Map<String, Object> map = new HashMap<String, Object>();
                    map.put("numDocIdentidad", numDoc);
                    ti = daoTI.find("SircTI.findByNumDocIdentidad", map);
                } else {
                    try {
                        List<SircTI> sircTIList = ConsultarWebServiceTI.buscarNumDocTI(numDoc);
                        if (sircTIList != null && !sircTIList.isEmpty()) {
                            if (sircTIList.size() > 1) {
                                Object[] messageArguments = {"ImpresionRCXFirmaDigitalService.buscarDatosSolicitante", numDoc};
                                LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                            }
                            ti = sircTIList.get(0);
                        }
                    } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                        LOG.log(Level.SEVERE, null, ex);
                    }
                }
                if (ti == null) {
                    JpaGenericController<ClaseDoc> daoClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                    ClaseDoc c = daoClaseDoc.find(claseDoc);

                    formatter.applyPattern(mensajes.getString("num.doc.error.clase.no.encontrado"));

                    throw new Exception(formatter.format(new Object[]{c.getDescripcion().trim(), numDoc}));
                }

                resultado = ti.getApellido1() + ";"
                        + (ti.getApellido2() != null && !ti.getApellido2().trim().isEmpty() ? ti.getApellido2() : "") + ";"
                        + ti.getNombre1() + ";"
                        + (ti.getNombre2() != null && !ti.getNombre2().trim().isEmpty() ? ti.getNombre2() : "");
            }
        }

        return resultado;
    }
}
