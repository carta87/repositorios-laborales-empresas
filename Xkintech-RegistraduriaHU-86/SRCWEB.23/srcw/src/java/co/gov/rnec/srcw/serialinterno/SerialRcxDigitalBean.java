/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.serialinterno;

import co.gov.rnec.srcw.business.consultacertificados.ConsultaClienteSrcwService;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Serialrcxdigital;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.LOG;
import co.gov.rnec.srcw.utilities.TipoRegistros;
import java.io.Serializable;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

/**
 *
 * @author Camilo
 */
@ManagedBean(name = "serialRcxDigitalBean")
@ViewScoped
public class SerialRcxDigitalBean implements Serializable {

    /**
     * DAO que realiza consultas sobre la tabla serialInterno
     */
    private JpaGenericController<Serialrcxdigital> daoSerialInterno;

    private final String ESTADO_RANGO_EN_USO = PropertyGetter.getConfigProperty("ESTADO_RANGO_EN_USO");
    private final String ESTADO_RANGO_DISPONIBLE = PropertyGetter.getConfigProperty("ESTADO_RANGO_DISPONIBLE");
    private final String ESTADO_RANGO_CERRADO = PropertyGetter.getConfigProperty("ESTADO_RANGO_CERRADO");

    private Boolean presentarMensajes = true;
    private String oficinaSerial = "";
    
    /**
     * Listado de seriales que se encuentran presentes en SIRC
     */
    private HashMap<String, List<BigInteger>> serialesSirc;

    /**
     * Retorna los seriales consultados en sirc
     * @return  objeto con seriales SIRC
     */
    public HashMap<String, List<BigInteger>> getSerialesSirc() {
        return serialesSirc;
    }
    
    //HU-75
    private BigInteger nuevoSerial;
    private Serialrcxdigital rangoSerial;
    
    /**
     * Inicializa las variables del Bean actual
     */
    @PostConstruct
    public void init() {
        daoSerialInterno = new JpaGenericController<>(Serialrcxdigital.class);
    }
    
    /**
     * obtener en modo de consulta el serial a asignar durante la expedición de
     * un registro civil digital
     *
     * @param tipoRegistro Tipo de registro a consultar
     * @param codOficina Oficina para la que se hace la consulta
     * @return Serial interno
     *
     * Leonardo Herrera Rojas - 09-09-2019
     * 
     * <p>Modificación: Cambio de nombre de consultarSerialInterno -> consultarSerialSrcw.
     * Se cambia el tipo de retorno de BigInteger -> Serialrcxdigital. Cesar Cañas (2019-10-09)</p>
     */
    public Serialrcxdigital consultarSerialSrcw(String tipoRegistro, String codOficina) {
        this.oficinaSerial = codOficina;
        Serialrcxdigital rangoEnUso = obtenerRangoPorEstadoYTipoRegistro(ESTADO_RANGO_EN_USO, tipoRegistro);
        //Si encontro un rango en uso...
        if (rangoEnUso != null) {
            //Si el rango en uso ya llego al final...
            if (rangoEnUso.getUltimoSerialUtilizado() == rangoEnUso.getValorFinal()) {
                //Buscar un rango disponible
                Serialrcxdigital rangoDisponibleRCX = obtenerRangoPorEstadoYTipoRegistro(ESTADO_RANGO_DISPONIBLE, tipoRegistro);
                //Si encontro un rango disponible...
                if (rangoDisponibleRCX != null) {
                    //Cambiar el estado del rango a "EN USO"
                     rangoDisponibleRCX.setUltimoSerialUtilizado(consultarUltimoSerialUtilizado(rangoDisponibleRCX));
                     return rangoDisponibleRCX;
                }
            } else {
                rangoEnUso.setUltimoSerialUtilizado(consultarUltimoSerialUtilizado(rangoEnUso));
                return rangoEnUso;
            }
        } else {
            //Buscar in rango disponible
            Serialrcxdigital rangoDisponibleRCX = obtenerRangoPorEstadoYTipoRegistro(ESTADO_RANGO_DISPONIBLE, tipoRegistro);
            //Si encontro un rango disponible...
            if (rangoDisponibleRCX != null) {
                //Cambiar el estado del rango a "EN USO"
                rangoDisponibleRCX.setEstadoRango(ESTADO_RANGO_EN_USO);
                rangoDisponibleRCX.setUltimoSerialUtilizado(consultarUltimoSerialUtilizado(rangoDisponibleRCX));
                return rangoDisponibleRCX;
            }
        }
        return rangoEnUso;
    }

    /**
     * Consulta el serial a usar en la firma digital de registro civil
     * <p>Modificado por: Cesar Cañas - 2019-08-16</p>
     * <ul><li>Se agrega validación en SIRC</li></ul>
     * 
     * <p>Modificación(Cesar Cañas: 2019-10-08):</p>
     * <ul>
     * <li>Se cambia el nombre de obtenerSerialInterno -> consultarSerialInterno y
     *  se cambia el uso del método asignarYObtenerSerialInterno -> {@link #consultarSerialSrcw(String, String)}</li>
     * </ul>
     * 
     * @param tipoRegistro valor del tipo de registro
     * @param codOficina Código de oficina
     * @return Nuevo serial para asignar al registro
     * 
     * 
     */
    public BigInteger consultarSerialInterno(String tipoRegistro, String codOficina) {
        this.oficinaSerial = codOficina;
        nuevoSerial = null;

        //Nuevo serial generado
        Serialrcxdigital rangoSerial = this.getSerialSrcw(tipoRegistro, codOficina);

        if(rangoSerial != null){

            //Configuración inicial de consulta de serial en SIRC.
            ConsultaClienteSrcwService consultorSirc = new ConsultaClienteSrcwService();
            Boolean existeSerialEnSirc = true;
            nuevoSerial = rangoSerial.getUltimoSerialUtilizado();
            BigInteger ultimoSerial = nuevoSerial;

            while(existeSerialEnSirc){

                //Valida que la búsqueda de serial realizada se encuentre en el rango actualmente recuperado
                if(ultimoSerial.compareTo(rangoSerial.getValorFinal()) > 0){
                    Boolean rangoModificado = this.modificarValorFinalDeRango(rangoSerial);
                    //Recupera el nuevo rango a usar
                    if(rangoModificado){
                        rangoSerial = asignarYObtenerSerialInterno(tipoRegistro);
                        if(rangoSerial != null){
                            ultimoSerial = rangoSerial.getUltimoSerialUtilizado();
                        }else{
                            return null;
                        }
                    }
                }

                //Consulta de serial en SIRC
                consultorSirc.setSerial(ultimoSerial.toString());
                existeSerialEnSirc = consultorSirc.consultarEnSirc(tipoRegistro);

                //Agrega el serial encontrado en SIRC a una lista de seriales SIRC
                if(existeSerialEnSirc){
                    this.agregarSerialAListaSirc(tipoRegistro, ultimoSerial);
                    ultimoSerial = ultimoSerial.add(BigInteger.valueOf(1));
                }
            }

            //Asigna el nuevo valor de serial a retornar
            if(ultimoSerial.compareTo(nuevoSerial) != 0 || ultimoSerial.compareTo(rangoSerial.getValorInicial()) == 0){
                nuevoSerial = ultimoSerial;

                //Actualiza el registro del rango serial con el nuevo consecutivo
                rangoSerial.setUltimoSerialUtilizado(nuevoSerial.subtract(BigInteger.ONE));
                editarSerialIntero(rangoSerial);
            }
        }
        return nuevoSerial;
    }

    /**
     * Método para persistir los cambios en el serial usado en la la firma digital de registros
     * <p>Modificación (Cesar Cañas, 2019-11-08):</p>
     * <ul>
     * <li>Se cambia la implementación interna de obtención de seriales mediante el uso de la clase Optional</li>
     * </ul>
     * @param tipoRegistro
     * Tipo de registro modificado
     * @param codOficina
     * Código de la oficina
     * @param presentarMensajes
     * Parámetro para la presentación de mensajes
     * @return 
     * El serial que se asigna en el registro
     */
    public BigInteger obtenerSerialInterno(String tipoRegistro, String codOficina, Boolean presentarMensajes) {
        this.presentarMensajes = presentarMensajes;
        this.oficinaSerial = codOficina;
        return Optional
                .ofNullable(asignarYObtenerSerialInterno(tipoRegistro))
                .map(new Function<Serialrcxdigital, BigInteger>() {
                    @Override
                    public BigInteger apply(Serialrcxdigital serial) {
                        return serial.getUltimoSerialUtilizado();
                    }
                })
                .orElse(null);
    }

    public Serialrcxdigital asignarYObtenerSerialInterno(String tipoRegistro) {
        Serialrcxdigital rangoEnUso = obtenerRangoPorEstadoYTipoRegistro(ESTADO_RANGO_EN_USO, tipoRegistro);
        //Si encontro un rango en uso...
        if (rangoEnUso != null) {
            //Si el rango en uso ya llego al final...
            //Control de cambio en validación booleana. Se debe hacer mediante el método comparesTo()
            //if (rangoEnUso.getUltimoSerialUtilizado() == rangoEnUso.getValorFinal())   {
            if (rangoEnUso.getUltimoSerialUtilizado().compareTo(rangoEnUso.getValorFinal()) == 0) {
                //Cerrar el rango en uso
                rangoEnUso.setEstadoRango(ESTADO_RANGO_CERRADO);
                editarSerialIntero(rangoEnUso);
                //Buscar un rango disponible
                Serialrcxdigital rangoDisponibleRCX = obtenerRangoPorEstadoYTipoRegistro(ESTADO_RANGO_DISPONIBLE, tipoRegistro);
                //Si encontro un rango disponible...
                if (rangoDisponibleRCX != null) {
                    //Cambiar el estado del rango a "EN USO"
                    rangoDisponibleRCX.setEstadoRango(ESTADO_RANGO_EN_USO);
                    Serialrcxdigital rangoAUtilizar = obtenerUltimoSerialUtilizadoDeRangoEnUso(rangoDisponibleRCX);
                    if (rangoAUtilizar != null) {
                        return rangoAUtilizar;
                    }
                }
            } else {
                Serialrcxdigital rangoAUtilizar = obtenerUltimoSerialUtilizadoDeRangoEnUso(rangoEnUso);
                if (rangoAUtilizar != null) {
                    return rangoAUtilizar;
                }
            }
        } else {
            //Buscar in rango disponible
            Serialrcxdigital rangoDisponibleRCX = obtenerRangoPorEstadoYTipoRegistro(ESTADO_RANGO_DISPONIBLE, tipoRegistro);
            //Si encontro un rango disponible...
            if (rangoDisponibleRCX != null) {
                //Cambiar el estado del rango a "EN USO"
                rangoDisponibleRCX.setEstadoRango(ESTADO_RANGO_EN_USO);
                Serialrcxdigital rangoAUtilizar = obtenerUltimoSerialUtilizadoDeRangoEnUso(rangoDisponibleRCX);
                if (rangoAUtilizar != null) {
                    return rangoAUtilizar;
                }
            }
        }
        /* Se comenta porque este mensaje se lanza mediante la función throwError()
         * de la clase CtrlFirmaDigitalRcx:2959 - Cesar Cañas, 2019-11-01
        if (presentarMensajes) {
            lanzarMensaje(FacesMessage.SEVERITY_WARN, "Advertencia",
                    "No existe un rango del serial asignado para el tipo de registro "
                    + "RCX en estado disponible o en uso, por lo cual no es posible "
                    + "efectuar asignacion del serial interno. "
                    + "Solicite al administrador del sistema asignacion de un rango.");
        }*/
        return null;
    }

    /**
     * Consultar el último serial ultilizado de un rango de seriales
     * asignados a una oficina para firma digital
     * 
     * @param rangoEnUso Rango para verificar 
     * @return siguiente serial
     * 
     * Leonardo Herrera Rojas - 09-09-2019
     */
    private BigInteger consultarUltimoSerialUtilizado(Serialrcxdigital rangoEnUso) {
        //Si el ultimo serial utilizado es diferente de cero
        if (rangoEnUso.getUltimoSerialUtilizado().intValue() != 0) {
            //Si el ultimo serial utilizado es menor que el valor final
            if (rangoEnUso.getUltimoSerialUtilizado().compareTo(rangoEnUso.getValorFinal()) < 0) {
                //Incrementar el uno el ultimo serial utilizado
                BigInteger ultimoSerialUtilizado = rangoEnUso.getUltimoSerialUtilizado();
                BigInteger ultimoSerialUtilizadoMasUno = ultimoSerialUtilizado.add(BigInteger.valueOf(1));
                return ultimoSerialUtilizadoMasUno;
            }else{
                BigInteger ultimoSerialUtilizadoMasUno = rangoEnUso.getValorFinal();
                return ultimoSerialUtilizadoMasUno;
            }
        } else { //Si el ultimo serial utilizado es cero...
            BigInteger ultimoSerialUtilizadoMasUno = rangoEnUso.getValorInicial();
            //retornar el ultimo serial utilizado actualizado
            return ultimoSerialUtilizadoMasUno;
        }
    }
    
    private Serialrcxdigital obtenerUltimoSerialUtilizadoDeRangoEnUso(Serialrcxdigital rangoEnUso) {
        //Si el ultimo serial utilizado es diferente de cero
        if (rangoEnUso.getUltimoSerialUtilizado().intValue() != 0) {
            //Si el ultimo serial utilizado es menor que el valor final
            if (rangoEnUso.getUltimoSerialUtilizado().compareTo(rangoEnUso.getValorFinal()) < 0) {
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
    private Serialrcxdigital obtenerRangoPorEstadoYTipoRegistro(String estadoRango, String tipoRegistro) {
        //System.out.println("estadoRango a comparar " + estadoRango);
        String[] parametros = {"estadoRango", "tipoRegistro", "codOficina"};
        Object[] valores = {estadoRango, tipoRegistro, oficinaSerial};
        List<Serialrcxdigital> serialInternoList = daoSerialInterno.findQuery("Serialrcxdigital.findByEstadoRangoYTipoRegistroOficina", parametros, valores);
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
    private Boolean editarSerialIntero(Serialrcxdigital serialInterno) {
        Boolean actualizacion = false;
        try {
            daoSerialInterno.edit(serialInterno);
            actualizacion = true;
        } catch (Exception ex) {
            lanzarMensaje(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo editar el serial interno");
            Logger.getLogger(SerialInternoBean.class.getName()).log(Level.SEVERE, null, ex);
        }

        return actualizacion;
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


    /**
     * Método que modifica un rango de serial virtual configurando su último valor utilizado al valor final del rango
     * @param rangoSerial rango de serial virtual a modificar
     * @return verdadero si logra actualizar la información
     */
    private Boolean modificarValorFinalDeRango(Serialrcxdigital rangoSerial) {
        //Cerrar el rango en uso
        Boolean rangoModificado = false;
        rangoSerial.setUltimoSerialUtilizado(rangoSerial.getValorFinal());
        rangoModificado = editarSerialIntero(rangoSerial);
        return rangoModificado;
    }

    /**
     * Método para inicializar la variable que almacena los seriales presentes en SIRC
     * @return verdadero si limpia la variable serialesSirc
     */
    public Boolean limpiarSerialesSirc() {
        this.serialesSirc = new HashMap<>();

        this.getSerialesSirc().put(TipoRegistros.NACIMIENTO.getTipo(), new ArrayList<BigInteger>());
        this.getSerialesSirc().put(TipoRegistros.MATRIMONIO.getTipo(), new ArrayList<BigInteger>());
        this.getSerialesSirc().put(TipoRegistros.DEFUNCION.getTipo(), new ArrayList<BigInteger>());

        return true;
    }

    /**
     * Método para agregar un nuevo serial a la lista de serialesSirc
     * @param tipoRegistro Tipo de registro en TipoRegistros
     * @param ultimoSerial serial SIRC a almacenar
     */
    private void agregarSerialAListaSirc(String tipoRegistro, BigInteger ultimoSerial) {
        List<BigInteger> listadoSeriales = this.getSerialesSirc().get(tipoRegistro);
        listadoSeriales.add(ultimoSerial);
    }

    /**
     * A partir de listas de seriales para cada uno de los registros retorna un
     * objeto Map de tipos de registros donde cada valor del elemento Map es un Map BigInteger
     * donde la llave es el valor inicial y el valor es el valor final del rango de serial
     * @param seriales
     * listas de seriales para cada tipo de registro
     * @return 
     * 
     */
    public Map<String, Map<BigInteger, BigInteger>> getListaRangosSerialesSirc(Map<String,List<BigInteger>> seriales) {

        final Map<String, Map<BigInteger, BigInteger>> result = new HashMap<>();
        
        if(seriales != null){
            final Map<String, List<BigInteger>> listadoSeriales = seriales;
            seriales.keySet().forEach(new Consumer<String>(){
                @Override
                public void accept(String tipoRegistro){
                    List<BigInteger> seriales = listadoSeriales.get(tipoRegistro);
                    final Map<BigInteger, BigInteger> rangos = new HashMap<>();
                    if(seriales != null && !seriales.isEmpty()){

                        //Se ordenan los seriales de cada tipo de registro
                        seriales.sort(new Comparator<BigInteger>() {
                            @Override
                            public int compare(BigInteger nuipSiguiente, BigInteger nuipAnterior) {
                                return nuipSiguiente.compareTo(nuipAnterior);
                            }
                        });

                        final BigInteger serialInic = seriales.get(0);
                        final BigInteger serialFin = seriales.size() > 1 ? seriales.get(1) : seriales.get(0);
                        rangos.put(serialInic, serialFin);
                        result.put(tipoRegistro, rangos);
                        seriales.forEach(new Consumer<BigInteger>(){
                            BigInteger serialInicial = serialInic;
                            BigInteger serialFinal = serialFin;

                            @Override
                            public void accept(BigInteger serial){
                                if(serial.subtract(rangos.get(this.serialInicial)).compareTo(BigInteger.ONE) == 1){
                                    serialInicial = serial;
                                }
                                rangos.put(serialInicial, serial);
                            }
                        });
                    }
                }
            });
        }
        
        return result;
    }

    /**
     * Método para obtener el serial de SRCW, desde consulta. Si el serial resulta haber acabado la cantidad de
     * seriales para usar obtiene un nuevo rango
     * @param tipoRegistro Tipo de registro para obtener rango
     * @param codOficina Código de la oficina
     * @return Objeto Serialrcxdigital: registro de rango serial
     */
    private Serialrcxdigital getSerialSrcw(final String tipoRegistro, String codOficina) {
        return Optional
                .ofNullable(consultarSerialSrcw(tipoRegistro, codOficina))
                .map(new Function<Serialrcxdigital, Serialrcxdigital>() {
                    @Override
                    public Serialrcxdigital apply(Serialrcxdigital rangoSerial) {
                        if(rangoSerial.getUltimoSerialUtilizado().compareTo(rangoSerial.getValorFinal()) == 0){
                            //Cierra el rango sin valores a usar
                            rangoSerial = asignarYObtenerSerialInterno(tipoRegistro);
                        }

                        return rangoSerial;
                    }
                })
                .orElse(null);
    }
    
    //HU-75: Método que revierte el rango serial.
    public void deshacerCambiosSerial() {
        try {
            if (rangoSerial != null) {
                if (rangoSerial.getEstadoRango().equals(ESTADO_RANGO_EN_USO) || rangoSerial.getEstadoRango().equals(ESTADO_RANGO_CERRADO)) {
                    rangoSerial.setEstadoRango(ESTADO_RANGO_DISPONIBLE);
                }
                // Restaurar el último serial utilizado al estado original.
                rangoSerial.setUltimoSerialUtilizado(rangoSerial.getUltimoSerialUtilizado().subtract(BigInteger.ONE));
                // Guardar los cambios en la base de datos.
                editarSerialIntero(rangoSerial);
            }
            daoSerialInterno = new JpaGenericController<>(Serialrcxdigital.class);
            nuevoSerial = null;
            rangoSerial = null;
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        }
    }
}
