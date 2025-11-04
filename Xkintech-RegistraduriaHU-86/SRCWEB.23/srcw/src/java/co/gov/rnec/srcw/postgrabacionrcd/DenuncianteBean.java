/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.postgrabacionrcd;

import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.model.TipoDocRCx;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

/**
 * Bean encargado de la logica de negocio relacionada con el denunciante en la
 * postGrabacion de un registro RCD
 *
 * @author Henry
 */
@ManagedBean(name = "denuncianteBean")
@ViewScoped
public class DenuncianteBean extends ComunBean implements Serializable {

    // <editor-fold desc="Buscar y Cargar Datos Denunciante" defaultstate="collapsed">
    /**
     * Verifica el numero de documento del denunciante
     *
     * @param rcd
     * @param tipoDenunciate
     * @param claseDocumentoDenunciante
     */
    public void buscarYCargarDatosDenunciante(Rcd rcd, TipoDocRCx claseDocumentoDenunciante, String tipoDenunciate) {
        //Si se eligio como tipo de denunciante "Natural"
        if (tipoDenunciate.equals(TIPO_DECLARANTE_NATURAL)) {
            System.out.println("Iniciar Verificacion del Denunciante");
            String documentoIdentidadDenunciante = rcd.getNumDocIdentidadDenunciante();
            System.out.println("documentoDelDenunciante === " + documentoIdentidadDenunciante);
            //Si se eligió una clase de documento
            if (claseDocumentoDenunciante != null && claseDocumentoDenunciante.getTipoDoc() != null) {
                //Obtener la clase de documento elegida para el denunciante
                String claseDocDenuncianteElegido = claseDocumentoDenunciante.getTipoDoc().getClaseDoc();
                //Si la clase de documento elegida es cédula
                if (claseDocDenuncianteElegido.equals(TIPO_DOCUMENTO_CEDULA)) {
                    buscarYCargarDatosDenunciantePorCC(rcd, documentoIdentidadDenunciante);
                }
                //Si la clase de documento elegida es tarjeta de identidad
                if (claseDocDenuncianteElegido.equals(TIPO_DOCUMENTO_TARJETA_IDENTIDAD)) {
                    buscarYCargarDatosDenunciantePorTI(rcd, documentoIdentidadDenunciante);
                }
                //Si la clase de documento elegida es registro civil
                if (claseDocDenuncianteElegido.equals(TIPO_DOCUMENTO_REGISTRO_CIVIL)) {
                    buscarYCargarDatosDenunciantePorRC(rcd, documentoIdentidadDenunciante);
                }
            } else {
                System.out.println("NO eligio ninguna clase de documento");
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Buscar y Cargar Datos Denunciante por CC" defaultstate="collapsed">
    private void buscarYCargarDatosDenunciantePorCC(Rcd rcd, String documentoIdentidadDenunciante) {
        //Buscar el numero de documento en la tabla ANI y verificar
        //que la vigencia sea igual a 0, 12 para el caso del denunciante
        System.out.println("documentoIdentidadDenunciante " + documentoIdentidadDenunciante);
        Pattern patronNumerico = Pattern.compile("^[0-9]*$");
        Matcher comparadorNumerico = patronNumerico.matcher(documentoIdentidadDenunciante);
        if (comparadorNumerico.matches()) {
            //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
            //del numero de documento del denunciante
            observacionesBean.eliminarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_DENUNCIANTE()),
                    MOSTRAR_MENSAJES_OBSERVACIONES
            );
            Long nuip = new Long(documentoIdentidadDenunciante);
            System.out.println("nuip long " + nuip);
            List<Integer> codigosVigencia = new ArrayList<Integer>();
            codigosVigencia.add(0);
            codigosVigencia.add(12);
            Ani aniEncontrado = postGrabacionRCDConsultasBean.obtenerAniPorNuipYCodigosVigencia(nuip, codigosVigencia);
            //Si se encuentro el registro en ANI                
            if (aniEncontrado != null) {
                //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA
                //del numero de documento del denunciante
                observacionesBean.eliminarObservacionRCD(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_DENUNCIANTE()),
                        MOSTRAR_MENSAJES_OBSERVACIONES
                );
                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado", "Se encontro el registro en ANI por nuip");
                //El sistema carga los datos en el formulario, con posibilidad de edicion
                rcd.setApellido1Denunciante(aniEncontrado.getANIApellido1());
                rcd.setApellido2Denunciante(aniEncontrado.getANIApellido2());
                rcd.setNombre1Denunciante(aniEncontrado.getANINombre1());
                rcd.setNombre2Denunciante(aniEncontrado.getANINombre2());
            } else { //Si no se encontro nada
                //Agregar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
                //al numero de documento del denunciante
                observacionesBean.agregarObservacionRCD(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_DENUNCIANTE()),
                        "El documento no fue encontrado en las bases de datos "
                        + "o no cumple las condiciones de estado ANI, SRCW o SIRC",
                        OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                rcd.setApellido1Denunciante(null);
                rcd.setApellido2Denunciante(null);
                rcd.setNombre1Denunciante(null);
                rcd.setNombre2Denunciante(null);
            }
        } else { //Si no se encontro nada
            //Agregar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
            //al numero de documento del denunciante
            observacionesBean.agregarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_DENUNCIANTE()),
                    "El documento no fue encontrado en las bases de datos "
                    + "o no cumple las condiciones de estado ANI, SRCW o SIRC",
                    OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
            rcd.setApellido1Denunciante(null);
            rcd.setApellido2Denunciante(null);
            rcd.setNombre1Denunciante(null);
            rcd.setNombre2Denunciante(null);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Buscar y Cargar Datos Denunciante por TI" defaultstate="collapsed">
    private void buscarYCargarDatosDenunciantePorTI(Rcd rcd, String documentoIdentidadDenunciante) {
        //Buscar en VTI
        SircTI sircTIEncontrado = postGrabacionRCDConsultasBean.obtenerSircTiPorNumeroDocumento(documentoIdentidadDenunciante);
        //Si se encontro el registro en VTI
        if (sircTIEncontrado != null) {
            //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA
            //del numero de documento del denunciante
            observacionesBean.eliminarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_DENUNCIANTE()),
                    MOSTRAR_MENSAJES_OBSERVACIONES
            );
            lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado", "Se encontro el registro en VTI por numero de documento");
            //El sistema carga los datos en el formulario, con posibilidad de edicion
            rcd.setApellido1Denunciante(sircTIEncontrado.getApellido1());
            rcd.setApellido2Denunciante(sircTIEncontrado.getApellido2());
            rcd.setNombre1Denunciante(sircTIEncontrado.getNombre1());
            rcd.setNombre2Denunciante(sircTIEncontrado.getNombre2());
        } else { //Si no se encontro nada
            //Agregar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
            //al numero de documento del denunciante
            observacionesBean.agregarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_DENUNCIANTE()),
                    "El documento no fue encontrado en las bases de datos o no cumple las condiciones de estado ANI, SRCW o SIRC",
                    OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
            rcd.setApellido1Denunciante(null);
            rcd.setApellido2Denunciante(null);
            rcd.setNombre1Denunciante(null);
            rcd.setNombre2Denunciante(null);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Buscar y Cargar Datos Denunciante por RC" defaultstate="collapsed">
    private void buscarYCargarDatosDenunciantePorRC(Rcd rcd, String documentoIdentidadDenunciante) {
        //Buscar en RCN si el estado es Autorizado o Grabado Confirmado
        List<String> estadosProceso = new ArrayList<String>();
        estadosProceso.add(ESTADO_AUTORIZADO);
        estadosProceso.add(ESTADO_CONFIRMACION_GRABADO);
        Rcn rcnEncontrado = postGrabacionRCDConsultasBean.buscarRegistroRCNPorNumDocInscritoYEstado(documentoIdentidadDenunciante, estadosProceso);
        //Si se encontro el registro en RCN
        if (rcnEncontrado != null) { //Si se encontro el registro en RNC
            lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado",
                    "Se encontro el registro en RCN por numero de documento");
            //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA
            //del numero de documento del denunciante
            observacionesBean.eliminarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_DENUNCIANTE()),
                    MOSTRAR_MENSAJES_OBSERVACIONES
            );
            //El sistema carga los datos en el formulario, con posibilidad de edicion
            rcd.setApellido1Denunciante(rcnEncontrado.getPrimerApellidoInscrito());
            rcd.setApellido2Denunciante(rcnEncontrado.getSegundoApellidoInscrito());
            rcd.setNombre1Denunciante(rcnEncontrado.getPrimerNombreInscrito());
            rcd.setNombre2Denunciante(rcnEncontrado.getSegundoNombreInscrito());
        } else {
            //Buscar en VRNC por nuip numerico y estado con expresion valido
            SircRCNNuip sircRCNNuipNumericoEncontrado = postGrabacionRCDConsultasBean.obtenerSircRCNNuipPorNuipNumericoYEstadoValido(documentoIdentidadDenunciante);
            //Si se encontro el registro en VRNC por nuip numerico
            if (sircRCNNuipNumericoEncontrado != null) {
                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado", "Se encontro el registro en VRCN por nuip numerico");
                //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA
                //del numero de documento del denunciante
                observacionesBean.eliminarObservacionRCD(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_DENUNCIANTE()),
                        MOSTRAR_MENSAJES_OBSERVACIONES
                );
                //El sistema carga los datos en el formulario, con posibilidad de edicion
                rcd.setApellido1Denunciante(sircRCNNuipNumericoEncontrado.getApellido1());
                rcd.setApellido2Denunciante(sircRCNNuipNumericoEncontrado.getApellido2());
                rcd.setNombre1Denunciante(sircRCNNuipNumericoEncontrado.getNombre1());
                rcd.setNombre2Denunciante(sircRCNNuipNumericoEncontrado.getNombre2());
            } else {
                //Buscar en VRNC por nuip alfanumerico y estado con expresion valido
                SircRCNNuip sircRCNNuipAlfanumericoEncontrado = postGrabacionRCDConsultasBean.obtenerSircRCNNuipPorNuipAlfanumericoYEstadoValido(documentoIdentidadDenunciante);
                //Si se encontro el registro en VRNC por nuip alfanumerico
                if (sircRCNNuipAlfanumericoEncontrado != null) {
                    lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado", "Se encontro el registro en VRCN por nuip alfanumerico");
                    //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA
                    //del numero de documento del denunciante
                    observacionesBean.eliminarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_DENUNCIANTE()),
                            MOSTRAR_MENSAJES_OBSERVACIONES
                    );
                    //El sistema carga los datos en el formulario, con posibilidad de edicion
                    rcd.setApellido1Denunciante(sircRCNNuipAlfanumericoEncontrado.getApellido1());
                    rcd.setApellido2Denunciante(sircRCNNuipAlfanumericoEncontrado.getApellido2());
                    rcd.setNombre1Denunciante(sircRCNNuipAlfanumericoEncontrado.getNombre1());
                    rcd.setNombre2Denunciante(sircRCNNuipAlfanumericoEncontrado.getNombre2());
                } else {
                    //Buscar en VNIPRNC por nip y estado con expresion valido
                    SircRCNNip sircRCNNipEncontrado = postGrabacionRCDConsultasBean.obtenerSircRCNNipPorNipYEstadoValido(documentoIdentidadDenunciante);
                    if (sircRCNNipEncontrado != null) { //Si se encontro el registro en VNIPRNC
                        lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado", "Se encontro el registro en VNIPRNC por nip");
                        //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
                        //del numero de documento del denunciante
                        observacionesBean.eliminarObservacionRCD(
                                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                                Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_DENUNCIANTE()),
                                MOSTRAR_MENSAJES_OBSERVACIONES
                        );
                        //El sistema carga los datos en el formulario, con posibilidad de edicion
                        rcd.setApellido1Denunciante(sircRCNNipEncontrado.getApellido1());
                        rcd.setApellido2Denunciante(sircRCNNipEncontrado.getApellido2());
                        rcd.setNombre1Denunciante(sircRCNNipEncontrado.getNombre1());
                        rcd.setNombre2Denunciante(sircRCNNipEncontrado.getNombre2());
                    } else { //Si no se encontro nada
                        //Agregar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA
                        //al numero de documento del denunciante
                        observacionesBean.agregarObservacionRCD(
                                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                                Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_DENUNCIANTE()),
                                "El documento no fue encontrado en las bases de datos o no cumple las condiciones de estado ANI, SRCW o SIRC",
                                OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                        rcd.setApellido1Denunciante(null);
                        rcd.setApellido2Denunciante(null);
                        rcd.setNombre1Denunciante(null);
                        rcd.setNombre2Denunciante(null);
                    }
                }
            }
        }
    }
    // </editor-fold>    

    // <editor-fold desc="Validar Documento Denunciante" defaultstate="collapsed">
    /**
     * Se encarga de validar los datos de la pestaña "Datos del Denunciante"
     *
     * @param tipoDenunciante
     * @param claseDocumentoDenunciante
     */
    public void validarDocumentoDenunciante(TipoDocRCx claseDocumentoDenunciante, String tipoDenunciante) {
        //Si se eligio como tipo de denunciante "Natural"
        if (tipoDenunciante.equals(TIPO_DECLARANTE_NATURAL)) {
            //Si se eligio una clase de documento para el denunciante
            if (claseDocumentoDenunciante != null
                    && claseDocumentoDenunciante.getTipoDoc() != null) {
                //Si se indico como clase de documento del denunciante "Sin Informacion"               
                if (claseDocumentoDenunciante.getTipoDoc().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_INFORMACION)) {
                    //El sistema asigna la observacin OBSERVACIONES_IDENTIFICACION_DEL_DECLARANTE_NO_IDONEA
                    //al la clase de documento del denunciante
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_IDENTIFICACION_DEL_DECLARANTE_NO_IDONEA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_CLASE_DOC_IDENTIDAD_DENUNCIANTE()),
                            "Identificación del declarante no idonea",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, true);
                } else {
                    //Eliminar la observacion OBSERVACIONES_IDENTIFICACION_DEL_DECLARANTE_NO_IDONEA 
                    //de la clase de documento del denunciante
                    observacionesBean.eliminarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_IDENTIFICACION_DEL_DECLARANTE_NO_IDONEA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_CLASE_DOC_IDENTIDAD_DENUNCIANTE()),
                            MOSTRAR_MENSAJES_OBSERVACIONES
                    );
                }

            }
        }

    }
    // </editor-fold>

    // <editor-fold desc="Validar Difunto Registra Como Actor" defaultstate="collapsed">
    /**
     * Valida si el difunto registra como actor y agrega las observaciones
     * correspondientes
     *
     * @param rcd El registro RCD
     * @param claseDocumentoDenunciante La clase de documento del denunciante
     * @param claseDocumentoInscrito La clase de documento del denunciante
     * @param tipoDenunciante
     */
    public void validarDifuntoRegistraComoActor(Rcd rcd, TipoDocRCx claseDocumentoDenunciante, TipoDocRCx claseDocumentoInscrito, String tipoDenunciante) {
        if (tipoDenunciante.equals(TIPO_DECLARANTE_NATURAL)) {

            //Si se eligio una clase de documento para el denunciante
            if (claseDocumentoInscrito != null && claseDocumentoDenunciante != null
                    && claseDocumentoInscrito.getTipoDoc() != null
                    && claseDocumentoDenunciante.getTipoDoc() != null
                    && rcd.getNumDocIdentidadFallecido() != null
                    && rcd.getNumDocIdentidadDenunciante() != null) {
                //Si la identificación del denunciante es la misma del denunciante                    
                if (claseDocumentoDenunciante.getTipoDoc().getClaseDoc().equals(claseDocumentoInscrito.getTipoDoc().getClaseDoc())
                        && rcd.getNumDocIdentidadDenunciante().equals(rcd.getNumDocIdentidadFallecido())) {
                    //El sistema asigna la observacion
                    //OBSERVACIONES_EL_DIFUNTO_FIGURA_COMO_ACTOR_EN_ESTE_REGISTRO_CIVIL 
                    //al numero de documento del denunciante
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_EL_DIFUNTO_FIGURA_COMO_ACTOR_EN_ESTE_REGISTRO_CIVIL()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_DENUNCIANTE()),
                            "El difunto figura como actor en este Registro Civil",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                } else {
                    //Eliminar la observacion 
                    //OBSERVACIONES_EL_DIFUNTO_FIGURA_COMO_ACTOR_EN_ESTE_REGISTRO_CIVIL 
                    //del numero de documento del denunciante
                    observacionesBean.eliminarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_EL_DIFUNTO_FIGURA_COMO_ACTOR_EN_ESTE_REGISTRO_CIVIL()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_DENUNCIANTE()),
                            MOSTRAR_MENSAJES_OBSERVACIONES
                    );
                }
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Validar Descripcion Declarante" defaultstate="collapsed">
    /**
     * Valida la descripcion del declarante y agrega la nota correspondiente
     *
     * @param rcd El registro RCD
     * @param tipoDenunciante El tipo de denunciante
     * @param descripcionDeclarante La descripcion del declarante
     * @param tipoDeclaranteJuridico El tipo de declarante juridico
     */
    public void validarDescripcionDeclarante(Rcd rcd, String tipoDenunciante, String descripcionDeclarante, TipoDeclaranteJuridicoRCx tipoDeclaranteJuridico) {
        if (tipoDenunciante.equals(TIPO_DECLARANTE_JURIDICO)) {
            //Si se escribio alguna descripcion para la descripción del declarante
            if (descripcionDeclarante != null && !descripcionDeclarante.isEmpty()) {
                //Crear una nota de tipo "otro" almacenando en el comentario la descripcion ingresada     
                Integer codigoNota = Integer.parseInt(NOTA_OTRO_COMENTARIO);
                String infoAdicionalNota = tipoDeclaranteJuridico.getTipoDeclaranteJuridico().getDescripcion() + " - " + descripcionDeclarante;
                notasBean.agregarNotaARCD(rcd, rcd.getFechaInscripcionINV(), codigoNota, infoAdicionalNota, true);
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Validar Datos Basicos Denunciante" defaultstate="collapsed">
    /**
     * Valida si los datos basicos del denunciante fueron modificados con
     * respecto a los datos basicos que se encontraron en base de datos
     *
     * @param rcd El registro RCD que tiene los datos del denunciante a guardar
     * @param primerApellidoDenuncianteOriginal El primer apellido del
     * denunciante encontrado en base de datos
     * @param segundoApellidoDenuncianteOriginal El segundo apellido del
     * denunciante encontrado en base de datos
     * @param primerNombreDenuncianteOriginal El primer nombre del denunciante
     * encontrado en base de datos
     * @param segundoNombreDenuncianteOriginal El segundo nombre del denunciante
     * encontrado en base de datos
     */
    public void validarDatosBasicosDenunciante(
            Rcd rcd,
            String primerApellidoDenuncianteOriginal,
            String segundoApellidoDenuncianteOriginal,
            String primerNombreDenuncianteOriginal,
            String segundoNombreDenuncianteOriginal) {

        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO1_DENUNCIANTE()),
                MOSTRAR_MENSAJES_OBSERVACIONES
        );

        if (rcd.getApellido1Denunciante() != null) {
            if (primerApellidoDenuncianteOriginal != null) {
                //Si se cambio el primer apellido del denunciante con respecto a lo
                //encontrad en base de datos...
                if (!rcd.getApellido1Denunciante().equals(primerApellidoDenuncianteOriginal)) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO1_DENUNCIANTE()),
                            "Dato Original: \"" + primerApellidoDenuncianteOriginal + "\", Dato Modificado: \"" + rcd.getApellido1Denunciante() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            } else {
                if (!rcd.getApellido1Denunciante().isEmpty()) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO1_DENUNCIANTE()),
                            "Dato Original: \" \", Dato Modificado: \"" + rcd.getApellido1Denunciante() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            }
        }

        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO2_DENUNCIANTE()),
                MOSTRAR_MENSAJES_OBSERVACIONES
        );

        if (rcd.getApellido2Denunciante() != null) {
            if (segundoApellidoDenuncianteOriginal != null) {
                //Si se cambio el primer apellido del denunciante con respecto a lo
                //encontrad en base de datos...
                if (!rcd.getApellido2Denunciante().equals(segundoApellidoDenuncianteOriginal)) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO2_DENUNCIANTE()),
                            "Dato Original: \"" + segundoApellidoDenuncianteOriginal + "\", Dato Modificado: \"" + rcd.getApellido2Denunciante() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            } else {
                if (!rcd.getApellido2Denunciante().isEmpty()) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO2_DENUNCIANTE()),
                            "Dato Original: \" \", Dato Modificado: \"" + rcd.getApellido2Denunciante() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            }
        }

        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE1_DENUNCIANTE()),
                MOSTRAR_MENSAJES_OBSERVACIONES
        );

        if (rcd.getNombre1Denunciante() != null) {
            if (primerNombreDenuncianteOriginal != null) {
                //Si se cambio el primer apellido del denunciante con respecto a lo
                //encontrad en base de datos...
                if (!rcd.getNombre1Denunciante().equals(primerNombreDenuncianteOriginal)) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE1_DENUNCIANTE()),
                            "Dato Original: \"" + primerNombreDenuncianteOriginal + "\", Dato Modificado: \"" + rcd.getNombre1Denunciante() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            } else {
                if (!rcd.getNombre1Denunciante().isEmpty()) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE1_DENUNCIANTE()),
                            "Dato Original: \" \", Dato Modificado: \"" + rcd.getNombre1Denunciante() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            }
        }

        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE2_DENUNCIANTE()),
                MOSTRAR_MENSAJES_OBSERVACIONES
        );

        if (rcd.getNombre2Denunciante() != null) {
            if (segundoNombreDenuncianteOriginal != null) {
                //Si se cambio el primer apellido del denunciante con respecto a lo
                //encontrad en base de datos...
                if (!rcd.getNombre2Denunciante().equals(segundoNombreDenuncianteOriginal)) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE2_DENUNCIANTE()),
                            "Dato Original: \"" + segundoNombreDenuncianteOriginal + "\", Dato Modificado: \"" + rcd.getNombre2Denunciante() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            } else {
                if (!rcd.getNombre2Denunciante().isEmpty()) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE2_DENUNCIANTE()),
                            "Dato Original: \" \", Dato Modificado: \"" + rcd.getNombre2Denunciante() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            }
        }
    }
    // </editor-fold>
}
