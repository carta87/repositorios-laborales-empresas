package co.gov.rnec.srcw.clientesrcw;

import co.gov.rnec.srcw.business.dto.AnomaliasSircDTO;
import co.gov.rnec.srcw.business.dto.EstadoProcesoSircVCCDTO;
import co.gov.rnec.srcw.business.dto.vinculacion.ANIRCNVinculacionDTO;
import static co.gov.rnec.srcw.config.PropertyGetter.getConfigProperty;
import static co.gov.rnec.srcw.config.PropertyGetter.getClienteWSproperty;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import ws.consultas.vrcm.RegistroVRCM;
import ws.consultas.vrcd.RegistroVRCD;
import ws.consultas.vrcn.RegistroVRCN;
import ws.consultas.vniprcn.RegistroVNIPRCN;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircTI;
import ws.consultas.vti.RegistroVTI;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.modelos.WSAnomalia;
import co.gov.rnec.srcw.modelos.WSResultadoConsultaEstadoProceso;
import co.gov.rnec.srcw.modelos.WSResultadoConsultaVinculacion;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.stringToDate;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.stringToHour;
import co.gov.rnec.srcw.utilities.DateOperations;

/**
 * Clase encargada de transformar los objetos recibidos desde el web service a
 * los objetos usados por la aplicación.
 *
 * @author José Polo
 */
public class Adaptador {

    private static final String SIRC_ESTADO_VALIDO_SRCW = getConfigProperty("SIRC_ESTADO_VALIDO");
    private static final String SIRC_ESTADO_ANOMALO_VALIDO_SRCW = getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO");
    private static final String SIRC_ESTADO_REEMPLAZADO_VALIDO_SRCW = getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");
    private static final String SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO_SRCW = getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO");
    private static final String SIRC_ESTADO_ANOMALO_INVALIDO_SRCW = getConfigProperty("SIRC_ESTADO_ANOMALO_INVALIDO");
    private static final String SIRC_ESTADO_ANOMALO_REEMPLAZO_INVALIDO_SRCW = getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZO_INVALIDO");
    private static final String SIRC_ESTADO_INVALIDO_SRCW = getConfigProperty("SIRC_ESTADO_INVALIDO");
    private static final String SIRC_ESTADO_INVALIDO_TILDE_SRCW = getConfigProperty("SIRC_ESTADO_INVALIDO_TILDE");

    private static final String SIRC_ESTADO_VALIDO_WS = getClienteWSproperty("SIRC_ESTADO_VALIDO");
    private static final String SIRC_ESTADO_ANOMALO_VALIDO_WS = getClienteWSproperty("SIRC_ESTADO_ANOMALO_VALIDO");
    private static final String SIRC_ESTADO_REEMPLAZADO_VALIDO_WS = getClienteWSproperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");
    private static final String SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO_WS = getClienteWSproperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO");
    public static final String  SIRC_ESTADO_ANOMALO_INVALIDO_WS = getClienteWSproperty("SIRC_ESTADO_ANOMALO_INVALIDO");
    private static final String SIRC_ESTADO_ANOMALO_REEMPLAZO_INVALIDO_WS = getClienteWSproperty("SIRC_ESTADO_ANOMALO_REEMPLAZO_INVALIDO");
    private static final String SIRC_ESTADO_INVALIDO_WS = getClienteWSproperty("SIRC_ESTADO_INVALIDO");
    private static final String SIRC_ESTADO_INVALIDO_TILDE_WS = getClienteWSproperty("SIRC_ESTADO_INVALIDO_TILDE");

    private static final String SEXO_VACIO = getConfigProperty("SEXO_VACIO");
    private static final String SEXO_VACIO_WS = getClienteWSproperty("SEXO_VACIO_WS");

    /**
     * Metodo para convertir los estados del formato usado por el sistema srcw
     * al formato usado por el webservice
     *
     * @param estadosSrcw lista de estados en el formato usado por srcw
     * @return lista de estados en el formato usado por el web service
     * @author José Polo
     */
    public static List<String> adaptaListaEstadosSrcw(List<String> estadosSrcw) {

        List<String> estadosWS = new ArrayList<>();
        for (String estadoSrcw : estadosSrcw) {
            estadosWS.add(adaptaEstadoSrcw(estadoSrcw));
        }
        return estadosWS;
    }

    /**
     * Metodo para convertir un estado del sistema srcw al formato usado por el
     * webservice
     *
     * @param estadoSrcw estado en el formato usado por srcw
     * @return estado en el formato usado por el web service
     * @author José Polo
     */
    public static String adaptaEstadoSrcw(String estadoSrcw) {

        if (estadoSrcw.equals(SIRC_ESTADO_VALIDO_SRCW)) {
            return SIRC_ESTADO_VALIDO_WS;
        }
        if (estadoSrcw.equals(SIRC_ESTADO_ANOMALO_VALIDO_SRCW)) {
            return SIRC_ESTADO_ANOMALO_VALIDO_WS;
        }
        if (estadoSrcw.equals(SIRC_ESTADO_REEMPLAZADO_VALIDO_SRCW)) {
            return SIRC_ESTADO_REEMPLAZADO_VALIDO_WS;
        }
        if (estadoSrcw.equals(SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO_SRCW)) {
            return SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO_WS;
        }
        if (estadoSrcw.equals(SIRC_ESTADO_ANOMALO_REEMPLAZO_INVALIDO_SRCW)) {
            return SIRC_ESTADO_ANOMALO_REEMPLAZO_INVALIDO_WS;
        }
        if (estadoSrcw.equals(SIRC_ESTADO_INVALIDO_SRCW)) {
            return SIRC_ESTADO_INVALIDO_WS;
        }
        if (estadoSrcw.equals(SIRC_ESTADO_INVALIDO_TILDE_SRCW)) {
            return SIRC_ESTADO_INVALIDO_TILDE_WS;
        }
        return null;
    }

    /**
     * Metodo para convertir los estados del formato usado por el web service al
     * formato usado por el el sistema srcw
     *
     * @param estadosWS lista de estados en el formato usado por el web service
     * @return lista de estados en el formato usado por srcw
     * @author José Polo
     */
    public static List<String> adaptaListaEstadosWS(List<String> estadosWS) {

        List<String> estadosSrcw = new ArrayList<>();
        for (String estadoSW : estadosWS) {
            estadosSrcw.add(adaptaEstadoSW(estadoSW));
        }
        return estadosSrcw;
    }

    /**
     * Metodo para convertir un estado del formato usado por el web service al
     * formato usado por el sistema srcw
     *
     * @param estadoSW estado en el formato usado por el web service
     * @return el estado en el formato usado por srcw+
     * @author José Polo
     */
    public static String adaptaEstadoSW(String estadoSW) {

        if (estadoSW.equals(SIRC_ESTADO_VALIDO_WS)) {
            return SIRC_ESTADO_VALIDO_SRCW;
        }
        if (estadoSW.equals(SIRC_ESTADO_ANOMALO_VALIDO_WS)) {
            return SIRC_ESTADO_ANOMALO_VALIDO_SRCW;
        }
        if (estadoSW.equals(SIRC_ESTADO_REEMPLAZADO_VALIDO_WS)) {
            return SIRC_ESTADO_REEMPLAZADO_VALIDO_SRCW;
        }
        if (estadoSW.equals(SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO_WS)) {
            return SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO_SRCW;
        }
        if (estadoSW.equals(SIRC_ESTADO_ANOMALO_INVALIDO_WS)) {
            return SIRC_ESTADO_ANOMALO_INVALIDO_SRCW;
        }
        if (estadoSW.equals(SIRC_ESTADO_ANOMALO_REEMPLAZO_INVALIDO_WS)) {
            return SIRC_ESTADO_ANOMALO_REEMPLAZO_INVALIDO_SRCW;
        }
        if (estadoSW.equals(SIRC_ESTADO_INVALIDO_WS)) {
            return SIRC_ESTADO_INVALIDO_SRCW;
        }
        if (estadoSW.equals(SIRC_ESTADO_INVALIDO_TILDE_WS)) {
            return SIRC_ESTADO_INVALIDO_TILDE_SRCW;
        }
        return null;
    }

    /**
     * Metodo que convierte una lista de objetos RegistroVRCD devuelta por el
     * web service a una lista de objetos SircRCD usada por la aplicación SIRCW
     *
     * @param listaVRCD
     * @return
     * @throws java.text.ParseException
     * @author José Polo
     */
    public static List<SircRCD> adaptaListSircRCD(List<RegistroVRCD> listaVRCD) throws ParseException, NumberFormatException {
        if (listaVRCD == null || listaVRCD.isEmpty()) {
            return new ArrayList<SircRCD>();
        }

        ArrayList<SircRCD> listaSircRCD = new ArrayList<>();
        for (RegistroVRCD vrcd : listaVRCD) {
            listaSircRCD.add(adaptaSircRCD(vrcd));
        }
        return listaSircRCD;
    }

    /**
     * Metodo que convierte un objeto RegistroVRCD devuelto por el web service a
     * un objeto SircRCD usado por la aplicación SIRCW
     *
     * @param vrcd
     * @return
     * @author José Polo
     * @throws java.text.ParseException
     */
    public static SircRCD adaptaSircRCD(RegistroVRCD vrcd) throws ParseException, NumberFormatException {
        if (vrcd == null) {
            return null;
        }
        SircRCD sircRcd = new SircRCD();

        sircRcd.setSerial(vrcd.getSerial());

        if (vrcd.getFechaInscripcion() != null && !vrcd.getFechaInscripcion().isEmpty()) {
            sircRcd.setFechaInscripcion(stringToDate(vrcd.getFechaInscripcion()));
        }
        sircRcd.setEstado(adaptaEstadoSW(vrcd.getEstado().isEmpty() ? null : vrcd.getEstado()));
        sircRcd.setCodOficina(vrcd.getCodOficina());
        sircRcd.setClaseDocIdentidadFallecido(vrcd.getClaseDocIdentidadFallecido());
        sircRcd.setNumDocIdentidadFallecido(vrcd.getNumDocIdentidadFallecido());
        sircRcd.setApellido1Fallecido(vrcd.getApellido1Fallecido());
        sircRcd.setApellido2Fallecido(vrcd.getApellido2Fallecido());
        sircRcd.setNombre1Fallecido(vrcd.getNombre1Fallecido());
        sircRcd.setNombre2Fallecido(vrcd.getNombre2Fallecido());

        if (vrcd.getSexo() != null && !vrcd.getSexo().isEmpty()) {
            if (vrcd.getSexo().equals(SEXO_VACIO_WS)) {
                sircRcd.setSexo(SEXO_VACIO);
            } else {
                sircRcd.setSexo(vrcd.getSexo());
            }
        }

        if (vrcd.getPaisDefuncion() != null && !vrcd.getPaisDefuncion().isEmpty()) {
            sircRcd.setPaisDefuncion(Integer.parseInt(vrcd.getPaisDefuncion()));
        }
        if (vrcd.getDeptoDefuncion() != null && !vrcd.getDeptoDefuncion().isEmpty()) {
            sircRcd.setDeptoDefuncion(Short.parseShort(vrcd.getDeptoDefuncion()));
        }
        if (vrcd.getMpioDefuncion() != null && !vrcd.getMpioDefuncion().isEmpty()) {
            sircRcd.setMpioDefuncion(Integer.parseInt(vrcd.getMpioDefuncion()));
        }
        if (vrcd.getPaisDefuncion() != null && !vrcd.getPaisDefuncion().isEmpty()) {
            sircRcd.setPaisDefuncion(Integer.parseInt(vrcd.getPaisDefuncion()));
        }
        if (vrcd.getCorregDefuncion() != null && !vrcd.getCorregDefuncion().isEmpty()) {
            sircRcd.setCorregDefuncion(Integer.parseInt(vrcd.getCorregDefuncion()));
        }
        if (vrcd.getFechaInscripcion() != null && !vrcd.getFechaInscripcion().isEmpty()) {
            sircRcd.setFechaInscripcion(stringToDate(vrcd.getFechaInscripcion()));
        }
        if (vrcd.getFechaDefuncion() != null && !vrcd.getFechaDefuncion().isEmpty()) {
            sircRcd.setFechaDefuncion(stringToDate(vrcd.getFechaDefuncion()));
        }

        sircRcd.setHoraDefuncion(vrcd.getHoraDefuncion());

        if (vrcd.getFechaSentencia() != null && !vrcd.getFechaSentencia().isEmpty()) {
            sircRcd.setFechaSentencia(stringToDate(vrcd.getFechaSentencia()));
        }
        sircRcd.setCargoFuncionario(vrcd.getCargoFuncionario());
        sircRcd.setNombresFuncionario(vrcd.getNombresFuncionario());
        sircRcd.setTipoDeclarante(vrcd.getTipoDeclarante());
        sircRcd.setTipoDeclaranteJuridico(vrcd.getTipoDeclaranteJuridico());
        sircRcd.setClaseDocIdentidadDenunciante(vrcd.getClaseDocIdentidadDenunciante());
        sircRcd.setNumDocIdentidadDenunciante(vrcd.getNumDocIdentidadDenunciante());
        sircRcd.setApellido1Denunciante(vrcd.getApellido1Denunciante());
        sircRcd.setApellido2Denunciante(vrcd.getApellido2Denunciante());
        sircRcd.setNombre1Denunciante(vrcd.getNombre1Denunciante());
        sircRcd.setNombre2Denunciante(vrcd.getNombre2Denunciante());
        sircRcd.setNumDocIdentidadTestigo1(vrcd.getNumDocIdentidadTestigo1());
        sircRcd.setClaseDocIdentidadTestigo1(vrcd.getNumDocIdentidadTestigo1());
        sircRcd.setApellido1Testigo1(vrcd.getApellido1Testigo1());
        sircRcd.setApellido2Testigo1(vrcd.getApellido2Testigo1());
        sircRcd.setNombre1Testigo1(vrcd.getNombre1Testigo1());
        sircRcd.setNombre2Testigo1(vrcd.getNombre2Testigo1());
        sircRcd.setNumDocIdentidadTestigo2(vrcd.getNumDocIdentidadTestigo2());
        sircRcd.setClaseDocIdentidadTestigo2(vrcd.getNumDocIdentidadTestigo2());
        sircRcd.setApellido1Testigo2(vrcd.getApellido1Testigo2());
        sircRcd.setApellido2Testigo2(vrcd.getApellido2Testigo2());
        sircRcd.setNombre1Testigo2(vrcd.getNombre1Testigo2());
        sircRcd.setNombre2Testigo2(vrcd.getNombre2Testigo2());
        sircRcd.setNombresFuncionarioAutoriza(vrcd.getNombresFuncionarioAutoriza());
        sircRcd.setDocAntecedente(vrcd.getDocAntecedente());
        sircRcd.setNumCertificadoDefuncion(vrcd.getNumCertificadoDefuncion());
        sircRcd.setNotas(vrcd.getNotas());

        if (vrcd.getDefextmpiocod() != null && !vrcd.getDefextmpiocod().isEmpty()) {
            sircRcd.setMpioDefuncion(Integer.parseInt(vrcd.getDefextmpiocod()));
        }
        return sircRcd;
    }

    /**
     * Metodo que convierte una lista de objetos RegistroVRCM devuelta por el
     * web service a una lista de objetos SircRCM usada por la aplicación SIRCW
     *
     * @param listaVRCM lista de tipo RegistroVRCM
     * @return Lista de objetos SircRCM
     * @throws ParseException
     * @throws NumberFormatException
     * @author Jose Polo
     */
    public static List<SircRCM> adaptaListSircRCM(List<RegistroVRCM> listaVRCM) throws ParseException, NumberFormatException {
        if (listaVRCM == null || listaVRCM.isEmpty()) {
            return new ArrayList<SircRCM>();
        }
        ArrayList<SircRCM> listaSircRCM = new ArrayList<>();
        for (RegistroVRCM vrcm : listaVRCM) {
            listaSircRCM.add(adaptaSircRCM(vrcm));
        }
        return listaSircRCM;
    }

    /**
     * Metodo que convierte un objeto RegistroVRCM devuelto por el web service a
     * un objeto SircRCM usado por la aplicación SIRCW
     *
     * @param vrcm Objeto de tipo RegistroVRCM devuelto por el webservice
     * @return objeto SircRCM con la información del objeto RegistroVRCM recibido
     * @throws ParseException
     * @throws NumberFormatException
     * @author Jose Polo
     */
    public static SircRCM adaptaSircRCM(RegistroVRCM vrcm) throws ParseException, NumberFormatException {
        if (vrcm == null) {
            return null;
        }
        SircRCM sircRCM = new SircRCM();

        sircRCM.setSerial(vrcm.getSerial());

        if (vrcm.getFechaInscripcion() != null && !vrcm.getFechaInscripcion().isEmpty()) {
            sircRCM.setFechaInscripcion(stringToDate(vrcm.getFechaInscripcion()));
        }

        sircRCM.setEstado(adaptaEstadoSW(vrcm.getEstado().isEmpty() ? null : vrcm.getEstado()));
        sircRCM.setCodOficina(vrcm.getCodOficina());

        if (vrcm.getPaisCelebracion() != null && !vrcm.getPaisCelebracion().isEmpty()) {
            sircRCM.setPaisCelebracion(Integer.parseInt(vrcm.getPaisCelebracion()));
        }

        if (vrcm.getDeptoCelebracion() != null && !vrcm.getDeptoCelebracion().isEmpty()) {
            sircRCM.setDepartamentoCelebracion(Short.parseShort(vrcm.getDeptoCelebracion()));
        }

        if (vrcm.getMpioCelebracion() != null && !vrcm.getMpioCelebracion().isEmpty()) {
            sircRCM.setMpioCelebracion(Integer.parseInt(vrcm.getMpioCelebracion()));
        }

        if (vrcm.getCelextmpiocod() != null && !vrcm.getCelextmpiocod().isEmpty()) {
            sircRCM.setMpioCelebracion(Integer.parseInt(vrcm.getCelextmpiocod()));
        }

        if (vrcm.getFechaCelebracionMatrimonio() != null && !vrcm.getFechaCelebracionMatrimonio().isEmpty()) {
            sircRCM.setFechaCelebracionMatrimonio(stringToDate(vrcm.getFechaCelebracionMatrimonio()));
        }

        sircRCM.setPrimerApellidoContrayente(vrcm.getPrimerApellidoContrayente());
        sircRCM.setSegundoApellidoContrayente(vrcm.getSegundoApellidoContrayente());
        sircRCM.setPrimerNombreContrayente(vrcm.getPrimerNombreContrayente());
        sircRCM.setSegundoNombreContrayente(vrcm.getSegundoNombreContrayente());
        sircRCM.setClaseDocContrayente(vrcm.getClaseDocContrayente());
        sircRCM.setNumDocContrayente(vrcm.getNumDocContrayente());
        sircRCM.setPrimerApellidoDeLaContrayente(vrcm.getPrimerApellidoDeLaContrayente());
        sircRCM.setSegundoApellidoDeLaContrayente(vrcm.getSegundoApellidoDeLaContrayente());
        sircRCM.setPrimerNombreDeLaContrayente(vrcm.getPrimerNombreDeLaContrayente());
        sircRCM.setSegundoNombreDeLaContrayente(vrcm.getSegundoNombreDeLaContrayente());
        sircRCM.setClaseDocDeLaContrayente(vrcm.getClaseDocDeLaContrayente());
        sircRCM.setNumDocDeLaContrayente(vrcm.getNumDocDeLaContrayente());
        sircRCM.setTipoDeclarante(vrcm.getTipoDeclarante());
        sircRCM.setTipoDeclaranteJuridico(vrcm.getTipoDeclaranteJuridico());
        sircRCM.setClaseDocDenunciante(vrcm.getClaseDocDenunciante());
        sircRCM.setNumDocDenunciante(vrcm.getNumDocDenunciante());
        sircRCM.setPrimerApellidoDenunciante(vrcm.getPrimerApellidoDenunciante());
        sircRCM.setSegundoApellidoDenunciante(vrcm.getSegundoApellidoDenunciante());
        sircRCM.setPrimerNombreDenunciante(vrcm.getPrimerNombreDenunciante());
        sircRCM.setSegundoNombreDenunciante(vrcm.getSegundoNombreDenunciante());
        sircRCM.setClaseMatrimonio(vrcm.getClaseMatrimonio());
        sircRCM.setTipoDocAntecedente(vrcm.getTipoDocAntecedente());
        sircRCM.setNumDocAntecedente(vrcm.getNumDocAntecedente());
        sircRCM.setEntidadCapitulaciones(vrcm.getEntidadCapitulaciones());
        sircRCM.setEntidadCapitulacionesDescripcion(vrcm.getDescrentidadCapitulaciones());
        sircRCM.setNumNotaria(vrcm.getNumNotaria());
        sircRCM.setNumEscritura(vrcm.getNumEscritura());

        if (vrcm.getFechaOtorgamientoEscritura() != null && !vrcm.getFechaOtorgamientoEscritura().isEmpty()) {
            sircRCM.setFechaOtorgamientoEscritura(stringToDate(vrcm.getFechaOtorgamientoEscritura()));
        }

        if (vrcm.getFechaNacimientoElContrayente() != null && !vrcm.getFechaNacimientoElContrayente().isEmpty()) {
            sircRCM.setFechaNacimientoElContrayente(stringToDate(vrcm.getFechaNacimientoElContrayente()));
        }

        if (vrcm.getFechaNacimientoLaContrayente() != null && !vrcm.getFechaNacimientoLaContrayente().isEmpty()) {
            sircRCM.setFechaNacimientoLaContrayente(stringToDate(vrcm.getFechaNacimientoLaContrayente()));
        }

        sircRCM.setDatosHijosLegitimados1(vrcm.getDatosHijosLegitimados1());
        sircRCM.setDatosHijosLegitimados2(vrcm.getDatosHijosLegitimados2());
        sircRCM.setDatosHijosLegitimados3(vrcm.getDatosHijosLegitimados3());
        sircRCM.setDatosHijosLegitimados4(vrcm.getDatosHijosLegitimados4());
        sircRCM.setDatosHijosLegitimados5(vrcm.getDatosHijosLegitimados5());
        sircRCM.setDatosHijosLegitimados6(vrcm.getDatosHijosLegitimados6());
        sircRCM.setDatosHijosLegitimados7(vrcm.getDatosHijosLegitimados7());
        sircRCM.setDatosHijosLegitimados8(vrcm.getDatosHijosLegitimados8());
        sircRCM.setDatosHijosAdicionales(vrcm.getDatosHijosAdicionales());
        sircRCM.setFuncionarioQueAutoriza(vrcm.getFuncionarioQueAutoriza());
        sircRCM.setNotas(vrcm.getNotas());

        return sircRCM;
    }

    /**
     *
     * @param listaVRCN
     * @return
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCNNuip> adaptaListSircRCNNuip(List<RegistroVRCN> listaVRCN) throws ParseException, NumberFormatException {
        if (listaVRCN == null || listaVRCN.isEmpty()) {
            return new ArrayList<SircRCNNuip>();
        }
        ArrayList<SircRCNNuip> listaSircRCNNuip = new ArrayList<>();

        for (RegistroVRCN vrcn : listaVRCN) {
            listaSircRCNNuip.add(adaptaSircRCNNuip(vrcn));
        }
        return listaSircRCNNuip;
    }

    /**
     *
     * @param vrcn
     * @return
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static SircRCNNuip adaptaSircRCNNuip(RegistroVRCN vrcn) throws ParseException, NumberFormatException {
        if (vrcn == null) {
            return null;
        }
        SircRCNNuip sircRCNNuip = new SircRCNNuip();

        sircRCNNuip.setSerial(vrcn.getSerial());

        if (vrcn.getFechaInscripcion() != null && !vrcn.getFechaInscripcion().isEmpty()) {
            sircRCNNuip.setFechaInscripcion(stringToDate(vrcn.getFechaInscripcion()));
        }

        sircRCNNuip.setEstado(adaptaEstadoSW(vrcn.getEstado().isEmpty() ? null : vrcn.getEstado()));
        sircRCNNuip.setCodOficina(vrcn.getCodOficina());
        sircRCNNuip.setClaseDoc(vrcn.getClaseDoc());

        if (vrcn.getNUIP() != null && !vrcn.getNUIP().isEmpty()) {
            if (vrcn.getNUIP().matches("\\d+")) {
                sircRCNNuip.setNUIPNumerico(vrcn.getNUIP());
            } else {
                sircRCNNuip.setNUIPAlfanumerico(vrcn.getNUIP());
            }
        }

        if (vrcn.getNUIPConversion() != null && !vrcn.getNUIPConversion().isEmpty()) {
            if (vrcn.getNUIPConversion().matches("\\d+")) {
                sircRCNNuip.setNUIPNumerico(vrcn.getNUIPConversion());
            } else {
                sircRCNNuip.setNUIPAlfanumerico(vrcn.getNUIPConversion());
            }
        }

        if ((sircRCNNuip.getNUIPAlfanumerico() == null || sircRCNNuip.getNUIPAlfanumerico().isEmpty())
                && (sircRCNNuip.getNUIPNumerico() != null && !sircRCNNuip.getNUIPNumerico().isEmpty())) {
            sircRCNNuip.setNUIPAlfanumerico(sircRCNNuip.getNUIPNumerico());
        }

        sircRCNNuip.setNombre1(vrcn.getNombre1());
        sircRCNNuip.setNombre2(vrcn.getNombre2());
        sircRCNNuip.setApellido1(vrcn.getApellido1());
        sircRCNNuip.setApellido2(vrcn.getApellido2());

        if (vrcn.getSexo() != null && !vrcn.getSexo().isEmpty()) {
            if (vrcn.getSexo().equals(SEXO_VACIO_WS)) {
                sircRCNNuip.setSexo(SEXO_VACIO);
            } else {
                sircRCNNuip.setSexo(vrcn.getSexo());
            }
        }
        if (vrcn.getFechaNacimiento() != null && !vrcn.getFechaNacimiento().isEmpty()) {
            sircRCNNuip.setFechaNacimiento(stringToDate(vrcn.getFechaNacimiento()));
        }

        if (vrcn.getPaisNacimiento() != null && !vrcn.getPaisNacimiento().isEmpty()) {
            sircRCNNuip.setPaisNacimiento(Integer.parseInt(vrcn.getPaisNacimiento()));
        }

        if (vrcn.getDeptoNacimiento() != null && !vrcn.getDeptoNacimiento().isEmpty()) {
            sircRCNNuip.setDeptoNacimiento(Short.parseShort(vrcn.getDeptoNacimiento()));
        }

        if (vrcn.getMpioNacimiento() != null && !vrcn.getMpioNacimiento().isEmpty()) {
            sircRCNNuip.setMpioNacimiento(Integer.parseInt(vrcn.getMpioNacimiento()));
        }

        if (vrcn.getCorregNacimiento() != null && !vrcn.getCorregNacimiento().isEmpty()) {
            sircRCNNuip.setCorregNacimiento(Integer.parseInt(vrcn.getCorregNacimiento()));
        }

        if (vrcn.getNacextmpiocod() != null && !vrcn.getNacextmpiocod().isEmpty()) {
            sircRCNNuip.setMpioNacimiento(Integer.parseInt(vrcn.getNacextmpiocod()));
        }

        if (vrcn.getPrimeraNacionalidadInscrito() != null && !vrcn.getPrimeraNacionalidadInscrito().isEmpty()) {
            sircRCNNuip.setPrimeraNacionalidadInscrito(Integer.parseInt(vrcn.getPrimeraNacionalidadInscrito()));
        }

        if (vrcn.getSegundaNacionalidadInscrito() != null && !vrcn.getSegundaNacionalidadInscrito().isEmpty()) {
            sircRCNNuip.setSegundaNacionalidadInscrito(Integer.parseInt(vrcn.getSegundaNacionalidadInscrito()));
        }

        if (vrcn.getHoraNacimientoInscrito() != null && !vrcn.getHoraNacimientoInscrito().isEmpty()) {
            sircRCNNuip.setHoraNacimientoInscrito(stringToHour(vrcn.getHoraNacimientoInscrito()));
        }

        sircRCNNuip.setGrupoSang(vrcn.getGrupoSang());
        sircRCNNuip.setTipoFiliacion(vrcn.getTipoFiliacion());
        sircRCNNuip.setTipoDocAntecedente(vrcn.getTipoDocAntecedente());
        sircRCNNuip.setNumCertificadoNacidoVivo(vrcn.getNumCertificadoNacidoVivo());
        sircRCNNuip.setClaseDocMadre(vrcn.getClaseDocMadre());
        sircRCNNuip.setNumDocMadre(vrcn.getNumDocMadre());
        sircRCNNuip.setPrimerApellidoMadre(vrcn.getPrimerApellidoMadre());
        sircRCNNuip.setSegundoApellidoMadre(vrcn.getSegundoApellidoMadre());
        sircRCNNuip.setPrimerNombreMadre(vrcn.getPrimerNombreMadre());
        sircRCNNuip.setSegundoNombreMadre(vrcn.getSegundoNombreMadre());

        if (vrcn.getPrimeraNacionalidadMadre() != null && !vrcn.getPrimeraNacionalidadMadre().isEmpty()) {
            sircRCNNuip.setPrimeraNacionalidadMadre(Integer.parseInt(vrcn.getPrimeraNacionalidadMadre()));
        }

        if (vrcn.getSegundaNacionalidadMadre() != null && !vrcn.getSegundaNacionalidadMadre().isEmpty()) {
            sircRCNNuip.setSegundaNacionalidadMadre(Integer.parseInt(vrcn.getSegundaNacionalidadMadre()));
        }

        sircRCNNuip.setClaseDocPadre(vrcn.getClaseDocPadre());
        sircRCNNuip.setNumDocPadre(vrcn.getNumDocPadre());
        sircRCNNuip.setPrimerApellidoPadre(vrcn.getPrimerApellidoPadre());
        sircRCNNuip.setSegundoApellidoPadre(vrcn.getSegundoApellidoPadre());
        sircRCNNuip.setPrimerNombrePadre(vrcn.getPrimerNombrePadre());
        sircRCNNuip.setSegundoNombrePadre(vrcn.getSegundoNombrePadre());

        if (vrcn.getPrimeraNacionalidadPadre() != null && !vrcn.getPrimeraNacionalidadPadre().isEmpty()) {
            sircRCNNuip.setPrimeraNacionalidadPadre(Integer.parseInt(vrcn.getPrimeraNacionalidadPadre()));
        }

        if (vrcn.getSegundaNacionalidadPadre() != null && !vrcn.getSegundaNacionalidadPadre().isEmpty()) {
            sircRCNNuip.setSegundaNacionalidadPadre(Integer.parseInt(vrcn.getSegundaNacionalidadPadre()));
        }

        sircRCNNuip.setTipoDeclarante(vrcn.getTipoDeclarante());
        sircRCNNuip.setTipoDeclaranteJuridico(vrcn.getTipoDeclaranteJuridico());
        sircRCNNuip.setClaseDocDeclarante(vrcn.getClaseDocDeclarante());
        sircRCNNuip.setNumDocDeclarante(vrcn.getNumDocDeclarante());
        sircRCNNuip.setPrimerApellidoDeclarante(vrcn.getPrimerApellidoDeclarante());
        sircRCNNuip.setSegundoApellidoDeclarante(vrcn.getSegundoApellidoDeclarante());
        sircRCNNuip.setPrimerNombreDeclarante(vrcn.getPrimerNombreDeclarante());
        sircRCNNuip.setSegundoNombreDeclarante(vrcn.getSegundoNombreDeclarante());
        sircRCNNuip.setClaseDocTestigo1(vrcn.getClaseDocTestigo1());
        sircRCNNuip.setNumDocTestigo1(vrcn.getNumDocTestigo1());
        sircRCNNuip.setPrimerApellidoTestigo1(vrcn.getPrimerApellidoTestigo1());
        sircRCNNuip.setSegundoApellidoTestigo1(vrcn.getSegundoApellidoTestigo1());
        sircRCNNuip.setPrimerNombreTestigo1(vrcn.getPrimerNombreTestigo1());
        sircRCNNuip.setSegundoNombreTestigo1(vrcn.getSegundoNombreTestigo1());
        sircRCNNuip.setClaseDocTestigo2(vrcn.getClaseDocTestigo2());
        sircRCNNuip.setNumDocTestigo2(vrcn.getNumDocTestigo2());
        sircRCNNuip.setPrimerApellidoTestigo2(vrcn.getPrimerApellidoTestigo2());
        sircRCNNuip.setSegundoApellidoTestigo2(vrcn.getSegundoApellidoTestigo2());
        sircRCNNuip.setPrimerNombreTestigo2(vrcn.getPrimerNombreTestigo2());
        sircRCNNuip.setSegundoNombreTestigo2(vrcn.getSegundoNombreTestigo2());
        sircRCNNuip.setNombreFuncionarioAutoriza(vrcn.getNombreFuncionarioAutoriza());
        sircRCNNuip.setNotas(vrcn.getNotas());
        sircRCNNuip.setNumDoc(vrcn.getNumDoc());

        return sircRCNNuip;
    }

    /**
     *
     * @param listaVNIPRCN lista de tipo RegistroVNIPRCN
     * @return
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCNNip> adaptaListSircRCNNip(List<RegistroVNIPRCN> listaVNIPRCN) throws ParseException, NumberFormatException {
        if (listaVNIPRCN == null || listaVNIPRCN.isEmpty()) {
            return new ArrayList<SircRCNNip>();
        }
        ArrayList<SircRCNNip> listaSircRCNNip = new ArrayList<>();

        for (RegistroVNIPRCN vniprcn : listaVNIPRCN) {
            listaSircRCNNip.add(adaptaSircRCNNip(vniprcn));
        }
        return listaSircRCNNip;
    }

    /**
     *
     * @param vniprcn objeto de tipo RegistroVNIPRCN
     * @return
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static SircRCNNip adaptaSircRCNNip(RegistroVNIPRCN vniprcn) throws ParseException, NumberFormatException {
        if (vniprcn == null) {
            return null;
        }
        SircRCNNip sircRCNNIP = new SircRCNNip();

        sircRCNNIP.setSerial(vniprcn.getSerial());

        if (vniprcn.getFechaInscripcion() != null && !vniprcn.getFechaInscripcion().isEmpty()) {
            sircRCNNIP.setFechaInscripcion(stringToDate(vniprcn.getFechaInscripcion()));
        }
        sircRCNNIP.setEstado(adaptaEstadoSW(vniprcn.getEstado().isEmpty() ? null : vniprcn.getEstado()));
        sircRCNNIP.setCodOficina(vniprcn.getCodOficina());
        sircRCNNIP.setClaseDoc(vniprcn.getClaseDoc());
        sircRCNNIP.setNombre1(vniprcn.getNombre1());
        sircRCNNIP.setNombre2(vniprcn.getNombre2());
        sircRCNNIP.setApellido1(vniprcn.getApellido1());
        sircRCNNIP.setApellido2(vniprcn.getApellido2());

        if (vniprcn.getSexo() != null && !vniprcn.getSexo().isEmpty()) {
            if (vniprcn.getSexo().equals(SEXO_VACIO_WS)) {
                sircRCNNIP.setSexo(SEXO_VACIO);
            } else {
                sircRCNNIP.setSexo(vniprcn.getSexo());
            }
        }
        if (vniprcn.getFechaNacimiento() != null && !vniprcn.getFechaNacimiento().isEmpty()) {
            sircRCNNIP.setFechaNacimiento(stringToDate(vniprcn.getFechaNacimiento()));
        }

        if (vniprcn.getPaisNacimiento() != null && !vniprcn.getPaisNacimiento().isEmpty()) {
            sircRCNNIP.setPaisNacimiento(Integer.parseInt(vniprcn.getPaisNacimiento()));
        }

        if (vniprcn.getDeptoNacimiento() != null && !vniprcn.getDeptoNacimiento().isEmpty()) {
            sircRCNNIP.setDeptoNacimiento(Short.parseShort(vniprcn.getDeptoNacimiento()));
        }

        if (vniprcn.getMpioNacimiento() != null && !vniprcn.getMpioNacimiento().isEmpty()) {
            sircRCNNIP.setMpioNacimiento(Integer.parseInt(vniprcn.getMpioNacimiento()));
        }

        if (vniprcn.getCorregNacimiento() != null && !vniprcn.getCorregNacimiento().isEmpty()) {
            sircRCNNIP.setCorregNacimiento(Integer.parseInt(vniprcn.getCorregNacimiento()));
        }

        if (vniprcn.getNacextmpiocod() != null && !vniprcn.getNacextmpiocod().isEmpty()) {
            sircRCNNIP.setMpioNacimiento(Integer.parseInt(vniprcn.getNacextmpiocod()));
        }

        if (vniprcn.getPrimeraNacionalidadInscrito() != null && !vniprcn.getPrimeraNacionalidadInscrito().isEmpty()) {
            sircRCNNIP.setPrimeraNacionalidadInscrito(Integer.parseInt(vniprcn.getPrimeraNacionalidadInscrito()));
        }

        if (vniprcn.getSegundaNacionalidadInscrito() != null && !vniprcn.getSegundaNacionalidadInscrito().isEmpty()) {
            sircRCNNIP.setSegundaNacionalidadInscrito(Integer.parseInt(vniprcn.getSegundaNacionalidadInscrito()));
        }

        if (vniprcn.getHoraNacimientoInscrito() != null && !vniprcn.getHoraNacimientoInscrito().isEmpty()) {
            sircRCNNIP.setHoraNacimientoInscrito(stringToHour(vniprcn.getHoraNacimientoInscrito()));
        }

        sircRCNNIP.setGrupoSang(vniprcn.getGrupoSang());
        sircRCNNIP.setTipoFiliacion(vniprcn.getTipoFiliacion());
        sircRCNNIP.setTipoDocAntecedente(vniprcn.getTipoDocAntecedente());
        sircRCNNIP.setNumCertificadoNacidoVivo(vniprcn.getNumCertificadoNacidoVivo());
        sircRCNNIP.setClaseDocMadre(vniprcn.getClaseDocMadre());
        sircRCNNIP.setNumDocMadre(vniprcn.getNumDocMadre());
        sircRCNNIP.setPrimerApellidoMadre(vniprcn.getPrimerApellidoMadre());
        sircRCNNIP.setSegundoApellidoMadre(vniprcn.getSegundoApellidoMadre());
        sircRCNNIP.setPrimerNombreMadre(vniprcn.getPrimerNombreMadre());
        sircRCNNIP.setSegundoNombreMadre(vniprcn.getSegundoNombreMadre());

        if (vniprcn.getPrimeraNacionalidadMadre() != null && !vniprcn.getPrimeraNacionalidadMadre().isEmpty()) {
            sircRCNNIP.setPrimeraNacionalidadMadre(Integer.parseInt(vniprcn.getPrimeraNacionalidadMadre()));
        }

        if (vniprcn.getSegundaNacionalidadMadre() != null && !vniprcn.getSegundaNacionalidadMadre().isEmpty()) {
            sircRCNNIP.setSegundaNacionalidadMadre(Integer.parseInt(vniprcn.getSegundaNacionalidadMadre()));
        }

        sircRCNNIP.setClaseDocPadre(vniprcn.getClaseDocPadre());
        sircRCNNIP.setNumDocPadre(vniprcn.getNumDocPadre());
        sircRCNNIP.setPrimerApellidoPadre(vniprcn.getPrimerApellidoPadre());
        sircRCNNIP.setSegundoApellidoPadre(vniprcn.getSegundoApellidoPadre());
        sircRCNNIP.setPrimerNombrePadre(vniprcn.getPrimerNombrePadre());
        sircRCNNIP.setSegundoNombrePadre(vniprcn.getSegundoNombrePadre());

        if (vniprcn.getPrimeraNacionalidadPadre() != null && !vniprcn.getPrimeraNacionalidadPadre().isEmpty()) {
            sircRCNNIP.setPrimeraNacionalidadPadre(Integer.parseInt(vniprcn.getPrimeraNacionalidadPadre()));
        }

        if (vniprcn.getSegundaNacionalidadPadre() != null && !vniprcn.getSegundaNacionalidadPadre().isEmpty()) {
            sircRCNNIP.setSegundaNacionalidadPadre(Integer.parseInt(vniprcn.getSegundaNacionalidadPadre()));
        }

        sircRCNNIP.setTipoDeclarante(vniprcn.getTipoDeclarante());
        sircRCNNIP.setTipoDeclaranteJuridico(vniprcn.getTipoDeclaranteJuridico());
        sircRCNNIP.setClaseDocDeclarante(vniprcn.getClaseDocDeclarante());
        sircRCNNIP.setNumDocDeclarante(vniprcn.getNumDocDeclarante());
        sircRCNNIP.setPrimerApellidoDeclarante(vniprcn.getPrimerApellidoDeclarante());
        sircRCNNIP.setSegundoApellidoDeclarante(vniprcn.getSegundoApellidoDeclarante());
        sircRCNNIP.setPrimerNombreDeclarante(vniprcn.getPrimerNombreDeclarante());
        sircRCNNIP.setSegundoNombreDeclarante(vniprcn.getSegundoNombreDeclarante());
        sircRCNNIP.setClaseDocTestigo1(vniprcn.getClaseDocTestigo1());
        sircRCNNIP.setNumDocTestigo1(vniprcn.getNumDocTestigo1());
        sircRCNNIP.setPrimerApellidoTestigo1(vniprcn.getPrimerApellidoTestigo1());
        sircRCNNIP.setSegundoApellidoTestigo1(vniprcn.getSegundoApellidoTestigo1());
        sircRCNNIP.setPrimerNombreTestigo1(vniprcn.getPrimerNombreTestigo1());
        sircRCNNIP.setSegundoNombreTestigo1(vniprcn.getSegundoNombreTestigo1());
        sircRCNNIP.setClaseDocTestigo2(vniprcn.getClaseDocTestigo2());
        sircRCNNIP.setNumDocTestigo2(vniprcn.getNumDocTestigo2());
        sircRCNNIP.setPrimerApellidoTestigo2(vniprcn.getPrimerApellidoTestigo2());
        sircRCNNIP.setSegundoApellidoTestigo2(vniprcn.getSegundoApellidoTestigo2());
        sircRCNNIP.setPrimerNombreTestigo2(vniprcn.getPrimerNombreTestigo2());
        sircRCNNIP.setSegundoNombreTestigo2(vniprcn.getSegundoNombreTestigo2());
        sircRCNNIP.setNombreFuncionarioAutoriza(vniprcn.getNombreFuncionarioAutoriza());
        sircRCNNIP.setNotas(vniprcn.getNotas());
        sircRCNNIP.setNumDoc(vniprcn.getNumDoc());
        sircRCNNIP.setNip(vniprcn.getNip());

        return sircRCNNIP;
    }

    /**
     *
     * @param listaVTI lista de tipo RegistroVNIPRCN
     * @return
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircTI> adaptaListSircTI(List<RegistroVTI> listaVTI) throws ParseException, NumberFormatException {
        if (listaVTI == null || listaVTI.isEmpty()) {
            return new ArrayList<SircTI>();
        }
        ArrayList<SircTI> listaSircTI = new ArrayList<>();

        for (RegistroVTI vti : listaVTI) {
            listaSircTI.add(adaptaSircVTI(vti));
        }
        return listaSircTI;
    }

    /**
     *
     * @param vti objeto de tipo RegistroVNIPRCN
     * @return
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static SircTI adaptaSircVTI(RegistroVTI vti) throws ParseException, NumberFormatException {
        if (vti == null) {
            return null;
        }
        SircTI sircTI = new SircTI();

        sircTI.setNumDocIdentidad(vti.getNumDocIdentidad());
        sircTI.setNombre1(vti.getNombre1());
        sircTI.setNombre2(vti.getNombre2());
        sircTI.setApellido1(vti.getApellido1());
        sircTI.setApellido2(vti.getApellido2());

        if (vti.getSexo() != null && !vti.getSexo().isEmpty()) {
            if (vti.getSexo().equals(SEXO_VACIO_WS)) {
                sircTI.setSexo(SEXO_VACIO);
            } else {
                sircTI.setSexo(vti.getSexo());
            }
        }
        if (vti.getFechaNacimiento() != null && !vti.getFechaNacimiento().isEmpty()) {
            sircTI.setFechaNacimiento(stringToDate(vti.getFechaNacimiento()));
        }
        if (vti.getPaisNacimiento() != null && !vti.getPaisNacimiento().isEmpty()) {
            sircTI.setPaisNacimiento(Integer.parseInt(vti.getPaisNacimiento()));
        }
        if (vti.getDeptoNacimiento() != null && !vti.getDeptoNacimiento().isEmpty()) {
            sircTI.setDeptoNacimiento(Short.parseShort(vti.getDeptoNacimiento()));
        }
        if (vti.getMpioNacimiento() != null && !vti.getMpioNacimiento().isEmpty()) {
            sircTI.setMpioNacimiento(Integer.parseInt(vti.getMpioNacimiento()));
        }
        if (vti.getCorregNacimiento() != null && !vti.getCorregNacimiento().isEmpty()) {
            sircTI.setCorregNacimiento(Integer.parseInt(vti.getCorregNacimiento()));
        }
        if (vti.getNacextmpiocod() != null && !vti.getNacextmpiocod().isEmpty()) {
            sircTI.setMpioNacimiento(Integer.parseInt(vti.getNacextmpiocod()));
        }
        if (vti.getCodGrupoSang() != null && !vti.getCodGrupoSang().isEmpty()) {
            sircTI.setCodGrupoSang(Integer.parseInt(vti.getCodGrupoSang()));
        }
        return sircTI;
    }

    /**
     * Convierte un objeto {@code WSResultadoConsultaVinculacion} retornado por 
     * el cliente de consumo de webservice de consulta de vinculación a objeto 
     * {code ANIRCNVinculacionDTO}.
     * 
     * <p>Realiza las siguientes transformaciones:</p>
     * <ul>
     * <li>Si el serial no es nulo, se eliminan los espacios en blanco y al final, 
     *     y si queda vacio se asigna valor NULL, indicando que no se encontró 
     *     serial.</li>
     * <li>Si la fecha de inscripción no es nula, pero no es una fecha con formato 
     *     yyyyMMdd o una fecha valida se asigna NULL, indicando que no se encontró 
     *     fecha de inscripción.</li>
     * </ul>
     * 
     * @param datos
     *        respuesta de webservice de consulta de vinculación.
     * 
     * @return la respuesta de webservice de consulta de vinculación parseada.
     */
    public static ANIRCNVinculacionDTO adaptaConsultaVinculacion(WSResultadoConsultaVinculacion datos) {
        if (datos == null) {
            return null;
        }
        
        ANIRCNVinculacionDTO dto = new ANIRCNVinculacionDTO();
        dto.setNuip(datos.getNuip());
        dto.setSerial(
                datos.getSerial() != null && !datos.getSerial().trim().isEmpty() 
                        ? datos.getSerial().trim() 
                        : null
        );
        dto.setFechaInscripcion(
                datos.getFechaInscripcion() != null 
                        ? DateOperations.getFecha(datos.getFechaInscripcion(), DateOperations.DATE_FORMAT_YYYYMMDD)
                        : null
        );
        
        return dto;
    }

    /**
     * Convierte un objeto {@code WSResultadoConsultaEstadoProceso} retornado por 
     * el cliente de consumo de webservice de consulta de estado a objeto 
     * {code EstadoProcesoSircVCCDTO}.
     * 
     * @param datos
     *        respuesta de webservice de consulta de estado.
     * 
     * @return la respuesta de webservice de consulta de estado parseada.
     */
    public static EstadoProcesoSircVCCDTO adaptaConsultaEstado(WSResultadoConsultaEstadoProceso datos) {
        if (datos == null) {
            return null;
        }
        
        EstadoProcesoSircVCCDTO dto = new EstadoProcesoSircVCCDTO();
        dto.setNUT(datos.getNUT());
        dto.setEstadoIRG(datos.getEstadoIRG());
        dto.setResultadoIRG(datos.getResultadoIRG());
        dto.setCodigoErrorIRG(datos.getCodigoErrorIRG());
        dto.setDescripcionErrorIRG(datos.getDescripcionErrorIRG());
        
        if (datos.getIRGAnomalias() != null && !datos.getIRGAnomalias().isEmpty()) {
            List<AnomaliasSircDTO> anomalias = new ArrayList<>();
            
            for (WSAnomalia ws: datos.getIRGAnomalias()) {
                anomalias.add(
                        new AnomaliasSircDTO(
                                ws.getCodigo(), 
                                ws.getDescripcion(), 
                                ws.getCodigoOficina(), 
                                ws.getFechaHora()
                        )
                );
            }
            
            dto.setAnomalias(anomalias);
            anomalias = null;
        }
        
        return dto;
    }
}
