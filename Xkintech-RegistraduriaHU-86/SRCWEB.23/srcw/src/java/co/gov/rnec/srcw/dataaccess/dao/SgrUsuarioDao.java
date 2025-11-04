/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Parametro;
import co.gov.rnec.srcw.model.sgr.BanderaEnum;
import co.gov.rnec.srcw.model.sgr.SgrCatalogo;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.sgr.SgrGrupo;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.Query;

/**
 * Clase especializada para la manipulación de datos sobre la tabla SgrUsuario
 * de la base de datos de SIRCANI.
 *
 * <p>
 * Modificacion</p>
 *
 * <ul>
 * <li>Se actualiza la descripcion de la clase</li>
 * <li>Se se renombra la clase</li>
 * <li>Se añade la propiedad {@link #PARAMETROS PARAMETROS}</li>
 * <li>Se añade las constantes {@link #CAMBIO_CLAVE CAMBIO_CLAVE} y
 * {@link #VIGENCIA_CLAVE_PARAMETRO VIGENCIA_CLAVE_PARAMETRO}</li>
 * <li>Se añade el metodo
 * {@link #buscarUsuarioCompleto(java.lang.String) buscarUsuarioCompleto}</li>
 * <li>Se añade el metodo
 * {@link #buscarUsuario(java.lang.String) buscaUsuario}</li>
 * </ul>
 *
 * <p>
 * Jose Polo - 18/10/2018</p>
 *
 * @author Leonardo Reyes
 */
public class SgrUsuarioDao extends JpaGenericController<SgrUsuario> {

    /**
     * Objeto ResourceBundle usdo para obtener el valor de los parametros desde
     * el archivo de propiedades co.gov.rnec.srcw.config.SrcwConfig.
     */
    private static final ResourceBundle PARAMETROS = ResourceBundle.getBundle("co.gov.rnec.srcw.config.SrcwConfig");
    /**
     * Constante que indica que el tipo de cambio realizado es cambio de clave.
     */
    private static final String CAMBIO_CLAVE = PARAMETROS.getString("CAMBIO_CLAVE");
    /**
     * Constante que indica que el tipo de cambio realizado es cambio de clave.
     */
    private static final String RESETEO_CLAVE = PARAMETROS.getString("RESETEO_CLAVE");
    /**
     * Constante con el valor del parametro que tiene la vigencia de la clave en
     * la tabla SIRCANI_PARAMETRO.
     */
    private static final int VIGENCIA_CLAVE_PARAMETRO = Integer.parseInt(PARAMETROS.getString("VIGENCIA_CLAVE_PARAMETRO"));
    /**
     * Constante con el valor del parametro que tiene la vigencia del reseteo en
     * la tabla SIRCANI_PARAMETRO.
     */
    private static final int VIGENCIA_CLAVE_RESET_PARAMETRO = Integer.parseInt(PARAMETROS.getString("VIGENCIA_CLAVE_RESET_PARAMETRO"));
    /**
     * Constante con el valor de la clave por defecto
     */
    private static final int CLAVE_POR_DEFECT = Integer.parseInt(PARAMETROS.getString("CLAVE_POR_DEFECT"));

    /**
     * <p>
     * Inicializa un objeto {@code UsuarioFacade}</p>.
     */
    public SgrUsuarioDao() {
        super(SgrUsuario.class);
    }

    /**
     * Busca la información de un usuario, junto con su grupo, el listado de
     * roles, el horario de ingreso, el estado del usuario y el estado del grupo
     * al que pertenece el usuario
     *
     * <p>
     * Jose Polo - 12/10/2018</p>
     *
     * @param login el login del usuario
     * @return un objeto SgrUsuario con la informacion del usuario.
     * @throws java.lang.Exception
     */
    public SgrUsuario buscarUsuarioCompleto(String login) throws Exception {
        try {
            Query query = this.getEntityManager().createQuery("SELECT u FROM "
                    + "SgrUsuario u "
                    + "LEFT JOIN FETCH u.idGrupo g "
                    + "LEFT JOIN FETCH u.sgrRolesSistemaList r "
                    + "LEFT JOIN FETCH g.idHorario h "
                    + "LEFT JOIN FETCH g.idEstado ge "
                    + "LEFT JOIN FETCH u.idEstado ue "
                    + "WHERE u.login = :login",
                    SgrUsuario.class);
            query.setParameter("login", login);
            return (SgrUsuario) query.getSingleResult();
        } catch (NoResultException ex) {
            return null;
        } finally {
            if (this.getEntityManager() != null && this.getEntityManager().isOpen()) {
                this.getEntityManager().close();
            }
        }
    }

    /**
     * Busca la informacion basica de un usuario.
     *
     * <p>
     * Jose Polo - 17/10/2018</p>
     *
     * @param login
     * @return
     */
    public SgrUsuario buscarUsuario(String login) {
        try {
            Query query = this.getEntityManager().createQuery("SELECT u FROM "
                    + "SgrUsuario u "
                    + "WHERE u.login = :login",
                    SgrUsuario.class);
            query.setParameter("login", login);
            return (SgrUsuario) query.getSingleResult();
        } catch (NoResultException ex) {
            return null;
        } finally {
            if (this.getEntityManager() != null && this.getEntityManager().isOpen()) {
                this.getEntityManager().close();
            }
        }
    }

    /**
     * Realiza el proceso de cambiar la clave de un usuario.
     *
     * <p>
     * Modificacion:</p>
     * <ul>
     * <li>Se cambia la firma del metodo.</li>
     * <li>Se modifica la tabla para que actualice la tabla SGR_USUARIO.</li>
     * <li>Se añade la validacion de la bandera CambioClave.</li>
     * <li>Se añade una auditoria a través de la tabla SGR_CAMBIO_CLAVE</li>
     * </ul>
     * <p>
     * Jose Polo - 17/10/2018</p>
     *
     * @param usuario objeto SgrUsuario con los datos del usuario a actulizar.
     * @param idUsuarioActualiza el Id del usuario que realiza la actualizacion.
     * @param tipoCambio el tipo de cambio que se realiza el valor se debe tomar
     * de la columna codigo de la tabla SGR_CATALOGO.
     * @return {@code true} si la actualización se realizo de forma exitosa o
     * {@code false} en caso contrario.
     *
     * @throws Exception Si ocurre algún error en la actualización.
     */
    public boolean cambiarClave(SgrUsuario usuario, Long idUsuarioActualiza,
            SgrCatalogo tipoCambio) throws Exception {
        boolean actualizado = false;
        boolean actualizarCambioClave = usuario.getCambioClave() == BanderaEnum.ACTIVO.getValue()
                || tipoCambio.getCodigo().equalsIgnoreCase(RESETEO_CLAVE);
        EntityManager em = this.getEntityManager();
        
        try {

            em.getTransaction().begin();

            Calendar calendario = Calendar.getInstance();
            Date fechaHoy = new Date();

            calendario.setTime(fechaHoy);

            JpaGenericController<Parametro> jpaParametro = new JpaGenericController<>(Parametro.class);
            Parametro vigencia;

            int parametroVigencia;
            if (tipoCambio.getCodigo().equalsIgnoreCase(CAMBIO_CLAVE)) {
                parametroVigencia = VIGENCIA_CLAVE_PARAMETRO;
            } else {
                parametroVigencia = VIGENCIA_CLAVE_RESET_PARAMETRO;
            }

            vigencia = jpaParametro.find(parametroVigencia);
            calendario.add(Calendar.DATE, Integer.parseInt(vigencia.getValor()));
            
            Query q = em.createNativeQuery("UPDATE SGR_USUARIO u "
                    + "SET u.password = :clave, "
                    + "u.FchExpiracionClave = :fechaExpiracionClave, "
                    + "u.FchModificacion = :fechaModificacion, "
                    + "u.IdUsuarioModificacion = :idUsuarioModificacion, "
                    + (actualizarCambioClave ? "u.CambioClave = :cambioClave, " : "")
                    + "u.NroModificaciones = :numeroModificaciones "
                    + "WHERE u.Id = :idUsuario");

            q.setParameter("clave", usuario.getPassword());
            q.setParameter("fechaExpiracionClave", calendario.getTime());
            q.setParameter("fechaModificacion", fechaHoy);
            q.setParameter("idUsuarioModificacion", idUsuarioActualiza);
            q.setParameter("numeroModificaciones", usuario.getNumeroModificaciones() + 1);
            q.setParameter("idUsuario", usuario.getId());

            if (actualizarCambioClave) {
                if(tipoCambio.getCodigo().equalsIgnoreCase(CAMBIO_CLAVE)){
                    q.setParameter("cambioClave", BanderaEnum.INACTIVO.getValue());
                } else {
                    q.setParameter("cambioClave", BanderaEnum.ACTIVO.getValue());
                }
            }
            
            q.executeUpdate();
            
            q.executeUpdate();
            
            q = em.createNativeQuery("INSERT INTO SGR_CAMBIO_CLAVE "
                    + "(FechaCambioClave, IdUsuario, IdUsuarioCambioClave, IdTipoCambio) "
                    + "VALUES (:FechaCambioClave, :IdUsuario, :IdUsuarioCambioClave, :IdTipoCambio)"
            );

            q.setParameter("FechaCambioClave", fechaHoy);
            q.setParameter("IdUsuario", usuario.getId());
            q.setParameter("IdUsuarioCambioClave", idUsuarioActualiza);
            q.setParameter("IdTipoCambio", tipoCambio.getId());

            q.executeUpdate();
            
            em.getTransaction().commit();

            actualizado = true;
        } catch (Exception e) {
            em.getTransaction().rollback();
            Logger.getLogger(SgrUsuarioDao.class.getName()).log(Level.SEVERE, "cambiarClave", e);
            throw new Exception(e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
        return actualizado;
    }

    /**
     * Realiza el proceso de resetear la clave a una lista de usuarios.
     * <p>
     * Cristhian Pinillos - 25/12/2022
     * </p>
     *
     * @param usuariosSeleccionados lista de SgrUsuario con los datos de los usuarios a actulizar.
     * @param idUsuarioActualiza el Id del usuario que realiza la actualizacion.
     * @param tipoCambio el tipo de cambio que se realiza el valor se debe tomar
     * de la columna codigo de la tabla SGR_CATALOGO.
     * @return {@code true} si la actualización se realizo de forma exitosa o
     * {@code false} en caso contrario.
     *
     * @throws Exception Si ocurre algún error en la actualización.
     */
 
    public boolean cambiarClaveVariosUsuarios(List<SgrUsuario> usuariosSeleccionados, Long idUsuarioActualiza,
            SgrCatalogo tipoCambio) throws Exception {
      
        boolean actualizado = false;
        boolean actualizarCambioClave = false ;
      
        EntityManager em = this.getEntityManager();
        
        try {

            Calendar calendario = Calendar.getInstance();
            Date fechaHoy = new Date();

            calendario.setTime(fechaHoy);

            JpaGenericController<Parametro> jpaParametro = new JpaGenericController<>(Parametro.class);
            Parametro vigencia;

            int parametroVigencia;
            if (tipoCambio.getCodigo().equalsIgnoreCase(CAMBIO_CLAVE)) {
                parametroVigencia = VIGENCIA_CLAVE_PARAMETRO;
            } else {
                parametroVigencia = VIGENCIA_CLAVE_RESET_PARAMETRO;
            }

            vigencia = jpaParametro.find(parametroVigencia);
            calendario.add(Calendar.DATE, Integer.parseInt(vigencia.getValor()));
            
            for (SgrUsuario usuario : usuariosSeleccionados) {
            
            em.getTransaction().begin();
            
            actualizarCambioClave = usuario.getCambioClave() == BanderaEnum.ACTIVO.getValue()
                || tipoCambio.getCodigo().equalsIgnoreCase(RESETEO_CLAVE);
                
            Query q = em.createNativeQuery("UPDATE SGR_USUARIO u "
                    + "SET u.password = :clave, "
                    + "u.FchExpiracionClave = :fechaExpiracionClave, "
                    + "u.FchModificacion = :fechaModificacion, "
                    + "u.IdUsuarioModificacion = :idUsuarioModificacion, "
                    + (actualizarCambioClave ? "u.CambioClave = :cambioClave, " : "")
                    + "u.NroModificaciones = :numeroModificaciones "
                    + "WHERE u.Id = :idUsuario");
            
            q.setParameter("clave", usuario.getPassword());
            q.setParameter("fechaExpiracionClave", calendario.getTime());
            q.setParameter("fechaModificacion", fechaHoy);
            q.setParameter("idUsuarioModificacion", idUsuarioActualiza);
            q.setParameter("numeroModificaciones", usuario.getNumeroModificaciones() + 1);
            q.setParameter("idUsuario", usuario.getId());
            
            if (actualizarCambioClave) {
                if(tipoCambio.getCodigo().equalsIgnoreCase(CAMBIO_CLAVE)){
                    q.setParameter("cambioClave", BanderaEnum.INACTIVO.getValue());
                } else {
                    q.setParameter("cambioClave", BanderaEnum.ACTIVO.getValue());
                }
            }
            
            q.executeUpdate();
            
            q = em.createNativeQuery("INSERT INTO SGR_CAMBIO_CLAVE "
                    + "(FechaCambioClave, IdUsuario, IdUsuarioCambioClave, IdTipoCambio) "
                    + "VALUES (:FechaCambioClave, :IdUsuario, :IdUsuarioCambioClave, :IdTipoCambio)"
            );

            q.setParameter("FechaCambioClave", fechaHoy);
            q.setParameter("IdUsuario", usuario.getId());
            q.setParameter("IdUsuarioCambioClave", idUsuarioActualiza);
            q.setParameter("IdTipoCambio", tipoCambio.getId());

            q.executeUpdate();
            
            em.getTransaction().commit();
                
            }
            actualizado = true;
            
        } catch (Exception e) {
            em.getTransaction().rollback();
            Logger.getLogger(SgrUsuarioDao.class.getName()).log(Level.SEVERE, "cambiarClave", e);
            throw new Exception(e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
        
        return actualizado;
    }
    
    /**
     * Metodo que consulta segun los campos campos diligenciados por el usuario 
     * en ConsultadeUsuarios. Obtiene todos los parametros para luego validar 
     * unicamente los diferentes de nulo y añadirlos a la consulta global con 
     * los campos diligenciados por el usuario
     * 
     * <p>sergio.portilla - Fecha de creación: 23/11/2018</p>
     *
     * @param login Parametro que obtiene un login de usuario y lo concatena al filtro de busqueda
     * @param tipoDoc Parametro que obtiene un tipo de documento y lo concatena al filtro de busqueda
     * @param numeroDoc Parametro que obtiene un numero de documento y lo concatena al filtro de busqueda
     * @param nombre Parametro que obtiene un nombre y lo concatena al filtro de busqueda
     * @param grupo Parametro que obtiene un grupo activo y lo concatena al filtro de busqueda
     * @param oficina Parametro que obtiene una oficina y la concatena al filtro de busqueda
     * @param estado Parametro que obtiene un estado de usuario y lo concatena al filtro de busqueda
     * 
     * @return Lista de SgrUsuario obtenidos segun los campos diligenciados para 
     * la consulta 
     */
    public List<SgrUsuario> buscarFiltroUsuario(String login, ClaseDoc tipoDoc, String numeroDoc, String nombre, SgrGrupo grupo, Oficina oficina, SgrCatalogo estado) {
        List<SgrUsuario> usuariosEncontrados = new ArrayList<>();
        EntityManager em = this.getEntityManager();
        StringBuilder sql = new StringBuilder("SELECT f FROM SgrUsuario f WHERE 1=1 ");
        if (login != null && !login.isEmpty()) {
            sql.append("AND login = :login ");
        }if (tipoDoc != null) {
            sql.append("AND idTipoDoc = :tipoDoc ");
        }if (numeroDoc != null && !numeroDoc.isEmpty()) {
            sql.append("AND numeroDocumento = :numeroDoc ");
        }if (nombre != null && !nombre.isEmpty()) {
            sql.append("AND nombre LIKE :nombre ");
        }if (grupo != null) {
            sql.append("AND idGrupo = :grupo ");
        }if (oficina != null) {
            sql.append("AND idOficina = :oficina ");
        }if (estado != null){
                sql.append("AND idEstado = :estado ");
        }
        Query query = em.createQuery(sql.toString());
        if (login != null && !login.isEmpty()) {
            query.setParameter("login", login);
        }if (tipoDoc != null) {
            query.setParameter("tipoDoc", tipoDoc);
        }if (numeroDoc != null && !numeroDoc.isEmpty()) {
            query.setParameter("numeroDoc", numeroDoc);
        }if (nombre != null && !nombre.isEmpty()) {
            query.setParameter("nombre", "%" + nombre + "%");
        }if (grupo != null) {
            query.setParameter("grupo", grupo);
        }if (oficina != null) {
            query.setParameter("oficina", oficina);
        }if (estado != null){
                query.setParameter("estado", estado);
        }
        usuariosEncontrados = query.getResultList();
        return usuariosEncontrados;
    }
    
    /**
     * Metodo que asigna clave encriptada al usuario segun los datos 
     * diligenciados en la tabla SIRCANI_PARAMETROS id 10
     *
     * <p>sergio.portilla - Fecha de creación: 23/11/2018</p>
     * 
     * @return Objeto tipo Parametro que contiene la clave generada por defecto 
     * para los usuarios desde la base de datos
     */
    public Parametro asignarClavePorDefecto() {
        Parametro p = new Parametro();
        int id = CLAVE_POR_DEFECT;
        Query q = this.getEntityManager().createQuery(""
                + "SELECT x FROM Parametro x "
                + "WHERE id = :idclave");
        q.setParameter("idclave", id);
        return (Parametro) q.getSingleResult();
    }
    
    /**
     * Busca la informacion basica de un usuario por medio del documento, si el 
     * usuario cuenta con 2 perfiles de un mismo documento, muestra el ultimo 
     * creado.
     * 
     * <p>sergio.portilla - Fecha de creación: 23/11/2018</p>
     *
     * @param documento
     * 
     * @return Objeto tipo SgrUsuario con documento igual al enviado desde el 
     * parametro.
     */
    public List<SgrUsuario> buscarUsuarioCedula(String documento) {
        try {
            Query query = this.getEntityManager().createQuery("SELECT u FROM "
                    + "SgrUsuario u "
                    + "WHERE u.numeroDocumento = :ndoc ",
                    SgrUsuario.class);
            query.setParameter("ndoc", documento);
            return (List<SgrUsuario>) query.getResultList();
        } catch (NoResultException ex) {
            return null;
        } finally {
            if (this.getEntityManager() != null && this.getEntityManager().isOpen()) {
                this.getEntityManager().close();
            }
        }
    }
    
}
