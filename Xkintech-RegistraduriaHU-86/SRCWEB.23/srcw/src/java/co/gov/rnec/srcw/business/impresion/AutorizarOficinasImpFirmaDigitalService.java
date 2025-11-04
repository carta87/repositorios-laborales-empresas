/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.impresion;

import co.gov.rnec.srcw.business.dto.AutOficinaImpresionDTO;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.AutOficinaImpresionDAO;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.AutOficinaImpresion;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.TipoOficina;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import javax.faces.context.FacesContext;

/**
 * <p>Clase control para las validaciones a realizar sobre la autorización de 
 *    impresión de firma digital.</p>
 * <p>Fecha de creación: 2016-05-06.</p>
 * @author Leonardo Reyes.
 */
public class AutorizarOficinasImpFirmaDigitalService {
    /** Archivo de localización. */
    private final Locale currentLocale;
    
    /**
     * Constructor que inicializa el objeto con un archivo de localización.
     * 
     * @param locale
     *        archivo de localización.
     */
    public AutorizarOficinasImpFirmaDigitalService(Locale locale) {
        this.currentLocale = locale;
    }
    
    /**
     * <p>Busca el listado de oficinas a las cuales se puede agregar una autorización 
     *    para impresión de registros civiles con firma digital.</p>
     * 
     * @return listado de oficinas encontradas.
     */
    public List<Oficina> buscarOficinasAutorizar() {
        JpaGenericController<Oficina> daoOficina = new JpaGenericController<Oficina>(Oficina.class);
        
        List<Oficina> oficinas = new ArrayList<Oficina>();
        
        oficinas.addAll(daoOficina.findQuery("Oficina.findByTiposOficina", 
                new String [] {"tiposOficina"}, 
                Arrays.asList(PropertyGetter.getConfigProperty("TIPO_OFICINA_AUTORIZADO_IMPRESION_FIRMA_DIGITAL").split(","))));
        
        oficinas.addAll(
                daoOficina.findQuery("Oficina.findByTipoOficinaSinOficinaAutoriza", 
                        new String [] {"tipo", "oficinaAutoriza"}, 
                        Arrays.asList(PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA")), 
                        "" //debe ser vacio.
                )
        );
        
        return oficinas;
    }
    
    /**
     * <p>Busca los tipos de oficinas sobre los cuales se puede dar autorización.</p>
     * 
     * @param tipoOficinaIgnorar
     *        código de tipo oficina al cual dara autorización.
     * 
     * @param autorizacionesActuales
     *        listado de autorizaciones que tiene la oficina en la actualidad.
     * 
     * @return listado de los tipos de oficina encontrados.
     */
    public List<TipoOficina> buscarTiposOficinaProdAutorizacionMasiva(String tipoOficinaIgnorar, List<AutOficinaImpresionDTO> autorizacionesActuales) {
        List<String> tiposOficinaProduccion = new ArrayList<String>();
        tiposOficinaProduccion.addAll(Arrays.asList(PropertyGetter.getConfigProperty("TIPO_OFICINA_PUEDE_AUTORIZAR_IMPRESION_FIRMA_DIGITAL").split(",")));
        
        JpaGenericController<TipoOficina> daoTipoOficina = new JpaGenericController<TipoOficina>(TipoOficina.class);
        List<TipoOficina> tiposOficina;
        
        //Se retira el tipo al cual se queire dar permiso.
        if (tiposOficinaProduccion.contains(tipoOficinaIgnorar)) {
            tiposOficinaProduccion.remove(tipoOficinaIgnorar);
        }
        
        if (autorizacionesActuales != null && !autorizacionesActuales.isEmpty()) {
            for (AutOficinaImpresionDTO a: autorizacionesActuales) {
                if (a.isAutorizacionMasivaProduccion()) {
                    if (tiposOficinaProduccion.contains(a.getTipoProduccion())) {
                        tiposOficinaProduccion.remove(a.getTipoProduccion());
                    }
                }
            }
        }
        
        tiposOficina = daoTipoOficina.findQuery("TipoOficina.findByMultipleTipoOficina", 
                new String [] {"tiposOficina"}, tiposOficinaProduccion
        );
        
        return tiposOficina;
    }
    
    /**
     * <p>Usado para buscar las autoriaciones que tiene una oficina o un tipo de 
     *    oficina.</p>
     * 
     * <p>Para hacer una búsqueda de autorización total, el parámetro 
     *    {@code porOficina} debe ser igual a {@code false}, el parámetro 
     *    {@code codigoOficina} debe ser igual a {@code null} y el tipo de oficina 
     *    debe ser igual a {@code null} o vacío.</p>
     * 
     * <p>Para hacer una búsqueda de autorización por tipo de oficina (se incluye 
     *    la búsqueda por autorización total), el parámetro {@code porOficina} 
     *    debe ser igual a {@code false}, el parámetro {@code codigoOficina} debe 
     *    ser igual a {@code null} y el parámetro {@code tipoOficina} debe ser 
     *    diferente de {@code null} y diferente de vacío.</p>
     * 
     * <p>Para hacer una búsqueda de autorización por oficina (se incluye la 
     *    búsqueda por autorización total y por tipo de oficina), el parámetro 
     *    {@code porOficina} debe ser igual a {@code true}, el parámetro 
     *    {@code codigoOficina} debe ser diferente de {@code null} y diferente 
     *    de vació y el parámetro {@code tipoOficina} debe ser diferente de 
     *    {@code null} y diferente de vacío.</p>
     * 
     * 
     * <p>Modificacion</p>
     * 
     * <p>Se elimina la consulta del usuario a la base de datos ya que sus datos
     * se obtienen desde la sesion.</p>
     * 
     * <p>Jose Polo - 26/10/2018</p>
     * 
     * @param porOficina
     *        indica si la búsqueda de autorizaciones es por código oficina.
     * 
     * @param codigoOficina
     *        código de oficina a buscar.
     * 
     * @param tipoOficina
     *        código del tipo de oficina a buscar.
     * 
     * @return listado de autorizaciones encontradas. Vacio si no se encuentran registos.
     */
    public List<AutOficinaImpresionDTO> buscarAutorizaciones(boolean porOficina, String codigoOficina, String tipoOficina) {
        List<AutOficinaImpresionDTO> autorizaciones = new ArrayList<AutOficinaImpresionDTO>();
        List<AutOficinaImpresion> aut;
        
        AutOficinaImpresionDAO dao = new AutOficinaImpresionDAO();
        
        List<String> tiposAutorizados = new ArrayList<String>();
        tiposAutorizados.add(PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_TOTAL"));
        
        if (tipoOficina != null && !tipoOficina.trim().isEmpty()) {
            tiposAutorizados.add(tipoOficina);
        }
        
        //Se busca si hay tiene autorizaciones masivas para todas las oficinas o para el tipo de oficina (Si este es indicado).
        aut = dao.findQuery("AutOficinaImpresion.findByAutorizadoMasivoModalidad", 
                new String[] {"tiposAutorizados", "modalidad"}, 
                tiposAutorizados, PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_AUTORIZADO"));
        
        //Si la búsqueda es también por oficina
        if (porOficina) {
            List<AutOficinaImpresion> temp = dao.findQuery("AutOficinaImpresion.findByCodOficinaModalidad", 
                    new String[] {"oficinaAutorizada", "modalidad"}, 
                    codigoOficina, PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_AUTORIZADO"));
            
            if (temp != null && !temp.isEmpty()) {
                if (aut == null) {
                    aut = new ArrayList<AutOficinaImpresion>();
                }
                
                aut.addAll(temp);
            }
        }
        
        //Si se encontraron registros, se genera la lista de resultados.
        if (aut != null && !aut.isEmpty()) {
            JpaGenericController<Oficina> daoOficina = new JpaGenericController<Oficina>(Oficina.class);
            JpaGenericController<TipoOficina> daoTipo = new JpaGenericController<TipoOficina>(TipoOficina.class);
            ResourceBundle mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
            
            for (AutOficinaImpresion a: aut) {
                AutOficinaImpresionDTO dto = new AutOficinaImpresionDTO(a);
                dto.setTipoOficinaProduccion("");
                dto.setTipoOficinaProduccionDesc("");
                
                //Se buscan los nombres y apellidos del usuario.
                SgrUsuario u = (SgrUsuario)FacesContext.getCurrentInstance()
                        .getExternalContext().getSessionMap().get("usuario");
                
                if (u == null) {
                    dto.setNombresUsuario(a.getLogin());
                } else {
                    dto.setNombresUsuario(u.getNombre());
                }
                
                //Se busca a quien se autoriza.
                if (a.getTipoOficinaAutorizada() != null && !a.getTipoOficinaAutorizada().trim().isEmpty()) {
                    if (PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_TOTAL").equalsIgnoreCase(a.getTipoOficinaAutorizada())) {
                        dto.setTipoAutorizadoDescr(mensajes.getString("oficina.label.todas").toUpperCase());
                    } else {
                        dto.setTipoAutorizadoDescr(daoTipo.find(a.getTipoOficinaAutorizada()).getDescripcion().trim());
                    }
                } else if (a.getCodOficinaAutorizada() != null && !a.getCodOficinaAutorizada().trim().isEmpty()) {
                    Oficina o = daoOficina.find(a.getCodOficinaAutorizada());
                    dto.setTipoAutorizadoDescr(o != null ? o.getDescripcion().trim() : "");
                } else {
                    dto.setTipoAutorizadoDescr("");
                }
                
                //Se busca sobre quien se autoriza.
                if (a.getTipoOficinaProduccion() != null && !a.getTipoOficinaProduccion().trim().isEmpty()) {
                    if (PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_TOTAL").equalsIgnoreCase(a.getTipoOficinaProduccion())) {
                        dto.setTipoProduccionDescr(mensajes.getString("oficina.label.todas").toUpperCase());
                    } else {
                        dto.setTipoProduccionDescr(daoTipo.find(a.getTipoOficinaProduccion()).getDescripcion().trim());
                    }
                } else if (a.getCodOficinaProduccion() != null && !a.getCodOficinaProduccion().trim().isEmpty()) {
                    Oficina o = daoOficina.find(a.getCodOficinaProduccion());
                    dto.setTipoProduccionDescr(o != null ? o.getDescripcion().trim() : "");
                    dto.setTipoOficinaProduccion(o != null ? o.getTipoOficina().getTipoOficina().trim() : "");
                    dto.setTipoOficinaProduccionDesc(o != null ? o.getTipoOficina().getDescripcion().trim() : "");
                } else {
                    dto.setTipoProduccionDescr("");
                }
                
                autorizaciones.add(dto);
            }
        }
        
        return autorizaciones;
    }
    
    /**
     * <p>Valida si a la oficina tiene autorización sobre todos los registros civiles.</p>
     * 
     * @param oficina
     *        información de la oficina a la cual se le quiere dar autorización.
     * 
     * @return {@code true} si se puede agregar autorizaciones.
     */
    public boolean puedeAgregarAutorizacionOficina(Oficina oficina) {
        AutOficinaImpresionDAO dao = new AutOficinaImpresionDAO();
        
        List<String> tiposProduccion = new ArrayList<String>();
        tiposProduccion.add(PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_TOTAL"));
        
        List<AutOficinaImpresion> aut;
        
        //Se busca si hay tiene autorizaciones masivas para para la oficina seleccionada.
        aut = dao.findQuery("AutOficinaImpresion.findByCodOficinaAutorizadaMasivoProduccion", 
                new String[] {"codOficinaAutorizada", "tiposProduccion", "modalidad"}, 
                oficina.getCodOficina().trim(), tiposProduccion, 
                PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_AUTORIZADO"));
        
        return aut == null || aut.isEmpty();
    }
    
    /**
     * <p>Valida si en la autorización masiva sobre todas las oficinas se puede 
     *    agregar o no más autorizaciones.</p>
     * 
     * @return {@code true} si se puede agregar autorizaciones.
     */
    public boolean puedeAgregarAutorizacionTotal() {
        List<String> tiposAutorizados = new ArrayList<String>();
        tiposAutorizados.add(PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_TOTAL"));
        
        List<String> tiposProduccion = new ArrayList<String>();
        tiposProduccion.add(PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_TOTAL"));
        
        AutOficinaImpresionDAO dao = new AutOficinaImpresionDAO();
        List<AutOficinaImpresion> aut;
        
        //Se busca si hay tiene autorizaciones masivas para todas las oficinas o para el tipo de oficina (Si este es indicado).
        aut = dao.findQuery("AutOficinaImpresion.findByAutorizadoMasivoProduccion", 
                new String[] {"tiposAutorizados", "tiposProduccion", "modalidad"}, 
                tiposAutorizados, tiposProduccion, 
                PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_AUTORIZADO"));
        
        return aut == null || aut.isEmpty();
    }
    
    /**
     * <p>Valida si en la autorización masiva sobre un tipo de oficina se puede 
     *    agregar o no más autorizaciones.</p>
     * 
     * @param tipoOficina
     *        tipo de oficina seleccionada.
     * 
     * @return {@code true} si se puede agregar autorizaciones.
     */
    public boolean puedeAgregarAutorizacionTipo(String tipoOficina) {
        List<String> tiposAutorizados = new ArrayList<String>();
        tiposAutorizados.add(tipoOficina);
        
        List<String> tiposProduccion = new ArrayList<String>();
        tiposProduccion.add(PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_TOTAL"));
        
        AutOficinaImpresionDAO dao = new AutOficinaImpresionDAO();
        List<AutOficinaImpresion> aut;
        
        //Se busca si hay tiene autorizaciones masivas para todas las oficinas o para el tipo de oficina (Si este es indicado).
        aut = dao.findQuery("AutOficinaImpresion.findByAutorizadoMasivoProduccion", 
                new String[] {"tiposAutorizados", "tiposProduccion", "modalidad"}, 
                tiposAutorizados, tiposProduccion, 
                PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_AUTORIZADO"));
        
        return aut == null || aut.isEmpty();
    }
    
    /**
     * Retira el proceso de desautorización.
     * 
     * @param autorizados
     *        listado de autorizaciones a retirar.
     * 
     * @param usuario
     *        usuario que realiza la desautorización.
     * 
     * @param motivo
     *        motivo de desautorización.
     * 
     * @return {@code true} si el retiro de autorización fue exitoso.
     */
    public boolean retirarAutorizacion(List<AutOficinaImpresionDTO> autorizados, String usuario, String motivo) {
        List<Long> ids = new ArrayList<Long>();
        
        for (AutOficinaImpresionDTO a: autorizados) {
            ids.add(a.getIdAutoriza());
        }
        
        AutOficinaImpresionDAO dao = new AutOficinaImpresionDAO();
        
        return dao.retirarAutorizacion(ids, usuario, motivo);
    }
    
    /**
     * <p>Busca el listado de oficinas sobre las cuales se autorizara la impresión 
     *    de registros civiles con firma digital.</p>
     * 
     * @param codOficiaAutorizar
     *        código de la oficina que se quiere autorizar.
     * 
     * @param autorizacionesActuales
     *        listado de autorizaciones que tiene la oficina en la actualidad.
     * 
     * @return listado de oficinas encontradas.
     */
    public List<Oficina> buscarOficinasProducion(String codOficiaAutorizar, List<AutOficinaImpresionDTO> autorizacionesActuales) {
        JpaGenericController<Oficina> daoOficina = new JpaGenericController<Oficina>(Oficina.class);
        List<Oficina> oficinas;
        
        List<String> tiposOficinaProduccion = new ArrayList<String>();
        tiposOficinaProduccion.addAll(Arrays.asList(PropertyGetter.getConfigProperty("TIPO_OFICINA_PUEDE_AUTORIZAR_IMPRESION_FIRMA_DIGITAL").split(",")));
        
        List<String> oficinasIgnorar = new ArrayList<String>();
        
        if (codOficiaAutorizar != null && !codOficiaAutorizar.trim().isEmpty()) {
            oficinasIgnorar.add(codOficiaAutorizar);
            
            //Se buscan las oficinas adscritas.
            List<Oficina> adscritas = daoOficina.findQuery("Oficina.findByOficinaAutoriza", 
                    new String[] {"oficinaAutoriza"}, codOficiaAutorizar);
            
            for (Oficina o: adscritas) {
                oficinasIgnorar.add(o.getCodOficina().trim());
            }
        }
        
        if (autorizacionesActuales != null && !autorizacionesActuales.isEmpty()) {
            for (AutOficinaImpresionDTO a: autorizacionesActuales) {
                if (a.isAutorizacionMasivaProduccion()) {
                    if (tiposOficinaProduccion.contains(a.getTipoProduccion())) {
                        tiposOficinaProduccion.remove(a.getTipoProduccion());
                    }
                } else {
                    if (!oficinasIgnorar.contains(a.getTipoProduccion())) {
                        oficinasIgnorar.add(a.getTipoProduccion());
                    }
                }
            }
        }
        
        if (oficinasIgnorar.isEmpty()) {
            oficinas = daoOficina.findQuery("Oficina.findByTiposOficina", 
                    new String [] {"tiposOficina"}, tiposOficinaProduccion
            );
        } else {
            oficinas = daoOficina.findQuery("Oficina.findByTipoOficinaEIgnorarOficinas", 
                    new String [] {"tiposOficina", "oficinasIgnorar"}, 
                    tiposOficinaProduccion, oficinasIgnorar
            );
        }
        
        return oficinas;
    }
    
    /**
     * <p>Busca los tipos de oficinas sobre los cuales se puede dar autorización.</p>
     * 
     * @param autorizacionesActuales
     *        listado de autorizaciones que tiene la oficina en la actualidad.
     * 
     * @return listado de tipos de oficina encontrados.
     */
    public List<TipoOficina> buscarTiposOficinaProduccion(List<AutOficinaImpresionDTO> autorizacionesActuales) {
        JpaGenericController<TipoOficina> daoTipoOficina = new JpaGenericController<TipoOficina>(TipoOficina.class);
        List<TipoOficina> tiposOficina;
        
        List<String> tiposOficinaProduccion = new ArrayList<String>();
        tiposOficinaProduccion.addAll(Arrays.asList(PropertyGetter.getConfigProperty("TIPO_OFICINA_PUEDE_AUTORIZAR_IMPRESION_FIRMA_DIGITAL").split(",")));
        
        if (autorizacionesActuales != null && !autorizacionesActuales.isEmpty()) {
            for (AutOficinaImpresionDTO a: autorizacionesActuales) {
                if (a.isAutorizacionMasivaProduccion()) {
                    if (tiposOficinaProduccion.contains(a.getTipoProduccion())) {
                        tiposOficinaProduccion.remove(a.getTipoProduccion());
                    }
                }
            }
        }
        
        tiposOficina = daoTipoOficina.findQuery("TipoOficina.findByMultipleTipoOficina", 
                new String [] {"tiposOficina"}, tiposOficinaProduccion
        );
        
        return tiposOficina;
    }
    
    /**
     * Crea las autorizaciones de impresión de una oficina en la base de datos.
     * 
     * @param oficinaAutorizar
     *        código de la oficina autorizada.
     * 
     * @param oficinasProduccion
     *        listado de oficinas sobre las cuales se da autorización.
     * 
     * @param usuario
     *        usuario que realiza la autorización.
     * 
     * @param motivo
     *        motivo de autorización.
     * 
     * @return 
     */
    public boolean agregarAutorizacionOficina(String oficinaAutorizar, List<Oficina> oficinasProduccion, 
            String usuario, String motivo) {
        boolean hecho;
        
        List<AutOficinaImpresion> registros = new ArrayList<AutOficinaImpresion>();
        
        for (Oficina o: oficinasProduccion) {
            AutOficinaImpresion a = new AutOficinaImpresion();
            a.setTipoOficinaAutorizada(null);
            a.setCodOficinaAutorizada(oficinaAutorizar);
            a.setTipoOficinaProduccion(null);
            a.setCodOficinaProduccion(o.getCodOficina().trim());
            a.setModalidad(PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_AUTORIZADO").toUpperCase());
            a.setFechaHora(new Date());
            a.setLogin(usuario.toUpperCase());
            a.setMotivo(motivo);
            
            registros.add(a);
        }
        
        AutOficinaImpresionDAO dao = new AutOficinaImpresionDAO();
        hecho = dao.create(registros);
        
        return hecho;
    }
    
    /**
     * Crea las autorizaciones masivas de impresión de una oficina en la base de datos.
     * 
     * @param oficinaAutorizar
     *        código de la oficina autorizada.
     * 
     * @param usuario
     *        usuario que realiza la autorización.
     * 
     * @param motivo
     *        motivo de autorización.
     * 
     * @param tiposProduccion
     *        listado de tipos de oficina sobre las cuales se da autorización.
     * 
     * @return 
     */
    public boolean agregarAutorizacionOficina(String oficinaAutorizar, String usuario, String motivo, 
            List<TipoOficina> tiposProduccion) {
        boolean hecho;
        
        List<AutOficinaImpresion> registros = new ArrayList<AutOficinaImpresion>();
        
        for (TipoOficina t: tiposProduccion) {
            AutOficinaImpresion a = new AutOficinaImpresion();
            a.setTipoOficinaAutorizada(null);
            a.setCodOficinaAutorizada(oficinaAutorizar);
            a.setTipoOficinaProduccion(t.getTipoOficina().trim());
            a.setCodOficinaProduccion(null);
            a.setModalidad(PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_AUTORIZADO").toUpperCase());
            a.setFechaHora(new Date());
            a.setLogin(usuario.toUpperCase());
            a.setMotivo(motivo);
            
            registros.add(a);
        }
        
        AutOficinaImpresionDAO dao = new AutOficinaImpresionDAO();
        hecho = dao.create(registros);
        
        return hecho;
    }
    
    /**
     * Crea un registro de autorización de una oficina para todos los registros.
     * 
     * @param oficinaAutorizar
     *        código de la oficina autorizada.
     * 
     * @param usuario
     *        usuario que realiza la autorización.
     * 
     * @param motivo
     *        motivo de autorización.
     * 
     * @return 
     * @throws java.lang.Exception 
     */
    public boolean agregarAutorizacionOficinaTotal(String oficinaAutorizar, String usuario, String motivo) throws Exception {
        boolean hecho;
        
        AutOficinaImpresion a = new AutOficinaImpresion();
        a.setTipoOficinaAutorizada(null);
        a.setCodOficinaAutorizada(oficinaAutorizar);
        a.setTipoOficinaProduccion(PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_TOTAL"));
        a.setCodOficinaProduccion(null);
        a.setModalidad(PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_AUTORIZADO").toUpperCase());
        a.setFechaHora(new Date());
        a.setLogin(usuario.toUpperCase());
        a.setMotivo(motivo);
        
        AutOficinaImpresionDAO dao = new AutOficinaImpresionDAO();
        hecho = dao.create(a);
        
        return hecho;
    }
    
    /**
     * Crea una o más autorizaciones masivo-masivo.
     * 
     * @param tipoAutorizar
     *        código de la oficina autorizada.
     * 
     * @param usuario
     *        usuario que realiza la autorización.
     * 
     * @param motivo
     *        motivo de autorización.
     * 
     * @param tiposProduccion
     *        listado de tipos de oficina sobre las cuales se da autorización.
     * 
     * @return 
     */
    public boolean agregarAutorizacionMasivo(String tipoAutorizar, String usuario, String motivo, 
            List<TipoOficina> tiposProduccion) {
        boolean hecho;
        
        List<AutOficinaImpresion> registros = new ArrayList<AutOficinaImpresion>();
        
        for (TipoOficina t: tiposProduccion) {
            AutOficinaImpresion a = new AutOficinaImpresion();
            a.setTipoOficinaAutorizada(tipoAutorizar);
            a.setCodOficinaAutorizada(null);
            a.setTipoOficinaProduccion(t.getTipoOficina().trim());
            a.setCodOficinaProduccion(null);
            a.setModalidad(PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_AUTORIZADO").toUpperCase());
            a.setFechaHora(new Date());
            a.setLogin(usuario.toUpperCase());
            a.setMotivo(motivo);
            
            registros.add(a);
        }
        
        AutOficinaImpresionDAO dao = new AutOficinaImpresionDAO();
        hecho = dao.create(registros);
        
        return hecho;
    }
    
    /**
     * Crea una o autorización masivo-masivo.
     * 
     * @param tipoAutorizar
     *        código de la oficina autorizada.
     * 
     * @param usuario
     *        usuario que realiza la autorización.
     * 
     * @param motivo
     *        motivo de autorización.
     * 
     * @return 
     */
    public boolean agregarAutorizacionMasivoMasivo(String tipoAutorizar, String usuario, String motivo) {
        boolean hecho;
        
        List<AutOficinaImpresion> registros = new ArrayList<AutOficinaImpresion>();
        
        
        AutOficinaImpresion a = new AutOficinaImpresion();
        a.setTipoOficinaAutorizada(tipoAutorizar);
        a.setCodOficinaAutorizada(null);
        a.setTipoOficinaProduccion(PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_TOTAL").toUpperCase());
        a.setCodOficinaProduccion(null);
        a.setModalidad(PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_AUTORIZADO").toUpperCase());
        a.setFechaHora(new Date());
        a.setLogin(usuario.toUpperCase());
        a.setMotivo(motivo);
        
        registros.add(a);
        
        AutOficinaImpresionDAO dao = new AutOficinaImpresionDAO();
        hecho = dao.create(registros);
        
        return hecho;
    }
}
