/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.view.logistica;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.FormularioBloquesPresentados;
import co.gov.rnec.srcw.model.FormularioEvento;
import co.gov.rnec.srcw.model.FormularioValidaciones;
import co.gov.rnec.srcw.model.GrupoSang;
import co.gov.rnec.srcw.model.GrupoSangPK;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.TipoAntecedenteNotaRCx;
import co.gov.rnec.srcw.model.TipoAntecedenteRCx;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoFiliacion;
import co.gov.rnec.srcw.utilities.DateOperations;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * <p>
 * Utilizada para las operaciones generales en un registro civil.</p>
 * <p>
 * Fecha Creación: 28/04/2013.</p>
 *
 * @author Leonardo Jose Reyes Diago
 */
public class VCRCGeneral {

    /**
     * Mensaje generado al realizar una operación.
     */
    private String msgRespuesta;

    /**
     * Archivo de idioma.
     */
    private Locale locale;

    /**
     * <p>
     * Retorna el mensaje generado al realizar una operación.</p>
     *
     * @return {@link #msgRespuesta}.
     */
    public String getMsgRespuesta() {
        return msgRespuesta;
    }

    /**
     * <p>
     * Establece el archivo de idioma de la aplicación</p>
     *
     * @param locale Archivo de idioma.
     */
    public void setLocale(Locale locale) {
        this.locale = locale;
    }

    /**
     * Retorna la fecha de inscripción a usar en el formulario de expedición de
     * registro civil de defunción.
     *
     * @return cuadro de texto html con la fecha de inscripción.
     */
    public static String getFechaInscripcionHtml() {
        StringBuilder fecha = new StringBuilder();
        fecha.append("<input name=\"fechainscripcion\" type=\"text\" id=\"fechainscripcion\" class=\"rightText ani-normalgrisdiez\" ");
        fecha.append("size=\"12\" maxlength=\"10\" readonly=\"readonly\" value=\"");
        fecha.append(DateOperations.getFechaActual("dd/MM/yyyy")).append("\"> (dd/mm/yyyy)");
        return fecha.toString();
    }

    /**
     * <p>
     * Busca el listado de documentos antecedentes a presentar en un formulario.
     * </p>
     *
     * @param item identificador del ítem del formulario.
     * @return listado de documentos antecedentes asociados a un formulario
     * organizados en una estructura json.
     */
    public String getDocAntecedentesRCx(String item) {
        FormularioEvento formEvento;
        List<TipoAntecedenteRCx> antencedentes;

        try {
            JpaGenericController<TipoAntecedenteRCx> dao = new JpaGenericController<TipoAntecedenteRCx>(TipoAntecedenteRCx.class, JpaGenericController.SRCW);
            JpaGenericController<FormularioEvento> daoFormulario = new JpaGenericController<FormularioEvento>(FormularioEvento.class, JpaGenericController.SRCW);

            String[] params = {"idItem"};
            formEvento = daoFormulario.find("FormularioEvento.findByIdItem", params, Integer.parseInt(item));

            params = new String[]{"tipoRC", "tipoEventoRCx", "aplica"};
            antencedentes = dao.findQuery("TipoAntecedenteRCx.findByEvento", params,
                    formEvento.getTipoRC(),
                    formEvento.getTipoEventoRCx(),
                    Boolean.TRUE);

            StringBuilder json = new StringBuilder("{\"docant\":[");

            TipoAntecedenteRCx docAntecedente;

            for (int j = 0; j < antencedentes.size(); j++) {
                docAntecedente = antencedentes.get(j);

                if (docAntecedente.getAplica()) {
                    json.append("{\"v\":\"").append(docAntecedente.getTipoDocumentoAntecedente().getCodTipoDocAntecedente().trim()).append("\",");
                    json.append("\"t\":\"").append(docAntecedente.getTipoDocumentoAntecedente().getDescripcion().trim()).append("\"}");
                    json.append(j < (antencedentes.size() - 1) ? "," : "");
                }
            }

            json.append("]}");

            return json.toString();
        } catch (Exception e) {
            Logger.getLogger(VCRCGeneral.class.getName()).log(
                    Level.SEVERE,
                    "getDocAntecedentesRCx - Error al consultar la lista de documentos antecedentes del formulario " + item,
                    e);
            return null;
        }
    }

    /**
     * <p>
     * Busca el listado de documentos antecedentes a presentar en un formulario.
     * </p>
     *
     * @param item identificador del ítem del formulario.
     * @return lista de objetos de la clase
     * {@link co.gov.rnec.srcw.model.TipoAntecedenteRCx TipoAntecedenteRCx} con
     * los documentos antecedentes asociados a un formulario.
     */
    public List<TipoDocAntecedente> getListadoDocAntecedentesRCx(String item) {
        FormularioEvento formEvento;

        List<TipoDocAntecedente> documentos = null;

        try {
            JpaGenericController<TipoAntecedenteRCx> dao = new JpaGenericController<TipoAntecedenteRCx>(TipoAntecedenteRCx.class, JpaGenericController.SRCW);
            JpaGenericController<FormularioEvento> daoFormulario = new JpaGenericController<FormularioEvento>(FormularioEvento.class, JpaGenericController.SRCW);

            String[] params = {"idItem"};
            formEvento = daoFormulario.find("FormularioEvento.findByIdItem", params, Integer.parseInt(item));

            params = new String[]{"tipoRC", "tipoEventoRCx", "aplica"};
            List<TipoAntecedenteRCx> antencedentes = dao.findQuery("TipoAntecedenteRCx.findByEvento", params,
                    formEvento.getTipoRC(),
                    formEvento.getTipoEventoRCx(),
                    Boolean.TRUE);

            if (antencedentes != null && !antencedentes.isEmpty()) {
                documentos = new ArrayList<TipoDocAntecedente>();

                for (TipoAntecedenteRCx t : antencedentes) {
                    if (t.getAplica()) {
                        documentos.add(t.getTipoDocumentoAntecedente());
                    }
                }
            }
        } catch (Exception e) {
            Logger.getLogger(VCRCGeneral.class.getName()).log(Level.SEVERE, "getListadoDocAntecedentesRCx", e);
        }

        return documentos;
    }

    /**
     * <p>
     * Busca el listado de declarantes jurídicos asociados a un formulario.</p>
     *
     * @param item identificador de menú del formulario.
     * @return un objeto String con el listado de declarantes jurídicos
     * organizados en una estructura json.
     */
    public String getDeclarantesJuridicos(String item) {
        StringBuilder json = new StringBuilder();

        FormularioEvento formulario;

        JpaGenericController<FormularioEvento> dao
                = new JpaGenericController<FormularioEvento>(FormularioEvento.class, JpaGenericController.SRCW);

        try {
            formulario = dao.find("FormularioEvento.findByIdItem", new String[]{"idItem"}, Integer.parseInt(item));

            if (formulario != null) {
                JpaGenericController<TipoDeclaranteJuridicoRCx> daoDeclarantes
                        = new JpaGenericController<TipoDeclaranteJuridicoRCx>(TipoDeclaranteJuridicoRCx.class, JpaGenericController.SRCW);

                List<TipoDeclaranteJuridicoRCx> declarantes
                        = daoDeclarantes.findQuery("TipoDeclaranteJuridicoRCx.findByEvento", new String[]{"tipoRC", "tipoEventoRCx"},
                                formulario.getTipoRC(), formulario.getTipoEventoRCx());

                if (declarantes != null && !declarantes.isEmpty()) {
                    json = new StringBuilder("{\"data\":[");
                    StringBuilder strB = new StringBuilder();

                    for (TipoDeclaranteJuridicoRCx declarante : declarantes) {
                        if (declarante.getAplica().booleanValue()) {
                            strB.append(strB.length() == 0 ? "" : ",");
                            strB.append("{\"v\":\"").append(declarante.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico().trim()).append("\",");
                            strB.append("\"t\":\"").append(declarante.getTipoDeclaranteJuridico().getDescripcion().trim()).append("\"}");
                        }
                    }

                    json.append(strB.toString()).append("]}");
                }
            }
        } catch (Exception e) {
            Logger.getLogger(VCRCGeneral.class.getName()).log(
                    Level.SEVERE,
                    "getDeclarantesJuridicos - Error al consultar los declarantes juridicos para el formulario " + item,
                    e);
        }

        return json.toString();
    }

    /**
     * <p>
     * Busca el listado de declarantes jurídicos asociados a un formulario.</p>
     *
     * @param item identificador de menú del formulario.
     *
     * @return Lista de objetos
     * {@link co.gov.rnec.srcw.model.TipoDeclaranteJuridico} con el listado de
     * declarantes jurídicos.
     */
    public List<TipoDeclaranteJuridico> getListaDeclarantesJuridicos(String item) {
        List<TipoDeclaranteJuridico> declarantes = new ArrayList<TipoDeclaranteJuridico>();
        FormularioEvento formulario;

        JpaGenericController<FormularioEvento> dao
                = new JpaGenericController<FormularioEvento>(FormularioEvento.class, JpaGenericController.SRCW);

        try {
            formulario = dao.find("FormularioEvento.findByIdItem", new String[]{"idItem"}, Integer.parseInt(item));

            if (formulario != null) {
                JpaGenericController<TipoDeclaranteJuridicoRCx> daoDeclarantes
                        = new JpaGenericController<TipoDeclaranteJuridicoRCx>(TipoDeclaranteJuridicoRCx.class, JpaGenericController.SRCW);

                List<TipoDeclaranteJuridicoRCx> declarantesRCx
                        = daoDeclarantes.findQuery("TipoDeclaranteJuridicoRCx.findByEvento", new String[]{"tipoRC", "tipoEventoRCx"},
                                formulario.getTipoRC(), formulario.getTipoEventoRCx());

                if (declarantesRCx != null && !declarantesRCx.isEmpty()) {
                    for (TipoDeclaranteJuridicoRCx declarante : declarantesRCx) {
                        if (declarante.getAplica().booleanValue()) {
                            declarantes.add(declarante.getTipoDeclaranteJuridico());
                        }
                    }
                }
            }
        } catch (Exception e) {
            Logger.getLogger(VCRCGeneral.class.getName()).log(
                    Level.SEVERE,
                    "getListaDeclarantesJuridicos - Error al consultar los declarantes juridicos para el formulario " + item,
                    e);
        }

        return declarantes;
    }

    /**
     * <p>
     * Encargado de buscar los bloques de datos a mostrar en un formulario.</p>
     *
     * @param item identificador del item de menú del formulario
     * @param formulario identificador interno de formulario.
     * @return un objeto String con el listado de bloques a presentar
     * organizados en una estructura json.
     */
    public String getBloquesPresentarFormulario(String item, String formulario) {
        StringBuilder json = new StringBuilder();

        List<FormularioBloquesPresentados> bloques;

        JpaGenericController<FormularioBloquesPresentados> dao
                = new JpaGenericController<FormularioBloquesPresentados>(FormularioBloquesPresentados.class, JpaGenericController.SRCW);

        try {
            bloques = dao.findQuery("FormularioBloquesPresentados.findByFormulario",
                    new String[]{"idItem", "formulario"},
                    Integer.parseInt(item),
                    Integer.parseInt(formulario));

            FormularioBloquesPresentados bloque;

            json = new StringBuilder("{\"val\":[");

            for (int j = 0; j < bloques.size(); j++) {
                bloque = bloques.get(j);

                json.append("{\"d\":\"").append(bloque.getFormularioBloquesPresentadosPK().getDato()).append("\",");
                json.append("\"b\":\"").append(bloque.getFormularioBloquesPresentadosPK().getBloque()).append("\",");
                json.append("\"m\":\"").append(bloque.getMostrar()).append("\",");
                json.append("\"ce\":\"").append(bloque.getCamposEditables()).append("\"}");
                json.append(j < (bloques.size() - 1) ? "," : "");
            }

            json.append("]}");
        } catch (Exception e) {
            Logger.getLogger(VCRCGeneral.class.getName()).log(
                    Level.SEVERE,
                    "getBloquesPresentarFormulario - Error al consultar la lista de bloques presentables en el formulario " + item,
                    e);
        }

        return json.toString();
    }

    /**
     * <p>
     * Busca las notas asociadas a un formulario y construye una String con
     * estructura json con los registros encontrados.</p>
     *
     * @param item identificador de formulario en el menú.
     * @return un objeto String con el listado de notas a presentar organizados
     * por documento antecedente en una estructura json.
     */
    public String getNotasFormulario(String item) {
        StringBuilder json = new StringBuilder();

        JpaGenericController<FormularioEvento> daoFormulario
                = new JpaGenericController<FormularioEvento>(FormularioEvento.class, JpaGenericController.SRCW);

        try {
            FormularioEvento formulario = daoFormulario.find("FormularioEvento.findByIdItem",
                    new String[]{"idItem"}, Integer.parseInt(item));

            if (formulario != null) {
                JpaGenericController<TipoAntecedenteNotaRCx> daoNotas
                        = new JpaGenericController<TipoAntecedenteNotaRCx>(TipoAntecedenteNotaRCx.class, JpaGenericController.SRCW);

                List<TipoAntecedenteNotaRCx> notas = daoNotas.findQuery("TipoAntecedenteNotaRCx.findByIdEvento",
                        new String[]{"tipoRC", "tipoEventoRCx"},
                        formulario.getTipoRC(),
                        formulario.getTipoEventoRCx());

                if (notas != null && !notas.isEmpty()) {
                    String docAntecedente = "";
                    TipoAntecedenteNotaRCx datos;

                    json = new StringBuilder("{\"notas\":[");

                    for (int i = 0; i < notas.size(); i++) {
                        datos = notas.get(i);

                        if (datos.getAplica().booleanValue()) {
                            if (!docAntecedente.equals(datos.getTipoDocAntecedente().getCodTipoDocAntecedente().trim())) {
                                json.append(!docAntecedente.isEmpty() ? "]}," : "");
                                docAntecedente = datos.getTipoDocAntecedente().getCodTipoDocAntecedente().trim();
                                json.append("{\"da\":\"").append(docAntecedente).append("\",\"n\":[");
                            } else if (!docAntecedente.isEmpty()) {
                                json.append(",");
                            }

                            json.append("{\"c\":").append(datos.getCodNota().getCodNota()).append(",\"d\":\"").append(datos.getCodNota().getDescripcionNota().trim()).append("\"}");
                        }
                    }

                    json.append("]}]}");
                }
            }
        } catch (Exception e) {
            Logger.getLogger(VCRCGeneral.class.getName()).log(
                    Level.SEVERE,
                    "getNotasFormulario - Error al consultar las notas en el formulario " + item,
                    e);
        }

        return json.toString();
    }

    /**
     * <p>
     * Busca las notas asociadas a un formulario y construye una String con
     * estructura json con los registros encontrados.</p>
     *
     * @param tipoRC tipo de registrro a consultar
     * @param eventos eventos para filtro de consulta
     * @return un objeto String con el listado de notas a presentar organizados
     * por documento antecedente en una estructura json.
     */
    public String getNotasEvento(String tipoRC, String eventos) {
        StringBuilder json = new StringBuilder();
        try {

            if (eventos != null) {
                JpaGenericController<TipoAntecedenteNotaRCx> daoNotas
                        = new JpaGenericController<TipoAntecedenteNotaRCx>(TipoAntecedenteNotaRCx.class, JpaGenericController.SRCW);

                List<TipoAntecedenteNotaRCx> notas = daoNotas.findQuery("TipoAntecedenteNotaRCx.findByTipoRCOrder",
                        new String[]{"tipoRC"}, tipoRC);

                if (notas != null && !notas.isEmpty()) {
                    String docAntecedente = "";
                    TipoAntecedenteNotaRCx datos;

                    json = new StringBuilder("{\"notas\":[");

                    for (int i = 0; i < notas.size(); i++) {
                        datos = notas.get(i);

                        if (eventos.indexOf(datos.getTipoEventoRCx().getCodTipoEventoRCx()) != -1) {
                            if (datos.getAplica().booleanValue()) {
                                if (!docAntecedente.equals(datos.getTipoDocAntecedente().getCodTipoDocAntecedente().trim())) {
                                    json.append(!docAntecedente.isEmpty() ? "]}," : "");
                                    docAntecedente = datos.getTipoDocAntecedente().getCodTipoDocAntecedente().trim();
                                    json.append("{\"da\":\"").append(docAntecedente).append("\",\"n\":[");
                                } else if (!docAntecedente.isEmpty()) {
                                    json.append(",");
                                }
                                json.append("{\"c\":").append(datos.getCodNota().getCodNota()).append(",\"d\":\"").append(datos.getCodNota().getDescripcionNota().trim()).append("\"}");
                            }
                        }
                    }

                    json.append("]}]}");
                }
            }
        } catch (Exception e) {
            Logger.getLogger(VCRCGeneral.class.getName()).log(
                    Level.SEVERE,
                    "getNotasFormulario - Error al consultar las notas en los eventos " + eventos,
                    e);
        }

        return json.toString();
    }

    /**
     * <p>
     * Busca las notas asociadas a un formulario y a un documento antecedente
     * que apliquen en el sistema.</p>
     *
     *
     * @param item identificador de formulario en el menú.
     *
     * @param docAntecedente código del documento antecentende usado para
     * filtrar las notas.
     *
     * @return una lista de objetos {@link co.gov.rnec.srcw.model.Notas Notas}
     * con el listado de notas a presentar.
     */
    public List<Notas> getListadoNotasFormularioDocAntecedente(String item, String docAntecedente) {
        List<TipoAntecedenteNotaRCx> datos;
        List<Notas> notas = null;

        JpaGenericController<FormularioEvento> daoFormulario
                = new JpaGenericController<FormularioEvento>(FormularioEvento.class, JpaGenericController.SRCW);

        try {
            FormularioEvento formulario = daoFormulario.find("FormularioEvento.findByIdItem",
                    new String[]{"idItem"}, Integer.parseInt(item));

            if (formulario != null) {
                JpaGenericController<TipoAntecedenteNotaRCx> daoNotas
                        = new JpaGenericController<TipoAntecedenteNotaRCx>(TipoAntecedenteNotaRCx.class, JpaGenericController.SRCW);

                datos = daoNotas.findQuery("TipoAntecedenteNotaRCx.findByIdFormularioDocAnt",
                        new String[]{"tipoRC", "tipoEventoRCx", "codTipoDocAntecedente", "aplica"},
                        formulario.getTipoRC(),
                        formulario.getTipoEventoRCx(),
                        docAntecedente,
                        Boolean.TRUE);

                if (datos != null && !datos.isEmpty()) {
                    notas = new ArrayList<Notas>();

                    for (TipoAntecedenteNotaRCx t : datos) {
                        notas.add(t.getCodNota());
                    }
                }
            }
        } catch (Exception e) {
            Logger.getLogger(VCRCGeneral.class.getName()).log(
                    Level.SEVERE,
                    "getListadoNotasFormularioDocAntecedente - Error al consultar las notas en el formulario " + item,
                    e);
        }

        return notas;
    }

    /**
     * <p>
     * Busca las validaciones asociadas a un formulario y construye una String
     * con estructura json con los registros encontrados.</p>
     *
     * @param item identificador de formulario en el menú.
     * @param dato usado para filtrar la búsqueda en la tabla de validaciones.
     * @param campo usado para filtrar la búsqueda en la tabla de validaciones.
     * @return un objeto String con el listado de validaciones a presentar en
     * una estructura json.
     */
    public String getValidacionesFormulario(String item, String dato, String campo) {
        StringBuilder json = new StringBuilder();
        JpaGenericController<FormularioValidaciones> daoFormulario = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class, JpaGenericController.SRCW);

        try {
            List<FormularioValidaciones> validaciones;

            if (dato != null && campo != null) {
                validaciones = daoFormulario.findQuery("FormularioValidaciones.findByFormularioDatos",
                        new String[]{"idItem", "campo", "dato"},
                        Integer.parseInt(item), campo, dato);
            } else {
                validaciones = daoFormulario.findQuery("FormularioValidaciones.findByFormulario",
                        new String[]{"idItem"}, Integer.parseInt(item));
            }

            if (validaciones != null && !validaciones.isEmpty()) {
                FormularioValidaciones val;
                json = new StringBuilder("{\"val\":[");

                for (int i = 0; i < validaciones.size(); i++) {
                    val = validaciones.get(i);

                    json.append("{\"c\":\"").append(val.getCampo()).append("\",\"d\":\"");
                    json.append(val.getDato()).append("\",\"v\":\"");
                    json.append(val.getContenido().trim()).append("\"}");
                    json.append(i < validaciones.size() - 1 ? "," : "");
                }
                json.append("]}");
            }
        } catch (Exception e) {
            Logger.getLogger(VCRCGeneral.class.getName()).log(
                    Level.SEVERE, "getValidacionesFormulario - Error al consultar las notas en el formulario " + item, e);
        }
        return json.toString();
    }

    /**
     * <p>
     * Construye una cadena con estructura json los grupos sanguíneos y los
     * factores RH disponibles.</p>
     *
     * @return listado de grupos sanguíneos y los factores RH.
     */
    public String getGruposSanguineos() {
        StringBuilder json;

        JpaGenericController<GrupoSang> dao = new JpaGenericController<GrupoSang>(GrupoSang.class);
        List<GrupoSang> grupos = dao.findQuery("GrupoSang.findAll", null);

        List<String> codGrupo = new ArrayList<String>();
        List<String> factor = new ArrayList<String>();

        StringBuilder grupoSanf = new StringBuilder();
        StringBuilder factores = new StringBuilder();

        for (GrupoSang g : grupos) {
            // grupo sanguineo
            if (!codGrupo.contains(g.getGrupoSangPK().getGrupoSang())) {
                if (!grupoSanf.toString().isEmpty()) {
                    grupoSanf.append(",");
                }

                grupoSanf.append("{\"v\":\"").append(g.getGrupoSangPK().getGrupoSang()).append("\",\"t\":\"");
                grupoSanf.append(g.getGrupoSangPK().getGrupoSang()).append("\"}");

                codGrupo.add(g.getGrupoSangPK().getGrupoSang());
            }

            // factor RH
            if (!factor.contains(String.valueOf(g.getGrupoSangPK().getFactorRh()))) {
                if (!factores.toString().isEmpty()) {
                    factores.append(",");
                }

                factores.append("{\"v\":\"").append(g.getGrupoSangPK().getFactorRh()).append("\",\"t\":\"");
                factores.append(g.getGrupoSangPK().getFactorRh()).append("\"}");

                factor.add(String.valueOf(g.getGrupoSangPK().getFactorRh()));
            }
        }

        json = new StringBuilder("{\"val\":[");

        if (!grupoSanf.toString().isEmpty() && !factores.toString().isEmpty()) {
            json.append("{\"c\":\"gs\",\"d\":[").append(grupoSanf).append("]},");
            json.append("{\"c\":\"f\",\"d\":[").append(factores).append("]}");
        }

        json.append("]}");

        return json.toString();
    }

    /**
     * <p>
     * Valida la tupla grupo-factor.</p>
     *
     * @param grupo Grupo sanguíneo seleccionado.
     *
     * @param factor Factor RH seleccionado.
     *
     * @return vacío si la tupla es correcta, en caso contrario un mensaje de
     * error.
     */
    public String validarGrupoSanguineo(String grupo, String factor) {
        StringBuilder json;

        if (grupo == null || grupo.isEmpty()) {
            ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
            return mensajesError.getString("exprcn.val.error.gruposang");
        } else if (factor == null || factor.equals("-1")) {
            ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
            return mensajesError.getString("exprcn.val.error.fatorrh");
        }

        GrupoSangPK gsPK = new GrupoSangPK();
        gsPK.setGrupoSang(grupo);
        gsPK.setFactorRh(factor);

        JpaGenericController<GrupoSang> dao = new JpaGenericController<GrupoSang>(GrupoSang.class);

        GrupoSang grupoSang = dao.find(gsPK);

        if (grupoSang == null) {
            ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
            return mensajesError.getString("error.validar.gruposanguineo.invalido");
        }

        return "";
    }

    /**
     * <p>
     * Construye una cadena con estructura json los tipos de afiliación
     * disponibles disponibles.</p>
     *
     * @return listado de tipos de filiación.
     */
    public String getTipoFiliacion() {
        StringBuilder json;

        JpaGenericController<TipoFiliacion> dao = new JpaGenericController<TipoFiliacion>(TipoFiliacion.class);
        List<TipoFiliacion> tipos = dao.findQuery("TipoFiliacion.findAll", null);

        json = new StringBuilder("{\"val\":[");

        for (int i = 0; i < tipos.size(); i++) {
            json.append(i > 0 ? "," : "");
            json.append("{\"v\":\"").append(tipos.get(i).getCodTipoFiliacion());
            json.append("\",\"t\":\"").append(tipos.get(i).getDescripcion().trim()).append("\"}");
        }

        json.append("]}");

        return json.toString();
    }

    /**
     * <p>
     * Indica si el número de documento de identidad correspondiente a la clase
     * de documento es valido (solo número o alfanumérico).</p>
     *
     * @param claseDoc clase del documento del número al cual se evaluara.
     *
     * @param numDoc número de documento que se evaluara.
     *
     * @return {@code true} si acepta solo valores numéricos.
     */
    public Boolean validarNumDocNumerico(String claseDoc, String numDoc, String implicado) {
        if (claseDoc != null
                && (claseDoc.trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))
                || claseDoc.trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD")))) {
            if (!numDoc.matches("\\d+")) {
                ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", this.locale);
                MessageFormat formatter = new MessageFormat("");
                formatter.setLocale(this.locale);

                formatter.applyPattern(mensajesError.getString("error.validar.numdoc.numerico.implicado"));

                Object[] argumentosMensaje = {
                    implicado.equalsIgnoreCase("in") ? mensajesError.getString("label.inscrito")
                    : implicado.equalsIgnoreCase("ec") ? mensajesError.getString("label.contrayentes.el")
                    : implicado.equalsIgnoreCase("lc") ? mensajesError.getString("label.contrayentes.la")
                    : implicado.equalsIgnoreCase("de") ? mensajesError.getString("label.declarante")
                    : implicado.equalsIgnoreCase("pp") ? mensajesError.getString("label.padre")
                    : implicado.equalsIgnoreCase("mm") ? mensajesError.getString("label.madre")
                    : implicado.equalsIgnoreCase("t1") ? mensajesError.getString("label.testigo") + "1"
                    : implicado.equalsIgnoreCase("t2") ? mensajesError.getString("label.testigo") + "2" : ""
                };

                this.msgRespuesta = formatter.format(argumentosMensaje);

                return Boolean.FALSE;
            }
        }

        return Boolean.TRUE;
    }
}
