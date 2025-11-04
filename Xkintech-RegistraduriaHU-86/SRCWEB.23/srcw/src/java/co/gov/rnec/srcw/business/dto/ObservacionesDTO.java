package co.gov.rnec.srcw.business.dto;

import java.util.Date;
import java.util.List;

import co.gov.rnec.srcw.model.ObservacionesRCD;
import co.gov.rnec.srcw.model.ObservacionesRCM;
import co.gov.rnec.srcw.model.ObservacionesRCN;

public class ObservacionesDTO {

	private int idObser;
	private Integer codigoObservacion;
	private String descrObservacion;
	private Integer idCampo;
	private String nombreCamposRCX;
	private String comentario;
	private String fechaInscripcion;
	private String serial;
	private String tipoRCX;
	private Boolean asignadaPorSistema;
	private List<ObservacionesRCN>listObservacionesRCN;
	private List<ObservacionesRCM>listObservacionesRCM;
	private List<ObservacionesRCD>listObservacionesRCD;
	
	public ObservacionesDTO(){
		
	}
	
	public int getIdObser() {
		return idObser;
	}
	public void setIdObser(int idObser) {
		this.idObser = idObser;
	}
	public Integer getCodigoObservacion() {
		return codigoObservacion;
	}
	public void setCodigoObservacion(Integer codigoObservacion) {
		this.codigoObservacion = codigoObservacion;
	}
	public String getDescrObservacion() {
		return descrObservacion;
	}
	public void setDescrObservacion(String descrObservacion) {
		this.descrObservacion = descrObservacion;
	}
	public String getNombreCamposRCX() {
		return nombreCamposRCX;
	}
	public void setNombreCamposRCX(String nombreCamposRCX) {
		this.nombreCamposRCX = nombreCamposRCX;
	}
	public Integer getIdCampo() {
		return idCampo;
	}
	public void setIdCampo(Integer idCampo) {
		this.idCampo = idCampo;
	}
	
	public String getComentario() {
		return comentario;
	}
	public void setComentario(String comentario) {
		this.comentario = comentario;
	}
	
	public List<ObservacionesRCN> getListObservacionesRCN() {
		return listObservacionesRCN;
	}
	public List<ObservacionesRCM> getListObservacionesRCM() {
		return listObservacionesRCM;
	}
	public void setListObservacionesRCM(List<ObservacionesRCM> listObservacionesRCM) {
		this.listObservacionesRCM = listObservacionesRCM;
	}
	public List<ObservacionesRCD> getListObservacionesRCD() {
		return listObservacionesRCD;
	}
	public void setListObservacionesRCD(List<ObservacionesRCD> listObservacionesRCD) {
		this.listObservacionesRCD = listObservacionesRCD;
	}
	public void setListObservacionesRCN(List<ObservacionesRCN> listObservacionesRCN) {
		this.listObservacionesRCN = listObservacionesRCN;
	}



	public String getFechaInscripcion() {
		return fechaInscripcion;
	}



	public void setFechaInscripcion(String fechaInscripcion) {
		this.fechaInscripcion = fechaInscripcion;
	}



	public String getSerial() {
		return serial;
	}



	public void setSerial(String serial) {
		this.serial = serial;
	}

	public String getTipoRCX() {
		return tipoRCX;
	}

	public void setTipoRCX(String tipoRCX) {
		this.tipoRCX = tipoRCX;
	}

	public Boolean getAsignadaPorSistema() {
		return asignadaPorSistema;
	}

	public void setAsignadaPorSistema(Boolean asignadaPorSistema) {
		this.asignadaPorSistema = asignadaPorSistema;
	}
	
}