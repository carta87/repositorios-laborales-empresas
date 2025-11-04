/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.HorarioIngreso;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.Query;

/**
 * Clase DAO para el manejo sobre la tabla HorarioIngreso.
 * 
 * <p>Fecha de creación: 15-11-2018.</p>
 * 
 * @author María Paredes.
 */
public class HorarioIngresoDAO extends JpaGenericController<HorarioIngreso> implements IHorarioIngresoDAO{
    
    @Override
    public List<HorarioIngreso> buscarHorarioIngreso() {
        List<HorarioIngreso> horarios = new ArrayList<>();

        Query buscarHorarios = getEntityManager().createQuery(
                "SELECT h FROM HorarioIngreso h");

        horarios = buscarHorarios.getResultList();

        return horarios;
    }
}
