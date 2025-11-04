/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.utilities;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.model.TipoAntecedenteNotaRCx;
import java.io.Serializable;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

/**
 *
 * @author Henry
 */
public class NotasUtilities {

    public final static String BARRA_VERTICAL = "|";
    /**
     * Codigo Nota Reemplazado
     */
    private final static String NOTA_REEMPLAZADO_POR = PropertyGetter.getConfigProperty("NOTA_REEMPLAZADO");
    private final static String NOTA_REEMPLAZA_A = PropertyGetter.getConfigProperty("NOTA_REEMPLAZO");

    /**
     * Agrega una nota al registro RCX
     *
     * @param fechaAsignacion
     * @param codigo
     * @param infoAdicional
     * @param tieneFirma
     * @param rcx El registro RcXDataModel al cual se le va a agregar la nota
     * @return Una lista de <code>String</code> con las notas generadas así:
     * Lista [0] = notas List[1]= notasIRG
     */
    public static List<String> agregarNotaARCXDataModel(
            RcXDataModel rcx, String fechaAsignacion,
            Integer codigo,
            String infoAdicional,
            Boolean tieneFirma) {

        List<String> notas = new ArrayList<>();

        String notaConcatenada = armarNotaConcatenada(fechaAsignacion, codigo, infoAdicional, tieneFirma, false);
        String notaIrgConcatenada = armarNotaConcatenada(fechaAsignacion, codigo, infoAdicional, tieneFirma, true);
        String cadenaSepNotas = "|";

        StringBuilder nuevaNota = new StringBuilder();

        //Si tiene notas...
        if (rcx.getNotas() != null) {
            //Si las notas NO tienen la barra vertical al final..,
            if (!rcx.getNotas().endsWith(NotasUtilities.BARRA_VERTICAL)) {
                //Agregarle la barra vertical
                rcx.setNotas(rcx.getNotas() + NotasUtilities.BARRA_VERTICAL);
            }
            nuevaNota.append(rcx.getNotas());
        }

        StringBuilder nuevaNotaIrg = new StringBuilder();

        //Si tiene notas IRG...
        if (rcx.getNotasIRG() != null) {
            //Si las notas IRG NO tienen la barra vertical al final..,
            if (!rcx.getNotasIRG().endsWith(NotasUtilities.BARRA_VERTICAL)) {
                //Agregarle la barra vertical
                rcx.setNotasIRG(rcx.getNotasIRG() + NotasUtilities.BARRA_VERTICAL);
            }
            nuevaNotaIrg.append(rcx.getNotasIRG());
        }

        //Agregar notas
        nuevaNota.append(notaConcatenada);
        nuevaNota.append(cadenaSepNotas);
        rcx.setNotas(nuevaNota.toString());
        notas.add(nuevaNota.toString());

        //Agregar notasIRG
        nuevaNotaIrg.append(notaIrgConcatenada);
        nuevaNotaIrg.append(cadenaSepNotas);
        rcx.setNotasIRG(nuevaNotaIrg.toString());
        notas.add(nuevaNotaIrg.toString());

        lanzarMensaje(FacesMessage.SEVERITY_INFO, "Nota Agregada", notaConcatenada);
        return notas;
    }

    /**
     * Agrega un listado de notas a un RcXDataModel
     *
     * @param rcx El RcXDataModel al cual se le quieren agregar las notas
     * @param fechaAsignacion
     * @param notasAAgregar Las notas que se quieren agregar
     */
    public static void agregarListaNotasARCX(RcXDataModel rcx, String fechaAsignacion, List<NotasUtilities.NotaConInfoAdicional> notasAAgregar) {
        //Recorre la lista de las notas seleccionadas
        for (NotasUtilities.NotaConInfoAdicional notaSeleccionada : notasAAgregar) {
            if (notaSeleccionada.getCodigo() != null) {
                //Agregar la nota seleccionada
                agregarNotaARCXDataModel(rcx, fechaAsignacion, notaSeleccionada.getCodigo(), notaSeleccionada.getDescripcionAdicional(), notaSeleccionada.isTieneFirma());
            }
        }
    }

    /**
     * Obtiene la lista de notas con informacion adicional segun las notas
     * concatenadas
     *
     * @param notas el string con notas concatendadas
     * @return La lista de notas con informacion adicional
     */
    public static List<NotaConInfoAdicional> obtenerNotasConInfoAdicional(String notas) {
        List<NotaConInfoAdicional> notasConInfoAdiList = new ArrayList<NotaConInfoAdicional>();
        if (notas != null) {
            String cadenaSepNotas = "|";
            String[] splited = notas.split("\\" + cadenaSepNotas);
            for (String string : splited) {
                //System.out.println("nota= " + string);
                String[] innerSplited = string.split("=");
                if (innerSplited.length >= 4) {
                    String fechaAsignacion = innerSplited[0];
                    //System.out.println("fechaAsignacion " + fechaAsignacion);
                    String codigo = innerSplited[1];
                    //System.out.println("codigo " + codigo);
                    String infoAdicional = innerSplited[2];
                    //System.out.println("infoAdicional " + infoAdicional);
                    String tieneFirma = innerSplited[3];
                    //System.out.println("tieneFirma " + tieneFirma);
                    NotaConInfoAdicional notaConInfoAdicional = new NotaConInfoAdicional();
                    Date fechaAsig = obtenerFechaSegunString(fechaAsignacion, "yyyyMMdd");
                    if (fechaAsig != null) {
                        notaConInfoAdicional.setFechaInscripcion(fechaAsig);
                    }
                    Integer cod = Integer.parseInt(codigo);
                    notaConInfoAdicional.setCodigo(cod);

                    notaConInfoAdicional.setDescripcionAdicional(infoAdicional);

                    if (tieneFirma.equals("S")) {
                        notaConInfoAdicional.setTieneFirma(true);
                    }
                    if (tieneFirma.equals("N")) {
                        notaConInfoAdicional.setTieneFirma(false);
                    }
                    notasConInfoAdiList.add(notaConInfoAdicional);
                }
            }
        }
        return notasConInfoAdiList;
    }

    /**
     * Busca la nota concatenada "Reemplazado Por"
     *
     * @param rcx el registro Rcx que puede contener la nota
     * @param irg bandera que indica si la nota concatenada a devolver es en
     * formato IRG
     * @return la nota concatenada "Reemplazado Por"
     */
    public static String obtenerNotaReemplazadoPor(RcXDataModel rcx, boolean irg) {
        if (rcx != null) {
            String notas = rcx.getNotas();
            if (notas != null) {
                List<NotasUtilities.NotaConInfoAdicional> notasConInfoAdicional = NotasUtilities.obtenerNotasConInfoAdicional(notas);
                if (notasConInfoAdicional != null) {
                    for (NotasUtilities.NotaConInfoAdicional notaConInfoAdicional : notasConInfoAdicional) {
                        if (notaConInfoAdicional.getCodigo().equals(Integer.parseInt(NOTA_REEMPLAZADO_POR))) {
                            Integer nciaCodigo = notaConInfoAdicional.getCodigo();
                            String nciaDescripcion = notaConInfoAdicional.getDescripcionAdicional();
                            Date nciaFechaIns = notaConInfoAdicional.getFechaInscripcion();
                            Boolean nciaTieneFirma = notaConInfoAdicional.isTieneFirma();
                            Pattern p = Pattern.compile("[0-9]+");
                            Matcher m = p.matcher(nciaDescripcion);
                            List<String> lista = new ArrayList<String>();
                            while (m.find()) {
                                lista.add(m.group());
                            }
                            if (lista.size() >= 2) {
                                String serialReemplazadoPor = lista.get(0);
                                String fechaInscReemplazadoPor = lista.get(1);
                                String descripcionNota = "Serial;" + serialReemplazadoPor + ";Fecha de Inscripcion;" + fechaInscReemplazadoPor;
                                DateFormat df = new SimpleDateFormat("dd/MM/yyyy");
                                String nciaFechaInsSt = df.format(nciaFechaIns);
                                String notaReemplazadoPorConcatenada = armarNotaConcatenada(nciaFechaInsSt, nciaCodigo, descripcionNota, nciaTieneFirma, irg);
                                return notaReemplazadoPorConcatenada;
                            }
                        }
                    }
                }
            }
        }
        return null;
    }

    /**
     * Busca la nota concatenada "Reemplaza A"
     *
     * @param rcx el registro Rcx que puede contener la nota
     * @param irg bandera que indica si la nota concatenada a devolver es en
     * formato IRG
     * @return la nota concatenada "Reemplaza A"
     */
    public static String obtenerNotaReemplazaA(RcXDataModel rcx, boolean irg) {
        if (rcx != null) {
            String notas = rcx.getNotas();
            if (notas != null) {
                List<NotasUtilities.NotaConInfoAdicional> notasConInfoAdicional = NotasUtilities.obtenerNotasConInfoAdicional(notas);
                if (notasConInfoAdicional != null) {
                    for (NotasUtilities.NotaConInfoAdicional notaConInfoAdicional : notasConInfoAdicional) {
                        if (notaConInfoAdicional.getCodigo().equals(Integer.parseInt(NOTA_REEMPLAZA_A))) {
                            Integer nciaCodigo = notaConInfoAdicional.getCodigo();
                            String nciaDescripcion = notaConInfoAdicional.getDescripcionAdicional();
                            Date nciaFechaIns = notaConInfoAdicional.getFechaInscripcion();
                            Boolean nciaTieneFirma = notaConInfoAdicional.isTieneFirma();
                            Pattern p = Pattern.compile("[0-9]+");
                            Matcher m = p.matcher(nciaDescripcion);
                            List<String> lista = new ArrayList<String>();
                            while (m.find()) {
                                lista.add(m.group());
                            }
                            if (lista.size() >= 2) {
                                String serialReemplazadoPor = lista.get(0);
                                String fechaInscReemplazadoPor = lista.get(1);
                                String descripcionNota = "Serial;" + serialReemplazadoPor + ";Fecha de Inscripcion;" + fechaInscReemplazadoPor;
                                DateFormat df = new SimpleDateFormat("dd/MM/yyyy");
                                String nciaFechaInsSt = df.format(nciaFechaIns);
                                String notaReemplazadoPorConcatenada = armarNotaConcatenada(nciaFechaInsSt, nciaCodigo, descripcionNota, nciaTieneFirma, irg);
                                return notaReemplazadoPorConcatenada;
                            }
                        }
                    }
                }
            }
        }
        return null;
    }

    /**
     * Obtiene la lista de notas con informacion adicional segun la lista de
     * notas tipo antecendente
     *
     * @param tipoAntecedenteNotaRCxs La lista de notas tipo antecedente RCX
     * @return La lista de notas con informacion adicional
     */
    public static List<NotaConInfoAdicional> obtenerNotasConInfoAdicional(List<TipoAntecedenteNotaRCx> tipoAntecedenteNotaRCxs) {
        List<NotaConInfoAdicional> notasConInfoAdiList = new ArrayList<NotaConInfoAdicional>();
        if (tipoAntecedenteNotaRCxs != null) {
            for (TipoAntecedenteNotaRCx notaRCM : tipoAntecedenteNotaRCxs) {
                NotaConInfoAdicional notaConInfoAdicional = new NotaConInfoAdicional(
                        notaRCM.getCodNota().getCodNota(),
                        notaRCM.getCodNota().getDescripcionNota(),
                        null,
                        false
                );
                notasConInfoAdiList.add(notaConInfoAdicional);
            }
        }
        return notasConInfoAdiList;
    }

    /**
     * Obtiene la fecha segun un String
     *
     * @param fechaString La fecha en tipo String
     * @param formato el formato con el cual se va a formatear el string
     * @return la fecha formateada
     */
    private static Date obtenerFechaSegunString(String fechaString, String formato) {
        Date fechaObtenida;
        SimpleDateFormat formatter = new SimpleDateFormat(formato);
        try {
            fechaObtenida = formatter.parse(fechaString);
        } catch (ParseException e) {
            return null;
        }
        return fechaObtenida;
    }

    /**
     * Arma y concatena una nota para un registro
     *
     * @param fechaAsignacion La fecha de asignacion de la nota
     * @param codigo El codigo de la nota
     * @param infoAdicional La informacion adicional de la nota
     * @param tieneFirma "S" si tiene firma y "N" si no tiene firma
     * @param irg
     * @return La nota concatenada
     */
    public static String armarNotaConcatenada(String fechaAsignacion,
            Integer codigo,
            String infoAdicional,
            Boolean tieneFirma,
            boolean irg) {
//        AQUI
        StringBuilder sbNota = new StringBuilder();
        String cadenaSepPropiedades = "=";
        //Obtener la fecha y hora de asignacion en formato String y concatenarla
//        DateFormat df = new SimpleDateFormat("yyyyMMdd");
//        String fechaAsignacionSt = df.format(fechaAsignacion);
        //fechaAsignacion llega dd/MM/yyyy - Conversión a yyyyMMdd
        if (fechaAsignacion != null) {
            String fechaAsignacionSt = DateOperations.armarFechaParaNota(fechaAsignacion);
            sbNota.append(fechaAsignacionSt);
        } else {
            System.out.println("FECHA ASIGNACION ES NULA - NotasUtilities.java 209");
        }
        sbNota.append(cadenaSepPropiedades);
        //Concatenar el codigo de la nota
        sbNota.append(codigo);
        sbNota.append(cadenaSepPropiedades);
        //Concatenar la descripcion de la nota
        if (!irg) {
            sbNota.append(infoAdicional);
            sbNota.append(cadenaSepPropiedades);
        }
        //Concatenar la propiedad de la firma
        if (tieneFirma) {
            sbNota.append("S");
        } else {
            sbNota.append("N");
        }
        return sbNota.toString();
    }

    /**
     * Elimina una nota de un RCX
     *
     * @param rcXDataModel El Rcx que contiene la nota a eliminar
     * @param fechaInscripcion
     * @param codigoNota El codigo de la nota a eliminar
     * @return El Rcx con la nota eliminada
     */
    public static RcXDataModel eliminarNotaDeRcx(RcXDataModel rcXDataModel, String fechaInscripcion, Integer codigoNota) {
        if (rcXDataModel != null) {
            String notas = rcXDataModel.getNotas();
            if (notas != null) {
                List<NotaConInfoAdicional> notasConInfoAdicional = NotasUtilities.obtenerNotasConInfoAdicional(notas);
                if (notasConInfoAdicional != null) {
                    NotaConInfoAdicional notaAEliminar = null;
                    for (NotaConInfoAdicional notaConInfoAdicional : notasConInfoAdicional) {
                        if (notaConInfoAdicional.getCodigo().equals(codigoNota)) {
                            notaAEliminar = notaConInfoAdicional;
                            break;
                        }
                    }
                    //Si encontro la nota que se quiere eliminar
                    if (notaAEliminar != null) {
                        notasConInfoAdicional.remove(notaAEliminar);
                    }

                    //Eliminar nota del campo notas
                    rcXDataModel.setNotas(null);
                    //Eliminar nota del campo notasIRG
                    rcXDataModel.setNotasIRG(null);

                    //Agregar las notas restantes a los campos notas y notasIRG
                    NotasUtilities.agregarListaNotasARCX(rcXDataModel, fechaInscripcion, notasConInfoAdicional);
                }
            }
        }
        return rcXDataModel;
    }

    /**
     * Elimina el ultimo caracter de las notas
     *
     * @param notas las notas del registro
     * @param ultimoCaracter el ultimo caracter a eliminar
     * @return las notas sin el ultimo caracter
     */
    public static String quitarUltimoCaracter(String notas, String ultimoCaracter) {
        if (notas != null) {
            if (notas.endsWith(ultimoCaracter)) {
                return notas.substring(0, notas.length() - 1);
            }
        }
        return notas;
    }
    
     /**
     * Elimina el primer caracter de las notas
     *
     * @param notas las notas del registro
     * @param primerCaracter el primer caracter a eliminar
     * @return las notas sin el ultimo caracter
     */
    public static String quitarPrimerCaracter(String notas, String primerCaracter) {
        if (notas != null) {
            if (notas.startsWith(primerCaracter)) {
                return notas.substring(1, notas.length());
            }
        }
        return notas;
    }

    /**
     * Se encarga de lanzar un mensaje en la pantalla
     *
     * @param tipo El tipo de mensaje a lanzar
     * @param titulo El titulo del mensaje
     * @param mensaje El contenido del mensaje
     */
    public static void lanzarMensaje(FacesMessage.Severity tipo, String titulo, String mensaje) {
        FacesMessage msg = new FacesMessage(tipo, titulo, mensaje);
        FacesContext.getCurrentInstance().addMessage(null, msg);
    }
    
    /**
     * <p>Valida la cantidad de caracteres permitido en el espacion de notas segun el tipo RCX
     * <br>Fecha de creacióm 28/02/2017</p>
     * 
     * @param tipoRcx Tipo de Registro Civil
     * @param sizeNota Cantidad de caracteres de las notas
     * @return <tt>true</tt> si el numero de caracteres de las notas es menor o igual al maximo permitido por Rcx. <tt>false</tt> en caso contrario.
     *
     * @author Jaime Aguilar
     */
    public static boolean isLogitudPermitidaNota(String tipoRcx, int sizeNota){
        int numLinea = ("rcn".equals(tipoRcx)) ? 6 : ("rcd".equals(tipoRcx)) ? 3 : 4;
        int maxCaracterLinea = ("rcn".equals(tipoRcx))? 77 : 72;
        int perdidaCaractLinea = ("rcm".equals(tipoRcx) || "rcd".equals(tipoRcx)) ? 7 : 5;
        int maxCaracterPermitido;
        maxCaracterPermitido = (maxCaracterLinea - perdidaCaractLinea) * numLinea;

        return (sizeNota <= maxCaracterPermitido);
    }
    
    /**
     * <p>Calcula la cantidad de caracteres excedente de lo permitido para el espacio de notas segun el tipo de RCX
     * <br>Fecha creación 28/02/2017</p>
     * 
     * @param tipoRcx
     * @param sizeNota
     * @return El numero de caracteres excedentes
     * 
     * @author Jaime Aguilar
     */
    public static int numCaracteresExcedente(String tipoRcx, int sizeNota) {
        int numLinea = ("rcn".equals(tipoRcx)) ? 6 : ("rcd".equals(tipoRcx)) ? 3 : 4;
        int maxCaracterLinea = ("rcn".equals(tipoRcx))? 77 : 72;
        int perdidaCaractLinea = ("rcm".equals(tipoRcx) || "rcd".equals(tipoRcx)) ? 7 : 5;
        int maxCaracterPermitido;
        maxCaracterPermitido = (maxCaracterLinea - perdidaCaractLinea) * numLinea;

        return (sizeNota - maxCaracterPermitido);
    }

    /**
     * Clase interna para el manejo de notas con informacion adicional
     */
    public static class NotaConInfoAdicional implements Serializable {

        private Integer codigo;
        private String nombre;
        private String descripcionAdicional;
        private boolean tieneFirma;
        private Date fechaInscripcion;

        public NotaConInfoAdicional() {
        }

        public NotaConInfoAdicional(Integer codigo, String nombre, String descripcionAdicional, boolean tieneFirma) {
            this.codigo = codigo;
            this.nombre = nombre;
            this.descripcionAdicional = descripcionAdicional;
            this.tieneFirma = tieneFirma;
        }

        public Integer getCodigo() {
            return codigo;
        }

        public void setCodigo(Integer codigo) {
            this.codigo = codigo;
        }

        public String getNombre() {
            return nombre;
        }

        public void setNombre(String nombre) {
            this.nombre = nombre;
        }

        public String getDescripcionAdicional() {
            return descripcionAdicional;
        }

        public void setDescripcionAdicional(String descripcionAdicional) {
            this.descripcionAdicional = descripcionAdicional;
        }

        public boolean isTieneFirma() {
            return tieneFirma;
        }

        public void setTieneFirma(boolean tieneFirma) {
            this.tieneFirma = tieneFirma;
        }

        public Date getFechaInscripcion() {
            return fechaInscripcion;
        }

        public void setFechaInscripcion(Date fechaInscripcion) {
            this.fechaInscripcion = fechaInscripcion;
        }
    }

}
