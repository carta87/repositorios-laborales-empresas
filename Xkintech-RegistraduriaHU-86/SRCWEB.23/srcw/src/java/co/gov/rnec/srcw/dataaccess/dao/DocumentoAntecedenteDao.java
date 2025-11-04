package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.DocumentoAntecedente;
import co.gov.rnec.srcw.utilities.Utilidades;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManager;

/**
 * <p>Implementacion para operaciones en Base de Datos
 * <br>Fecha creación: 09/12/2016</p>
 * 
 * @author Jaime Aguilar
 */
public class DocumentoAntecedenteDao extends JpaGenericController<DocumentoAntecedente> implements IDocumentoAntecedenteDao{
    private static final Logger log = Logger.getLogger(DocumentoAntecedenteDao.class.getName());

    public DocumentoAntecedenteDao() {
        super(DocumentoAntecedente.class);
    }

   
    /**
     * Guardo o Actualiza un Documento Antecedente
     * @param docAntecedente
     * @return 
     */  
    @Override
    public boolean guardarActualizar(DocumentoAntecedente docAntecedente) {
        EntityManager em = this.getEntityManager();
        boolean flag = false;
          try {
            em.getTransaction().begin();
 
            if (docAntecedente.getIdDocAntecedente() != null)
               em.merge(docAntecedente);
            else 
               em.persist(docAntecedente);

            em.getTransaction().commit();
            flag = true;
        } catch (Exception io) {
            flag = false;
            log.log(Level.SEVERE, null, io);

        } finally {
            if (flag == false) {
                em.close();
            } else {
                flag = true;
            }
        }

        return flag;
    }
    
   
    @Override
    public boolean eliminar(int idRcx, String tipoRcx) {
        EntityManager em = this.getEntityManager();
        boolean flag = false;
        DocumentoAntecedente da = getDocVinculado(idRcx, tipoRcx);
        try {
            em.getTransaction().begin();
            em.remove(em.contains(da) ? da : em.merge(da));
            em.getTransaction().commit();
            flag = true;
        } catch (Exception io) {
            flag = false;
            log.log(Level.SEVERE, null, io);
        } finally {
            if (flag == false) {
                em.close();
            } else {
                flag = true;
            }
        }
        return flag;
    }

    @Override
    public List<DocumentoAntecedente> getDocAntecedenteTrasnferido(String tipoRcx, String codOficina, String codTipoAntecedente) {
        log.log(Level.INFO, "tipoRcx = {0}", tipoRcx);
        log.log(Level.INFO, "codOficina = {0}", codOficina);
        log.log(Level.INFO, "codTipoAntecedente = {0}", codTipoAntecedente);
        if(Utilidades.isEmptyOrNullable(codTipoAntecedente))
            return findQuery("DocAnt.findByTipoRcx", new String[]{"tipoRcx"}, tipoRcx);
        else
            return findQuery("DocAnt.findByTipoRcxCodOficTipoAntec", new String[]{"tipoRcx", "codOficina", "codTipoAntecedente"}, tipoRcx, codOficina, codTipoAntecedente);
        
    }
    
    @Override
    public DocumentoAntecedente getDocVinculado(int idRcx, String tipoRcx) {
        log.info("idRcx = "  + idRcx);
        log.info("tipoRcx = "  + tipoRcx);
        return find("DocAnt.findByIdTipoRcx", new String[]{"idRcx", "tipoRcx"}, idRcx, tipoRcx);
    }
    
      
}
