package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.Vigencia;

/**
 * Interfaz implementada en la clase VigenciaDao
 * 
 * <p>sergio.portilla - Fecha de Creación: 23/11/2018</p>
 */
public interface IVigenciaDao {
    
    /**
     * Metodo utilizado para obtener la descripcion de vigencia de
     * usuario ANI para el modulo de administracion de usuarios SRCW
     * 
     * @param vIGId Id del tipo de vigencia del usuario obtenida
     * @return objeto Vigencia para obtener la descripcion
     */
    public Vigencia buscarTipoVigencia(int vIGId);
    
}
