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

/**
 *
 * @author Sergio
 */
public interface IMpioDao {

    public List<Mpio> traerMunicipiosPorDepartamento(Depto depto);

    public Mpio traerMunicipioPorCodMpio(Integer codMpio);

    public List<Mpio> traerMunicipiosPorPaisDeptoMpio(Pais pais, Depto depto, Integer mpio);

    public List<Mpio> traerMunicipiosPorCodPaisCodDeptoMpio(Integer codPais, Short codDepto, Integer codMpio);
}
