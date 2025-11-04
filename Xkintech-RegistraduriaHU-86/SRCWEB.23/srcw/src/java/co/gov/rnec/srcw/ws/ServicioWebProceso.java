/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.ws;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.AuditoriaDAO;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SgrUsuarioDao;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.AudColumna;
import co.gov.rnec.srcw.model.AudTabla;
import co.gov.rnec.srcw.model.Auditoria;
import co.gov.rnec.srcw.model.Capturafirmahuelladigital;
import co.gov.rnec.srcw.model.DocumentoAntecedente;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.Firmahuelladigital;
import co.gov.rnec.srcw.model.Firmahuellaimplicados;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.Utilidades;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/*import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;*/
/**
 * Administrar los procesos de consulta y actualización de la base de datos a
 * partir de las peticiones hecha al web service
 *
 * @author Leonardo Herrera Rojas - 01-08-2017
 */
public class ServicioWebProceso {

    private String mensaje;

    //Constantes
    private final String TIPO_REGISTRO_NACIMIENTO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO");
    private final String TIPO_REGISTRO_MATRIMONIO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO");
    private final String TIPO_REGISTRO_DEFUNCION = PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION");

    private final String ESTADO_BORRADOR_IMPRESO = PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO");
    private final String ESTADO_BLOQUEADO = PropertyGetter.getConfigProperty("ESTADO_BLOQUEADO");
    private final String ESTADO_AUTORIZADO = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");

    private final String IMPLICADO_DENUNCIANTE = PropertyGetter.getConfigProperty("IMPLICADO_DENUNCIANTE");
    private final String IMPLICADO_TESTIGO1 = PropertyGetter.getConfigProperty("IMPLICADO_TESTIGO1");
    private final String IMPLICADO_TESTIGO2 = PropertyGetter.getConfigProperty("IMPLICADO_TESTIGO2");
    private final String IMPLICADO_EL_PADRE = PropertyGetter.getConfigProperty("IMPLICADO_EL_PADRE");
    private final String IMPLICADO_EL_INSCRITO = PropertyGetter.getConfigProperty("IMPLICADO_EL_INSCRITO");
    private final String IMPLICADO_FIRMA_RUEGO = PropertyGetter.getConfigProperty("IMPLICADO_FIRMA_RUEGO");

    private static final long ID_TABLA_FIRMA_HUELLA_IMPLICADOS = Long.parseLong(PropertyGetter.getConfigProperty("ID_TABLA_FIRMA_HUELLA_IMPLICADOS"));
    private static final long ID_TABLA_FIRMA_HUELLA_DIGITAL = Long.parseLong(PropertyGetter.getConfigProperty("ID_TABLA_FIRMA_HUELLA_DIGITAL"));

    private static final long ID_COLUMNA_RCX = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_RCX"));
    private static final long ID_COLUMNA_FIRMA = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_FIRMA"));
    private static final long ID_COLUMNA_HUELLA = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_HUELLA"));

    AuditoriaDAO auditoriaDao = new AuditoriaDAO();
    SgrUsuarioDao usuarioDao = new SgrUsuarioDao();

    private final String RUTA_ARCHIVOS_ANTECEDENTES = PropertyGetter.getConfigProperty("RUTA_ARCHIVOS_ANTECEDENTES");

    public ServicioWebProceso() {
    }

    /**
     * Valida si existe la persona en la tabla ANI a partir del documento de
     * identidad.
     *
     * @param numDocIdentitad Número del documento de identidad.
     * @return El objeto Ani con los datos encontrados
     *
     * @author Leonardo Herrera Rojas 01-08-2017
     */
    public Ani buscarDocumentoAni(String numDocIdentitad) {
        Ani ani = null;

        try {
            Long.parseLong(numDocIdentitad);
        } catch (NumberFormatException nfe) {
            return ani;
        }

        JpaGenericController<Ani> aniDao = new JpaGenericController<Ani>(Ani.class, JpaGenericController.SRCW);

        ani = aniDao.find(Long.parseLong(numDocIdentitad));

        return ani;
    }

    /**
     * Almacenar en la base de datos la firma y huella del funcionario que
     * autoriza
     *
     * <p>
     * Modificaciones:</p>
     *
     * <ul>
     * <li>se agrega parámetro usuario y se adiciona envio de dos auditorias
     * después de realizar un guardado o una actualización. Cesar David Cañas
     * Gamboa - 2020-01-02</li>
     * </ul>
     *
     * @param oficina Código de la oficina
     * @param numDoc cédula del funcionario
     * @param cargo Tipo de cargo
     * @param firma Imagen de la firma
     * @param huella Imagen de la huella
     * @param usuario Usario que genera el cambio desde la app
     * @return Resultado de la operación
     *
     * Leonardo Herrera Rojas 01-08-2017
     */
    public Boolean guardarFirmaFuncionario(String oficina, String numDoc, String cargo, byte[] firma, byte[] huella, String usuario) {
        mensaje = "";
        JpaGenericController jpa = new JpaGenericController();

        //registro audTabla de firmaHuellaImplicados
        JpaGenericController<AudTabla> audTablaDao = new JpaGenericController<>(AudTabla.class);
        final AudTabla audTabla = audTablaDao.find(ID_TABLA_FIRMA_HUELLA_DIGITAL);

        //registrode audColumna ColumnaRcx
        JpaGenericController<AudColumna> audColumnaDao = new JpaGenericController<>(AudColumna.class);
        final AudColumna audColumnaFirma = audColumnaDao.find(ID_COLUMNA_FIRMA);
        final AudColumna audColumnaHuella = audColumnaDao.find(ID_COLUMNA_HUELLA);

        String firmaActiva;
        String firmaAnterior = null;
        String huellaAnterior = null;
        try {

            //validar las imagenes 
            InputStream inputStreamImagen = new ByteArrayInputStream(firma);
            if (!Utilidades.validarImagen(inputStreamImagen)) {
                mensaje = "Error en la transmisión de la firma del funcionario. Por favor intente nuevamente";
                return false;
            }

            //validar las imagenes 
            inputStreamImagen = new ByteArrayInputStream(huella);
            if (!Utilidades.validarImagen(inputStreamImagen)) {
                mensaje = "Error en la transmisión de la huella del funcionario. Por favor intente nuevamente";
                return false;
            }

            //grabar los datos del registro en a tabla de imagenes 
            JpaGenericController<Capturafirmahuelladigital> jpaCaptura = new JpaGenericController<Capturafirmahuelladigital>(Capturafirmahuelladigital.class);

            //grabar firma
            Capturafirmahuelladigital captura = new Capturafirmahuelladigital();
            BigInteger serial = (BigInteger) jpa.getSerial("capturaFirmaHuellaDigital", "idImagenFirmaHuellaDigital");
            Integer serialFirma = serial.intValue();
            captura.setIdImagenFirmaHuellaDigital(serialFirma);
            captura.setImagen(firma);
            captura.setTipoImagen("F");
            captura.setFechaCarga(new Date());
            captura.setOficina(new Oficina(oficina));
            jpaCaptura.create(captura);

            captura = new Capturafirmahuelladigital();
            serial = (BigInteger) jpa.getSerial("capturaFirmaHuellaDigital", "idImagenFirmaHuellaDigital");
            Integer serialHuella = serial.intValue();
            captura.setIdImagenFirmaHuellaDigital(serialHuella);
            captura.setImagen(huella);
            captura.setTipoImagen("H");
            captura.setFechaCarga(new Date());
            captura.setOficina(new Oficina(oficina));
            jpaCaptura.create(captura);

            //inhabilitar las firmas existentes para la oficina 
            JpaGenericController<Firmahuelladigital> jpaFirmaHuella = new JpaGenericController<Firmahuelladigital>(Firmahuelladigital.class);
            List<Firmahuelladigital> listaFirmaHuella = jpaFirmaHuella.findQuery("Firmahuelladigital.findByCodOficina", new String[]{"codOficina"}, oficina);
            if (listaFirmaHuella == null || listaFirmaHuella.isEmpty()) {
                firmaActiva = "SI";
            } else {
                firmaActiva = "NO";
            }

            //verificar si la persona ya esta registrada en la oficina
            Firmahuelladigital firmaHuella = jpaFirmaHuella.find("Firmahuelladigital.findByNumIdentificacionOficina", new String[]{"numeroIdentificacion", "codOficina"}, numDoc, oficina);
            if (firmaHuella == null) {
                firmaHuella = new Firmahuelladigital();
                firmaHuella.setFirmaActiva(firmaActiva);
            } else {
                firmaAnterior = firmaHuella.getIdCapturaFirma().toString();
                huellaAnterior = firmaHuella.getIdCapturaHuella().toString();
            }
            Ani funcionario = buscarDocumentoAni(numDoc);
            if (firmaActiva.equals("NO")) {
                firmaHuella.setFechaHoraFinal(new Date());
            }
            firmaHuella.setCodOficina(new Oficina(oficina));
            firmaHuella.setClaseDocumento(PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA"));
            firmaHuella.setNumeroIdentificacion(numDoc);
            firmaHuella.setPrimerNombre(funcionario.getANINombre1());
            firmaHuella.setSegundoNombre(funcionario.getANINombre2());
            firmaHuella.setPrimerApellido(funcionario.getANIApellido1());
            firmaHuella.setSegundoApellido(funcionario.getANIApellido2());
            firmaHuella.setCargo(cargo);
            firmaHuella.setFechaHoraCreacion(new Date());
            firmaHuella.setIdCapturaFirma(serialFirma);
            firmaHuella.setIdCapturaHuella(serialHuella);
            if (firmaHuella.getIdfirmaHuellaDigital() == null) {
                jpaFirmaHuella.create(firmaHuella);
            } else {
                jpaFirmaHuella.edit(firmaHuella);
            }

            SgrUsuario usuarioEnviar = usuarioDao.buscarUsuario(usuario);

            Auditoria auditoriaFirma = new Auditoria();
            auditoriaFirma.setFechaCambio(new Date());
            auditoriaFirma.setIdTabla(audTabla);
            auditoriaFirma.setIdColumna(audColumnaFirma);
            auditoriaFirma.setIdUsuario(usuarioEnviar);
            auditoriaFirma.setValorAnterior(firmaAnterior);
            auditoriaFirma.setValorNuevo(firmaHuella.getIdCapturaFirma().toString());
            auditoriaFirma.setIdRegistroModificado(firmaHuella.getIdfirmaHuellaDigital().longValue());
            auditoriaDao.create(auditoriaFirma);

            Auditoria auditoriaHuella = new Auditoria();
            auditoriaHuella.setIdUsuario(usuarioEnviar);
            auditoriaHuella.setValorAnterior(huellaAnterior);
            auditoriaHuella.setValorNuevo(firmaHuella.getIdCapturaHuella().toString());
            auditoriaHuella.setIdTabla(audTabla);
            auditoriaHuella.setIdColumna(audColumnaHuella);
            auditoriaHuella.setIdRegistroModificado(firmaHuella.getIdfirmaHuellaDigital().longValue());
            auditoriaHuella.setFechaCambio(new Date());

            auditoriaDao.create(auditoriaHuella);

            return true;
        } catch (Exception e) {
            Logger.getLogger(ServicioWebProceso.class.getName()).log(Level.SEVERE, null, e);
            mensaje = e.getMessage();
            return false;
        }
    }

    /**
     * Consultar en la base de datos los registros disponibles para captura de
     * imágenes de acuerdo al tipo de registro y fecha de inscripción
     *
     * @param oficina Oficina de consulta
     * @param tipoRcx Tipo de registro
     * @param FechaInscrpcion Fecha de inscripción
     * @return Lista de registros
     *
     * Leonardo Herrera Rojas - 01-08-2017
     *
     * Modificxdo Verificar la existencia de documentos antecedentes cargados de
     * la app y desde la web para que en la app se pueda mostrar mensaje si el
     * documento fue cargado por cualquiera de los dos medios
     *
     * Leonardo Herrera Rojas - 22/08/2019
     */
    public boolean consultaRcxImagen(String oficina, String tipoRcx, String FechaInscrpcion) {
        try {
            String resp = "";

            mensaje = "";
            JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class);
            Oficina oficinaRcx = jpaOficina.find("Oficina.findByCodOficina", new String[]{"codOficina"}, oficina);

            JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
            JpaGenericController<Rcm> jpaRcm = new JpaGenericController<Rcm>(Rcm.class);
            JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
            JpaGenericController<DocumentoAntecedente> jpaDocumentoAntecedente = new JpaGenericController<DocumentoAntecedente>(DocumentoAntecedente.class);

            Date fechaInsc = DateOperations.getFecha(FechaInscrpcion, "dd/MM/yyyy");

            List<Rcd> listaRcd = new ArrayList<>();
            List<Rcm> listaRcm = new ArrayList<>();
            List<Rcn> listaRcn = new ArrayList<>();

            if (tipoRcx.equals(TIPO_REGISTRO_DEFUNCION)) {
                listaRcd = jpaRcd.findQuery("Rcd.findByInOficinaAuEstadoFecIns", new String[]{"oficina", "oficinaAu", "estados", "fechaInscripcion"},
                        oficinaRcx, oficina, Arrays.asList(ESTADO_BORRADOR_IMPRESO), fechaInsc);
                for (Rcd rcd : listaRcd) {
                    resp += rcd.getIdRCD() + "+";
                    resp += DateOperations.getFechaFormateada(rcd.getFechaInscripcion(), "dd/MM/yyyy") + "+";
                    resp += DateOperations.getFechaFormateada(rcd.getFechaDefuncion(), "dd/MM/yyyy") + "+";
                    resp += rcd.getNombre1Fallecido() + " " + rcd.getNombre2Fallecido() + " " + rcd.getApellido1Fallecido() + " " + rcd.getApellido2Fallecido() + "+";
                    resp += rcd.getClaseDocIdentidadFallecido().getClaseDoc() + " " + rcd.getNumDocIdentidadFallecido() + "+";
                    resp += rcd.getTipoDeclarante().toString().equals("N") ? rcd.getNombre1Denunciante() + " " + rcd.getApellido1Denunciante() + "+" : rcd.getTipoDeclaranteJuridico().getDescripcion() + "+";
                    resp += rcd.getDocAntecedente().getCodTipoDocAntecedente() + "+" + rcd.getDocAntecedente().getDescripcion() + "+";
                    if (rcd.getFechaVinculacionAntecedentes() != null) {
                        if (rcd.getOrigenAntecedente().toString().equals("2")) {
                            resp += "Ya se vinculó un documento antecedente mediante la web de SRCW. ;" + DateOperations.getFechaFormateada(rcd.getFechaVinculacionAntecedentes(), "dd/MM/yyyy HH:mm") + "=";
                        } else {
                            resp += " ;" + DateOperations.getFechaFormateada(rcd.getFechaVinculacionAntecedentes(), "dd/MM/yyyy HH:mm") + "=";
                        }
                    } else {
                        resp += " ;No cargado" + "=";
                    }

                    //DocumentoAntecedente documentoAnt = jpaDocumentoAntecedente.find("DocAnt.findByIdTipoRcx", new String[]{"idRcx", "tipoRcx"}, rcd.getIdRCD(), TIPO_REGISTRO_DEFUNCION);
                    //resp += documentoAnt != null ? DateOperations.getFechaFormateada(documentoAnt.getFechaDocCreacion(), "dd/MM/yyyy HH:mm") + "=" : "No cargado" + "=";
                }
            }

            if (tipoRcx.equals(TIPO_REGISTRO_MATRIMONIO)) {
                listaRcm = jpaRcm.findQuery("Rcm.findByInOficinaAuEstadoFecIns", new String[]{"oficina", "oficinaAu", "estados", "fechaInscripcion"},
                        oficinaRcx, oficina, Arrays.asList(ESTADO_BORRADOR_IMPRESO), fechaInsc);
                for (Rcm rcm : listaRcm) {
                    resp += rcm.getIdRCM() + "+";
                    resp += DateOperations.getFechaFormateada(rcm.getFechaInscripcion(), "dd/MM/yyyy") + "+";
                    resp += DateOperations.getFechaFormateada(rcm.getFechaCelebracionMatrimonio(), "dd/MM/yyyy") + "+";
                    resp += rcm.getPrimerNombreContrayente() + " " + rcm.getSegundoNombreContrayente() + " " + rcm.getPrimerApellidoContrayente() + " " + rcm.getSegundoApellidoContrayente() + "+";
                    resp += rcm.getPrimerNombreDeLaContrayente() + " " + rcm.getSegundoNombreDeLaContrayente() + " " + rcm.getPrimerApellidoDeLaContrayente() + " " + rcm.getSegundoApellidoDeLaContrayente() + "+";
                    resp += rcm.getClaseDocContrayente().getClaseDoc() + " " + rcm.getNumDocContrayente() + " - " + rcm.getClaseDocDeLaContrayente().getClaseDoc() + " " + rcm.getNumDocDeLaContrayente() + "+";
                    resp += rcm.getTipoDocAntecedente().getCodTipoDocAntecedente() + "+" + rcm.getTipoDocAntecedente().getDescripcion() + "+";
                    if (rcm.getFechaVinculacionAntecedentes() != null) {
                        if (rcm.getOrigenAntecedente().toString().equals("2")) {
                            resp += "Ya se vinculó un documento antecedente mediante la web de SRCW. ;" + DateOperations.getFechaFormateada(rcm.getFechaVinculacionAntecedentes(), "dd/MM/yyyy HH:mm") + "=";
                        } else {
                            resp += " ;" + DateOperations.getFechaFormateada(rcm.getFechaVinculacionAntecedentes(), "dd/MM/yyyy HH:mm") + "=";
                        }
                    } else {
                        resp += " ;No cargado" + "=";
                    }

                    //DocumentoAntecedente documentoAnt = jpaDocumentoAntecedente.find("DocAnt.findByIdTipoRcx", new String[]{"idRcx", "tipoRcx"}, rcm.getIdRCM(), TIPO_REGISTRO_MATRIMONIO);
                    //resp += documentoAnt != null ? DateOperations.getFechaFormateada(documentoAnt.getFechaDocCreacion(), "dd/MM/yyyy HH:mm") + "=" : "No cargado" + "=";
                }
            }

            if (tipoRcx.equals(TIPO_REGISTRO_NACIMIENTO)) {
                listaRcn = jpaRcn.findQuery("Rcn.findByInOficinaAuEstadoFecIns", new String[]{"oficina", "oficinaAu", "estados", "fechaInscripcion"},
                        oficinaRcx, oficina, Arrays.asList(ESTADO_BORRADOR_IMPRESO), fechaInsc);
                for (Rcn rcn : listaRcn) {
                    resp += rcn.getIdRCN() + "+";
                    resp += DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "dd/MM/yyyy") + "+";
                    resp += DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "dd/MM/yyyy") + "+";
                    resp += rcn.getPrimerNombreInscrito() + " " + rcn.getSegundoNombreInscrito() + " " + rcn.getPrimerApellidoInscrito() + " " + rcn.getSegundoApellidoInscrito() + "+";
                    resp += rcn.getSexo().getDescripcion() + "+";
                    resp += rcn.getTipoDeclarante().toString().equals("N") ? rcn.getPrimerNombreDeclarante() + " " + rcn.getPrimerApellidoDeclarante() + "+" : rcn.getTipoDeclaranteJuridico().getDescripcion() + "+";
                    resp += rcn.getTipoDocAntecedente().getCodTipoDocAntecedente() + "+" + rcn.getTipoDocAntecedente().getDescripcion() + "+";
                    if (rcn.getFechaVinculacionAntecedentes() != null) {
                        if (rcn.getOrigenAntecedente().toString().equals("2")) {
                            resp += "Ya se vinculó un documento antecedente mediante la web de SRCW. ;" + DateOperations.getFechaFormateada(rcn.getFechaVinculacionAntecedentes(), "dd/MM/yyyy HH:mm") + "=";
                        } else {
                            resp += " ;" + DateOperations.getFechaFormateada(rcn.getFechaVinculacionAntecedentes(), "dd/MM/yyyy HH:mm") + "=";
                        }
                    } else {
                        resp += " ;No cargado" + "=";
                    }

                    //DocumentoAntecedente documentoAnt = jpaDocumentoAntecedente.find("DocAnt.findByIdTipoRcx", new String[]{"idRcx", "tipoRcx"}, rcn.getIdRCN(), TIPO_REGISTRO_NACIMIENTO);
                    //resp += documentoAnt != null ? DateOperations.getFechaFormateada(documentoAnt.getFechaDocCreacion(), "dd/MM/yyyy HH:mm") + "=" : "No cargado" + "=";
                }
            }

            mensaje = resp;

            /*JSONObject obj = new JSONObject();
            obj.put("id", "foo");
            obj.put("num", new Integer(100));
            obj.put("balance", new Double(1000.21));
            obj.put("is_vip", new Boolean(true));*/
            return true;
        } catch (Exception e) {
            Logger.getLogger(ServicioWebProceso.class.getName()).log(Level.SEVERE, null, e);
            mensaje = e.getMessage();
            return false;
        }
    }

    /**
     * Consultar en la base de datos la información de los implicados en un
     * registro civil y regresarla como cadena de texto al servicio web
     *
     * @param tipoRcx Tipo de regisro
     * @param idRcx ID del registro
     * @return Información de los implicados
     *
     * Leonardo Herrera Rojas - 01-08-2017
     */
    public boolean cunsultarImplicadosRcx(String tipoRcx, String idRcx) {
        try {
            String resp = "";
            String capturado = "";
            JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
            JpaGenericController<Rcm> jpaRcm = new JpaGenericController<Rcm>(Rcm.class);
            JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
            JpaGenericController<Firmahuellaimplicados> jpaImplicados = new JpaGenericController<Firmahuellaimplicados>(Firmahuellaimplicados.class);

            if (tipoRcx.equals(TIPO_REGISTRO_DEFUNCION)) {
                Rcd rcd = jpaRcd.find(Integer.parseInt(idRcx));
                if (rcd.getTipoDeclarante().toString().equals("N")) {
                    Firmahuellaimplicados implicadoImagen = jpaImplicados.find("Firmahuellaimplicados.findByIdTipoRcx", new String[]{"idRcx", "tipoRcx", "tipoImplicado"}, Integer.parseInt(idRcx), tipoRcx, IMPLICADO_DENUNCIANTE);
                    capturado = implicadoImagen != null ? DateOperations.getFechaFormateada(implicadoImagen.getFechaYhoraCreacion(), "dd/MM/yyyy HH:mm") : "No capturado";
                    resp += IMPLICADO_DENUNCIANTE + "+" + rcd.getClaseDocIdentidadDenunciante().getClaseDoc() + "+" + rcd.getNumDocIdentidadDenunciante() + "+" + rcd.getNombre1Denunciante() + "+" + rcd.getNombre2Denunciante() + "+" + rcd.getApellido1Denunciante() + "+" + rcd.getApellido2Denunciante() + "+" + capturado + "=";
                }

                if (!rcd.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                    Firmahuellaimplicados implicadoImagen = jpaImplicados.find("Firmahuellaimplicados.findByIdTipoRcx", new String[]{"idRcx", "tipoRcx", "tipoImplicado"}, idRcx, tipoRcx, IMPLICADO_TESTIGO1);
                    capturado = implicadoImagen != null ? DateOperations.getFechaFormateada(implicadoImagen.getFechaYhoraCreacion(), "dd/MM/yyyy HH:mm") : "No capturado";
                    resp += IMPLICADO_TESTIGO1 + "+" + rcd.getClaseDocIdentidadTestigo1().getClaseDoc() + "+" + rcd.getNumDocIdentidadTestigo1() + "+" + rcd.getNombre1Testigo1() + "+" + rcd.getNombre2Testigo1() + "+" + rcd.getApellido1Testigo1() + "+" + rcd.getApellido2Testigo1() + "+" + capturado + "=";
                }

                if (!rcd.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                    Firmahuellaimplicados implicadoImagen = jpaImplicados.find("Firmahuellaimplicados.findByIdTipoRcx", new String[]{"idRcx", "tipoRcx", "tipoImplicado"}, Integer.parseInt(idRcx), tipoRcx, IMPLICADO_TESTIGO2);
                    capturado = implicadoImagen != null ? DateOperations.getFechaFormateada(implicadoImagen.getFechaYhoraCreacion(), "dd/MM/yyyy HH:mm") : "No capturado";
                    resp += IMPLICADO_TESTIGO2 + "+" + rcd.getClaseDocIdentidadTestigo2().getClaseDoc() + "+" + rcd.getNumDocIdentidadTestigo2() + "+" + rcd.getNombre1Testigo2() + "+" + rcd.getNombre2Testigo2() + "+" + rcd.getApellido1Testigo2() + "+" + rcd.getApellido2Testigo2() + "+" + capturado + "=";
                }

            }

            if (tipoRcx.equals(TIPO_REGISTRO_MATRIMONIO)) {
                Rcm rcm = jpaRcm.find(Integer.parseInt(idRcx));
                if (rcm.getTipoDeclarante().toString().equals("N")) {
                    Firmahuellaimplicados implicadoImagen = jpaImplicados.find("Firmahuellaimplicados.findByIdTipoRcx", new String[]{"idRcx", "tipoRcx", "tipoImplicado"}, Integer.parseInt(idRcx), tipoRcx, IMPLICADO_DENUNCIANTE);
                    capturado = implicadoImagen != null ? DateOperations.getFechaFormateada(implicadoImagen.getFechaYhoraCreacion(), "dd/MM/yyyy HH:mm") : "No capturado";
                    resp += IMPLICADO_DENUNCIANTE + "+" + rcm.getClaseDocDeclarante().getClaseDoc() + "+" + rcm.getNumDocDeclarante() + "+" + rcm.getPrimerNombreDenunciante() + "+" + rcm.getSegundoNombreDenunciante() + "+" + rcm.getPrimerApellidoDenunciante() + "+" + rcm.getSegundoApellidoDenunciante() + "+" + capturado + "=";
                }
            }

            if (tipoRcx.equals(TIPO_REGISTRO_NACIMIENTO)) {
                Rcn rcn = jpaRcn.find(Integer.parseInt(idRcx));
                if (rcn.getTipoDeclarante().toString().equals("N")) {
                    Firmahuellaimplicados implicadoImagen = jpaImplicados.find("Firmahuellaimplicados.findByIdTipoRcx", new String[]{"idRcx", "tipoRcx", "tipoImplicado"}, Integer.parseInt(idRcx), tipoRcx, IMPLICADO_DENUNCIANTE);
                    capturado = implicadoImagen != null ? DateOperations.getFechaFormateada(implicadoImagen.getFechaYhoraCreacion(), "dd/MM/yyyy HH:mm") : "No capturado";
                    resp += IMPLICADO_DENUNCIANTE + "+" + rcn.getClaseDocIdentidadDeclarante().getClaseDoc() + "+" + rcn.getNumDocIdentidadDeclarante() + "+" + rcn.getPrimerNombreDeclarante() + "+" + rcn.getSegundoNombreDeclarante() + "+" + rcn.getPrimerApellidoDeclarante() + "+" + rcn.getSegundoApellidoDeclarante() + "+" + capturado + "=";
                }

                if (!rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                    Firmahuellaimplicados implicadoImagen = jpaImplicados.find("Firmahuellaimplicados.findByIdTipoRcx", new String[]{"idRcx", "tipoRcx", "tipoImplicado"}, Integer.parseInt(idRcx), tipoRcx, IMPLICADO_TESTIGO1);
                    capturado = implicadoImagen != null ? DateOperations.getFechaFormateada(implicadoImagen.getFechaYhoraCreacion(), "dd/MM/yyyy HH:mm") : "No capturado";
                    resp += IMPLICADO_TESTIGO1 + "+" + rcn.getClaseDocIdentidadTestigo1().getClaseDoc() + "+" + rcn.getNumDocIdentidadTestigo1() + "+" + rcn.getPrimerNombreTestigo1() + "+" + rcn.getSegundoNombreTestigo1() + "+" + rcn.getPrimerApellidoTestigo1() + "+" + rcn.getSegundoApellidoTestigo1() + "+" + capturado + "=";
                }

                if (!rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                    Firmahuellaimplicados implicadoImagen = jpaImplicados.find("Firmahuellaimplicados.findByIdTipoRcx", new String[]{"idRcx", "tipoRcx", "tipoImplicado"}, Integer.parseInt(idRcx), tipoRcx, IMPLICADO_TESTIGO2);
                    capturado = implicadoImagen != null ? DateOperations.getFechaFormateada(implicadoImagen.getFechaYhoraCreacion(), "dd/MM/yyyy HH:mm") : "No capturado";
                    resp += IMPLICADO_TESTIGO2 + "+" + rcn.getClaseDocIdentidadTestigo2().getClaseDoc() + "+" + rcn.getNumDocIdentidadTestigo2() + "+" + rcn.getPrimerNombreTestigo2() + "+" + rcn.getSegundoNombreTestigo2() + "+" + rcn.getPrimerApellidoTestigo2() + "+" + rcn.getSegundoApellidoTestigo2() + "+" + capturado + "=";
                }

                if (rcn.getReconocimientoPaterno() != null) {
                    if (rcn.getReconocimientoPaterno().toString().equals("1") || rcn.getReconocimientoPaterno().toString().equals(PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_RECONOCIDO"))) {
                        if (rcn.getTipoDeclarante().toString().equals("N")) {
                            if (!rcn.getNumDocIdentidadDeclarante().equals(rcn.getNumeroDocIdentidadPadre())) {
                                Firmahuellaimplicados implicadoImagen = jpaImplicados.find("Firmahuellaimplicados.findByIdTipoRcx", new String[]{"idRcx", "tipoRcx", "tipoImplicado"}, Integer.parseInt(idRcx), tipoRcx, IMPLICADO_EL_PADRE);
                                capturado = implicadoImagen != null ? DateOperations.getFechaFormateada(implicadoImagen.getFechaYhoraCreacion(), "dd/MM/yyyy HH:mm") : "No capturado";
                                resp += IMPLICADO_EL_PADRE + "+" + rcn.getClaseDocIdentidadPadre().getClaseDoc() + "+" + rcn.getNumeroDocIdentidadPadre() + "+" + rcn.getPrimerNombrePadre() + "+" + rcn.getSegundoNombrePadre() + "+" + rcn.getPrimerApellidoPadre() + "+" + rcn.getSegundoApellidoPadre() + "+" + capturado + "=";
                            }
                        } else {
                            Firmahuellaimplicados implicadoImagen = jpaImplicados.find("Firmahuellaimplicados.findByIdTipoRcx", new String[]{"idRcx", "tipoRcx", "tipoImplicado"}, Integer.parseInt(idRcx), tipoRcx, IMPLICADO_EL_PADRE);
                            capturado = implicadoImagen != null ? DateOperations.getFechaFormateada(implicadoImagen.getFechaYhoraCreacion(), "dd/MM/yyyy HH:mm") : "No capturado";
                            resp += IMPLICADO_EL_PADRE + "+" + rcn.getClaseDocIdentidadPadre().getClaseDoc() + "+" + rcn.getNumeroDocIdentidadPadre() + "+" + rcn.getPrimerNombrePadre() + "+" + rcn.getSegundoNombrePadre() + "+" + rcn.getPrimerApellidoPadre() + "+" + rcn.getSegundoApellidoPadre() + "+" + capturado + "=";
                        }
                    }
                }

                Firmahuellaimplicados implicadoImagen = jpaImplicados.find("Firmahuellaimplicados.findByIdTipoRcx", new String[]{"idRcx", "tipoRcx", "tipoImplicado"}, Integer.parseInt(idRcx), tipoRcx, IMPLICADO_EL_INSCRITO);
                capturado = implicadoImagen != null ? DateOperations.getFechaFormateada(implicadoImagen.getFechaYhoraCreacion(), "dd/MM/yyyy HH:mm") : "No capturado";
                resp += IMPLICADO_EL_INSCRITO + "+" + rcn.getClaseDocIdentidadInscrito().getClaseDoc() + "+" + rcn.getNumeroDocIdentidadInscrito() + "+" + rcn.getPrimerNombreInscrito() + "+" + rcn.getSegundoNombreInscrito() + "+" + rcn.getPrimerApellidoInscrito() + "+" + rcn.getSegundoApellidoInscrito() + "+" + capturado + "=";

            }

            Firmahuellaimplicados implicadoImagen = jpaImplicados.find("Firmahuellaimplicados.findByIdTipoRcx", new String[]{"idRcx", "tipoRcx", "tipoImplicado"}, Integer.parseInt(idRcx), tipoRcx, IMPLICADO_FIRMA_RUEGO);
            capturado = implicadoImagen != null ? DateOperations.getFechaFormateada(implicadoImagen.getFechaYhoraCreacion(), "dd/MM/yyyy HH:mm") : "No capturado";
            if (implicadoImagen != null) {
                resp += IMPLICADO_FIRMA_RUEGO + "+" + implicadoImagen.getClaseDocumento() + "+" + implicadoImagen.getDocumentoIdentidad() + "+" + implicadoImagen.getPrimerNombre() + "+" + implicadoImagen.getSegundoNombre() + "+" + implicadoImagen.getPrimerApellido() + "+" + implicadoImagen.getSegundoApellido() + "+" + capturado + "+" + implicadoImagen.getDomicilio() + "=";
            } else {
                resp += IMPLICADO_FIRMA_RUEGO + "+" + "" + "+" + "" + "+" + "" + "+" + "" + "+" + "" + "+" + "" + "+" + capturado + "+" + "-" + "=";
            }

            mensaje = resp;
            return true;
        } catch (Exception e) {
            Logger.getLogger(ServicioWebProceso.class.getName()).log(Level.SEVERE, null, e);
            mensaje = e.getMessage();
            return false;
        }
    }

    /**
     * Almacenar en la base de datos las imágenes transmitidas desde el servicio
     * web para las implicados en el registro
     *
     * <p>
     * Modificado:</p>
     * <ul>
     * <li>Almacenar en la base de datos el tipo de dedo seleccionado durante la
     * captura de las huellas del implicado. Leonardo Herrera Rojas
     * 28-08-2019</li>
     *
     * <li>Se adiciona envió de auditoria en el proceso de guardar. Cesar David
     * Cañas Gamboa - 2020-01-02</li>
     * </ul>
     *
     *
     *
     * @param tipoRcx Tipo de registro
     * @param idRcx ID del registro
     * @param implicado Clase de implicado
     * @param claseDoc Clase de documento de identidad
     * @param numDoc Número de documento
     * @param nombre1 Primer nombre
     * @param nombre2 Segundo Nombre
     * @param Apellido1 Primer apellido
     * @param Apellido2 Segundo apellido
     * @param firma imagen de firma
     * @param difFirma dificultad de firma
     * @param HuellaDer Huella derecha
     * @param difHuellaDer Dificultad huella
     * @param HuellaIzq Huella izquierda
     * @param difHuellaIzq Dificultad huella
     * @param HuellaPlan Huella plantar
     * @param difHuellaPlan Dificultad huella
     * @param domicilio dirección de firma a ruego
     * @param usuario Ussuario
     * @param oficina Oficina
     * @return Resultado de la operación
     *
     * Leonardo Herrera Rojas - 01-08-2017
     *
     */
    public boolean guardarFirmaHuellaImplicado(String tipoRcx, String idRcx, String implicado, String claseDoc, String numDoc, String nombre1, String nombre2, String Apellido1, String Apellido2, byte[] firma, String difFirma, byte[] HuellaDer, String difHuellaDer, String dedoDer, byte[] HuellaIzq, String difHuellaIzq, String dedoIzq, byte[] HuellaPlan, String difHuellaPlan, String domicilio, String usuario, String oficina) {
        try {
            mensaje = "";
            JpaGenericController jpa = new JpaGenericController();
            Integer idFirma = null;
            Integer idHuellaDer = null;
            Integer idHuellaIzq = null;
            Integer idHuellaPlan = null;
            Long idRcxFirmaHuellaImplicado = null;

            //validar las imagenes 
            InputStream inputStreamImagen;
            if (firma != null) {
                inputStreamImagen = new ByteArrayInputStream(firma);
                if (!Utilidades.validarImagen(inputStreamImagen)) {
                    mensaje = "Error en la transmisión de la firma del implicado. Por favor intente nuevamente";
                    return false;
                }
            }

            if (HuellaIzq != null) {
                inputStreamImagen = new ByteArrayInputStream(HuellaIzq);
                if (!Utilidades.validarImagen(inputStreamImagen)) {
                    mensaje = "Error en la transmisión de la huella digital izquierda del implicado. Por favor intente nuevamente";
                    return false;
                }
            }

            if (HuellaDer != null) {
                inputStreamImagen = new ByteArrayInputStream(HuellaDer);
                if (!Utilidades.validarImagen(inputStreamImagen)) {
                    mensaje = "Error en la transmisión de la huella digital derecha del implicado. Por favor intente nuevamente";
                    return false;
                }
            }
            
            if (HuellaPlan != null) {
                inputStreamImagen = new ByteArrayInputStream(HuellaPlan);
                if (!Utilidades.validarImagen(inputStreamImagen)) {
                    mensaje = "Error en la transmisión de la huella platar del implicado. Por favor intente nuevamente";
                    return false;
                }
            }

            //registro audTabla de firmaHuellaImplicados
            JpaGenericController<AudTabla> audTablaDao = new JpaGenericController<>(AudTabla.class);
            final AudTabla audTabla = audTablaDao.find(ID_TABLA_FIRMA_HUELLA_IMPLICADOS);

            //registrode audColumna ColumnaRcx
            JpaGenericController<AudColumna> audColumnaDao = new JpaGenericController<>(AudColumna.class);
            final AudColumna audColumna = audColumnaDao.find(ID_COLUMNA_RCX);

            
            //Si ya hay un registro para el implicado, eliminarlo junto con sus imagenes asociadas
            JpaGenericController<Firmahuellaimplicados> jpaImplicados = new JpaGenericController<Firmahuellaimplicados>(Firmahuellaimplicados.class);
            JpaGenericController<Capturafirmahuelladigital> jpaCaptura = new JpaGenericController<Capturafirmahuelladigital>(Capturafirmahuelladigital.class);
            Firmahuellaimplicados implicadoImagen = jpaImplicados.find("Firmahuellaimplicados.findByIdTipoRcx", new String[]{"idRcx", "tipoRcx", "tipoImplicado"}, Integer.parseInt(idRcx), tipoRcx, implicado);
            if (implicadoImagen != null) {
                if (implicadoImagen.getHuellaImagen() != null) {
                    jpaCaptura.destroy(implicadoImagen.getHuellaImagen());
                }

                if (implicadoImagen.getHuellaImagenIzq() != null) {
                    jpaCaptura.destroy(implicadoImagen.getHuellaImagenIzq());
                }

                if (implicadoImagen.getFirmaImagen() != null) {
                    jpaCaptura.destroy(implicadoImagen.getFirmaImagen());
                }

                if (implicadoImagen.getPlantarImagen() != null) {
                    jpaCaptura.destroy(implicadoImagen.getPlantarImagen());
                }

                // Se obtiene el id antes de ser eliminado
                idRcxFirmaHuellaImplicado = implicadoImagen.getIdRcx().longValue();

                jpaImplicados.destroy(implicadoImagen.getIdfirmaHuellaImplicados());
            }

            //Validar información del firmante a ruego
            if (implicado.equals(PropertyGetter.getConfigProperty("IMPLICADO_FIRMA_RUEGO"))) {
                if (claseDoc.equals(PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA"))) {
                    Ani ani = buscarDocumentoAni(numDoc);
                    if (ani == null) {
                        mensaje = "El documento del firmante a ruego no existe en ANI";
                        return false;
                    }
                }
            }
            //grabar los datos del registro en a tabla de imagenes 

            //Guardar las imagenenes en la base de datos
            if (firma != null) {
                Capturafirmahuelladigital captura = new Capturafirmahuelladigital();
                BigInteger serial = (BigInteger) jpa.getSerial("capturaFirmaHuellaDigital", "idImagenFirmaHuellaDigital");
                idFirma = serial.intValue();
                captura.setIdImagenFirmaHuellaDigital(idFirma);
                captura.setImagen(firma);
                captura.setTipoImagen("F");
                captura.setFechaCarga(new Date());
                captura.setOficina(new Oficina(oficina));
                jpaCaptura.create(captura);
            }

            if (HuellaDer != null) {
                Capturafirmahuelladigital captura = new Capturafirmahuelladigital();
                BigInteger serial = (BigInteger) jpa.getSerial("capturaFirmaHuellaDigital", "idImagenFirmaHuellaDigital");
                idHuellaDer = serial.intValue();
                captura.setIdImagenFirmaHuellaDigital(idHuellaDer);
                captura.setImagen(HuellaDer);
                captura.setTipoImagen("H");
                captura.setFechaCarga(new Date());
                captura.setOficina(new Oficina(oficina));
                captura.setDedo(Integer.parseInt(dedoDer));
                jpaCaptura.create(captura);
            }

            if (HuellaIzq != null) {
                Capturafirmahuelladigital captura = new Capturafirmahuelladigital();
                BigInteger serial = (BigInteger) jpa.getSerial("capturaFirmaHuellaDigital", "idImagenFirmaHuellaDigital");
                idHuellaIzq = serial.intValue();
                captura.setIdImagenFirmaHuellaDigital(idHuellaIzq);
                captura.setImagen(HuellaIzq);
                captura.setTipoImagen("H");
                captura.setFechaCarga(new Date());
                captura.setOficina(new Oficina(oficina));
                captura.setDedo(Integer.parseInt(dedoIzq));
                jpaCaptura.create(captura);
            }

            if (HuellaPlan != null) {
                Capturafirmahuelladigital captura = new Capturafirmahuelladigital();
                BigInteger serial = (BigInteger) jpa.getSerial("capturaFirmaHuellaDigital", "idImagenFirmaHuellaDigital");
                idHuellaPlan = serial.intValue();
                captura.setIdImagenFirmaHuellaDigital(idHuellaPlan);
                captura.setImagen(HuellaPlan);
                captura.setTipoImagen("P");
                captura.setFechaCarga(new Date());
                captura.setOficina(new Oficina(oficina));
                jpaCaptura.create(captura);
            }

            implicadoImagen = new Firmahuellaimplicados();
            implicadoImagen.setClaseDocumento(claseDoc);
            implicadoImagen.setDocumentoIdentidad(numDoc);
            implicadoImagen.setPrimerNombre(nombre1);
            implicadoImagen.setSegundoNombre(nombre2);
            implicadoImagen.setPrimerApellido(Apellido1);
            implicadoImagen.setSegundoApellido(Apellido2);
            implicadoImagen.setFechaYhoraCreacion(new Date());
            implicadoImagen.setAutorLogueado(usuario);
            implicadoImagen.setHuellaImagen(idHuellaDer);
            implicadoImagen.setDificultadHuella(difHuellaDer);
            implicadoImagen.setHuellaImagenIzq(idHuellaIzq);
            implicadoImagen.setDificultadHuellaIzq(difHuellaIzq);
            implicadoImagen.setFirmaImagen(idFirma);
            implicadoImagen.setDificultadFirma(difFirma);
            implicadoImagen.setPlantarImagen(idHuellaPlan);
            implicadoImagen.setDificultadPlantar(difHuellaPlan);
            implicadoImagen.setFirmaRuego(false);
            implicadoImagen.setTipoRcx(tipoRcx);
            implicadoImagen.setIdRcx(Integer.parseInt(idRcx));
            implicadoImagen.setTipoImplicado(implicado);
            implicadoImagen.setDomicilio(domicilio);
            jpaImplicados.create(implicadoImagen);

            //para RCN si el declarante es el mismo padre insertar el registro con las imagenes
            if (tipoRcx.equals(TIPO_REGISTRO_NACIMIENTO) && implicado.equals(IMPLICADO_DENUNCIANTE)) {
                JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
                Rcn rcn = jpaRcn.find(Integer.parseInt(idRcx));
                if (rcn.getReconocimientoPaterno() != null) {
                    if (rcn.getReconocimientoPaterno().toString().equals("1") || rcn.getReconocimientoPaterno().toString().equals(PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_RECONOCIDO"))) {
                        if (rcn.getTipoDeclarante().toString().equals("N")) {
                            if (rcn.getNumDocIdentidadDeclarante().equals(rcn.getNumeroDocIdentidadPadre())) {
                                implicadoImagen = new Firmahuellaimplicados();
                                implicadoImagen.setClaseDocumento(claseDoc);
                                implicadoImagen.setDocumentoIdentidad(numDoc);
                                implicadoImagen.setPrimerNombre(nombre1);
                                implicadoImagen.setSegundoNombre(nombre2);
                                implicadoImagen.setPrimerApellido(Apellido1);
                                implicadoImagen.setSegundoApellido(Apellido2);
                                implicadoImagen.setFechaYhoraCreacion(new Date());
                                implicadoImagen.setAutorLogueado(usuario);
                                implicadoImagen.setHuellaImagen(idHuellaDer);
                                implicadoImagen.setDificultadHuella(difHuellaDer);
                                implicadoImagen.setHuellaImagenIzq(idHuellaIzq);
                                implicadoImagen.setDificultadHuellaIzq(difHuellaIzq);
                                implicadoImagen.setFirmaImagen(idFirma);
                                implicadoImagen.setDificultadFirma(difFirma);
                                implicadoImagen.setPlantarImagen(idHuellaPlan);
                                implicadoImagen.setDificultadPlantar(difHuellaPlan);
                                implicadoImagen.setFirmaRuego(false);
                                implicadoImagen.setTipoRcx(tipoRcx);
                                implicadoImagen.setIdRcx(Integer.parseInt(idRcx));
                                implicadoImagen.setTipoImplicado(IMPLICADO_EL_PADRE);
                                implicadoImagen.setDomicilio(domicilio);
                                jpaImplicados.create(implicadoImagen);
                                mensaje = "Información actualizada correctamente";
                            }
                        }
                    }
                }
            }

            //Consulta Usuario
            final SgrUsuario u = usuarioDao.buscarUsuario(implicadoImagen.getAutorLogueado());

            //Se actualiza o se crea la auditoria
            Auditoria enviarAuditoria = new Auditoria();
            enviarAuditoria.setIdUsuario(u);
            enviarAuditoria.setFechaCambio(new Date());
            enviarAuditoria.setIdTabla(audTabla);
            enviarAuditoria.setIdColumna(audColumna);
            enviarAuditoria.setIdRegistroModificado(implicadoImagen.getIdRcx().longValue());
            auditoriaDao.create(enviarAuditoria);

            mensaje = "Información actualizada correctamente";
            return true;
        } catch (Exception e) {
            Logger.getLogger(ServicioWebProceso.class.getName()).log(Level.SEVERE, null, e);
            mensaje = e.getMessage();
            return false;
        }
    }

    /**
     * Almacenar en la base de datos el documento antecedente en formato PDF
     * transmitido desde del servicio web
     *
     * @param tipoRcx Tipo de registro
     * @param idRcx ID del registro
     * @param oficina Oficina
     * @param tipoDoc Tipo documento antecedente
     * @param documento Imagen
     * @return Resultado de la operación
     *
     * Leonardo Herrera Rojas - 01-08-2017
     */
    public boolean guardarDocAntecedente(String tipoRcx, String idRcx, String oficina, String tipoDoc, byte[] documento, String userLogin) {
        try {
            mensaje = "";

            JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
            JpaGenericController<Rcm> jpaRcm = new JpaGenericController<Rcm>(Rcm.class);
            JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);

            String carpeta = "";
            String archivo = "";
            if (tipoRcx.equals(TIPO_REGISTRO_DEFUNCION)) {
                Rcd registro = jpaRcd.find(Integer.parseInt(idRcx));
                carpeta = RUTA_ARCHIVOS_ANTECEDENTES + "/" + registro.getCodOficinaRCD().getCodOficina() + "/" + TIPO_REGISTRO_DEFUNCION;
                archivo = registro.getIdRCD() + "_" + DateOperations.getFechaFormateada(registro.getFechaInscripcion(), "yyyyMMdd") + ".pdf";
            }

            if (tipoRcx.equals(TIPO_REGISTRO_MATRIMONIO)) {
                Rcm registro = jpaRcm.find(Integer.parseInt(idRcx));
                carpeta = RUTA_ARCHIVOS_ANTECEDENTES + "/" + registro.getCodOficinaRCM().getCodOficina() + "/" + TIPO_REGISTRO_MATRIMONIO;
                archivo = registro.getIdRCM() + "_" + DateOperations.getFechaFormateada(registro.getFechaInscripcion(), "yyyyMMdd") + ".pdf";
            }

            if (tipoRcx.equals(TIPO_REGISTRO_NACIMIENTO)) {
                Rcn registro = jpaRcn.find(Integer.parseInt(idRcx));
                carpeta = RUTA_ARCHIVOS_ANTECEDENTES + "/" + registro.getCodOficina().getCodOficina() + "/" + TIPO_REGISTRO_NACIMIENTO;
                archivo = registro.getIdRCN() + "_" + DateOperations.getFechaFormateada(registro.getFechaInscripcion(), "yyyyMMdd") + ".pdf";
            }

            File destino = new File(carpeta);
            if (!destino.exists()) {
                destino.mkdirs();
            }

            File fichero = new File(carpeta + "/" + archivo);
            FileOutputStream archivoSalida = new FileOutputStream(fichero, false);
            archivoSalida.write(documento);
            archivoSalida.close();

            if (tipoRcx.equals(TIPO_REGISTRO_DEFUNCION)) {
                Rcd registro = jpaRcd.find(Integer.parseInt(idRcx));
                registro.setImagenAntecedentes(archivo);
                registro.setFechaVinculacionAntecedentes(new Date());
                registro.setOrigenAntecedente(1);
                registro.setUsuarioVinculacionAntecedentes(userLogin);
                jpaRcd.edit(registro);
            }

            if (tipoRcx.equals(TIPO_REGISTRO_MATRIMONIO)) {
                Rcm registro = jpaRcm.find(Integer.parseInt(idRcx));
                registro.setImagenAntecedentes(archivo);
                registro.setFechaVinculacionAntecedentes(new Date());
                registro.setOrigenAntecedente(1);
                registro.setUsuarioVinculacionAntecedentes(userLogin);
                jpaRcm.edit(registro);
            }

            if (tipoRcx.equals(TIPO_REGISTRO_NACIMIENTO)) {
                Rcn registro = jpaRcn.find(Integer.parseInt(idRcx));
                registro.setImagenAntecedentes(archivo);
                registro.setFechaVinculacionAntecedentes(new Date());
                registro.setOrigenAntecedente(1);
                registro.setUsuarioVinculacionAntecedentes(userLogin);
                jpaRcn.edit(registro);
            }

            mensaje = "Información actualizada correctamente";
            return true;
        } catch (Exception e) {
            Logger.getLogger(ServicioWebProceso.class.getName()).log(Level.SEVERE, null, e);
            mensaje = e.getMessage();
            return false;
        }
    }

    /**
     * Consultar en la base de datos los registros disponibles para captura de
     * imágenes de acuerdo al tipo de registro y fecha de inscripción
     *
     * @param oficina Oficina de consulta
     * @param tipoRcx Tipo de registro
     * @param FechaInscrpcion Fecha de inscripción
     * @return Lista de registros
     *
     * Leonardo Herrera Rojas - 01-08-2017
     */
    public boolean consultaRcxFirma(String oficina, String tipoRcx, String FechaInscrpcion) {
        try {
            String resp = "";

            mensaje = "";
            JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class);
            Oficina oficinaRcx = jpaOficina.find("Oficina.findByCodOficina", new String[]{"codOficina"}, oficina);

            JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
            JpaGenericController<Rcm> jpaRcm = new JpaGenericController<Rcm>(Rcm.class);
            JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
            JpaGenericController<DocumentoAntecedente> jpaDocumentoAntecedente = new JpaGenericController<DocumentoAntecedente>(DocumentoAntecedente.class);

            Date fechaInsc = DateOperations.getFecha(FechaInscrpcion, "dd/MM/yyyy");

            List<Rcd> listaRcd = new ArrayList<>();
            List<Rcm> listaRcm = new ArrayList<>();
            List<Rcn> listaRcn = new ArrayList<>();

            if (tipoRcx.equals(TIPO_REGISTRO_DEFUNCION)) {
                listaRcd = jpaRcd.findQuery("Rcd.findByInOficinaAuEstadoFecIns", new String[]{"oficina", "oficinaAu", "estados", "fechaInscripcion"},
                        oficinaRcx, oficina, Arrays.asList(ESTADO_BLOQUEADO), fechaInsc);
                for (Rcd rcd : listaRcd) {
                    resp += rcd.getIdRCD() + "+";
                    resp += DateOperations.getFechaFormateada(rcd.getFechaInscripcion(), "dd/MM/yyyy") + "+";
                    resp += DateOperations.getFechaFormateada(rcd.getFechaDefuncion(), "dd/MM/yyyy") + "+";
                    resp += rcd.getNombre1Fallecido() + " " + rcd.getNombre2Fallecido() + " " + rcd.getApellido1Fallecido() + " " + rcd.getApellido2Fallecido() + "+";
                    resp += rcd.getClaseDocIdentidadFallecido().getClaseDoc() + " " + rcd.getNumDocIdentidadFallecido() + "+";
                    resp += rcd.getTipoDeclarante().toString().equals("N") ? rcd.getNombre1Denunciante() + " " + rcd.getApellido1Denunciante() + "+" : rcd.getTipoDeclaranteJuridico().getDescripcion() + "+";
                    resp += rcd.getDocAntecedente().getCodTipoDocAntecedente() + "+" + rcd.getDocAntecedente().getDescripcion() + "+";
                    resp += rcd.getSerial() + "=";

                }
            }

            if (tipoRcx.equals(TIPO_REGISTRO_MATRIMONIO)) {
                listaRcm = jpaRcm.findQuery("Rcm.findByInOficinaAuEstadoFecIns", new String[]{"oficina", "oficinaAu", "estados", "fechaInscripcion"},
                        oficinaRcx, oficina, Arrays.asList(ESTADO_BLOQUEADO), fechaInsc);
                for (Rcm rcm : listaRcm) {
                    resp += rcm.getIdRCM() + "+";
                    resp += DateOperations.getFechaFormateada(rcm.getFechaInscripcion(), "dd/MM/yyyy") + "+";
                    resp += DateOperations.getFechaFormateada(rcm.getFechaCelebracionMatrimonio(), "dd/MM/yyyy") + "+";
                    resp += rcm.getPrimerNombreContrayente() + " " + rcm.getSegundoNombreContrayente() + " " + rcm.getPrimerApellidoContrayente() + " " + rcm.getSegundoApellidoContrayente() + "+";
                    resp += rcm.getPrimerNombreDeLaContrayente() + " " + rcm.getSegundoNombreDeLaContrayente() + " " + rcm.getPrimerApellidoDeLaContrayente() + " " + rcm.getSegundoApellidoDeLaContrayente() + "+";
                    resp += rcm.getClaseDocContrayente().getClaseDoc() + " " + rcm.getNumDocContrayente() + " - " + rcm.getClaseDocDeLaContrayente().getClaseDoc() + " " + rcm.getNumDocDeLaContrayente() + "+";
                    resp += rcm.getTipoDocAntecedente().getCodTipoDocAntecedente() + "+" + rcm.getTipoDocAntecedente().getDescripcion() + "+";
                    resp += rcm.getSerial() + "=";
                }
            }

            if (tipoRcx.equals(TIPO_REGISTRO_NACIMIENTO)) {
                listaRcn = jpaRcn.findQuery("Rcn.findByInOficinaAuEstadoFecIns", new String[]{"oficina", "oficinaAu", "estados", "fechaInscripcion"},
                        oficinaRcx, oficina, Arrays.asList(ESTADO_BLOQUEADO), fechaInsc);
                for (Rcn rcn : listaRcn) {
                    resp += rcn.getIdRCN() + "+";
                    resp += DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "dd/MM/yyyy") + "+";
                    resp += DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "dd/MM/yyyy") + "+";
                    resp += rcn.getPrimerNombreInscrito() + " " + rcn.getSegundoNombreInscrito() + " " + rcn.getPrimerApellidoInscrito() + " " + rcn.getSegundoApellidoInscrito() + "+";
                    resp += rcn.getSexo().getDescripcion() + "+";
                    resp += rcn.getTipoDeclarante().toString().equals("N") ? rcn.getPrimerNombreDeclarante() + " " + rcn.getPrimerApellidoDeclarante() + "+" : rcn.getTipoDeclaranteJuridico().getDescripcion() + "+";
                    resp += rcn.getTipoDocAntecedente().getCodTipoDocAntecedente() + "+" + rcn.getTipoDocAntecedente().getDescripcion() + "+";
                    resp += rcn.getSerial() + "=";
                }
            }

            mensaje = resp;

            return true;
        } catch (Exception e) {
            Logger.getLogger(ServicioWebProceso.class.getName()).log(Level.SEVERE, null, e);
            mensaje = e.getMessage();
            return false;
        }
    }

    /**
     * consultar en el servidor la existencia de un PDF de registro civil para
     * ser firmado digitalmente y entregarlo al servicio web
     *
     * @param idRcx ID del registro
     * @param tipoRcx Tipo de registro
     * @return PDF para firmar
     *
     * Leonardo Herrera Rojas - 01-08-2017
     */
    public byte[] consultarPdf(String idRcx, String tipoRcx) {
        try {
            JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
            JpaGenericController<Rcm> jpaRcm = new JpaGenericController<Rcm>(Rcm.class);
            JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);

            String rutaPdf = PropertyGetter.getConfigProperty("RUTA_PDF_FIRMADO");
            String nombreArchivo = "";

            if (tipoRcx.equals(TIPO_REGISTRO_DEFUNCION)) {
                Rcd rcd = jpaRcd.find(Integer.parseInt(idRcx));
                nombreArchivo = rcd.getSerial() + "_" + DateOperations.getFechaFormateada(rcd.getFechaInscripcion(), "yyyyMMdd") + "_SF.pdf";
                rutaPdf += "/" + rcd.getCodOficinaRCD().getCodOficina() + "/" + tipoRcx + "/" + nombreArchivo;
            }
            if (tipoRcx.equals(TIPO_REGISTRO_MATRIMONIO)) {
                Rcm rcm = jpaRcm.find(Integer.parseInt(idRcx));
                nombreArchivo = rcm.getSerial() + "_" + DateOperations.getFechaFormateada(rcm.getFechaInscripcion(), "yyyyMMdd") + "_SF.pdf";
                rutaPdf += "/" + rcm.getCodOficinaRCM().getCodOficina() + "/" + tipoRcx + "/" + nombreArchivo;
            }
            if (tipoRcx.equals(TIPO_REGISTRO_NACIMIENTO)) {
                Rcn rcn = jpaRcn.find(Integer.parseInt(idRcx));
                nombreArchivo = rcn.getSerial() + "_" + DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "yyyyMMdd") + "_2F_SF.pdf";
                rutaPdf += "/" + rcn.getCodOficina().getCodOficina() + "/" + tipoRcx + "/" + nombreArchivo;
            }

            File file = new File(rutaPdf);
            if (!file.exists()) {
                return null;
            }
            FileInputStream fis = new FileInputStream(file);
            BufferedInputStream inputStream = new BufferedInputStream(fis);
            byte[] fileBytes = new byte[(int) file.length()];
            inputStream.read(fileBytes);
            inputStream.close();
            return fileBytes;

        } catch (Exception e) {
            Logger.getLogger(ServicioWebProceso.class.getName()).log(Level.SEVERE, null, e);
            mensaje = e.getMessage();
            return null;
        }
    }

    /**
     * Almacenar el PDF firmado, actualizar el estado del registro civil y
     * generar las imágenes Tiff asociadas al registro
     *
     * @param pdfFirmado Archivo PDF con frma digital
     * @param profile Perfil de color
     * @param tipoRcx Tipo de registro
     * @param idRcx ID del registro
     * @return Resultado del proceso
     *
     * Leonardo Herrera Rojas - 01-08-2017
     */
    public boolean guardarPdfFirmado(byte[] pdfFirmado, String profile, String tipoRcx, String idRcx) {
        try {
            mensaje = "";

            JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
            JpaGenericController<Rcm> jpaRcm = new JpaGenericController<Rcm>(Rcm.class);
            JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);

            String rutaPdf = PropertyGetter.getConfigProperty("RUTA_PDF_FIRMADO");
            String rutaPdfOri = PropertyGetter.getConfigProperty("RUTA_PDF_FIRMADO");
            String nombreArchivo = "";
            String nombreArchivoOri = "";
            String nombreArchivoUnFolio = "";
            //String nombreArchivoTiff = "";

            Rcd rcd = null;
            Rcm rcm = null;
            Rcn rcn = null;

            if (tipoRcx.equals(TIPO_REGISTRO_DEFUNCION)) {
                rcd = jpaRcd.find(Integer.parseInt(idRcx));
                nombreArchivoOri = rcd.getSerial() + "_" + DateOperations.getFechaFormateada(rcd.getFechaInscripcion(), "yyyyMMdd") + "_SF.pdf";
                nombreArchivo = rcd.getSerial() + "_" + DateOperations.getFechaFormateada(rcd.getFechaInscripcion(), "yyyyMMdd") + ".pdf";
                rutaPdf += "/" + rcd.getCodOficinaRCD().getCodOficina() + "/" + tipoRcx + "/" + nombreArchivo;
                rutaPdfOri += "/" + rcd.getCodOficinaRCD().getCodOficina() + "/" + tipoRcx + "/" + nombreArchivoOri;
                //nombreArchivoTiff = rcd.getCarpetaImagenDigital() + "/" + rcd.getImagenRegistroDigital().substring(0, rcd.getImagenRegistroDigital().indexOf(";"));
            }
            if (tipoRcx.equals(TIPO_REGISTRO_MATRIMONIO)) {
                rcm = jpaRcm.find(Integer.parseInt(idRcx));
                nombreArchivoOri = rcm.getSerial() + "_" + DateOperations.getFechaFormateada(rcm.getFechaInscripcion(), "yyyyMMdd") + "_SF.pdf";
                nombreArchivo = rcm.getSerial() + "_" + DateOperations.getFechaFormateada(rcm.getFechaInscripcion(), "yyyyMMdd") + ".pdf";
                rutaPdf += "/" + rcm.getCodOficinaRCM().getCodOficina() + "/" + tipoRcx + "/" + nombreArchivo;
                rutaPdfOri += "/" + rcm.getCodOficinaRCM().getCodOficina() + "/" + tipoRcx + "/" + nombreArchivoOri;
                //nombreArchivoTiff = rcm.getCarpetaImagenDigital() + "/" + rcm.getImagenRegistroDigital().substring(0, rcm.getImagenRegistroDigital().indexOf(";"));
            }
            if (tipoRcx.equals(TIPO_REGISTRO_NACIMIENTO)) {
                rcn = jpaRcn.find(Integer.parseInt(idRcx));
                nombreArchivoUnFolio = rutaPdf + "/" + rcn.getCodOficina().getCodOficina() + "/" + tipoRcx + "/" + rcn.getSerial() + "_" + DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "yyyyMMdd") + ".pdf";
                nombreArchivoOri = rcn.getSerial() + "_" + DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "yyyyMMdd") + "_SF.pdf";
                nombreArchivo = rcn.getSerial() + "_" + DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "yyyyMMdd") + ".pdf";
                rutaPdf += "/" + rcn.getCodOficina().getCodOficina() + "/" + tipoRcx + "/" + nombreArchivo;
                rutaPdfOri += "/" + rcn.getCodOficina().getCodOficina() + "/" + tipoRcx + "/" + nombreArchivoOri;
                //nombreArchivoTiff = rcn.getCarpetaImagenDigital() + "/" + rcn.getImagenRegistroDigital().substring(0, rcn.getImagenRegistroDigital().indexOf(";"));
            }

            File fichero = new File(rutaPdf);
            FileOutputStream archivoSalida = new FileOutputStream(fichero, false);
            archivoSalida.write(pdfFirmado);
            archivoSalida.close();

            establecerPermisosArchivo(fichero);

            if (tipoRcx.equals(TIPO_REGISTRO_DEFUNCION)) {
                rcd.setEstadoProceso(new Estados(ESTADO_AUTORIZADO));
                rcd.setFechaYHoraGrabacion(new Date());
                rcd.setPdfRegistroDigital(nombreArchivo);
                rcd.setFechaActualizacion(new Date());
                jpaRcd.edit(rcd);
            }

            if (tipoRcx.equals(TIPO_REGISTRO_MATRIMONIO)) {
                rcm.setEstadoProceso(new Estados(ESTADO_AUTORIZADO));
                rcm.setFechaYHoraGrabacion(new Date());
                rcm.setPdfRegistroDigital(nombreArchivo);
                rcm.setFechaActualizacion(new Date());
                jpaRcm.edit(rcm);
            }

            if (tipoRcx.equals(TIPO_REGISTRO_NACIMIENTO)) {
                rcn.setEstadoProceso(new Estados(ESTADO_AUTORIZADO));
                rcn.setFechaYHoraGrabacion(new Date());
                rcn.setPdfRegistroDigital(nombreArchivo);
                rcn.setFechaActualizacion(new Date());
                jpaRcn.edit(rcn);
            }

            //generarTiff(rutaPdf, nombreArchivoTiff);
            if (tipoRcx.equals(TIPO_REGISTRO_NACIMIENTO)) {
                extraerPagina(rutaPdf, nombreArchivoUnFolio, profile);
            }

            fichero = new File(rutaPdfOri);
            fichero.delete();

            mensaje = "Proceso realizado correctamente";
            return true;
        } catch (Exception e) {
            Logger.getLogger(ServicioWebProceso.class.getName()).log(Level.SEVERE, null, e);
            mensaje = e.getMessage();
            return false;
        }
    }

    /**
     * <p>
     * Establece los permisos de acceso al archivo indicado.</p>
     *
     * @param file archivo al cual se le modificaran los permisos.
     */
    public static void establecerPermisosArchivo(File file) {
        if (file != null && file.exists()) {
            try {
                Runtime.getRuntime().exec("chmod 754 " + file.getAbsolutePath());
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * Generar las imágenes tiff a partir del registro firmado digitalmente
     *
     * @param nombrePdfOri Nombre del PDF
     * @param archivoTiff nombre del Tiff a generar
     *
     * Leonardo Herrera Rojas - 01-08-2017
     */
    private void generarTiff(String nombrePdfOri, String archivoTiff) {
        /*
        try {

            PDDocument pdf = PDDocument.load(new File(nombrePdfOri));
            BufferedImage[] images = new BufferedImage[pdf.getNumberOfPages()];
            PDFRenderer pdfRenderer = new PDFRenderer(pdf);

            for (int i = 0; i < images.length; i++) {
                PDPage page = (PDPage) pdf.getDocumentCatalog().getPages().get(i);
                BufferedImage image;

                try {
                    images[i] = pdfRenderer.renderImageWithDPI(i, 190, ImageType.GRAY);

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            // suffix in filename will be used as the file format
            //ImageIOUtil.writeImage(bim, pdfFilename + "-" + (pageCounter++) + ".png", 300);
            FileOutputStream fos = new FileOutputStream(archivoTiff);
            RandomAccessOutputStream rout = new FileCacheRandomAccessOutputStream(fos);

            TIFFOptions tiffOptions = new TIFFOptions();
            tiffOptions.setTiffCompression(TiffFieldEnum.Compression.CCITTFAX4);
            tiffOptions.setResolutionUnit(TiffFieldEnum.ResolutionUnit.RESUNIT_INCH);
            tiffOptions.setXResolution(200);
            tiffOptions.setYResolution(200);
            //tiffOptions.setJPEGQuality(100);

            ImageParam.ImageParamBuilder builder = ImageParam.getBuilder();

            builder.imageOptions(tiffOptions);
            //builder.colorType(ImageColorType.BILEVEL).ditherMatrix(DitherMatrix.getBayer8x8Diag()).applyDither(true).ditherMethod(DitherMethod.BAYER);
            //builder.colorType(ImageColorType.FULL_COLOR);
            builder.colorType(ImageColorType.BILEVEL).ditherMatrix(DitherMatrix.getBayer8x8Default()).applyDither(true).ditherMethod(DitherMethod.FLOYD_STEINBERG);

            ImageParam[] param = new ImageParam[1];
            param[0] = builder.build();
            TIFFTweaker.writeMultipageTIFF(rout, param, images);
            rout.close();
            fos.close();
            pdf.close();

        } catch (Exception e) {
            Logger.getLogger(ServicioWebProceso.class.getName()).log(Level.SEVERE, null, e);
        }
         */
    }

    /**
     * Extraer la página principal de los PDF de registros civiles de nacimiento
     *
     * @param nombrePdfOri Pdf original
     * @param nombrePdfNuevo nuevo PDF generado
     * @param profile Perfil de color
     */
    private void extraerPagina(String nombrePdfOri, String nombrePdfNuevo, String profile) {
        /*
        try {

            PDDocument pdf = PDDocument.load(new File(nombrePdfOri));
            BufferedImage[] images = new BufferedImage[pdf.getNumberOfPages()];
            PDFRenderer pdfRenderer = new PDFRenderer(pdf);

            for (int i = 0; i < images.length; i++) {
                PDPage page = (PDPage) pdf.getDocumentCatalog().getPages().get(i);
                BufferedImage image;

                try {
                    images[i] = pdfRenderer.renderImageWithDPI(i, 300, ImageType.RGB);

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            // suffix in filename will be used as the file format
            //ImageIOUtil.writeImage(bim, pdfFilename + "-" + (pageCounter++) + ".png", 300);
            FileOutputStream fos = new FileOutputStream(nombrePdfOri.substring(0, nombrePdfOri.lastIndexOf(".pdf")) + ".tif");
            RandomAccessOutputStream rout = new FileCacheRandomAccessOutputStream(fos);

            TIFFOptions tiffOptions = new TIFFOptions();
            tiffOptions.setTiffCompression(TiffFieldEnum.Compression.CCITTFAX4);
            tiffOptions.setResolutionUnit(TiffFieldEnum.ResolutionUnit.RESUNIT_INCH);
            tiffOptions.setXResolution(200);
            tiffOptions.setYResolution(200);
            //tiffOptions.setJPEGQuality(100);

            ImageParam.ImageParamBuilder builder = ImageParam.getBuilder();

            builder.imageOptions(tiffOptions);
            //builder.colorType(ImageColorType.BILEVEL).ditherMatrix(DitherMatrix.getBayer8x8Diag()).applyDither(true).ditherMethod(DitherMethod.BAYER);
            builder.colorType(ImageColorType.FULL_COLOR);

            ImageParam[] param = new ImageParam[1];
            param[0] = builder.build();
            TIFFTweaker.writeMultipageTIFF(rout, param, images);
            rout.close();
            fos.close();
            pdf.close();

            Document document;
            document = new Document(PageSize.LEGAL);

            PdfAWriter writer = PdfAWriter.getInstance(document, new FileOutputStream(nombrePdfNuevo), PdfAConformanceLevel.PDF_A_3B);
            writer.setPdfVersion(PdfWriter.VERSION_1_7);
            document.setMargins(0, 0, 0, 0);
            //Create XMP metadata
            writer.createXmpMetadata();

            document.open();

            //Read the Tiff File
            FileChannelRandomAccessSource source = new FileChannelRandomAccessSource(
                    new FileInputStream(nombrePdfOri.substring(0, nombrePdfOri.lastIndexOf(".pdf")) + ".tif").getChannel());
            RandomAccessFileOrArray file = new RandomAccessFileOrArray(source);

            Image tempImage = TiffImage.getTiffImage(file, 1);

            tempImage.scaleAbsolute(612, 1008);
            document.add(tempImage);

            ICC_Profile icc = ICC_Profile.getInstance(new FileInputStream(profile));

            writer.setOutputIntents("Custom", "", "http://www.color.org", "sRGB IEC61966-2.1", icc);

            document.close();
            writer.close();
            source.close();
            file.close();

            File fichero = new File(nombrePdfOri.substring(0, nombrePdfOri.lastIndexOf(".pdf")) + ".tif");
            fichero.delete();

        } catch (Exception e) {
            Logger.getLogger(ServicioWebProceso.class.getName()).log(Level.SEVERE, null, e);
        }
         */
    }

    /**
     * Mensaje para el usuario
     *
     * @return
     */
    public String getMensaje() {
        return mensaje;
    }

}
