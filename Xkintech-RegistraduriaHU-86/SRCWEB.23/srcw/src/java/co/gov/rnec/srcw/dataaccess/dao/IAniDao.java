package co.gov.rnec.srcw.dataaccess.dao;

import java.util.List;

import co.gov.rnec.srcw.model.Ani;

public interface IAniDao {

	public Ani buscarporNuipInscrito(Long aniNuip);
	
	public Ani buscarporNuip(Long aniNuip);
	
	public List<Ani> buscarporNuipImplicados(Long aniNuip);

	public Ani buscarAniPorNUIP(Long nuip);

	
}
