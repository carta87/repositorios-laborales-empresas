package co.gov.rnec.srcw.business.manejadores;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import co.gov.rnec.srcw.business.dto.OficinaDTO;
import co.gov.rnec.srcw.dataaccess.dao.IOficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.OficinaDao;
import co.gov.rnec.srcw.model.Oficina;


public class ManejadorOficina implements IManejadorOficina, Serializable{

	
	private static final long serialVersionUID = 11000011L;
	
	@Override
	public List<OficinaDTO> obtenerTodos() {
		IOficinaDao oficinaDAO = new OficinaDao();
		List<OficinaDTO>listOficinaDTO = new ArrayList<OficinaDTO>();;
		List<Oficina>listOficina;
		
		listOficina= oficinaDAO.buscarTodos();
		
		for(Oficina oficina : listOficina){
			OficinaDTO oficinaDTO = new OficinaDTO();
			oficinaDTO.setCodOficina(oficina.getCodOficina()); 
			oficinaDTO.setDescripcion(oficina.getDescripcion()); 
			listOficinaDTO.add(oficinaDTO);
		}
		
		return listOficinaDTO; 
	}

}
