package co.gov.rnec.srcw.business.manejadores;

import java.util.ArrayList;
import java.util.List;



import co.gov.rnec.srcw.business.dto.OficinaDTO;
import co.gov.rnec.srcw.dataaccess.dao.IOficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.ITipoOficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.OficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.TipoOficinaDao;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.TipoOficina;


public class ManejadorTipoOficina implements IManejadorTipoOficina{

	@Override
	public List<OficinaDTO> obtenerTiposDeOficinas() {
		ITipoOficinaDao TipoOficinaDAO = new TipoOficinaDao();
		List<OficinaDTO>listOficinaDTO = new ArrayList<OficinaDTO>();;
		List<TipoOficina>listTipoOficina;
		
		listTipoOficina= TipoOficinaDAO.buscarTodos();
		
		for(TipoOficina Tipooficina : listTipoOficina){
			OficinaDTO oficinaDTO = new OficinaDTO();
			oficinaDTO.setTipoOficina(Tipooficina.getTipoOficina()); 
			oficinaDTO.setTOdescripcion(Tipooficina.getDescripcion()); 
			listOficinaDTO.add(oficinaDTO);
		}
		
		return listOficinaDTO; 
	}

}
