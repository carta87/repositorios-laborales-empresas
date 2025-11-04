package co.gov.rnec.srcw.dataaccess.dao;

import java.util.List;

import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.ViewLugarNacimiento;

/**
 * Interfaz que expone los metodos a los que se puede acceder
 * del lugar de nacimiento
 * @author Mauricio Tascon
 */
public interface IViewLugarNacimientoDao {

    /**
     * Obtiene una lista de los lugares de nacimiento
     * @return 
     */
    public List<ViewLugarNacimiento> obtenerLugardeNacimiento();

    /**
     * Obtener lugar de nacimiento por municipio
     * @param codPais
     * @param codDepto
     * @param codMpio
     * @return 
     */
    public ViewLugarNacimiento obtenerLugardeNacimientoMpio(Integer codPais, Short codDepto, Integer codMpio);

    /**
     * obtenerLugardeNacimientoCodMpio
     * @param codiPais
     * @param codiDepto
     * @param mupio
     * @return 
     */
    public ViewLugarNacimiento obtenerLugardeNacimientoCodMpio(Integer codiPais, Short codiDepto, Integer mupio);

    /**
     * Rertora una lista con todos los países
     * @return 
     */
    public List<Pais> obtenerPaises();

    /**
     * Obtiene depto por país
     * @param codPais
     * @return 
     */
    public List<ViewLugarNacimiento> obtenerDeptoPorPais(Integer codPais);

    /**
     * Obtener municipio
     * @param codPais
     * @param codDepto
     * @return 
     */
    public List<ViewLugarNacimiento> obtenerMunicipiosPorDepto(Integer codPais, Short codDepto);

    /**
     * obtenerCorregimientosPorMpio
     * @param codMpio
     * @return 
     */
    public List<Correg> obtenerCorregimientosPorMpio(int codMpio);

    /**
     * retorna un país por código de país
     * @param codPais
     * @return 
     */
    Pais consultarPais(Integer codPais);

    /**
     * retorna un mpio por código de mpio
     * @param codMpio
     * @return 
     */
    Mpio consultarMpio(Integer codMpio);

    /**
     * retorna un depto por código de depto
     * @param codDepto
     * @return 
     */
    Depto consultarDepto(Short codDepto);
}
