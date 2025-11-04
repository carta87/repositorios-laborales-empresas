/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package control;

import config.PropertyGetter;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Gestionar los procesos principales de la aplicación SRCWApp
 * 
 * <p>Modificación: se adiciona impresión en log de las excepciones capturadas.</p>
 * <<p>Leonardo Reyes - 2021-04-27.</p>
 * 
 * @author Leonardo Herrera Rojas - 15-08-2017
 */
public class Proceso {

    private static final Logger LOG = Logger.getLogger(Proceso.class.getName());
    
    private String mensaje = "";
    private String version = PropertyGetter.getConfigProperty("VERSION");
    private Usuario usuario;

    private File pdfSinFirmar;
    private File pdfFirmado;

    public Proceso() {
    }

    /**
     * Enviar una petición de acceso al programa al sistema de registro civil
     *
     * @param login Nombre de usuario
     * @param clave Contraseña
     * @return Resultado de la consulta
     *
     * Leonardo Herrera Rojas - 20-08-2017
     */
    public boolean wsLogin(String login, String clave) {
        try {
            mensaje = "";
            String[] campos = null;
            String resp = login(login, clave);
            campos = resp.split("\\|");
            if (campos[0].equals("0")) {
                mensaje = campos[1];
                return false;
            } else {
                mensaje = campos[1];
                usuario = new Usuario();
                usuario.setId(campos[2]);
                usuario.setLogin(login);
                usuario.setNombre(campos[3]);
                usuario.setGrupo(campos[4]);
                usuario.setTipoPerfil(campos[5]);
                usuario.setCodOficina(campos[6]);
                usuario.setDescOficina(campos[7]);
                return true;
            }
        } catch (Exception e) {
            mensaje = e.getMessage();
            LOG.log(Level.SEVERE, "", e);
            return false;
        }
    }

    /**
     * Enviar una petición de consulta de un documento a la tabla ani
     *
     * @param numDoc Número de cédula
     * @return Resultado de la consulta
     *
     * Leonardo herrera Rojas - 08-15-2017
     */
    public boolean wsBuscarAni(String numDoc) {
        try {
            mensaje = "";
            String[] campos = null;
            String resp = buscarAni(numDoc);
            campos = resp.split("\\|");
            if (campos[0].equals("0")) {
                mensaje = "El documento consultado no existe en ANI";
                return false;
            } else {
                mensaje = resp.substring(2);
                return true;
            }
        } catch (Exception e) {
            mensaje = e.getMessage();
            LOG.log(Level.SEVERE, "", e);
            return false;
        }
    }

    /**
     * Enviar a la base de datos las imágenes de firma y huella de funcionario
     * autorizado de la oficina
     *
     * @param oficina Cód. de oficina
     * @param numDoc cédula de funcionario
     * @param cargo Tipo decargo
     * @param firma Imágen de huella
     * @param huella Imágen de firma
     * @return Resultado del proceso
     *
     * Leonardo Herrera Rojas - 08-20-2017
     */
    public boolean wsGuardarFirmaFuncionario(String oficina, String numDoc, String cargo, byte[] firma, byte[] huella, String userLogin) {
        try {
            mensaje = "";
            String[] campos = null;
            String resp = guardarFirmaFuncionario(oficina, numDoc, cargo, firma, huella, userLogin);
            campos = resp.split("\\|");
            if (campos[0].equals("0")) {
                mensaje = campos[1];
                return false;
            } else {
                mensaje = campos[1];
                return true;
            }
        } catch (Exception e) {
            mensaje = e.getMessage();
            LOG.log(Level.SEVERE, "", e);
            return false;
        }
    }

    /**
     * Consultar los registros civiles a las cuales se les puede asignar imagen
     * de firma u huella de implicados
     *
     * @param tipoRcx Tipo de registro
     * @param FechaInscrpcion Fecha de inscripción
     * @return Kista de registros
     *
     * Leonardo Herrera Rojas - 08-20-2017
     */
    public boolean wsConsultaRcxImagen(String tipoRcx, String FechaInscrpcion) {
        try {
            mensaje = "";
            String[] campos = null;
            String resp = consultaRcxImagen(usuario.getCodOficina(), tipoRcx, FechaInscrpcion);
            campos = resp.split("\\|");
            if (campos[0].equals("0")) {
                mensaje = campos[1];
                return false;
            } else {
                mensaje = resp.substring(2);
                return true;
            }

        } catch (Exception e) {
            mensaje = e.getMessage();
            LOG.log(Level.SEVERE, "", e);
            return false;
        }
    }

    /**
     * Consultar los registros civiles a las cuales se les puede aplicar el
     * proceso de firma digital
     *
     * @param tipoRcx Tipo de registro
     * @param FechaInscrpcion Fecha de inscrpción
     * @return Resultado del proceso
     *
     * Leonardo Herrera Rojas - 08-20-2017
     */
    public boolean wsConsultaRcxFirma(String tipoRcx, String FechaInscrpcion) {
        try {
            mensaje = "";
            String[] campos = null;
            String resp = consultaRcxFirma(usuario.getCodOficina(), tipoRcx, FechaInscrpcion);
            campos = resp.split("\\|");
            if (campos[0].equals("0")) {
                mensaje = campos[1];
                return false;
            } else {
                mensaje = resp.substring(2);
                return true;
            }

        } catch (Exception e) {
            mensaje = e.getMessage();
            LOG.log(Level.SEVERE, "", e);
            return false;
        }
    }

    /**
     * Consultar la a información de implicados en un registro civil para
     * captura de huellas y firma
     *
     * @param tipoRcx Tipo de registro
     * @param idRcx ID del registro
     * @return Lista de implicados
     *
     * Leonardo Herrera Rojas - 08-20-2017
     */
    public boolean wsCunsultarImplicadosRcx(String tipoRcx, String idRcx) {
        try {
            mensaje = "";
            String[] campos = null;
            String resp = cunsultarImplicadosRcx(tipoRcx, idRcx);
            campos = resp.split("\\|");
            if (campos[0].equals("0")) {
                mensaje = campos[1];
                return false;
            } else {
                mensaje = resp.substring(2);
                return true;
            }

        } catch (Exception e) {
            mensaje = e.getMessage();
            LOG.log(Level.SEVERE, "", e);
            return false;
        }
    }

    /**
     * Guardar en la base de datos las imágenes de firma y huella de los
     * implicados en un registro civil
     * 
     * Modificado: en la transmisión al webservice se incluya el tipo de dedo
     * seleccionado por el usuario durante la captura de la huella
     * 
     * Leonardo Herrera Rojas 29-08-2019
     *
     * @param tipoRcx tipo de registro
     * @param idRcx ID de registro
     * @param implicado tipo de implicado
     * @param claseDoc Clase de documento
     * @param numDoc número de documento
     * @param nombre1 Nombre 1
     * @param nombre2 Nombre 2
     * @param apellido1 Apellido 1
     * @param apellido2 Apellido 2
     * @param firma Imágen de firma
     * @param difFirma dificultad en firma
     * @param huellaDer Huelña derecha
     * @param difHuellaDer Dificultad en huella
     * @param huellaIzq Huella izquierda
     * @param difHuellaIzq Dificultad en huella
     * @param huellaPlan Huella plantar
     * @param difHuellaPlan dificultad en huella plantar
     * @param domicilio Lugar de residencia
     * @return Resultado del proceso
     *
     * Leonardo Herrera Rojas - 08-20-2017
     */
    public boolean wsGuardarFirmaHuellaImplicado(String tipoRcx, String idRcx, String implicado, String claseDoc, String numDoc, String nombre1, String nombre2, String apellido1, String apellido2, byte[] firma, String difFirma, byte[] huellaDer, String difHuellaDer, String dedoDer, byte[] huellaIzq, String difHuellaIzq, String dedoIzq, byte[] huellaPlan, String difHuellaPlan, String domicilio) {
        try {
            mensaje = "";
            String[] campos = null;
            String resp = guardarFirmaHuellaImplicado(tipoRcx, idRcx, implicado, claseDoc, numDoc, nombre1, nombre2, apellido1, apellido2, firma, difFirma, huellaDer, difHuellaDer, dedoDer, huellaIzq, difHuellaIzq, dedoIzq, huellaPlan, difHuellaPlan, domicilio, usuario.getLogin(), usuario.getCodOficina());
            campos = resp.split("\\|");
            if (campos[0].equals("0")) {
                mensaje = campos[1];
                return false;
            } else {
                mensaje = campos[1];
                return true;
            }
        } catch (Exception e) {
            mensaje = e.getMessage();
            LOG.log(Level.SEVERE, "", e);
            return false;
        }
    }

    /**
     * Guardar en la base de datos las imágenes del documento antecedente
     *
     * @param tipoRcx Tipo registro
     * @param idRcx ID registro
     * @param oficina oficina
     * @param tipoDoc tipo de documento antecedente
     * @param documento Documento antecedente
     * @return regsolado del proceso
     *
     * Leonardo Herrera Rojas - 08-20-2017
     */
    public boolean wsGuardarDocAntecedente(String tipoRcx, String idRcx, String oficina, String tipoDoc, byte[] documento) {
        try {
            mensaje = "";
            String[] campos = null;
            String resp = guardarDocAntecedente(tipoRcx, idRcx, oficina, tipoDoc, documento, usuario.getLogin());
            campos = resp.split("\\|");
            if (campos[0].equals("0")) {
                mensaje = campos[1];
                return false;
            } else {
                mensaje = resp.substring(2);
                return true;
            }

        } catch (Exception e) {
            mensaje = e.getMessage();
            LOG.log(Level.SEVERE, "", e);
            return false;
        }
    }

    /**
     * Consultar en el sistema un PDF pendiente de firma digital
     *
     * @param idRcx id de registro
     * @param tipoRcx tipo de registro
     * @return imagen del PDF
     *
     * Leonardo Herrera Rojas - 08-25-2017
     */
    public boolean wsConsultarPdf(String idRcx, String tipoRcx) {
        try {
            mensaje = "";
            byte[] tramaDatos = consultarPdf(idRcx, tipoRcx);

            if (tramaDatos == null) {
                mensaje = "No fue posible obtener el PDF para firmar";
                return false;
            }

            UUID id = UUID.randomUUID();
            String tempFolderName = System.getProperty("java.io.tmpdir") + "/" + id;
            new File(tempFolderName).mkdirs();
            String nombrePdfSinFirmar = tempFolderName + "/tmp.pdf";
            pdfSinFirmar = new File(nombrePdfSinFirmar);
            FileOutputStream archivoSalida = new FileOutputStream(pdfSinFirmar, true);
            archivoSalida.write(tramaDatos);
            archivoSalida.close();

            return true;
        } catch (Exception e) {
            mensaje = e.getMessage();
            LOG.log(Level.SEVERE, "", e);
            return false;
        }
    }

    /**
     * Guardar en el sistema la imagen de un PDF firmado digitalmente
     *
     * @param tipoRcx tipo de registro
     * @param idRcx id de registro
     * @param serial serial del registro
     * @return resultado del proceso
     *
     * Leonardo Herrera Rojas - 08-25-2017
     */
    public boolean wsGuardarPdfFirmado(String tipoRcx, String idRcx, String serial) {
        try {
            mensaje = "";

            FileInputStream fis = new FileInputStream(pdfFirmado);
            BufferedInputStream inputStream = new BufferedInputStream(fis);
            byte[] fileBytes = new byte[(int) pdfFirmado.length()];
            inputStream.read(fileBytes);
            inputStream.close();

            String[] campos = null;
            String resp = guardarPdfFirmado(fileBytes, tipoRcx, idRcx);
            campos = resp.split("\\|");
            if (campos[0].equals("0")) {
                mensaje = campos[1];
                return false;
            } 

            String rutaAlmacenar = "c:/srcw/";

            //Si el folder del tipo de registro no existe, crearlo
            rutaAlmacenar += tipoRcx;
            File folder = new File(rutaAlmacenar);
            if (folder.exists() == false) {
                folder.mkdir();
            }

            //Si el folder de la fecha no existe, crearlo
            String fecha = getFechaFormateada(new Date(), "ddMMyyyy");
            rutaAlmacenar += "/" + fecha;
            folder = new File(rutaAlmacenar);
            if (folder.exists() == false) {
                folder.mkdir();
            }

            //Si el folder del serial no existe, crearlo
            rutaAlmacenar += "/" + serial + ".pdf";
            folder = new File(rutaAlmacenar);

            Files.copy(pdfFirmado.toPath(), folder.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return true;

        } catch (Exception e) {
            mensaje = e.getMessage();
            LOG.log(Level.SEVERE, "", e);
            return false;
        }
    }

    private static String login(java.lang.String usuario, java.lang.String clave) {
        webservice.ServicioWeb_Service service = new webservice.ServicioWeb_Service();
        webservice.ServicioWeb port = service.getServicioWebPort();
        return port.login(usuario, clave);
    }

    private static String buscarAni(java.lang.String nomDoc) {
        webservice.ServicioWeb_Service service = new webservice.ServicioWeb_Service();
        webservice.ServicioWeb port = service.getServicioWebPort();
        return port.buscarAni(nomDoc);
    }

    private static String guardarFirmaFuncionario(java.lang.String oficina, java.lang.String numDoc, java.lang.String cargo, byte[] firma, byte[] huella, String userLogin) {
        webservice.ServicioWeb_Service service = new webservice.ServicioWeb_Service();
        webservice.ServicioWeb port = service.getServicioWebPort();
        return port.guardarFirmaFuncionario(oficina, numDoc, cargo, firma, huella, userLogin);
    }

    private static String consultaRcxImagen(java.lang.String oficina, java.lang.String tipoRcx, java.lang.String fechaInscripcion) {
        webservice.ServicioWeb_Service service = new webservice.ServicioWeb_Service();
        webservice.ServicioWeb port = service.getServicioWebPort();
        return port.consultaRcxImagen(oficina, tipoRcx, fechaInscripcion);
    }

    private static String consultaRcxFirma(java.lang.String oficina, java.lang.String tipoRcx, java.lang.String fechaInscripcion) {
        webservice.ServicioWeb_Service service = new webservice.ServicioWeb_Service();
        webservice.ServicioWeb port = service.getServicioWebPort();
        return port.consultaRcxFirma(oficina, tipoRcx, fechaInscripcion);
    }

    private static String cunsultarImplicadosRcx(java.lang.String tipoRcx, java.lang.String idRcx) {
        webservice.ServicioWeb_Service service = new webservice.ServicioWeb_Service();
        webservice.ServicioWeb port = service.getServicioWebPort();
        return port.cunsultarImplicadosRcx(tipoRcx, idRcx);
    }

    private static String guardarFirmaHuellaImplicado(java.lang.String tipoRcx, java.lang.String idRcx, java.lang.String implicado, java.lang.String claseDoc, java.lang.String numDoc, java.lang.String nombre1, java.lang.String nombre2, java.lang.String apellido1, java.lang.String apellido2, byte[] firma, java.lang.String difFirma, byte[] huellaDer, java.lang.String difHuellaDer, java.lang.String dedoDer, byte[] huellaIzq, java.lang.String difHuellaIzq, java.lang.String dedoIzq, byte[] huellaPlan, java.lang.String difHuellaPlan, java.lang.String domicilio, java.lang.String usuario, java.lang.String oficina) {
        webservice.ServicioWeb_Service service = new webservice.ServicioWeb_Service();
        webservice.ServicioWeb port = service.getServicioWebPort();
        return port.guardarFirmaHuellaImplicado(tipoRcx, idRcx, implicado, claseDoc, numDoc, nombre1, nombre2, apellido1, apellido2, firma, difFirma, huellaDer, difHuellaDer, dedoDer, huellaIzq, difHuellaIzq, dedoIzq, huellaPlan, difHuellaPlan, domicilio, usuario, oficina);
    }

    private static String guardarDocAntecedente(java.lang.String tipoRcx, java.lang.String idRcx, java.lang.String oficina, java.lang.String tipoDoc, byte[] documento, String userLogin) {
        webservice.ServicioWeb_Service service = new webservice.ServicioWeb_Service();
        webservice.ServicioWeb port = service.getServicioWebPort();
        return port.guardarDocAntecedente(tipoRcx, idRcx, oficina, tipoDoc, documento, userLogin);
    }

    private static byte[] consultarPdf(java.lang.String idRcx, java.lang.String tipoRcx) {
        webservice.ServicioWeb_Service service = new webservice.ServicioWeb_Service();
        webservice.ServicioWeb port = service.getServicioWebPort();
        return port.consultarPdf(idRcx, tipoRcx);
    }

    private static String guardarPdfFirmado(byte[] pdfFirmado, java.lang.String tipoRcx, java.lang.String idRcx) {
        webservice.ServicioWeb_Service service = new webservice.ServicioWeb_Service();
        webservice.ServicioWeb port = service.getServicioWebPort();
        return port.guardarPdfFirmado(pdfFirmado, tipoRcx, idRcx);
    }

    public void borrarImagen(String archivo) {
        try {
            if (archivo.equals("")) {
                return;
            }
            File file = new File(archivo);
            if (file.exists()) {
                file.delete();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public String getFechaFormateada(Date fecha, String formato) {
        if (fecha != null) {
            SimpleDateFormat dateFormat = new SimpleDateFormat(formato, new Locale("es", "ES"));
            String fechaStr = dateFormat.format(fecha);

            return fechaStr;
        } else {
            return "";
        }
    }

    public String getMensaje() {
        return mensaje;
    }

    /**
     * <p>Modificacion</p>
     * <p>Se refactorizo el atributo {@code tipoGrupo tipoGrupo} a {@link #tipoPerfil tipoPerfil}</p>
     * <p>Jose Polo - 31/10/2018</p>
     */
    public class Usuario {

        private String id;
        private String login;
        private String nombre;
        private String grupo;
        private String tipoPerfil;
        private String codOficina;
        private String descOficina;

        public Usuario() {
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getLogin() {
            return login;
        }

        public void setLogin(String login) {
            this.login = login;
        }

        public String getNombre() {
            return nombre;
        }

        public void setNombre(String nombre) {
            this.nombre = nombre;
        }

        public String getGrupo() {
            return grupo;
        }

        public void setGrupo(String grupo) {
            this.grupo = grupo;
        }

        public String getTipoPerfil() {
            return tipoPerfil;
        }

        public void setTipoPerfil(String tipoPerfil) {
            this.tipoPerfil = tipoPerfil;
        }

        public String getCodOficina() {
            return codOficina;
        }

        public void setCodOficina(String codOficina) {
            this.codOficina = codOficina;
        }

        public String getDescOficina() {
            return descOficina;
        }

        public void setDescOficina(String descOficina) {
            this.descOficina = descOficina;
        }

    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public File getPdfSinFirmar() {
        return pdfSinFirmar;
    }

    public void setPdfSinFirmar(File pdfSinFirmar) {
        this.pdfSinFirmar = pdfSinFirmar;
    }

    public File getPdfFirmado() {
        return pdfFirmado;
    }

    public void setPdfFirmado(File pdfFirmado) {
        this.pdfFirmado = pdfFirmado;
    }

}
