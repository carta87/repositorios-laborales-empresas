/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.postgrabacionrcd;

import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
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
 * Bean encargado de la logica de negocio relacionada con el inscrito en la
 * postGrabacion de un registro RCD
 *
 * @author Henry
 */
@ManagedBean(name = "inscritoBean")
@ViewScoped
public class InscritoBean extends ComunBean implements Serializable {

    // <editor-fold desc="Establecer Numero Documento Tomo y Folio" defaultstate="collapsed">
    /**
     * Establece el numero de documento tipo tomo y folio
     *
     * @param rcd El registro RCD
     * @param claseDocumentoInscrito La clase de documento del inscrito
     * @param numDocInscritoNumTomo El numero de tomo del numero de documento
     * (NO del registro)
     * @param numDocInscritoNumFolio El numero de folio del numero de documento
     * (NO del registro)
     * @param numDocInscritoCodOficina El codigo de la oficina del numero de
     * documento (NO del registro)
     * @param numDocInscritoTipoRegistro El tpo de registro del numero de
     * documento (NO del registro)
     */
    public void establecerNumeroDocTomoFolio(Rcd rcd, TipoDocRCx claseDocumentoInscrito, String numDocInscritoNumTomo,
            String numDocInscritoNumFolio, String numDocInscritoCodOficina, String numDocInscritoTipoRegistro) {
        //Si se eligió una clase de documento
        if (claseDocumentoInscrito != null) {
            //Obtener la clase de documento elegida para el inscrito
            String claseDocInscritoElegido = claseDocumentoInscrito.getTipoDoc().getClaseDoc();
            //Si la clase de documento del inscrito es tomo y folio
            if (claseDocInscritoElegido.equals(TIPO_DOCUMENTO_TOMO_FOLIO)) {
                //El numero de documento del inscrito esta compuesto por
                //El numero del tomo, el numero del folio, la oficina
                //y el tipo de registro separados por coma(,)
                StringBuilder sb = new StringBuilder();
                sb.append("T:").append(numDocInscritoNumTomo).append(",");
                sb.append("F:").append(numDocInscritoNumFolio).append(",");
                sb.append(numDocInscritoCodOficina).append(numDocInscritoTipoRegistro);
                rcd.setNumDocIdentidadFallecido(sb.toString());
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Verificar Formato Numero Documento Inscrito" defaultstate="collapsed">
    /**
     *
     * @param rcd
     * @param claseDocumentoInscrito
     * @return
     */
    public boolean verificarFormatoNumDocumento(Rcd rcd, TipoDocRCx claseDocumentoInscrito) {
        boolean numDocInscritoEsValido = false;

        //Si se eligió una clase de documento
        if (claseDocumentoInscrito != null) {
            //Obtener la clase de documento elegida para el inscrito
            String claseDocInscritoElegido = claseDocumentoInscrito.getTipoDoc().getClaseDoc();
            //Obtener el número de documento de identidad del inscrito
            String documentoIdentidadInscrito = rcd.getNumDocIdentidadFallecido();

            System.out.println("---Clase de Documento: " + claseDocInscritoElegido);
            System.out.println("---Numero de Documento: " + documentoIdentidadInscrito);

            //Validar el formato del numero de documento del inscrito          
            numDocInscritoEsValido = validarFormatoNumeroDocumentoInscrito(claseDocInscritoElegido, documentoIdentidadInscrito);

            //Si el numero de documento del inscrito es valido
            if (numDocInscritoEsValido) {
                //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA del numero de documento del inscrito
                observacionesBean.eliminarObservacionRCD(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCD_NUMERO_DOCUMENTO_FALLECIDO()),
                        MOSTRAR_MENSAJES_OBSERVACIONES
                );
            } else {
                //Si el numero de documento del inscrito no es valido,
                //el sistema asigna la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA                
                observacionesBean.agregarObservacionRCD(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCD_NUMERO_DOCUMENTO_FALLECIDO()),
                        "NUIP o NIP invalido.",
                        OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Información", "NUIP o NIP invalido");
            }

        } else {
            System.out.println("NO eligio ninguna clase de documento");
        }

        return numDocInscritoEsValido;
    }
    // </editor-fold>

    // <editor-fold desc="Validar Formato Numero Documento Inscrito" defaultstate="collapsed">
    /**
     * Valida que el numero de documento del inscrito tenga el formato correcto
     *
     * @param claseDocumentoElegida El codigo de la clase del documento a
     * validar (Eje: TI, CC, RC, etc)
     * @param numeroDocumentoAValidar El numero de documento a validar
     * @return TRUE si el numero de documento es valido, FALSE en caso contrario
     */
    private boolean validarFormatoNumeroDocumentoInscrito(String claseDocumentoElegida, String numeroDocumentoAValidar) {
        boolean numeroDocumentoEsValido = false;
        if (claseDocumentoElegida != null && numeroDocumentoAValidar != null) {
            boolean validacion1 = false;
            boolean validacion2 = false;

            //Si la clase de documento elegida para el inscrito
            //es cedula, registro civil o tarjeta de identidad
            if (claseDocumentoElegida.equals(TIPO_DOCUMENTO_CEDULA)
                    || claseDocumentoElegida.equals(TIPO_DOCUMENTO_REGISTRO_CIVIL)
                    || claseDocumentoElegida.equals(TIPO_DOCUMENTO_TARJETA_IDENTIDAD)) {

                //Si la clase de documento elegida es cédula
                if (claseDocumentoElegida.equals(TIPO_DOCUMENTO_CEDULA)) {
                    Pattern patron1y10Digitos = Pattern.compile("^[0-9]{1,10}$");
                    Matcher comparador1y10Digitos = patron1y10Digitos.matcher(numeroDocumentoAValidar);
                    validacion1 = comparador1y10Digitos.matches();
                }
                //Si la clase de documento elegida es registro civil o tarjeta de identidad
                if (claseDocumentoElegida.equals(TIPO_DOCUMENTO_REGISTRO_CIVIL) || claseDocumentoElegida.equals(TIPO_DOCUMENTO_TARJETA_IDENTIDAD)) {
                    Pattern patron10y11Digitos = Pattern.compile("^[0-9]{10,11}$");
                    Matcher comparador10y11Digitos = patron10y11Digitos.matcher(numeroDocumentoAValidar);
                    validacion1 = comparador10y11Digitos.matches();
                }

                if (numeroDocumentoAValidar.length() == 10) {
                    //Verificar que los 3 primeros caracteres sean alfanumericos
                    String codOficina = numeroDocumentoAValidar.substring(0, 3);
                    Pattern patronAlfanumerico = Pattern.compile("^[a-zA-Z0-9]*$");
                    Matcher comparadorAlfaNumerico = patronAlfanumerico.matcher(codOficina);
                    boolean validacionInterna1 = comparadorAlfaNumerico.matches();

                    //Verificar que los 7 ultimos caracteres sean un consecutivo
                    //mayor que 3000000
                    String consecutivo = numeroDocumentoAValidar.substring(3, 10);
                    Pattern patronNumerico = Pattern.compile("^[0-9]*$");
                    Matcher comparadorNumerico = patronNumerico.matcher(consecutivo);
                    boolean validacionInterna2 = false;
                    if (comparadorNumerico.matches()) {
                        Integer consecutivoInt = Integer.parseInt(consecutivo);
                        if (consecutivoInt > 3000000) {
                            validacionInterna2 = true;
                        }
                    }
                    validacion2 = validacionInterna1 && validacionInterna2;
                }
                numeroDocumentoEsValido = validacion1 || validacion2;
            } else {
                //Si la clase de documento elegida para el inscrito
                //es diferente a cedula, registro civil o tarjeta de identidad
                numeroDocumentoEsValido = true;
            }
        }
        return numeroDocumentoEsValido;
    }
    // </editor-fold>    

    // <editor-fold desc="Cargar Datos Ingresados por NAFS" defaultstate="collapsed">
    /**
     * Carga los datos digitados en la busqueda por NAFS al regitro RCD
     *
     * @param rcd El registro RCD actual
     * @param nafsPrimerApellido Primer apellido del inscrito digitado en NAFS
     * @param nafsSegundoApellido Segundo apellido del inscrito digitado en NAFS
     * @param nafsPrimerNombre Primer nombre del inscrito digitado en NAFS
     * @param nafsSegundoNombre Segundo nombre del inscrito digitado en NAFS
     * @param nafsSexo Sexo del inscrito digitado en NAFS
     */
    public void cargarDatosIngresadosPorNAFS(
            Rcd rcd,
            String nafsPrimerApellido,
            String nafsSegundoApellido,
            String nafsPrimerNombre,
            String nafsSegundoNombre,
            Sexo nafsSexo) {
        rcd.setApellido1Fallecido(nafsPrimerApellido);
        rcd.setApellido2Fallecido(nafsSegundoApellido);
        rcd.setNombre1Fallecido(nafsPrimerNombre);
        rcd.setNombre2Fallecido(nafsSegundoNombre);
        rcd.setSexo(nafsSexo);
    }
    // </editor-fold>    

    // <editor-fold desc="Buscar y Cargar Datos Inscrito" defaultstate="collapsed">
    public void buscarYCargarDatosInscrito(Rcd rcd, TipoDocRCx claseDocumentoInscrito) {
        //Si se eligió una clase de documento
        if (claseDocumentoInscrito != null) {
            //Obtener la clase de documento elegida para el inscrito
            String claseDocInscritoElegido = claseDocumentoInscrito.getTipoDoc().getClaseDoc();
            //Obtener el número de documento de identidad del inscrito
            String documentoIdentidadInscrito = rcd.getNumDocIdentidadFallecido();
            //Si la clase de documento elegida es cédula
            if (claseDocInscritoElegido.equals(TIPO_DOCUMENTO_CEDULA)) {
                buscarYCargarDatosInscritoPorCC(rcd, documentoIdentidadInscrito);
            }
            //Si la clase de documento elegida es tarjeta de identidad
            if (claseDocInscritoElegido.equals(TIPO_DOCUMENTO_TARJETA_IDENTIDAD)) {
                buscarYCargarDatosInscritoPorTI(rcd, documentoIdentidadInscrito);
            }
            //Si la clase de documento elegida es registro civil
            if (claseDocInscritoElegido.equals(TIPO_DOCUMENTO_REGISTRO_CIVIL)) {
                buscarYCargarDatosInscritoPorRC(rcd, documentoIdentidadInscrito);
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Buscar y Cargar Datos Inscrito por CC" defaultstate="collapsed">
    private void buscarYCargarDatosInscritoPorCC(Rcd rcd, String documentoIdentidadInscrito) {
        //Buscar el numero de documento en la tabla ANI y verificar
        //que la vigencia sea igual a 0, 12, 14, 21, 51 para
        //el caso del inscrito
        System.out.println("documentoIdentidadInscrito " + documentoIdentidadInscrito);
        Pattern patronNumerico = Pattern.compile("^[0-9]*$");
        Matcher comparadorNumerico = patronNumerico.matcher(documentoIdentidadInscrito);
        if (comparadorNumerico.matches()) {
            //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA del numero de documento del inscrito
            observacionesBean.eliminarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_NUMERO_DOCUMENTO_FALLECIDO()),
                    MOSTRAR_MENSAJES_OBSERVACIONES
            );
            Long nuip = new Long(documentoIdentidadInscrito);
            System.out.println("nuip long " + nuip);
            List<Integer> codigosVigencia = new ArrayList<Integer>();
            codigosVigencia.add(0);
            codigosVigencia.add(12);
            codigosVigencia.add(14);
            codigosVigencia.add(21);
            codigosVigencia.add(51);
            Ani aniEncontrado = postGrabacionRCDConsultasBean.obtenerAniPorNuipYCodigosVigencia(
                    nuip, codigosVigencia);
            //Si se encuentro el registro en ANI                
            if (aniEncontrado != null) {
                //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA del numero de documento del inscrito
                observacionesBean.eliminarObservacionRCD(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCD_NUMERO_DOCUMENTO_FALLECIDO()),
                        MOSTRAR_MENSAJES_OBSERVACIONES
                );
                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado", "Se encontro el registro en ANI por nuip");
                //El sistema carga los datos en el formulario, con posibilidad de edicion
                rcd.setApellido1Fallecido(aniEncontrado.getANIApellido1());
                rcd.setApellido2Fallecido(aniEncontrado.getANIApellido2());
                rcd.setNombre1Fallecido(aniEncontrado.getANINombre1());
                rcd.setNombre2Fallecido(aniEncontrado.getANINombre2());
                Sexo sexo = postGrabacionRCDConsultasBean.obtenerSexoPorCodigo(aniEncontrado.getANISexo());
                if (sexo != null) {
                    rcd.setSexo(sexo);
                }
            } else { //Si no se encontro nada
                //Agregar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA al numero de documento del inscrito
                observacionesBean.agregarObservacionRCD(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCD_NUMERO_DOCUMENTO_FALLECIDO()),
                        "El documento no fue encontrado en las bases de datos o no cumple las condiciones de estado ANI, SRCW o SIRC",
                        OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                rcd.setApellido1Fallecido(null);
                rcd.setApellido2Fallecido(null);
                rcd.setNombre1Fallecido(null);
                rcd.setNombre2Fallecido(null);
                rcd.setSexo(null);
            }
        } else {
            //Agregar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA al numero de documento del inscrito
            observacionesBean.agregarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_NUMERO_DOCUMENTO_FALLECIDO()),
                    "El documento no fue encontrado en las bases de datos o no cumple las condiciones de estado ANI, SRCW o SIRC",
                    OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
            rcd.setApellido1Fallecido(null);
            rcd.setApellido2Fallecido(null);
            rcd.setNombre1Fallecido(null);
            rcd.setNombre2Fallecido(null);
            rcd.setSexo(null);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Buscar y Cargar Datos Inscrito por TI" defaultstate="collapsed">
    private void buscarYCargarDatosInscritoPorTI(Rcd rcd, String documentoIdentidadInscrito) {
        //Buscar en VTI
        SircTI sircTIEncontrado = postGrabacionRCDConsultasBean.obtenerSircTiPorNumeroDocumento(documentoIdentidadInscrito);
        //Si se encontro el registro en VTI
        if (sircTIEncontrado != null) {
            //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA del numero de documento del inscrito
            observacionesBean.eliminarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_NUMERO_DOCUMENTO_FALLECIDO()),
                    MOSTRAR_MENSAJES_OBSERVACIONES
            );
            lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado", "Se encontro el registro en VTI por numero de documento");
            //El sistema carga los datos en el formulario, con posibilidad de edicion
            rcd.setApellido1Fallecido(sircTIEncontrado.getApellido1());
            rcd.setApellido2Fallecido(sircTIEncontrado.getApellido2());
            rcd.setNombre1Fallecido(sircTIEncontrado.getNombre1());
            rcd.setNombre2Fallecido(sircTIEncontrado.getNombre2());
            Sexo sexo = postGrabacionRCDConsultasBean.obtenerSexoPorCodigo(sircTIEncontrado.getSexo());
            if (sexo != null) {
                rcd.setSexo(sexo);
            }
        } else { //Si no se encontro nada
            //Agregar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA al numero de documento del inscrito
            observacionesBean.agregarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_NUMERO_DOCUMENTO_FALLECIDO()),
                    "El documento no fue encontrado en las bases de datos o no cumple las condiciones de estado ANI, SRCW o SIRC",
                    OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
            rcd.setApellido1Fallecido(null);
            rcd.setApellido2Fallecido(null);
            rcd.setNombre1Fallecido(null);
            rcd.setNombre2Fallecido(null);
            rcd.setSexo(null);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Buscar y Cargar Datos Inscrito por RC" defaultstate="collapsed">
    private void buscarYCargarDatosInscritoPorRC(Rcd rcd, String documentoIdentidadInscrito) {
        //Buscar en RCN si el estado es Autorizado o Grabado Confirmado
        List<String> estadosProceso = new ArrayList<String>();
        estadosProceso.add(ESTADO_AUTORIZADO);
        estadosProceso.add(ESTADO_CONFIRMACION_GRABADO);
        Rcn rcnEncontrado = postGrabacionRCDConsultasBean.buscarRegistroRCNPorNumDocInscritoYEstado(documentoIdentidadInscrito, estadosProceso);
        //Si se encontro el registro en RCN
        if (rcnEncontrado != null) {
            lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado", "Se encontro el registro en RCN por numero de documento");
            //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA del numero de documento del inscrito
            observacionesBean.eliminarObservacionRCD(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCD_NUMERO_DOCUMENTO_FALLECIDO()),
                    MOSTRAR_MENSAJES_OBSERVACIONES
            );
            //El sistema carga los datos en el formulario, con posibilidad de edicion
            rcd.setApellido1Fallecido(rcnEncontrado.getPrimerApellidoInscrito());
            rcd.setApellido2Fallecido(rcnEncontrado.getSegundoApellidoInscrito());
            rcd.setNombre1Fallecido(rcnEncontrado.getPrimerNombreInscrito());
            rcd.setNombre2Fallecido(rcnEncontrado.getSegundoNombreInscrito());
            Sexo sexo = postGrabacionRCDConsultasBean.obtenerSexoPorCodigo(rcnEncontrado.getSexo().getCodSexo() + "");
            if (sexo != null) {
                rcd.setSexo(sexo);
            }
        } else {
            //Buscar en VRNC por nuip numerico y estado con expresion valido
            SircRCNNuip sircRCNNuipNumericoEncontrado = postGrabacionRCDConsultasBean.obtenerSircRCNNuipPorNuipNumericoYEstadoValido(documentoIdentidadInscrito);
            //Si se encontro el registro en VRNC por nuip numerico
            if (sircRCNNuipNumericoEncontrado != null) {
                //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA del numero de documento del inscrito
                observacionesBean.eliminarObservacionRCD(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCD_NUMERO_DOCUMENTO_FALLECIDO()),
                        MOSTRAR_MENSAJES_OBSERVACIONES
                );
                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado", "Se encontro el registro en VRCN por nuip numerico");
                //El sistema carga los datos en el formulario, con posibilidad de edicion
                rcd.setApellido1Fallecido(sircRCNNuipNumericoEncontrado.getApellido1());
                rcd.setApellido2Fallecido(sircRCNNuipNumericoEncontrado.getApellido2());
                rcd.setNombre1Fallecido(sircRCNNuipNumericoEncontrado.getNombre1());
                rcd.setNombre2Fallecido(sircRCNNuipNumericoEncontrado.getNombre2());
                Sexo sexo = postGrabacionRCDConsultasBean.obtenerSexoPorCodigo(sircRCNNuipNumericoEncontrado.getSexo());
                if (sexo != null) {
                    rcd.setSexo(sexo);
                }
            } else {
                //Buscar en VRNC por nuip alfanumerico y estado con expresion valido
                SircRCNNuip sircRCNNuipAlfanumericoEncontrado = postGrabacionRCDConsultasBean.obtenerSircRCNNuipPorNuipAlfanumericoYEstadoValido(documentoIdentidadInscrito);
                //Si se encontro el registro en VRNC por nuip alfanumerico
                if (sircRCNNuipAlfanumericoEncontrado != null) {
                    //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA del numero de documento del inscrito
                    observacionesBean.eliminarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_NUMERO_DOCUMENTO_FALLECIDO()),
                            MOSTRAR_MENSAJES_OBSERVACIONES
                    );
                    lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado", "Se encontro el registro en VRCN por nuip alfanumerico");
                    //El sistema carga los datos en el formulario, con posibilidad de edicion
                    rcd.setApellido1Fallecido(sircRCNNuipAlfanumericoEncontrado.getApellido1());
                    rcd.setApellido2Fallecido(sircRCNNuipAlfanumericoEncontrado.getApellido2());
                    rcd.setNombre1Fallecido(sircRCNNuipAlfanumericoEncontrado.getNombre1());
                    rcd.setNombre2Fallecido(sircRCNNuipAlfanumericoEncontrado.getNombre2());
                    Sexo sexo = postGrabacionRCDConsultasBean.obtenerSexoPorCodigo(sircRCNNuipAlfanumericoEncontrado.getSexo());
                    if (sexo != null) {
                        rcd.setSexo(sexo);
                    }
                } else {
                    //Buscar en VNIPRNC por nip y estado con expresion valido
                    SircRCNNip sircRCNNipEncontrado = postGrabacionRCDConsultasBean.obtenerSircRCNNipPorNipYEstadoValido(documentoIdentidadInscrito);
                    //Si se encontro el registro en VNIPRNC
                    if (sircRCNNipEncontrado != null) {
                        //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA del numero de documento del inscrito
                        observacionesBean.eliminarObservacionRCD(
                                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                                Integer.parseInt(observacionesBean.getCAMPO_RCD_NUMERO_DOCUMENTO_FALLECIDO()),
                                MOSTRAR_MENSAJES_OBSERVACIONES
                        );
                        lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Encontrado",
                                "Se encontro el registro en VNIPRNC por nip");
                        //El sistema carga los datos en el formulario, con posibilidad de edicion
                        rcd.setApellido1Fallecido(sircRCNNipEncontrado.getApellido1());
                        rcd.setApellido2Fallecido(sircRCNNipEncontrado.getApellido2());
                        rcd.setNombre1Fallecido(sircRCNNipEncontrado.getNombre1());
                        rcd.setNombre2Fallecido(sircRCNNipEncontrado.getNombre2());
                        Sexo sexo = postGrabacionRCDConsultasBean.obtenerSexoPorCodigo(
                                sircRCNNipEncontrado.getSexo());
                        if (sexo != null) {
                            rcd.setSexo(sexo);
                        }
                    } else { //Si no se encontro nada
                        //Agregar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA al numero de documento del inscrito
                        observacionesBean.agregarObservacionRCD(
                                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                                Integer.parseInt(observacionesBean.getCAMPO_RCD_NUMERO_DOCUMENTO_FALLECIDO()),
                                "El documento no fue encontrado en las bases de datos "
                                + "o no cumple las condiciones de estado ANI, SRCW o SIRC",
                                OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                        rcd.setApellido1Fallecido(null);
                        rcd.setApellido2Fallecido(null);
                        rcd.setNombre1Fallecido(null);
                        rcd.setNombre2Fallecido(null);
                        rcd.setSexo(null);
                    }
                }
            }
        }
    }
    // </editor-fold>    

    // <editor-fold desc="Validar Sexo Vacio Inscrito" defaultstate="collapsed">
    public void validarSexoVacioInscrito(Sexo sexo) {
        //Si se selecciono ningun sexo para el inscrito
        if (sexo != null) {
            //Si el sexo seleccionado es "Vacio"
            if (sexo.equals(postGrabacionRCDConsultasBean.obtenerSexoPorCodigo(SEXO_VACIO))) {
                observacionesBean.agregarObservacionRCD(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_DILIGENCIAR_CASILLA_SEXO_DEL_INSCRITO()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCD_SEXO()),
                        "Falta diligenciar casilla sexo del inscrito",
                        OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informmacion", "Falta diligenciar casilla sexo del inscrito");
            } else {
                observacionesBean.eliminarObservacionRCD(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_DILIGENCIAR_CASILLA_SEXO_DEL_INSCRITO()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCD_SEXO()),
                        MOSTRAR_MENSAJES_OBSERVACIONES
                );
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Validar Datos Basicos Inscrito" defaultstate="collapsed">
    /**
     * Valida si los datos basicos del inscrito fueron modificados con respecto
     * a los datos basicos que se encontraron en base de datos
     *
     * @param rcd El registro RCD que tiene los datos del inscrito a guardar
     * @param primerApellidoInscritoOriginal El primer apellido del inscrito
     * encontrado en base de datos
     * @param segundoApellidoInscritoOriginal El segundo apellido del inscrito
     * encontrado en base de datos
     * @param primerNombreInscritoOriginal El primer nombre del inscrito
     * encontrado en base de datos
     * @param segundoNombreInscritoOriginal El segundo nombre del inscrito
     * encontrado en base de datos
     * @param sexoInscritoOriginal El sexo del inscrito encontrado en base de
     * datos
     */
    public void validarDatosBasicosInscrito(
            Rcd rcd,
            String primerApellidoInscritoOriginal,
            String segundoApellidoInscritoOriginal,
            String primerNombreInscritoOriginal,
            String segundoNombreInscritoOriginal,
            Sexo sexoInscritoOriginal) {

        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO1_INSCRITO()),
                MOSTRAR_MENSAJES_OBSERVACIONES
        );

        if (rcd.getApellido1Fallecido() != null) {
            if (primerApellidoInscritoOriginal != null) {
                //Si se cambio el primer apellido del inscrito con respecto a lo
                //encontrad en base de datos...
                if (!rcd.getApellido1Fallecido().equals(primerApellidoInscritoOriginal)) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO1_INSCRITO()),
                            "Dato Original: \"" + primerApellidoInscritoOriginal + "\", Dato Modificado: \"" + rcd.getApellido1Fallecido() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            } else {
                if (!rcd.getApellido1Fallecido().isEmpty()) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO1_INSCRITO()),
                            "Dato Original: \" \", Dato Modificado: \"" + rcd.getApellido1Fallecido() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            }
        }

        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO2_FALLECIDO()),
                MOSTRAR_MENSAJES_OBSERVACIONES
        );

        if (rcd.getApellido2Fallecido() != null) {
            if (segundoApellidoInscritoOriginal != null) {
                //Si se cambio el segundo apellido del inscrito con respecto a lo
                //encontrad en base de datos...
                if (!rcd.getApellido2Fallecido().equals(segundoApellidoInscritoOriginal)) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO2_FALLECIDO()),
                            "Dato Original: \"" + segundoApellidoInscritoOriginal + "\", Dato Modificado: \"" + rcd.getApellido2Fallecido() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            } else {
                if (!rcd.getApellido2Fallecido().isEmpty()) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_APELLIDO2_FALLECIDO()),
                            "Dato Original: \" \", Dato Modificado: \"" + rcd.getApellido2Fallecido() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            }
        }

        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE1_FALLECIDO()),
                MOSTRAR_MENSAJES_OBSERVACIONES
        );

        if (rcd.getNombre1Fallecido() != null) {
            if (primerNombreInscritoOriginal != null) {
                //Si se cambio el primer nombre del inscrito con respecto a lo
                //encontrad en base de datos...
                if (!rcd.getNombre1Fallecido().equals(primerNombreInscritoOriginal)) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE1_FALLECIDO()),
                            "Dato Original: \"" + primerNombreInscritoOriginal + "\", Dato Modificado: \"" + rcd.getNombre1Fallecido() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            } else {
                if (!rcd.getNombre1Fallecido().isEmpty()) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE1_FALLECIDO()),
                            "Dato Original: \" \", Dato Modificado: \"" + rcd.getNombre1Fallecido() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            }
        }

        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE2_FALLECIDO()),
                MOSTRAR_MENSAJES_OBSERVACIONES
        );

        if (rcd.getNombre2Fallecido() != null) {
            if (segundoNombreInscritoOriginal != null) {
                //Si se cambio el segundo nombre del inscrito con respecto a lo
                //encontrad en base de datos...
                if (!rcd.getNombre2Fallecido().equals(segundoNombreInscritoOriginal)) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE2_FALLECIDO()),
                            "Dato Original: \"" + segundoNombreInscritoOriginal + "\", Dato Modificado: \"" + rcd.getNombre2Fallecido() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            } else {
                if (!rcd.getNombre2Fallecido().isEmpty()) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_NOMBRE2_FALLECIDO()),
                            "Dato Original: \" \", Dato Modificado: \"" + rcd.getNombre2Fallecido() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            }
        }

        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_SEXO()),
                MOSTRAR_MENSAJES_OBSERVACIONES
        );

        if (rcd.getSexo() != null) {
            if (sexoInscritoOriginal != null) {
                //Si se cambio el primer apellido del inscrito con respecto a lo
                //encontrad en base de datos...
                if (!rcd.getSexo().equals(sexoInscritoOriginal)) {
                    observacionesBean.agregarObservacionRCD(
                            Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCD_SEXO()),
                            "Dato Original: \"" + sexoInscritoOriginal.getDescripcion() + "\", Dato Modificado: \"" + rcd.getSexo().getDescripcion() + "\"",
                            OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
                }
            } else {
                observacionesBean.agregarObservacionRCD(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCD_SEXO()),
                        "Dato Original: \" \", Dato Modificado: \"" + rcd.getSexo().getDescripcion() + "\"",
                        OBSERVACION_ASIGNADA_POR_SISTEMA, MOSTRAR_MENSAJES_OBSERVACIONES);
            }
        }
    }
    // </editor-fold>
}
