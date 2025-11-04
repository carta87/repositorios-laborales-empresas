/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.cucomunes;

import co.gov.rnec.srcw.business.postgrabacionrcm.PostGrabarExpedirRCMBean;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ActualizacionesSirc;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.TipoAntecedenteNotaRCx;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotasUtilities;
import co.gov.rnec.srcw.utilities.NotasUtilities.NotaConInfoAdicional;
import co.gov.rnec.srcw.utilities.RcXDataModel;
import java.io.Serializable;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

/**
 *
 * @author Henry
 */
@ManagedBean(name = "notasBean")
@ViewScoped
public class NotasBean implements Serializable {

    private final static String NOTA_REEMPLAZADO_POR = PropertyGetter.getConfigProperty("NOTA_REEMPLAZADO");
    private final static String NOTA_REEMPLAZADA_A = PropertyGetter.getConfigProperty("NOTA_REEMPLAZO");

    // <editor-fold desc="Declarar Variables genericas" defaultstate="collapsed">
    /**
     * DAO que realiza consultas sobre la tabla tipoAntecedenteNotaRCx
     */
    private JpaGenericController<TipoAntecedenteNotaRCx> daoTipoAntecedenteNotaRCx;
    // </editor-fold>

    // <editor-fold desc="Declarar Variables RCD" defaultstate="collapsed">
    /**
     * Lista que contiente las notas para postGrabacion RCD
     */
    private List<TipoAntecedenteNotaRCx> notasRCD;

    /**
     * Lista que contiene la notas con info adicional para RCD
     */
    private List<NotaConInfoAdicional> notasConInfoAdicionalRCDList;

    /**
     * Lista que contiene la notas con info adicional seleccionadas para RCD
     */
    private List<NotaConInfoAdicional> notasConInfoAdicionalRCDSeleccionadasList;
    // </editor-fold>

    // <editor-fold desc="Declarar Variables RCM" defaultstate="collapsed">
    /**
     * Lista que contiente las notas para postGrabacion RCD
     */
    private List<TipoAntecedenteNotaRCx> notasRCM;

    /**
     * Lista que contiene la notas con info adicional para RCD
     */
    private List<NotaConInfoAdicional> notasConInfoAdicionalRCMList;

    /**
     * Lista que contiene la notas con info adicional seleccionadas para RCD
     */
    private List<NotaConInfoAdicional> notasConInfoAdicionalRCMSeleccionadasList;
    // </editor-fold>

    // <editor-fold desc="Declarar Variables reemplazo RCM" defaultstate="collapsed">
    /**
     * Lista que contiente las notas para postGrabacion RCD
     */
    private List<TipoAntecedenteNotaRCx> notasRCMReemplazo;

    /**
     * Lista que contiene la notas con info adicional para RCD
     */
    private List<NotaConInfoAdicional> notasConInfoAdicionalRCMListReemplazo;

    /**
     * Lista que contiene la notas con info adicional seleccionadas para RCD
     */
    private List<NotaConInfoAdicional> notasConInfoAdicionalRCMSeleccionadasListReemplazo;
    // </editor-fold>

    // <editor-fold desc="Post Construct" defaultstate="collapsed">
    @PostConstruct
    public void init() {
        daoTipoAntecedenteNotaRCx = new JpaGenericController<TipoAntecedenteNotaRCx>(TipoAntecedenteNotaRCx.class);
        notasRCD = new ArrayList<TipoAntecedenteNotaRCx>();
        notasRCM = new ArrayList<TipoAntecedenteNotaRCx>();
    }
    // </editor-fold>    

    // <editor-fold desc="Metodos RCD" defaultstate="collapsed">
    /**
     * Inicializa la lista de notas RCD disponibles
     *
     * @param tipoRC el tipo de regisro
     * @param tipoEventoRCX el tipo de evento RCX
     * @param codigoTipoDocAntecedente el codigo del tipo de documento
     * antecedente seleccionado
     */
    public void inicializarNotasRCD(String tipoRC, String tipoEventoRCX, String codigoTipoDocAntecedente) {
        notasRCD = obtenerListaNotas(tipoRC, tipoEventoRCX, codigoTipoDocAntecedente);
        notasConInfoAdicionalRCDSeleccionadasList = new ArrayList<NotaConInfoAdicional>();
        notasConInfoAdicionalRCDList = NotasUtilities.obtenerNotasConInfoAdicional(notasRCD);
    }

    public void limpiarNotasRCD() {
        notasRCD = new ArrayList<TipoAntecedenteNotaRCx>();
        notasConInfoAdicionalRCDSeleccionadasList = new ArrayList<NotaConInfoAdicional>();
        notasConInfoAdicionalRCDList = new ArrayList<NotaConInfoAdicional>();
    }

    /**
     * Elimina una nota del registro RCD
     *
     * @param rcd El registro RCD
     * @param codigoNota el codigo de la nota a eliminar
     * @return El registro RCD con la nota ya eliminada
     */
    public Rcd eliminarNotaDeRCD(Rcd rcd, Integer codigoNota) {
        Rcd rcdConNotaEliminada = NotasUtilities.eliminarNotaDeRcx(
                new RcXDataModel(rcd), (rcd.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(rcd.getFechaInscripcion(), "dd/MM/yyyy") : rcd.getFechaInscripcionINV()), codigoNota).getRcd();
        if (rcdConNotaEliminada != null) {
            return rcdConNotaEliminada;
        }
        return rcd;
    }

    /**
     * Actualiza la nota "Reemplazado Por" del registro reemplazado
     *
     * @param rcdReemplazado EL registro reemplazado
     * @param rcdNuevo El registro nuevo (el que reemplazo)
     */
    public void actualizarNotaRCDReemplazadoPor(Rcd rcdReemplazado, Rcd rcdNuevo) {
        //Eliminar la nota "Reemplazado Por" del rcd reemplazado
        rcdReemplazado = eliminarNotaDeRCD(rcdReemplazado, Integer.parseInt(NOTA_REEMPLAZADO_POR));

        //Armar la descripcion de la nota "Reemplazado Por" con el serial y la fecha de inscripcion del rcd nuevo
        String fechaInscNuevoSinSlash = rcdNuevo.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(rcdNuevo.getFechaInscripcion(), "ddMMyyyy") : rcdNuevo.getFechaInscripcionINV().replaceAll("/", "");
        String descripcionNota = "Serial;" + ajustarLongitud(rcdNuevo.getSerial(), 10) + ";Fecha de Inscripcion;" + fechaInscNuevoSinSlash;

        //Agregar nuevamente la nota "Reemplazado Por" al rcd nuevo
        agregarNotaARCD(rcdReemplazado, rcdNuevo.getFechaInscripcionINV(), Integer.parseInt(NOTA_REEMPLAZADO_POR), descripcionNota, true);
    }

    /**
     * Actualiza la nota "Reemplazado Por" del registro ActualizacionesSirc
     * asociado al registro SircRcd reemplazado
     *
     * @param actualizacionesSirc
     * @param rcdNuevo El registro nuevo (el que reemplazo)
     */
    public void actualizarNotaRCDReemplazadoPor(ActualizacionesSirc actualizacionesSirc, Rcd rcdNuevo) {
        //Crear una nueva instacia de nota
        Notas nota = new Notas();
        //Asignarle el codigo de "Reemplazado Por"
        nota.setCodNota(Integer.parseInt(NOTA_REEMPLAZADO_POR));
        //Armar la descripcion de la nota "Reemplazado Por" con el serial y la fecha de inscripcion del rcd nuevo
        String fechaInscNuevoSinSlash = rcdNuevo.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(rcdNuevo.getFechaInscripcion(), "ddMMyyyy") : rcdNuevo.getFechaInscripcionINV().replaceAll("/", "");
        String descripcionNota = "Serial;" + ajustarLongitud(rcdNuevo.getSerial(), 10) + ";Fecha de Inscripcion;" + fechaInscNuevoSinSlash;
        //Asignar la descripcion de la nota
        nota.setDescripcionNota(descripcionNota);
        //Establecer la nota
        actualizacionesSirc.setNota(nota);
        //Establecer la descripcion de la nota
        actualizacionesSirc.setDescripcionNota(descripcionNota);
    }

    /**
     * Actualiza la nota "Reemplazado Por" del registro reemplazado
     *
     * @param rcdReemplazado EL registro reemplazado
     * @param rcdNuevo El registro nuevo (el que reemplazo)
     */
    public void actualizarNotaRCDReemplazaA(Rcd rcdReemplazado, Rcd rcdNuevo) {
        //Eliminar la nota "Reemplaza A" del rcd nuevo
        rcdNuevo = eliminarNotaDeRCD(rcdNuevo, Integer.parseInt(NOTA_REEMPLAZADA_A));

        //Armar la descripcion de la nota "Reemplaza A" con el serial y la fecha de inscripcion del rcd reemplazado
        String fechaInscReemplazadoSinSlash = rcdReemplazado.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(rcdReemplazado.getFechaInscripcion(), "ddMMyyyy") : rcdReemplazado.getFechaInscripcionINV().replaceAll("/", "");
        String descripcionNota = "Serial;" + ajustarLongitud(rcdReemplazado.getSerial(), 10) + ";Fecha de Inscripcion;" + fechaInscReemplazadoSinSlash;

        //Agregar nuevamente la nota "Reemplaza A" al rcd nuevo
        agregarNotaARCD(rcdNuevo, rcdNuevo.getFechaInscripcionINV(), Integer.parseInt(NOTA_REEMPLAZADA_A), descripcionNota, true);

    }

    /**
     * Actualiza la nota "Reemplazado Por" del registro reemplazado
     *
     * @param sircRcdReemplazado EL registro reemplazado
     * @param rcdNuevo El registro nuevo (el que reemplazo)
     */
    public void actualizarNotaRCDReemplazaA(SircRCD sircRcdReemplazado, Rcd rcdNuevo) {
        //Eliminar la nota "Reemplaza A" del rcd nuevo
        rcdNuevo = eliminarNotaDeRCD(rcdNuevo, Integer.parseInt(NOTA_REEMPLAZADA_A));

        //Armar la descripcion de la nota "Reemplaza A" con el serial y la fecha de inscripcion del sircRCD reemplazado        
        String fechaInscripcionSircRCD = "";
        if (sircRcdReemplazado.getFechaInscripcion() != null) {
            DateFormat df = new SimpleDateFormat("ddMMyyyy");
            fechaInscripcionSircRCD = df.format(sircRcdReemplazado.getFechaInscripcion());
        }
        String descripcionNota = "Serial;" + ajustarLongitud(sircRcdReemplazado.getSerial(), 10) + ";Fecha de Inscripcion;" + fechaInscripcionSircRCD;

        //Agregar nuevamente la nota "Reemplaza A" al rcd nuevo
        agregarNotaARCD(rcdNuevo, rcdNuevo.getFechaInscripcionINV(), Integer.parseInt(NOTA_REEMPLAZADA_A), descripcionNota, true);
    }

    /**
     * Agrega una nota al registro RCD
     *
     * @param fechaAsignacion
     * @param codigo
     * @param infoAdicional
     * @param tieneFirma
     * @param rcd El registro Rcd al cual se le va a agregar la nota
     * @return
     */
    public Rcd agregarNotaARCD(
            Rcd rcd, String fechaAsignacion,
            Integer codigo,
            String infoAdicional,
            Boolean tieneFirma) {
        RcXDataModel rcdDataModel = new RcXDataModel(rcd);
        //Agregar la nota seleccionada
        NotasUtilities.agregarNotaARCXDataModel(
                rcdDataModel,
                fechaAsignacion,
                codigo,
                infoAdicional,
                tieneFirma);
        rcd = rcdDataModel.getRcd();
        return rcd;
    }

    /**
     * Agrega las notas seleccionadas de la lista al registro RCD
     *
     * @param rcd el registro RCD al cual se le van a agregar las notas
     * seleccionadas
     */
    public void agregarNotasSeleccionadasARCD(Rcd rcd) {
        //Recorre la lista de las notas seleccionadas
        for (NotaConInfoAdicional notaSeleccionada : notasConInfoAdicionalRCDSeleccionadasList) {
            if (notaSeleccionada.getCodigo() != null) {
                RcXDataModel rcdDataModel = new RcXDataModel(rcd);
                //Agregar la nota seleccionada
                NotasUtilities.agregarNotaARCXDataModel(
                        rcdDataModel,
                        rcd.getFechaInscripcionINV(),
                        notaSeleccionada.getCodigo(),
                        notaSeleccionada.getDescripcionAdicional(),
                        notaSeleccionada.isTieneFirma());
                rcd = rcdDataModel.getRcd();
            }
        }
    }

    public boolean alMenosUnaNotaNoTieneFirma(Rcd rcd) {
        List<NotaConInfoAdicional> notasConInfoAdicList
                = NotasUtilities.obtenerNotasConInfoAdicional(rcd.getNotas());
        if (notasConInfoAdicList != null) {
            for (NotaConInfoAdicional notaConInfoAdicional : notasConInfoAdicList) {
                if (!notaConInfoAdicional.isTieneFirma()) {
                    return true;
                }
            }
        }
        return false;
    }
    // </editor-fold>

    // <editor-fold desc="Metodos RCM" defaultstate="collapsed">
    /**
     * Inicializa la lista de notas RCM disponibles
     *
     * @param tipoRC el tipo de regisro
     * @param tipoEventoRCX el tipo de evento RCX
     * @param codigoTipoDocAntecedente el codigo del tipo de documento
     * antecedente seleccionado
     */
    public void inicializarNotasRCM(String tipoRC, String tipoEventoRCX, String codigoTipoDocAntecedente) {
        notasRCM = obtenerListaNotas(tipoRC, tipoEventoRCX, codigoTipoDocAntecedente);
        notasConInfoAdicionalRCMSeleccionadasList = new ArrayList<NotaConInfoAdicional>();
        notasConInfoAdicionalRCMList = NotasUtilities.obtenerNotasConInfoAdicional(notasRCM);
    }

    public void limpiarNotasRCM() {
        notasRCM = new ArrayList<TipoAntecedenteNotaRCx>();
        notasConInfoAdicionalRCMSeleccionadasList = new ArrayList<NotaConInfoAdicional>();
        notasConInfoAdicionalRCMList = new ArrayList<NotaConInfoAdicional>();
    }

    /**
     * Agrega una nota al registro RCM
     *
     * @param fechaAsignacion
     * @param codigo
     * @param infoAdicional
     * @param tieneFirma
     * @param rcm El registro Rcm al cual se le va a agregar la nota
     * @return
     */
    public Rcm agregarNotaARCM(
            Rcm rcm, String fechaAsignacion,
            Integer codigo,
            String infoAdicional,
            Boolean tieneFirma) {
        RcXDataModel rcxDataModel = new RcXDataModel(rcm);
        //Agregar la nota seleccionada
        NotasUtilities.agregarNotaARCXDataModel(
                rcxDataModel,
                fechaAsignacion,
                codigo,
                infoAdicional,
                tieneFirma);
        rcm = rcxDataModel.getRcm();
        return rcm;
    }

    /**
     * Agrega las notas seleccionadas de la lista al registro RCM
     *
     * @param rcm registro RCM al cual se le van a agregar las notas
     * seleccionadas
     */
    public void agregarNotasSeleccionadasARCM(Rcm rcm) {
        String fechaTemporal = null;
        if (notasConInfoAdicionalRCMSeleccionadasList != null) {
            //Recorre la lista de las notas seleccionadas
            for (NotaConInfoAdicional notaSeleccionada : notasConInfoAdicionalRCMSeleccionadasList) {
                if (notaSeleccionada.getCodigo() != null) {
                    RcXDataModel rcdDataModel = new RcXDataModel(rcm);
                    //Agregar la nota seleccionada
                    if (rcm.getFechaInscripcionINV() != null && rcm.getFechaInscripcionINV().length() > 0) {
                        fechaTemporal = rcm.getFechaInscripcionINV();
                    } else {
                        fechaTemporal = obtenerFechaFormateadaParaConsulta(rcm.getFechaInscripcion());
                    }
                    NotasUtilities.agregarNotaARCXDataModel(
                            rcdDataModel,
                            fechaTemporal,
                            notaSeleccionada.getCodigo(),
                            notaSeleccionada.getDescripcionAdicional(),
                            notaSeleccionada.isTieneFirma());
                    rcm = rcdDataModel.getRcm();
                }
            }
        }

        if (notasConInfoAdicionalRCMSeleccionadasListReemplazo != null) {
            //Recorre la lista de las notas seleccionadas
            for (NotaConInfoAdicional notaSeleccionada : notasConInfoAdicionalRCMSeleccionadasListReemplazo) {
                if (notaSeleccionada.getCodigo() != null) {
                    RcXDataModel rcdDataModel = new RcXDataModel(rcm);
                    //Agregar la nota seleccionada
                    if (rcm.getFechaInscripcionINV() != null && rcm.getFechaInscripcionINV().length() > 0) {
                        fechaTemporal = rcm.getFechaInscripcionINV();
                    } else {
                        fechaTemporal = obtenerFechaFormateadaParaConsulta(rcm.getFechaInscripcion());
                    }
                    NotasUtilities.agregarNotaARCXDataModel(
                            rcdDataModel,
                            fechaTemporal,
                            notaSeleccionada.getCodigo(),
                            notaSeleccionada.getDescripcionAdicional(),
                            notaSeleccionada.isTieneFirma());
                    rcm = rcdDataModel.getRcm();
                }
            }
        }
    }

    public String obtenerFechaFormateadaParaConsulta(Date fecha) {
        if (fecha != null) {
            DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
            String fechaFormateada = df.format(fecha);
            return fechaFormateada;
        }
        return null;
    }

    public String fechaddMMyyyy(Date fecha) {
        if (fecha != null) {
            DateFormat df = new SimpleDateFormat("dd/MM/yyyy");
            String fechaFormateada = df.format(fecha);
            return fechaFormateada;
        }
        return null;
    }

    public String formatearFechaDateddMMyyyy(Date fecha) {
        if (fecha != null) {
            DateFormat df = new SimpleDateFormat("ddMMyyyy");
            String fechaFormateada = df.format(fecha);
            return fechaFormateada;
        }
        return null;
    }

    public String formatearFechaStringddMMyyyy(String fecha) {
        if (fecha != null) {
            String[] partes = fecha.split("/");

            String fechaAsignacionSt = "null";
            if (partes.length == 3) {
                StringBuilder sbFecha = new StringBuilder();
                sbFecha.append(partes[0]);
                sbFecha.append(partes[1]);
                sbFecha.append(partes[2]);
                fechaAsignacionSt = sbFecha.toString();
            }
            return fechaAsignacionSt;
        }
        return null;
    }

    public String formatearFechaStringyyyyMMdd(String fecha) {
        if (fecha != null) {
            String[] partes = fecha.split("/");

            String fechaAsignacionSt = "null";
            if (partes.length == 3) {
                StringBuilder sbFecha = new StringBuilder();
                sbFecha.append(partes[2]);
                sbFecha.append(partes[1]);
                sbFecha.append(partes[0]);
                fechaAsignacionSt = sbFecha.toString();
            }
            return fechaAsignacionSt;
        }
        return null;
    }

    /**
     * Actualiza la nota "Reemplazado Por" del registro reemplazado
     *
     * @param rcmReemplazado EL registro reemplazado
     * @param rcmNuevo El registro nuevo (el que reemplazo)
     */
    public void actualizarNotaRCMReemplazadoPor(Rcm rcmReemplazado, Rcm rcmNuevo) {
        //Asigna la nota 73 de reemplazado por
        String fechaInscNuevoSinSlash = null;
        String fecha = null;
        //Eliminar la nota "Reemplazado Por" del rcm reemplazado
        rcmReemplazado = eliminarNotaDeRCM(rcmReemplazado, Integer.parseInt(NOTA_REEMPLAZADO_POR));

        //Armar la descripcion de la nota "Reemplazado Por" con el serial y la fecha de inscripcion del rcm nuevo
        if (rcmNuevo.getFechaInscripcionINV() != null && rcmNuevo.getFechaInscripcionINV().length() > 0) {
            fechaInscNuevoSinSlash = formatearFechaStringddMMyyyy(rcmNuevo.getFechaInscripcionINV());
        } else if (rcmNuevo.getFechaInscripcion() != null) {
            fechaInscNuevoSinSlash = formatearFechaDateddMMyyyy(rcmNuevo.getFechaInscripcion());
        }
        String descripcionNota = "Serial;" + ajustarLongitud(rcmNuevo.getSerial(), 10) + ";Fecha de Inscripcion;" + fechaInscNuevoSinSlash;

        if (rcmNuevo.getFechaInscripcionINV() != null && rcmNuevo.getFechaInscripcionINV().length() > 0) {
            fecha = rcmNuevo.getFechaInscripcionINV();
        } else if (rcmNuevo.getFechaInscripcion() != null) {
            fecha = fechaddMMyyyy(rcmNuevo.getFechaInscripcion());
        }

        //Agregar nuevamente la nota "Reemplazado Por" al rcm nuevo
        agregarNotaARCM(rcmReemplazado, fecha, Integer.parseInt(NOTA_REEMPLAZADO_POR), descripcionNota, true);
    }

    /**
     * Actualiza la nota "Reemplazado Por" del registro ActualizacionesSirc
     * asociado al registro SircRcm reemplazado
     *
     * @param actualizacionesSirc
     * @param rcmNuevo El registro nuevo (el que reemplazo)
     */
    public void actualizarNotaRCMReemplazadoPor(ActualizacionesSirc actualizacionesSirc, Rcm rcmNuevo) {
        String fechaInscNuevoSinSlash = null;
        //Crear una nueva instacia de nota
        Notas nota = new Notas();
        //Asignarle el codigo de "Reemplazado Por"
        nota.setCodNota(Integer.parseInt(NOTA_REEMPLAZADO_POR));
        //Armar la descripcion de la nota "Reemplazado Por" con el serial y la fecha de inscripcion del rcm nuevo
        if (rcmNuevo.getFechaInscripcionINV() != null && rcmNuevo.getFechaInscripcionINV().length() > 0) {
            fechaInscNuevoSinSlash = formatearFechaStringddMMyyyy(rcmNuevo.getFechaInscripcionINV());
        } else if (rcmNuevo.getFechaInscripcion() != null) {
            fechaInscNuevoSinSlash = formatearFechaDateddMMyyyy(rcmNuevo.getFechaInscripcion());
        }
        String descripcionNota = "Serial;" + ajustarLongitud(rcmNuevo.getSerial(), 10) + ";Fecha de Inscripcion;" + fechaInscNuevoSinSlash;
        //Asignar la descripcion de la nota
        nota.setDescripcionNota(descripcionNota);
        //Establecer la nota
        actualizacionesSirc.setNota(nota);
        //Establecer la descripcion de la nota
        actualizacionesSirc.setDescripcionNota(descripcionNota);
    }

    /**
     * Actualiza la nota "Reemplazado Por" del registro reemplazado
     *
     * @param rcmReemplazado EL registro reemplazado
     * @param rcmNuevo El registro nuevo (el que reemplazo)
     */
    public void actualizarNotaRCMReemplazaA(Rcm rcmReemplazado, Rcm rcmNuevo) {
        //Asigna la nota 73 de reemplaza a 
        String fechaInscReemplazadoSinSlash = null;
        String fecha = null;
        //Eliminar la nota "Reemplaza A" del rcm nuevo
        rcmNuevo = eliminarNotaDeRCM(rcmNuevo, Integer.parseInt(NOTA_REEMPLAZADA_A));

        //Armar la descripcion de la nota "Reemplaza A" con el serial y la fecha de inscripcion del rcm reemplazado
        if (rcmReemplazado.getFechaInscripcionINV() != null && rcmReemplazado.getFechaInscripcionINV().length() > 0) {
            fechaInscReemplazadoSinSlash = formatearFechaStringddMMyyyy(rcmReemplazado.getFechaInscripcionINV());
        } else if (rcmReemplazado.getFechaInscripcion() != null) {
            fechaInscReemplazadoSinSlash = formatearFechaDateddMMyyyy(rcmReemplazado.getFechaInscripcion());
        }
        String descripcionNota = "Serial;" + ajustarLongitud(rcmReemplazado.getSerial(), 10) + ";Fecha de Inscripcion;" + fechaInscReemplazadoSinSlash;

        if (rcmNuevo.getFechaInscripcionINV() != null && rcmNuevo.getFechaInscripcionINV().length() > 0) {
            fecha = rcmNuevo.getFechaInscripcionINV();
        } else if (rcmNuevo.getFechaInscripcion() != null) {
            fecha = fechaddMMyyyy(rcmNuevo.getFechaInscripcion());
        }
        //Agregar nuevamente la nota "Reemplaza A" al rcm nuevo
        agregarNotaARCM(rcmNuevo, fecha, Integer.parseInt(NOTA_REEMPLAZADA_A), descripcionNota, true);

    }

    /**
     * Actualiza la nota "Reemplazado Por" del registro reemplazado
     *
     * @param sircRcmReemplazado EL registro reemplazado
     * @param rcmNuevo El registro nuevo (el que reemplazo)
     */
    public void actualizarNotaRCMReemplazaA(SircRCM sircRcmReemplazado, Rcm rcmNuevo) {
        //Eliminar la nota "Reemplaza A" del rcm nuevo
        String fecha = null;
        rcmNuevo = eliminarNotaDeRCM(rcmNuevo, Integer.parseInt(NOTA_REEMPLAZADA_A));

        //Armar la descripcion de la nota "Reemplaza A" con el serial y la fecha de inscripcion del sircRCM reemplazado        
        String fechaInscripcionSircRCM = "";
        if (sircRcmReemplazado.getFechaInscripcion() != null) {
            DateFormat df = new SimpleDateFormat("ddMMyyyy");
            fechaInscripcionSircRCM = df.format(sircRcmReemplazado.getFechaInscripcion());
        }
        String descripcionNota = "Serial;" + ajustarLongitud(sircRcmReemplazado.getSerial(), 10) + ";Fecha de Inscripcion;" + fechaInscripcionSircRCM;
        if (rcmNuevo.getFechaInscripcionINV() != null && rcmNuevo.getFechaInscripcionINV().length() > 0) {
            fecha = rcmNuevo.getFechaInscripcionINV();
        } else if (rcmNuevo.getFechaInscripcion() != null) {
            fecha = fechaddMMyyyy(rcmNuevo.getFechaInscripcion());
        }
        //Agregar nuevamente la nota "Reemplaza A" al rcm nuevo
        agregarNotaARCM(rcmNuevo, fecha, Integer.parseInt(NOTA_REEMPLAZADA_A), descripcionNota, true);
    }

    /**
     * Elimina una nota del registro RCM
     *
     * @param rcm El registro RCM
     * @param codigoNota el codigo de la nota a eliminar
     * @return El registro RCM con la nota ya eliminada
     */
    public Rcm eliminarNotaDeRCM(Rcm rcm, Integer codigoNota) {
        String fecha = null;
        if (rcm.getFechaInscripcionINV() != null && rcm.getFechaInscripcionINV().length() > 0) {
            fecha = rcm.getFechaInscripcionINV();
        } else {
            fecha = fechaddMMyyyy(rcm.getFechaInscripcion());
        }
        Rcm rcmConNotaEliminada = NotasUtilities.eliminarNotaDeRcx(
                new RcXDataModel(rcm), fecha, codigoNota).getRcm();
        if (rcmConNotaEliminada != null) {
            return rcmConNotaEliminada;
        }
        return rcm;
    }

    // <editor-fold desc="Obtener Fecha Formateada Para Notas" defaultstate="collapsed">
    /**
     * Obtiene la fecha formateada para agragarlo a una nota
     *
     * @param fecha La fecha a formatear
     * @return La fecha formateada
     */
    public Date obtenerFechaFormateadaParaNotas(Date fecha) {
        if (fecha != null) {
            DateFormat df = new SimpleDateFormat("yyyyMMdd");
            String fechaFormateadaString = df.format(fecha);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            sdf.setLenient(false);
            try {
                Date fechaFormateada = sdf.parse(fechaFormateadaString);
                return fechaFormateada;

            } catch (ParseException ex) {
                Logger.getLogger(PostGrabarExpedirRCMBean.class
                        .getName()).log(Level.SEVERE, null, ex);
            }
        }
        return null;

    }

    /**
     * Formatea la fecha a String para que se visualize de forma entendible
     *
     * @param fecha La fecha a formateaar
     * @return La fecha formateada
     */
    public String obtenerFechaFormateadaNotaSirc(Date fecha) {
        if (fecha != null) {
            DateFormat df = new SimpleDateFormat("ddMMyyyy");
            String fechaFormateada = df.format(fecha);
            return fechaFormateada;
        }
        return null;
    }
    // </editor-fold>
    // </editor-fold>  

    // <editor-fold desc="Metodos reemplazo RCM" defaultstate="collapsed">
    /**
     * Inicializa la lista de notas RCM disponibles
     *
     * @param tipoRC el tipo de regisro
     * @param tipoEventoRCX el tipo de evento RCX
     * @param codigoTipoDocAntecedente el codigo del tipo de documento
     * antecedente seleccionado
     */
    public void inicializarNotasRCMReemplazo(String tipoRC, String tipoEventoRCX, String codigoTipoDocAntecedente) {
        notasRCMReemplazo = obtenerListaNotas(tipoRC, tipoEventoRCX, codigoTipoDocAntecedente);
        notasConInfoAdicionalRCMSeleccionadasListReemplazo = new ArrayList<NotaConInfoAdicional>();
        notasConInfoAdicionalRCMListReemplazo = NotasUtilities.obtenerNotasConInfoAdicional(notasRCMReemplazo);
    }

    public void limpiarNotasRCMReemplazo() {
        notasRCMReemplazo = new ArrayList<TipoAntecedenteNotaRCx>();
        notasConInfoAdicionalRCMSeleccionadasListReemplazo = new ArrayList<NotaConInfoAdicional>();
        notasConInfoAdicionalRCMListReemplazo = new ArrayList<NotaConInfoAdicional>();
    }
    // </editor-fold>     

    // <editor-fold desc="Metodos actualizar nota reemplazo RCN" defaultstate="collapsed">
    /**
     * Actualiza la nota "Reemplazado Por" del registro reemplazado
     *
     * @param rcnReemplazado EL registro reemplazado
     * @param rcnNuevo El registro nuevo (el que reemplazo)
     */
    public void actualizarNotaRCNReemplazadoPor(Rcn rcnReemplazado, Rcn rcnNuevo) {
        //Asigna la nota 73 de reemplazado por
        String fechaInscNuevoSinSlash = null;
        String fecha = null;
        //Eliminar la nota "Reemplazado Por" del rcn reemplazado
        rcnReemplazado = eliminarNotaDeRCN(rcnReemplazado, Integer.parseInt(NOTA_REEMPLAZADO_POR));

        //Armar la descripcion de la nota "Reemplazado Por" con el serial y la fecha de inscripcion del rcn nuevo
        if (rcnNuevo.getFechaInscripcionINV() != null && rcnNuevo.getFechaInscripcionINV().length() > 0) {
            fechaInscNuevoSinSlash = formatearFechaStringddMMyyyy(rcnNuevo.getFechaInscripcionINV());
        } else if (rcnNuevo.getFechaInscripcion() != null) {
            fechaInscNuevoSinSlash = formatearFechaDateddMMyyyy(rcnNuevo.getFechaInscripcion());
        }
        String descripcionNota = "Serial;" + ajustarLongitud(rcnNuevo.getSerial(), 10) + ";Fecha de Inscripcion;" + fechaInscNuevoSinSlash;

        if (rcnNuevo.getFechaInscripcionINV() != null && rcnNuevo.getFechaInscripcionINV().length() > 0) {
            fecha = rcnNuevo.getFechaInscripcionINV();
        } else if (rcnNuevo.getFechaInscripcion() != null) {
            fecha = fechaddMMyyyy(rcnNuevo.getFechaInscripcion());
        }

        //Agregar nuevamente la nota "Reemplazado Por" al rcn nuevo
        agregarNotaARCN(rcnReemplazado, fecha, Integer.parseInt(NOTA_REEMPLAZADO_POR), descripcionNota, true);
    }
    
    /**
     * Actualiza la nota "Reemplazado Por" del registro ActualizacionesSirc
     * asociado al registro SircRcn reemplazado
     *
     * @param actualizacionesSirc
     * @param rcnNuevo El registro nuevo (el que reemplazo)
     */
    public void actualizarNotaRCNReemplazadoPor(ActualizacionesSirc actualizacionesSirc, Rcn rcnNuevo) {
        //Crear una nueva instacia de nota
        Notas nota = new Notas();
        //Asignarle el codigo de "Reemplazado Por"
        nota.setCodNota(Integer.parseInt(NOTA_REEMPLAZADO_POR));
        //Armar la descripcion de la nota "Reemplazado Por" con el serial y la fecha de inscripcion del rcn nuevo
        String fechaInscNuevoSinSlash = rcnNuevo.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(rcnNuevo.getFechaInscripcion(), "ddMMyyyy") : rcnNuevo.getFechaInscripcionINV().replaceAll("/", "");
        String descripcionNota = "Serial;" + ajustarLongitud(rcnNuevo.getSerial(), 10) + ";Fecha de Inscripcion;" + fechaInscNuevoSinSlash;
        //Asignar la descripcion de la nota
        nota.setDescripcionNota(descripcionNota);
        //Establecer la nota
        actualizacionesSirc.setNota(nota);
        //Establecer la descripcion de la nota
        actualizacionesSirc.setDescripcionNota(descripcionNota);
    }

    /**
     * Elimina una nota del registro RCN
     *
     * @param rcn El registro RCN
     * @param codigoNota el codigo de la nota a eliminar
     * @return El registro RCN con la nota ya eliminada
     */
    public Rcn eliminarNotaDeRCN(Rcn rcn, Integer codigoNota) {
        String fecha = null;
        if (rcn.getFechaInscripcionINV() != null && rcn.getFechaInscripcionINV().length() > 0) {
            fecha = rcn.getFechaInscripcionINV();
        } else {
            fecha = fechaddMMyyyy(rcn.getFechaInscripcion());
        }
        Rcn rcnConNotaEliminada = NotasUtilities.eliminarNotaDeRcx(
                new RcXDataModel(rcn), fecha, codigoNota).getRcn();
        if (rcnConNotaEliminada != null) {
            return rcnConNotaEliminada;
        }
        return rcn;
    }

    /**
     * Agrega una nota al registro RCN
     *
     * @param fechaAsignacion
     * @param codigo
     * @param infoAdicional
     * @param tieneFirma
     * @param rcn El registro Rcn al cual se le va a agregar la nota
     * @return
     */
    public Rcn agregarNotaARCN(
            Rcn rcn, String fechaAsignacion,
            Integer codigo,
            String infoAdicional,
            Boolean tieneFirma) {
        RcXDataModel rcxDataModel = new RcXDataModel(rcn);
        //Agregar la nota seleccionada
        NotasUtilities.agregarNotaARCXDataModel(
                rcxDataModel,
                fechaAsignacion,
                codigo,
                infoAdicional,
                tieneFirma);
        rcn = rcxDataModel.getRcn();
        return rcn;
    }
    // </editor-fold>

    // <editor-fold desc="Metodos genericos" defaultstate="collapsed">
    /**
     * Busca registros en la tabla "tipoAntecedenteNotaRCx" que sean de tipo
     * postGrabacion RCD
     *
     * @param tipoRC
     * @param tipoEventoRCX
     * @param codTipoDocAntecedente el codigo del tipo de documento antecedente
     * @return La lista de notas para postGrabacion RCD
     */
    private List<TipoAntecedenteNotaRCx> obtenerListaNotas(
            String tipoRC,
            String tipoEventoRCX,
            String codTipoDocAntecedente) {
        String namedQuery = "TipoAntecedenteNotaRCx.findByTipoRC_Evento_TipoDocAntecedente_Aplica";
        String[] parametros = {"tipoRC", "tipoEventoRCx", "codTipoDocAntecedente"};
        Object[] valores = new Object[3];
        valores[0] = tipoRC;
        valores[1] = tipoEventoRCX;
        valores[2] = codTipoDocAntecedente;
        List<TipoAntecedenteNotaRCx> tiposDeclaranteJuridico = daoTipoAntecedenteNotaRCx.findQuery(namedQuery, parametros, valores);
        return tiposDeclaranteJuridico;
    }

    /**
     * Se encarga de lanzar un mensaje en la pantalla
     *
     * @param tipo El tipo de mensaje a lanzar
     * @param titulo El titulo del mensaje
     * @param mensaje El contenido del mensaje
     */
    public void lanzarMensaje(FacesMessage.Severity tipo, String titulo, String mensaje) {
        FacesMessage msg = new FacesMessage(tipo, titulo, mensaje);
        FacesContext.getCurrentInstance().addMessage(null, msg);
    }
    
    /**
     *
     * Complementa los códigos según su longitud de la base de datos y lo
     * retorna a la creación de la ruta física de los archivos.
     *
     * @param codigo código a convertir
     * @param digitos digitod a relanar
     * @return Cadena ajustada con ceros a la izquierda
     *
     * Fecha Creación: 23/02/2016
     */
    public String ajustarLongitud(String codigo, Integer digitos) {

        Integer longitud = digitos - codigo.length();
        String complemento = "";

        for (int i = 0; i < longitud; i++) {
            complemento = complemento + "0";
        }

        codigo = complemento + codigo;

        return codigo;
    }
    // </editor-fold>

    // <editor-fold desc="Getters and setters RCD" defaultstate="collapsed">
    public List<TipoAntecedenteNotaRCx> getNotasRCD() {
        return notasRCD;
    }

    public void setNotasRCD(List<TipoAntecedenteNotaRCx> notasRCD) {
        this.notasRCD = notasRCD;
    }

    public List<NotaConInfoAdicional> getNotasConInfoAdicionalRCDList() {
        return notasConInfoAdicionalRCDList;
    }

    public void setNotasConInfoAdicionalRCDList(List<NotaConInfoAdicional> notasConInfoAdicionalRCDList) {
        this.notasConInfoAdicionalRCDList = notasConInfoAdicionalRCDList;
    }

    public List<NotaConInfoAdicional> getNotasConInfoAdicionalRCDSeleccionadasList() {
        return notasConInfoAdicionalRCDSeleccionadasList;
    }

    public void setNotasConInfoAdicionalRCDSeleccionadasList(List<NotaConInfoAdicional> notasConInfoAdicionalRCDSeleccionadasList) {
        this.notasConInfoAdicionalRCDSeleccionadasList = notasConInfoAdicionalRCDSeleccionadasList;
    }
    // </editor-fold>

    // <editor-fold desc="Getters and setters RCM" defaultstate="collapsed">
    public List<TipoAntecedenteNotaRCx> getNotasRCM() {
        return notasRCM;
    }

    public void setNotasRCM(List<TipoAntecedenteNotaRCx> notasRCM) {
        this.notasRCM = notasRCM;
    }

    public List<NotaConInfoAdicional> getNotasConInfoAdicionalRCMList() {
        return notasConInfoAdicionalRCMList;
    }

    public void setNotasConInfoAdicionalRCMList(List<NotaConInfoAdicional> notasConInfoAdicionalRCMList) {
        this.notasConInfoAdicionalRCMList = notasConInfoAdicionalRCMList;
    }

    public List<NotaConInfoAdicional> getNotasConInfoAdicionalRCMSeleccionadasList() {
        return notasConInfoAdicionalRCMSeleccionadasList;
    }

    public void setNotasConInfoAdicionalRCMSeleccionadasList(List<NotaConInfoAdicional> notasConInfoAdicionalRCmSeleccionadasList) {
        this.notasConInfoAdicionalRCMSeleccionadasList = notasConInfoAdicionalRCmSeleccionadasList;
    }
    // </editor-fold>

    // <editor-fold desc="Getters and setters reemplazo RCM" defaultstate="collapsed">
    public List<NotaConInfoAdicional> getNotasConInfoAdicionalRCMListReemplazo() {
        return notasConInfoAdicionalRCMListReemplazo;
    }

    public void setNotasConInfoAdicionalRCMListReemplazo(List<NotaConInfoAdicional> notasConInfoAdicionalRCMListReemplazo) {
        this.notasConInfoAdicionalRCMListReemplazo = notasConInfoAdicionalRCMListReemplazo;
    }

    public List<NotaConInfoAdicional> getNotasConInfoAdicionalRCMSeleccionadasListReemplazo() {
        return notasConInfoAdicionalRCMSeleccionadasListReemplazo;
    }

    public void setNotasConInfoAdicionalRCMSeleccionadasListReemplazo(List<NotaConInfoAdicional> notasConInfoAdicionalRCMSeleccionadasListReemplazo) {
        this.notasConInfoAdicionalRCMSeleccionadasListReemplazo = notasConInfoAdicionalRCMSeleccionadasListReemplazo;
    }
    // </editor-fold>

}
