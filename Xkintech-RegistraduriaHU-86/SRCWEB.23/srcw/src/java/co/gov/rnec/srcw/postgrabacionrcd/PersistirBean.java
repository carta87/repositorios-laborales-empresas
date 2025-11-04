/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.postgrabacionrcd;

import co.gov.rnec.srcw.model.ActualizacionesSirc;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.ObservacionesRCD;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import java.io.Serializable;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

/**
 * Bean encargado de la persistencia en base de datos con todo lo relacionado a
 * la postGrabacion de un registro RCD
 *
 * @author Henry
 */
@ManagedBean(name = "persistirBean")
@ViewScoped
public class PersistirBean extends ComunBean implements Serializable {

    // <editor-fold desc="Guardar" defaultstate="collapsed">
    /**
     * Se encargar de almacenar en base de datos todo lo referente a la
     * postGrabacion RCD
     *
     * @param rcdNuevo El registro RCD a guardar (o editar) en base de datos
     * @param rcdAReemplazar El registro RCD seleccionado en la busqueda para
     * reemplazar
     * @param sircRcdAReemplazar El registro SircRCD seleccionado en la busqueda
     * para reemplazar
     * @param estaEnReemplazo bandera que indica si el registro esta en
     * reemplazo
     * @return bandera que indica si el registro se guardo de forma exitosa
     */
    public Rcd guardar(Rcd rcdNuevo, Rcd rcdAReemplazar, SircRCD sircRcdAReemplazar, boolean estaEnReemplazo) {
        if (rcdNuevo.getSerial() != null) {
            //Si esta en reemplazo
            if (estaEnReemplazo) {
                //Si esta editando
                if (edicionSerialesSessionBean.isEstaEnEdicion()) {
                    //Si se va a reemplazar otro registro
                    if (edicionSerialesSessionBean.isReemplazarOtroRegistro()) {
                        //Reactivar el registro reemplazado originalmente
                        edicionSerialesSessionBean.reactivarRcXReemplazadoErroneamente();
                        //Realizar el reemplazo
                        realizarReemplazo(rcdNuevo, rcdAReemplazar, sircRcdAReemplazar);
                    }
                } else {
                    //Realizar el reemplazo
                    realizarReemplazo(rcdNuevo, rcdAReemplazar, sircRcdAReemplazar);
                }
            }

            //Si esta editando
            if (edicionSerialesSessionBean.isEstaEnEdicion()) {
                //Si NO se va a reemplazar otro registro (solo editar)
                if (!edicionSerialesSessionBean.isReemplazarOtroRegistro()) {
                    try {
                        //Actualizar la nota "Reemplazado Por" en el registro reemplazado
                        actualizarNotaReemplazadoPor(rcdNuevo);
                    } catch (Exception ex) {
                        System.out.println("ERROR: No se pudo actualizar la nota del registro reemplazado");
                        Logger.getLogger(PersistirBean.class.getName()).log(Level.SEVERE, null, ex);
                    }
                }
            }

            try {
                guardarRCDConObservaciones(rcdNuevo, estaEnReemplazo);
            } catch (Exception ex) {
                lanzarMensaje(FacesMessage.SEVERITY_ERROR, "Error", "El registro RCD no pudo ser almacenado");
                Logger.getLogger(PersistirBean.class.getName()).log(Level.SEVERE, null, ex);
            }
            return rcdNuevo;
        } else {
            lanzarMensaje(FacesMessage.SEVERITY_ERROR, "Registro No Almacenado", "EL registro RCD no tiene asignado un serial");
        }
        return rcdNuevo;
    }
    // </editor-fold>

    // <editor-fold desc="Actualizar Nota Reemplazado Por" defaultstate="collapsed">
    /**
     * Actualiza la nota "Reemplazado Por" del regitro reemplazado, ya sea de
     * RCD o de SircRCD
     *
     * @param rcdNuevo El registro nuevo (el que reemplazo)
     * @throws Exception
     */
    private void actualizarNotaReemplazadoPor(Rcd rcdNuevo) throws Exception {
        Rcd rcdReemplazadoOriginalmente = edicionSerialesSessionBean.getRcdReemplazadoOriginalmente();
        if (rcdReemplazadoOriginalmente != null) {
            //Actualizar la nota "Reemplazado Por" del registro RCD reemplazado
            notasBean.actualizarNotaRCDReemplazadoPor(rcdReemplazadoOriginalmente, rcdNuevo);
            //Editar el registro reemplazado en base de datos
            postGrabacionRCDConsultasBean.editarRCD(rcdReemplazadoOriginalmente);
        } else {
            SircRCD sircRCDReemplazadoOriginalmente = edicionSerialesSessionBean.getSircRCDReemplazadoOriginalmente();
            if (sircRCDReemplazadoOriginalmente != null) {
                //Obtener el registro actualizacionesSirc asociado al sircRcd
                ActualizacionesSirc actualizacionesSirc = obtenerActualizacionesSirc(sircRCDReemplazadoOriginalmente);
                //Si existe, actualiza el registro actualizacionesSirc
                if (actualizacionesSirc != null) {
                    //Actualizar la nota "Reemplazado Por" del registro ActualizacionesSirc 
                    //asociado al registro SircRCD reemplazado
                    notasBean.actualizarNotaRCDReemplazadoPor(actualizacionesSirc, rcdNuevo);

                    //Actualizar ip y usuario logueado
                    if (getIpClient() != null) {
                        actualizacionesSirc.setIpUsuario(getIpClient());
                    }
                    if (getUserLogin() != null) {
                        actualizacionesSirc.setUsuario(getUserLogin());
                    }

                    postGrabacionRCDConsultasBean.editarActualizacionesSirc(actualizacionesSirc);
                }
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Realizar Reemplazo" defaultstate="collapsed">
    /**
     * Realiza el reemplazo ya sea de un RCD o de un SircRCD
     *
     * @param rcdNuevo El registro RCD nuevo (El que reemplaza)
     * @param rcdAReemplazar El registro RCD a reemplazar
     * @param sircRcdAReemplazar El registro SircRCD a reemplazar
     */
    public void realizarReemplazo(Rcd rcdNuevo, Rcd rcdAReemplazar, SircRCD sircRcdAReemplazar) {

        //Si el registro que se va a reemplazar es de SRCW
        if (rcdAReemplazar != null) {
            realizarReemplazoRCD(rcdNuevo, rcdAReemplazar);
        }

        //Si el registro que se va a reemplazar es de SIRC
        if (sircRcdAReemplazar != null) {
            realizarReemplazoSircRCD(rcdNuevo, sircRcdAReemplazar);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Realizar Reemplazo RCD" defaultstate="collapsed">
    /**
     * Realiza el reemplazo de un registro RCD
     *
     * @param rcdNuevo El registro RCD nuevo (el que reemplaza)
     * @param rcdAReemplazado El registro RCD a reemplazar
     */
    public void realizarReemplazoRCD(Rcd rcdNuevo, Rcd rcdAReemplazado) {
        try {
            notasBean.actualizarNotaRCDReemplazaA(rcdAReemplazado, rcdNuevo);
            editarRCDReemplazado(rcdNuevo, rcdAReemplazado);
        } catch (Exception ex) {
            lanzarMensaje(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo actualizar el registro SircRCD Reemplazado");
            Logger.getLogger(PersistirBean.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Realizar Reemplazo SircRCD" defaultstate="collapsed">
    /**
     * Realiza el reemplazo de un registro SircRCD
     *
     * @param rcdNuevo El registro RCD nuevo (el que reemplaza)
     * @param sircRcdAReemplazar El registro SircRCD a reemplazar
     */
    public void realizarReemplazoSircRCD(Rcd rcdNuevo, SircRCD sircRcdAReemplazar) {
        try {
            notasBean.actualizarNotaRCDReemplazaA(sircRcdAReemplazar, rcdNuevo);
            editarSircRCDReemplazado(rcdNuevo, sircRcdAReemplazar);
        } catch (Exception ex) {
            lanzarMensaje(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo actualizar el registro RCD Reemplazado");
            Logger.getLogger(PersistirBean.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    // </editor-fold>   

    // <editor-fold desc="Guardar RCD Con Observaciones" defaultstate="collapsed">
    /**
     * Guarda o edita el registro RCD junto con sus observaciones agregadas
     *
     * @param rcd El registro RCD a guardar o editar
     * @param estaEnReemplazo
     * @throws Exception Expepcion lanzada en caso de que falle la persistencia
     */
    public void guardarRCDConObservaciones(
            Rcd rcd,
            boolean estaEnReemplazo) throws Exception {
        System.out.println("-----------guardarRCDConObservaciones");
        System.out.println("-----------rcd tipoevento " + rcd.getTipoEventoRCx().getCodTipoEventoRCx());
        System.out.println("-----------rcd estadoproceso " + rcd.getEstadoProceso().getCodEstados());
        if (edicionSerialesSessionBean.isEstaEnEdicion()) {
            //Editar el registro en la tabla "rcd"
            postGrabacionRCDConsultasBean.editarRCD(rcd);
            lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Editado", "El registro RCD fue editado exitosamente");
        } else {
            //Guardar el registro en la tabla "rcd"
            postGrabacionRCDConsultasBean.guardarRCD(rcd);
            lanzarMensaje(FacesMessage.SEVERITY_INFO, "Registro Almacenado", "El registro RCD fue almacenado exitosamente");
        }
        editarObservaciones(rcd);
    }
    // </editor-fold>

    // <editor-fold desc="Editar Observaciones" defaultstate="collapsed">
    /**
     * Elimina todas las observaciones del registro RCD y guarda las nuevas
     *
     * @param rcdNuevo El registro RCD a Guardar
     * @throws Exception La excepcion lanzada en caso de que falle la
     * persistencia
     */
    public void editarObservaciones(Rcd rcdNuevo) throws Exception {
        eliminarObservacionesExistentes(rcdNuevo);
        guardarNuevasObservaciones(rcdNuevo);
    }
    // </editor-fold>

    // <editor-fold desc="Guardar Nuevas Observaciones" defaultstate="collapsed">
    /**
     * Guarda las nuevas observaciones al registro RCD
     *
     * @param rcd El registro RCD al cual asignarle las observaciones
     * @throws Exception La excepcion lanzada en caso de que falle la
     * persistencia
     */
    public void guardarNuevasObservaciones(Rcd rcd) throws Exception {
        if (rcd.getIdRCD() != null) {
            //Guardar las observaciones agregadas
            for (ObservacionesRCD observacionRCD : observacionesBean.getObservacionesRCDList()) {
                //Asignarle el serial a cada observacion
                observacionRCD.setSerial(rcd.getSerial());
                //Asignarle la fecha de inscripcion a cada observacion
                if (rcd.getFechaInscripcion() != null) {
                    observacionRCD.setFechaInscripcion(rcd.getFechaInscripcion());
                }
                //Asignarle el id del registro RCD guardado
                observacionRCD.setIdRCD(rcd.getIdRCD());
                //Guardar la observacion
                observacionRCD.setId(null);
                postGrabacionRCDConsultasBean.guardarObservacionRCD(observacionRCD);
            }
        } else {
            lanzarMensaje(FacesMessage.SEVERITY_ERROR,
                    "Observaciones no Almacenadas",
                    "EL registro RCD no tiene asignado un ID");
        }
    }
    // </editor-fold>

    // <editor-fold desc="Eliminar Observaciones Existentes" defaultstate="collapsed">
    /**
     * Elimina las observaciones del registro RCD
     *
     * @param rcd El registro RCD al cual eliminarle las observaciones
     * @throws Exception La excepcion lanzada en caso de que falle la
     * persistencia
     */
    public void eliminarObservacionesExistentes(Rcd rcd) throws Exception {
        if (rcd.getIdRCD() != null) {
            //Obtener observaciones existentes
            List<ObservacionesRCD> observacionesExistentes = observacionesBean.obtenerObservacionesRCDporIdRCD(rcd.getIdRCD());
            //Eliminar las observaciones existentes
            for (ObservacionesRCD observacionRCD : observacionesExistentes) {
                postGrabacionRCDConsultasBean.eliminarObservacionRCD(observacionRCD);
            }
        } else {
            lanzarMensaje(FacesMessage.SEVERITY_ERROR, "Observaciones Existentes No Eliminadas", "No fue posible eliminar las observaciones existentes");
        }
    }
    // </editor-fold>

    // <editor-fold desc="Guardar Actualizaciones SIRC" defaultstate="collapsed">
    /**
     * Guarda o Edita el registro ActualizacionesSIRC
     *
     * @param rcdNuevo
     * @param sircRcdSeleccionadoBusqueda
     * @throws java.lang.Exception
     */
    public void editarSircRCDReemplazado(Rcd rcdNuevo, SircRCD sircRcdSeleccionadoBusqueda) throws Exception {
        System.out.println("-----------editarSircRCDReemplazado");
        //Si el serial a reemplazar fue encontrado en las vistas del sistema SIRC (VRCD)
        if (sircRcdSeleccionadoBusqueda != null) {
            //Obtener el registro actualizacionesSirc asociado al sircRcd
            ActualizacionesSirc actualizacionesSirc = obtenerActualizacionesSirc(sircRcdSeleccionadoBusqueda);
            //Si existe, actualiza el registro actualizacionesSirc
            if (actualizacionesSirc != null) {
                actualizacionesSirc.setCodOficina(rcdNuevo.getCodOficinaRCD().getCodOficina());
                actualizacionesSirc.setFechaYHoraGrabacion(Calendar.getInstance().getTime());
                Estados estadoInvalido = postGrabacionRCDConsultasBean.obtenerEstadoPorCodigo(ESTADO_INVALIDO);
                actualizacionesSirc.setEstadoProceso(estadoInvalido);
                TipoEventoRCx tipoEventoPR = postGrabacionRCDConsultasBean.obtenerTipoEventoRCxPorCodigo(TIPO_EVENTO_POSTGRABACION_REEMPLAZO);
                actualizacionesSirc.setTipoEventoRCx(tipoEventoPR);

                //Actualizar la nota "Reemplazado Por" del registro ActualizacionesSirc 
                //asociado al registro SircRCD reemplazado
                notasBean.actualizarNotaRCDReemplazadoPor(actualizacionesSirc, rcdNuevo);

                //Actualizar ip y usuario logueado
                if (getIpClient() != null) {
                    actualizacionesSirc.setIpUsuario(getIpClient());
                }
                if (getUserLogin() != null) {
                    actualizacionesSirc.setUsuario(getUserLogin());
                }

                System.out.println("editar actualizacionesSirc " + actualizacionesSirc.getIdactualizacionesSirc());
                postGrabacionRCDConsultasBean.editarActualizacionesSirc(actualizacionesSirc);
            } else {
                //Si no existe, crea un nuevo registro actualizacionesSirc
                ActualizacionesSirc actualizacionesSircNuevo = new ActualizacionesSirc();
                actualizacionesSircNuevo.setCodOficina(rcdNuevo.getCodOficinaRCD().getCodOficina());
                actualizacionesSircNuevo.setTipoRC("RCD");
                actualizacionesSircNuevo.setSerial(sircRcdSeleccionadoBusqueda.getSerial());
                actualizacionesSircNuevo.setFechaInscripcion(sircRcdSeleccionadoBusqueda.getFechaInscripcion());
                actualizacionesSircNuevo.setFechaYHoraGrabacion(Calendar.getInstance().getTime());
                Estados estadoInvalido = postGrabacionRCDConsultasBean.obtenerEstadoPorCodigo(ESTADO_INVALIDO);
                actualizacionesSircNuevo.setEstadoProceso(estadoInvalido);
                TipoEventoRCx tipoEventoPR = postGrabacionRCDConsultasBean.obtenerTipoEventoRCxPorCodigo(TIPO_EVENTO_POSTGRABACION_REEMPLAZO);
                actualizacionesSircNuevo.setTipoEventoRCx(tipoEventoPR);

                //Actualizar la nota "Reemplazado Por" del registro ActualizacionesSirc 
                //asociado al registro SircRCD reemplazado
                notasBean.actualizarNotaRCDReemplazadoPor(actualizacionesSircNuevo, rcdNuevo);

                //Actualizar ip y usuario logueado
                if (getIpClient() != null) {
                    actualizacionesSircNuevo.setIpUsuario(getIpClient());
                }
                if (getUserLogin() != null) {
                    actualizacionesSircNuevo.setUsuario(getUserLogin());
                }

                postGrabacionRCDConsultasBean.guardarActualizacionesSirc(actualizacionesSircNuevo);
                System.out.println("crear actualizacionesSirc " + actualizacionesSircNuevo.getIdactualizacionesSirc());
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Actualizaciones SIRC" defaultstate="collapsed">
    /**
     * Busca el registro ActualizacionesSirc asociado a un sircRCD
     *
     * @param sircRCD el registro SircRCD asociado
     * @return el registro ActualizacionesSirc encontrado
     */
    private ActualizacionesSirc obtenerActualizacionesSirc(SircRCD sircRCD) {
        if (sircRCD != null) {
            String serialRegAReemplazar = sircRCD.getSerial();
            Date fechaInscRegAReemplazar = sircRCD.getFechaInscripcion();
            if (serialRegAReemplazar != null && fechaInscRegAReemplazar != null) {
                ActualizacionesSirc actualizacionesSirc
                        = postGrabacionRCDConsultasBean.obtenerActualizacionesSircPorSerialYFechaInsc(
                                serialRegAReemplazar, fechaInscRegAReemplazar);
                return actualizacionesSirc;
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Editar RCD Reemplazado" defaultstate="collapsed">
    /**
     * Edita el registro RCD Reemplazado
     *
     * @param rcdNuevo
     * @param rcdReemplazado
     * @throws java.lang.Exception
     */
    public void editarRCDReemplazado(Rcd rcdNuevo, Rcd rcdReemplazado) throws Exception {
        System.out.println("-----------editarRCDReemplazado");
        Date fechaActual = Calendar.getInstance().getTime();
        //Establecer el estado como INVALIDO
        rcdReemplazado.setEstadoProceso(postGrabacionRCDConsultasBean.obtenerEstadoPorCodigo(ESTADO_INVALIDO));
        //Actualizar nota "Reemplazado Por"
        notasBean.actualizarNotaRCDReemplazadoPor(rcdReemplazado, rcdNuevo);
        //Establecer la fecha y hora de grabacion
        rcdReemplazado.setFechaYHoraGrabacion(fechaActual);
        //Editar el registro reemplazado en base de datos
        postGrabacionRCDConsultasBean.editarRCD(rcdReemplazado);
    }
    // </editor-fold>  

}
