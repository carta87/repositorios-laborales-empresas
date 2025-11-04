package co.gov.rnec.srcw.business.consultas;

import co.gov.rnec.srcw.business.reporte.Exporter;
import co.gov.rnec.srcw.business.reporteRCX.EstadisticoProduccionRCX;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.faces.event.ValueChangeEvent;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.Query;

/**
 * <p>
 * Clase control usada para procesar el reporte IRG</p>
 *
 * <p>
 * Fecha Creación: 27/06/2014.</p>
 *
 * @author Leonardo Herrera Rojas
 */
@ManagedBean
@ViewScoped
public class CtrlInformeIRG extends AbstractCtrl implements Serializable {

    /**
     * Estado del proceso
     */
    private String proceso;

    /**
     * Arreglo con meses del año
     */
    private final String[] mesesArray = {"Enero", "Febrero", "Marzo", "Abril", "Mayo",
        "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"};

    /**
     * Lista de meses para mostrar al usuario
     */
    private List<String> mesesInicio;

    /**
     * Lista de años para mostrar al usuario
     */
    private List<Integer> anosInicio;

    /**
     * Cadena seleccionada del mes
     */
    private String mesInicio;

    /**
     * Número de año seleccionado
     */
    private int anoInicio;

    /**
     * Lista de datos del reporte
     */
    private List<DatosInformeIRG> reporte;

    /**
     * Administrador de consultas
     */
    private EntityManager em;

    /**
     * variable temporal para el conteo de oficinas
     */
    private Map<String, String> listaOficinas;

    /**
     * PostConstructor del Controlador en el cual se inicializan los atributos
     * necesarios para que el controlador funcione correctamente.
     */
    @PostConstruct
    public void init() {
        Calendar calendar = Calendar.getInstance();
        int anoDefault = calendar.get(Calendar.YEAR);

        //Obtener la lista de meses y años para presentar al usuario
        this.mesesInicio = this.getListaMeses(anoDefault);
        this.anosInicio = new ArrayList<Integer>();

        int anoInicial = anoDefault - 2;
        int anoActual = Calendar.getInstance().get(Calendar.YEAR);

        for (int a = anoInicial; a <= anoActual; a++) {
            this.anosInicio.add(a);
        }

        //ordeno los años de manera descendentes. 
        Collections.sort(this.anosInicio, Collections.reverseOrder());

        this.proceso = "VL-1";
    }

    /**
     * Generar reporte con los datos seleccionados
     */
    public void generarReporte() {

        Integer totalRegistros = 0;
        //Relizar la consulta y llenar la clase con los resultados
        Locale currentLocale = new Locale("ES");
        ResourceBundle mensajes = ResourceBundle.getBundle(
                "co.gov.rnec.srcw.languages.Mensajes", currentLocale);

        reporte = new ArrayList<DatosInformeIRG>();

        //datos para registraduria
        listaOficinas = new HashMap<String, String>();
        consultaOficinas("codOficinaRCD", "Rcd", PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"));
        consultaOficinas("codOficina", "Rcn", PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"));
        consultaOficinas("codOficinaRCM", "Rcm", PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"));
        if (listaOficinas.size() > 0) {
            reporte.add(new DatosInformeIRG());
            reporte.get(totalRegistros).setTipoOficina(mensajes.getString("infirg.label.registraduria"));
            reporte.get(totalRegistros).setTotalOficinas(listaOficinas.size());
            reporte.get(totalRegistros).setTotalInscRCD(consultaDatos("codOficinaRCD", "Rcd", PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA")));
            reporte.get(totalRegistros).setTotalRempRCD(consultaDatos("codOficinaRCD", "Rcd", PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"), PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA")));
            reporte.get(totalRegistros).setTotalInscRCN(consultaDatos("codOficina", "Rcn", PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA")));
            reporte.get(totalRegistros).setTotalRempRCN(consultaDatos("codOficina", "Rcn", PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"), PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA")));
            reporte.get(totalRegistros).setTotalInscRCM(consultaDatos("codOficinaRCM", "Rcm", PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA")));
            reporte.get(totalRegistros).setTotalRempRCM(consultaDatos("codOficinaRCM", "Rcm", PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"), PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA")));
            totalRegistros = totalRegistros + 1;
        }

        //datos para notaría
        listaOficinas = new HashMap<String, String>();
        consultaOficinas("codOficinaRCD", "Rcd", PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"));
        consultaOficinas("codOficina", "Rcn", PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"));
        consultaOficinas("codOficinaRCM", "Rcm", PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"));
        if (listaOficinas.size() > 0) {
            reporte.add(new DatosInformeIRG());
            reporte.get(totalRegistros).setTipoOficina(mensajes.getString("infirg.label.notaria"));
            reporte.get(totalRegistros).setTotalOficinas(listaOficinas.size());
            reporte.get(totalRegistros).setTotalInscRCD(consultaDatos("codOficinaRCD", "Rcd", PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA")));
            reporte.get(totalRegistros).setTotalRempRCD(consultaDatos("codOficinaRCD", "Rcd", PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"), PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA")));
            reporte.get(totalRegistros).setTotalInscRCN(consultaDatos("codOficina", "Rcn", PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA")));
            reporte.get(totalRegistros).setTotalRempRCN(consultaDatos("codOficina", "Rcn", PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"), PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA")));
            reporte.get(totalRegistros).setTotalInscRCM(consultaDatos("codOficinaRCM", "Rcm", PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA")));
            reporte.get(totalRegistros).setTotalRempRCM(consultaDatos("codOficinaRCM", "Rcm", PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"), PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA")));
            totalRegistros = totalRegistros + 1;
        }

        //datos para consulado
        listaOficinas = new HashMap<String, String>();
        consultaOficinas("codOficinaRCD", "Rcd", PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"));
        consultaOficinas("codOficina", "Rcn", PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"));
        consultaOficinas("codOficinaRCM", "Rcm", PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"));
        if (listaOficinas.size() > 0) {
            reporte.add(new DatosInformeIRG());
            reporte.get(totalRegistros).setTipoOficina(mensajes.getString("infirg.label.consulado"));
            reporte.get(totalRegistros).setTotalOficinas(listaOficinas.size());
            reporte.get(totalRegistros).setTotalInscRCD(consultaDatos("codOficinaRCD", "Rcd", PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO")));
            reporte.get(totalRegistros).setTotalRempRCD(consultaDatos("codOficinaRCD", "Rcd", PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"), PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO")));
            reporte.get(totalRegistros).setTotalInscRCN(consultaDatos("codOficina", "Rcn", PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO")));
            reporte.get(totalRegistros).setTotalRempRCN(consultaDatos("codOficina", "Rcn", PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"), PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO")));
            reporte.get(totalRegistros).setTotalInscRCM(consultaDatos("codOficinaRCM", "Rcm", PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO")));
            reporte.get(totalRegistros).setTotalRempRCM(consultaDatos("codOficinaRCM", "Rcm", PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"), PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO")));
            totalRegistros = totalRegistros + 1;
        }

        //datos para corregimiento
        listaOficinas = new HashMap<String, String>();
        consultaOficinas("codOficinaRCD", "Rcd", PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO"));
        consultaOficinas("codOficina", "Rcn", PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO"));
        consultaOficinas("codOficinaRCM", "Rcm", PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO"));
        if (listaOficinas.size() > 0) {
            reporte.add(new DatosInformeIRG());
            reporte.get(3).setTipoOficina(mensajes.getString("infirg.label.corregimiento"));
            reporte.get(3).setTotalOficinas(listaOficinas.size());
            reporte.get(3).setTotalInscRCD(consultaDatos("codOficinaRCD", "Rcd", PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO")));
            reporte.get(3).setTotalRempRCD(consultaDatos("codOficinaRCD", "Rcd", PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"), PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO")));
            reporte.get(3).setTotalInscRCN(consultaDatos("codOficina", "Rcn", PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO")));
            reporte.get(3).setTotalRempRCN(consultaDatos("codOficina", "Rcn", PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"), PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO")));
            reporte.get(3).setTotalInscRCM(consultaDatos("codOficinaRCM", "Rcm", PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO")));
            reporte.get(3).setTotalRempRCM(consultaDatos("codOficinaRCM", "Rcm", PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"), PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO")));
            totalRegistros = totalRegistros + 1;
        }

        //datos para inspección
        listaOficinas = new HashMap<String, String>();
        consultaOficinas("codOficinaRCD", "Rcd", PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION"));
        consultaOficinas("codOficina", "Rcn", PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION"));
        consultaOficinas("codOficinaRCM", "Rcm", PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION"));
        if (listaOficinas.size() > 0) {
            reporte.add(new DatosInformeIRG());
            reporte.get(totalRegistros).setTipoOficina(mensajes.getString("infirg.label.inspeccion"));
            reporte.get(totalRegistros).setTotalOficinas(listaOficinas.size());
            reporte.get(totalRegistros).setTotalInscRCD(consultaDatos("codOficinaRCD", "Rcd", PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION")));
            reporte.get(totalRegistros).setTotalRempRCD(consultaDatos("codOficinaRCD", "Rcd", PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"), PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION")));
            reporte.get(totalRegistros).setTotalInscRCN(consultaDatos("codOficina", "Rcn", PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION")));
            reporte.get(totalRegistros).setTotalRempRCN(consultaDatos("codOficina", "Rcn", PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"), PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION")));
            reporte.get(totalRegistros).setTotalInscRCM(consultaDatos("codOficinaRCM", "Rcm", PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION")));
            reporte.get(totalRegistros).setTotalRempRCM(consultaDatos("codOficinaRCM", "Rcm", PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"), PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION")));
            totalRegistros = totalRegistros + 1;
        }

        if (totalRegistros > 0) {
            this.proceso = "VL-2";
        } else {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "infirg.error.sindatos", FacesMessage.SEVERITY_ERROR);
        }
    }

    /**
     * Consulta el total de registros por tipo de oficina
     *
     * @param campo Campos de consulta
     * @param tabla Tabla de consulta
     * @param evento Tipo de evento que se consulta
     * @param tipoOficina Tipo de oficina que se consulta
     */
    public Integer consultaDatos(String campo, String tabla, String evento, String tipoOficina) {
        JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class);
        this.em = jpaOficina.getEntityManager();

        String consulta;
        Long valor;
        consulta = "SELECT COUNT( t." + campo + ") from " + tabla + " t "
                + " WHERE t.tipoEventoRCx.codTipoEventoRCx = :evento "
                + " AND t.estadoProceso.codEstados = :estado "
                + " AND " + campo + ".tipoOficina.tipoOficina = :tipo"
                + " AND YEAR(t.fechaYHoraGrabacion)=:ano "
                + " AND MONTH(t.fechaYHoraGrabacion)=:mes ";

        Query query;

        query = em.createQuery(consulta);
        query.setParameter("evento", evento);
        query.setParameter("estado", PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG"));
        query.setParameter("tipo", tipoOficina);
        query.setParameter("mes", (this.getMes(this.mesInicio) + 1));
        query.setParameter("ano", this.anoInicio);
        try {
            valor = (Long) query.getSingleResult();

        } catch (NoResultException nre) {
            valor = new Long("0");
        }
        if (valor == null) {
            valor = new Long("0");
        }

        return valor.intValue();

    }

    /**
     * Consulta el total de oficinas que generan datos
     *
     * @param campo Campos de consulta
     * @param tabla Tabla de consulta
     * @param tipoOficina Tipo de oficina que se consulta
     */
    public void consultaOficinas(String campo, String tabla, String tipoOficina) {
        JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class);
        this.em = jpaOficina.getEntityManager();

        String consulta;

        consulta = "SELECT DISTINCT t." + campo + " from " + tabla + " t "
                + " WHERE (t.tipoEventoRCx.codTipoEventoRCx = :eventor "
                + " OR t.tipoEventoRCx.codTipoEventoRCx = :eventoi )"
                + " AND t.estadoProceso.codEstados = :estado "
                + " AND t." + campo + ".tipoOficina.tipoOficina = :tipo"
                + " AND YEAR(t.fechaYHoraGrabacion)=:ano "
                + " AND MONTH(t.fechaYHoraGrabacion)=:mes ";

        Query query;

        query = em.createQuery(consulta);
        query.setParameter("eventor", PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"));
        query.setParameter("eventoi", PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"));
        query.setParameter("estado", PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG"));
        query.setParameter("tipo", tipoOficina);
        query.setParameter("mes", (this.getMes(this.mesInicio) + 1));
        query.setParameter("ano", this.anoInicio);
        List<String> oficina = (List<String>) query.getResultList();
        for (int i = 0; i < oficina.size(); i++) {
            this.listaOficinas.put(oficina.get(i), oficina.get(i));
        }

    }

    /**
     * Genera el reporte en el formato seleccionado.
     *
     * @param formato Formato de salida del reporte
     */
    public void exportarReporte(Integer formato) {

        String nombreReporte = "InformeIRG.jasper";
        try {
            Map parametros = new HashMap();

            parametros.put("mes", this.mesInicio);
            parametros.put("ano", this.anoInicio);

            Exporter exporter = new Exporter(nombreReporte, parametros,
                    this.reporte, "InformeIRG");

            if (formato == 1) {
                exporter.exportarAPDF();
            } else {
                exporter.exportarAExcel();
            }
            FacesContext.getCurrentInstance().responseComplete();

        } catch (Exception ex) {

            Logger.getLogger(EstadisticoProduccionRCX.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Obtiene los meses del año de tal manera que genera una lista hasta el mes
     * actual.
     *
     * @return Lista con los meses hasta el actual.
     */
    private List getListaMeses(int ano) {

        Calendar calendario = Calendar.getInstance();
        int mesActual = calendario.get(Calendar.MONTH);
        ArrayList<String> meses = new ArrayList<String>();

        Calendar calendar = Calendar.getInstance();
        int anoActual = calendar.get(Calendar.YEAR);

        if (ano < anoActual) {
            meses.addAll(Arrays.asList(this.mesesArray));
        } else {
            for (int mes = 0; mes < this.mesesArray.length; mes++) {
                if (mes <= mesActual) {
                    meses.add(this.mesesArray[mes]);
                }
            }
        }
        Collections.reverse(meses);
        return meses;
    }

    /**
     * Controlador del evento que se genera cuando se selecciona un año
     * diferente en la lista de años para el período inicial.
     *
     * @param event Evento generado por la lista de años inicial.
     */
    public void cambiarAnoInicial(ValueChangeEvent event) {

        this.anoInicio = (Integer) (event.getNewValue());
        this.mesesInicio = this.getListaMeses(this.anoInicio);
    }

    /**
     * Convierte el nombre del mes a número para trabajar de manera adecuada con
     * este.
     *
     * @param mes a convertir
     * @return Mes en número.
     */
    public int getMes(String mes) {
        for (int i = 0; i < this.mesesArray.length; i++) {
            String month = mesesArray[i];
            if (mes.equalsIgnoreCase(month)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Getter de variable de clase para determinar el estado del proceso
     *
     * @return Variable de estado de proceso
     */
    public String getProceso() {
        return proceso;
    }

    /**
     * Setter de variable de clase para determinar el estado del proceso
     *
     * @param proceso Variable de estado de proceso
     */
    public void setProceso(String proceso) {
        this.proceso = proceso;
    }

    /**
     * Getter de variable de clase para lista de meses para seleccionar
     *
     * @return Lista de meses para seleccionar
     */
    public List<String> getMesesInicio() {
        return mesesInicio;
    }

    /**
     * Setter de variable de clase para liste de meses para seleccionar
     *
     * @param mesesInicio Lista de meses para seleccionar
     */
    public void setMesesInicio(List<String> mesesInicio) {
        this.mesesInicio = mesesInicio;
    }

    /**
     * Getter de variable de clase para lista de años para seleccionar
     *
     * @return Lista de años para seleccionar
     */
    public List<Integer> getAnosInicio() {
        return anosInicio;
    }

    /**
     * Setter de variable de clase para liste de años para seleccionar
     *
     * @param anosInicio Lista de años para seleccionar
     */
    public void setAnosInicio(List<Integer> anosInicio) {
        this.anosInicio = anosInicio;
    }

    /**
     * Getter de variable con el mes seleccionado para consulta
     *
     * @return Mes seleccionado para consulta
     */
    public String getMesInicio() {
        return mesInicio;
    }

    /**
     * Setter de variable con el mes seleccionado para consulta
     *
     * @param mesInicio Mes seleccionado para consulta
     */
    public void setMesInicio(String mesInicio) {
        this.mesInicio = mesInicio;
    }

    /**
     * Getter de variable con el año seleccionado para consulta
     *
     * @return Año seleccionado para consulta
     */
    public int getAnoInicio() {
        return anoInicio;
    }

    /**
     * Setter de variable con el año seleccionado para consulta
     *
     * @param anoInicio Año seleccionado para consulta
     */
    public void setAnoInicio(int anoInicio) {
        this.anoInicio = anoInicio;
    }

    /**
     * Getter de variable con los datos del reporte
     *
     * @return Datos del reporte
     */
    public List<DatosInformeIRG> getReporte() {
        return reporte;
    }

    /**
     * Setter de variable con los datos del reporte
     *
     * @param reporte Datos del reporte
     */
    public void setReporte(List<DatosInformeIRG> reporte) {
        this.reporte = reporte;
    }

}
