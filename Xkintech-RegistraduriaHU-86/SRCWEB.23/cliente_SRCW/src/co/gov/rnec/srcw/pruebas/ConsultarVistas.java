package co.gov.rnec.srcw.pruebas;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.datatype.XMLGregorianCalendar;
import ws.consultas.vniprcn.ConsultaVNIPRCNRequest;
import ws.consultas.vrcd.CodigoRespuesta;
import ws.consultas.vrcd.ConsultaVRCDResponse;
import ws.consultas.vrcd.Ok;
import ws.consultas.vrcd.RegistroVRCD;
import ws.consultas.vrcm.ConsultaVRCMResponse;
import ws.consultas.vrcm.RegistroVRCM;
import ws.consultas.vrcn.ConsultaVRCNResponse;
import ws.consultas.vrcn.RegistroVRCN;
import ws.consultas.vti.RegistroVTI;
import ws.consultas.vti.ConsultaVTIResponse;
import ws.consultas.vniprcn.RegistroVNIPRCN;
import ws.consultas.vniprcn.ConsultaVNIPRCNResponse;
import ws.consultas.vrcd.ConsultaVRCDRequest;
import ws.consultas.vrcm.CodigoError;
import ws.consultas.vrcm.ConsultaVRCMRequest;
import ws.consultas.vrcn.ConsultaVRCNRequest;
import ws.consultas.vti.ConsultaVTIRequest;

/**
 * Clase diseñada para emular el funcionamiento del web service implementado por
 * la compañia Morpho. Se utiliza para realizar pruebas de funcionamiento de la
 * aplicación SRCW.
 *
 * @author José Santiago Polo Acosta
 */
public class ConsultarVistas {

    private ConsultarVistas() {
    }
    private static final Logger LOG = Logger.getLogger(ConsultarVistas.class.getName());

    /**
     * Realiza la conexión a la base de datos
     *
     * @return objeto Connection
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    private static Connection conect() throws SQLException, ClassNotFoundException {
        /*
        String myDriver = "com.sybase.jdbc4.jdbc.SybDriver";
        String myUrl = "jdbc:sybase:Tds:192.168.17.30:5000/replica";
        Class.forName(myDriver);
        return DriverManager.getConnection(myUrl, "Idsystem", "systemId");
         */

        String myDriver = "org.gjt.mm.mysql.Driver";
        String myUrl = "jdbc:mysql://172.20.60.76:3306/anirc";
        Class.forName(myDriver);
        return DriverManager.getConnection(myUrl, "desa", "desa");

    }

    /**
     * Realiza consultas a la vista VRCD basadas en el request recibido.
     *
     * @param request
     * @return un objeto ConsultaVRCDResponse que contiene la respuesta a la
     * consulta
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    public static ConsultaVRCDResponse consultarVRCD(ConsultaVRCDRequest request) throws SQLException, ClassNotFoundException {

        StringBuilder sql = new StringBuilder();
        ArrayList<String> parametros = new ArrayList();
        sql.append("SELECT * FROM VRCD v WHERE 1=1");
        if (request.getCaso1() != null) {
            sql.append(" AND v.SERIAL = ?");
            parametros.add(request.getCaso1().getSerial());
            if (request.getCaso1().getCodOficina() != null) {
                sql.append(" AND v.codOficina = ?");
                parametros.add(request.getCaso1().getCodOficina());
            }
            if (request.getCaso1().getEstado() != null) {
                sql.append(" AND v.estado = ?");
                parametros.add(request.getCaso1().getEstado());
            }
            if (request.getCaso1().getFechaInscripcion() != null) {
                sql.append(" AND v.fechaInscripcion = ?");
                parametros.add(xmlGregorianCalendarAString((XMLGregorianCalendar)request.getCaso1().getFechaInscripcion()));
            }
        }

        if (request.getCaso2() != null) {
            sql.append(" AND v.claseDocIdentidadFallecido = ?");
            parametros.add(request.getCaso2().getTipodocDoc().getTipodoc());
            sql.append(" AND v.numDocIdentidadFallecido = ?");
            parametros.add(request.getCaso2().getTipodocDoc().getDoc());
        }
        if (request.getCaso3() != null) {
            sql.append(" AND v.apellido1Fallecido = ?");
            parametros.add(request.getCaso3().getNAF().getApellidos().getApellido1());
            if (request.getCaso3().getNAF().getApellidos().getApellido2() != null
                    && !request.getCaso3().getNAF().getApellidos().getApellido2().isEmpty()) {
                sql.append(" AND v.apellido2Fallecido = ?");
                parametros.add(request.getCaso3().getNAF().getApellidos().getApellido2());
            }
            sql.append(" AND v.nombre1Fallecido = ?");
            parametros.add(request.getCaso3().getNAF().getNombres().getNombre1());
            if (request.getCaso3().getNAF().getNombres().getNombre2() != null
                    && !request.getCaso3().getNAF().getNombres().getNombre2().isEmpty()) {
                sql.append(" AND v.nombre2Fallecido = ?");
                parametros.add(request.getCaso3().getNAF().getNombres().getNombre2());
            }
            sql.append(" AND v.fechaDefuncion = ?");
            parametros.add(xmlGregorianCalendarAString((XMLGregorianCalendar)request.getCaso3().getNAF().getFecha()));
            if (request.getCaso3().getGenero() != null) {
                sql.append(" AND v.sexo = ?");
                parametros.add(request.getCaso3().getGenero());
            }
            if (request.getCaso3().getPaisDefuncion() != null) {
                sql.append(" AND v.paisDefuncion = ?");
                parametros.add(request.getCaso3().getPaisDefuncion().toString());
            }
            if (request.getCaso3().getDeptoDefuncion() != null) {
                sql.append(" AND v.deptoDefuncion = ?");
                parametros.add(request.getCaso3().getDeptoDefuncion().toString());
            }
            if (request.getCaso3().getMpioDefuncion() != null) {
                sql.append(" AND v.mpioDefuncion = ?");
                parametros.add(request.getCaso3().getMpioDefuncion().toString());
            }
            if (request.getCaso3().getCorregDefuncion() != null) {
                sql.append(" AND v.corregDefuncion = ?");
                parametros.add(request.getCaso3().getCorregDefuncion().toString());
            }

        }

        PreparedStatement ps = null;
        ResultSet rs = null;
        Connection con = null;
        ConsultaVRCDResponse respuesta = new ConsultaVRCDResponse();
        RegistroVRCD registro;
        try {
            con = conect();
            ps = con.prepareStatement(sql.toString());
            int i = 1;
            for(String param: parametros){
                ps.setString(i++, param);
            }
            LOG.log(Level.INFO, "Consulta generada {0}",ps);
            rs = ps.executeQuery();
            while (rs.next()) {
                LOG.log(Level.INFO, "Registro encontrado en VRCD");
                registro = new RegistroVRCD();
                registro.setSerial(rs.getString("SERIAL"));
                registro.setFechaInscripcion(rs.getString("fechaInscripcion"));
                registro.setEstado(rs.getString("estado"));
                registro.setCodOficina(rs.getString("codOficina"));
                registro.setClaseDocIdentidadFallecido(rs.getString("claseDocIdentidadFallecido"));
                registro.setNumDocIdentidadFallecido(rs.getString("numDocIdentidadFallecido"));
                registro.setApellido1Fallecido(rs.getString("apellido1Fallecido"));
                registro.setApellido2Fallecido(rs.getString("apellido2Fallecido"));
                registro.setNombre1Fallecido(rs.getString("nombre1Fallecido"));
                registro.setNombre2Fallecido(rs.getString("nombre2Fallecido"));
                registro.setSexo(rs.getString("sexo"));
                registro.setPaisDefuncion(rs.getString("paisDefuncion"));
                registro.setDeptoDefuncion(rs.getString("deptoDefuncion"));
                registro.setMpioDefuncion(rs.getString("mpioDefuncion"));
                registro.setCorregDefuncion(rs.getString("corregDefuncion"));
                registro.setFechaDefuncion(rs.getString("fechaDefuncion"));
                registro.setHoraDefuncion(rs.getString("horaDefuncion"));
                registro.setFechaSentencia(rs.getString("fechaSentencia"));
                registro.setCargoFuncionario(rs.getString("cargoFuncionario"));
                registro.setNombresFuncionario(rs.getString("nombresFuncionario"));
                registro.setTipoDeclarante(rs.getString("tipoDeclarante"));
                registro.setTipoDeclaranteJuridico(rs.getString("tipoDeclaranteJuridico"));
                registro.setClaseDocIdentidadDenunciante(rs.getString("claseDocIdentidadDenunciante"));
                registro.setNumDocIdentidadDenunciante(rs.getString("numDocIdentidadDenunciante"));
                registro.setApellido1Denunciante(rs.getString("apellido1Denunciante"));
                registro.setApellido2Denunciante(rs.getString("apellido2Denunciante"));
                registro.setNombre1Denunciante(rs.getString("nombre1Denunciante"));
                registro.setNombre2Denunciante(rs.getString("nombre2Denunciante"));
                registro.setNumDocIdentidadTestigo1(rs.getString("numDocIdentidadTestigo1"));
                registro.setClaseDocIdentidadTestigo1(rs.getString("claseDocIdentidadTestigo1"));
                registro.setApellido1Testigo1(rs.getString("apellido1Testigo1"));
                registro.setApellido2Testigo1(rs.getString("apellido2Testigo1"));
                registro.setNombre1Testigo1(rs.getString("nombre1Testigo1"));
                registro.setNombre2Testigo1(rs.getString("nombre2Testigo1"));
                registro.setNumDocIdentidadTestigo2(rs.getString("numDocIdentidadTestigo2"));
                registro.setClaseDocIdentidadTestigo2(rs.getString("claseDocIdentidadTestigo2"));
                registro.setApellido1Testigo2(rs.getString("apellido1Testigo2"));
                registro.setApellido2Testigo2(rs.getString("apellido2Testigo2"));
                registro.setNombre1Testigo2(rs.getString("nombre1Testigo2"));
                registro.setNombre2Testigo2(rs.getString("nombre2Testigo2"));
                registro.setNombresFuncionarioAutoriza(rs.getString("nombresFuncionarioAutoriza"));
                registro.setDocAntecedente(rs.getString("docAntecedente"));
                registro.setNumCertificadoDefuncion(rs.getString("numCertificadoDefuncion"));
                registro.setNotas(rs.getString("notas"));
                respuesta.getRegistroVRCD().add(registro);
            }
        } finally {
            if (ps != null) {
                ps.close();
            }
            if (rs != null) {
                rs.close();
            }
            if (con != null) {
                con.close();
            }
        }

        CodigoRespuesta res = new CodigoRespuesta();
        if(respuesta.getRegistroVRCD().isEmpty()){
            res.setCodigoError(ws.consultas.vrcd.CodigoError.DB_DATOS_NO_ENCONTRADOS);
            res.setError("No se encontraron datos");
            res.setEstado(Ok.KO);
        }else{
            res.setCodigoError(null);
            res.setError(null);
            res.setEstado(Ok.OK);
        }       
        respuesta.setCodigoRespuesta(res);
        respuesta.setNUT(45454l);
        return respuesta;

    }

    /**
     * Realiza consultas a la vista VRCM basadas en el request recibido.
     *
     * @param request
     * @return un objeto ConsultaVRCMResponse que contiene la respuesta a la
     * consulta
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    public static ConsultaVRCMResponse consultarVRCM(ConsultaVRCMRequest request) throws SQLException, ClassNotFoundException {

        StringBuilder sql = new StringBuilder();
        ArrayList<String> parametros = new ArrayList();
        sql.append("SELECT * FROM VRCM v WHERE 1=1");
        if (request.getCaso1() != null) {
            sql.append(" AND v.SERIAL = ?");
            parametros.add(request.getCaso1().getSerial());
            if (request.getCaso1().getCodOficina() != null) {
                sql.append(" AND v.codOficina = ?");
                parametros.add(request.getCaso1().getCodOficina());
            }
            if (request.getCaso1().getEstado() != null) {
                sql.append(" AND v.estado = ?");
                parametros.add(request.getCaso1().getEstado());
            }
            if (request.getCaso1().getFechaInscripcion() != null) {
                sql.append(" AND v.fechaInscripcion = ?");
                parametros.add(xmlGregorianCalendarAString((XMLGregorianCalendar)request.getCaso1().getFechaInscripcion()));
            }
        }

        if (request.getCaso2() != null) {
            sql.append(" AND ((v.claseDocContrayente = ?");
            parametros.add(request.getCaso2().getTipodocDoc().getTipodoc());
            sql.append(" AND v.numDocContrayente = ?)");
            parametros.add(request.getCaso2().getTipodocDoc().getDoc());
            sql.append(" OR (v.claseDocDeLaContrayente = ?");
            parametros.add(request.getCaso2().getTipodocDoc().getTipodoc());
            sql.append(" AND v.numDocDeLaContrayente = ?))");
            parametros.add(request.getCaso2().getTipodocDoc().getDoc());
        }
        if (request.getCaso3() != null) {
            sql.append(" AND ((v.primerApellidoContrayente = ?");
            parametros.add(request.getCaso3().getNAF().getApellidos().getApellido1());
            if (request.getCaso3().getNAF().getApellidos().getApellido2() != null
                    && !request.getCaso3().getNAF().getApellidos().getApellido2().isEmpty()) {
                sql.append(" AND v.segundoApellidoContrayente = ?");
                parametros.add(request.getCaso3().getNAF().getApellidos().getApellido2());
            }
            sql.append(" AND v.primerNombreContrayente = ?");
            parametros.add(request.getCaso3().getNAF().getNombres().getNombre1());
            if (request.getCaso3().getNAF().getNombres().getNombre2() != null
                    && !request.getCaso3().getNAF().getNombres().getNombre2().isEmpty()) {
                sql.append(" AND v.segundoNombreContrayente = ?)");
                parametros.add(request.getCaso3().getNAF().getNombres().getNombre2());
            } else {
                sql.append(")");
            }

            sql.append(" OR (v.primerApellidoDeLaContrayente = ?");
            parametros.add(request.getCaso3().getNAF().getApellidos().getApellido1());
            if (request.getCaso3().getNAF().getApellidos().getApellido2() != null
                    && !request.getCaso3().getNAF().getApellidos().getApellido2().isEmpty()) {
                sql.append(" AND v.segundoApellidoDeLaContrayente = ?))");
                parametros.add(request.getCaso3().getNAF().getApellidos().getApellido2());
            }
            sql.append(" AND v.primerNombreDeLaContrayente = ?");
            parametros.add(request.getCaso3().getNAF().getNombres().getNombre1());
            if (request.getCaso3().getNAF().getNombres().getNombre2() != null
                    && !request.getCaso3().getNAF().getNombres().getNombre2().isEmpty()) {
                sql.append(" AND v.segundoNombreDeLaContrayente = ?");
                parametros.add(request.getCaso3().getNAF().getNombres().getNombre2());
            } else {
                sql.append("))");
            }
            sql.append(" AND v.fechaCelebracionMatrimonio = ?");
            parametros.add(xmlGregorianCalendarAString((XMLGregorianCalendar)request.getCaso3().getNAF().getFecha()));
            if (request.getCaso3().getFechaNacimiento() != null) {
                sql.append(" AND (v.fechaNacimientoElContrayente = ?");
                parametros.add(xmlGregorianCalendarAString((XMLGregorianCalendar)request.getCaso3().getFechaNacimiento()));
                sql.append(" OR v.fechaNacimientoLaContrayente = ?)");
                parametros.add(xmlGregorianCalendarAString((XMLGregorianCalendar)request.getCaso3().getFechaNacimiento()));
            }
        }

        PreparedStatement ps = null;
        ResultSet rs = null;
        Connection con = null;

        ConsultaVRCMResponse respuesta = new ConsultaVRCMResponse();
        RegistroVRCM registro;
        try {
            con = conect();
            ps = con.prepareStatement(sql.toString());
            int i = 1;
            for(String param: parametros){
                ps.setString(i++, param);
            }
            LOG.log(Level.INFO, "Consulta generada {0}", ps);
            rs = ps.executeQuery();
            while (rs.next()) {
                LOG.log(Level.INFO, "Registro encontrado en VRCM");
                registro = new RegistroVRCM();
                registro.setSerial(rs.getString("SERIAL"));
                registro.setFechaInscripcion(rs.getString("fechaInscripcion"));
                registro.setEstado(rs.getString("estado"));
                registro.setCodOficina(rs.getString("codOficina"));
                registro.setPaisCelebracion(rs.getString("paisCelebracion"));
                registro.setDeptoCelebracion(rs.getString("deptoCelebracion"));
                registro.setMpioCelebracion(rs.getString("mpioCelebracion"));
                registro.setFechaCelebracionMatrimonio(rs.getString("fechaCelebracionMatrimonio"));
                registro.setPrimerApellidoContrayente(rs.getString("primerApellidoContrayente"));
                registro.setSegundoApellidoContrayente(rs.getString("segundoApellidoContrayente"));
                registro.setPrimerNombreContrayente(rs.getString("primerNombreContrayente"));
                registro.setSegundoNombreContrayente(rs.getString("segundoNombreContrayente"));
                registro.setClaseDocContrayente(rs.getString("claseDocContrayente"));
                registro.setNumDocContrayente(rs.getString("numDocContrayente"));
                registro.setPrimerApellidoDeLaContrayente(rs.getString("primerApellidoDeLaContrayente"));
                registro.setSegundoApellidoDeLaContrayente(rs.getString("segundoApellidoDeLaContrayente"));
                registro.setPrimerNombreDeLaContrayente(rs.getString("primerNombreDeLaContrayente"));
                registro.setSegundoNombreDeLaContrayente(rs.getString("segundoNombreDeLaContrayente"));
                registro.setClaseDocDeLaContrayente(rs.getString("claseDocDeLaContrayente"));
                registro.setNumDocDeLaContrayente(rs.getString("numDocDeLaContrayente"));
                registro.setTipoDeclarante(rs.getString("tipoDeclarante"));
                registro.setTipoDeclaranteJuridico(rs.getString("tipoDeclaranteJuridico"));
                registro.setClaseDocDenunciante(rs.getString("claseDocDenunciante"));
                registro.setNumDocDenunciante(rs.getString("numDocDenunciante"));
                registro.setPrimerApellidoDenunciante(rs.getString("primerApellidoDenunciante"));
                registro.setSegundoApellidoDenunciante(rs.getString("segundoApellidoDenunciante"));
                registro.setPrimerNombreDenunciante(rs.getString("primerNombreDenunciante"));
                registro.setSegundoNombreDenunciante(rs.getString("segundoNombreDenunciante"));
                registro.setClaseMatrimonio(rs.getString("claseMatrimonio"));
                registro.setTipoDocAntecedente(rs.getString("tipoDocAntecedente"));
                registro.setNumDocAntecedente(rs.getString("numDocAntecedente"));
                registro.setEntidadCapitulaciones(rs.getString("entidadCapitulaciones"));
                registro.setDescrentidadCapitulaciones(rs.getString("desccrentidadCapitulaciones"));
                registro.setNumNotaria(rs.getString("numNotaria"));
                registro.setNumEscritura(rs.getString("numEscritura"));
                registro.setFechaOtorgamientoEscritura(rs.getString("fechaOtorgamientoEscritura"));
                registro.setFechaNacimientoElContrayente(rs.getString("fechaNacimientoElContrayente"));
                registro.setFechaNacimientoLaContrayente(rs.getString("fechaNacimientoLaContrayente"));
                registro.setDatosHijosLegitimados1(rs.getString("datosHijosLegitimados1"));
                registro.setDatosHijosLegitimados2(rs.getString("datosHijosLegitimados2"));
                registro.setDatosHijosLegitimados3(rs.getString("datosHijosLegitimados3"));
                registro.setDatosHijosLegitimados4(rs.getString("datosHijosLegitimados4"));
                registro.setDatosHijosLegitimados5(rs.getString("datosHijosLegitimados5"));
                registro.setDatosHijosLegitimados6(rs.getString("datosHijosLegitimados6"));
                registro.setDatosHijosLegitimados7(rs.getString("datosHijosLegitimados7"));
                registro.setDatosHijosLegitimados8(rs.getString("datosHijosLegitimados8"));
                registro.setDatosHijosAdicionales(rs.getString("datosHijosAdicionales"));
                registro.setFuncionarioQueAutoriza(rs.getString("funcionarioQueAutoriza"));
                registro.setNotas(rs.getString("notas"));
                respuesta.getRegistroVRCM().add(registro);
            }
        } finally {
            if (ps != null) {
                ps.close();
            }
            if (rs != null) {
                rs.close();
            }
            if (con != null) {
                con.close();
            }
        }
        ws.consultas.vrcm.CodigoRespuesta error = new ws.consultas.vrcm.CodigoRespuesta();
        if(respuesta.getRegistroVRCM().isEmpty()){
            error.setCodigoError(CodigoError.DB_DATOS_NO_ENCONTRADOS);
            error.setError("No se encontraron datos");
            error.setEstado(ws.consultas.vrcm.Ok.KO);
        }else{
            error.setCodigoError(null);
            error.setError(null);
            error.setEstado(ws.consultas.vrcm.Ok.OK);
        }
        respuesta.setCodigoRespuesta(error);
        respuesta.setNUT(45454l);
        return respuesta;

    }

    /**
     * Realiza consultas a la vista VRCN basadas en el request recibido.
     *
     * @param request
     * @return un objeto ConsultaVRCNResponse que contiene la respuesta a la
     * consulta
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    public static ConsultaVRCNResponse consultarVRCN(ConsultaVRCNRequest request) throws SQLException, ClassNotFoundException {

        StringBuilder sql = new StringBuilder();
        ArrayList<String> parametros = new ArrayList();
        sql.append("SELECT * FROM VRCN v WHERE 1=1");
        if (request.getCaso1() != null) {
            sql.append(" AND v.SERIAL = ?");
            parametros.add(request.getCaso1().getSerial());
            if (request.getCaso1().getCodOficina() != null) {
                sql.append(" AND v.codOficina = ?");
                parametros.add(request.getCaso1().getCodOficina());
            }
            if (request.getCaso1().getEstado() != null) {
                sql.append(" AND v.estado = ?");
                parametros.add(request.getCaso1().getEstado());
            }
            if (request.getCaso1().getFechaInscripcion() != null) {
                sql.append(" AND v.fechaInscripcion = ?");
                parametros.add(xmlGregorianCalendarAString((XMLGregorianCalendar)request.getCaso1().getFechaInscripcion()));
            }

        }

        if (request.getCaso2() != null) {
            sql.append(" AND v.claseDoc = ?");
            parametros.add(request.getCaso2().getTipodocDoc().getTipodoc());
            sql.append(" AND v.numDoc = ?");
            parametros.add(request.getCaso2().getTipodocDoc().getDoc());
        }
        if (request.getCaso3() != null) {
            if (request.getCaso3().getNUIP().matches("\\d+")) {
                sql.append(" AND v.NUIPNumerico = ?");
            } else {
                sql.append(" AND v.NUIPAlfanumerico = ?");
            }
            parametros.add(request.getCaso3().getNUIP());
        }

        if (request.getCaso4() != null) {
            sql.append(" AND v.apellido1 = ?");
            parametros.add(request.getCaso4().getNAF().getApellidos().getApellido1());
            if (request.getCaso4().getNAF().getApellidos().getApellido2() != null
                    && !request.getCaso4().getNAF().getApellidos().getApellido2().isEmpty()) {
                sql.append(" AND v.apellido2 = ?");
                parametros.add(request.getCaso4().getNAF().getApellidos().getApellido2());
            }
            sql.append(" AND v.nombre1 = ?");
            parametros.add(request.getCaso4().getNAF().getNombres().getNombre1());
            if (request.getCaso4().getNAF().getNombres().getNombre2() != null
                    && !request.getCaso4().getNAF().getNombres().getNombre2().isEmpty()) {
                sql.append(" AND v.nombre2 = ?");
                parametros.add(request.getCaso4().getNAF().getNombres().getNombre2());
            }
            sql.append(" AND v.fechaNacimiento = ?");
            parametros.add(xmlGregorianCalendarAString((XMLGregorianCalendar)request.getCaso4().getNAF().getFecha()));
            if (request.getCaso4().getGenero() != null) {
                sql.append(" AND v.sexo = ?");
                parametros.add(request.getCaso4().getGenero());
            }
            if (request.getCaso4().getPaisNacimiento() != null) {
                sql.append(" AND v.paisNacimiento = ?");
                parametros.add(request.getCaso4().getPaisNacimiento().toString());
            }
            if (request.getCaso4().getDeptoNacimiento() != null) {
                sql.append(" AND v.deptoNacimiento = ?");
                parametros.add(request.getCaso4().getDeptoNacimiento().toString());
            }
            if (request.getCaso4().getMpioNacimiento() != null) {
                sql.append(" AND v.mpioNacimiento = ?");
                parametros.add(request.getCaso4().getMpioNacimiento().toString());
            }
            if (request.getCaso4().getCorregNacimiento() != null) {
                sql.append(" AND v.corregNacimiento = ?");
                parametros.add(request.getCaso4().getCorregNacimiento().toString());
            }
        }

        PreparedStatement ps = null;
        ResultSet rs = null;
        Connection con = null;
        ConsultaVRCNResponse respuesta = new ConsultaVRCNResponse();
        RegistroVRCN registro;
        try {
            con = conect();
            ps = con.prepareStatement(sql.toString());
            int i = 1;
            for(String param: parametros){
                ps.setString(i++, param);
            }
            LOG.log(Level.INFO, "Consulta generada {0}", ps);
            rs = ps.executeQuery();
            while (rs.next()) {
                LOG.log(Level.INFO, "Registro encontrado en VRCN");
                registro = new RegistroVRCN();
                registro.setSerial(rs.getString("SERIAL"));
                registro.setFechaInscripcion(rs.getString("fechaInscripcion"));
                registro.setEstado(rs.getString("estado"));
                registro.setCodOficina(rs.getString("codOficina"));
                registro.setClaseDoc(rs.getString("claseDoc"));
                registro.setNUIPConversion(rs.getString("NUIPAlfanumerico"));
                registro.setNUIP(rs.getString("NUIPNumerico"));
                registro.setNombre1(rs.getString("nombre1"));
                registro.setNombre2(rs.getString("nombre2"));
                registro.setApellido1(rs.getString("apellido1"));
                registro.setApellido2(rs.getString("apellido2"));
                registro.setSexo(rs.getString("sexo"));
                registro.setFechaNacimiento(rs.getString("fechaNacimiento"));
                registro.setPaisNacimiento(rs.getString("paisNacimiento"));
                registro.setDeptoNacimiento(rs.getString("deptoNacimiento"));
                registro.setMpioNacimiento(rs.getString("mpioNacimiento"));
                registro.setCorregNacimiento(rs.getString("corregNacimiento"));
                registro.setPrimeraNacionalidadInscrito(rs.getString("primeraNacionalidadInscrito"));
                registro.setSegundaNacionalidadInscrito(rs.getString("segundaNacionalidadInscrito"));
                registro.setHoraNacimientoInscrito(rs.getString("horaNacimientoInscrito"));
                registro.setGrupoSang(rs.getString("grupoSang"));
                registro.setTipoFiliacion(rs.getString("tipoFiliacion"));
                registro.setTipoDocAntecedente(rs.getString("tipoDocAntecedente"));
                registro.setNumCertificadoNacidoVivo(rs.getString("numCertificadoNacidoVivo"));
                registro.setClaseDocMadre(rs.getString("claseDocMadre"));
                registro.setNumDocMadre(rs.getString("numDocMadre"));
                registro.setPrimerApellidoMadre(rs.getString("primerApellidoMadre"));
                registro.setSegundoApellidoMadre(rs.getString("segundoApellidoMadre"));
                registro.setPrimerNombreMadre(rs.getString("primerNombreMadre"));
                registro.setSegundoNombreMadre(rs.getString("segundoNombreMadre"));
                registro.setPrimeraNacionalidadMadre(rs.getString("primeraNacionalidadMadre"));
                registro.setSegundaNacionalidadMadre(rs.getString("segundaNacionalidadMadre"));
                registro.setClaseDocPadre(rs.getString("claseDocPadre"));
                registro.setNumDocPadre(rs.getString("numDocPadre"));
                registro.setPrimerApellidoPadre(rs.getString("primerApellidoPadre"));
                registro.setSegundoApellidoPadre(rs.getString("segundoApellidoPadre"));
                registro.setPrimerNombrePadre(rs.getString("primerNombrePadre"));
                registro.setSegundoNombrePadre(rs.getString("segundoNombrePadre"));
                registro.setPrimeraNacionalidadPadre(rs.getString("primeraNacionalidadPadre"));
                registro.setSegundaNacionalidadPadre(rs.getString("segundaNacionalidadPadre"));
                registro.setTipoDeclarante(rs.getString("tipoDeclarante"));
                registro.setTipoDeclaranteJuridico(rs.getString("tipoDeclaranteJuridico"));
                registro.setClaseDocDeclarante(rs.getString("claseDocDeclarante"));
                registro.setNumDocDeclarante(rs.getString("numDocDeclarante"));
                registro.setPrimerApellidoDeclarante(rs.getString("primerApellidoDeclarante"));
                registro.setSegundoApellidoDeclarante(rs.getString("segundoApellidoDeclarante"));
                registro.setPrimerNombreDeclarante(rs.getString("primerNombreDeclarante"));
                registro.setSegundoNombreDeclarante(rs.getString("segundoNombreDeclarante"));
                registro.setClaseDocTestigo1(rs.getString("claseDocTestigo1"));
                registro.setNumDocTestigo1(rs.getString("numDocTestigo1"));
                registro.setPrimerApellidoTestigo1(rs.getString("primerApellidoTestigo1"));
                registro.setSegundoApellidoTestigo1(rs.getString("segundoApellidoTestigo1"));
                registro.setPrimerNombreTestigo1(rs.getString("primerNombreTestigo1"));
                registro.setSegundoNombreTestigo1(rs.getString("segundoNombreTestigo1"));
                registro.setClaseDocTestigo2(rs.getString("claseDocTestigo2"));
                registro.setNumDocTestigo2(rs.getString("numDocTestigo2"));
                registro.setPrimerApellidoTestigo2(rs.getString("primerApellidoTestigo2"));
                registro.setSegundoApellidoTestigo2(rs.getString("segundoApellidoTestigo2"));
                registro.setPrimerNombreTestigo2(rs.getString("primerNombreTestigo2"));
                registro.setSegundoNombreTestigo2(rs.getString("segundoNombreTestigo2"));
                registro.setNombreFuncionarioAutoriza(rs.getString("nombreFuncionarioAutoriza"));
                registro.setNotas(rs.getString("notas"));
                registro.setNumDoc(rs.getString("numDoc"));
                respuesta.getRegistroVRCN().add(registro);
            }
        } finally {
            if (ps != null) {
                ps.close();
            }
            if (rs != null) {
                rs.close();
            }
            if (con != null) {
                con.close();
            }
        }

        ws.consultas.vrcn.CodigoRespuesta error = new ws.consultas.vrcn.CodigoRespuesta();
        if(respuesta.getRegistroVRCN().isEmpty()){
            error.setCodigoError(ws.consultas.vrcn.CodigoError.DB_DATOS_NO_ENCONTRADOS);
            error.setError("No se encontraron datos");
            error.setEstado(ws.consultas.vrcn.Ok.KO);
        }else{
            error.setCodigoError(null);
            error.setError(null);
            error.setEstado(ws.consultas.vrcn.Ok.OK);
        }
        respuesta.setCodigoRespuesta(error);
        respuesta.setNUT(45454l);
        return respuesta;

    }

    /**
     * Realiza consultas a la vista VNIPRCN basadas en el request recibido.
     *
     * @param request
     * @return un objeto ConsultaVNIPRCNResponse que contiene la respuesta a la
     * consulta
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    public static ConsultaVNIPRCNResponse consultarVNIPRCN(ConsultaVNIPRCNRequest request) throws SQLException, ClassNotFoundException {

        StringBuilder sql = new StringBuilder();
        ArrayList<String> parametros = new ArrayList();
        sql.append("SELECT * FROM VNIPRCN v WHERE 1=1");
        if (request.getCaso1() != null) {
            sql.append(" AND v.SERIAL = ?");
            parametros.add(request.getCaso1().getSerial());
            if (request.getCaso1().getCodOficina() != null) {
                sql.append(" AND v.codOficina = ?");
                parametros.add(request.getCaso1().getCodOficina());
            }
            if (request.getCaso1().getEstado() != null) {
                sql.append(" AND v.estado = ?");
                parametros.add(request.getCaso1().getEstado());
            }
            if (request.getCaso1().getFechaInscripcion() != null) {
                sql.append(" AND v.fechaInscripcion = ?");
                parametros.add(xmlGregorianCalendarAString((XMLGregorianCalendar)request.getCaso1().getFechaInscripcion()));
            }
        }

        if (request.getCaso2() != null) {
            sql.append(" AND v.claseDoc = ?");
            parametros.add(request.getCaso2().getTipodocDoc().getTipodoc());
            sql.append(" AND v.numDoc = ?");
            parametros.add(request.getCaso2().getTipodocDoc().getDoc());
        }
        if (request.getCaso3() != null) {
            sql.append(" AND v.apellido1 = ?");
            parametros.add(request.getCaso3().getNAF().getApellidos().getApellido1());
            if (request.getCaso3().getNAF().getApellidos().getApellido2() != null
                    && !request.getCaso3().getNAF().getApellidos().getApellido2().isEmpty()) {
                sql.append(" AND v.apellido2 = ?");
                parametros.add(request.getCaso3().getNAF().getApellidos().getApellido2());
            }
            sql.append(" AND v.nombre1 = ?");
            parametros.add(request.getCaso3().getNAF().getNombres().getNombre1());
            if (request.getCaso3().getNAF().getNombres().getNombre2() != null
                    && !request.getCaso3().getNAF().getNombres().getNombre2().isEmpty()) {
                sql.append(" AND v.nombre2 = ?");
                parametros.add(request.getCaso3().getNAF().getNombres().getNombre2());
            }
            sql.append(" AND v.fechaNacimiento = ?");
            parametros.add(xmlGregorianCalendarAString((XMLGregorianCalendar)request.getCaso3().getNAF().getFecha()));
            if (request.getCaso3().getGenero() != null) {
                sql.append(" AND v.sexo = ?");
                parametros.add(request.getCaso3().getGenero());
            }
            if (request.getCaso3().getPaisNacimiento() != null) {
                sql.append(" AND v.paisNacimiento = ?");
                parametros.add(request.getCaso3().getPaisNacimiento().toString());
            }
            if (request.getCaso3().getDeptoNacimiento() != null) {
                sql.append(" AND v.deptoNacimiento = ?");
                parametros.add(request.getCaso3().getDeptoNacimiento().toString());
            }
            if (request.getCaso3().getMpioNacimiento() != null) {
                sql.append(" AND v.mpioNacimiento = ?");
                parametros.add(request.getCaso3().getMpioNacimiento().toString());
            }
            if (request.getCaso3().getCorregNacimiento() != null) {
                sql.append(" AND v.corregNacimiento = ?");
                parametros.add(request.getCaso3().getCorregNacimiento().toString());
            }
        }

        if (request.getCaso4() != null) {
            sql.append(" AND v.nip = ?");
            parametros.add(request.getCaso4().getNIP());
        }

        PreparedStatement ps = null;
        ResultSet rs = null;
        Connection con = null;

        ConsultaVNIPRCNResponse respuesta = new ConsultaVNIPRCNResponse();
        RegistroVNIPRCN registro;

        try {
            con = conect();
            ps = con.prepareStatement(sql.toString());
            int i = 1;
            for(String param: parametros){
                ps.setString(i++, param);
            }
            LOG.log(Level.INFO, "Consulta generada {0}", ps);
            rs = ps.executeQuery();
            while (rs.next()) {
                LOG.log(Level.INFO, "Registro encontrado en VNIPRCN");
                registro = new RegistroVNIPRCN();
                registro.setSerial(rs.getString("SERIAL"));
                registro.setFechaInscripcion(rs.getString("fechaInscripcion"));
                registro.setEstado(rs.getString("estado"));
                registro.setCodOficina(rs.getString("codOficina"));
                registro.setClaseDoc(rs.getString("claseDoc"));
                registro.setNombre1(rs.getString("nombre1"));
                registro.setNombre2(rs.getString("nombre2"));
                registro.setApellido1(rs.getString("apellido1"));
                registro.setApellido2(rs.getString("apellido2"));
                registro.setSexo(rs.getString("sexo"));
                registro.setFechaNacimiento(rs.getString("fechaNacimiento"));
                registro.setPaisNacimiento(rs.getString("paisNacimiento"));
                registro.setDeptoNacimiento(rs.getString("deptoNacimiento"));
                registro.setMpioNacimiento(rs.getString("mpioNacimiento"));
                registro.setCorregNacimiento(rs.getString("corregNacimiento"));
                registro.setPrimeraNacionalidadInscrito(rs.getString("primeraNacionalidadInscrito"));
                registro.setSegundaNacionalidadInscrito(rs.getString("segundaNacionalidadInscrito"));
                registro.setHoraNacimientoInscrito(rs.getString("horaNacimientoInscrito"));
                registro.setGrupoSang(rs.getString("grupoSang"));
                registro.setTipoFiliacion(rs.getString("tipoFiliacion"));
                registro.setTipoDocAntecedente(rs.getString("tipoDocAntecedente"));
                registro.setNumCertificadoNacidoVivo(rs.getString("numCertificadoNacidoVivo"));
                registro.setClaseDocMadre(rs.getString("claseDocMadre"));
                registro.setNumDocMadre(rs.getString("numDocMadre"));
                registro.setPrimerApellidoMadre(rs.getString("primerApellidoMadre"));
                registro.setSegundoApellidoMadre(rs.getString("segundoApellidoMadre"));
                registro.setPrimerNombreMadre(rs.getString("primerNombreMadre"));
                registro.setSegundoNombreMadre(rs.getString("segundoNombreMadre"));
                registro.setPrimeraNacionalidadMadre(rs.getString("primeraNacionalidadMadre"));
                registro.setSegundaNacionalidadMadre(rs.getString("segundaNacionalidadMadre"));
                registro.setClaseDocPadre(rs.getString("claseDocPadre"));
                registro.setNumDocPadre(rs.getString("numDocPadre"));
                registro.setPrimerApellidoPadre(rs.getString("primerApellidoPadre"));
                registro.setSegundoApellidoPadre(rs.getString("segundoApellidoPadre"));
                registro.setPrimerNombrePadre(rs.getString("primerNombrePadre"));
                registro.setSegundoNombrePadre(rs.getString("segundoNombrePadre"));
                registro.setPrimeraNacionalidadPadre(rs.getString("primeraNacionalidadPadre"));
                registro.setSegundaNacionalidadPadre(rs.getString("segundaNacionalidadPadre"));
                registro.setClaseDocDeclarante(rs.getString("claseDocDeclarante"));
                registro.setTipoDeclarante(rs.getString("tipoDeclarante"));
                registro.setTipoDeclaranteJuridico(rs.getString("tipoDeclaranteJuridico"));
                registro.setNumDocDeclarante(rs.getString("numDocDeclarante"));
                registro.setPrimerApellidoDeclarante(rs.getString("primerApellidoDeclarante"));
                registro.setSegundoApellidoDeclarante(rs.getString("segundoApellidoDeclarante"));
                registro.setPrimerNombreDeclarante(rs.getString("primerNombreDeclarante"));
                registro.setSegundoNombreDeclarante(rs.getString("segundoNombreDeclarante"));
                registro.setClaseDocTestigo1(rs.getString("claseDocTestigo1"));
                registro.setNumDocTestigo1(rs.getString("numDocTestigo1"));
                registro.setPrimerApellidoTestigo1(rs.getString("primerApellidoTestigo1"));
                registro.setSegundoApellidoTestigo1(rs.getString("segundoApellidoTestigo1"));
                registro.setPrimerNombreTestigo1(rs.getString("primerNombreTestigo1"));
                registro.setSegundoNombreTestigo1(rs.getString("segundoNombreTestigo1"));
                registro.setClaseDocTestigo2(rs.getString("claseDocTestigo2"));
                registro.setNumDocTestigo2(rs.getString("numDocTestigo2"));
                registro.setPrimerApellidoTestigo2(rs.getString("primerApellidoTestigo2"));
                registro.setSegundoApellidoTestigo2(rs.getString("segundoApellidoTestigo2"));
                registro.setPrimerNombreTestigo2(rs.getString("primerNombreTestigo2"));
                registro.setSegundoNombreTestigo2(rs.getString("segundoNombreTestigo2"));
                registro.setNombreFuncionarioAutoriza(rs.getString("nombreFuncionarioAutoriza"));
                registro.setNotas(rs.getString("notas"));
                registro.setNumDoc(rs.getString("numDoc"));
                registro.setNip(rs.getString("nip"));
                respuesta.getRegistroVNIPRCN().add(registro);
            }
        } finally {
            if (ps != null) {
                ps.close();
            }
            if (rs != null) {
                rs.close();
            }
            if (con != null) {
                con.close();
            }
        }
        ws.consultas.vniprcn.CodigoRespuesta error = new ws.consultas.vniprcn.CodigoRespuesta();
        if(respuesta.getRegistroVNIPRCN().isEmpty()){
            error.setCodigoError(ws.consultas.vniprcn.CodigoError.DB_DATOS_NO_ENCONTRADOS);
            error.setError("No se encontraron datos");
            error.setEstado(ws.consultas.vniprcn.Ok.KO);
        }else{
            error.setCodigoError(null);
            error.setError(null);
            error.setEstado(ws.consultas.vniprcn.Ok.OK);
        }
        respuesta.setCodigoRespuesta(error);
        respuesta.setNUT(45454l);

        return respuesta;

    }

    /**
     * Realiza consultas a la vista VTI basadas en el request recibido.
     *
     * @param request
     * @return un objeto ConsultaVTIResponse que contiene la respuesta a la
     * consulta
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    public static ConsultaVTIResponse consultarVTI(ConsultaVTIRequest request) throws SQLException, ClassNotFoundException {

        StringBuilder sql = new StringBuilder();
        ArrayList<String> parametros = new ArrayList();
        sql.append("SELECT * FROM VTI v WHERE 1=1");
        if (request.getCaso1() != null) {
            sql.append(" AND v.numDocIdentidad = ?");
            parametros.add(request.getCaso1().getNumDocIdentidad());
        } else {
            if (request.getCaso2() != null) {
                sql.append(" AND v.apellido1 = ?");
                parametros.add(request.getCaso2().getNAF().getApellidos().getApellido1());
                if (request.getCaso2().getNAF().getApellidos().getApellido2() != null
                        && !request.getCaso2().getNAF().getApellidos().getApellido2().isEmpty()) {
                    sql.append(" AND v.apellido2 = ?");
                    parametros.add(request.getCaso2().getNAF().getApellidos().getApellido2());
                }
                sql.append(" AND v.nombre1 = ?");
                parametros.add(request.getCaso2().getNAF().getNombres().getNombre1());
                if (request.getCaso2().getNAF().getNombres().getNombre2() != null
                        && !request.getCaso2().getNAF().getNombres().getNombre2().isEmpty()) {
                    sql.append(" AND v.nombre2 = ?");
                    parametros.add(request.getCaso2().getNAF().getNombres().getNombre2());
                }
                sql.append(" AND v.fechaNacimiento = ?");
                parametros.add(xmlGregorianCalendarAString((XMLGregorianCalendar)request.getCaso2().getNAF().getFecha()));
                if (request.getCaso2().getGenero() != null) {
                    sql.append(" AND v.sexo = ?");
                    parametros.add(request.getCaso2().getGenero());
                }
            }
        }

        PreparedStatement ps = null;
        ResultSet rs = null;
        Connection con = null;

        ConsultaVTIResponse respuesta = new ConsultaVTIResponse();
        RegistroVTI registro;

        try {
            con = conect();
            ps = con.prepareStatement(sql.toString());
            int i = 1;
            for(String param: parametros){
                ps.setString(i++, param);
            }
            LOG.log(Level.INFO, "Consulta generada {0}", ps);
            rs = ps.executeQuery();
            while (rs.next()) {
                LOG.log(Level.INFO, "Registro encontrado en VTI");
                registro = new RegistroVTI();
                registro.setNumDocIdentidad(rs.getString("numDocIdentidad"));
                registro.setNombre1(rs.getString("nombre1"));
                registro.setNombre2(rs.getString("nombre2"));
                registro.setApellido1(rs.getString("apellido1"));
                registro.setApellido2(rs.getString("apellido2"));
                registro.setSexo(rs.getString("sexo"));
                registro.setFechaNacimiento(rs.getString("fechaNacimiento"));
                registro.setPaisNacimiento(rs.getString("paisNacimiento"));
                registro.setDeptoNacimiento("deptoNacimiento");
                registro.setMpioNacimiento(rs.getString("mpioNacimiento"));
                registro.setCorregNacimiento(rs.getString("corregNacimiento"));
                registro.setCodGrupoSang(rs.getString("codGrupoSang"));
                respuesta.getRegistroVTI().add(registro);
            }
        } finally {
            if (ps != null) {
                ps.close();
            }
            if (rs != null) {
                rs.close();
            }
            if (con != null) {
                con.close();
            }
        }
        ws.consultas.vti.CodigoRespuesta error = new ws.consultas.vti.CodigoRespuesta();
        if(respuesta.getRegistroVTI().isEmpty()){
            error.setCodigoError(ws.consultas.vti.CodigoError.DB_DATOS_NO_ENCONTRADOS);
            error.setError("No se encontraron datos");
            error.setEstado(ws.consultas.vti.Ok.KO);
        }else{
            error.setCodigoError(null);
            error.setError(null);
            error.setEstado(ws.consultas.vti.Ok.OK);
        }
        respuesta.setCodigoRespuesta(error);
        respuesta.setNUT(45454l);
        return respuesta;

    }

    private static String xmlGregorianCalendarAString(XMLGregorianCalendar fecha) {
        Calendar calendar = fecha.toGregorianCalendar();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy/MM/dd");
        formatter.setTimeZone(calendar.getTimeZone());
        String dateString = formatter.format(calendar.getTime());
        return dateString;
    }

}
