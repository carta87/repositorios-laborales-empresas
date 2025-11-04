package co.gov.rnec.srcw.business.manejadores;

import java.util.List;

import co.gov.rnec.srcw.business.dto.OficinaDTO;
import co.gov.rnec.srcw.business.dto.RcnDTO;
import co.gov.rnec.srcw.business.dto.VniprcnDTO;
import co.gov.rnec.srcw.business.dto.VrcnDTO;

public interface IManejadorOficina {
	
	public List<OficinaDTO>obtenerTodos();
	
}
