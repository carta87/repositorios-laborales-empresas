package co.gov.rnec.srcw.business.dto;

import java.util.Date;
import java.util.List;

import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.TipoOficina;

public class VniprcnDTO {
	
	private String nombre1;
	private String nombre2;
	private String apellido1;
	private String apellido2;
	private Date fechaNacimiento;
	private String sexo;
	private List<SircRCNNip>listVniprcn;
	public String getNombre1() {
		return nombre1;
	}
	public void setNombre1(String nombre1) {
		this.nombre1 = nombre1;
	}
	public String getNombre2() {
		return nombre2;
	}
	public void setNombre2(String nombre2) {
		this.nombre2 = nombre2;
	}
	public String getApellido1() {
		return apellido1;
	}
	public void setApellido1(String apellido1) {
		this.apellido1 = apellido1;
	}
	public String getApellido2() {
		return apellido2;
	}
	public void setApellido2(String apellido2) {
		this.apellido2 = apellido2;
	}
	public Date getFechaNacimiento() {
		return fechaNacimiento;
	}
	public void setFechaNacimiento(Date fechaNacimiento) {
		this.fechaNacimiento = fechaNacimiento;
	}
	public String getSexo() {
		return sexo;
	}
	public void setSexo(String sexo) {
		this.sexo = sexo;
	}
	public List<SircRCNNip> getListVniprcn() {
		return listVniprcn;
	}
	public void setListVniprcn(List<SircRCNNip> listVniprcn) {
		this.listVniprcn = listVniprcn;
	}
	
	
}
