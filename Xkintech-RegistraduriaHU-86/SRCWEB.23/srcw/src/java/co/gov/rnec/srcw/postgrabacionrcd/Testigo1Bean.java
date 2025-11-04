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
 * Bean encargado de la logica de negocio relacionada con el testigo 1 en la
 * postGrabacion de un registro RCD
 *
 * @author Henry
 */
@ManagedBean(name = "testigo1Bean")
@ViewScoped
public class Testigo1Bean extends ComunBean implements Serializable {

    // <editor-fold desc="Buscar y Cargar Datos Testigo 1" defaultstate="collapsed">
    /**
     * Verifica el numero de documento del testigo 1
     *
     * @param rcd
     * @param claseDocumentoTestigo1
     */
    public void buscarYCargarDatosTestigo1(Rcd rcd, TipoDocRCx claseDocumentoTestigo1) {
        System.out.println("Iniciar Verificacion del Testigo1");
        String documentoIdentidadTestigo1 = rcd.getNumDocIdentidadTestigo1();
        System.out.println("documentoDelTestigo1 === " + documentoIdentidadTestigo1);
        //Si se eligió una clase de documento
        if (claseDocumentoTestigo1 != null && claseDocumentoTestigo1.getTipoDoc() != null) {
            //Obtener la clase de documento elegida para el testigo 1
            String claseDocTestigo1Elegido = claseDocumentoTestigo1.getTipoDoc().getClaseDoc();
            //Si la clase de documento elegida es cédula
            if (claseDocTestigo1Elegido.equals(TIPO_DOCUMENTO_CEDULA)) {
                buscarYCargarDatosTestigo1PorCC(rcd, documentoIdentidadTestigo1);
            }
            //Si la clase de documento elegida es tarjeta de identidad
            if (claseDocTestigo1Elegido.equals(TIPO_DOCUMENTO_TARJETA_IDENTIDAD)) {
                buscarYCargarDatosTestigo1PorTI(rcd, documentoIdentidadTestigo1);
            }
            //Si la clase de documento elegida es registro civil
            if (claseDocTestigo1Elegido.equals(TIPO_DOCUMENTO_REGISTRO_CIVIL)) {
                buscarYCargarDatosTestigo1PorRC(rcd, documentoIdentidadTestigo1);
            }
        } else {
            System.out.println("NO eligio ninguna clase de documento");
        }
    }
    // </editor-fold>

    // <editor-fold desc="Buscar y Cargar Datos Testigo 1 por CC" defaultstate="collapsed">
    private void buscarYCargarDatosTestigo1PorCC(Rcd rcd, String documentoIdentidadTestigo1) {
        //Buscar el numero de documento en la tabla ANI y verificar
        //que la vigencia sea igual a 0, 12 para el caso del testigo 1
        System.out.println("documentoIdentidadTestigo1 " + documentoIdentidadTestigo1);
        Pattern patronNumerico = Pattern.compile("^[0-9]*$");
        Matcher comparadorNumerico = patronNumerico.matcher(documentoIdentidadTestigo1);
        if (comparadorNumerico.matches()) {
            //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
            //del numero de documento del testigo 1
            observacionesBean.eliminarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO1()),
                    MOSTRAR_MENSAJES_OBSERVACIONES
            );
            Long nuip = new Long(documentoIdentidadTestigo1);
            System.out.println("nuip long " + nuip);
            List<Integer> codigosVigencia = new ArrayList<Integer>();
            codigosVigencia.add(0);
            codigosVigencia.add(12);
            Ani aniEncontrado = postGrabacionRCDConsultasBean.obtenerAniPorNuipYCodigosVigencia(nuip, codigosVigencia);
            //Si se encuentro el registro en ANI                
            if (aniEncontrado != null) {
                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado", "Se encontro el registro en ANI por nuip");
                //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA
                //del numero de documento del testigo 1
                observacionesBean.eliminarObservacionRCD(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO1()),
                        MOSTRAR_MENSAJES_OBSERVACIONES
                );
                //El sistema carga los datos en el formulario, con posibilidad de edicion
                rcd.setApellido1Testigo1(aniEncontrado.getANIApellido1());
                rcd.setApellido2Testigo1(aniEncontrado.getANIApellido2());
                rcd.setNombre1Testigo1(aniEncontrado.getANINombre1());
                rcd.setNombre2Testigo1(aniEncontrado.getANINombre2());
            } else { //Si no se encontro nada
                //Agregar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
                //al numero de documento del testigo 1
                observacionesBean.agregarObservacionRCD(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO1()),
                        "El documento no fue encontrado en las bases de datos o no cumple las condiciones de estado ANI, SRCW o SIRC",
                        OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                rcd.setApellido1Testigo1(null);
                rcd.setApellido2Testigo1(null);
                rcd.setNombre1Testigo1(null);
                rcd.setNombre2Testigo1(null);
            }
        } else { //Si no se encontro nada
            //Agregar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
            //al numero de documento del testigo 1
            observacionesBean.agregarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO1()),
                    "El documento no fue encontrado en las condiciones de estado ANI, SRCW o SIRC",
                    OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
            rcd.setApellido1Testigo1(null);
            rcd.setApellido2Testigo1(null);
            rcd.setNombre1Testigo1(null);
            rcd.setNombre2Testigo1(null);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Buscar y Cargar Datos Testigo 1 por TI" defaultstate="collapsed">
    private void buscarYCargarDatosTestigo1PorTI(Rcd rcd, String documentoIdentidadTestigo1) {
        //Buscar en VTI
        SircTI sircTIEncontrado = postGrabacionRCDConsultasBean.obtenerSircTiPorNumeroDocumento(documentoIdentidadTestigo1);

        //Si se encontro el registro en VTI
        if (sircTIEncontrado != null) {
            lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado", "Se encontro el registro en VTI por numero de documento");
            //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA
            //del numero de documento del testigo 1
            observacionesBean.eliminarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO1()),
                    MOSTRAR_MENSAJES_OBSERVACIONES
            );
            //El sistema carga los datos en el formulario, con posibilidad de edicion
            rcd.setApellido1Testigo1(sircTIEncontrado.getApellido1());
            rcd.setApellido2Testigo1(sircTIEncontrado.getApellido2());
            rcd.setNombre1Testigo1(sircTIEncontrado.getNombre1());
            rcd.setNombre2Testigo1(sircTIEncontrado.getNombre2());
        } else { //Si no se encontro nada
            //Agregar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
            //al numero de documento del testigo 1
            observacionesBean.agregarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO1()),
                    "El documento no fue encontrado en las bases de datos o no cumple las condiciones de estado ANI, SRCW o SIRC",
                    OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
            rcd.setApellido1Testigo1(null);
            rcd.setApellido2Testigo1(null);
            rcd.setNombre1Testigo1(null);
            rcd.setNombre2Testigo1(null);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Buscar y Cargar Datos Testigo 1 por RC" defaultstate="collapsed">
    private void buscarYCargarDatosTestigo1PorRC(Rcd rcd, String documentoIdentidadTestigo1) {
        //Buscar en RCN si el estado es Autorizado o Grabado Confirmado
        List<String> estadosProceso = new ArrayList<String>();
        estadosProceso.add(ESTADO_AUTORIZADO);
        estadosProceso.add(ESTADO_CONFIRMACION_GRABADO);
        Rcn rcnEncontrado = postGrabacionRCDConsultasBean.buscarRegistroRCNPorNumDocInscritoYEstado(documentoIdentidadTestigo1, estadosProceso);
        //Si se encontro el registro en RCN
        if (rcnEncontrado != null) { //Si se encontro el registro en RNC
            lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado", "Se encontro el registro en RCN por numero de documento");
            //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
            //del numero de documento del testigo 1
            observacionesBean.eliminarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO1()),
                    MOSTRAR_MENSAJES_OBSERVACIONES
            );
            //El sistema carga los datos en el formulario, con posibilidad de edicion
            rcd.setApellido1Testigo1(rcnEncontrado.getPrimerApellidoInscrito());
            rcd.setApellido2Testigo1(rcnEncontrado.getSegundoApellidoInscrito());
            rcd.setNombre1Testigo1(rcnEncontrado.getPrimerNombreInscrito());
            rcd.setNombre2Testigo1(rcnEncontrado.getSegundoNombreInscrito());
        } else {
            //Buscar en VRNC por nuip numerico y estado con expresion valido
            SircRCNNuip sircRCNNuipNumericoEncontrado = postGrabacionRCDConsultasBean.obtenerSircRCNNuipPorNuipNumericoYEstadoValido(documentoIdentidadTestigo1);
            //Si se encontro el registro en VRNC por nuip numerico
            if (sircRCNNuipNumericoEncontrado != null) {
                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado", "Se encontro el registro en VRCN por nuip numerico");
                //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
                //del numero de documento del testigo 1
                observacionesBean.eliminarObservacionRCD(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO1()),
                        MOSTRAR_MENSAJES_OBSERVACIONES
                );
                //El sistema carga los datos en el formulario, con posibilidad de edicion
                rcd.setApellido1Testigo1(sircRCNNuipNumericoEncontrado.getApellido1());
                rcd.setApellido2Testigo1(sircRCNNuipNumericoEncontrado.getApellido2());
                rcd.setNombre1Testigo1(sircRCNNuipNumericoEncontrado.getNombre1());
                rcd.setNombre2Testigo1(sircRCNNuipNumericoEncontrado.getNombre2());
            } else {
                //Buscar en VRNC por nuip alfanumerico y estado con expresion valido
                SircRCNNuip sircRCNNuipAlfanumericoEncontrado = postGrabacionRCDConsultasBean.obtenerSircRCNNuipPorNuipAlfanumericoYEstadoValido(documentoIdentidadTestigo1);
                if (sircRCNNuipAlfanumericoEncontrado != null) {
                    //Si se encontro el registro en VRNC por nuip alfanumerico
                    lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado", "Se encontro el registro en VRCN por nuip alfanumerico");
                    //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
                    //del numero de documento del testigo 1
                    observacionesBean.eliminarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO1()),
                            MOSTRAR_MENSAJES_OBSERVACIONES
                    );
                    //El sistema carga los datos en el formulario, con posibilidad de edicion
                    rcd.setApellido1Testigo1(sircRCNNuipAlfanumericoEncontrado.getApellido1());
                    rcd.setApellido2Testigo1(sircRCNNuipAlfanumericoEncontrado.getApellido2());
                    rcd.setNombre1Testigo1(sircRCNNuipAlfanumericoEncontrado.getNombre1());
                    rcd.setNombre2Testigo1(sircRCNNuipAlfanumericoEncontrado.getNombre2());
                } else {
                    //Buscar en VNIPRNC por nip y estado con expresion valido
                    SircRCNNip sircRCNNipEncontrado = postGrabacionRCDConsultasBean.obtenerSircRCNNipPorNipYEstadoValido(documentoIdentidadTestigo1);
                    if (sircRCNNipEncontrado != null) { //Si se encontro el registro en VNIPRNC
                        lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado", "Se encontro el registro en VNIPRNC por nip");
                        //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
                        //del numero de documento del testigo 1
                        observacionesBean.eliminarObservacionRCD(
                                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                                Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO1()),
                                MOSTRAR_MENSAJES_OBSERVACIONES
                        );
                        //El sistema carga los datos en el formulario, con posibilidad de edicion
                        rcd.setApellido1Testigo1(sircRCNNipEncontrado.getApellido1());
                        rcd.setApellido2Testigo1(sircRCNNipEncontrado.getApellido2());
                        rcd.setNombre1Testigo1(sircRCNNipEncontrado.getNombre1());
                        rcd.setNombre2Testigo1(sircRCNNipEncontrado.getNombre2());
                    } else { //Si no encontro nada
                        //Agregar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
                        //al numero de documento del testigo 1                        
                        observacionesBean.agregarObservacionRCD(
                                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                                Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO1()),
                                "El documento no fue encontrado en las bases de datos o no cumple las condiciones de estado ANI, SRCW o SIRC",
                                OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                        rcd.setApellido1Testigo1(null);
                        rcd.setApellido2Testigo1(null);
                        rcd.setNombre1Testigo1(null);
                        rcd.setNombre2Testigo1(null);
                    }
                }
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Validar Documento Testigo 1" defaultstate="collapsed">
    /**
     * Se encarga de validar los datos de la pestaña "Datos del Testigo 1"
     *
     * @param rcd
     * @param claseDocumentoTestigo1
     */
    public void validarDocumentoTestigo1(Rcd rcd, TipoDocRCx claseDocumentoTestigo1) {
        //Si se seleccion una clase de documento para el testigo 1
        if (claseDocumentoTestigo1 != null && claseDocumentoTestigo1.getTipoDoc() != null) {
            //Si se indico como clase de documento del Identidad "Sin Testigo"
            if (claseDocumentoTestigo1.getTipoDoc().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_TESTIGO)) {
                //Si se introdujo el primer apellido o el primer nombre del testigo 1
                if (rcd.getApellido1Testigo1() != null && rcd.getNombre1Testigo1() != null) {
                    if (!rcd.getApellido1Testigo1().isEmpty() || !rcd.getNombre1Testigo1().isEmpty()) {
                        //El sistema asigna la observacion OBSERVACIONES_IDENTIFICACION_DEL_TESTIGO_NO_IDONEA a la clase de documento del testigo 1
                        observacionesBean.agregarObservacionRCD(
                                Integer.parseInt(observacionesBean.getOBSERVACIONES_IDENTIFICACION_DEL_TESTIGO_NO_IDONEA()),
                                Integer.parseInt(observacionesBean.getCAMPO_RCD_CLASE_DOC_IDENTIDAD_TESTIGO1()),
                                "Identificación del testigo 1 no idonea",
                                OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                    } else {
                        //Eliminar la observacion OBSERVACIONES_IDENTIFICACION_DEL_TESTIGO_NO_IDONEA de la clase de documento del testigo 1
                        observacionesBean.eliminarObservacionRCD(
                                Integer.parseInt(observacionesBean.getOBSERVACIONES_IDENTIFICACION_DEL_TESTIGO_NO_IDONEA()),
                                Integer.parseInt(observacionesBean.getCAMPO_RCD_CLASE_DOC_IDENTIDAD_TESTIGO1()),
                                MOSTRAR_MENSAJES_OBSERVACIONES
                        );
                    }
                }
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Validar Datos Basicos Testigo1" defaultstate="collapsed">
    /**
     * Valida si los datos basicos del testigo1 fueron modificados con respecto
     * a los datos basicos que se encontraron en base de datos
     *
     * @param rcd El registro RCD que tiene los datos del testigo 1 a guardar
     * @param primerApellidoTestigo1Original El primer apellido del testigo 1
     * encontrado en base de datos
     * @param segundoApellidoTestigo1Original El segundo apellido del testigo 1
     * encontrado en base de datos
     * @param primerNombreTestigo1Original El primer nombre del testigo 1
     * encontrado en base de datos
     * @param segundoNombreTestigo1Original El segundo nombre del testigo 1
     * encontrado en base de datos
     */
    public void validarDatosBasicosTestigo1(
            Rcd rcd,
            String primerApellidoTestigo1Original,
            String segundoApellidoTestigo1Original,
            String primerNombreTestigo1Original,
            String segundoNombreTestigo1Original) {

        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO1_TESTIGO1()),
                MOSTRAR_MENSAJES_OBSERVACIONES
        );

        if (rcd.getApellido1Testigo1() != null) {
            if (primerApellidoTestigo1Original != null) {
                //Si se cambio el primer apellido del inscrito con respecto a lo
                //encontrad en base de datos...
                if (!rcd.getApellido1Testigo1().equals(primerApellidoTestigo1Original)) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO1_TESTIGO1()),
                            "Dato Original: \"" + primerApellidoTestigo1Original + "\", Dato Modificado: \"" + rcd.getApellido1Testigo1() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            } else {
                if (!rcd.getApellido1Testigo1().isEmpty()) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO1_TESTIGO1()),
                            "Dato Original: \" \", Dato Modificado: \"" + rcd.getApellido1Testigo1() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            }
        }

        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO2_TESTIGO1()),
                MOSTRAR_MENSAJES_OBSERVACIONES
        );

        if (rcd.getApellido2Testigo1() != null) {
            if (segundoApellidoTestigo1Original != null) {
                //Si se cambio el primer apellido del inscrito con respecto a lo
                //encontrad en base de datos...
                if (!rcd.getApellido2Testigo1().equals(segundoApellidoTestigo1Original)) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO2_TESTIGO1()),
                            "Dato Original: \"" + segundoApellidoTestigo1Original + "\", Dato Modificado: \"" + rcd.getApellido2Testigo1() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            } else {
                if (!rcd.getApellido2Testigo1().isEmpty()) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO2_TESTIGO1()),
                            "Dato Original: \" \", Dato Modificado: \"" + rcd.getApellido2Testigo1() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            }
        }

        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE1_TESTIGO1()),
                MOSTRAR_MENSAJES_OBSERVACIONES
        );

        if (rcd.getNombre1Testigo1() != null) {
            if (primerNombreTestigo1Original != null) {
                //Si se cambio el primer apellido del inscrito con respecto a lo
                //encontrad en base de datos...
                if (!rcd.getNombre1Testigo1().equals(primerNombreTestigo1Original)) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE1_TESTIGO1()),
                            "Dato Original: \"" + primerNombreTestigo1Original + "\", Dato Modificado: \"" + rcd.getNombre1Testigo1() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            } else {
                if (!rcd.getNombre1Testigo1().isEmpty()) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE1_TESTIGO1()),
                            "Dato Original: \" \", Dato Modificado: \"" + rcd.getNombre1Testigo1() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            }
        }

        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE2_TESTIGO1()),
                MOSTRAR_MENSAJES_OBSERVACIONES
        );

        if (rcd.getNombre2Testigo1() != null) {
            if (segundoNombreTestigo1Original != null) {
                //Si se cambio el primer apellido del inscrito con respecto a lo
                //encontrad en base de datos...
                if (!rcd.getNombre2Testigo1().equals(segundoNombreTestigo1Original)) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE2_TESTIGO1()),
                            "Dato Original: \"" + segundoNombreTestigo1Original + "\", Dato Modificado: \"" + rcd.getNombre2Testigo1() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            } else {
                if (!rcd.getNombre2Testigo1().isEmpty()) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE2_TESTIGO1()),
                            "Dato Original: \" \", Dato Modificado: \"" + rcd.getNombre2Testigo1() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            }
        }
    }
    // </editor-fold>
}
