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
 * Bean encargado de la logica de negocio relacionada con el testigo 2 en la
 * postGrabacion de un registro RCD
 *
 * @author Henry
 */
@ManagedBean(name = "testigo2Bean")
@ViewScoped
public class Testigo2Bean extends ComunBean implements Serializable {

    // <editor-fold desc="Buscar y Cargar Datos Testigo 2" defaultstate="collapsed">
    /**
     * Verifica el numero de documento del testigo 2
     *
     * @param rcd
     * @param claseDocumentoTestigo2
     */
    public void buscarYCargarDatosTestigo2(Rcd rcd, TipoDocRCx claseDocumentoTestigo2) {
        System.out.println("Iniciar Verificacion del Testigo2");
        String documentoIdentidadTestigo2 = rcd.getNumDocIdentidadTestigo2();
        System.out.println("documentoDelTestigo2 === " + documentoIdentidadTestigo2);
        //Si se eligió una clase de documento
        if (claseDocumentoTestigo2 != null && claseDocumentoTestigo2.getTipoDoc() != null) {
            //Obtener la clase de documento elegida para el testigo 2
            String claseDocTestigo2Elegido = claseDocumentoTestigo2.getTipoDoc().getClaseDoc();
            System.out.println("claseDocTestigo2Elegido " + claseDocTestigo2Elegido);
            //Si la clase de documento elegida es cédula
            if (claseDocTestigo2Elegido.equals(TIPO_DOCUMENTO_CEDULA)) {
                buscarYCargarDatosTestigo2PorCC(rcd, documentoIdentidadTestigo2);
            }
            //Si la clase de documento elegida es tarjeta de identidad
            if (claseDocTestigo2Elegido.equals(TIPO_DOCUMENTO_TARJETA_IDENTIDAD)) {
                buscarYCargarDatosTestigo2PorTI(rcd, documentoIdentidadTestigo2);
            }
            //Si la clase de documento elegida es registro civil
            if (claseDocTestigo2Elegido.equals(TIPO_DOCUMENTO_REGISTRO_CIVIL)) {
                buscarYCargarDatosTestigo2PorRC(rcd, documentoIdentidadTestigo2);
            }
        } else {
            System.out.println("NO eligio ninguna clase de documento");
        }
    }
    // </editor-fold>

    // <editor-fold desc="Buscar y Cargar Datos Testigo 2 por CC" defaultstate="collapsed">
    private void buscarYCargarDatosTestigo2PorCC(Rcd rcd, String documentoIdentidadTestigo2) {
        //Buscar el numero de documento en la tabla ANI y verificar
        //que la vigencia sea igual a 0, 12 para el caso del testigo 2
        System.out.println("documentoIdentidadTestigo2 " + documentoIdentidadTestigo2);
        Pattern patronNumerico = Pattern.compile("^[0-9]*$");
        Matcher comparadorNumerico = patronNumerico.matcher(documentoIdentidadTestigo2);
        if (comparadorNumerico.matches()) {
            //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
            //del numero de documento del testigo 2
            observacionesBean.eliminarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO2()),
                    MOSTRAR_MENSAJES_OBSERVACIONES
            );
            Long nuip = new Long(documentoIdentidadTestigo2);
            System.out.println("nuip long " + nuip);
            List<Integer> codigosVigencia = new ArrayList<Integer>();
            codigosVigencia.add(0);
            codigosVigencia.add(12);
            Ani aniEncontrado = postGrabacionRCDConsultasBean.obtenerAniPorNuipYCodigosVigencia(nuip, codigosVigencia);
            //Si se encuentro el registro en ANI                
            if (aniEncontrado != null) {
                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado", "Se encontro el registro en ANI por nuip");
                //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA
                //del numero de documento del testigo 2
                observacionesBean.eliminarObservacionRCD(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO2()),
                        MOSTRAR_MENSAJES_OBSERVACIONES
                );
                //El sistema carga los datos en el formulario, con posibilidad de edicion
                rcd.setApellido1Testigo2(aniEncontrado.getANIApellido1());
                rcd.setApellido2Testigo2(aniEncontrado.getANIApellido2());
                rcd.setNombre1Testigo2(aniEncontrado.getANINombre1());
                rcd.setNombre2Testigo2(aniEncontrado.getANINombre2());
            } else { //Si no se encontro nada
                //Agregar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
                //al numero de documento del testigo 2
                observacionesBean.agregarObservacionRCD(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO2()),
                        "El documento no fue encontrado en las bases de datos o no cumple las condiciones de estado ANI, SRCW o SIRC",
                        OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                rcd.setApellido1Testigo2(null);
                rcd.setApellido2Testigo2(null);
                rcd.setNombre1Testigo2(null);
                rcd.setNombre2Testigo2(null);
            }
        } else {
            //Agregar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
            //al numero de documento del inscrito
            observacionesBean.agregarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO2()),
                    "El documento no fue encontrado en las bases de datos o no cumple las condiciones de estado ANI, SRCW o SIRC",
                    OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
            rcd.setApellido1Testigo2(null);
            rcd.setApellido2Testigo2(null);
            rcd.setNombre1Testigo2(null);
            rcd.setNombre2Testigo2(null);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Buscar y Cargar Datos Testigo 2 por TI" defaultstate="collapsed">
    private void buscarYCargarDatosTestigo2PorTI(Rcd rcd, String documentoIdentidadTestigo2) {
        //Buscar en VTI
        SircTI sircTIEncontrado = postGrabacionRCDConsultasBean.obtenerSircTiPorNumeroDocumento(documentoIdentidadTestigo2);

        //Si se encontro el registro en VTI
        if (sircTIEncontrado != null) {
            lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado", "Se encontro el registro en VTI por numero de documento");
            //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
            //del numero de documento del testigo 2
            observacionesBean.eliminarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO2()),
                    MOSTRAR_MENSAJES_OBSERVACIONES
            );
            //El sistema carga los datos en el formulario, con posibilidad de edicion
            rcd.setApellido1Testigo2(sircTIEncontrado.getApellido1());
            rcd.setApellido2Testigo2(sircTIEncontrado.getApellido2());
            rcd.setNombre1Testigo2(sircTIEncontrado.getNombre1());
            rcd.setNombre2Testigo2(sircTIEncontrado.getNombre2());
        } else { //Si no se encontro nada
            //Agregar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
            //al numero de documento del testigo 2
            observacionesBean.agregarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO2()),
                    "El documento no fue encontrado en las bases de datos o no cumple las condiciones de estado ANI, SRCW o SIRC",
                    OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
            rcd.setApellido1Testigo2(null);
            rcd.setApellido2Testigo2(null);
            rcd.setNombre1Testigo2(null);
            rcd.setNombre2Testigo2(null);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Buscar y Cargar Datos Testigo 2 por RC" defaultstate="collapsed">
    private void buscarYCargarDatosTestigo2PorRC(Rcd rcd, String documentoIdentidadTestigo2) {
        //Buscar en RCN si el estado es Autorizado o Grabado Confirmado
        List<String> estadosProceso = new ArrayList<String>();
        estadosProceso.add(ESTADO_AUTORIZADO);
        estadosProceso.add(ESTADO_CONFIRMACION_GRABADO);
        Rcn rcnEncontrado = postGrabacionRCDConsultasBean.buscarRegistroRCNPorNumDocInscritoYEstado(documentoIdentidadTestigo2, estadosProceso);

        //Si se encontro el registro en RCN
        if (rcnEncontrado != null) { //Si se encontro el registro en RNC
            lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado", "Se encontro el registro en RCN por numero de documento");
            //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
            //del numero de documento del testigo 2
            observacionesBean.eliminarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO2()),
                    MOSTRAR_MENSAJES_OBSERVACIONES
            );
            //El sistema carga los datos en el formulario, con posibilidad de edicion
            rcd.setApellido1Testigo2(rcnEncontrado.getPrimerApellidoInscrito());
            rcd.setApellido2Testigo2(rcnEncontrado.getSegundoApellidoInscrito());
            rcd.setNombre1Testigo2(rcnEncontrado.getPrimerNombreInscrito());
            rcd.setNombre2Testigo2(rcnEncontrado.getSegundoNombreInscrito());
        } else {
            //Buscar en VRNC por nuip numerico y estado con expresion valido
            SircRCNNuip sircRCNNuipNumericoEncontrado = postGrabacionRCDConsultasBean.obtenerSircRCNNuipPorNuipNumericoYEstadoValido(documentoIdentidadTestigo2);
            if (sircRCNNuipNumericoEncontrado != null) { //Si se encontro el registro en VRNC por nuip numerico
                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado", "Se encontro el registro en VRCN por nuip numerico");
                //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
                //del numero de documento del testigo 2
                observacionesBean.eliminarObservacionRCD(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO2()),
                        MOSTRAR_MENSAJES_OBSERVACIONES
                );
                //El sistema carga los datos en el formulario, con posibilidad de edicion
                rcd.setApellido1Testigo2(sircRCNNuipNumericoEncontrado.getApellido1());
                rcd.setApellido2Testigo2(sircRCNNuipNumericoEncontrado.getApellido2());
                rcd.setNombre1Testigo2(sircRCNNuipNumericoEncontrado.getNombre1());
                rcd.setNombre2Testigo2(sircRCNNuipNumericoEncontrado.getNombre2());
            } else {
                //Buscar en VRNC por nuip alfanumerico y estado con expresion valido
                SircRCNNuip sircRCNNuipAlfanumericoEncontrado = postGrabacionRCDConsultasBean.obtenerSircRCNNuipPorNuipAlfanumericoYEstadoValido(documentoIdentidadTestigo2);
                //Si se encontro el registro en VRNC por nuip alfanumerico
                if (sircRCNNuipAlfanumericoEncontrado != null) {
                    lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado", "Se encontro el registro en VRCN por nuip alfanumerico");
                    //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
                    //del numero de documento del testigo 2
                    observacionesBean.eliminarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO2()),
                            MOSTRAR_MENSAJES_OBSERVACIONES
                    );
                    //El sistema carga los datos en el formulario, con posibilidad de edicion
                    rcd.setApellido1Testigo2(sircRCNNuipAlfanumericoEncontrado.getApellido1());
                    rcd.setApellido2Testigo2(sircRCNNuipAlfanumericoEncontrado.getApellido2());
                    rcd.setNombre1Testigo2(sircRCNNuipAlfanumericoEncontrado.getNombre1());
                    rcd.setNombre2Testigo2(sircRCNNuipAlfanumericoEncontrado.getNombre2());
                } else {
                    //Buscar en VNIPRNC por nip y estado con expresion valido
                    SircRCNNip sircRCNNipEncontrado = postGrabacionRCDConsultasBean.obtenerSircRCNNipPorNipYEstadoValido(documentoIdentidadTestigo2);
                    if (sircRCNNipEncontrado != null) { //Si se encontro el registro en VNIPRNC
                        lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado", "Se encontro el registro en VNIPRNC por nip");
                        //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA
                        //del numero de documento del testigo 2
                        observacionesBean.eliminarObservacionRCD(
                                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                                Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO2()),
                                MOSTRAR_MENSAJES_OBSERVACIONES
                        );
                        //El sistema carga los datos en el formulario, con posibilidad de edicion
                        rcd.setApellido1Testigo2(sircRCNNipEncontrado.getApellido1());
                        rcd.setApellido2Testigo2(sircRCNNipEncontrado.getApellido2());
                        rcd.setNombre1Testigo2(sircRCNNipEncontrado.getNombre1());
                        rcd.setNombre2Testigo2(sircRCNNipEncontrado.getNombre2());
                    } else { //Si no se encontro nada
                        //Agregar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA 
                        //al numero de documento del testigo 2                        
                        observacionesBean.agregarObservacionRCD(
                                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                                Integer.parseInt(observacionesBean.getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO2()),
                                "El documento no fue encontrado en las bases de datos o no cumple las condiciones de estado ANI, SRCW o SIRC",
                                OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                        rcd.setApellido1Testigo2(null);
                        rcd.setApellido2Testigo2(null);
                        rcd.setNombre1Testigo2(null);
                        rcd.setNombre2Testigo2(null);
                    }
                }
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Validar Documento Testigo 2" defaultstate="collapsed">
    /**
     * Se encarga de validar los datos de la pestaña "Datos del Testigo 1"
     *
     * @param rcd
     * @param claseDocumentoTestigo2
     */
    public void validarDocumentoTestigo2(Rcd rcd, TipoDocRCx claseDocumentoTestigo2) {
        //Si se seleccion una clase de documento para el testigo 2
        if (claseDocumentoTestigo2 != null && claseDocumentoTestigo2.getTipoDoc() != null) {
            //Si se indico como clase de documento del Identidad "Sin Testigo"
            if (claseDocumentoTestigo2.getTipoDoc().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_TESTIGO)) {
                //Si se introdujo el primer apellido o el primer nombre del testigo 2
                if (rcd.getApellido1Testigo2() != null && rcd.getNombre1Testigo2() != null) {
                    if (!rcd.getApellido1Testigo2().isEmpty() || !rcd.getNombre1Testigo2().isEmpty()) {
                        //El sistema asigna la observacion OBSERVACIONES_IDENTIFICACION_DEL_TESTIGO_NO_IDONEA 
                        //a la clase de documento del testigo 2
                        observacionesBean.agregarObservacionRCD(
                                Integer.parseInt(observacionesBean.getOBSERVACIONES_IDENTIFICACION_DEL_TESTIGO_NO_IDONEA()),
                                Integer.parseInt(observacionesBean.getCAMPO_RCD_CLASE_DOC_IDENTIDAD_TESTIGO2()),
                                "Identificación del testigo 2 no idonea",
                                OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                    } else {
                        //Eliminar la observacion OBSERVACIONES_IDENTIFICACION_DEL_TESTIGO_NO_IDONEA 
                        //de la clase de documento del testigo 2
                        observacionesBean.eliminarObservacionRCD(
                                Integer.parseInt(observacionesBean.getOBSERVACIONES_IDENTIFICACION_DEL_TESTIGO_NO_IDONEA()),
                                Integer.parseInt(observacionesBean.getCAMPO_RCD_CLASE_DOC_IDENTIDAD_TESTIGO2()),
                                MOSTRAR_MENSAJES_OBSERVACIONES
                        );
                    }
                }
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Validar Datos Basicos Testigo2" defaultstate="collapsed">
    /**
     * Valida si los datos basicos del testigo1 fueron modificados con respecto
     * a los datos basicos que se encontraron en base de datos
     *
     * @param rcd El registro RCD que tiene los datos del testigo 2 a guardar
     * @param primerApellidoTestigo2Original El primer apellido del testigo 2
     * encontrado en base de datos
     * @param segundoApellidoTestigo2Original El segundo apellido del testigo 2
     * encontrado en base de datos
     * @param primerNombreTestigo2Original El primer nombre del testigo 2
     * encontrado en base de datos
     * @param segundoNombreTestigo2Original El segundo nombre del testigo 2
     * encontrado en base de datos
     */
    public void validarDatosBasicosTestigo2(
            Rcd rcd,
            String primerApellidoTestigo2Original,
            String segundoApellidoTestigo2Original,
            String primerNombreTestigo2Original,
            String segundoNombreTestigo2Original) {

        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO1_TESTIGO2()),
                MOSTRAR_MENSAJES_OBSERVACIONES
        );

        if (rcd.getApellido1Testigo2() != null) {
            if (primerApellidoTestigo2Original != null) {
                //Si se cambio el primer apellido del inscrito con respecto a lo
                //encontrad en base de datos...
                if (!rcd.getApellido1Testigo2().equals(primerApellidoTestigo2Original)) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO1_TESTIGO2()),
                            "Dato Original: \"" + primerApellidoTestigo2Original + "\", Dato Modificado: \"" + rcd.getApellido1Testigo2() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            } else {
                if (!rcd.getApellido1Testigo2().isEmpty()) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO1_TESTIGO2()),
                            "Dato Original: \" \", Dato Modificado: \"" + rcd.getApellido1Testigo2() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            }
        }

        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO2_TESTIGO2()),
                MOSTRAR_MENSAJES_OBSERVACIONES
        );

        if (rcd.getApellido2Testigo2() != null) {
            if (segundoApellidoTestigo2Original != null) {
                //Si se cambio el primer apellido del inscrito con respecto a lo
                //encontrad en base de datos...
                if (!rcd.getApellido2Testigo2().equals(segundoApellidoTestigo2Original)) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO2_TESTIGO2()),
                            "Dato Original: \"" + segundoApellidoTestigo2Original + "\", Dato Modificado: \"" + rcd.getApellido2Testigo2() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            } else {
                if (!rcd.getApellido2Testigo2().isEmpty()) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO2_TESTIGO2()),
                            "Dato Original: \" \", Dato Modificado: \"" + rcd.getApellido2Testigo2() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            }
        }

        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE1_TESTIGO2()),
                MOSTRAR_MENSAJES_OBSERVACIONES
        );

        if (rcd.getNombre1Testigo2() != null) {
            if (primerNombreTestigo2Original != null) {
                //Si se cambio el primer apellido del inscrito con respecto a lo
                //encontrad en base de datos...
                if (!rcd.getNombre1Testigo2().equals(primerNombreTestigo2Original)) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE1_TESTIGO2()),
                            "Dato Original: \"" + primerNombreTestigo2Original + "\", Dato Modificado: \"" + rcd.getNombre1Testigo2() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            } else {
                if (!rcd.getNombre1Testigo2().isEmpty()) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE1_TESTIGO2()),
                            "Dato Original: \" \", Dato Modificado: \"" + rcd.getNombre1Testigo2() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            }
        }

        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE2_TESTIGO2()),
                MOSTRAR_MENSAJES_OBSERVACIONES
        );

        if (rcd.getNombre2Testigo2() != null) {
            if (segundoNombreTestigo2Original != null) {
                //Si se cambio el primer apellido del inscrito con respecto a lo
                //encontrad en base de datos...
                if (!rcd.getNombre2Testigo2().equals(segundoNombreTestigo2Original)) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE2_TESTIGO2()),
                            "Dato Original: \"" + segundoNombreTestigo2Original + "\", Dato Modificado: \"" + rcd.getNombre2Testigo2() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            } else {
                if (!rcd.getNombre2Testigo2().isEmpty()) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE2_TESTIGO2()),
                            "Dato Original: \" \", Dato Modificado: \"" + rcd.getNombre2Testigo2() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            }
        }
    }
    // </editor-fold>
}
