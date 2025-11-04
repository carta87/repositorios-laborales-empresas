package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.HorarioIngreso;
import java.util.List;

/**
 * Interfaz para la declaración de métodos que ejecutan el manejo sobre la tabla
 * HorarioIngreso.
 *
 * <p>
 * Fecha de creación: 15-11-2018.</p>
 *
 * @author María Paredes.
 */
public interface IHorarioIngresoDAO {

    /**
     * Método encargado de buscar los horarios activos.
     *
     * @return Lista de los horarios
     */
    public List<HorarioIngreso> buscarHorarioIngreso();
}
