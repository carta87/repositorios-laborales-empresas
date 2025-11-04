/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Pais;
import java.util.List;
import javax.persistence.EntityManager;

/**
 *
 * @author Sergio
 */
public class MpioDao extends JpaGenericController<Mpio> implements IMpioDao{

    EntityManager em = this.getEntityManager();
    
    public MpioDao() {
        super(Mpio.class);
    }

    /**
     * Encuentra los municipios por Depto
     * @param depto El Depto cuyos municipios se desean consultar
     * @return El listado de municipios del departamento
     */
    @Override
    public List<Mpio> traerMunicipiosPorDepartamento(Depto depto) {
        String namedQuery="Mpio.findByDepto";
        String[]parameterNames={"depto"};
        Object[]parameterValues={depto};
        return findQuery(namedQuery, parameterNames, parameterValues);
    }

    /**
     * Trae un municipio por su código
     * @param idMpio Código del municipio a consultar
     * @return 
     */
    @Override
    public Mpio traerMunicipioPorCodMpio(Integer idMpio) {
        return find(idMpio);
    }
    
    /**
     * Trae un listado de municipios por pais, depto y mpio
     * @param pais
     * @param depto
     * @param mpio
     * @return El listado <code>Mpio</code> encontrado
     */
    @Override
    public List<Mpio> traerMunicipiosPorPaisDeptoMpio(Pais pais, Depto depto,Integer mpio) {
        String namedQuery="Mpio.findByPaisMpioDepto";
        String[]parameterNames={"pais","depto","mpio"};
        Object[]parameterValues={pais.getCodPais(),depto.getCodDepto(),mpio};
        List<Mpio>found=findQuery(namedQuery, parameterNames, parameterValues);
        return found;
    }

    @Override
    public List<Mpio> traerMunicipiosPorCodPaisCodDeptoMpio(Integer codPais, Short codDepto, Integer codMpio) {
        String namedQuery="Mpio.findByPaisMpioDepto";
        String[]parameterNames={"pais","depto","mpio"};
        Object[]parameterValues={codPais,codDepto,codMpio};
        List<Mpio>found=findQuery(namedQuery, parameterNames, parameterValues);
        return found;
    }
    
}
