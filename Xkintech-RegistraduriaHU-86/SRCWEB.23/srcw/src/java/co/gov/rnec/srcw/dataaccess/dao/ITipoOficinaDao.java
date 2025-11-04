package co.gov.rnec.srcw.dataaccess.dao;

import java.util.List;

import co.gov.rnec.srcw.model.TipoOficina;

public interface ITipoOficinaDao {

    public List<TipoOficina> buscarTodos();

    /**
     * Trae tipos de oficina por varios códigos de tipo de oficina
     *
     * @param tiposOficina Un <code>String[]</code> con los códigos
     * @return Los <code>TipoOficina</code> correspondientes a los códigos
     * enviados
     */
    public List<TipoOficina> buscarTiposOficinaPorMultiplesTipos(String[] tiposOficina);

}
