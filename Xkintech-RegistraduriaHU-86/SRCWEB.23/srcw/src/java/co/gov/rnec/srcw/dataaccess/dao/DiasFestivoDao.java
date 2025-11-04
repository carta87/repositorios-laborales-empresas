/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.Diasfestivo;
import java.util.Date;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.Query;

/**
 * <p>
 * Esta clase proporciona la conexión a la tabla DiasFestivo</p>
 * <p>
 * Comprende métodos que permite solo busquedas en la tabla.</p> 
 * @author CamiloR
 */
public class DiasFestivoDao extends JpaGenericController<Diasfestivo> implements IDiasFestivo {

    EntityManager em = this.getEntityManager();

    public DiasFestivoDao() {
        super(Diasfestivo.class);
    }

    @Override
    public List<Diasfestivo> buscarTodos() {
        Query query = em.createNamedQuery("Diasfestivo.findAll");
        return query.getResultList();
    }

    @Override
    public List<Diasfestivo> buscarTodosAnio(Date dia) {
        String namedQuery = "Diasfestivo.findByDia";
        String[] parameterNames = {"dia"};
        Object[] parameterValues = {dia};
        return findQuery(namedQuery, parameterNames, parameterValues);
    }

    @Override
    public List<Diasfestivo> buscarDiasNoHabiles(Date fechaInicial, Date fechaFinal) {

        String namedQuery = "Diasfestivo.findByDateRange";
        String[] parameterNames = {"fInicial", "fFinal"};
        Object[] parameterValues = {fechaInicial, fechaFinal};
        return findQuery(namedQuery, parameterNames, parameterValues);
    }

    @Override
    public Integer buscarNumDiasNoHabiles(Date fechaInicial, Date fechaFinal) {
        List<Diasfestivo> diasFestivos = buscarDiasNoHabiles(fechaInicial, fechaFinal);
        return diasFestivos.size();
    }
}
