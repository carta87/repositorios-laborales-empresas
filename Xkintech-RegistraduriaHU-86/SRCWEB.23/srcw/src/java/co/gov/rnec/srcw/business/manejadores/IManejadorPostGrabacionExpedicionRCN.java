package co.gov.rnec.srcw.business.manejadores;

import java.util.Date;
import java.util.List;

import co.gov.rnec.srcw.business.dto.ObservacionesDTO;
import co.gov.rnec.srcw.business.dto.RcnDTO;
import co.gov.rnec.srcw.business.dto.TipoDocRCxDTO;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.ObservacionesRCN;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.ViewLugarNacimiento;
import co.gov.rnec.srcw.model.ViewOficina;

public interface IManejadorPostGrabacionExpedicionRCN {

	public List<ViewOficina> obtenerTodasOficinas();
	
	public List<RcnDTO> obtenerTodosRcn();
	
	public boolean insertarObservacionesRCN(List<ObservacionesRCN> registrosObservacionesRCN);
	
	public List<ObservacionesDTO> obtenerObservaciones(Integer idCampo);

	public List<RcnDTO> buscarPorNAFS(String apellido1, String apellido2, String nombre1, String nombre2, Date fechaN, 
			String codSexo, String codOficina, String estadoRCN, String estdoVRCN, String estadoVNIPRCN);

	public List<ViewLugarNacimiento> obtenerMnpios();
	
	public boolean insertar(Rcn rcn);
	
	public Oficina compararOficinasPorId(String codOficina);
	
	public Oficina obtenerOficinaPorId(String codOficina);
	
	public RcnDTO validarExistenciaDeUnInscrito(String nuip);
	
   public RcnDTO validarExistenciaDeUnInscritoAlfaNumerico(String nuip);
	
	public List<RcnDTO> validarRegistroExpedido(String serial, Date fechaInscripcion, String estado);
	
	public List<TipoDocRCxDTO> buscarTipoDocumentoPadreRCN(String tipoRC,  String codImplicados, String codTipoEventoRCx, boolean aplica);
	
	public List<TipoDocRCxDTO> buscarTipoDocumentoInscritoRCN(String tipoRC,  String codImplicados, String codTipoEventoRCx, boolean aplica);

	public List<TipoDocRCxDTO> buscarTipoDocumentoDeclaranteRCN(String tipoRC,  String codImplicados, String codTipoEventoRCx, boolean aplica);
	
	public List<TipoDocRCxDTO> buscarTipoDocumentoTestigosRCN(String tipoRC,  String codImplicados, String codTipoEventoRCx, boolean aplica);
	
	public RcnDTO buscarImplicadoInscrito(String nuip);
	
	public RcnDTO buscarImplicadoMadre(String nuip, String estado);
	
	public RcnDTO buscarImplicadoPadre(String nuip, String estado);
	
	public List<TipoDocAntecedente> obtenerAntecedentesParaRCN(String tipoRC, String tipoEventoRCx);
	
	public List<Notas>obtenerNotasPorTipoDocAntecedente(String tipoDocAntecedente, String tipoRC, String tipoEventoRCx);
	
	public List<ViewLugarNacimiento>obtenerLugardeNacimiento();
	
	public List<ViewLugarNacimiento> obtenerDeptoPorPais(Integer codiPais);
	
	public List<ViewLugarNacimiento> obtenerMunicipiosPorDepto(Integer codiPais,Short codDepto);
	
	public List<Correg>obtenerCorregimientosPorMpio(int codMpio);
	
	public ObservacionesDTO obtenerObservcionesPorId(Integer codObservacion);
	
	public ObservacionesDTO obtenerCampoPorId(Integer idCampo);
}
