/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.admin;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.AdministrarGruposDAO;
import co.gov.rnec.srcw.dataaccess.dao.AuditoriaDAO;
import co.gov.rnec.srcw.dataaccess.dao.HorarioIngresoDAO;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.AudColumna;
import co.gov.rnec.srcw.model.AudTabla;
import co.gov.rnec.srcw.model.Auditoria;
import co.gov.rnec.srcw.model.HorarioIngreso;
import co.gov.rnec.srcw.model.sgr.AuditoriaRoles;
import co.gov.rnec.srcw.model.sgr.SgrCatalogo;
import co.gov.rnec.srcw.model.sgr.SgrGrupo;
import co.gov.rnec.srcw.model.sgr.SgrOpcionMenu;
import co.gov.rnec.srcw.model.sgr.SgrRolesSistema;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.IOException;
import java.io.Serializable;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.TreeSet;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import org.primefaces.component.datatable.DataTable;
import org.primefaces.context.RequestContext;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.UnselectEvent;
import java.util.Map;
import org.primefaces.expression.SearchExpressionFacade;

/**
 * Clase encargada de la administración de grupos.
 *
 * <p>
 * Fecha de creación: 16-10-2018.</p>
 *
 * @author María Paredes.
 */
@ManagedBean
@ViewScoped

public class AdministrarGrupos extends AbstractCtrl implements Serializable {

    /*
    Lista de grupos activos.
     */
    private List<SgrGrupo> grupos;

    /*
    Lista de grupos encontrados al consultar.
     */
    private List<SgrGrupo> gruposEncontrados;

    /*
    Grupo seleccionado para consultar.
     */
    private SgrGrupo grupoSeleccionado;

    /*
    Datos completos del grupo seleccionado.
     */
    private SgrGrupo grupoCompleto;

    /*
    Lista completa de los registros de la tabla HorarioIngreso
     */
    private List<HorarioIngreso> horarios;

    /*
    Lista de todos los roles existentes
     */
    private List<SgrRolesSistema> roles;

    /*
    Lista de roles filtrados
     */
    private List<SgrRolesSistema> rolesFiltrados;

    /*
    Todos los roles asignados al grupo seleccionado.
     */
    private String rolesAsignados;

    /*
    Todos los usuarios asociados al grupo seleccionado.
     */
    private String usuariosAsociados;

    /*
    Horario seleccionado del grupo seleccionado.
     */
    private HorarioIngreso hrSeleccionado;

    /*
    Lista de los roles existentes en el sistema.
     */
    private List<SgrRolesSistema> rolesExistentes;

    /*
    Lista de los roles asignados al grupo.
     */
    private List<SgrRolesSistema> rolesSeleccionados = new ArrayList<>();

    /*
    Lista de los roles previamente seleccionados a retirar
     */
    private List<SgrRolesSistema> rolesRetirados = new ArrayList<>();

    /*
    Lista de los grupos a seleccionar
     */
    private List<SgrGrupo> gruposSeleccionados = new ArrayList<>();

    /*
    Lista de los roles seleccionados
     */
    private List<SgrRolesSistema> mostrarRolesSeleccionados = new ArrayList<>();

    /*
    Lista de los grupos previamente seleccionados a retirar
     */
    private List<SgrGrupo> gruposRetirados = new ArrayList<>();

    /*
    Grupo seleccionado a copiar los roles
     */
    private SgrGrupo grupoCopiarRoles;
    private SgrGrupo grupoCopiarRolesS;

    /*
    Lista de los grupos seleccionados.
     */
    private List<SgrGrupo> mostrarGruposRolSelec = new ArrayList<>();

    /*
    Grupo nuevo a guardar
     */
    private SgrGrupo nuevoGrupo;

    /*
    Variable booleana para indicar si un botón está habilitado o no
     */
    private Boolean disabled = true;

    /**
     * Lista de grupos en el sistema disponibles para copiar roles
     */
    List<SgrGrupo> gruposAct = new ArrayList<>();

    /*
    Lista que almacena los roles de grupos repetidos 
     */
    List<SgrRolesSistema> rolesAsociadosT = new ArrayList<>();

    /*
    Lista que almacena la opción de menú de los roles seleccionados
     */
    List<SgrOpcionMenu> opcMenuSel = new ArrayList<>();

    /*
    Set que contiene los roles asociados sin repetirse.
     */
    Set<SgrRolesSistema> rolesAsociadosUnico = new HashSet<>();

    /*Lista que contiene los roles asignados a un grupo en específico
    Para mostrar el detalle al hacer click en la lupa*/
    List<SgrRolesSistema> rolesAsigGrupo;

    boolean exito = false;
    boolean existenUsuarios = false;
    private boolean vistaPrincipal = true;
    private boolean btnConsultarGrupo;
    private boolean btnInsertarGrupo;
    private boolean btnVerDetalleGrupo;
    private boolean btnEditarGrupo;
    private boolean btnSiRegresa;
    private boolean radioCopiarRoles = false;
    private boolean btnActualizar;

    private AdministrarGruposDAO daoGrupos = new AdministrarGruposDAO();
    private AuditoriaDAO daoAuditoria = new AuditoriaDAO();
    private HorarioIngresoDAO daoHorarioI = new HorarioIngresoDAO();

    private static final ResourceBundle rb = ResourceBundle.getBundle(AbstractCtrl.MENSAJES_GLOBALES);

    /**
     * Método que obtiene los grupos activos.
     *
     * @return Lista de grupos activos.
     */
    public List<SgrGrupo> obtenerGrupos() {
        grupos = new ArrayList<>();

        grupos = daoGrupos.buscarGruposActivos();

        return grupos;
    }

    /**
     * Método que obtiene todos los roles existentes.
     *
     * @return Lista de Roles existentes en el sistema.
     */
    public List<SgrRolesSistema> obtenerRoles() {
        roles = new ArrayList<>();

        roles = daoGrupos.buscarRoles();

        return roles;
    }

    /**
     * Método que obtiene los horarios de ingreso del grupo.
     *
     * @return Lista de Horarios de Ingreso existentes en el sistema.
     */
    public List<HorarioIngreso> obtenerHorarios() {
        horarios = new ArrayList<>(daoHorarioI.buscarHorarioIngreso());

        return horarios;
    }

    /**
     * Método que obtiene los nombres de los roles asignados a un grupo.
     *
     * @return Concatenación de los roles asignados.
     */
    public String detalleRoles() {
        rolesAsignados = "";
        List<SgrRolesSistema> x = new ArrayList<>(grupoCompleto.getSgrRolesSistemaList());

        TreeSet<String> set = new TreeSet<>();

        for (int i = 0; i < grupoCompleto.getSgrRolesSistemaList().size(); i++) {
            if (x.get(i).getIdEstado().getCodigo().equals(PropertyGetter.getConfigProperty("SGR_CATALOGO_ESTADO_ROL_ACTIVO"))) {
                set.add(x.get(i).getNombre());
            }
        }

        for (String rol : set) {
            rolesAsignados = rolesAsignados + rol + "\n";
        }

        return rolesAsignados;
    }

    /**
     * Método que obtiene los usuarios asociados a un grupo.
     *
     * @return Concatenación de los usuarios asociados.
     */
    public String detalleUsuarios() {
        usuariosAsociados = "";

        for (SgrUsuario user : grupoCompleto.getSgrUsuarioList()) {
            usuariosAsociados = usuariosAsociados + user.getLogin() + "\n";
        }

        return usuariosAsociados;
    }

    /**
     * Método que se encarga de validar los roles seleccionados para
     * trasladarlos a la tabla Roles Seleccionados.
     *
     * @param rSeleccionados lista de los roles seleccionados
     */
    public void seleccionarRoles(List<SgrRolesSistema> rSeleccionados) {
        if (rSeleccionados == null || rSeleccionados.isEmpty()) {
            rSeleccionados = this.rolesSeleccionados;
        }

        RequestContext c = RequestContext.getCurrentInstance();
        Set<SgrOpcionMenu> opcMenuValida = new HashSet<>();
        Set<SgrRolesSistema> opcMenuInvalida = new HashSet<>();
        List<SgrOpcionMenu> opcMenuRolesMostrados = new ArrayList<>();
        /**
         * Si hay roles previamente seleccionados valido que las opciones de
         * menú no se repitan con los nuevos a asignar.
         */
        if (this.mostrarRolesSeleccionados.size() > 0) {
            /**
             * Obtengo las opciones de menú asociadas.
             */
            for (SgrRolesSistema rol : this.mostrarRolesSeleccionados) {
                opcMenuRolesMostrados.add(rol.getIdOpcionMenu());
            }

            /**
             * Hago la validación.
             */
            for (int i = 0; i < rSeleccionados.size(); i++) {
                if (opcMenuRolesMostrados.contains(rSeleccionados.get(i).getIdOpcionMenu())) {
                    opcMenuInvalida.add(rSeleccionados.get(i));
                } 
//                else if (!this.mostrarRolesSeleccionados.contains(rSeleccionados.get(i)) && !opcMenuInvalida.contains(rSeleccionados.get(i))) {
//                    this.mostrarRolesSeleccionados.add(rSeleccionados.get(i));
//                }
            }
            rSeleccionados.removeAll(opcMenuInvalida);
        }

        /**
         * Valido que los roles a asignar no contengan opciones de menú
         * repetidas.
         */
        for (SgrRolesSistema opcMenuR : rSeleccionados) {
            if (!opcMenuValida.add(opcMenuR.getIdOpcionMenu())) {
                opcMenuInvalida.add(opcMenuR);
            } else {
                if (!this.mostrarRolesSeleccionados.contains(opcMenuR) && !opcMenuInvalida.contains(opcMenuR)) {
                    this.mostrarRolesSeleccionados.add(opcMenuR);
                }
            }
        }
        rSeleccionados.removeAll(opcMenuInvalida);

        /**
         * Se informa los roles que no se pudieron agregar por opción de menú
         * duplicada.
         */
        for (SgrRolesSistema noValido : opcMenuInvalida) {
            /**
             * Si es exactamente el mismo rol, no se muestra el mensaje, ya que
             * no genera conflicto.
             */
            if (!this.mostrarRolesSeleccionados.contains(noValido)) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "admingrupos.mensaje.noSePuedeAgregarRol", FacesMessage.SEVERITY_WARN, noValido.getNombre());
                c.execute("goToTop();");
            }
        }
        roles.removeAll(this.mostrarRolesSeleccionados);
        this.rolesSeleccionados.clear();
        this.rolesRetirados.clear();
        this.gruposRetirados.clear();        
        this.gruposSeleccionados.clear();
        c.execute("PF('tablaRolesDis').clearFilters()");
        c.execute("PF('tablaRolesSeleccionados').clearFilters()");
        updateDatatable(FacesContext.getCurrentInstance().getViewRoot());
    }

    /**
     * Método que se encarga de retirar los roles seleccionados previamente y
     * devolverlos a la tabla de roles.
     *
     * @param retirarRoles lista de roles a retirar.
     */
    public void retirarRoles(List<SgrRolesSistema> retirarRoles) {
        RequestContext c = RequestContext.getCurrentInstance();
        Set<SgrRolesSistema> rolesMostrar = new HashSet<>();

        if (retirarRoles == null || retirarRoles.isEmpty()) {
            retirarRoles = this.rolesRetirados;
        }

        roles.addAll(retirarRoles);
        rolesMostrar.addAll(roles);
        roles.clear();
        roles.addAll(rolesMostrar);
        this.mostrarRolesSeleccionados.removeAll(retirarRoles);
        this.gruposSeleccionados.clear();
        this.gruposSeleccionados.addAll(mostrarGruposRolSelec);
        
        if (this.rolesRetirados.isEmpty() && this.gruposSeleccionados.size() > 0) {
            copiarRolesGrupo(this.gruposSeleccionados);
        }

        this.rolesRetirados.clear();
        this.rolesSeleccionados.clear();
        this.gruposSeleccionados.clear();
        c.execute("PF('tablaRolesDis').clearFilters()");
        c.execute("PF('tablaRolesSeleccionados').clearFilters()");
        updateDatatable(FacesContext.getCurrentInstance().getViewRoot());
    }

    /**
     * Método que obtiene los roles asociados al grupo consultado en los
     * formularios editar e insertar.
     *
     * @param rolesdeGrupo
     */
    public void detalleRolesGrupo(SgrGrupo rolesdeGrupo) {
        if (rolesdeGrupo != null) {
            rolesAsigGrupo = new ArrayList<>();

            rolesAsigGrupo.addAll(rolesdeGrupo.getSgrRolesSistemaList());
        }

    }

    /**
     * Método encargado de transferir los grupos a la tabla de seleccionados.
     * Obtiene los roles de los grupos para copiarlos en la tabla de roles
     * seleccionados.
     * @param gruposSel lista de grupos seleccionados
     */
    public void copiarRolesGrupo(List<SgrGrupo> gruposSel) {
        if (gruposSel == null || gruposSel.isEmpty()) {
            gruposSel = this.gruposSeleccionados;
        } else {
            mostrarGruposRolSelec.clear();
        }

        List<SgrRolesSistema> rolesGrupo = new ArrayList();
        List<SgrRolesSistema> rolesASeleccionar = new ArrayList();

        mostrarGruposRolSelec.addAll(gruposSel);
        gruposAct.removeAll(mostrarGruposRolSelec);

        /**
         * Recorro los grupos seleccionados y obtengos los roles asociados a
         * cada grupo.
         */
        for (int i = 0; i < gruposSel.size(); i++) {
            rolesGrupo.addAll(gruposSel.get(i).getSgrRolesSistemaList());
            for (int j = 0; j < rolesGrupo.size(); j++) {
                if (rolesGrupo.get(j).getIdEstado().getCodigo().equals(PropertyGetter.getConfigProperty("SGR_CATALOGO_ESTADO_ROL_ACTIVO"))) {
                    rolesASeleccionar.add(rolesGrupo.get(j));
                }
            }
            rolesGrupo.clear();
        }

        seleccionarRoles(rolesASeleccionar);

        this.gruposSeleccionados.clear();
        this.gruposRetirados.clear();
        RequestContext c = RequestContext.getCurrentInstance();

        c.execute("PF('gruposDis').clearFilters();");
        c.execute("PF('tablaGruposSelect').clearFilters();");
        c.execute("PF('tablaRolesDis').clearFilters();");
        c.execute("PF('tablaRolesSeleccionados').clearFilters();");
        updateDatatable(FacesContext.getCurrentInstance().getViewRoot());
    }

    /**
     * Método encargado de transferir los grupos previamente seleccionados de
     * vuelta a la tabla de grupos.
     *
     */
    public void devolverGrupos() {
        gruposAct.addAll(this.gruposRetirados);
        mostrarGruposRolSelec.removeAll(this.gruposRetirados);
        this.gruposSeleccionados.removeAll(this.gruposRetirados);
        List<SgrRolesSistema> rolesADevolver = new ArrayList<>();

        // Recorro los grupos a retirar y obtengos los roles asociados a cada grupo.
        for (int i = 0; i < this.gruposRetirados.size(); i++) {
            for (SgrRolesSistema rolesATransferir : this.gruposRetirados.get(i).getSgrRolesSistemaList()) {
                rolesADevolver.add(rolesATransferir);
            }
        }
        retirarRoles(rolesADevolver);
        this.gruposRetirados.clear();
        RequestContext c = RequestContext.getCurrentInstance();
        c.execute("PF('gruposDis').clearFilters();");
        c.execute("PF('tablaGruposSelect').clearFilters();");
        c.execute("PF('tablaRolesDis').clearFilters();");
        c.execute("PF('tablaRolesSeleccionados').clearFilters();");
        updateDatatable(FacesContext.getCurrentInstance().getViewRoot());
    }

    /**
     * Método que devuelve los roles a la tabla "Roles Seleccionados" asignados
     * a los grupos que fueron seleccionados
     */
    public void devolverRolesDeGrupos(List<SgrGrupo> gruposARetirar) {
        if (!gruposARetirar.isEmpty()) {
            List<SgrRolesSistema> rolesADevolver = new ArrayList<>();

            // Recorro los grupos a retirar y obtengos los roles asociados a cada grupo.
            for (int i = 0; i < gruposARetirar.size(); i++) {
                for (SgrRolesSistema rolesATransferir : gruposARetirar.get(i).getSgrRolesSistemaList()) {
                    rolesADevolver.add(rolesATransferir);
                }
            }

            Set<SgrRolesSistema> rolesSeleccionados = new HashSet<>();

            rolesSeleccionados.addAll(this.mostrarRolesSeleccionados);

            for (SgrRolesSistema rolesExistentes : rolesADevolver) {
                if (!rolesSeleccionados.add(rolesExistentes)) {
                    rolesAsociadosT.remove(rolesExistentes);
                }
            }

            rolesAsociadosUnico.clear();
            rolesAsociadosUnico.addAll(rolesAsociadosT);
            this.mostrarRolesSeleccionados.clear();
            this.mostrarRolesSeleccionados.addAll(rolesAsociadosUnico);
            if (!rolesADevolver.isEmpty() && grupoSeleccionado != null
                    && !this.mostrarRolesSeleccionados.containsAll(grupoSeleccionado.getSgrRolesSistemaList())) {
                this.mostrarRolesSeleccionados.addAll(grupoSeleccionado.getSgrRolesSistemaList());
            }

            Set<SgrRolesSistema> rolesU = new HashSet<>();
            rolesU.addAll(roles);
            rolesU.addAll(rolesADevolver);

            roles.clear();
            roles.addAll(rolesU);

            rolesADevolver.clear();
            if (!mostrarGruposRolSelec.isEmpty()) {
                RequestContext c = RequestContext.getCurrentInstance();
                c.execute("PF('gruposDis').clearFilters();");
                c.execute("PF('tablaGruposSelect').clearFilters();");
                c.execute("PF('tablaRolesDis').clearFilters();");
                c.execute("PF('tablaRolesSeleccionados').clearFilters();");
                updateDatatable(FacesContext.getCurrentInstance().getViewRoot());
            }
        }
    }

    /**
     * Método que muestra el mensaje de alerta cuando el nombre del grupo a
     * insertar ya existe en la base de datos.
     */
    public boolean validaExisteGrupo() {
        boolean existeGrupo = false;
        final Collator instance = Collator.getInstance();
        instance.setStrength(Collator.NO_DECOMPOSITION);

        for (SgrGrupo verificar : obtenerGrupos()) {
            if (verificar.getNombre().equalsIgnoreCase(this.nuevoGrupo.getNombre().trim())) {
                existeGrupo = true;
                break;
            } else if (instance.compare(verificar.getNombre(), this.nuevoGrupo.getNombre().trim()) == 0) {
                existeGrupo = true;
                break;
            }
        }

        if (existeGrupo) {
            FacesContext context = FacesContext.getCurrentInstance();
            FacesContext.getCurrentInstance().addMessage(
                    "messages",
                    new FacesMessage(FacesMessage.SEVERITY_WARN,
                            (rb.getString("admingrupos.mensaje.grupoExiste")),
                            ""));

            UIComponent forComponent = SearchExpressionFacade.resolveComponent(
                    context,
                    UIComponent.getCurrentComponent(context),
                    "nuevoGrupo"
            );
            String clientId = forComponent.getClientId();
            RequestContext.getCurrentInstance().execute("PrimeFaces.focus('" + clientId + "');");
        }
        return existeGrupo;
    }

    /**
     * Muestra el popup con severidad informacion
     *
     * @param detail Detalle del error a mostrar
     */
    public void showInfoMessage(String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage("advertencias",
                new FacesMessage(FacesMessage.SEVERITY_ERROR, summary, detail));
    }

    /**
     * Método que se encarga de limpiar los datos que se hayan generado al
     * activar la opción de copiar roles de grupo.
     */
    public void limpiarTablas() {
        gruposAct.addAll(this.mostrarGruposRolSelec);
        devolverRolesDeGrupos(this.mostrarGruposRolSelec);
        this.mostrarGruposRolSelec.clear();

        RequestContext c = RequestContext.getCurrentInstance();

        c.execute("PF('gruposDis').clearFilters();");
        c.execute("PF('tablaGruposSelect').clearFilters();");
        c.execute("PF('tablaRolesDis').clearFilters();");
        c.execute("PF('tablaRolesSeleccionados').clearFilters();");
        updateDatatable(FacesContext.getCurrentInstance().getViewRoot());

    }

    /**
     * Método para actualizar las tablas.
     *
     * @param root
     */
    public void updateDatatable(UIComponent root) {
        if (root != null) {
            if (root instanceof DataTable) {
                RequestContext.getCurrentInstance().update(root.getClientId());
            } else {
                for (UIComponent c : root.getChildren()) {
                    this.updateDatatable(c);
                }
            }
        }
    }

    /**
     * Método que se ejecuta al accionar el botón "Consultar" en el formulario
     * administrarGrupos.xhtml
     */
    public void listenerBtnConsultarGrupo() {
        gruposEncontrados = new ArrayList<>();

        obtenerRoles();
        obtenerHorarios();

        if (grupoSeleccionado != null && grupoSeleccionado.getId() != null
                && grupoSeleccionado.getId() > 0) {
            grupoSeleccionado = daoGrupos.buscarGrupoCompleto(grupoSeleccionado.getId());

            gruposEncontrados.add(grupoSeleccionado);
            grupoCompleto = daoGrupos.buscarGrupoCompleto(grupoSeleccionado.getId());

            // Se eliminan los roles inactivos del listado de roles asociados.
            List<SgrRolesSistema> x = new ArrayList<>(grupoSeleccionado.getSgrRolesSistemaList());

            for (int i = 0; i < x.size(); i++) {
                if (!x.get(i).getIdEstado().getCodigo().equals(PropertyGetter.getConfigProperty("SGR_CATALOGO_ESTADO_ROL_ACTIVO"))) {
                    grupoSeleccionado.getSgrRolesSistemaList().remove(x.get(i));
                }
            }

        } else {
            gruposEncontrados = daoGrupos.buscarGruposActivosCompletos();

            Map<Long, SgrGrupo> mapa = new HashMap<>();

            for (SgrGrupo g : gruposEncontrados) {
                if (!mapa.containsKey(g.getId())) {
                    mapa.put(g.getId(), g);
                }
            }

            gruposEncontrados = new ArrayList<>(mapa.values());

            // Se eliminan los roles inactivos del listado de roles asociados.
            for (SgrGrupo grupo : gruposEncontrados) {
                List<SgrRolesSistema> x = new ArrayList<>(grupo.getSgrRolesSistemaList());

                for (int i = 0; i < x.size(); i++) {
                    if (!x.get(i).getIdEstado().getCodigo().equals(PropertyGetter.getConfigProperty("SGR_CATALOGO_ESTADO_ROL_ACTIVO"))) {
                        grupo.getSgrRolesSistemaList().remove(x.get(i));
                    }
                }
            }

        }

        btnConsultarGrupo = true;
    }

    /**
     * Método que se ejecuta al accionar el botón "Insertar" en el formulario
     * administrarGrupos.xhtml
     */
    public void listenerBtnInsertarGrupo() {
        this.rolesSeleccionados.clear();
        this.rolesRetirados.clear();
        this.gruposSeleccionados.clear();
        RequestContext c = RequestContext.getCurrentInstance();
        c.execute("PF('tablaRolesDis').unselectAllRows();");
        c.execute("PF('tablaRolesDis').clearFilters();");
        c.execute("PF('tablaRolesSeleccionados').unselectAllRows();");
        c.execute("PF('tablaRolesSeleccionados').clearFilters();");
        updateDatatable(FacesContext.getCurrentInstance().getViewRoot());
        
        obtenerGrupos();
        obtenerRoles();

        nuevoGrupo = new SgrGrupo();
        grupoSeleccionado = null;
        gruposAct.clear();
        gruposAct.addAll(grupos);

        this.mostrarRolesSeleccionados.clear();
        rolesAsociadosT.clear();
        this.mostrarGruposRolSelec.clear();
        rolesAsociadosUnico.clear();

        hrSeleccionado = null;
        btnConsultarGrupo = false;
        vistaPrincipal = false;
        btnInsertarGrupo = true;
        radioCopiarRoles = false;
    }

    /**
     * Método que se ejecuta al accionar el botón "Ver Detalle" en el formulario
     * consultarGrupos.xhtml
     */
    public void listenerBtnVerDetalleGrupo() throws Exception {
        // Limpio variables

        gruposAct.clear();
        mostrarGruposRolSelec.clear();
        mostrarRolesSeleccionados.clear();
        opcMenuSel.clear();
        rolesAsociadosT.clear();

        vistaPrincipal = false;
        btnEditarGrupo = false;
        btnVerDetalleGrupo = true;

    }

    /**
     * Método que se ejecuta al accionar el botón "Regresar" en el formulario
     * consultaDetalle.xhtml
     */
    public void listenerBtnRegresar() {
        if (btnInsertarGrupo) {
            nuevoGrupo = null;
        }

        if (btnEditarGrupo) {
            btnConsultarGrupo = false;
        }

        vistaPrincipal = true;
        btnVerDetalleGrupo = false;
        btnInsertarGrupo = false;
        btnEditarGrupo = false;
    }

    /**
     * Método que se ejecuta cuando el usuario selecciona "Sí" en el mensaje de
     * regresar para el formulario editarGrupos.xhtml
     */
    public void listenerBtnSiRegresa() {
        vistaPrincipal = true;
        btnEditarGrupo = false;
        btnConsultarGrupo = false;
        radioCopiarRoles = false;

        // Limpio variables
        gruposAct.clear();
        grupoSeleccionado = null;
        mostrarGruposRolSelec.clear();
        mostrarRolesSeleccionados.clear();
        opcMenuSel.clear();
        rolesAsociadosT.clear();
    }

    /**
     * Método que se ejecuta al accionar el botón "Cancelar" en el formulario
     * consultaDetalle.xhtml
     */
    public void listenerBtnCancelar() {
        try {
            FacesContext.getCurrentInstance().getExternalContext().redirect("main.jsp");

        } catch (IOException ex) {
            Logger.getLogger(AdministrarGrupos.class
                    .getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Método que se ejecuta al accionar el botón "Editar" del formulario
     * consultaDetalle.xhtml
     */
    public void listenerBtnEditarGrupo() {
        this.rolesSeleccionados.clear();
        this.rolesRetirados.clear();
        this.gruposSeleccionados.clear();
        this.gruposRetirados.clear();
        RequestContext c = RequestContext.getCurrentInstance();
        c.execute("PF('tablaRolesDis').clearFilters();");
        c.execute("PF('tablaRolesSeleccionados').clearFilters();");
        updateDatatable(FacesContext.getCurrentInstance().getViewRoot());
        obtenerGrupos();
        obtenerRoles();
        hrSeleccionado = grupoCompleto.getIdHorario();

        // Se llena la lista de los grupos activos disponibles para copiar los roles
        gruposAct.addAll(grupos);

        if (gruposEncontrados.size() == 1) {
            gruposAct.removeAll(gruposEncontrados);
        } else {
            gruposAct.remove(grupoCompleto);
            grupoSeleccionado = new SgrGrupo(grupoCompleto.getId());
            grupoSeleccionado.setCodigo(grupoCompleto.getCodigo());
            grupoSeleccionado.setNombre(grupoCompleto.getNombre());
            grupoSeleccionado.setDescripcion(grupoCompleto.getDescripcion());
            grupoSeleccionado.setFechaCreacion(grupoCompleto.getFechaCreacion());
            grupoSeleccionado.setFechaModificacion(grupoCompleto.getFechaModificacion());
            grupoSeleccionado.setNumeroModificaciones(grupoCompleto.getNumeroModificaciones());
            grupoSeleccionado.setIdEstado(grupoCompleto.getIdEstado());
            grupoSeleccionado.setIdUsuarioCreacion(grupoCompleto.getIdUsuarioCreacion());
            grupoSeleccionado.setIdUsuarioModificacion(grupoCompleto.getIdUsuarioModificacion());
            grupoSeleccionado.setIdHorario(grupoCompleto.getIdHorario());
            grupoSeleccionado.setSgrRolesSistemaList(grupoCompleto.getSgrRolesSistemaList());
            grupoSeleccionado.setSgrUsuarioList(grupoCompleto.getSgrUsuarioList());
            grupoSeleccionado.setAuditoriaRolesCollection(grupoCompleto.getAuditoriaRolesCollection());

        }

        // Se llena la lista de los roles del grupo seleccionado a editar
        List<SgrRolesSistema> rolesGrupoE = new ArrayList<>(grupoCompleto.getSgrRolesSistemaList());

        for (int i = 0; i < grupoCompleto.getSgrRolesSistemaList().size(); i++) {
            if (rolesGrupoE.get(i).getIdEstado().getCodigo().equals(PropertyGetter.getConfigProperty("SGR_CATALOGO_ESTADO_ROL_ACTIVO"))) {
                this.mostrarRolesSeleccionados.add(rolesGrupoE.get(i));
            }
        }
        // De la lista de los roles, se eliminan los roles que ya estan asociados al grupo
        roles.removeAll(this.mostrarRolesSeleccionados);

        btnActualizar = false;
        btnVerDetalleGrupo = false;
        btnEditarGrupo = true;
    }

    /**
     * Método que realiza la validación de los campos en el formulario
     * editarGrupos.xhtml.
     */
    public void validaEditarGrupos() {
        RequestContext c = RequestContext.getCurrentInstance();

        if (grupoSeleccionado.getDescripcion().equalsIgnoreCase(grupoCompleto.getDescripcion())
                && hrSeleccionado.equals(grupoCompleto.getIdHorario())
                && !grupoCompleto.getSgrRolesSistemaList().isEmpty()
                && mostrarRolesSeleccionados.size() == grupoCompleto.getSgrRolesSistemaList().size()
                && mostrarRolesSeleccionados.containsAll(grupoCompleto.getSgrRolesSistemaList())) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "admingrupos.mensaje.noHayCambios", FacesMessage.SEVERITY_WARN, grupoSeleccionado.getNombre());
            c.execute("goToTop();");

        } else if (mostrarRolesSeleccionados.isEmpty()) {
            showInfoMessage(rb.getString("admingrupos.mensaje.noSeleccionoRol"), "");
            c.execute("goToTop();");
        } else {
            Set<SgrRolesSistema> nuevosRoles = new HashSet<>(mostrarRolesSeleccionados);

            String existeGrupoConRoles = buscarGrupoRoles(nuevosRoles, grupoSeleccionado);

            if (existeGrupoConRoles.equals("")) {
                c.execute("PF('actualizarGrupoConfirma').show();");
            } else {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "admingrupos.mensaje.existeGrupoMismosRoles", FacesMessage.SEVERITY_WARN, existeGrupoConRoles);
                c.execute("goToTop();");
            }
        }
    }

    /**
     * Método que se ejecuta al accionar el botón "Actualizar" del formulario
     * editarGrupos.xhtml
     *
     */
    public void listenerBtnActualizarGrupo() throws Exception {
        btnActualizar = true;

        SgrUsuario user;
        Set<SgrRolesSistema> nuevosRoles = new HashSet<>(mostrarRolesSeleccionados);

        String id = (String) super.getFromSession("login");
        user = daoGrupos.buscarUsuario(id);

        // Llenar la tabla de auditoria
        if (!grupoSeleccionado.getDescripcion().equalsIgnoreCase(grupoCompleto.getDescripcion())) {
            daoAuditoria.generarAuditoria(
                    new Auditoria(
                            new Date(),
                            user,
                            new AudTabla(new Long(PropertyGetter.getConfigProperty("TABLA_SGR_GRUPO"))),
                            new AudColumna(new Long(PropertyGetter.getConfigProperty("AUD_COLUMNA_DESCRIPCION"))),
                            grupoCompleto.getDescripcion(),
                            grupoSeleccionado.getDescripcion())
            );
            grupoCompleto.setDescripcion(grupoSeleccionado.getDescripcion());
        }

        if (!hrSeleccionado.equals(grupoCompleto.getIdHorario())) {
            daoAuditoria.generarAuditoria(
                    new Auditoria(
                            new Date(),
                            user,
                            new AudTabla(new Long(PropertyGetter.getConfigProperty("TABLA_SGR_GRUPO"))),
                            new AudColumna(new Long(PropertyGetter.getConfigProperty("AUD_COLUMNA_ID_HORARIO"))),
                            grupoCompleto.getIdHorario().getHOICodigo().toString(),
                            hrSeleccionado.getHOICodigo().toString())
            );
            grupoCompleto.setIdHorario(hrSeleccionado);

        }

        // Verifica los roles que se han eliminado
        for (SgrRolesSistema rolesN : nuevosRoles) {
            if (!grupoCompleto.getSgrRolesSistemaList().contains(rolesN)) {
                JpaGenericController catalogoDAO = new JpaGenericController(SgrCatalogo.class
                );
                HashMap parametros = new HashMap();
                parametros.put("codigo", PropertyGetter.getConfigProperty("AUDITORIA_ROLES_AGREGADO"));
                daoAuditoria.generarAuditoriaRoles(
                        new AuditoriaRoles(
                                new Date(),
                                user,
                                grupoCompleto,
                                rolesN,
                                (SgrCatalogo) catalogoDAO.find("SgrCatalogo.findByCodigo", parametros))
                );

            }
        }

        // Verifica los roles que se añadieron
        for (SgrRolesSistema rolNuevo : grupoCompleto.getSgrRolesSistemaList()) {
            if (!nuevosRoles.contains(rolNuevo)) {
                JpaGenericController catalogoDAO = new JpaGenericController(SgrCatalogo.class
                );
                HashMap parametros = new HashMap();
                parametros.put("codigo", PropertyGetter.getConfigProperty("AUDITORIA_ROLES_ELIMINADO"));
                daoAuditoria.generarAuditoriaRoles(
                        new AuditoriaRoles(
                                new Date(),
                                user,
                                grupoCompleto,
                                rolNuevo,
                                (SgrCatalogo) catalogoDAO.find("SgrCatalogo.findByCodigo", parametros))
                );

            }

        }

        grupoCompleto.setSgrRolesSistemaList(nuevosRoles);
        grupoCompleto.setIdUsuarioModificacion(user);
        grupoCompleto.setNumeroModificaciones(grupoCompleto.getNumeroModificaciones() + new Long(PropertyGetter.getConfigProperty("NRO_MOD")));
        for (SgrUsuario x : grupoCompleto.getSgrUsuarioList()) {
            x.setSgrRolesSistemaList(new ArrayList<SgrRolesSistema>(grupoCompleto.getSgrRolesSistemaList()));
        }

        exito = daoGrupos.editarGrupo(grupoCompleto);
        if (exito) {
            RequestContext c = RequestContext.getCurrentInstance();
            c.execute("PF('actualizarGrupoConfirma').hide();");

            c.execute("PF('dlgActualizacionExitosa').show();");
        }
    }

    /**
     * Método que se ejecuta al accionar el botón "Guardar" del formulario
     * insertarGrupo.xhtml
     *
     * @throws Exception
     */
    public void listenerBtGuardarNuevoGrupo() throws Exception {
        if (hrSeleccionado == null) {
            FacesContext.getCurrentInstance().addMessage(
                    "messages",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            rb.getString("admingrupos.mensaje.noSeleccionoHorario"),
                            ""));
            exito = false;
        } else if (mostrarRolesSeleccionados.isEmpty()) {
            FacesContext.getCurrentInstance().addMessage(
                    "messages",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            rb.getString("admingrupos.mensaje.noSeleccionoRol"),
                            ""));
            exito = false;
        } else if (nuevoGrupo.getNombre().trim().equals("")) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "admingrupos.mensaje.faltaNGrupo", FacesMessage.SEVERITY_WARN);

            FacesContext context = FacesContext.getCurrentInstance();

            UIComponent forComponent = SearchExpressionFacade.resolveComponent(
                    context,
                    UIComponent.getCurrentComponent(context),
                    "nuevoGrupo"
            );
            String clientId = forComponent.getClientId();
            RequestContext.getCurrentInstance().execute("PrimeFaces.focus('" + clientId + "');");

            exito = false;
        } else if (validaExisteGrupo()) {
            exito = false;
        } else {
            Set<SgrRolesSistema> nuevosRoles = new HashSet<>(mostrarRolesSeleccionados);

            String existeGrupoConRoles = buscarGrupoRoles(nuevosRoles, null);

            if (existeGrupoConRoles.equals("")) {
                SgrUsuario user;
                String id = (String) super.getFromSession("login");
                user = daoGrupos.buscarUsuario(id);

                nuevoGrupo.setIdUsuarioCreacion(user);
                nuevoGrupo.setIdHorario(hrSeleccionado);

                JpaGenericController catalogoDAO = new JpaGenericController(SgrCatalogo.class
                );
                HashMap parametros = new HashMap();
                parametros.put("codigo", PropertyGetter.getConfigProperty("SGR_CATALOGO_ESTADO_GRUPO_ACTIVO"));

                nuevoGrupo.setIdUsuarioModificacion(user);
                nuevoGrupo.setIdEstado((SgrCatalogo) catalogoDAO.find("SgrCatalogo.findByCodigo", parametros));
                nuevoGrupo.setNumeroModificaciones(0);
                nuevoGrupo.setSgrRolesSistemaList(nuevosRoles);
                nuevoGrupo.setNombre(nuevoGrupo.getNombre().trim());
                daoGrupos.guardarNuevoGrupo(nuevoGrupo);

                exito = true;
            } else {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "admingrupos.mensaje.existeGrupoMismosRoles", FacesMessage.SEVERITY_WARN, existeGrupoConRoles);
                exito = false;
            }

            if (exito) {
                RequestContext rc = RequestContext.getCurrentInstance();
                rc.execute("PF('dlgCreacionExitosa').show();");
            }
        }
    }

    /**
     * Método que se ejecuta al accionar el botón "Eliminar" del formulario
     * editarGrupo.xhtml
     */
    public void listenerBtnEliminarGrupo() throws Exception {
        if (!existenUsuarios) {
            SgrUsuario user;

            String id = (String) super.getFromSession("login");
            user = daoGrupos.buscarUsuario(id);

            JpaGenericController catalogoDAO = new JpaGenericController(SgrCatalogo.class
            );
            HashMap parametros = new HashMap();
            parametros.put("codigo", PropertyGetter.getConfigProperty("SGR_CATALOGO_ESTADO_GRUPO_ELIMINADO"));

            grupoCompleto.setSgrRolesSistemaList(null);
            grupoCompleto.setIdUsuarioModificacion(user);
            grupoCompleto.setNumeroModificaciones(grupoCompleto.getNumeroModificaciones() + new Long(PropertyGetter.getConfigProperty("NRO_MOD")));
            grupoCompleto.setIdEstado((SgrCatalogo) catalogoDAO.find("SgrCatalogo.findByCodigo", parametros));

            exito = daoGrupos.eliminarGrupo(grupoCompleto);
        }

        if (exito) {
            RequestContext c = RequestContext.getCurrentInstance();
            c.execute("PF('dlgEliminacionExitosa').show();");
        }
    }

    /**
     * Método que valida la existencia de usuarios activos asociados a un grupo
     */
    public boolean validaUsuariosActivos() throws Exception {
        existenUsuarios = false;

        if (!grupoCompleto.getSgrUsuarioList().isEmpty()) {
            JpaGenericController catalogoDAO = new JpaGenericController(SgrCatalogo.class
            );
            HashMap parametros = new HashMap();
            parametros.put("codigo", PropertyGetter.getConfigProperty("SGR_CATALOGO_ESTADO_USUARIO_ACTIVO"));
            for (SgrUsuario usuario : grupoCompleto.getSgrUsuarioList()) {
                if (usuario.getIdEstado().equals((SgrCatalogo) catalogoDAO.find("SgrCatalogo.findByCodigo", parametros))) {
                    FacesContext.getCurrentInstance().addMessage(
                            "validaciones",
                            new FacesMessage(FacesMessage.SEVERITY_ERROR,
                                    rb.getString("admingrupos.mensaje.falloEliminar"),
                                    ""));
                    existenUsuarios = true;
                    break;
                }
            }
        }

        if (!existenUsuarios) {
            RequestContext c = RequestContext.getCurrentInstance();
            c.execute("PF('dlgEliminarGrupo').show();");
        }

        return existenUsuarios;
    }

    /**
     * Método para el evento de selección de una fila.
     *
     * @param event
     */
    public void onRowSelect(SelectEvent event) {
        disabled = false;
    }

    /**
     * Método para el evento de deselección de una fila.
     *
     * @param event
     */
    public void onRowUnselect(UnselectEvent event) {
        disabled = true;
    }

    /**
     * Método encargado de verificar que no existen grupos con los mismos roles
     * al momento de insertar un nuevo rol.
     */
    public String buscarGrupoRoles(Set<SgrRolesSistema> roles, SgrGrupo grupoEdt) {
        List<SgrGrupo> gruposActivos = daoGrupos.buscarGruposActivosCompletos();
        Map<Long, SgrGrupo> mapa = new HashMap<>();

        for (SgrGrupo g : gruposActivos) {
            if (!mapa.containsKey(g.getId())) {
                mapa.put(g.getId(), g);
            }
        }

        gruposActivos = new ArrayList<>(mapa.values());

        if (grupoEdt != null) {
            gruposActivos.remove(grupoEdt);
        }

        String respuesta = "";

        for (SgrGrupo grupo : gruposActivos) {
            if (!grupo.getSgrRolesSistemaList().isEmpty()
                    && roles.size() == grupo.getSgrRolesSistemaList().size()
                    && roles.containsAll(grupo.getSgrRolesSistemaList())) {
                respuesta = grupo.getNombre();
                break;
            }
        }
        return respuesta;
    }

    /**
     * GETTERS Y SETTERS
     */
    public List<SgrGrupo> getGrupos() {
        return grupos;
    }

    public void setGrupos(List<SgrGrupo> grupos) {
        this.grupos = grupos;
    }

    public SgrGrupo getGrupoSeleccionado() {
        return grupoSeleccionado;
    }

    public void setGrupoSeleccionado(SgrGrupo grupoSeleccionado) {
        this.grupoSeleccionado = grupoSeleccionado;
    }

    public boolean isBtnConsultarGrupo() {
        return btnConsultarGrupo;
    }

    public void setBtnConsultarGrupo(boolean btnConsultarGrupo) {
        this.btnConsultarGrupo = btnConsultarGrupo;
    }

    public boolean isBtnInsertarGrupo() {
        return btnInsertarGrupo;
    }

    public void setBtnInsertarGrupo(boolean btnInsertarGrupo) {
        this.btnInsertarGrupo = btnInsertarGrupo;
    }

    public boolean isBtnVerDetalleGrupo() {
        return btnVerDetalleGrupo;
    }

    public boolean isRadioCopiarRoles() {
        return radioCopiarRoles;
    }

    public void setRadioCopiarRoles(boolean radioCopiarRoles) {
        this.radioCopiarRoles = radioCopiarRoles;
    }

    public void setBtnVerDetalleGrupo(boolean btnVerDetalleGrupo) {
        this.btnVerDetalleGrupo = btnVerDetalleGrupo;
    }

    public List<SgrGrupo> getGruposEncontrados() {
        return gruposEncontrados;
    }

    public SgrGrupo getGrupoCompleto() {
        return grupoCompleto;
    }

    public void setGrupoCompleto(SgrGrupo grupoCompleto) {
        this.grupoCompleto = grupoCompleto;
    }

    public String getRolesAsignados() {
        return rolesAsignados;
    }

    public void setRolesAsignados(String rolesAsignados) {
        this.rolesAsignados = rolesAsignados;
    }

    public String getUsuariosAsociados() {
        return usuariosAsociados;
    }

    public void setUsuariosAsociados(String usuariosAsociados) {
        this.usuariosAsociados = usuariosAsociados;
    }

    public boolean isBtnEditarGrupo() {
        return btnEditarGrupo;
    }

    public void setBtnEditarGrupo(boolean btnEditarGrupo) {
        this.btnEditarGrupo = btnEditarGrupo;
    }

    public boolean isVistaPrincipal() {
        return vistaPrincipal;
    }

    public void setVistaPrincipal(boolean vistaPrincipal) {
        this.vistaPrincipal = vistaPrincipal;
    }

    public boolean isBtnSiRegresa() {
        return btnSiRegresa;
    }

    public void setBtnSiRegresa(boolean btnSiRegresa) {
        this.btnSiRegresa = btnSiRegresa;
    }

    public HorarioIngreso getHrSeleccionado() {
        return hrSeleccionado;
    }

    public void setHrSeleccionado(HorarioIngreso hrSeleccionado) {
        this.hrSeleccionado = hrSeleccionado;
    }

    public boolean isBtnActualizar() {
        return btnActualizar;
    }

    public void setBtnActualizar(boolean btnActualizar) {
        this.btnActualizar = btnActualizar;
    }

    public List<SgrRolesSistema> getRolesExistentes() {
        return rolesExistentes;
    }

    public void setRolesExistentes(List<SgrRolesSistema> rolesExistentes) {
        this.rolesExistentes = rolesExistentes;
    }

    public List<SgrRolesSistema> getRolesSeleccionados() {
        return rolesSeleccionados;
    }

    public void setRolesSeleccionados(List<SgrRolesSistema> rolesSeleccionados) {
        this.rolesSeleccionados = rolesSeleccionados;
    }

    public List<SgrGrupo> getGruposSeleccionados() {
        return gruposSeleccionados;
    }

    public void setGruposSeleccionados(List<SgrGrupo> gruposSeleccionados) {
        this.gruposSeleccionados = gruposSeleccionados;
    }

    public List<SgrRolesSistema> getRoles() {
        return roles;
    }

    public void setRoles(List<SgrRolesSistema> roles) {
        this.roles = roles;
    }

    public List<SgrRolesSistema> getRolesFiltrados() {
        return rolesFiltrados;
    }

    public void setRolesFiltrados(List<SgrRolesSistema> rolesFiltrados) {
        this.rolesFiltrados = rolesFiltrados;
    }

    public List<SgrRolesSistema> getMostrarRolesSeleccionados() {

        return mostrarRolesSeleccionados;
    }

    public void setMostrarRolesSeleccionados(List<SgrRolesSistema> mostrarRolesSeleccionados) {
        this.mostrarRolesSeleccionados = mostrarRolesSeleccionados;
    }

    public List<SgrRolesSistema> getRolesRetirados() {
        return rolesRetirados;
    }

    public void setRolesRetirados(List<SgrRolesSistema> rolesRetirados) {
        this.rolesRetirados = rolesRetirados;
    }

    public List<SgrGrupo> getMostrarGruposRolSelec() {
        return mostrarGruposRolSelec;
    }

    public void setMostrarGruposRolSelec(List<SgrGrupo> mostrarGruposRolSelec) {
        this.mostrarGruposRolSelec = mostrarGruposRolSelec;
    }

    public SgrGrupo getNuevoGrupo() {
        return nuevoGrupo;
    }

    public void setNuevoGrupo(SgrGrupo nuevoGrupo) {
        this.nuevoGrupo = nuevoGrupo;
    }

    public List<SgrGrupo> getGruposRetirados() {
        return gruposRetirados;
    }

    public void setGruposRetirados(List<SgrGrupo> gruposRetirados) {
        this.gruposRetirados = gruposRetirados;
    }

    public Boolean getDisabled() {
        return disabled;
    }

    public void setDisabled(Boolean disabled) {
        this.disabled = disabled;
    }

    public SgrGrupo getGrupoCopiarRoles() {
        return grupoCopiarRoles;
    }

    public void setGrupoCopiarRoles(SgrGrupo grupoCopiarRoles) {
        this.grupoCopiarRoles = grupoCopiarRoles;
    }

    public List<SgrGrupo> getGruposAct() {
        return gruposAct;
    }

    public void setGruposAct(List<SgrGrupo> gruposAct) {
        this.gruposAct = gruposAct;
    }

    public boolean isExito() {
        return exito;
    }

    public void setExito(boolean exito) {
        this.exito = exito;
    }

    public List<HorarioIngreso> getHorarios() {
        return horarios;
    }

    public void setHorarios(List<HorarioIngreso> horarios) {
        this.horarios = horarios;
    }

    public List<SgrRolesSistema> getRolesAsigGrupo() {
        return rolesAsigGrupo;
    }

    public void setRolesAsigGrupo(List<SgrRolesSistema> rolesAsigGrupo) {
        this.rolesAsigGrupo = rolesAsigGrupo;
    }

    public SgrGrupo getGrupoCopiarRolesS() {
        return grupoCopiarRolesS;
    }

    public void setGrupoCopiarRolesS(SgrGrupo grupoCopiarRolesS) {
        this.grupoCopiarRolesS = grupoCopiarRolesS;
    }
}
