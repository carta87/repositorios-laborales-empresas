/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.cucomunes;

import co.gov.rnec.srcw.dataaccess.dao.OficinaAntiguaDao;
import co.gov.rnec.srcw.dataaccess.dao.OficinaDao;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Oficinaantiguo;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortOrder;

/**
 *
 * @author SIE-DEV
 */
public class OficinaDataModel extends LazyDataModel<Oficina> {
    
    private List<Oficina> datasource;
    private int rowCount;
    private OficinaDao daoOficina;
    private OficinaAntiguaDao oficinaAntiguaDao;
    String[] tiposOficinaRCx;
    
    public OficinaDataModel() {
        
    }
    
    public OficinaDataModel(OficinaDao daoOficina, OficinaAntiguaDao oficinaAntiguaDao, String[] tiposOficina) {
        this.daoOficina = daoOficina;
        this.oficinaAntiguaDao = oficinaAntiguaDao;
        this.tiposOficinaRCx = tiposOficina;
    }

    /**
     * Se encarga de lanzar un mensaje en la pantalla
     *
     * @param tipo El tipo de mensaje a lanzar
     * @param titulo El titulo del mensaje
     * @param mensaje El contenido del mensaje
     */
    public void lanzarMensaje(FacesMessage.Severity tipo, String titulo, String mensaje) {
        FacesMessage msg = new FacesMessage(tipo, titulo, mensaje);
        FacesContext.getCurrentInstance().addMessage(null, msg);
    }

    /**
     * Método que ejecuta el paginado de la datatable
     *
     * @param first
     * @param pageSize
     * @param sortField
     * @param sortOrder
     * @param filters
     * @return El listado de registros a mostrar por página
     */
    @Override
    public List<Oficina> load(int first, int pageSize, String sortField, SortOrder sortOrder, Map<String, String> filters) {
        setPageSize(pageSize);
        if (daoOficina != null) {
            datasource = daoOficina.traerOficinasLazyDataModel(first, pageSize, sortField, sortOrder, filters, tiposOficinaRCx);
        } else {
            datasource = new ArrayList<Oficina>();
            setRowCount(0);
        }
        if (oficinaAntiguaDao != null) {
            List<Oficinaantiguo> antiguas = oficinaAntiguaDao.traerOficinasLazyDataModel(first, pageSize, sortField, sortOrder, filters);
            if (antiguas != null && !antiguas.isEmpty()) {
                for (Oficinaantiguo oa : antiguas) {
                    if (oa.getCodOficinaE() != null) {
                        List<Oficina> nuevasCodigoAntiguas = daoOficina.buscarOficinaPorId(oa.getCodOficinaE());
                        if (nuevasCodigoAntiguas != null && !nuevasCodigoAntiguas.isEmpty()) {
                            datasource.addAll(nuevasCodigoAntiguas);
                        }
                    }
                }
            }
        }
        setRowCount(daoOficina.count(filters) + oficinaAntiguaDao.count(filters));
        return datasource;
    }
    
    @Override
    public Object getRowKey(Oficina oficina) {
        if (oficina.getCodOficina() != null) {
            return oficina.getCodOficina();
        } else {
            return null;
        }
    }
    
    @Override
    public Oficina getRowData(String rowKey) {
        if (datasource == null) {
            return null;
        }
        for (Oficina oficina : datasource) {
            if (oficina.getCodOficina() != null) {
                if (oficina.getCodOficina().equals(rowKey)) {
                    return oficina;
                }
            }
        }
        return null;
    }
    
    @Override
    public void setRowCount(int rowCount) {
        this.rowCount = rowCount;
    }
    
    @Override
    public int getRowCount() {
        return this.rowCount;
    }
    
}
