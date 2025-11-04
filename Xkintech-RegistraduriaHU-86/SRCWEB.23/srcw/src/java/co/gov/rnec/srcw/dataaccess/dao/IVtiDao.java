package co.gov.rnec.srcw.dataaccess.dao;

import java.util.List;

import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Oficinaantiguo;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircTI;

public interface IVtiDao {
	
	public List<SircTI> buscarporId(String numDocIdentidad);

	
}
