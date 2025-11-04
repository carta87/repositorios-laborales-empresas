/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.config;

import co.gov.rnec.srcw.dataaccess.dao.AuditoriaDAO;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SgrUsuarioDao;
import co.gov.rnec.srcw.model.AudColumna;
import co.gov.rnec.srcw.model.AudTabla;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Auditoria;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.hibernate.CallbackException;
import org.hibernate.EmptyInterceptor;

/**
 * Clase encargada de realizar la intercepción sobre la persistencia.
 * @author stiven.cubides
 */
public class Audit extends EmptyInterceptor {

    /**
     * DAO para guardar la auditoría en la base de datos
     */
    AuditoriaDAO auditoriaDao = new AuditoriaDAO();
    
    /**
     * DAO para consultar el usuario y guardarlo en la auditoría.
     */
    SgrUsuarioDao usuarioDao = new SgrUsuarioDao();

    /**
     * DAO audTabla 
     */
    JpaGenericController<AudTabla> audTablaDao = new JpaGenericController<>(AudTabla.class);
            
    /**
     * DAO de audColumna
     */
    JpaGenericController<AudColumna> audColumnaDao = new JpaGenericController<>(AudColumna.class);

    /**
     * ID de tabla RCN en el modelo {@code SIRCANI:AUD_TABLA}
     */
    private static final long ID_TABLA_RCN = Long.parseLong(PropertyGetter.getConfigProperty("ID_TABLA_RCN"));
    
    /**
     * ID de tabla RCM en el modelo {@code SIRCANI:AUD_TABLA}
     */
    private static final long ID_TABLA_RCM = Long.parseLong(PropertyGetter.getConfigProperty("ID_TABLA_RCM"));
    
    /**
     * ID de tabla RCD en el modelo {@code SIRCANI:AUD_TABLA}
     */
    private static final long ID_TABLA_RCD = Long.parseLong(PropertyGetter.getConfigProperty("ID_TABLA_RCD"));

    /**
     * ID de la columna estado RCN en el modelo {@code SIRCANI:AUD_COLUMNA}
     */
    private static final long ID_COLUMNA_ESTADO_RCN = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_ESTADO_RCN"));
    
    /**
     * ID de la columna estado RCM en el modelo {@code SIRCANI:AUD_COLUMNA}
     */
    private static final long ID_COLUMNA_ESTADO_RCM = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_ESTADO_RCM"));
    
    /**
     * ID de la columna estado RCD en el modelo {@code SIRCANI:AUD_COLUMNA}
     */
    private static final long ID_COLUMNA_ESTADO_RCD = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_ESTADO_RCD"));

    /**
     * ID de la columna estado imagen_antecedentes_rcn en el modelo {@code SIRCANI:AUD_COLUMNA}
     */
    private static final long ID_COLUMNA_IMAGEN_ANTECEDENTES_RCN = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_IMAGEN_ANTECEDENTES_RCN"));
    
    /**
     * ID de la columna estado imagen_antecedentes_rcm en el modelo {@code SIRCANI:AUD_COLUMNA}
     */
    private static final long ID_COLUMNA_IMAGEN_ANTECEDENTES_RCM = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_IMAGEN_ANTECEDENTES_RCM"));
    
    /**
     * ID de la columna estado imagen_antecedentes_rcd en el modelo {@code SIRCANI:AUD_COLUMNA}
     */
    private static final long ID_COLUMNA_IMAGEN_ANTECEDENTES_RCD = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_IMAGEN_ANTECEDENTES_RCD"));    
    

    /**
     * Constructor
     */
    public Audit() {}

    /**
     * Método que intercepta un INSERT hacia la base de datos, verifica el tipo de entidad (RCN, RCM o RCD) y crea el objeto de 
     * tipo Auditoria para guardarla también en la base de datos
     * @param entities Listado de objetos que están siendo creados (insert)
     */
    @Override
    public void postFlush(Iterator entities) {
        if(entities.hasNext()){
            Object entity = entities.next();

            if (entity instanceof Rcn) {
                Rcn rcn = (Rcn) entity;
                Estados e = rcn.getEstadoProceso();
                SgrUsuario u = usuarioDao.buscarUsuario(rcn.getUsuario());
                enviarAuditoria(u, e != null ? e.getCodEstados() : null, null, ID_TABLA_RCN, ID_COLUMNA_ESTADO_RCN, rcn.getIdRCN().longValue());

            } else if (entity instanceof Rcd) {
                Rcd rcd = (Rcd) entity;
                Estados e = rcd.getEstadoProceso();
                SgrUsuario u = usuarioDao.buscarUsuario(rcd.getUsuario());
                enviarAuditoria(u, e != null ? e.getCodEstados() : null, null, ID_TABLA_RCD, ID_COLUMNA_ESTADO_RCD, rcd.getIdRCD().longValue());

            } else if (entity instanceof Rcm) {
                Rcm rcm = (Rcm) entity;
                Estados e = rcm.getEstadoProceso();
                SgrUsuario u = usuarioDao.buscarUsuario(rcm.getUsuario());
                enviarAuditoria(u, e != null ? e.getCodEstados() : null, null, ID_TABLA_RCM, ID_COLUMNA_ESTADO_RCM, rcm.getIdRCM().longValue());
            }
        }
    }

    /**
     * Método que intercepta un UPDATE hacia la base de datos, verifica el tipo de entidad (RCN, RCM o RCD) y 
     * crea el objeto de tipo Auditoria para guardarla también en la base de datos
     * @param o Objeto que está siendo objeto de cambio (update)
     * @param srlzbl 
     * @param os Datos anteriores del objeto a actualizar
     * @param os1 Datos nuevos del objeto a actualizar 
     * @param strings Arreglo de las propiedades que posee el objeto a actualizar
     * @param types
     * @return verdadero si se logra la interceptación
     * @throws CallbackException 
     */
    @Override
    public boolean onFlushDirty(Object o, Serializable srlzbl, Object[] os, Object[] os1, String[] strings, org.hibernate.type.Type[] types) throws CallbackException {
        
        //os objeto nuevo
        //os1 odjeto antiguo
        Map<String, Optional<Object>> nuevo = Audit.getMapaObjetos(strings, os);
        Map<String, Optional<Object>> anterior = Audit.getMapaObjetos(strings, os1);
        
        if (o instanceof Rcn) {
            int indice = obtenerIndice(strings, "estadoProceso");
            
            Estados e = (Estados) os[indice];
            Estados e1 = (Estados) os1[indice];
            Rcn rcn = (Rcn) o;
            String usuario = this.obtenerUsuarioRcx(anterior, nuevo);
            
            if (!(e.getCodEstados().equals(e1.getCodEstados()))) {
                SgrUsuario u = usuarioDao.buscarUsuario(usuario);
                enviarAuditoria(u, e != null ? e.getCodEstados() : null, e1 != null ? e1.getCodEstados() : null, ID_TABLA_RCN, ID_COLUMNA_ESTADO_RCN, rcn.getIdRCN().longValue());
            } else if (this.cambioDocumentoAntecedente(nuevo, anterior)) { //Auditoría imagen antecedentes
                SgrUsuario u = usuarioDao.buscarUsuario(rcn.getUsuarioVinculacionAntecedentes());
                enviarAuditoria(u, null, null, ID_TABLA_RCN, ID_COLUMNA_IMAGEN_ANTECEDENTES_RCN, rcn.getIdRCN().longValue());
            }
        } else if (o instanceof Rcd) {
            int indice = obtenerIndice(strings, "estadoProceso");
            
            Estados e = (Estados) os[indice];
            Estados e1 = (Estados) os1[indice];
            Rcd rcd = (Rcd) o;
            String usuario = this.obtenerUsuarioRcx(anterior, nuevo);
            
            if (!(e.getCodEstados().equals(e1.getCodEstados()))) {
                SgrUsuario u = usuarioDao.buscarUsuario(usuario);
                enviarAuditoria(u, e != null ? e.getCodEstados() : null, e1 != null ? e1.getCodEstados() : null, ID_TABLA_RCD, ID_COLUMNA_ESTADO_RCD, rcd.getIdRCD().longValue());
            } else if (this.cambioDocumentoAntecedente(nuevo, anterior)) {
                SgrUsuario u = usuarioDao.buscarUsuario(rcd.getUsuarioVinculacionAntecedentes());
                enviarAuditoria(u, null, null, ID_TABLA_RCD, ID_COLUMNA_IMAGEN_ANTECEDENTES_RCD, rcd.getIdRCD().longValue());            
            }
        } else if (o instanceof Rcm) {
            int indice = obtenerIndice(strings, "estadoProceso");
            
            Estados e = (Estados) os[indice];
            Estados e1 = (Estados) os1[indice];
            Rcm rcm = (Rcm) o;
            String usuario = this.obtenerUsuarioRcx(anterior, nuevo);
            
            if (!(e.getCodEstados().equals(e1.getCodEstados()))) {
                SgrUsuario u = usuarioDao.buscarUsuario(usuario);
                enviarAuditoria(u, e != null ? e.getCodEstados() : null, e1 != null ? e1.getCodEstados() : null, ID_TABLA_RCM, ID_COLUMNA_ESTADO_RCM, rcm.getIdRCM().longValue());
            } else if (this.cambioDocumentoAntecedente(nuevo, anterior)) {
                SgrUsuario u = usuarioDao.buscarUsuario(rcm.getUsuarioVinculacionAntecedentes());
                enviarAuditoria(u, null, null, ID_TABLA_RCM, ID_COLUMNA_IMAGEN_ANTECEDENTES_RCM, rcm.getIdRCM().longValue());            
            }
        }

        return true;

    }

    /**
     * Generar un nuevo registro en la tabla {@code SIRCANI.AUDITORIA}
     * @param u {@code} Objeto que contiene el usuario que realiza la operación CRUD
     * @param nuevo {@code String} nuevo valor del objeto a auditar
     * @param anterior {@code String} anterior valor del objeto a auditar
     * @param idTabla ID del registro en la tabla {@code SIRCANI.AUD_TABLA}
     * @param idColumna ID del registro en la tabla {@code SIRCANI.AUD_COLUMNA}
     * @param idRegistroModificado ID del registro modificado
     */
    public void enviarAuditoria(SgrUsuario u, String nuevo, String anterior, Long idTabla, Long idColumna, Long idRegistroModificado) {
        
        AudTabla audTabla = audTablaDao.find(idTabla);
        AudColumna audColumna = audColumnaDao.find(idColumna);
        
        Auditoria a = new Auditoria();
        a.setFechaCambio(new Date());
        a.setIdUsuario(u);
        a.setIdTabla(audTabla);
        a.setIdColumna(audColumna);
        a.setValorAnterior(anterior);
        a.setValorNuevo(nuevo);
        a.setIdRegistroModificado(idRegistroModificado);

        try {
            auditoriaDao.create(a);
        } catch (Exception ex) {
            Logger.getLogger(Audit.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Método para obtener un objeto que permite mapear los valores de cada propiedad del objeto auditado por el nombre de la propiedad
     * @param propiedades Listado de propiedades del objeto a auditar
     * @param valores Listado de valores del objeto a auditar
     * @return Objeto tipo {@code Map<String, Object>} con las propiedades y valores correspondientes del objeto a mapear
     */
    private static Map<String, Optional<Object>> getMapaObjetos(String[] propiedades, Object[] valores){
        Map<String, Optional<Object>> response = new HashMap<>();
        int i = 0;
        for (String prop : propiedades) {
            response.put(prop, Optional.ofNullable(valores[i++]));
        }
        
        return response;
    }

    /**
     * Verifica si la fecha de cambio de documento antecedente cambió
     * @param nuevo Objeto con los valores del nuevo registro
     * @param anterior Objeto con los valores del anterior registro
     * @return Verdadero si la fecha del documento antecedente cambió
     */
    private Boolean cambioDocumentoAntecedente(Map<String, Optional<Object>> nuevo, final Map<String, Optional<Object>> anterior) {
        return nuevo
                .get("fechaVinculacionAntecedentes")
                .map(new Function<Object, Boolean>() {
                    @Override
                    public Boolean apply(Object nuevo) {
                        return !nuevo.equals(anterior.get("fechaVinculacionAntecedentes").orElse(null));
                    }
                }).orElse(Boolean.FALSE);
    }

    /**
     * Objtiene el usuario RCX que se registrará en la auditoría
     * @param anterior Objeto con los valores del nuevo registro
     * @param nuevo Objeto con los valores del anterior registro
     * @return Usuario que se registrará en la auditoría
     */
    private String obtenerUsuarioRcx(Map<String, Optional<Object>> anterior, Map<String, Optional<Object>> nuevo) {
        String response = "";
        Estados estadoAnterior = (Estados) anterior.get("estadoProceso").orElse(new Estados());
        Estados estadoNuevo = (Estados) nuevo.get("estadoProceso").orElse(new Estados());

        if(estadoAnterior.getCodEstados().equals("PF")){
            response = (String) nuevo.get("usuarioActualizacion").orElse("");
        }else if(estadoNuevo.getCodEstados().equals("IN")){
            response = (String) nuevo.get("usuarioAnulacion").orElse(nuevo.get("usuario").orElse(""));
        }else{
            response = (String) nuevo.get("usuario").orElse("");
        }

        return response;
    }
    
    /**
     * Busca el indice del atributo indicado.
     * 
     * @param listaAtributos listado de atributos definido.
     * @param atributo atributo a buscar
     * @return número entero con la posición en la lista.
     */
    private int obtenerIndice(String[] listaAtributos, String atributo) {
        int indice = -1;
        
        for (int i = 0; i < listaAtributos.length; i++) {
            if (atributo.equals(listaAtributos[i])) {
                indice = i;
                break;
            }
        }
        
        return indice;
    }
}
