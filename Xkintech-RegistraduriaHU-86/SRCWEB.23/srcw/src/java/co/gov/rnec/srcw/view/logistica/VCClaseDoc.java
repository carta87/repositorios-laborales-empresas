/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.view.logistica;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.FormularioCampoImplicado;
import co.gov.rnec.srcw.model.FormularioEvento;
import co.gov.rnec.srcw.model.TipoDocRCx;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import co.gov.rnec.srcw.utilities.Utilidades;
import java.util.Date;
import java.util.List;
import javax.servlet.http.HttpServletRequest;

/**
 * <p>
 * Clase encargada de administrar las operaciones sobre la tabla claseDoc.</p>
 * <p>
 * Fecha de Creación: 26/04/2013
 * Fecha Modificacion: 18/01/2016 Sergio Andres Reyes Lopez
 * </p>
 *
 * <p>Modificacion</p>
 * 
 * <p>Se añade el atributo {@link #TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES}</p>
 * 
 * <p>Jose Polo - 2019-02-18</p>
 * 
 * @author Leonardo Reyes - IDSYSTEM
 */
public class VCClaseDoc {

    /**
     * Id del perfil Funcionarios clínicas y hospitales en la tabla {@code SGR_PERFIL}
     */
    public static final String TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES = PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES");
    
    /**
     * Mensaje generado al realizar una operación.
     */
    public String msgRespuesta;

    /**
     * <p>
     * Retorna el mensaje generado al realizar una operación.</p>
     *
     * @return {@link #msgRespuesta}
     */
    public String getMsgRespuesta() {
        return msgRespuesta;
    }

    /**
     * <p>
     * Construye un texto con estructura json con las clases de documentos
     * asociadas a los implicados de un formulario. Cada clase de documento
     * estará asignada al implicado correspondiente.
     * </p>
     * 
     * <p>Ejemplo estructura:</p>
     * <pre><i>{
     *     'clasedoc': [
     *         {'c':'claseDocIFallecido', 'dt': [
     *             {'v':'SI', 't':'Sin Información'},
     *             {'v':'CC', 't':'Cédula de Ciudadanía'}
     *         ]},
     *         {'c':'claseDocDenunciante', 'dt': [
     *             {'v':'CC', 't':'Cédula de Ciudadanía'}
     *         ]}
     *     ]
     * }</i></pre>
     * <br>
     * 
     * <p>Donde:</p>
     * <ul>
     * <li>c: nombre del campo asociado al implicado.</li>
     * <li>dt: contiene la información de cada clase de documento asociada.</li>
     * <li>v: valor que identifica la clase de documento</li>
     * <li>t: texto a mostrar de la clase de documento.</li>
     * </ul>
     * <p>Leonardo Reyes - 2013-04-26.</p>
     *
     * <p>Modificacion</p>
     * 
     * <p>Se modifica la forma en que se valida el perfil del usuario</p>
     * 
     * <p>Jose Polo - 2019-02-18</p>
     * 
     * @param item identificador del ítem del formulario donde se mostraran las
     * clases de documento.
     * @param campos arreglo con los nombres de los campos asociados a cada
     * implicado.
     * @param request petición
     * @return objeto String con las clases de documentos ordenadas en una
     * estructura json.
     */
    public String getClaseDocFormulario(String item, String[] campos, HttpServletRequest request) {
        List<FormularioCampoImplicado> frmCampoImp;
        List<TipoDocRCx> documentos;

        try {
            
            String tipoPerfil;
            SgrUsuario usuario = (SgrUsuario)request.getSession().getAttribute("usuario");
            tipoPerfil = Utilidades.getPerfil(usuario, item);
                            
            JpaGenericController<FormularioCampoImplicado> daoCampoImplicado = new JpaGenericController<FormularioCampoImplicado>(FormularioCampoImplicado.class, JpaGenericController.SRCW);
            JpaGenericController<TipoDocRCx> daoTipoDocRCx = new JpaGenericController<TipoDocRCx>(TipoDocRCx.class, JpaGenericController.SRCW);

            String[] params = {"idItem"};
            StringBuilder json = new StringBuilder("{\"clasedoc\":[");
            TipoDocRCx tipoDoc;
            frmCampoImp = daoCampoImplicado.findQuery("FormularioCampoImplicado.findByFormulario", new String[]{"idItem"}, Integer.parseInt(item));

            if (frmCampoImp != null && !frmCampoImp.isEmpty()) {
                FormularioEvento frmEvento = frmCampoImp.get(0).getFormularioEvento();

                params = new String[]{"tipoRC", "tipoEventoRCx"};
                documentos = daoTipoDocRCx.findQuery("TipoDocRCx.findByEvento", params,
                        frmEvento.getTipoRC(),
                        frmEvento.getTipoEventoRCx());

                if (documentos != null && !documentos.isEmpty()) {
                    String implicado = "";
                    
                    boolean ponerComa = true;
                    boolean ponertipoDoc = true;
                    for (int i = 0; i < documentos.size(); i++) {
                        tipoDoc = documentos.get(i);

                        if (tipoDoc.getAplica()) {
                            if (!implicado.equals(tipoDoc.getImplicado().getCodImplicados())) {
                                ponertipoDoc = false;
                                ponerComa = true;
                                json.append(!implicado.isEmpty() ? "]}," : "");

                                implicado = tipoDoc.getImplicado().getCodImplicados();

                                for (FormularioCampoImplicado f : frmCampoImp) {
                                    if (f.getImplicado().equals(implicado)) {
                                        json.append("{\"c\":\"").append(f.getFormularioCampoImplicadoPK().getCampo().trim()).append("\",\"dt\":[");
                                        break;
                                    }
                                }
                            } else {
                                if(ponerComa){
                                    json.append(",");
                                }
                            }
                            
                            
                            // validacion para la contruccion del json
                            if(tipoPerfil.equals(TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES)){
                                if(!frmEvento.getTipoRC().equals("RCN")){
                                    ponertipoDoc = true;
                                    ponerComa = true;
                                }
                                else if(!frmEvento.getTipoEventoRCx().getCodTipoEventoRCx().equals("IN")){
                                    ponertipoDoc = true;
                                    ponerComa = true;
                                }
                                else if(tipoDoc.getImplicado().getCodImplicados().equals("EI") &&
                                        tipoDoc.getTipoDoc().getClaseDoc().trim().equals("SI")){
                                    
                                    ponertipoDoc = true;
                                    ponerComa = true;
                                }
                                else if(!tipoDoc.getImplicado().getCodImplicados().equals("EI")){
                                    ponertipoDoc = true;
                                    ponerComa = true;
                                }
                                else{
                                    ponerComa = false;
                                }
                            }
                            else{
                                ponertipoDoc = true;
                                ponerComa = true;
                            }
                            
                            if(ponertipoDoc){
                                json.append("{\"v\":\"").append(tipoDoc.getTipoDoc().getClaseDoc().trim()).append("\",");
                                json.append("\"t\":\"").append(tipoDoc.getTipoDoc().getDescripcion().trim()).append("\"}");
                            }
                        }
                    }

                    json.append("]}");
                }
            }

            json.append("]}");

            return json.toString();
        } catch (Exception e) {
            System.out.println(new Date() + " - Error al consultar las clases de documento asociadas a un formulario: " + e.getMessage());
            e.printStackTrace();
            return "";
        }
    }

    /*
     Función para validar el largo máximo de un campo
     según el tipo de documento
     */
    public String validarNumDocClaseMax(String claseDoc, String numDoc) {
        NumDocValidations valNumDoc;
        valNumDoc = new NumDocValidations(null);
        if (valNumDoc.validarNumDocClaseMax(claseDoc, numDoc) == false) {
            return valNumDoc.getMsgResultado();
        }
        if (valNumDoc.validarNumDocClase(claseDoc, numDoc) == false) {
            return valNumDoc.getMsgResultado();
        }
        if (valNumDoc.validarNumDocClaseTipoDato(claseDoc, numDoc) == false) {
            return valNumDoc.getMsgResultado();
        }
        
        return "";

    }
}
