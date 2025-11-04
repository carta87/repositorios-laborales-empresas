package co.gov.rnec.srcw.business.manejadores;

import java.util.List;

import co.gov.rnec.srcw.business.dto.OficinaDTO;
import co.gov.rnec.srcw.model.Rcn;

public interface IManejadorRcn {
	
	public List<OficinaDTO>obtenerTodos();
	public boolean insertar(Rcn rcn);

}
