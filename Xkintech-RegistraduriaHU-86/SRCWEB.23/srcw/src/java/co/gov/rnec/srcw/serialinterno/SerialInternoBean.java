/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.serialinterno;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.SerialInterno;
import java.io.Serializable;
import java.math.BigInteger;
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
 * @author SIE-DEV
 */
@ManagedBean(name = "serialInternoBean")
@ViewScoped
public class SerialInternoBean implements Serializable {

    /**
     * DAO que realiza consultas sobre la tabla serialInterno
     */
    private JpaGenericController<SerialInterno> daoSerialInterno;

    private final String ESTADO_RANGO_EN_USO = PropertyGetter.getConfigProperty("ESTADO_RANGO_EN_USO");
    private final String ESTADO_RANGO_DISPONIBLE = PropertyGetter.getConfigProperty("ESTADO_RANGO_DISPONIBLE");
    private final String ESTADO_RANGO_CERRADO = PropertyGetter.getConfigProperty("ESTADO_RANGO_CERRADO");

    /**
     * Inicializa las variables del Bean actual
     */
    @PostConstruct
    public void init() {
        daoSerialInterno = new JpaGenericController<SerialInterno>(SerialInterno.class);
    }

    public BigInteger asignarYObtenerSerialInterno(String tipoRegistro) {
        SerialInterno rangoEnUso = obtenerRangoPorEstadoYTipoRegistro(ESTADO_RANGO_EN_USO, tipoRegistro);
        //Si encontro un rango en uso...
        if (rangoEnUso != null) {
            //Si el rango en uso ya llego al final...
            if (rangoEnUso.getUltimoSerialUtilizado().longValue() == rangoEnUso.getValorFinal().longValue()) {
                //Cerrar el rango en uso
                rangoEnUso.setEstadoRango(ESTADO_RANGO_CERRADO);
                editarSerialIntero(rangoEnUso);
                //Buscar un rango disponible
                SerialInterno rangoDisponibleRCD = obtenerRangoPorEstadoYTipoRegistro(ESTADO_RANGO_DISPONIBLE, tipoRegistro);
                //Si encontro un rango disponible...
                if (rangoDisponibleRCD != null) {
                    //Cambiar el estado del rango a "EN USO"
                    rangoDisponibleRCD.setEstadoRango(ESTADO_RANGO_EN_USO);
                    SerialInterno rangoAUtilizar = obtenerUltimoSerialUtilizadoDeRangoEnUso(rangoDisponibleRCD);
                    if (rangoAUtilizar != null) {
                        return rangoAUtilizar.getUltimoSerialUtilizado();
                    }
                }
            } else {
                SerialInterno rangoAUtilizar = obtenerUltimoSerialUtilizadoDeRangoEnUso(rangoEnUso);
                if (rangoAUtilizar != null) {
                    return rangoAUtilizar.getUltimoSerialUtilizado();
                }
            }
        } else {
            //Buscar in rango disponible
            SerialInterno rangoDisponibleRCD = obtenerRangoPorEstadoYTipoRegistro(ESTADO_RANGO_DISPONIBLE, tipoRegistro);
            //Si encontro un rango disponible...
            if (rangoDisponibleRCD != null) {
                //Cambiar el estado del rango a "EN USO"
                rangoDisponibleRCD.setEstadoRango(ESTADO_RANGO_EN_USO);
                SerialInterno rangoAUtilizar = obtenerUltimoSerialUtilizadoDeRangoEnUso(rangoDisponibleRCD);
                if (rangoAUtilizar != null) {
                    return rangoAUtilizar.getUltimoSerialUtilizado();
                }
            }
        }
        lanzarMensaje(FacesMessage.SEVERITY_WARN, "Advertencia",
                "No existe un rango del serial asignado para el tipo de registro "
                + "RCD en estado disponible o en uso, por lo cual no es posible "
                + "efectuar asignacion del serial interno. "
                + "Solicite al administrador del sistema asignacion de un rango.");
        return null;
    }

    private SerialInterno obtenerUltimoSerialUtilizadoDeRangoEnUso(SerialInterno rangoEnUso) {
        //Si el ultimo serial utilizado es diferente de cero
        if (rangoEnUso.getUltimoSerialUtilizado().longValue() != 0) {
            //Si el ultimo serial utilizado es menor que el valor final
            if (rangoEnUso.getUltimoSerialUtilizado().longValue() < rangoEnUso.getValorFinal().longValue()) {
                //Incrementar el uno el ultimo serial utilizado
                BigInteger ultimoSerialUtilizado = rangoEnUso.getUltimoSerialUtilizado();
                BigInteger ultimoSerialUtilizadoMasUno = ultimoSerialUtilizado.add(BigInteger.valueOf(1));
                rangoEnUso.setUltimoSerialUtilizado(ultimoSerialUtilizadoMasUno);
                //actualizar en base de datos el ultimo serial utilizado
                editarSerialIntero(rangoEnUso);
                //retornar el ultimo serial utilizado actualizado
                return rangoEnUso;
            }
        } else { //Si el ultimo serial utilizado es cero...
            rangoEnUso.setUltimoSerialUtilizado(rangoEnUso.getValorInicial());
            //actualizar en base de datos el ultimo serial utilizado
            editarSerialIntero(rangoEnUso);
            //retornar el ultimo serial utilizado actualizado
            return rangoEnUso;
        }
        return null;
    }

    /**
     * Obtiene los rangos de la tabla "serialInterno" segun su estado
     *
     * @param estadoRango El estado actual del rango
     * @return Los rangos coincidentes
     */
    private SerialInterno obtenerRangoPorEstadoYTipoRegistro(String estadoRango, String tipoRegistro) {
        System.out.println("estadoRango a comparar " + estadoRango);
        String[] parametros = {"estadoRango", "tipoRegistro"};
        Object[] valores = {estadoRango, tipoRegistro};
        List<SerialInterno> serialInternoList = daoSerialInterno.findQuery("SerialInterno.findByEstadoRangoYTipoRegistro", parametros, valores);
        if (serialInternoList != null && !serialInternoList.isEmpty()) {
            return serialInternoList.get(0);
        }
        return null;
    }

    /**
     * Guarda los cambios de un registro de la tabla "serialInterno"
     *
     * @param serialInterno El registro a editar
     */
    private void editarSerialIntero(SerialInterno serialInterno) {
        try {
            daoSerialInterno.edit(serialInterno);
        } catch (Exception ex) {
            lanzarMensaje(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo editar el serial interno");
            Logger.getLogger(SerialInternoBean.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Se encarga de lanzar un mensaje en la pantalla
     *
     * @param tipo El tipo de mensaje a lanzar
     * @param titulo El titulo del mensaje
     * @param mensaje El contenido del mensaje
     */
    private void lanzarMensaje(FacesMessage.Severity tipo, String titulo, String mensaje) {
        FacesMessage msg = new FacesMessage(tipo, titulo, mensaje);
        FacesContext.getCurrentInstance().addMessage(null, msg);
    }

}
