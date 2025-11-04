/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.ParametrizacionSexo;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.Query;
import javax.persistence.TypedQuery;

/**
 * Clase model usada para la parametrización de sexo.
 * <p>
 * Permite controlar las consultas de la parametrización de sexo.
 * </p>
 * <p>Creado por la HU 74</p>
 * @author Kenne Arenas - 2023/04/2023
 */
public class ParametrizacionSexoDAO extends JpaGenericController<ParametrizacionSexo> implements IParametrizacionSexoDAO {

      Query q;
      /**
       * Variable que almacena el tipo de evento.
       */
      private String tipoEvento;
      
      /**
       * Busca todos los sexos en la tabla "ParametrizacionSexo", para mostrarlos en la vista.
       * @return Retorna la lista de Parametrización de Sexos.
       */
      @Override
      public List<ParametrizacionSexo> buscarTodos() throws Exception{
            EntityManager em = this.getEntityManager();
            List<ParametrizacionSexo> parametrizacionSexo = null;
            try {
                  q = em.createQuery(" select ps from ParametrizacionSexo ps ");
                  parametrizacionSexo = q.getResultList();

            } finally {
                  em.close();
            }
            return parametrizacionSexo;
      }

      /**
       * Permite la creación de un nuevo sexo con su correspondiente parametrización.
       * @param codigo Código de Sexo.
       * @param descripcion Descripción de Sexo.
       * @param estado Estado del Sexo.
       * @param evento Tipo de Evento para el que aplica.
       * @param registro Tipo de Registro para el que aplica.
       * @return Retorna el valor verdadero o falso de la consulta.
       */
      @Override
    public boolean crearNuevoParametroSexo(Sexo codigo, boolean estado, TipoEventoRCx evento, String registro) {
        boolean resultado = false;
        EntityManager em = this.getEntityManager();
        EntityTransaction transaction = null;
        
        try {
            transaction = em.getTransaction();
            transaction.begin();

            String consulta = "SELECT COUNT(p) FROM ParametrizacionSexo p WHERE p.codSexo = :codSexo AND p.estado = :estado AND p.tipoEvento = :evento AND p.tipoRegistro = :registro";
            Query query = em.createQuery(consulta);
            query.setParameter("codSexo", codigo);
            query.setParameter("estado", estado);
            query.setParameter("evento", evento);
            query.setParameter("registro", registro);
            Long count = (Long) query.getSingleResult();
            if (count == 0) {
                ParametrizacionSexo entidad = new ParametrizacionSexo();
                                
                entidad.setCodSexo(codigo);
                entidad.setEstado(estado);
                entidad.setTipoEvento(evento);
                entidad.setTipoRegistro(registro);
                em.persist(entidad);
                transaction.commit();
                resultado = true;
            } else {
                transaction.rollback();
            }
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            Logger.getLogger(ParametrizacionSexoDAO.class.getName()).log(Level.SEVERE, null, e);
        } finally {
            if (em != null) {
                em.close();
            }
            return resultado;
        }
    }

      /**
       * Actualiza el estado (Activo, Inactivo) en la vista, en el sexo parametrizacion por tipo de evento y tipo de registro.
       * @param codigo Código de Sexo.
       * @param estado Estado de Sexo.
       * @param descripcion Descripción de Sexo.
       * @param evento Tipo de Evento para el que aplica el Sexo.
       * @param registro Tipo de Registro para el que aplica el sexo.
       */
      @Override
      public void actualizarEstadoParametrizacionSexo(Sexo codigo, boolean estado, TipoEventoRCx evento, String registro) {
            EntityManager em = this.getEntityManager();
            EntityTransaction transaction = null;
            
            try {
                  transaction = em.getTransaction();
                  transaction.begin();

                  String consulta = " UPDATE ParametrizacionSexo ps "
                          + " SET ps.estado = :estado "
                          + " WHERE ps.codSexo = :codSexo "
                          + " AND ps.tipoEvento = :evento "
                          + " AND ps.tipoRegistro = :registro ";

                  Query query = em.createQuery(consulta);
                  query.setParameter("estado", estado);
                  query.setParameter("codSexo", codigo);
                  query.setParameter("evento", evento);
                  query.setParameter("registro", registro);

                  query.executeUpdate();
                  transaction.commit();

            } catch (Exception e) {
                  if (transaction != null) {
                        transaction.rollback();
                  }
                  Logger.getLogger(ParametrizacionSexoDAO.class.getName()).log(Level.SEVERE, null, e);
            } finally {
                  if (em != null) {
                        em.close();
                  }
            }
      }
      /**
       * Busca los sexos según la parametrización.
       * @param evento Tipo de evento para el que aplica el sexo.
       * @param registro Tipo de registro para el que aplica el sexo.
       * @return Retorna la lista de sexos según los filtros diligenciados.
       */
      @Override
    public List<ParametrizacionSexo> listaParametrizacionSexo(String evento, String registro) throws Exception {
        List<ParametrizacionSexo> listaSexosRcdIn = null;
        EntityManager em = this.getEntityManager();
        try {
            TypedQuery<ParametrizacionSexo> query = em.createNamedQuery("ParametrizacionSexo.findByTipoEventoRegistroEstado", ParametrizacionSexo.class);
            query.setParameter("tipoEvento", new TipoEventoRCx(evento));
            query.setParameter("tipoRegistro", registro);
            query.setParameter("estado", true);
            listaSexosRcdIn = query.getResultList();
        } finally {
            em.close();
        }
        //Verificación para que no genere error si la lista es null
        if (listaSexosRcdIn == null) {
            listaSexosRcdIn = new ArrayList<>();
        }
        return listaSexosRcdIn;
    }
    /**
     * Tipo de evento del registro.
     * @return retorna el tipo de evento del registro.
     */  
    public String getTipoEvento() {
        return tipoEvento;
    }
    /**
     * Tipo de evento del registro.
     * @param tipoEvento Obtiene datos tipo String. 
     */
    public void setTipoEvento(String tipoEvento) {
        this.tipoEvento = tipoEvento;
    }
      
}
