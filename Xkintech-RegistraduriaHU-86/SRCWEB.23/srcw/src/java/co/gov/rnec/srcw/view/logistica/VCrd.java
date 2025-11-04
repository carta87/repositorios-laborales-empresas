/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.view.logistica;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Diligencia;
import co.gov.rnec.srcw.model.TipoDocRD;
import co.gov.rnec.srcw.model.RDDiligenciaAntecedente;
import java.util.List;

/**
 * <p>
 * Clase encargada de administ5rar la presentacion de datos en el formulario del
 * reporte de defuncion
 * <br>
 * Fecha de Creación: 14/01/2013
 * </p>
 *
 * @author Leonardo Herrera Rojas
 */
public class VCrd {

    /**
     * Retorna los tipos de documentos para el Reporte de defuncion
     *
     * @param nombreFrm nombre del combo de selección en el formulario.
     * @param orden orden del combo de selección en el formulario.
     * @param seleccionado que registro se colocara como seleccionado por
     * defecto.
     * @return objeto <code>String</code> con el listado.
     */
    public String getTipoDocRdHtml(String nombreFrm, int orden, String seleccionado) {
        StringBuilder html = new StringBuilder();

        JpaGenericController<TipoDocRD> tipoDocRdDao = new JpaGenericController<TipoDocRD>(TipoDocRD.class, JpaGenericController.SRCW);
        List<TipoDocRD> tipoDocRd = tipoDocRdDao.findEntities();

        html.append("<select name=\"claseDoc").append(nombreFrm).append("\" class=\"ani-normalgrisdiez\" id=\"claseDoc").append(nombreFrm).append("\" onchange=\"mostrarBloque('camposMostrar', this.value);\" ");
        if (orden > 0) {
            html.append("tabindex=\"").append(orden).append("\" ");
        }
        html.append(">");
        html.append("<option value=\"\">Seleccione...</option>");

        if (tipoDocRd != null) {
            for (TipoDocRD p : tipoDocRd) {
                if (p.getAplica() == true) {
                    html.append("<option value=\"").append(p.getTipoDoc()).append("\"");

                    if (p.getTipoDoc().equals(seleccionado)) {
                        html.append("selected=\"selected\"");

                    }
                    html.append(">").append(p.getClaseDoc().getDescripcion()).append("</option>");
                }
            }
        }

        html.append("</select>");

        return html.toString();
    }

    /**
     * Retorna los tipos de documentos para el Reporte de defuncion Crea un
     * control oculto con el tipo de doucmento seleccionado
     *
     * @param nombreFrm nombre del combo de selección en el formulario.
     * @param orden orden del combo de selección en el formulario.
     * @param seleccionado que registro se colocara como seleccionado por
     * defecto.
     * @return objeto <code>String</code> con el listado.
     */
    public String getTipoDocRdSelHtml(String nombreFrm, int orden, String seleccionado) {
        StringBuilder html = new StringBuilder();

        JpaGenericController<TipoDocRD> tipoDocRdDao = new JpaGenericController<TipoDocRD>(TipoDocRD.class, JpaGenericController.SRCW);
        List<TipoDocRD> tipoDocRd = tipoDocRdDao.findEntities();

        html.append("<select name=\"cmbClaseDoc").append(nombreFrm).append("\" class=\"ani-normalgrisdiez\" id=\"cmbClaseDoc").append(nombreFrm).append("\" disabled=\"true\" ");
        if (orden > 0) {
            html.append("tabindex=\"").append(orden).append("\" ");
        }
        html.append(">");
        html.append("<option value=\"\">Seleccione...</option>");

        if (tipoDocRd != null) {
            for (TipoDocRD p : tipoDocRd) {
                if (p.getAplica() == true) {
                    html.append("<option value=\"").append(p.getTipoDoc()).append("\"");

                    if (p.getTipoDoc().equals(seleccionado)) {
                        html.append("selected=\"selected\"");

                    }
                    html.append(">").append(p.getClaseDoc().getDescripcion()).append("</option>");
                }
            }
        }

        html.append("</select>");

        html.append("<input type=\"hidden\"  name=\"claseDoc").append(nombreFrm).append("\" class=\"ani-normalgrisdiez\" id=\"claseDoc").append(nombreFrm).append("\"  value=\"").append(seleccionado).append("\">");

        return html.toString();
    }

    /**
     * Retorna los tipos de diligencia
     *
     * @param nombreFrm nombre del combo de selección en el formulario.
     * @param orden orden del combo de selección en el formulario.
     * @param seleccionado que registro se colocara como seleccionado por
     * defecto.
     * @return objeto <code>String</code> con el listado.
     */
    public String getDiligenciaHtml(String nombreFrm, int orden, String seleccionado, String tipoOficina) {
        StringBuilder html = new StringBuilder();
        Boolean existe;

        JpaGenericController<Diligencia> diligenciaDao = new JpaGenericController<Diligencia>(Diligencia.class, JpaGenericController.SRCW);
        List<Diligencia> diligencia = diligenciaDao.findQuery("Diligencia.findAll", null, null);

        JpaGenericController<RDDiligenciaAntecedente> rdDiligenciaAntecedenteDao = new JpaGenericController<RDDiligenciaAntecedente>(RDDiligenciaAntecedente.class, JpaGenericController.SRCW);
        List<RDDiligenciaAntecedente> rdDiligenciaAntecedente = rdDiligenciaAntecedenteDao.findQuery("RDDiligenciaAntecedente.findAll", null, null);;

        html.append("<select name=\"diligencia").append(nombreFrm).append("\" class=\"ani-normalgrisdiez\" id=\"diligencia").append(nombreFrm).append("\" ");
        if (orden > 0) {
            html.append("tabindex=\"").append(orden).append("\" ");
        }

        html.append("onchange=\"getAntecedente('tipoAntecedente").append(nombreFrm).append("', 23, 0, this.options[this.selectedIndex].value, '" + nombreFrm + "')\" ");
        html.append(">");
        html.append("<option value=\"\">Seleccione...</option>");

        if (diligencia != null) {
            for (Diligencia p : diligencia) {
                existe = false;
                for (RDDiligenciaAntecedente d : rdDiligenciaAntecedente) {
                    if (d.getCodDiligencia().getCodDiligencia().equals(p.getCodDiligencia()) && d.getAplica() == true && d.getTipoOficina().getTipoOficina().equals(tipoOficina)) {
                        existe = true;
                        break;
                    }
                }

                if (existe == true) {


                    html.append("<option value=\"").append(p.getCodDiligencia()).append("\"");

                    if (p.getCodDiligencia().equals(seleccionado)) {
                        html.append("selected=\"selected\"");

                    }
                    html.append(">").append(p.getNombreDiligencia()).append("</option>");
                }
            }
        }

        html.append("</select>");

        return html.toString();
    }

    /**
     * Retorna los tipos de diligencia
     *
     *
     * @param orden orden del combo de selección en el formulario.
     * @param seleccionado que registro se colocara como seleccionado por
     * @param diligencia diligencia a la que aplica el antecedente buscado
     * @param tipoOficina tipo de oficina en la cual se trabaja defecto.
     * @param control control al que aplican los datos
     * @return objeto <code>String</code> con el listado.
     */
    public String getAntecedenteHtml(int orden, String seleccionado, String diligencia, String tipoOficina, String control) {
        StringBuilder html = new StringBuilder();

        JpaGenericController<RDDiligenciaAntecedente> rdDiligenciaAntecedenteDao = new JpaGenericController<RDDiligenciaAntecedente>(RDDiligenciaAntecedente.class, JpaGenericController.SRCW);
        List<RDDiligenciaAntecedente> rdDiligenciaAntecedente = rdDiligenciaAntecedenteDao.findQuery("RDDiligenciaAntecedente.findAll", null, null);;

        html.append("<select name=\"antecedente").append(control.toLowerCase()).append("\" class=\"ani-normalgrisdiez\" id=\"antecedente").append(control.toLowerCase()).append("\" ");
        html.append("onchange=\"mostrarCerMed();\"");

        if (orden > 0) {
            html.append("tabindex=\"").append(orden).append("\" ");
        }

        html.append(">");
        html.append("<option value=\"\">Seleccione...</option>");

        if (rdDiligenciaAntecedente != null) {

            for (RDDiligenciaAntecedente p : rdDiligenciaAntecedente) {

                if (p.getTipoOficina().getTipoOficina().equals(tipoOficina)) {

                    if (p.getCodDiligencia().getCodDiligencia().equals(diligencia) && p.getAplica() == true) {

                        html.append("<option value=\"").append(p.getTipoDocumentoAntecedente().getCodTipoDocAntecedente()).append("\"");
                        if (p.getTipoDocumentoAntecedente().getCodTipoDocAntecedente().equals(seleccionado)) {
                            html.append("selected=\"selected\"");
                        }
                        html.append(">").append(p.getTipoDocumentoAntecedente().getDescripcion()).append("</option>");
                    }
                }

            }
        }
        html.append("</select>");
        return html.toString();
    }

    /**
     * Retorna los tipos de documento para RD
     *
     * @return objeto <code>String</code> con el listado.
     * @author Leonardo Herrera Rojas
     */
    public String getTipoDocRd() {
        StringBuilder json;

        JpaGenericController<TipoDocRD> dao = new JpaGenericController<TipoDocRD>(TipoDocRD.class);
        String[] params = {"aplica"};
        List<TipoDocRD> tipos = dao.findQuery("TipoDocRD.findByAplica", params, true);

        json = new StringBuilder("{\"data\":[");

        for (int i = 0; i < tipos.size(); i++) {
            json.append(i > 0 ? "," : "");
            json.append("{\"v\":\"").append(tipos.get(i).getClaseDoc().getClaseDoc());
            json.append("\",\"t\":\"").append(tipos.get(i).getClaseDoc().getDescripcion()  .trim()).append("\"}");
        }
        json.append("]}");

        return json.toString();
    }
}
