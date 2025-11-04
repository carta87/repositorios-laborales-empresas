/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.firmahuelladigital;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Firmahuelladigital;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

/**
 * Establecer la firma digital activa para la oficina
 * 
 * <p>Modificación:</p>
 * <ul>
 * <li>Se cambia el tipo del atributo {@link #usuario usuario} a {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}</li>
 * <li>Se añade la constante {@link #TIPO_GRUPO_FIRMA_DIGITAL TIPO_GRUPO_FIRMA_DIGITAL}</li>
 * </ul>
 * <p>José Polo - 29/10/2018</p>
 *
 * @author Leonardo Herrera Rojas
 */
@ManagedBean
@ViewScoped
public class FirmaActivaBean extends AbstractCtrl implements Serializable {

    //usuario conectado
    private SgrUsuario usuario;
    private Oficina oficina;
    private Boolean habilitarGuardar;
    private List<Firmahuelladigital> firmaHuellaLista;
    private Firmahuelladigital firmaHuellaActiva;
    /**
     * Id del registro Firma digital en la tabla SIRCANI.SGR_USUARIO
     */
    private final String TIPO_GRUPO_FIRMA_DIGITAL = PropertyGetter.getConfigProperty("TIPO_GRUPO_FIRMA_DIGITAL");

    /**
     * PostConstructor del Controlador en el cual se inicializan los atributos
     * necesarios para que el controlador funcione correctamente.
     * 
     * <p>
     * Modificacion</p>
     * <ul>
     * <li>La informacion del usuario ahora se obtiene desde la sesion</li>
     * <li>Ahora se valida el perfil y no el grupo</li>
     * </ul>
     *
     * <p>
     * Jose Polo - 29/10/2018</p>
     * 
     */
    @PostConstruct
    public void init() {

        //Obtener información del usuario
        usuario = (SgrUsuario)super.getFromSession("usuario");
        oficina = usuario.getIdOficina();
        String perfil = super.getPerfil(usuario);
        habilitarGuardar = perfil.equals(TIPO_GRUPO_FIRMA_DIGITAL);

        //Presentar las firmas registradas para la oficina
        JpaGenericController<Firmahuelladigital> jpaFirmahuelladigital = new JpaGenericController<Firmahuelladigital>(Firmahuelladigital.class);

        firmaHuellaLista = jpaFirmahuelladigital.findQuery("Firmahuelladigital.findByCodOficina", new String[]{"codOficina"}, oficina.getCodOficina());

        firmaHuellaActiva = jpaFirmahuelladigital.find("Firmahuelladigital.findByActivaCodOficina", new String[]{"codOficina"}, oficina.getCodOficina());

    }

    public void guardar() {
        try {
            if (firmaHuellaActiva == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "firact.error.sinfirma", FacesMessage.SEVERITY_ERROR);
                return;
            }

            //inhabilitar las firmas existentes para la oficina 
            JpaGenericController<Firmahuelladigital> jpaFirmaHuella = new JpaGenericController<Firmahuelladigital>(Firmahuelladigital.class);
            List<Firmahuelladigital> listaFirmaHuella = jpaFirmaHuella.findQuery("Firmahuelladigital.findByCodOficina", new String[]{"codOficina"}, oficina.getCodOficina());
            if (listaFirmaHuella != null) {
                for (Firmahuelladigital firmaHuella : listaFirmaHuella) {
                    firmaHuella.setFechaHoraFinal(new Date());
                    firmaHuella.setFirmaActiva("NO");
                    jpaFirmaHuella.edit(firmaHuella);
                }
            }

            //establecer la firma seleccionada como activa
            firmaHuellaActiva.setFechaHoraFinal(null);
            firmaHuellaActiva.setFirmaActiva("SI");
            jpaFirmaHuella.edit(firmaHuellaActiva);

            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "firact.label.ok", FacesMessage.SEVERITY_INFO);
            init();

            //actualizar la firma 
        } catch (Exception e) {
            Logger.getLogger(FirmaActivaBean.class.getName()).log(Level.SEVERE, null, e);
        }
    }
    
    /**
     * HU-84 Inicio Cambio.
     * Metodo que realiza el cambio de estado, invierte el estado de una firma.
     * 
     * Cristian Pinillos.
     */
    public void cambiarEstadoFirma() {
        try {
        	//INICIO HU-84
            boolean editar=true;
            //FIN HU-84
            JpaGenericController<Firmahuelladigital> jpaFirmaHuella = new JpaGenericController<Firmahuelladigital>(Firmahuelladigital.class);
            if(firmaHuellaActiva == null){
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "firact.label.noEleccion", FacesMessage.SEVERITY_WARN);
                init();
            }else{
                if(firmaHuellaActiva.getFirmaActiva().equals("SI")){
                    firmaHuellaActiva.setFirmaActiva("NO");
                }else{
                	//INICIO HU-84
                    for (Firmahuelladigital firmahuelladigital : firmaHuellaLista) {
                        if(firmahuelladigital.getFirmaActiva().equals("SI")){
                            editar=false;
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "firact.label.firmaActiva", FacesMessage.SEVERITY_WARN);
                            init();
                        }
                    }
                    firmaHuellaActiva.setFirmaActiva("SI");
                }  
                if(editar){
                    jpaFirmaHuella.edit(firmaHuellaActiva);
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "firact.label.cambioEstado", FacesMessage.SEVERITY_INFO);
                    init();
                }
                //FIN HU-84
            }  
        } catch (Exception e) {
            Logger.getLogger(FirmaActivaBean.class.getName()).log(Level.SEVERE, null, e);
        }
    }
    //HU-84 Fin cambio.

    public Boolean getHabilitarGuardar() {
        return habilitarGuardar;
    }

    public void setHabilitarGuardar(Boolean habilitarGuardar) {
        this.habilitarGuardar = habilitarGuardar;
    }

    public List<Firmahuelladigital> getFirmaHuellaLista() {
        return firmaHuellaLista;
    }

    public void setFirmaHuellaLista(List<Firmahuelladigital> firmaHuellaLista) {
        this.firmaHuellaLista = firmaHuellaLista;
    }

    public Firmahuelladigital getFirmaHuellaActiva() {
        return firmaHuellaActiva;
    }

    public void setFirmaHuellaActiva(Firmahuelladigital firmaHuellaActiva) {
        this.firmaHuellaActiva = firmaHuellaActiva;
    }

}
