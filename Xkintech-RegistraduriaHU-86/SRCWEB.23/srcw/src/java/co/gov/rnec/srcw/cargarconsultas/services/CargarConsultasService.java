package co.gov.rnec.srcw.cargarconsultas.services;

import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ArchivoConvenio;
import co.gov.rnec.srcw.model.ani.Convenio;
import co.gov.rnec.srcw.model.ani.Conveniousuario;
import co.gov.rnec.srcw.model.ani.Entidadconvenio;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.SRCWConstants;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.context.FacesContext;
import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;

/**
 * Servicio que expone métodos de consulta y escritura en base de datos para el
 * caso de uso de cargar consultas
 * 
 * <p>Modificacion</p>
 * 
 * <p>Se cambia el tipo del atributo {@link #usuario usuario} a {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}</p>
 * 
 * <p>Jose Polo - 29/10/2018</p>
 * @author sergio.morales
 */
public class CargarConsultasService implements Serializable {

    /**
     * Archivo de propriedades
     */
    private static final ResourceBundle properties = ResourceBundle.getBundle(SRCWConstants.CONFIG_PROPERTIES);
    /**
     * em para ANI
     */
    private final EntityManager emANI = new ANIGenericController(Conveniousuario.class, "aniPU").getEntityManager();
    /**
     * em para sircani
     */
    private final EntityManager emSIRCANI = new JpaGenericController(ArchivoConvenio.class, "srcwPU").getEntityManager();
    /**
     * transacción
     */
    private final EntityTransaction tx = emSIRCANI.getTransaction();

    /**
     * Constructor
     */
    public CargarConsultasService() {
    }

    /**
     * Consulta convenios
     *
     * @return Lista de Entidadconvenios
     */
    public List<Entidadconvenio> consultarConvenios() {
        return emANI.createNamedQuery("Entidadconvenio.findAll").getResultList();
    }

    /**
     * Consultas convenios por usuario
     *
     * @param userId Id del usuario
     * @return Convenios del usuario
     */
    public List<Convenio> consultarConveniosByUsuario(String userId) {
        List<Conveniousuario> listaConveniosByUsuario = emANI.createNamedQuery("Conveniousuario.findByUSRId").setParameter("uSRId", userId).getResultList();
        List<Convenio> listaConvenios = new ArrayList<Convenio>();
        for (Conveniousuario conveniousuario : listaConveniosByUsuario) {
            int convId = conveniousuario.getConveniousuarioPK().getCONVId();
            listaConvenios.addAll(emANI.createNamedQuery("Convenio.findByCONVId").setParameter("cONVId", convId).getResultList());
        }
        return listaConvenios;
    }

    /**
     * Determina entidad o dependencia
     *
     * @param convID el convID de base de datos
     * @return Convenio si existe, null si no existe
     */
    public Convenio determinarEntidadOrDependencia(int convID) {
        List<Convenio> listaConvenios = emANI.createNamedQuery("Convenio.findByCONVId").setParameter("cONVId", convID).getResultList();
        return (listaConvenios.isEmpty()) ? null : listaConvenios.get(0);
    }

    /**
     * Valida si existe la entidad o dependencia
     *
     * @param eNTCId id entidad convenio
     * @param eNTCTipoEntidad tipo entidad convenio
     * @return true si existe
     */
    public boolean existeEntidadOrDependencia(int eNTCId, String eNTCTipoEntidad) {
        List<Entidadconvenio> listaEntidadConvenios = emANI.createNamedQuery("Entidadconvenio.findByEntidadConvenioPK")
                .setParameter("eNTCId", eNTCId).setParameter("eNTCTipoEntidad", eNTCTipoEntidad).getResultList();
        return (listaEntidadConvenios.size() == 1);
    }

    /**
     * Determina si el convenio es vigente
     *
     * @param convId id convenio
     * @return true si es vigente
     */
    public boolean esConvenioVigente(int convId) {
        List<Convenio> listaConvenios = emANI.createNamedQuery("Convenio.findByCONVId").setParameter("cONVId", convId).getResultList();
        if (listaConvenios.isEmpty()) {
            return false;
        }

        Date actual = new Date();
        Convenio convenio = listaConvenios.get(0);
        return convenio.getCONVFchFin().compareTo(actual) >= 0 && convenio.getCONVEstado().equals("AC");
    }
    
    /**
     * Determina si se pueden cargar más archivos
     *
     * @param codEntidad id convenio
     * @return true si puede cargar más archivos
     */
    public boolean puedeCargarMasArchivos(int codEntidad) {
        int archivosCargados = this.numeroArchivosEnEstadoCargado(codEntidad);
        return archivosCargados <= 4;
    }
    
    public int numeroArchivosEnEstadoCargado(int codEntidad) {
        List<ArchivoConvenio> listaArchivosConvenio = emSIRCANI.createNamedQuery("ArchivoConvenio.findByCodigoEntidadAndByEstado")
                .setParameter("codigoEntidad", codEntidad)
                .setParameter("estado", "CARGADO")
                .getResultList();
        return listaArchivosConvenio.size();
    }

    /**
     * Crea un registro de que un archivo fue guardado
     *
     * @param info información a guardar
     * @return true se creó el registro sin error
     */
    public boolean crearRegistroArchivoGuardado(Map<String, String> info) {
        ArchivoConvenio archivoConvenio = new ArchivoConvenio();
        archivoConvenio.setNombreArchivo(info.get("nombreArchivo"));
        archivoConvenio.setFechaYHoraCargue(new Date());
        archivoConvenio.setUsuarioCargue(info.get("usuario"));
        archivoConvenio.setConvenio(Integer.valueOf(info.get("convenio")));
        archivoConvenio.setTipoEntidad(info.get("tipoEntidad"));
        archivoConvenio.setCodigoEntidad(Integer.valueOf(info.get("codigoEntidad")));
        archivoConvenio.setTipoconsulta(info.get("tipoConsulta"));
        archivoConvenio.setTablasConsulta(info.get("tablasConsulta"));
        archivoConvenio.setClaseConsulta(info.get("claseConsulta"));
        archivoConvenio.setCamposAdicionales(info.get("camposAdicionales"));
        archivoConvenio.setNumeroRegistros(Integer.valueOf(info.get("numRegistros")));
        archivoConvenio.setFormatoArchivoResultado(info.get("formatoResultados"));
        archivoConvenio.setEstado(info.get("estado"));

        tx.begin();
        emSIRCANI.persist(archivoConvenio);
        tx.commit();

        return true;
    }

    /**
     * Consulta el email del usuario
     * 
     * <p>Modificacion</p>
     * 
     * <p>Se elimina la consulta del usuario a la base de datos ya que sus datos
     * se obtienen desde la sesion.</p>
     * 
     * <p>Jose Polo - 29/10/2018</p>
     * 
     * @param login del usuario
     * @return email
     */
    public String consultarEmailUsuario(String login) {
        SgrUsuario usuario = (SgrUsuario)FacesContext.getCurrentInstance()
                        .getExternalContext().getSessionMap().get("usuario");
        return usuario.getCorreo();
    }

    /**
     * Validar criterios de búsqueda autorizados
     *
     * @param criteriosBusqueda criterios de búsqueda
     * @param convID id del convenio
     * @return Lista de criterios que NO están autorizados
     */
    public List<String> validarCriteriosDeBusquedaAutorizados(ArrayList<String> criteriosBusqueda, int convID) {
        List<Convenio> listaConvenios = emANI.createNamedQuery("Convenio.findByCONVId").setParameter("cONVId", convID).getResultList();
        if (criteriosBusqueda.isEmpty()) {
            return new ArrayList<String>();
        }

        Convenio convenio = listaConvenios.get(0);
        char autorizado = '1';
        List<String> criteriosNoAutorizados = new ArrayList<String>();

        if (criteriosBusqueda.contains(properties.getString("FECHA_NACIMIENTO"))) {
            if ((convenio.getConvFchNacimiento() == null) || !convenio.getConvFchNacimiento().equals(autorizado)) {
                criteriosNoAutorizados.add(properties.getString("FECHA_NACIMIENTO"));
            }
        }

        if (criteriosBusqueda.contains(properties.getString("LUGAR_NACIMIENTO"))) {
            if (convenio.getConvLugNacimiento() == null || !convenio.getConvLugNacimiento().equals(autorizado)) {
                criteriosNoAutorizados.add(properties.getString("LUGAR_NACIMIENTO"));
            }
        }

        if (criteriosBusqueda.contains(properties.getString("FECHA_DEFUNCION"))) {
            if (convenio.getConvFchDefuncion() == null || !convenio.getConvFchDefuncion().equals(autorizado)) {
                criteriosNoAutorizados.add(properties.getString("FECHA_DEFUNCION"));
            }
        }

        if (criteriosBusqueda.contains(properties.getString("LUGAR_DEFUNCION"))) {
            if (convenio.getConvLugDefuncion() == null || !convenio.getConvLugDefuncion().equals(autorizado)) {
                criteriosNoAutorizados.add(properties.getString("LUGAR_DEFUNCION"));
            }
        }

        return criteriosNoAutorizados;
    }

    /**
     * Al hacer garbage collection de este objeto se cierran las conexiones
     */
    @Override
    public void finalize() {
        try {
            emANI.close();
            emSIRCANI.close();
        } finally {
            try {
                super.finalize();
            } catch (Throwable ex) {
                Logger.getLogger(CargarConsultasService.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

}
