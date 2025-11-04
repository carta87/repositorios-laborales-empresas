package co.gov.rnec.srcw.dataaccess.dao;

import java.util.List;

import co.gov.rnec.srcw.model.Observaciones;
import co.gov.rnec.srcw.model.ObservacionesRCD;
import co.gov.rnec.srcw.model.ObservacionesRCM;
import co.gov.rnec.srcw.model.ObservacionesRCN;
import co.gov.rnec.srcw.model.Observacionrc;

/**
 *
 * @author Mauricio Tascon
 */
public interface IObservacionesDao {

    /**
     * insertarObservacionesRCN
     * @param observacionesRCN
     * @return 
     */
    public boolean insertarObservacionesRCN(ObservacionesRCN observacionesRCN);

    /**
     * insertar
     * @param observacionrc
     * @return 
     */
    public boolean insertar(Observacionrc observacionrc);

    /**
     * obtenerTodos
     * @return 
     */
    public List<Observaciones> obtenerTodos();

    /**
     * obtenerObservaciones
     * @return 
     */
    public List<Observaciones> obtenerObservaciones();

    /**
     * obtenerObservacionesPorId
     * @param codigoObservacion
     * @return 
     */
    public Observaciones obtenerObservacionesPorId(Integer codigoObservacion);

    /**
     * obtenerObservacionesPorIdRCD
     * @param idRCN
     * @return 
     */
    public List<ObservacionesRCD> obtenerObservacionesPorIdRCD(Integer idRCN);

    /**
     * obtenerObservacionesPorIdRCM
     * @param idRCN
     * @return 
     */
    public List<ObservacionesRCM> obtenerObservacionesPorIdRCM(Integer idRCN);

    /**
     * obtenerObservacionesPorIdRCN
     * @param idRCN
     * @return 
     */
    public List<ObservacionesRCN> obtenerObservacionesPorIdRCN(Integer idRCN);

}
