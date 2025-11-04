/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.postgrabacionrcd;

import co.gov.rnec.srcw.datamodel.FechaInvalidaDataModel;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.TipoAntecedenteRCx;
import java.io.Serializable;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

/**
 * Bean encargado de realizar validaciones relacionadas con la postGrabacion de
 * un registro RCD
 *
 * @author Henry
 */
@ManagedBean(name = "validarBean")
@ViewScoped
public class ValidarBean extends ComunBean implements Serializable {

    // <editor-fold desc="Validar Existencia Registro por Clase y NumDoc" defaultstate="collapsed">
    /**
     * Valida la existencia de un RCD segun la clase y numero de documento
     *
     * @param documentoIdentidadInscrito
     * @param claseDocInscritoElegido
     * @return TRUE si existe un RCD ya registrado, FALSE si no existe el RCD
     */
    public boolean validarExistenciaRegistroPorClaseNumDoc(String claseDocInscritoElegido, String documentoIdentidadInscrito) {
        //Si es cedula agregarle ceros a la izquierda
        if (claseDocInscritoElegido.equals(TIPO_DOCUMENTO_CEDULA)) {
            documentoIdentidadInscrito = postGrabacionRCDConsultasBean.getSerialSIRC(documentoIdentidadInscrito);
        }
        //Buscar en RCD por clase y numero de documento                
        List<Rcd> regRCDCoincidentesClaseYNumeroDoc = postGrabacionRCDConsultasBean.buscarRegistrosRCDClaseYNumeroDoc(
                claseDocInscritoElegido, documentoIdentidadInscrito);
        //Si encontro registros RCD por clase y numero de documento...
        if (regRCDCoincidentesClaseYNumeroDoc != null && !regRCDCoincidentesClaseYNumeroDoc.isEmpty()) {
            return true;
        } else {
            //Buscar en VRCD (SircRCD) por clase y numero de documento
            List<SircRCD> regSircRCDCoincidentesClaseYNumeroDoc = postGrabacionRCDConsultasBean.buscarRegistrosSircRCDClaseYNumeroDoc(
                    claseDocInscritoElegido, documentoIdentidadInscrito);
            //Si encontro registros VRCD por clase y numero de documento...
            if (regSircRCDCoincidentesClaseYNumeroDoc != null && !regSircRCDCoincidentesClaseYNumeroDoc.isEmpty()) {
                return true;
            }
        }
        return false;
    }
    // </editor-fold>

    // <editor-fold desc="Validar Fecha de Inscripcion" defaultstate="collapsed">
    /**
     * Valida la fecha de inscripcion y agrega las observaciones
     * correspondientes
     *
     * @param fechaInscripcion La fecha de inscripcion del registro
     */
    public void validarFechaInscripcion(FechaInvalidaDataModel fechaInscripcion) {
        if (fechaInscripcionVacia(fechaInscripcion)) {
            agregarObservacionFechaInscripcionVacia();
        } else {
            eliminarObservacionFechaInscripcionVacia();
        }

        if (fechaInscripcionInvalida(fechaInscripcion)) {
            agregarObservacionFechaInscripcionInvalida();
        } else {
            eliminarObservacionFechaInscripcionInvalida();
            if (fechaInscripcionSuperiorAFechaActual(fechaInscripcion)) {
                agregarObservacionFechaInscripcionSuperiorAFechaActual();
            } else {
                eliminarObservacionFechaInscripcionSuperiorAFechaActual();
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Validar Fecha de Defuncion" defaultstate="collapsed">
    /**
     * Valida la fecha de defuncion y agrega las observaciones correspondientes
     *
     * @param fechaDefuncion La fecha de defuncion del registro
     */
    public void validarFechaDefuncion(FechaInvalidaDataModel fechaDefuncion) {
        if (fechaDefuncionInvalida(fechaDefuncion)) {
            agregarObservacionFechaDefuncionInvalida();
        } else {
            eliminarObservacionFechaDefuncionInvalida();
            if (fechaDefuncionSuperiorAFechaActual(fechaDefuncion)) {
                agregarObservacionFechaDefuncionSuperiorAFechaActual();
            } else {
                eliminarObservacionFechaDefuncionSuperiorAFechaActual();
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Validar Fecha de Inscripcion Asume Fecha de Defuncion" defaultstate="collapsed">
    /**
     * Valida si la fecha de inscripcion esta vacia y asume la fecha de
     * defuncion
     *
     * @param fechaInscripcion La fecha de inscripcion del registro RCD
     * @param fechaDefuncion La fecha de defuncion del registro RCD
     * @return la fecha de inscripcion con el valor de la fecha de defuncion (si
     * fue necesario)
     */
    public FechaInvalidaDataModel validarFechaInscripcionAsumeFechaDefuncion(
            FechaInvalidaDataModel fechaInscripcion,
            FechaInvalidaDataModel fechaDefuncion) {
        if (fechaInscripcionVacia(fechaInscripcion)) {
            fechaInscripcion = new FechaInvalidaDataModel();
            if (fechaDefuncion != null) {
                fechaInscripcion.setFechaDate(fechaDefuncion.getFechaDate());
                fechaInscripcion.setFechaString(fechaDefuncion.getFechaString());
            }
        }
        return fechaInscripcion;
    }
    // </editor-fold>

    // <editor-fold desc="Validar Fecha de Inscripcion Anterior A Defuncion" defaultstate="collapsed">
    /**
     * Validar si la fecha de inscripcion es anterior a la fecha de defuncion
     *
     * @param fechaInscripcion La fecha de inscripcion del registro RCD
     * @param fechaDefuncion La fecha de defuncion del registro RCD
     */
    public void validarFechaInscripcionAnteriorFechaDefuncion(
            FechaInvalidaDataModel fechaInscripcion,
            FechaInvalidaDataModel fechaDefuncion) {
        if (fechaInscripcionAnteriorAFechaDefuncion(fechaInscripcion, fechaDefuncion)) {
            agregarObservacionFechaInscripcionAnteriorAFechaDefuncion();
        } else {
            eliminarObservacionFechaInscripcionAnteriorAFechaDefuncion();
        }
    }
    // </editor-fold>

    // <editor-fold desc="Validar Fecha de Defuncion Superior A Fecha Sentencia" defaultstate="collapsed">
    /**
     * Validar si la fecha de defuncion es superior a la fecha de sentencia
     *
     * @param fechaDefuncion La fecha de defuncion del registro RCD
     * @param fechaSentencia La fecha de sentencia del registro RCD
     */
    public void validarFechaDefuncionSuperiorAFechaSentencia(
            FechaInvalidaDataModel fechaDefuncion,
            FechaInvalidaDataModel fechaSentencia) {
        if (fechaDefuncionSuperiorAFechaSentencia(fechaDefuncion, fechaSentencia)) {
            agregarObservacionFechaDefuncionSuperiorAFechaSentencia();
        } else {
            eliminarObservacionFechaDefuncionSuperiorAFechaSentencia();
        }
    }
    // </editor-fold>

    // <editor-fold desc="Validaciones Fecha Inscripcion" defaultstate="collapsed">
    private boolean fechaInscripcionVacia(FechaInvalidaDataModel fechaInscripcion) {
        return fechaInscripcion == null;
    }

    private boolean fechaInscripcionInvalida(FechaInvalidaDataModel fechaInscripcion) {
        return fechaInscripcion != null && fechaInscripcion.getFechaDate() == null;
    }

    private boolean fechaInscripcionAnteriorAFechaDefuncion(
            FechaInvalidaDataModel fechaInscripcion,
            FechaInvalidaDataModel fechaDefuncion) {
        if (fechaInscripcion != null && fechaInscripcion.getFechaDate() != null) {
            if (fechaDefuncion != null && fechaDefuncion.getFechaDate() != null) {
                if (fechaInscripcion.getFechaDate().before(fechaDefuncion.getFechaDate())) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean fechaInscripcionSuperiorAFechaActual(FechaInvalidaDataModel fechaInscripcion) {
        Date fechaActual = Calendar.getInstance().getTime();
        if (fechaInscripcion != null && fechaInscripcion.getFechaDate() != null) {
            if (fechaActual != null) {
                if (fechaInscripcion.getFechaDate().after(fechaActual)) {
                    return true;
                }
            }
        }
        return false;
    }
    // </editor-fold>

    // <editor-fold desc="Validaciones Fecha Defuncion" defaultstate="collapsed">
    private boolean fechaDefuncionInvalida(FechaInvalidaDataModel fechaDefuncion) {
        return fechaDefuncion != null && fechaDefuncion.getFechaDate() == null;
    }

    private boolean fechaDefuncionSuperiorAFechaActual(FechaInvalidaDataModel fechaDefuncion) {
        Date fechaActual = Calendar.getInstance().getTime();
        if (fechaDefuncion != null && fechaDefuncion.getFechaDate() != null) {
            if (fechaActual != null) {
                if (fechaDefuncion.getFechaDate().after(fechaActual)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean fechaDefuncionSuperiorAFechaSentencia(
            FechaInvalidaDataModel fechaDefuncion,
            FechaInvalidaDataModel fechaSentencia) {
        if (fechaDefuncion != null && fechaDefuncion.getFechaDate() != null) {
            if (fechaSentencia != null && fechaSentencia.getFechaDate() != null) {
                if (fechaDefuncion.getFechaDate().after(fechaSentencia.getFechaDate())) {
                    return true;
                }
            }
        }
        return false;
    }
    // </editor-fold>

    // <editor-fold desc="Observaciones Fecha Inscripcion" defaultstate="collapsed">
    private void agregarObservacionFechaInscripcionVacia() {
        observacionesBean.agregarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FECHA_INSCRIPCION()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_FECHA_INSRIPCION()),
                "",
                OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES
        );
        lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion", "Fecha de inscripción vacía");
    }

    private void eliminarObservacionFechaInscripcionVacia() {
        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FECHA_INSCRIPCION()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_FECHA_INSRIPCION()),
                MOSTRAR_MENSAJES_OBSERVACIONES
        );
    }

    private void agregarObservacionFechaInscripcionInvalida() {
        observacionesBean.agregarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_FECHA_INSCRIPCION_INVALIDA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_FECHA_INSRIPCION()),
                "Fecha de inscripción invalida",
                OBSERVACION_ASIGNADA_POR_SISTEMA, true
        );
        lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion", "Fecha de inscripción invalida");
    }

    private void eliminarObservacionFechaInscripcionInvalida() {
        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_FECHA_INSCRIPCION_INVALIDA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_FECHA_INSRIPCION()),
                true
        );
    }

    private void agregarObservacionFechaInscripcionAnteriorAFechaDefuncion() {
        observacionesBean.agregarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_FECHA_INSCRIPCION_ANTERIOR_ACTO_HECHO()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_FECHA_INSRIPCION()),
                "Fecha de inscripción anterior al acto o hecho",
                OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES
        );
        lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion", "La Fecha de Inscripción es anterior al acto o hecho");
    }

    private void eliminarObservacionFechaInscripcionAnteriorAFechaDefuncion() {
        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_FECHA_INSCRIPCION_ANTERIOR_ACTO_HECHO()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_FECHA_INSRIPCION()),
                MOSTRAR_MENSAJES_OBSERVACIONES
        );
    }

    private void agregarObservacionFechaInscripcionSuperiorAFechaActual() {
        observacionesBean.agregarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_FECHA_INSCRIPCION_INVALIDA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_FECHA_INSRIPCION()),
                "Fecha de inscripción superior a la fecha actual",
                OBSERVACION_ASIGNADA_POR_SISTEMA, true
        );
        lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion", "Fecha de inscripción superior a la fecha actual");
    }

    private void eliminarObservacionFechaInscripcionSuperiorAFechaActual() {
        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_FECHA_INSCRIPCION_INVALIDA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_FECHA_INSRIPCION()),
                true
        );
    }
    // </editor-fold>

    // <editor-fold desc="Observaciones Fecha Defuncion" defaultstate="collapsed">
    private void agregarObservacionFechaDefuncionInvalida() {
        observacionesBean.agregarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_FECHA_ACTO_HECHO_INVALIDA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_FECHA_DEFUNCION()),
                "Fecha de defunción invalida",
                OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES
        );
        lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion", "Fecha de defunción invalida");
    }

    private void eliminarObservacionFechaDefuncionInvalida() {
        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_FECHA_ACTO_HECHO_INVALIDA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_FECHA_DEFUNCION()),
                MOSTRAR_MENSAJES_OBSERVACIONES
        );
    }

    private void agregarObservacionFechaDefuncionSuperiorAFechaActual() {
        observacionesBean.agregarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_FECHA_DEFUNCION()),
                "La fecha de defunción es superior a la fecha actual",
                OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES
        );
        lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion", "La fecha de defunción es superior a la fecha actual");
    }

    private void eliminarObservacionFechaDefuncionSuperiorAFechaActual() {
        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_FECHA_DEFUNCION()),
                MOSTRAR_MENSAJES_OBSERVACIONES
        );
    }

    private void agregarObservacionFechaDefuncionSuperiorAFechaSentencia() {
        observacionesBean.agregarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_FECHA_SENTENCIA()),
                "Fecha de Acto o Hecho invalida. La fecha de defunción es mayor a la fecha de sentencia o de documento.",
                OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES
        );
        lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion", "La fecha de defunción es mayor a la fecha de sentencia o de documento");
    }

    private void eliminarObservacionFechaDefuncionSuperiorAFechaSentencia() {
        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_FECHA_SENTENCIA()),
                MOSTRAR_MENSAJES_OBSERVACIONES
        );
    }
    // </editor-fold>    

    // <editor-fold desc="Validar Firmas Seleccionadas" defaultstate="collapsed">
    /**
     * Valida las firmas seleccionadas por el usuario y asigna las observaciones
     * correspondientes
     *
     * @param verificacionFirmasSeleccionadasList
     * @param validarFirmasTestigos
     */
    public void validarFirmasSeleccionadas(List<String> verificacionFirmasSeleccionadasList, boolean validarFirmasTestigos) {
        //System.out.println("cantidad firmas seleccionadas " + verificacionFirmasSeleccionadasList.size());
        if (verificacionFirmasSeleccionadasList.contains("FD")) {
            System.out.println("NO selecciono FD");
            //El sistema asigna la observacion OBSERVACIONES_FALTA_FIRMA_DECLARANTE al registro RCD
            observacionesBean.agregarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DECLARANTE()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_ID_RCD()),
                    "Falta firma del declarante",
                    OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
        } else {
            //El sistema elimina la observacion OBSERVACIONES_FALTA_FIRMA_DECLARANTE del registro RCD
            observacionesBean.eliminarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DECLARANTE()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_ID_RCD()),
                    MOSTRAR_MENSAJES_OBSERVACIONES);
        }
        if (verificacionFirmasSeleccionadasList.contains("FF")) {
            System.out.println("NO selecciono FF");
            //El sistema asigna la observacion OBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_QUE_AUTORIZA_EL_REGISTRO al registro RCD
            observacionesBean.agregarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_QUE_AUTORIZA_EL_REGISTRO()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_ID_RCD()),
                    "Falta firma del funcionario que autoriza",
                    OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
        } else {
            //El sistema elimina la observacion OBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_QUE_AUTORIZA_EL_REGISTRO del registro RCD
            observacionesBean.eliminarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_QUE_AUTORIZA_EL_REGISTRO()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_ID_RCD()),
                    MOSTRAR_MENSAJES_OBSERVACIONES);
        }

        if (validarFirmasTestigos) {
            if (verificacionFirmasSeleccionadasList.contains("FT1")) {
                System.out.println("NO selecciono FT1");
                //El sistema asigna la observacion OBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_1 al registro RCD
                observacionesBean.agregarObservacionRCD(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_1()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCD_ID_RCD()),
                        "Falta firma del testigo 1",
                        OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
            } else {
                //El sistema elimina la observacion OBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_1 del registro RCD
                observacionesBean.eliminarObservacionRCD(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_1()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCD_ID_RCD()),
                        MOSTRAR_MENSAJES_OBSERVACIONES);
            }
            if (verificacionFirmasSeleccionadasList.contains("FT2")) {
                System.out.println("NO selecciono FT2");
                //El sistema asigna la observacion OBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_2 al registro RCD
                observacionesBean.agregarObservacionRCD(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_2()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCD_ID_RCD()),
                        "Falta firma del testigo 2",
                        OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
            } else {
                //El sistema elimina la observacion OBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_2 del registro RCD
                observacionesBean.eliminarObservacionRCD(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_2()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCD_ID_RCD()),
                        MOSTRAR_MENSAJES_OBSERVACIONES);
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Validar Descripcion Documento Presentado" defaultstate="collapsed">
    /**
     * Valida la descripcion del documento presentado y agrega la nota
     * correspondiente
     *
     * @param rcd El registro RCD
     * @param tipoDocumentoAntecedente El tipo de documento presentado
     * @param descripcionDocumentoPresentado La descripcion del documento
     * presentado
     */
    public void validarDescripcionDocumentoPresentado(Rcd rcd, TipoAntecedenteRCx tipoDocumentoAntecedente, String descripcionDocumentoPresentado) {
        //Si se selecciono el tipo de documento antecedente
        if (tipoDocumentoAntecedente != null) {
            //Obtener el codigo del tipo de documento antecedente seleccionado
            String codTipoDocAntecedente = tipoDocumentoAntecedente.getTipoDocumentoAntecedente().getCodTipoDocAntecedente();
            //Si se escribio alguna descripcion para el documento presentado
            if (descripcionDocumentoPresentado != null && !descripcionDocumentoPresentado.isEmpty()) {
                //Crear una nota de tipo "otro" almacenando en el comentario la descripcion ingresada
                Integer codigoNota = Integer.parseInt(NOTA_OTRO_COMENTARIO);
                String infoAdicionalNota = codTipoDocAntecedente + " - " + descripcionDocumentoPresentado;
                notasBean.agregarNotaARCD(rcd, rcd.getFechaInscripcionINV(), codigoNota, infoAdicionalNota, true);
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Validar Existe Informacion Testigos" defaultstate="collapsed">
    /**
     * Valida si existe informacion de testigos y agrega las observaciones
     * correspondientes
     *
     * @param rcd
     * @param tipoDocumentoAntecedente
     */
    public void validarExisteInformacionTestigos(Rcd rcd, TipoAntecedenteRCx tipoDocumentoAntecedente) {

        //Si se selecciono el tipo de documento antecedente
        if (tipoDocumentoAntecedente != null) {
            //Obtener el codigo del tipo de documento antecedente seleccionado
            String codTipoDocAntecedente = tipoDocumentoAntecedente.getTipoDocumentoAntecedente().getCodTipoDocAntecedente();

            //Si selecciono tipo de documento antecedente como "otro" o "sin informacion"
            if (codTipoDocAntecedente.equals(TIPO_DOCUMENTO_ANTECEDENTE_OTRO) || codTipoDocAntecedente.equals(TIPO_DOCUMENTO_ANTECEDENTE_SIN_INFORMACION)) {
                //El sistema verifica que no haya informacion de testigos
                boolean seAgregoInfoEnAlgunoDeLosTestigos;
                boolean seAgregoInfoEnTestigo1 = false;
                boolean seAgregoInfoEnTestigo2 = false;
                if (rcd.getApellido1Testigo1() != null && rcd.getNombre1Testigo1() != null) {
                    if (!rcd.getApellido1Testigo1().isEmpty() || !rcd.getNombre1Testigo1().isEmpty()) {
                        seAgregoInfoEnTestigo1 = true;
                    }
                }
                if (rcd.getApellido1Testigo2() != null && rcd.getNombre1Testigo2() != null) {
                    if (!rcd.getApellido1Testigo2().isEmpty() || !rcd.getNombre1Testigo2().isEmpty()) {
                        seAgregoInfoEnTestigo2 = true;
                    }
                }
                seAgregoInfoEnAlgunoDeLosTestigos = seAgregoInfoEnTestigo1 || seAgregoInfoEnTestigo2;
                //Si hay informacion en alguno de los testigos
                if (seAgregoInfoEnAlgunoDeLosTestigos) {
                    //Agregar la observacion OBSERVACIONES_DOCUMENTO_ANTECEDENTE_NO_IDONEO al tipo de documento presentado
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_DOCUMENTO_ANTECEDENTE_NO_IDONEO()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_DOC_ANTECEDENTE()),
                            "Documento antecedente no idoneo",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                } else {
                    //Eliminar la observacion OBSERVACIONES_DOCUMENTO_ANTECEDENTE_NO_IDONEO del tipo de documento presentado
                    observacionesBean.eliminarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_DOCUMENTO_ANTECEDENTE_NO_IDONEO()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_DOC_ANTECEDENTE()),
                            MOSTRAR_MENSAJES_OBSERVACIONES
                    );
                }
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Validar Si Al Menos Uns Nota No Tiene Firma" defaultstate="collapsed">
    public void validarSiAlMenosUnaNotaNoTieneFirma(Rcd rcd) {
        boolean alMenosUnaNotaNoTieneFirma = notasBean.alMenosUnaNotaNoTieneFirma(rcd);
        if (alMenosUnaNotaNoTieneFirma) {
            observacionesBean.agregarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_EN_NOTA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_ID_RCD()),
                    "Falta firma del funcionario en nota",
                    OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
        } else {
            observacionesBean.eliminarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_EN_NOTA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_ID_RCD()),
                    MOSTRAR_MENSAJES_OBSERVACIONES
            );
        }
    }
    // </editor-fold>

    // <editor-fold desc="Validar Indicacion Tomo Folio Serial Interno" defaultstate="collapsed">
    public void validarIndicacionTomoFolioSerialInterno(Rcd rcd, boolean estaEnTomoYFolio) {
        if (estaEnTomoYFolio) {
            if (rcd.getTomo() != null && rcd.getFolio() != null) {
                observacionesBean.agregarObservacionRCD(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_INDICACION_DE_TOMO_Y_FOLIO_PARA_SERIAL_INTERNO()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCD_ID_RCD()),
                        " T:" + rcd.getTomo() + ",F:" + rcd.getFolio(),
                        OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES
                );
            }
        } else {
            observacionesBean.eliminarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_INDICACION_DE_TOMO_Y_FOLIO_PARA_SERIAL_INTERNO()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_ID_RCD()),
                    MOSTRAR_MENSAJES_OBSERVACIONES
            );
        }
    }
    // </editor-fold>

}
