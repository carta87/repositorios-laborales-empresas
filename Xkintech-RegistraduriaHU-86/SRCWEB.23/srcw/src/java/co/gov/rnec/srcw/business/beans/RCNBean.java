//package co.gov.rnec.srcw.business.beans;
//
//import java.io.Serializable;
//import java.sql.Timestamp;
//import java.text.SimpleDateFormat;
//import java.util.ArrayList;
//import java.util.Calendar;
//import java.util.Date;
//import java.util.List;
//import java.util.regex.Matcher;
//import java.util.regex.Pattern;
//
//import javax.annotation.PostConstruct;
//import javax.faces.application.FacesMessage;
//import javax.faces.bean.ManagedBean;
//import javax.faces.bean.ManagedProperty;
//import javax.faces.bean.ViewScoped;
//import javax.faces.context.FacesContext;
//import javax.faces.event.ActionEvent;
//
//import org.primefaces.context.RequestContext;
//import org.primefaces.event.TabChangeEvent;
//
////import co.gov.rnec.srcw.business.dto.MadreRcnDTO;
//import co.gov.rnec.srcw.business.dto.ObservacionesDTO;
//import co.gov.rnec.srcw.business.dto.ObservacionrcDTO;
//import co.gov.rnec.srcw.business.dto.OficinaDTO;
////import co.gov.rnec.srcw.business.dto.PadreRcnDTO;
//import co.gov.rnec.srcw.business.dto.PostGrabacionRCNDTO;
//import co.gov.rnec.srcw.business.dto.RcnDTO;
//import co.gov.rnec.srcw.business.dto.TipoDocRCxDTO;
//import co.gov.rnec.srcw.business.fachadas.FachadaSRCW;
//import co.gov.rnec.srcw.business.fachadas.IFachadaSRCW;
//import co.gov.rnec.srcw.business.manejadores.IManejadorPostGrabacionExpedicionRCN;
//import co.gov.rnec.srcw.business.manejadores.ManejadorPostGrabacionExpedicionRCN;
//import co.gov.rnec.srcw.config.PropertyGetter;
//import co.gov.rnec.srcw.dataaccess.dao.AniDao;
//import co.gov.rnec.srcw.dataaccess.dao.IAniDao;
//import co.gov.rnec.srcw.dataaccess.dao.IObservacionesDao;
//import co.gov.rnec.srcw.dataaccess.dao.IOficinaAntiguaDao;
//import co.gov.rnec.srcw.dataaccess.dao.IRcnDao;
////import co.gov.rnec.srcw.dataaccess.dao.IVtiDao;
//import co.gov.rnec.srcw.dataaccess.dao.ObservacionesDao;
//import co.gov.rnec.srcw.dataaccess.dao.OficinaAntiguaDao;
//import co.gov.rnec.srcw.dataaccess.dao.RcnDao;
////import co.gov.rnec.srcw.dataaccess.dao.VtiDao;
//import co.gov.rnec.srcw.datamodel.FechaInvalidaDataModel;
//import co.gov.rnec.srcw.model.Ani;
//import co.gov.rnec.srcw.model.ClaseDoc;
//import co.gov.rnec.srcw.model.Correg;
//import co.gov.rnec.srcw.model.Estados;
//import co.gov.rnec.srcw.model.Observaciones;
//import co.gov.rnec.srcw.model.ObservacionesRCN;
//import co.gov.rnec.srcw.model.Observacionrc;
//import co.gov.rnec.srcw.model.Oficina;
//import co.gov.rnec.srcw.model.Oficinaantiguo;
//import co.gov.rnec.srcw.model.Rcn;
//import co.gov.rnec.srcw.model.Sexo;
//import co.gov.rnec.srcw.model.SircTI;
//import co.gov.rnec.srcw.model.TipoDocRCx;
//import co.gov.rnec.srcw.model.ViewOficina;
//import co.gov.rnec.srcw.serialinterno.SerialInternoBean;
//import co.gov.rnec.srcw.business.beans.ValidacionPestanasException;
//
//
//@ManagedBean(name = "PostGrabacionRCNBeans")
//@ViewScoped
//public class PostGrabacionRCNBeans implements Serializable {
//
//	private static final long serialVersionUID = 11000011L;
//	private Rcn rcn;
//	private OficinaDTO oficinaDTO;
//	private OficinaDTO compararOficinas;
//	private Oficinaantiguo oficinaAntigua;
//	private ObservacionesRCN observacionesRCN;
//	private FacesMessage message;
//	private String nombre1 = null;
//	private String nombre2;
//	private String apellido1;
//	private String apellido2;
//	private Character sex;
//	private String codiOficina;
//	private Date fechaN;
//	private String oficina;
//	private ViewOficina viewOficina;
//	private RcnDTO RcnDTO;
//	private PostGrabacionRCNDTO postGrabacionRCNDTO;
//	private IFachadaSRCW fachada;
//	private IManejadorPostGrabacionExpedicionRCN fachadas;
//	private IOficinaAntiguaDao ofinaAntiguaDao;
//	private IObservacionesDao observacionesDao;
//	private String serial;
//	private int activeSiguiente;
//	private int activeAnterior;
//	private Boolean rendertipoDeclarante;
//	private Boolean renderNumeroDocumentoInscrito;
//	private Boolean verificar;
//	private FechaInvalidaDataModel fechaInscripcion;
//	private Timestamp initDate;
//	private List<RcnDTO> listRcnDTO;
//	private List<RcnDTO> listExpedidoInscrito = null;
//	private List<OficinaDTO> listTipoOficinas;
//	private List<ViewOficina> listTodasOficinas;
//	private List<Oficina> listComparar;
//	private List<RcnDTO> listNAFS;
//	private List<RcnDTO> listNAFSTotal = null;
////	private List<PostGrabacionRCNDTO> listNAFS;
////	private List<PostGrabacionRCNDTO> listNAFSTotal = null;
//	private List<ObservacionesDTO> listObservacionesDTO;
//	private List<ObservacionesDTO> listObservaciones =null;
//	private List<Observaciones> registrosObservaciones = new ArrayList<Observaciones>();
//	private List<ObservacionesDTO> selectListObservaciones;
//	private List<Observaciones> listObservacionesSexo;
//	private ArrayList<Integer> lista;
//	private List<TipoDocRCxDTO> listPadreRCN;
//	private List<TipoDocRCxDTO> listDeclarante;
//	private List<TipoDocRCxDTO> listTestigos;
//	private List<TipoDocRCxDTO> listInscrito;
//	private ObservacionesDTO  observacionesDTO;
//	private ObservacionesDTO valueSelected = null;
//	private List<PadreRcnDTO>listPadre;
//	private List<MadreRcnDTO>listMadre;
//	private Ani anis;
//	private SircTI vti;
//
//	@PostConstruct
//	public void prepararNuevo() {
//		rcn = new Rcn();
//		
//		observacionesDTO = new ObservacionesDTO();
//		// rcn.setCodOficina(new Oficina(viewOficina.getCodOficina()));
//		rcn.setSexo(new Sexo());
//		rcn.setTomo(null);
//		rcn.setFolio(null);
//		rcn.setCorregNacimientoInscrito(new Correg());
//		fachadas = new ManejadorPostGrabacionExpedicionRCN();
//		fachada = new FachadaSRCW();
//		ofinaAntiguaDao = new OficinaAntiguaDao();
//		observacionesRCN = new ObservacionesRCN();
//		rcn.setSerial(serial);
//		activeSiguiente = 0;
//		activeAnterior = 0;
//		
//		listTodasOficinas = fachadas.obtenerTodasOficinas();
//		rcn.setCodOficina(new Oficina());
//		rcn.setClaseDocIdentidadInscrito(new ClaseDoc());
//		rcn.setClaseDocIdentidadMadre(new ClaseDoc());
//		rcn.setClaseDocIdentidadPadre(new ClaseDoc());
//		rcn.setClaseDocIdentidadTestigo1(new ClaseDoc());
//		rcn.setClaseDocIdentidadTestigo2(new ClaseDoc());
//		rcn.setClaseDocIdentidadDeclarante(new ClaseDoc());
//		rcn.setEstadoProceso(new Estados());
//		
//		
//		observacionesDao = new ObservacionesDao();
////		observacionesRCN.setFechaInscripcion(rcn.getFechaInscripcion());
////		observacionesRCN.setSerial(rcn.getSerial());
//
////		if (rcn.getSexo().getCodSexo().equals(PropertyGetter.getConfigProperty("SEXO_VACIO"))) {	
////			observacionesRCN.setCodObservacion(new Observaciones(42));
////		}
////		if (rcn.getFechaInscripcion() == null) {
////			observacionesRCN.setCodObservacion(new Observaciones(42));
////		}
////
////		if (rcn.getClaseDocIdentidadDeclarante().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))) {		
////			observacionesRCN.setCodObservacion(new Observaciones(57));
////		}
////		
////		if(rcn.getFechaInscripcion().before(rcn.getFechaNacimientoInscrito())){
////			observacionesRCN.setCodObservacion(new Observaciones(52));
////		}
//
//	}
//	
//	
//	
//
//	@ManagedProperty(value="#{serialInternoBean}")
//	 private SerialInternoBean serialInternoBean;
//	
//
//	// Validacion de pesta�as Serial
//	public void tabChangeListenerSerial(TabChangeEvent evt) {
//		boolean valido = false;
//
//		switch (activeAnterior) {
//		case 0:
//			if (activeSiguiente > activeAnterior) {
//				valido = (validarCampoRequerido(rcn.getSerial(),
//						"frmNuevo:tvPestanas:idSerial"));
//				validarRegistroExpedido();
//				if (valido) {
//
//					activeAnterior = activeSiguiente;
//				} else {
//					activeSiguiente = activeAnterior;
//
//				}
//				try {
//					validarFechas();
//					if (valido) {
//						mostrarMensajeInformacion("Se han validado los datos correctamente");
//					}
//				} catch (ValidacionPestanasException ex) {
//					mostrarMensajeError(ex.getLocalizedMessage());
//				}
//
//			}
//
//			break;
//
//		case 1:
//			if (activeSiguiente > activeAnterior) {
//				valido = (validarCampoRequerido(
//						rcn.getNumeroDocIdentidadInscrito(),
//						"frmNuevo:tvPestanas:idDocumentRcn"));
//				validarExistenciaDeUnRcn();
//				if (valido) {
//					activeAnterior = activeSiguiente;
//				} else {
//					activeSiguiente = activeAnterior;
//				}
//
//			} else {
//				activeAnterior = activeSiguiente;
//			}
//			break;
//
//		case 2:
//			if (activeSiguiente > activeAnterior) {
//
//				activeAnterior = activeSiguiente;
//
//			} else {
//				activeAnterior = activeSiguiente;
//			}
//			break;
//
//		}
//	}
//
//	public void validarTipodeclarante() {
//		if (rcn.getTipoDeclarante() != null
//				&& rcn.getTipoDeclarante().equals('N')) {
//			rendertipoDeclarante = rcn.getTipoDeclarante().equals('N');
//		} else {
//			rendertipoDeclarante = false;
//		}
//
//	}
//
//	// Validacion de pesta�as Tomo y Folio
//	public void tabChangeListenerTomoYFolio(TabChangeEvent evt) {
//		boolean valido = false;
//
//		String tomo = String.valueOf(rcn.getTomo());
//		String folio = String.valueOf(rcn.getFolio());
//
//		switch (activeAnterior) {
//		case 0:
//			if (activeSiguiente > activeAnterior) {
//				valido = (validarCampoRequerido(tomo,
//						"frmNuevo:tvPestanas:idTomo")
//						&& validarCampoRequerido(folio,
//								"frmNuevo:tvPestanas:idFolio")
//						&& validarCampoRequerido(
//								rcn.getPrimerApellidoInscrito(),
//								"frmNuevo:tvPestanas:idPrimerApellidoI") && validarCampoRequerido(
//						rcn.getPrimerNombreInscrito(),
//						"frmNuevo:tvPestanas:idPrimerNombreI"));
//
//				if (valido) {
//
//					activeAnterior = activeSiguiente;
//				} else {
//					activeSiguiente = activeAnterior;
//
//				}
//				try {
//					validarFechas();
//					if (valido) {
//						mostrarMensajeInformacion("Se han validado los datos correctamente");
//					}
//				} catch (ValidacionPestanasException ex) {
//					mostrarMensajeError(ex.getLocalizedMessage());
//				}
//
//			}
//
//			break;
//
//		case 1:
//			if (activeSiguiente > activeAnterior) {
//
//				activeAnterior = activeSiguiente;
//
//			} else {
//				activeAnterior = activeSiguiente;
//			}
//			break;
//
//		case 2:
//			if (activeSiguiente > activeAnterior) {
//
//				activeAnterior = activeSiguiente;
//
//			} else {
//				activeAnterior = activeSiguiente;
//			}
//			break;
//
//		}
//	}
//
//	public boolean validarCampoRequerido(String campo, String idComponente) {
//		if (campo == null || campo.equals("") || campo.equals("0")) {
//			mostrarMensajeError(idComponente, "Campo requerido");
//			activeSiguiente = activeAnterior;
//			return false;
//		} else {
//			return true;
//		}
//	}
//
//	public void mostrarMensajeError(String mensaje) {
//		FacesContext context = FacesContext.getCurrentInstance();
//		context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
//				"Error", mensaje));
//	}
//
//	public void mostrarMensajeError(String idComponente, String mensaje) {
//		FacesContext context = FacesContext.getCurrentInstance();
//		context.addMessage(idComponente, new FacesMessage(
//				FacesMessage.SEVERITY_ERROR, "Error", mensaje));
//	}
//
//	public void mostrarMensajeError(Exception ex) {
//		FacesContext context = FacesContext.getCurrentInstance();
//		String mensaje = "ERROR DE SISTEMA, LE AGRADECEMOS COPIAR EL SIGUIENTE TEXTO Y "
//				+ "REPORTARLO AL DEPARTAMENTO TÉCNICO:"
//				+ " "
//				+ Calendar.getInstance().getTime()
//				+ "Cause: "
//				+ ex.getCause()
//				+ " Message: " + ex.getLocalizedMessage();
//		context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
//				"Error", mensaje));
//	}
//
//	public void mostrarMensajeInformacion(String mensaje) {
//		FacesContext context = FacesContext.getCurrentInstance();
//		context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
//				"Informacion", mensaje));
//	}
//
//	
//
//	public void insertar() {
//		IRcnDao rcnDao = new RcnDao();
//		boolean respuesta = false;
//		String msg;
//		if(rcnDao.insertar(this.rcn)){
//			msg="Se inserto";
//		}else {
//			msg="no se inserto ";
//		}
//		
//		FacesMessage message = new  FacesMessage(FacesMessage.SEVERITY_INFO, msg, null);
//        FacesContext.getCurrentInstance().addMessage(null, message); 
//	}
//	
//	
//	
//	// Valida si existe un inscrito en rcn por su numero de identidad y estado
//		public void validarExistenciaDeUnRcn() {
//			
//			String claseDocumentoElegida = rcn.getClaseDocIdentidadInscrito().getClaseDoc();
//			String numeroDocumentoAValidar = rcn.getNumeroDocIdentidadInscrito();
//			RcnDTO = new RcnDTO();
//			String estado = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");
//
//			String msg = null;
//			if (rcn != null && rcn.getNumeroDocIdentidadInscrito() != null
//					&& rcn.getNumeroDocIdentidadInscrito().length() > 0) {
//				RcnDTO = fachada.validarExistenciaDeUnRcn(rcn.getNumeroDocIdentidadInscrito(), estado);
//
//				if (RcnDTO != null
//						&& RcnDTO.getNumeroDocIdentidadInscrito() != null) {
//					msg = "Se encuentra un Registro Civil de Nacimiento valido para el inscrito";
//					message = new FacesMessage(FacesMessage.SEVERITY_INFO,
//							"Alerta", msg);
//					// FacesContext.getCurrentInstance().addMessage(null, message);
//					RequestContext.getCurrentInstance()
//							.showMessageInDialog(message);
//					renderNumeroDocumentoInscrito = false;
//
//				}else{
//					validarNumeroDocumentoInscrito(claseDocumentoElegida, numeroDocumentoAValidar);
//					renderNumeroDocumentoInscrito = true;
//				}
//			}
//
//		}
//		
//		
//		/**
//	     * Valida que el numero de documento del inscrito tenga el formato correcto
//	     *
//	     * @param claseDocumentoElegida El codigo de la clase del documento a
//	     * validar (Eje: TI, CC, RC, etc)
//	     * @param numeroDocumentoAValidar El numero de documento a validar
//	     * @return TRUE si el numero de documento es valido, FALSE en caso contrario
//	     * @throws ValidatorException La excepcion que se lanza en caso de que la
//	     * validacion falle
//	     */
//	    public boolean validarNumeroDocumentoInscrito(String claseDocumentoElegida, String numeroDocumentoAValidar) {
//	        boolean numeroDocumentoEsValido = false;
//	        String msg = null;
//	        if (claseDocumentoElegida != null && numeroDocumentoAValidar != null) {
//	            boolean validacion1 = false;
//	            boolean validacion2 = false;
//
//	            if (claseDocumentoElegida.equals("CC")) {
//
//	                //Si la clase de documento elegida es c�dula
//	                if (claseDocumentoElegida.equals("CC")) {
//	                    Pattern patron1y10Digitos = Pattern.compile("^[0-9]{1,10}$");
//	                    Matcher comparador1y10Digitos = patron1y10Digitos.matcher(numeroDocumentoAValidar);
//	                    validacion1 = comparador1y10Digitos.matches();
//	                }
//	                //Si la clase de documento elegida es registro civil o tarjeta de identidad
//	                if (!claseDocumentoElegida.equals("CC")) {
//	                    Pattern patron10y11Digitos = Pattern.compile("^[0-9]{10,11}$");
//	                    Matcher comparador10y11Digitos = patron10y11Digitos.matcher(numeroDocumentoAValidar);
//	                    validacion1 = comparador10y11Digitos.matches();
//	                }
//
//	                if (numeroDocumentoAValidar.length() == 10) {
//	                    //Verificar que los 3 primeros caracteres sean alfanumericos
//	                    String codOficina = numeroDocumentoAValidar.substring(0, 3);
//	                    Pattern patronAlfanumerico = Pattern.compile("^[a-zA-Z0-9]*$");
//	                    Matcher comparadorAlfaNumerico = patronAlfanumerico.matcher(codOficina);
//	                    boolean validacionInterna1 = comparadorAlfaNumerico.matches();
//
//	                    //Verificar que los 7 ultimos caracteres sean un consecutivo
//	                    //mayor que 3000000
//	                    String consecutivo = numeroDocumentoAValidar.substring(3, 10);
//	                    Pattern patronNumerico = Pattern.compile("^[0-9]*$");
//	                    Matcher comparadorNumerico = patronNumerico.matcher(consecutivo);
//	                    boolean validacionInterna2 = false;
//	                    if (comparadorNumerico.matches()) {
//	                        Integer consecutivoInt = Integer.parseInt(consecutivo);
//	                        if (consecutivoInt > 3000000) {
//	                            validacionInterna2 = true;
//	                        }
//	                    }
//	                    validacion2 = validacionInterna1 && validacionInterna2;
//	                }
//	                numeroDocumentoEsValido = validacion1 || validacion2;
//	            }
//	            
//	            if(numeroDocumentoEsValido==false){
//	            	msg = "Numero NUIP o NIP invalido ";
//					message = new FacesMessage(FacesMessage.SEVERITY_INFO,
//							"Alerta", msg);
//					// FacesContext.getCurrentInstance().addMessage(null, message);
//					RequestContext.getCurrentInstance()
//							.showMessageInDialog(message);
//	            }
//	            
//	        }
//	        return numeroDocumentoEsValido;
//	    }
//		
//	
//	
//	
//	 public void validarFechas() throws ValidacionPestanasException {
//			String msg = null;
//
//			if (rcn.getFechaInscripcion() == null) {
//				msg = "La Fecha de Inscripcion esta vacia o no es valida";
//				message = new FacesMessage(FacesMessage.SEVERITY_INFO, "Alerta",
//						msg);
//
//				RequestContext.getCurrentInstance().showMessageInDialog(message);
//
//			}
//		}
//	    
//	    
//	
//	// Valida si la fecha de Nacimiento, es superior a la Actual
//	public void validarFecha() {
//		Date fechaActual = new Date();
//		Date fechaNacimineto = rcn.getFechaNacimientoInscrito();
//		String msg = null;
//
//		if (fechaActual.before(fechaNacimineto)) {
//			msg = "La Fecha es superior a la fecha atual, Cambiela o Continue";
//			message = new FacesMessage(FacesMessage.SEVERITY_INFO, "Alerta",
//					msg);
//
//			// FacesContext.getCurrentInstance().addMessage(null, message);
//			RequestContext.getCurrentInstance().showMessageInDialog(message);
//			observacionesRCN.setCodObservacion(new Observaciones(212));
//
//		}
//	}
//
//	// Valida si la fecha de Inscripcion, es superior a la Actual
//	public void validarFechaInscripcion() {
//		Date fechaActual = new Date();
//		Date fechaInscripcion = rcn.getFechaInscripcion();
//		String msg = null;
//
//		if (fechaActual.before(fechaInscripcion)) {
//			msg = "La Fecha es superior a la fecha atual, Cambiela o Continue";
//			message = new FacesMessage(FacesMessage.SEVERITY_INFO, "Alerta",
//					msg);
//
//			// FacesContext.getCurrentInstance().addMessage(null, message);
//			RequestContext.getCurrentInstance().showMessageInDialog(message);
//			observacionesRCN.setCodObservacion(new Observaciones(212));
//
//		}
//	}
//
//	public void prepararDatosPersonal(ActionEvent actionEvent) {
//		rcn = new Rcn();
//		String msg = null;
//
//		if (rcn.getPrimerNombreInscrito() == null) {
//			msg = "nombre nulo";
//			message = new FacesMessage(FacesMessage.SEVERITY_INFO, "Alerta",
//					msg);
//			// FacesContext.getCurrentInstance().addMessage(null, message);
//			RequestContext.getCurrentInstance().showMessageInDialog(message);
//		}
//
//	}
//
//	// /Metodo para la busqueda de oficinas
//	public List<ViewOficina> completeOficina(String query) {
//		List<ViewOficina> filteredOficina = new ArrayList<ViewOficina>();
//
//		for (int i = 0; i < listTodasOficinas.size(); i++) {
//			viewOficina = listTodasOficinas.get(i);
//
//			if (viewOficina.getDescripcion().toLowerCase().contains(query)) {
//				filteredOficina.add(viewOficina);
//			}
//
//			if (viewOficina.getCodOficina().toLowerCase().contains(query)) {
//				filteredOficina.add(viewOficina);
//			}
//		}
//		return filteredOficina;
//	}
//
//	
//	// Compara si la oficina seleccionada es una oficina antigua y trae la
//	// oficina nueva
//	public void compararOficinasPorId() {
//		String msg = null;
//		compararOficinas = null;
//		listComparar = null;
//		codiOficina = viewOficina.getCodOficina();
//		if (codiOficina != null && codiOficina.length() > 0) {
//			compararOficinas = fachada.compararOficinasPorId(codiOficina);
//			if (compararOficinas != null && !compararOficinas.equals("")) {
//
//				oficinaAntigua = ofinaAntiguaDao
//						.buscarOficinaAntiguaPorIds(codiOficina);
//
//				msg = "La Oficina  " + oficinaAntigua.getDescripcion()
//						+ "  fue cambiada por la oficina "
//						+ compararOficinas.getDescripcion() + ".  ";
//				FacesMessage message = new FacesMessage(
//						FacesMessage.SEVERITY_INFO, "Informacion", msg);
//				RequestContext.getCurrentInstance()
//						.showMessageInDialog(message);
//				// FacesContext.getCurrentInstance().addMessage(null, message);
//			}
//			if(compararOficinas != null && !compararOficinas.equals("")){
//			rcn.getCodOficina().setCodOficina(compararOficinas.getCodOficina()); 
//			}else{
//				rcn.getCodOficina().setCodOficina(codiOficina); 
//			}
//		}
//	}
//
//	// Consulta NAFS
//	public void consultarNAFS() {
//		String sexo = rcn.getSexo().getCodSexo().toString();
//		listNAFS = new ArrayList<RcnDTO>();
//		listNAFSTotal = new ArrayList<RcnDTO>();
//		String estadoRCN = PropertyGetter
//				.getConfigProperty("ESTADO_AUTORIZADO");
//		String estadoVRCN = PropertyGetter.getConfigProperty("ESTADO_VALIDO");
//		String estadoVNIPRCN = PropertyGetter
//				.getConfigProperty("ESTADO_VALIDO");
//
//		nombre1 = rcn.getPrimerNombreInscrito();
//		apellido1 = rcn.getPrimerApellidoInscrito();
//		apellido2 = rcn.getSegundoApellidoInscrito();
//		nombre2 = rcn.getSegundoNombreInscrito();
//		sex = rcn.getSexo().getCodSexo();
//		fechaN = rcn.getFechaNacimientoInscrito();
//
//		if (rcn != null && rcn.getPrimerNombreInscrito() != null
//				&& rcn.getPrimerNombreInscrito().length() > 0) {
//			listNAFS = fachada.buscarPorNAFS(apellido1, apellido2, nombre1,
//					nombre2, fechaN, sex, estadoRCN, estadoVRCN, estadoVNIPRCN);
//		} else {
//			listNAFS = null;
//		}
//
//		listNAFSTotal.addAll(listNAFS);
//
//	}
//
//	
//
//	public void validarRegistroExpedido() {
//		SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
//		String fechaIns = "";
//
//		if (rcn.getFechaInscripcion() != null) {
//			fechaIns = sdf.format(rcn.getFechaInscripcion());
//		}
//
//		listRcnDTO = new ArrayList<RcnDTO>();
//		listExpedidoInscrito = new ArrayList<RcnDTO>();
//
//		try {
//			fechaIns = sdf.format(rcn.getFechaInscripcion());
//		} catch (Exception e) {
//		}
//
//		if (rcn.getSerial() != null && rcn.getFechaInscripcion() != null
//				&& !rcn.getFechaInscripcion().equals("")) {
//
//			listRcnDTO = fachada.validarRegistroExpedido(rcn.getSerial(),
//					rcn.getFechaInscripcion(),
//					PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"));
//
//			if (listRcnDTO != null && listRcnDTO.size() > 0)
//				listExpedidoInscrito.addAll(listRcnDTO);
//
//		}
//
//	}
//	
//	public void verificacion(){
//       IAniDao aniDao = new AniDao();
//       IVtiDao vtiDao = new VtiDao();
//       listPadre = new ArrayList<PadreRcnDTO>();
//       listMadre = new ArrayList<MadreRcnDTO>();
//       
//		
//		if(rcn.getClaseDocIdentidadPadre().getClaseDoc().equals("CC")){
//			Long numeroDocIdentidadPadre = Long.parseLong(rcn.getNumeroDocIdentidadPadre());
//			anis= aniDao.buscarporId(numeroDocIdentidadPadre);
//			 if(anis!=null){
//			rcn.setNumeroDocIdentidadPadre(anis.getANINuip().toString()); 
//			rcn.setPrimerApellidoPadre(anis.getANIApellido1());
//			rcn.setSegundoApellidoPadre(anis.getANIApellido2()); 
//			rcn.setPrimerNombrePadre(anis.getANINombre1()); 
//			rcn.setSegundoNombrePadre(anis.getANINombre2()); 
//			 }
//		}
//		
//        if(rcn.getClaseDocIdentidadMadre().getClaseDoc().equals("CC")){
//        	Long numeroDocIdentidadMadre = Long.parseLong(rcn.getNumDocIdentidadMadre());
//        	anis= aniDao.buscarporId(numeroDocIdentidadMadre); 
//        	 if(anis!=null){
//        	rcn.setNumDocIdentidadMadre(anis.getANINuip().toString()); 
//			rcn.setPrimerApellidoMadre(anis.getANIApellido1());
//			rcn.setSegundoApellidoMadre(anis.getANIApellido2()); 
//			rcn.setPrimerNombreMadre(anis.getANINombre1()); 
//			rcn.setSegundoNombreMadre(anis.getANINombre2()); 
//        	 }
//		}
//        
//         if(rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals("CC")){
//        	 Long numeroDocIdentidadTestigo = Long.parseLong(rcn.getNumDocIdentidadTestigo1());
//        	anis= aniDao.buscarporId(numeroDocIdentidadTestigo);
//        	 if(anis!=null){
//        	 rcn.setNumDocIdentidadTestigo1(anis.getANINuip().toString());
//        	 rcn.setPrimerApellidoTestigo1(anis.getANIApellido1()); 
//        	 rcn.setSegundoApellidoTestigo1(anis.getANIApellido2());
//        	 rcn.setPrimerNombreTestigo1(anis.getANINombre1());
//        	 rcn.setSegundoNombreTestigo1(anis.getANINombre2());
//        	 }
//		}
//         
//         if(rcn.getClaseDocIdentidadDeclarante().getClaseDoc()!=null && rcn.getClaseDocIdentidadDeclarante().getClaseDoc().equals("CC")){
//        	 Long numeroDocIdentidadDeclarante = Long.parseLong(rcn.getNumDocIdentidadDeclarante());
//        	anis= aniDao.buscarporId(numeroDocIdentidadDeclarante);
//        	 if(anis!=null){
//        	 rcn.setNumDocIdentidadDeclarante(anis.getANINuip().toString());
//        	 rcn.setPrimerApellidoDeclarante(anis.getANIApellido1()); 
//        	 rcn.setSegundoApellidoDeclarante(anis.getANIApellido2());
//        	 rcn.setPrimerNombreDeclarante(anis.getANINombre1());
//        	 rcn.setSegundoNombreDeclarante(anis.getANINombre2());
//        	 }
//		}
//         
//         if(rcn.getClaseDocIdentidadPadre().getClaseDoc().equals("TI")){
// 			vti= vtiDao.buscarporId(rcn.getNumeroDocIdentidadPadre());
// 			 if(vti!=null){
// 			rcn.setNumeroDocIdentidadPadre(vti.getNumDocIdentidad()); 
// 			rcn.setPrimerApellidoPadre(vti.getApellido1());
// 			rcn.setSegundoApellidoPadre(vti.getApellido2()); 
// 			rcn.setPrimerNombrePadre(vti.getNombre1()); 
// 			rcn.setSegundoNombrePadre(vti.getNombre2()); 
// 			 }
// 		}
//         
//         if(rcn.getClaseDocIdentidadMadre().getClaseDoc().equals("TI")){
//  			vti= vtiDao.buscarporId(rcn.getNumDocIdentidadMadre());
//  			 if(vti!=null){
//  			rcn.setNumDocIdentidadMadre(vti.getNumDocIdentidad()); 
//  			rcn.setPrimerApellidoMadre(vti.getApellido1());
//  			rcn.setSegundoApellidoMadre(vti.getApellido2()); 
//  			rcn.setPrimerNombreMadre(vti.getNombre1()); 
//  			rcn.setSegundoNombreMadre(vti.getNombre2()); 
//  			 }
//  		}
//         
//         if(rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals("TI")){
//   			vti= vtiDao.buscarporId(rcn.getNumDocIdentidadTestigo1());
//   			 if(vti!=null){
//   			rcn.setNumDocIdentidadTestigo1(vti.getNumDocIdentidad()); 
//   			rcn.setPrimerApellidoTestigo1(vti.getApellido1());
//   			rcn.setSegundoApellidoTestigo1(vti.getApellido2()); 
//   			rcn.setPrimerNombreTestigo1(vti.getNombre1()); 
//   			rcn.setSegundoNombreTestigo1(vti.getNombre2()); 
//   			 }
//   		}
//         
//         
//         if(rcn.getClaseDocIdentidadDeclarante().getClaseDoc()!=null && rcn.getClaseDocIdentidadDeclarante().getClaseDoc().equals("TI")){
//    			vti= vtiDao.buscarporId(rcn.getNumDocIdentidadDeclarante());
//    			 if(vti!=null){
//    			rcn.setNumDocIdentidadDeclarante(vti.getNumDocIdentidad()); 
//    			rcn.setPrimerApellidoDeclarante(vti.getApellido1());
//    			rcn.setSegundoApellidoDeclarante(vti.getApellido2()); 
//    			rcn.setPrimerNombreDeclarante(vti.getNombre1()); 
//    			rcn.setSegundoNombreDeclarante(vti.getNombre2()); 
//    			 }
//    		}
//         
//         
//         
//         verificar=true;
//		
//	}
//	
//	
//	
//	public void obtenerObservaciones(Integer idCampo){
//		listObservaciones = new ArrayList<ObservacionesDTO>();
//		listObservacionesDTO = new ArrayList<ObservacionesDTO>();
//		
//		listObservacionesDTO = fachada.obtenerObservaciones(idCampo);
//		listObservaciones.addAll(listObservacionesDTO);
//	}
//
//
//	public void valideitor() {
//
//		if (rcn.getClaseDocIdentidadInscrito().getClaseDoc().equals("CC")) {
//			String msg = null;
//			msg = "Debe ingresar el numero de la Cedula del Inscrito";
//			message = new FacesMessage(FacesMessage.SEVERITY_INFO, "Alerta",
//					msg);
//			RequestContext.getCurrentInstance().showMessageInDialog(message);
//		}
//
//	}
//
//	
//	public Rcn getRcn() {
//		if (rcn == null) {
//			rcn = new Rcn();
//		}
//		return rcn;
//	}
//
//	public void setRcn(Rcn rcn) {
//		this.rcn = rcn;
//	}
//
//	public List<Oficina> getListComparar() {
//		return listComparar;
//	}
//
//	public void setListComparar(List<Oficina> listComparar) {
//		this.listComparar = listComparar;
//	}
//
//	// public List<ViewOficina> getListOficinas() {
//	// listOficinas = fachada.obtenerTodasOficinas();
//	// return listOficinas;
//	// }
//	//
//	// public List<ViewOficina> getListOficinas() {
//	// listOficinas = fachada.obtenerTodasOficinas();
//	// return listOficinas;
//	// }
//
//	public List<OficinaDTO> getListTipoOficinas() {
//		listTipoOficinas = fachada.obtenerTiposDeOficinas();
//		return listTipoOficinas;
//	}
//
//	public ObservacionesDTO getValueSelected() {
//		return valueSelected;
//	}
//
//	public void setValueSelected(ObservacionesDTO valueSelected) {
//		this.valueSelected = valueSelected;
//	}
//
//	public List<RcnDTO> getListNAFS() {
//		return listNAFS;
//	}
//
//	public List<RcnDTO> getListNAFSTotal() {
//
//		return listNAFSTotal;
//	}
//
//	public void setListNAFSTotal(List<RcnDTO> listNAFSTotal) {
//		this.listNAFSTotal = listNAFSTotal;
//	}
//
//	public List<ViewOficina> getListTodasOficinas() {
//		return listTodasOficinas;
//	}
//
//	public void setListTodasOficinas(List<ViewOficina> listTodasOficinas) {
//		this.listTodasOficinas = listTodasOficinas;
//	}
//
//	public List<ObservacionesDTO> getListObservaciones() {
//		return listObservaciones;
//	}
//
//	public void setListObservaciones(List<ObservacionesDTO> listObservaciones) {
//		this.listObservaciones = listObservaciones;
//	}
//	
//	public List<ObservacionesDTO> getListObservacionesDTO() {
//		return listObservacionesDTO;
//	}
//
//	public void setListObservacionesDTO(List<ObservacionesDTO> listObservacionesDTO) {
//		this.listObservacionesDTO = listObservacionesDTO;
//	}
//
//	
//	
//	
//
//	public List<ObservacionesDTO> getSelectListObservaciones() {
//		return selectListObservaciones;
//	}
//
//	public void setSelectListObservaciones(
//			List<ObservacionesDTO> selectListObservaciones) {
//		this.selectListObservaciones = selectListObservaciones;
//	}
//
//	public void setListObservacionesSexo(
//			List<Observaciones> listObservacionesSexo) {
//		this.listObservacionesSexo = listObservacionesSexo;
//	}
//
//	public List<RcnDTO> getListExpedidoInscrito() {
//		return listExpedidoInscrito;
//	}
//
//	public void setListExpedidoInscrito(List<RcnDTO> listExpedidoInscrito) {
//		this.listExpedidoInscrito = listExpedidoInscrito;
//	}
//
//	public String getOficina() {
//		return oficina;
//
//	}
//
//	public void setOficina(String oficina) {
//		this.oficina = oficina;
//	}
//
//	public Oficinaantiguo getOficinaAntigua() {
//		return oficinaAntigua;
//	}
//
//	public ViewOficina getViewOficina() {
//		return viewOficina;
//	}
//
//	public void setViewOficina(ViewOficina viewOficina) {
//		this.viewOficina = viewOficina;
//	}
//
//	public void setOficinaAntigua(Oficinaantiguo oficinaAntigua) {
//		this.oficinaAntigua = oficinaAntigua;
//	}
//
//	public OficinaDTO getCompararOficinas() {
//		return compararOficinas;
//	}
//
//	public void setCompararOficinas(OficinaDTO compararOficinas) {
//		this.compararOficinas = compararOficinas;
//	}
//
//	public FechaInvalidaDataModel getFechaInscripcion() {
//		return fechaInscripcion;
//	}
//
//	public void setFechaInscripcion(FechaInvalidaDataModel fechaInscripcion) {
//		this.fechaInscripcion = fechaInscripcion;
//	}
//
//	public OficinaDTO getOficinaDTO() {
//		return oficinaDTO;
//	}
//
//	public void setOficinaDTO(OficinaDTO oficinaDTO) {
//		this.oficinaDTO = oficinaDTO;
//	}
//
//	public ObservacionesDTO getObservacionesDTO() {
//		if(observacionesDTO == null){
//			observacionesDTO = new ObservacionesDTO();
//		}
//		return observacionesDTO;
//	}
//
//	public void setObservacionesDTO(ObservacionesDTO observacionesDTO) {
//		this.observacionesDTO = observacionesDTO;
//	}
//
//	public List<TipoDocRCxDTO> getListPadreRCN() {
//		boolean aplica = true;
//
//		listPadreRCN = fachada.buscarTipoDocumentoPadreRCN(PropertyGetter
//				.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"), PropertyGetter
//				.getConfigProperty("IMPLICADO_EL_PADRE"), PropertyGetter
//				.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION"),
//				aplica);
//
//		return listPadreRCN;
//	}
//
//	public void setListPadreRCN(List<TipoDocRCxDTO> listPadreRCN) {
//		this.listPadreRCN = listPadreRCN;
//	}
//
//	public List<TipoDocRCxDTO> getListInscrito() {
//		boolean aplica = true;
//
//		listInscrito = fachada.buscarTipoDocumentoInscritoRCN(PropertyGetter
//				.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"), PropertyGetter
//				.getConfigProperty("IMPLICADO_EL_INSCRITO"), PropertyGetter
//				.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION"),
//				aplica);
//
//		return listInscrito;
//	}
//
//	public List<TipoDocRCxDTO> getListDeclarante() {
//		boolean aplica = true;
//		listDeclarante = fachada
//				.buscarTipoDocumentoDeclaranteRCN(
//						PropertyGetter
//								.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"),
//						PropertyGetter
//								.getConfigProperty("IMPLICADO_EL_DENUNCIANTE"),
//						PropertyGetter
//								.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION"),
//						aplica);
//
//		return listDeclarante;
//	}
//
//	public List<TipoDocRCxDTO> getListTestigos() {
//		boolean aplica = true;
//		listTestigos = fachada.buscarTipoDocumentoTestigosRCN(PropertyGetter
//				.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"), PropertyGetter
//				.getConfigProperty("IMPLICADO_EL_TESTIGO"), PropertyGetter
//				.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION"),
//				aplica);
//
//		return listTestigos;
//	}
//
//	public void setListTestigos(List<TipoDocRCxDTO> listTestigos) {
//		this.listTestigos = listTestigos;
//	}
//
//	public void setListDeclarante(List<TipoDocRCxDTO> listDeclarante) {
//		this.listDeclarante = listDeclarante;
//	}
//
//	public void setListInscrito(List<TipoDocRCxDTO> listInscrito) {
//		this.listInscrito = listInscrito;
//	}
//
//	public ArrayList<Integer> getLista() {
//		return lista;
//	}
//
//	public void setLista(ArrayList<Integer> lista) {
//		this.lista = lista;
//	}
//
//	public Boolean getRendertipoDeclarante() {
//		return rendertipoDeclarante;
//	}
//
//	public void setRendertipoDeclarante(Boolean rendertipoDeclarante) {
//		this.rendertipoDeclarante = rendertipoDeclarante;
//	}
//	
//	public Boolean getRenderNumeroDocumentoInscrito() {
//		return renderNumeroDocumentoInscrito;
//	}
//
//
//	public void setRenderNumeroDocumentoInscrito(
//			Boolean renderNumeroDocumentoInscrito) {
//		this.renderNumeroDocumentoInscrito = renderNumeroDocumentoInscrito;
//	}
//
//	public int getActiveSiguiente() {
//		return activeSiguiente;
//	}
//
//	public void setActiveSiguiente(int activeSiguiente) {
//		this.activeSiguiente = activeSiguiente;
//	}
//
//	public String getSerial() {
//		return serial;
//	}
//
//	public void setSerial(String serial) {
//		this.serial = serial;
//	}
//
//	public PostGrabacionRCNDTO getPostGrabacionRCNDTO() {
//		
//		return postGrabacionRCNDTO;
//	}
//
//	public void setPostGrabacionRCNDTO(PostGrabacionRCNDTO postGrabacionRCNDTO) {
//		this.postGrabacionRCNDTO = postGrabacionRCNDTO;
//	}
//	
//	public Timestamp getInitDate() {
//		return initDate;
//	}
//
//	public void setInitDate(Timestamp initDate) {
//		this.initDate = initDate;
//	}
//	
//	public SerialInternoBean getSerialInternoBean() {
//		return serialInternoBean;
//	}
//
//	public void setSerialInternoBean(SerialInternoBean serialInternoBean) {
//		this.serialInternoBean = serialInternoBean;
//	}
//	
//	public List<PadreRcnDTO> getListPadre() {
//		return listPadre;
//	}
//
//	public void setListPadre(List<PadreRcnDTO> listPadre) {
//		this.listPadre = listPadre;
//	}
//
//	public List<MadreRcnDTO> getListMadre() {
//		return listMadre;
//	}
//
//	public void setListMadre(List<MadreRcnDTO> listMadre) {
//		this.listMadre = listMadre;
//	}
//
//	public Boolean getVerificar() {
//		return verificar;
//	}
//
//	public void setVerificar(Boolean verificar) {
//		this.verificar = verificar;
//	}
//
//	public SircTI getVti() {
//		return vti;
//	}
//
//	public void setVti(SircTI vti) {
//		this.vti = vti;
//	}
//
//
//}


public class RCNBean{
    
}