/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.firmadigital;

import co.gov.rnec.srcw.firmadigital.excepciones.FirmaDigitalException;
import co.gov.rnec.srcw.firmadigital.modelo.GSEFirmaResponse;
import co.gov.rnec.srcw.firmadigital.modelo.GSELoginResponse;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.Utilidades;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Métodos de firma digital con operador gse.
 *
 * @author ljreyes
 */
public class FirmaDigitalGSE {
    private static final Logger LOG = Logger.getLogger(FirmaDigitalGSE.class.getName());
    
    /**
     * URL de autenticación para obtener token de firma digital
     */
    private final String urlAutenticacion;
    /**
     * URL de firma firma digital
     */
    private final String urlFirma;
    /**
     * Usuario de autenticación para token de firma digital.
     */
    private final String usuarioEntidad;
    /**
     * Clave de usuario de autenticación para token de firma digital.
     */
    private final String claveEntidad;

    /**
     * Login del sistema del usuario que realiza la firma.
     */
    private final String loginUsuario;
    /**
     * Ubicanción desde donde se realiza la firma digital.
     */
    private final String ubicacionFirma;
    /**
     * Motivo de la firma digital.
     */
    private final String motivoFirma;

    /**
     * Respuesta de autenticación con token para firma digital.
     */
    private GSELoginResponse autenticacionFirma;

    /**
     * 
     * @param urlAutenticacion
     * @param urlFirma
     * @param usuarioEntidad
     * @param claveEntidad
     * @param loginUsuario
     * @param ubicacionFirma
     * @param motivoFirma 
     */
    public FirmaDigitalGSE(String urlAutenticacion, String urlFirma, String usuarioEntidad, String claveEntidad, String loginUsuario, String ubicacionFirma, String motivoFirma) {
        this.urlAutenticacion = urlAutenticacion;
        this.urlFirma = urlFirma;
        this.usuarioEntidad = usuarioEntidad;
        this.claveEntidad = claveEntidad;
        this.ubicacionFirma = ubicacionFirma;
        this.loginUsuario = loginUsuario;
        this.motivoFirma = motivoFirma;
        this.autenticacionFirma = null;
    }

    /**
     * Ejecuta el proceso de firma digital con GSE.
     *
     * @param ruta ruta de ubicación del archivo que sera firmado
     * digitalmente.
     *
     * @param archivoFirmar nombre del archivo que sera firmado digitalmente.
     *
     * @param archivoDestino nombre que tendra e archivo firmado.
     *
     * @param usuario identificación del usuario con el cual se realiza la firma
     * digita.
     * 
     * @param clave clave de usuario que realiza la firma digital.
     *
     * @param aplicarEstampa indica si se debe aplicar la estampa cronológica
     * junto con la firma digital.
     *
     * @param usuarioEstampa usuario de estampado cronológico.
     *
     * @param claveEstampa clave usuario de estampado cronológico.
     *
     * @return {@code true} si el registro fue firmado exitosamente.
     * @throws IOException
     * @throws co.gov.rnec.srcw.firmadigital.excepciones.FirmaDigitalException
     */
    public boolean firmar(String ruta, String archivoFirmar, String archivoDestino, String usuario, String clave, boolean aplicarEstampa,
            String usuarioEstampa, String claveEstampa) throws IOException, FirmaDigitalException {
        String archivoEnBase64;
        GSEFirmaResponse gseFirmaResponse;
        File file;
        
        try {
            LOG.log(Level.INFO, "Firma digital - {0} - Inicia firmardo GSE", this.loginUsuario);
            if (this.autenticacionFirma == null
                    || !tokenValido(this.autenticacionFirma.getExpiracion())) {
                autenticacionFirma = obtenerToken();
            }

            archivoEnBase64 = new String(Utilidades.fileToBase64(ruta + "/" + archivoFirmar));

            gseFirmaResponse = firmarArchivo(
                    usuario, clave,
                    archivoEnBase64,
                    aplicarEstampa, usuarioEstampa, claveEstampa
            );

            LOG.log(Level.INFO, "Firma digital - {0} - Termina firmardo GSE", this.loginUsuario);

            if (gseFirmaResponse.getHttpStatus() == 200) {
                file = new File(ruta, archivoDestino);
                LOG.log(Level.INFO, "Firma digital - {0} - archivo firmado {1}", new Object[]{loginUsuario, file.getAbsolutePath()});
                Utilidades.base64ToFile(gseFirmaResponse.getDocumentoFirmado(), file.getAbsolutePath());
                Utilidades.establecerPermisosArchivo(file);
                return true;
            } else {
                throw new FirmaDigitalException(gseFirmaResponse.getMensaje());
            }
        } finally {
            archivoEnBase64 = null;
        }
    }
    
    /**
     * Valida que la fecha y hora de expiración del token sea mayor a la fecha y hora actual.
     * @param expiracionToken
     * @return {@code true} si el token no ha expirado.
     */
    private boolean tokenValido(String expiracionToken) {
        Date fecha = DateOperations.getFecha(expiracionToken.replaceAll("T", "").replaceAll("Z", ""), DateOperations.DATE_FORMAT_ZULU_TIME);
        
        return fecha != null && fecha.after(new Date());
    }
    
    /**
     * Ejecuta el proceso de firma digital con GSE.
     *
     * @param ruta ruta de ubicación del archivo que sera firmado
     * digitalmente.
     *
     * @param archivoEstampar nombre del archivo que sera firmado digitalmente.
     *
     * @param usuarioEstampa usuario de estampado cronológico.
     *
     * @param claveEstampa clave usuario de estampado cronológico.
     *
     * @return {@code true} si el registro fue firmado exitosamente.
     * @throws IOException
     * @throws co.gov.rnec.srcw.firmadigital.excepciones.FirmaDigitalException
     */
    public boolean estampar(String ruta, String archivoEstampar, String usuarioEstampa, String claveEstampa) throws IOException, FirmaDigitalException {
        String archivoEnBase64;
        GSEFirmaResponse gseFirmaResponse;
        File file;
        
        try {
            LOG.log(Level.INFO, "Firma digital - {0} - Inicia firmardo GSE", this.loginUsuario);
            
            if (this.autenticacionFirma == null
                    || !tokenValido(this.autenticacionFirma.getExpiracion())) {
                autenticacionFirma = obtenerToken();
            }

            archivoEnBase64 = new String(Utilidades.fileToBase64(ruta + "/" + archivoEstampar));

            gseFirmaResponse = estamparArchivo(
                    archivoEnBase64, usuarioEstampa, claveEstampa
            );

            LOG.log(Level.INFO, "Firma digital - {0} - Termina firmardo GSE", this.loginUsuario);

            if (gseFirmaResponse.getHttpStatus() == 200) {
                file = new File(ruta, archivoEstampar);
                LOG.log(Level.INFO, "Firma digital - {0} - archivo firmado {1}", new Object[]{loginUsuario, file.getAbsolutePath()});
                Utilidades.base64ToFile(gseFirmaResponse.getDocumentoFirmado(), file.getAbsolutePath());
                Utilidades.establecerPermisosArchivo(file);
                return true;
            } else {
                throw new FirmaDigitalException(gseFirmaResponse.getMensaje());
            }
        } finally {
            archivoEnBase64 = null;
        }
    }

    /**
     * Consume servicio de autenticación para obtener el token de firma digital.
     *
     * @return objeto con toda la respuesta del web service de autenticación para firma digital.
     * @throws MalformedURLException
     * @throws IOException
     */
    private GSELoginResponse obtenerToken() throws MalformedURLException, IOException {
        List<GSELoginResponse> respuesta = null;

        HttpURLConnection http = Utilidades.getHttpURLConnection(this.urlAutenticacion);

        String data = "{\"Usuario\":\"" + this.usuarioEntidad + "\",\"Clave\":\"" + this.claveEntidad + "\"}";

        try (OutputStream os = http.getOutputStream()) {
            byte[] input = data.getBytes("utf-8");
            os.write(input, 0, input.length);
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(http.getInputStream(), "utf-8"))) {
            StringBuilder response = new StringBuilder();
            String responseLine = null;

            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }

            JSONObject jsonResponse;
            JSONArray jSonArray = new JSONArray("[" + response.toString() + "]");

            if (jSonArray.length() > 0) {
                respuesta = new ArrayList<>();
                for (int i = 0; i < jSonArray.length(); i++) {
                    jsonResponse = jSonArray.getJSONObject(i);

                    respuesta.add(new GSELoginResponse(
                            jsonResponse.getString("token"),
                            jsonResponse.getString("expiracion"),
                            jsonResponse.getInt("httpStatus"),
                            jsonResponse.getString("codigoRespuesta"),
                            jsonResponse.getString("descripcionRespuesta"),
                            jsonResponse.isNull("detalleRespuesta") ? "" : jsonResponse.getString("detalleRespuesta")
                    ));
                }
            }
        }

        return respuesta != null && !respuesta.isEmpty() ? respuesta.get(0) : null;
    }

    /**
     * Consume servicio web REST de firma digital de GSE.
     *
     * @param usuario identificación del usuario con el cual se realiza la firma
     * digita.
     *
     * @param clave contraseña del usuario de firma digital.
     *
     * @param archivoBase64 archivo a firmar digitalmente convertido en base 64.
     *
     * @param aplicarEstampa indica si se debe aplicar la estampa cronológica
     * junto con la firma digital.
     *
     * @param usuarioEstampa usuario de estampado cronológico.
     *
     * @param claveEstampa clave usuario de estampado cronológico.
     *
     * @return respuesta de web service de firmado.
     * @throws MalformedURLException
     * @throws IOException
     */
    private GSEFirmaResponse firmarArchivo(String usuario, String clave, String archivoBase64,
            boolean aplicarEstampa, String usuarioEstampa, String claveEstampa) throws MalformedURLException, IOException {
        String data = "{"
                + "\"numeroDocumento\":\"" + usuario + "\","
                + "\"clave\":\"" + clave + "\","
                + "\"usuarioTSA\":\"" + (aplicarEstampa ? usuarioEstampa : "") + "\","
                + "\"claveTSA\":\"" + (aplicarEstampa ? claveEstampa : "") + "\","
                + "\"ubicacion\":\"" + this.ubicacionFirma + "\","
                + "\"razon\":\"" + this.motivoFirma + "\","
                + "\"conLTV\":true,"
                + "\"conEstampa\":" + aplicarEstampa + ","
                + "\"firmaVisible\":false,"
                + "\"base64\":\"" + archivoBase64 + "\""
                + "}";

        return consumirServicioFirmaEstampa(data);
    }
    
    /**
     * Consume servicio web REST de firma digital de GSE para estampar cronológicamente un archivo.
     *
     * @param archivoBase64 archivo el cuar sera estampado convertido en base 64.
     *
     * @param usuarioEstampa usuario de estampado cronológico.
     *
     * @param claveEstampa clave usuario de estampado cronológico.
     *
     * @return respuesta de web service de firmado.
     * @throws MalformedURLException
     * @throws IOException
     */
    private GSEFirmaResponse estamparArchivo(String archivoEnBase64, String usuarioEstampa, String claveEstampa) throws MalformedURLException, IOException {
        String data = "{"
                + "\"numeroDocumento\":\"\","
                + "\"clave\":\"\","
                + "\"usuarioTSA\":\"" + usuarioEstampa + "\","
                + "\"claveTSA\":\"" + claveEstampa + "\","
                + "\"ubicacion\":\"\","
                + "\"razon\":\"\","
                + "\"conLTV\":true,"
                + "\"conEstampa\":true,"
                + "\"firmaVisible\":false,"
                + "\"base64\":\"" + archivoEnBase64 + "\""
                + "}";
        
        return consumirServicioFirmaEstampa(data);
    }
    
    /**
     * Consume servicio web REST de firma digital de GSE para estampado cronológico.
     *
     * @param data datos en formato json requeridos por el web service.
     *
     * @return respuesta de web service de firmado.
     * @throws MalformedURLException
     * @throws IOException
     */
    private GSEFirmaResponse consumirServicioFirmaEstampa(String data) throws MalformedURLException, IOException {
        List<GSEFirmaResponse> respuesta = null;
        
        HttpURLConnection http = Utilidades.getHttpURLConnection(this.urlFirma);
        http.setRequestProperty("Authorization", "Bearer " + this.autenticacionFirma.getToken());
        
        try (OutputStream os = http.getOutputStream()) {
            byte[] input = data.getBytes("utf-8");
            os.write(input, 0, input.length);
        }
        
        try (BufferedReader br = new BufferedReader(new InputStreamReader(http.getInputStream(), "utf-8"))) {
            StringBuilder response = new StringBuilder();
            String responseLine = null;

            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }

            JSONObject jsonResponse;
            JSONArray jSonArray = new JSONArray("[" + response.toString() + "]");

            if (jSonArray.length() > 0) {
                respuesta = new ArrayList<>();
                for (int i = 0; i < jSonArray.length(); i++) {
                    jsonResponse = jSonArray.getJSONObject(i);

                    respuesta.add(
                            new GSEFirmaResponse(
                                    jsonResponse.getInt("httpStatus"),
                                    jsonResponse.getString("mensaje"),
                                    jsonResponse.getString("codigoRespuesta"),
                                    jsonResponse.getString("documentoFirmado")
                            )
                    );
                }
            }
        }

        return respuesta != null && !respuesta.isEmpty() ? respuesta.get(0) : null;
    }
}
