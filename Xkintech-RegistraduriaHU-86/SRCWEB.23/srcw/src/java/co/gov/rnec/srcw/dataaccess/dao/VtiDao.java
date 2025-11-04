package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceTI;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.SircTI;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import java.util.logging.Level;
import java.util.logging.Logger;

public class VtiDao extends SircGenericController<SircTI> implements IVtiDao {

    /**
     *
     */
    private static final Logger LOG = Logger.getLogger(VtiDao.class.getName());
    private static final long serialVersionUID = 1L;
    private Query q;

    public VtiDao(Oficina oficina, String usuario) {
        super(SircTI.class, oficina, usuario);
    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircTI</li>
     * </ul>
     * <p>José Polo - 2017-11-07.</p>
     * 
     * @param numDocIdentidad
     * @return 
     */
    @Override
    public List<SircTI> buscarporId(String numDocIdentidad) {
        List<SircTI> result = new ArrayList<SircTI>();
        EntityManager em = this.getEntityManager();
        try {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                q = em.createQuery(" SELECT s FROM SircTI s WHERE s.numDocIdentidad = :numDocIdentidad ");
                q.setParameter("numDocIdentidad", numDocIdentidad);
                result = q.getResultList();
            } else {
                result = ConsultarWebServiceTI.buscarNumDocTI(numDocIdentidad);
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return result;
    }
}
