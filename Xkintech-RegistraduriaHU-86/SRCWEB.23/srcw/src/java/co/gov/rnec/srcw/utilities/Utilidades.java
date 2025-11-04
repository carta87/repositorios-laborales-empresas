/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.utilities;

import co.gov.rnec.srcw.model.sgr.SgrRolesSistema;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import java.awt.Image;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Objects;
import javax.imageio.ImageIO;

/**
 *
 * Clase que contiene metodo utilitarios para ser usados en la aplicacion.
 * 
 * <p>Modificacion</p>
 * <ul>
 * <li>Se cambia el nombre de la clase de {@code StringUtil} a {@code Utilidades}</li>
 * <li>Se actualiza la descripcion de la clase</li>
 * </ul>
 * <p> Jose Polo 25-10-2018</p> 
 * 
 * @author Jaime Aguilar 10/10/2016
 */
public class Utilidades {
    
   /**
    * Verifica si un string esta vacio o nulo
    * 
    * <p>Jaime Aguilar IDSYSTEM</p>
    * @param s
    * @return 
    */ 
    public static boolean isEmptyOrNullable(String s){
        return (s == null || s.isEmpty());
    }
    
    /**
     * Obtiene el perfil asociado a un rol del sistema que tiene un usuario atraves
     * del id de la opcion de menu (item)
     * 
     * <p>Jose Polo - 25/10/2018</p>
     * @param usuario Objeto {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}
     * @param item {@code String} con el id de la opcion de menu, nunca sera nulo.
     * @return {@code String} con el perfil asociado al rol.
     */
    public static String getPerfil(SgrUsuario usuario, String item){
        String perfil = "";
        Long itemid = item != null && !item.isEmpty() ? Long.valueOf(item):-1;
        for(SgrRolesSistema rol : usuario.getSgrRolesSistemaList()){
            if(rol.getIdOpcionMenu() != null){
                if(Objects.equals(rol.getIdOpcionMenu().getId(), itemid)){
                    perfil = rol.getIdPerfil1() != null ? String.valueOf(rol.getIdPerfil1().getId()):"";
                    break;
                }
            }
        }
        return perfil;
    }
    
     /**
     * Valida si una imagen es valida para pasar al reporte
     * 
     * Leonardo Herrera Rojas   06-10-2019
     * 
     * @param archivo archivo de imagen a validar
     * @return 
     */
    public static boolean validarImagen(InputStream archivo)
    {

        Image image = null;
        try {
            image = ImageIO.read(archivo);
            archivo.reset();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return image != null;

    }
    
    /**
     * Rellena una cadena con un valor a la izquierda hasta complentar la longitud.
     * <p>Si el texto tiene una logitud igual o mayor a la solicitada en el parámetro, 
     *    no se genera alteración sobre el texto.</p>
     * <p>Leonardo Reyeas - 2021-06-11</p>
     * 
     * @param texto
     *        texto a complentar.
     * @param longitud
     *        tamaño deseado para completar.
     * 
     * @param rellenar
     *        texto a usar para completar la logintud.
     * 
     * @return nuevo texto completado.
     */
    public static String lpad(String texto, int longitud, String rellenar) {
        return String.format("%1$" + longitud + "s", texto).replaceAll(" ", rellenar);
    }
    
    /**
     * Parametriza una conexión http con una url dada.
     * 
     * @param urlAconectar
     *        url a la cual se creara la conexión.
     * 
     * @return conexión http.
     * @throws MalformedURLException
     * @throws IOException 
     */
    public static HttpURLConnection getHttpURLConnection(String urlAconectar) throws MalformedURLException, IOException {
        URL url = new URL(urlAconectar);
        HttpURLConnection http = (HttpURLConnection) url.openConnection();
        http.setRequestMethod("POST");
        http.setDoOutput(true);
        http.setRequestProperty("Accept", "application/json");
        http.setRequestProperty("Content-Type", "application/json");
        http.addRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/103.0.5060.114 Safari/537.36 OPR/89.0.4447.64");
        return http;
    }
    
    /**
     * Convierte un archivo a una cadena alfanumérica en base 64
     * @param archivo
     *        ruta y nombre de archivo a convertir.
     * 
     * @return cadena en base 64 del archivo.
     * @throws IOException 
     */
    public static byte[] fileToBase64(String archivo) throws IOException {
        byte[] inFileBytes = Files.readAllBytes(Paths.get(archivo));
        return java.util.Base64.getEncoder().encode(inFileBytes);
    }
    
    /**
     * Convierte un texto codificado en base 64 a un archivo indicado por la ruta entregada.
     * 
     * @param textoBase64
     *        texto a convertir a archivo.
     * @param archivoDestino
     *        ruta y nombre destino del texto base 64.
     * @throws IOException 
     */
    public static void base64ToFile(String textoBase64, String archivoDestino) throws IOException {
       byte[] decoded = java.util.Base64.getDecoder().decode(textoBase64);

        try (FileOutputStream fos = new FileOutputStream(archivoDestino)) {
            fos.write(decoded);
            fos.flush();
        }
    }
    
    /**
     * <p>
     * Establece los permisos de acceso al archivo indicado.</p>
     *
     * @param file archivo al cual se le modificaran los permisos.
     * @throws java.io.IOException
     */
    public static void establecerPermisosArchivo(File file) throws IOException {
        if (file != null && file.exists()) {
            Runtime.getRuntime().exec("chmod 754 " + file.getAbsolutePath());
        }
    }
}
