package co.gov.rnec.srcw.business.beans;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;
import javax.faces.bean.SessionScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;

import co.gov.rnec.srcw.business.dto.OficinaDTO;
import co.gov.rnec.srcw.business.fachadas.FachadaSRCW;
import co.gov.rnec.srcw.business.fachadas.IFachadaSRCW;
import co.gov.rnec.srcw.model.Oficina;
import javax.faces.model.SelectItem;

@ManagedBean(name = "OficinaBeans")
@RequestScoped
@SessionScoped

/*
 * @Modificado MANUEL FERNANDO SOTO REY 29-08-2017 
 *  Se crea variable opcionesOficinas con su respectivo GET y SET
 */
public class OficinaBeans implements Serializable {

    List<OficinaDTO> listOficinas;
    List<OficinaDTO> listTipoOficinas;
    List<Oficina> listOficina;
    SelectItem[] opcionesOficinas;

    public List<OficinaDTO> getListTipoOficinas() {
        ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
        Map<String, Object> sessionMap = externalContext.getSessionMap();
        Oficina o = (Oficina) sessionMap.get("oficina");
        String u = (String) sessionMap.get("login");
        IFachadaSRCW fachada = new FachadaSRCW(o, u);
        listTipoOficinas = fachada.obtenerTiposDeOficinas();

        return listTipoOficinas;
    }

    public void setListTipoOficinas(List<OficinaDTO> listTipoOficinas) {
        this.listTipoOficinas = listTipoOficinas;
    }

    OficinaDTO oficinaDTO;
    Oficina oficina;

    public Oficina getOficina() {
        return oficina;
    }

    public void setOficina(Oficina oficina) {
        this.oficina = oficina;
    }

    public OficinaDTO getOficinaDTO() {
        return oficinaDTO;
    }

    public void setOficinaDTO(OficinaDTO oficinaDTO) {
        this.oficinaDTO = oficinaDTO;
    }

    public OficinaBeans() {
    }

//	public List<Oficina> getListOficina() {
//		IOficinaDao ofi = new OficinaDao();
//		listOficina = ofi.buscarTodos();
//		
//		return listOficina;
//	}
    public List<OficinaDTO> getListOficinas() {
        ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
        Map<String, Object> sessionMap = externalContext.getSessionMap();
        Oficina o = (Oficina) sessionMap.get("oficina");
        String u = (String) sessionMap.get("login");
        IFachadaSRCW fachada = new FachadaSRCW(o, u);
        listOficinas = fachada.obtenerTodos();
        return listOficinas;
    }

    public void setListOficinas(List<OficinaDTO> listOficinas) {
        this.listOficinas = listOficinas;
    }

    /**
     * Presenta la lista de oficinas para filtro de consulta de pantalla
     * admConsultaSeriales.xhtml.
     *
     * @return opcionesOficinas
     */
    public SelectItem[] getListOficinasFiltro() {
        List<OficinaDTO> listadoOficinas = getListOficinas();
        if (listadoOficinas != null) {
            int count = 1;

            opcionesOficinas = new SelectItem[listadoOficinas.size() + 1];
            opcionesOficinas[0] = new SelectItem("", "Seleccione");

            for (OficinaDTO listadoOficina : listadoOficinas) {
                opcionesOficinas[count++] = new SelectItem(listadoOficina.getCodOficina(), listadoOficina.getCodOficina());
            }

        } else {
            opcionesOficinas = new SelectItem[1];
            opcionesOficinas[0] = new SelectItem("", "Seleccione");
        }
        return opcionesOficinas;
    }

    public void setOpcionesOficinas(SelectItem[] opcionesOficinas) {
        this.opcionesOficinas = opcionesOficinas;
    }
}
