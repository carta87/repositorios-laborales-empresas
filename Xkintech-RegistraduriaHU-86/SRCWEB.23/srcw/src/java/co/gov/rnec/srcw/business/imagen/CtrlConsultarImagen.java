/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.imagen;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ActualizacionesSirc;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.utilities.DateOperations;
import java.util.Date;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.File;
import java.io.FileInputStream;
import java.io.Serializable;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;

/**
 * Habilita el sistema para que el actor consulte imágenes de Registros Civiles
 * expedidos por Inscripción o Reemplazo de Serial
 *
 * <p>
 * Fecha Creación: 19/12/2013.</p>
 *
 * @author Leonardo Herrera Rojas
 */
@ManagedBean
@ViewScoped
public class CtrlConsultarImagen extends AbstractCtrl implements Serializable {

    //Variable para definir el estado del proceso
    private String proceso;
    private Integer tipoRegistro = 0;
    private String descTipo;
    private String serial;
    private Date fechaInscripcion;
    private String rutaCarga;
    private Oficina oficinaUsuario;
    private String lote;
    private Date fechaDig;
    private String imagen;
    private StreamedContent file;

    /**
     * PostConstructor del Controlador en el cual se inicializan los atributos
     * necesarios para que el controlador funcione correctamente.
     */
    @PostConstruct
    public void init() {
        this.oficinaUsuario = (Oficina) super.getFromSession("oficina");
        this.rutaCarga = PropertyGetter.getConfigProperty("RUTA_CARGA_IMAGENES");

        File folder = new File(this.rutaCarga);
        if (folder.exists() == false) {
            this.proceso = "VL-0";
            return;
        }

        this.rutaCarga = this.rutaCarga + "/" + this.oficinaUsuario.getCodOficina();
        folder = new File(this.rutaCarga);
        if (folder.exists() == false) {
            this.proceso = "VL-0";
            return;
        }

        this.proceso = "VL-1";
    }

    /**
     * Validar la información del serial ingresado
     * 
     * <p>Modificacion</p>
     * <p>Se añade una validacion para determinar si el tipo de registro es nulo</p>
     * <p>04/02/2019</p>
     * 
     */
    public void validarSerial() {
        
        if (this.tipoRegistro == null || this.tipoRegistro == 0) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "conimg.error.fatatiporeg", FacesMessage.SEVERITY_ERROR);
            return;
        }

        if (this.serial.equals("")) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "conimg.error.faltaserial", FacesMessage.SEVERITY_ERROR);
            return;
        }

        if (this.fechaInscripcion == null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "conimg.error.faltafecha", FacesMessage.SEVERITY_ERROR);
            return;
        }

        JpaGenericController<ActualizacionesSirc> jpaActualizacionesSirc = new JpaGenericController<ActualizacionesSirc>(ActualizacionesSirc.class);
        JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
        JpaGenericController<Rcm> jpaRcm = new JpaGenericController<Rcm>(Rcm.class);
        JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);

        //RCD
        if (this.tipoRegistro == 1) {
            Rcd rcd = buscarSerialRCD(this.serial, this.fechaInscripcion, new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")), this.oficinaUsuario);
            ActualizacionesSirc actSirc = buscarSerialActualizacionesSirc(this.serial, this.fechaInscripcion, new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")), this.oficinaUsuario.getCodOficina(), "RCD");
            this.descTipo = "RCD";
            if (rcd == null && actSirc == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "conimg.error.sinserial", FacesMessage.SEVERITY_ERROR, this.descTipo, this.serial, DateOperations.getFechaFormateada(this.fechaInscripcion, "dd/MM/yyyy"));
                return;
            }

            if (rcd != null) {
                if (rcd.getImagen() == null) {
                    this.proceso = "VL-2";
                    return;
                } else {
                    this.lote = rcd.getLote();
                    this.fechaDig = rcd.getFechaDigitalizacion();
                    this.imagen = rcd.getImagen();
                    this.proceso = "VL-3";
                    return;
                }
            }

            if (actSirc != null) {
                if (actSirc.getImagen() == null) {
                    this.proceso = "VL-2";
                    return;
                } else {
                    this.lote = actSirc.getLote();
                    this.fechaDig = actSirc.getFechaDigitalizacion();
                    this.imagen = actSirc.getImagen();
                    this.proceso = "VL-3";
                    return;
                }
            }
        }

        //RCM
        if (this.tipoRegistro == 2) {
            Rcm rcm = buscarSerialRCM(this.serial, this.fechaInscripcion, new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")), this.oficinaUsuario);
            ActualizacionesSirc actSirc = buscarSerialActualizacionesSirc(this.serial, this.fechaInscripcion, new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")), this.oficinaUsuario.getCodOficina(), "RCM");
            this.descTipo = "RCM";
            if (rcm == null && actSirc == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "conimg.error.sinserial", FacesMessage.SEVERITY_ERROR, this.descTipo, this.serial, DateOperations.getFechaFormateada(this.fechaInscripcion, "dd/MM/yyyy"));
                return;
            }

            if (rcm != null) {
                if (rcm.getImagen() == null) {
                    this.proceso = "VL-2";
                    return;
                } else {
                    this.lote = rcm.getLote();
                    this.fechaDig = rcm.getFechaDigitalizacion();
                    this.imagen = rcm.getImagen();
                    this.proceso = "VL-3";
                    return;
                }
            }

            if (actSirc != null) {
                if (actSirc.getImagen() == null) {
                    this.proceso = "VL-2";
                    return;
                } else {
                    this.lote = actSirc.getLote();
                    this.fechaDig = actSirc.getFechaDigitalizacion();
                    this.imagen = actSirc.getImagen();
                    this.proceso = "VL-3";
                    return;
                }
            }
        }

        //RCN
        if (this.tipoRegistro == 3) {
            Rcn rcn = buscarSerialRCN(this.serial, this.fechaInscripcion, new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")), this.oficinaUsuario);
            ActualizacionesSirc actSirc = buscarSerialActualizacionesSirc(this.serial, this.fechaInscripcion, new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")), this.oficinaUsuario.getCodOficina(), "RCN");
            this.descTipo = "RCN";
            if (rcn == null && actSirc == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "conimg.error.sinserial", FacesMessage.SEVERITY_ERROR, this.descTipo, this.serial, DateOperations.getFechaFormateada(this.fechaInscripcion, "dd/MM/yyyy"));
                return;
            }

            if (rcn != null) {
                if (rcn.getImagen() == null) {
                    this.proceso = "VL-2";
                    return;
                } else {
                    this.lote = rcn.getLote();
                    this.fechaDig = rcn.getFechaDigitalizacion();
                    this.imagen = rcn.getImagen();
                    this.proceso = "VL-3";
                    return;
                }
            }

            if (actSirc != null) {
                if (actSirc.getImagen() == null) {
                    this.proceso = "VL-2";
                    return;
                } else {
                    this.lote = actSirc.getLote();
                    this.fechaDig = actSirc.getFechaDigitalizacion();
                    this.imagen = actSirc.getImagen();
                    this.proceso = "VL-3";
                    return;
                }
            }
        }

    }

    /*
     * Descargar archivo
     */
    public void descargar() {
        String contentType;
        try {
            contentType = FacesContext.getCurrentInstance().getExternalContext().getMimeType(this.rutaCarga + "/" + this.lote + "_" + DateOperations.getFechaFormateada(this.fechaDig, "yyyyMMdd"));
            this.file = new DefaultStreamedContent(new FileInputStream(this.rutaCarga + "/" + this.lote + "_" + DateOperations.getFechaFormateada(this.fechaDig, "yyyyMMdd") + "/" + this.imagen), contentType, this.imagen);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "conimg.error.descarga", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /*


     /**
     * Valida si existe el serial en la tabla RCD
     *
     * @param serial Número de serial a buscar
     * @param fecha Fecha de inscripción
     * @param estado Estado
     * @param oficina Oficina
     * @return El objeto RCD con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public Rcd buscarSerialRCD(String serial, Date fecha, Estados estado, Oficina oficina) {
        JpaGenericController<Rcd> rcdDao = new JpaGenericController<Rcd>(Rcd.class, JpaGenericController.SRCW);
        String[] params = {"serial", "fechaInscripcion", "estado", "oficina"};
        Rcd rcd = rcdDao.find("Rcd.findBySerialFechaOficinaEstado", params, serial, fecha, estado, oficina);
        return rcd;
    }

    /**
     * Valida si existe el serial en la tabla RCM
     *
     * @param serial Número de serial a buscar
     * @param fecha Fecha de inscripción
     * @param estado Estado del proceso
     * @param oficina Oficina
     * @return El objeto RCM con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public Rcm buscarSerialRCM(String serial, Date fecha, Estados estado, Oficina oficina) {
        JpaGenericController<Rcm> rcmDao = new JpaGenericController<Rcm>(Rcm.class, JpaGenericController.SRCW);
        String[] params = {"serial", "fechaInscripcion", "estado", "oficina"};
        Rcm rcm = rcmDao.find("Rcm.findBySerialFechaOficinaEstado", params, serial, fecha, estado, oficina);
        return rcm;
    }

    /**
     * Valida si existe el serial en la tabla RCN
     *
     * @param serial Número de serial a buscar
     * @param fecha Fecha de inscripción
     * @param estado Estado del proceso
     * @param oficina Oficina
     * @return El objeto RCM con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public Rcn buscarSerialRCN(String serial, Date fecha, Estados estado, Oficina oficina) {
        JpaGenericController<Rcn> rcnDao = new JpaGenericController<Rcn>(Rcn.class, JpaGenericController.SRCW);
        String[] params = {"serial", "fechaInscripcion", "estado", "oficina"};
        Rcn rcn = rcnDao.find("Rcn.findBySerialFechaOficinaEstado", params, serial, fecha, estado, oficina);
        return rcn;
    }

    /**
     * Valida si existe el serial en la tabla actualizacionesSirc
     *
     * @param serial Número del serial a buscar
     * @param fechaInscripcion Fecha de inscripción
     * @return El objeto SIRCRCD con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public ActualizacionesSirc buscarSerialActualizacionesSirc(String serial, Date fechaInscripcion, Estados estado, String oficina, String tipoRC) {
        ActualizacionesSirc actSirc = null;
        JpaGenericController<ActualizacionesSirc> actSircDao = new JpaGenericController<ActualizacionesSirc>(ActualizacionesSirc.class, JpaGenericController.SRCW);
        String[] params = {"serial", "fechaInscripcion", "estado", "oficina", "tiporc"};
        actSirc = actSircDao.find("ActualizacionesSirc.findBySerialFchInsEstadoOficinaTipo", params, getSerialSIRC(serial), fechaInscripcion, estado, oficina, tipoRC);
        return actSirc;
    }

    /**
     * <p>
     * Agrega ceros a la izquierda del serial recibido hasta tener una cantidad
     * de dígitos establecida.</p>
     *
     * @param serial Serial a evaluar.
     *
     * @return serial con ceros a la izquierda.
     */
    private String getSerialSIRC(String serial) {
        String str = "";
        int cantDigitos = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_SERIAL_SIRC"));

        if (serial.length() < cantDigitos) {
            for (int i = 1; i <= (cantDigitos - serial.length()); i++) {
                str += "0";
            }
        }

        return str + serial;
    }

    /**
     * Getter de variable de clase
     */
    public String getProceso() {
        return proceso;
    }

    /**
     * Getter de variable de clase
     */
    public Integer getTipoRegistro() {
        return tipoRegistro;
    }

    /**
     * Getter de variable de clase
     */
    public String getSerial() {
        return serial;
    }

    /**
     * Getter de variable de clase
     */
    public Date getFechaInscripcion() {
        return fechaInscripcion;
    }

    /**
     * Getter de variable de clase
     */
    public String getDescTipo() {
        return descTipo;
    }

    /**
     * Getter de variable de clase
     */
    public StreamedContent getFile() {
        return file;
    }

    /**
     * Setter de variable de clase
     *
     * @param proceso variable de clase
     */
    public void setProceso(String proceso) {
        this.proceso = proceso;
    }

    /**
     * Setter de variable de clase
     *
     * @param tipoRegistro variable de clase
     */
    public void setTipoRegistro(Integer tipoRegistro) {
        this.tipoRegistro = tipoRegistro;
    }

    /**
     * Setter de variable de clase
     *
     * @param Serial variable de clase
     */
    public void setSerial(String Serial) {
        this.serial = Serial;
    }

    /**
     * Setter de variable de clase
     *
     * @param fechaInscripcion variable de clase
     */
    public void setFechaInscripcion(Date fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    /**
     * Setter de variable de clase
     *
     * @param descTipo variable de clase
     */
    public void setDescTipo(String descTipo) {
        this.descTipo = descTipo;
    }

    /**
     * Setter de variable de clase
     *
     * @param file variable de clase
     */
    public void setFile(StreamedContent file) {
        this.file = file;
    }
}
