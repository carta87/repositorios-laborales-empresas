/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.postgrabacionrcd;

import co.gov.rnec.srcw.datamodel.FechaInvalidaDataModel;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.TipoAntecedenteRCx;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.model.TipoDocRCx;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

/**
 * Bean encargado de realizar las busquedas en base de datos relacionadas con la
 * posgGrabacion de un registro RCD
 *
 * @author Henry
 */
@ManagedBean(name = "busquedaBean")
@ViewScoped
public class BusquedaBean extends ComunBean implements Serializable {

    // <editor-fold desc="Buscar Registros Coincidentes FechaIns y Serial RCD" defaultstate="collapsed">
    /**
     * Busca registros coincidentes por Fecha de Inscripcion y Serial
     *
     * @param serial
     * @param fechaInscripcion
     * @param claseDoc
     * @param numeroDoc
     * @return
     */
    public List<Rcd> buscarRegistrosCoincidentesRCDPorSerialFechaClaseDocNumDoc(
            String serial,
            FechaInvalidaDataModel fechaInscripcion,
            String claseDoc,
            String numeroDoc) {
        //Si la clase de documento es cedula...
        if (claseDoc.equals(TIPO_DOCUMENTO_CEDULA)) {
            //Agregar ceros a la izquierda
            numeroDoc = postGrabacionRCDConsultasBean.getSerialSIRC(numeroDoc);
        }
        //Buscar
        List<Rcd> registrosRCDCoincidentes = postGrabacionRCDConsultasBean.buscarRCDPorSerialFechaClaseDocNumDoc(
                serial, fechaInscripcion, claseDoc, numeroDoc);
        //Retornar los registros encontrados
        return registrosRCDCoincidentes;
    }
        // </editor-fold>

    // <editor-fold desc="Buscar Registros Coincidentes FechaIns y Serial VRCD" defaultstate="collapsed">
    /**
     * Busca registros coincidentes por Fecha de Inscripcion y Serial
     *
     * @param serial
     * @param fechaInscripcion
     * @param claseDoc
     * @param numeroDoc
     * @return
     */
    public List<SircRCD> buscarRegistrosCoincidentesVRCDPorSerialFechaClaseDocNumDoc(
            String serial,
            FechaInvalidaDataModel fechaInscripcion,
            String claseDoc,
            String numeroDoc) {
        //Si la clase de documento es cedula...
        if (claseDoc.equals(TIPO_DOCUMENTO_CEDULA)) {
            //Agregar ceros a la izquierda
            numeroDoc = postGrabacionRCDConsultasBean.getSerialSIRC(numeroDoc);
        }
        //Buscar
        List<SircRCD> registrosSircRCDCoincidentes = postGrabacionRCDConsultasBean.buscarVRCDPorSerialFechaClaseDocNumDoc(
                serial, fechaInscripcion, claseDoc, numeroDoc);
        //Retornar los registros encontrados
        return registrosSircRCDCoincidentes;
    }
    // </editor-fold>

    // <editor-fold desc="Buscar Registros Coincidentes NAFS y Oficina RCD" defaultstate="collapsed">
    /**
     * Busca registros coincidentes por NAFS y Oficina de Registro
     *
     * @param nafsPrimerApellido
     * @param nafsSegundoApellido
     * @param nafsPrimerNombre
     * @param nafsSegundoNombre
     * @param nafsSexo
     * @param fechaDefuncion
     * @param codigoOficina
     * @return
     */
    public List<Rcd> buscarRegistrosCoincidentesNAFSyOficinaRCD(
            String nafsPrimerApellido,
            String nafsSegundoApellido,
            String nafsPrimerNombre,
            String nafsSegundoNombre,
            Sexo nafsSexo,
            FechaInvalidaDataModel fechaDefuncion,
            String codigoOficina) {
        List<String> estadosProceso = new ArrayList<String>();
        estadosProceso.add(ESTADO_AUTORIZADO);
        estadosProceso.add(ESTADO_CONFIRMACION_GRABADO);
        //Buscar por NAFS en RCD
        List<Rcd> registrosRCDCoincidentes = postGrabacionRCDConsultasBean.buscarRegistrosRCD_NAFS_EstadosProceso(
                nafsPrimerApellido, nafsSegundoApellido, nafsPrimerNombre,
                nafsSegundoNombre, nafsSexo, fechaDefuncion,
                codigoOficina, estadosProceso);
        return registrosRCDCoincidentes;
    }
    // </editor-fold>

    // <editor-fold desc="Buscar Registros Coincidentes NAFS y Oficina VRCD" defaultstate="collapsed">
    /**
     * Busca registros coincidentes por NAFS y Oficina de Registro
     *
     * @param nafsPrimerApellido
     * @param nafsSegundoApellido
     * @param nafsPrimerNombre
     * @param nafsSegundoNombre
     * @param nafsSexo
     * @param fechaDefuncion
     * @param codigoOficina
     * @return
     */
    public List<SircRCD> buscarRegistrosCoincidentesNAFSyOficinaVRCD(
            String nafsPrimerApellido,
            String nafsSegundoApellido,
            String nafsPrimerNombre,
            String nafsSegundoNombre,
            Sexo nafsSexo,
            FechaInvalidaDataModel fechaDefuncion,
            String codigoOficina) {
        //Buscar por NAFS en VRCD (SircRCD)      
        List<SircRCD> registrosSircRCDCoincidentes = postGrabacionRCDConsultasBean.buscarRegistrosSircRCD_NAFSEstadoValido(
                nafsPrimerApellido, nafsSegundoApellido, nafsPrimerNombre,
                nafsSegundoNombre, nafsSexo, fechaDefuncion,
                codigoOficina);
        return registrosSircRCDCoincidentes;
    }
    // </editor-fold>

    // <editor-fold desc="Buscar en RCD Para Reemplazo por Serial y Fecha Inscripcion" defaultstate="collapsed">
    public List<Rcd> buscarEnRCDParaReemplazoPorSerialFechaIns(
            String serialBusq, FechaInvalidaDataModel fechaInscripcionBusq) {
        List<String> estadosProceso = new ArrayList<String>();
        estadosProceso.add(ESTADO_AUTORIZADO);
        estadosProceso.add(ESTADO_CONFIRMACION_GRABADO);
        estadosProceso.add(ESTADO_ESTADO_INTERFACE_IRG);
        estadosProceso.add(ESTADO_OTORGADO);
        estadosProceso.add(ESTADO_GRABADO);
        estadosProceso.add(ESTADO_INVALIDO);
        //Buscar por Serial y Fecha de Inscripcion
        System.out.println("BUSCAR POR SERIAL Y FECHA INSCRIPCION EN RCD");
        //Buscar en RCD
        List<Rcd> rcdEncontrados = postGrabacionRCDConsultasBean.buscarRegistrosRCDSerialFechaInscEstadosProceso(
                serialBusq, fechaInscripcionBusq, estadosProceso);
        //Lanzar mensaje en caso de que no encuentre ningun registro coincindente
        if (rcdEncontrados != null) {
            if (rcdEncontrados.isEmpty()) {
//                    lanzarMensaje(FacesMessage.SEVERITY_WARN, "Advertencia", "No se encontraron registros coincidentes en SRCW");
            } else {
//                    lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion", "Se encontraron registros coincidentes en SRCW");
            }
        }

        return rcdEncontrados;
    }
    // </editor-fold>

    // <editor-fold desc="Buscar en VRCD Para Reemplazo por Serial y Fecha Inscripcion" defaultstate="collapsed">
    public List<SircRCD> buscarEnVRCDParaReemplazoPorSerialFechaIns(
            String serialBusq, FechaInvalidaDataModel fechaInscripcionBusq) {
        //Buscar por Serial y Fecha de Inscripcion
        System.out.println("BUSCAR POR SERIAL Y FECHA DE INSCRIPCION EN VRCD");
        //Buscar en VRCD (SircRCD)      
        List<SircRCD> sircRcdEncontrados = postGrabacionRCDConsultasBean.buscarRegistrosSircRCDSerialFechaInscEstadoValido(
                serialBusq, fechaInscripcionBusq);
        //Lanzar mensaje en caso de que no encuentre ningun registro coincindente
        if (sircRcdEncontrados != null) {
            if (sircRcdEncontrados.isEmpty()) {
//                    lanzarMensaje(FacesMessage.SEVERITY_WARN, "Advertencia", "No se encontraron registros coincidentes en SIRC");
            } else {
//                    lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion", "Se encontraron registros coincidentes en SIRC");
            }
        }

        return sircRcdEncontrados;
    }
    // </editor-fold>

    // <editor-fold desc="Buscar en RCD Para Reemplazo por NAFS y Oficina" defaultstate="collapsed">
    public List<Rcd> buscarEnRCDParaReemplazoPorNAFSyOficina(
            String primerApellidoInscritoBusq,
            String segundoApellidoInscritoBusq,
            String primerNombreInscritoBusq,
            String segundoNombreInscritoBusq,
            Sexo sexoInscritoBusq,
            FechaInvalidaDataModel fechaDefuncionBusq,
            Oficina oficina) {
        List<String> estadosProceso = new ArrayList<String>();
        estadosProceso.add(ESTADO_AUTORIZADO);
        estadosProceso.add(ESTADO_CONFIRMACION_GRABADO);
        System.out.println("BUSCAR POR NAFS EN RCD");
        //Buscar en RCD
        List<Rcd> rcdEncontrados = postGrabacionRCDConsultasBean.buscarRegistrosRCD_NAFS_EstadosProceso(
                primerApellidoInscritoBusq, segundoApellidoInscritoBusq,
                primerNombreInscritoBusq, segundoNombreInscritoBusq,
                sexoInscritoBusq, fechaDefuncionBusq, oficina.getCodOficina(),
                estadosProceso);
        //Lanzar mensaje en caso de que no encuentre ningun registro coincindente
        if (rcdEncontrados != null) {
            if (rcdEncontrados.isEmpty()) {
//                lanzarMensaje(FacesMessage.SEVERITY_WARN, "Advertencia", "No se encontraron registros coincidentes en SRCW");
            } else {
//                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion", "Se encontraron registros coincidentes en SRCW");
            }
        }
        return rcdEncontrados;
    }
    // </editor-fold>

    // <editor-fold desc="Buscar en VRCD Para Reemplazo por NAFS y Oficina" defaultstate="collapsed">
    public List<SircRCD> buscarEnVRCDParaReemplazoPorNAFSyOficina(
            String primerApellidoInscritoBusq,
            String segundoApellidoInscritoBusq,
            String primerNombreInscritoBusq,
            String segundoNombreInscritoBusq,
            Sexo sexoInscritoBusq,
            FechaInvalidaDataModel fechaDefuncionBusq,
            Oficina oficina) {
        System.out.println("BUSCAR POR NAFS EN VRCD");
        //Buscar en RCD
        List<SircRCD> rcdEncontrados = postGrabacionRCDConsultasBean.buscarRegistrosSircRCD_NAFSEstadoValido(
                primerApellidoInscritoBusq, segundoApellidoInscritoBusq,
                primerNombreInscritoBusq, segundoNombreInscritoBusq,
                sexoInscritoBusq, fechaDefuncionBusq, oficina.getCodOficina());
        //Lanzar mensaje en caso de que no encuentre ningun registro coincindente
        if (rcdEncontrados != null) {
            if (rcdEncontrados.isEmpty()) {
//                lanzarMensaje(FacesMessage.SEVERITY_WARN, "Advertencia", "No se encontraron registros coincidentes en SIRC");
            } else {
//                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion", "Se encontraron registros coincidentes en SIRC");
            }
        }
        return rcdEncontrados;
    }
    // </editor-fold>

    // <editor-fold desc="Oficina Ya Seleccionada" defaultstate="collapsed">
    /**
     * Evalua la seleccion de la oficina de registro
     *
     * @return TRUE si la oficina ya fue seleccionada
     */
    public boolean oficinaYaSeleccionada() {
        Oficina oficina = especificarOficinaBean.getOficinaDeRegistro();
        return oficina != null;
    }
    // </editor-fold>

    // <editor-fold desc="Busquedas Generales" defaultstate="collapsed">
    public Rcd buscarRcdPorId(Integer idRcd) {
        return postGrabacionRCDConsultasBean.obtenerRcdPorId(idRcd);
    }

    public SircRCD buscarSircRcdPorSerial(String serial) {
        return postGrabacionRCDConsultasBean.obtenerSircRCDPorSerial(serial);
    }

    public ClaseDoc buscarClaseDocPorCodigo(String codigo) {
        return postGrabacionRCDConsultasBean.obtenerClaseDocPorCodigo(codigo);
    }

    public List<TipoDocRCx> buscarTiposDocumentoPorImplicado(String implicado) {
        return postGrabacionRCDConsultasBean.obtenerTiposDocumentoPorImplicado(implicado);
    }

    public List<TipoAntecedenteRCx> buscarTiposDocumentoAntecedente(String tipoRC, String tipoEventoRcx) {
        return postGrabacionRCDConsultasBean.obtenerTiposDocumenoAntecedente(tipoRC, tipoEventoRcx);
    }

    public List<TipoDeclaranteJuridicoRCx> buscarTodosLosTiposDeclaranteJuridico() {
        return postGrabacionRCDConsultasBean.obtenerTiposDeclaranteJuridico();
    }

    public List<Pais> buscarTodosLosPaises() {
        return postGrabacionRCDConsultasBean.obtenerTodosLosPaises();
    }

    public List<Depto> buscarTodosLosDepartamentosColombia() {
        return postGrabacionRCDConsultasBean.obtenerDepartamentosColombia();
    }

    public List<Depto> buscarTodosLosDepartamentosExterior() {
        return postGrabacionRCDConsultasBean.obtenerDepartamentosExterior();
    }

    public List<Mpio> buscarMunicipiosPorPaisYDepartamento(Pais pais, Depto depto) {
        return postGrabacionRCDConsultasBean.obtenerMunicipiosPorPaisYDepto(pais, depto);
    }

    public List<Sexo> buscarTodosLosTipoSexo() {
        return postGrabacionRCDConsultasBean.obtenerSexoList();
    }
    // </editor-fold>
    
    /**
     * <p>
     * Hu-78:
     * Metodo que busca registros en Sirc coincidentes por Nombres, Apellidos, Fecha de Defuncion y Sexo.</p>
     * <p>
     * Autor: Cristhian Pinillos Torres - 17/11/2023</p>
     *
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaDefuncion
     * @param codSexo
     * 
     * @return La lista SircRCD con los datos encontrados.
     */    
    public List<SircRCD> buscarPorNAFRCD(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaDefuncion, String codSexo) {
        return postGrabacionRCDConsultasBean.buscarPorNAFRCD(apellido1, apellido2,
            nombre1,nombre2,fechaDefuncion, codSexo);
    }
    
    /**
     * <p>
     * Hu-78:
     * Metodo que busca registros en SrcWeb coincidentes por Nombres y Apellidos</p>
     * <p>
     * Autor: Cristhian Pinillos Torres - 17/11/2023</p>
     * 
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaDefuncion 
     * @param sexo
     * 
     * @return La lista Rcd con los datos encontrados
     */  
    public List<Rcd> buscarPorNAFSrcweb(String apellido1, String apellido2, String nombre1, String nombre2, 
            Date fechaDefuncion, Sexo sexo)throws Exception{
        return postGrabacionRCDConsultasBean.buscarPorNAFSrcweb(apellido1, apellido2, nombre1, nombre2, 
                fechaDefuncion, sexo);
    }
}
