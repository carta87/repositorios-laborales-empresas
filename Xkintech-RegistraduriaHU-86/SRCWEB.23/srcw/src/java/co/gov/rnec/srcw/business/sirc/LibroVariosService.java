/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.sirc;

import co.gov.rnec.srcw.business.dto.LibroVariosDTO;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.CodLibroVariosDao;
import co.gov.rnec.srcw.dataaccess.dao.ICodLibroVariosDao;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ActoLibroVarios;
import co.gov.rnec.srcw.model.CodLibroVarios;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.LibroVarios;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Parametro;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.sgr.SgrRolesSistema;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Clase que se encargará de prestar servicios a los beans que requieran funcionalidades asociadas al libro de varios
 * @author cesar.cañas
 */
public class LibroVariosService {
    
    /**
     * Código del tipo de perfil funcionario RCX
     */
    private final static String TIPO_PERFIL_FUNCIONARIOS_RCX = PropertyGetter.getConfigProperty("TIPO_PERFIL_FUNCIONARIOS_RCX");
    
    /**
     * 
     */
    private final static Long OPCION_MENU_EXPEDIR_RCN = Long.valueOf(PropertyGetter.getConfigProperty("OPCION_MENU_EXPEDIR_RCN"));
    
    /**
     * Código del tipo de perfil clinicas y hospitales
     */
    private final static  String TIPO_PERFIL_CLINICAS_HOSPITALES = PropertyGetter.getConfigProperty("TIPO_PERFIL_CLINICAS_HOSPITALES");
    
    /**
     * DAO para acceder a los datos de libro de varios
     */
    private ICodLibroVariosDao codLibroVariosDao = new CodLibroVariosDao();
    
    /**
     * Dao de libro de varios
     */
    JpaGenericController<LibroVarios> libroVariosCtrl = new JpaGenericController<LibroVarios>(LibroVarios.class);
    
    /**
     * Logger del libro de varios
     */
    private static final Logger LOG = Logger.getLogger(CtrlLibroVarios.class.getName());
    
    /**
    * Descripción para consultar el valor del parámetro RCX_NRO_DE_FOLIOS
    */
    private final static  int RCX_NRO_DE_FOLIOS = Integer.parseInt(PropertyGetter.getConfigProperty("RCX_NRO_DE_FOLIOS"));
    
    /**
     * Código del tipo de documento SIN INFORMACIÓN.
     * <p>Creado por la HU-85</p>
     * <p>Author: Kenne Arenas - Nitolo - 2024/02/13</p>
     * 
     */
    private final static  String SIN_INFORMACION = PropertyGetter.getConfigProperty("SIN_INFORMACION");
    
    /**
     * Método que consulta el parámetro 
     * @return 
     */
    public List<Parametro> consultarParametroNroDeFolios(){
        JpaGenericController<Parametro> jpaParametro = new JpaGenericController<>(Parametro.class);
        List<Integer> listId = new ArrayList<>(); 
        listId.add(RCX_NRO_DE_FOLIOS);
        return jpaParametro.findQuery("Parametro.findById", new String[] {"listId"}, listId);
    }
    
    /**
     * Metodo que consulta los tipos de actos de libros de varios que se contemplan en la tabla ActosLibroVarios
     * @return Lista de actos de libro de varios
     */
    public List<ActoLibroVarios> consultarActos(){
        JpaGenericController<ActoLibroVarios> jpaActoLibroVarios = new JpaGenericController<>(ActoLibroVarios.class);
        return jpaActoLibroVarios.findQuery("ActoLibroVarios.findAll", null, (Object) null);
    }

    /**
     * Consulta de consecutivo del número de libro de varios
     * @param periodo
     * Periodo al que se hace la consulta de libro de varios
     * @param oficina
     * Oficina a la que se encuentra asociado el registro de codigo de libro de varios
     * 
     * @return 
     * rgistro de libro de varios con consecutivo a usar
     */
    CodLibroVarios consultarConsecutivo(Integer periodo, Oficina oficina) throws Exception {
        CodLibroVarios response = this.codLibroVariosDao.consultarConsecutivo(oficina);
        
        if (response != null) {
            response.setPeriodo(periodo);
            this.codLibroVariosDao.edit(response);
        } else {
            response = new CodLibroVarios();
            response.setCodOficina(oficina);
            response.setPeriodo(periodo);
            this.codLibroVariosDao.create(response);
        }
        return response;
    }

    /**
     * Retorna el texto que se imprime en campo declarante, del formulario libro de varios
     * @param registroRCN
     * Registro RCN con la información del los declarantes
     * @return texto que corresponde al declarante, según sea natural o jurídico
     */
    public String getNombreDeclarante(Rcn registroRCN) {
        String nombre1, nombre2, apellido1, apellido2;

        String nombre = null;
        if(registroRCN.getTipoDeclarante().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO").charAt(0))){

            nombre = registroRCN.getTipoDeclaranteJuridico().getDescripcion();
        }else if(registroRCN.getTipoDeclarante().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL").charAt(0))){

            nombre1 = this.getTextoFormato(registroRCN.getPrimerNombreDeclarante());
            nombre2 = this.getTextoFormato(registroRCN.getSegundoNombreDeclarante());
            apellido1 = this.getTextoFormato(registroRCN.getPrimerApellidoDeclarante());
            apellido2 = this.getTextoFormato(registroRCN.getSegundoApellidoDeclarante());
            nombre = nombre1 + nombre2 + apellido1 + apellido2;
        }

        return nombre;
    }
    
    /** 
     * Retorna el texto que se muestra en campo declarante, del formulario libro de varios.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30</p>
     * 
     * @param registroRCM Registro RCN con la información de los declarantes.
     * @return texto que corresponde al declarante, según sea natural o jurídico.
     */
    public String getNombreDeclarante(Rcm registroRCM) {
        String nombre1, nombre2, apellido1, apellido2;
        String nombre = null;
        if(registroRCM.getTipoDeclarante().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO"))){

            nombre = registroRCM.getTipoDeclaranteJuridico().getDescripcion();
        }else if(registroRCM.getTipoDeclarante().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))){

            nombre1 = this.getTextoFormato(registroRCM.getPrimerNombreDenunciante());
            nombre2 = this.getTextoFormato(registroRCM.getSegundoNombreContrayente());
            apellido1 = this.getTextoFormato(registroRCM.getPrimerApellidoDenunciante());
            apellido2 = this.getTextoFormato(registroRCM.getSegundoApellidoDenunciante());
            nombre = nombre1 + nombre2 + apellido1 + apellido2;
        }
        return nombre;
    }
    
    /**
     * Retorna el texto que se imprime en campo declarante, del formulario libro de varios.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30</p>
     * 
     * @param registroRCD Registro RCN con la información de los declarantes.
     * @return texto que corresponde al declarante, según sea natural o jurídico.
     */
    public String getNombreDeclarante(Rcd registroRCD) {
        String nombre1, nombre2, apellido1, apellido2;
        String nombre = null;
        if(registroRCD.getTipoDeclarante().toString().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO"))){

            nombre = registroRCD.getTipoDeclaranteJuridico().getDescripcion();
        }else if(registroRCD.getTipoDeclarante().toString().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))){

            nombre1 = this.getTextoFormato(registroRCD.getNombre1Denunciante());
            nombre2 = this.getTextoFormato(registroRCD.getNombre2Denunciante());
            apellido1 = this.getTextoFormato(registroRCD.getApellido1Denunciante());
            apellido2 = this.getTextoFormato(registroRCD.getApellido2Denunciante());
            nombre = nombre1 + nombre2 + apellido1 + apellido2;
        }
        return nombre;
    }
    
    /**
     * Retorna el texto que se imprime en campo declarante, del formulario libro de varios.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30</p>
     * 
     * @param registroRCD Registro RCD con la información del los declarantes.
     * @return texto que corresponde al declarante, según sea natural o jurídico.
     */
    public String getTipoDocDeclarante(Rcd registroRCD) {
        try
        {            
            StringBuilder sb = new StringBuilder();
            if (registroRCD.getClaseDocIdentidadDenunciante()!= null) {
                String claseDoc = this.getTextoFormato(registroRCD.getClaseDocIdentidadDenunciante().getClaseDoc()).replaceAll(SIN_INFORMACION, "");
                String numDoc = this.getTextoFormato(registroRCD.getNumDocIdentidadDenunciante()).replaceAll(SIN_INFORMACION, "");
                return sb.append(claseDoc).append(numDoc).toString();
            } else {
                return "";
            }
        }catch(Exception e){
            LOG.log(Level.SEVERE, null, e);
            return "";
        }
    }
    
    /**
     * Método usado para dar formato a palabras que componen un texto mas grande
     * @param texto
     * Texto a formatear
     * @return texto con formato
     */
    private String getTextoFormato(String texto){
        return texto != null && !texto.isEmpty() ? texto + " " : "";
    }

    /**
     * Método que construye el texto del documento de declarante
     * @param registroRCN
     * @return 
     */
    public String getDocDeclarante(Rcn registroRCN) {
       
        try
        {
            StringBuilder sb = new StringBuilder();
            if (registroRCN.getClaseDocIdentidadDeclarante() != null) {
                String claseDoc = this.getTextoFormato(registroRCN.getClaseDocIdentidadDeclarante().getClaseDoc()).replaceAll(SIN_INFORMACION, "");
                String numDoc = this.getTextoFormato(registroRCN.getNumDocIdentidadDeclarante()).replaceAll(SIN_INFORMACION, "");
                return sb.append(claseDoc).append(numDoc).toString();
            } else {
                return "";
            }
        }catch(Exception e){
          LOG.log(Level.SEVERE, null, e);
            return "";
        }
    }
    
    /**
     * Método que construye el texto del documento de declarante.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30</p>
     * 
     * @param registroRCM Registro RCM con la información del los declarantes.
     * @return texto que corresponde al declarante, según sea natural o jurídico.
     */
    public String getDocDeclarante(Rcm registroRCM) {
        try
        { 
            StringBuilder sb = new StringBuilder();
            if (registroRCM.getClaseDocDeclarante()!= null) {
                String claseDoc = this.getTextoFormato(registroRCM.getClaseDocDeclarante().getClaseDoc()).replaceAll(SIN_INFORMACION, "");
                String numDoc = this.getTextoFormato(registroRCM.getNumDocDeclarante()).replaceAll(SIN_INFORMACION, "");
                return sb.append(claseDoc).append(numDoc).toString();
            } else {
                return "";
            }
        }catch(Exception e){
            LOG.log(Level.SEVERE, null, e);
            return "";
        }
    }
    
    /**
     * Método que construye el nombre del inscrito usado en el libro de varios
     * @param registroRCN
     * @return 
     */
    public String getNombreInscrito(Rcn registroRCN) {
        StringBuilder sb = new StringBuilder();
        String nombre1 = this.getTextoFormato(registroRCN.getPrimerNombreInscrito());
        String nombre2 = this.getTextoFormato(registroRCN.getSegundoNombreInscrito());
        String apellido1 = this.getTextoFormato(registroRCN.getPrimerApellidoInscrito());
        String apellido2 = this.getTextoFormato(registroRCN.getSegundoApellidoInscrito());
        return sb
                .append(nombre1)
                .append(nombre2)
                .append(apellido1)
                .append(apellido2)
                .toString();
    }

    /**
     * Método que construye el nombre del fallecido usado en el libro de varios.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30</p>
     * 
     * @param registroRCD.
     * @return String valor conformado.
     * 
     */
    public String getNombreFallecido(Rcd registroRCD) {
        StringBuilder sb = new StringBuilder();
        String nombre1 = this.getTextoFormato(registroRCD.getNombre1Fallecido());
        String nombre2 = this.getTextoFormato(registroRCD.getNombre2Fallecido());
        String apellido1 = this.getTextoFormato(registroRCD.getApellido1Fallecido());
        String apellido2 = this.getTextoFormato(registroRCD.getApellido2Fallecido());
        return sb
                .append(nombre1)
                .append(nombre2)
                .append(apellido1)
                .append(apellido2)
                .toString();
    }
    
   /**
     * Configura y guarda el libro de varios
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Se ajusta método para aceptar cualquier tipo RCX.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @param libroVariosDTO DTO del libro de varios usado en el formulario.
     * @return verdadero si guarda el libro en base de datos
     */
    public Boolean guardar(final LibroVariosDTO libroVariosDTO) {
        Optional<CodLibroVarios> codLibro= null;
        Integer periodo = Integer.parseInt(DateOperations.getFechaFormateada(new Date(), "yyyy"));
        Oficina oficina = new Oficina();
        //HU-85 Inicio.
        if (libroVariosDTO.getRegistroRcn() != null){
             oficina = libroVariosDTO.getRegistroRcn().getCodOficina();
        } else if (libroVariosDTO.getRegistroRcm() != null){
             oficina = libroVariosDTO.getRegistroRcm().getCodOficinaRCM();
        } else if (libroVariosDTO.getRegistroRcd() != null){
             oficina = libroVariosDTO.getRegistroRcd().getCodOficinaRCD();
        }
        //HU-85 Fin
        
        try {
            codLibro = Optional.ofNullable(this.consultarConsecutivo(periodo, oficina));
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
        }

        return codLibro
                .map(this.configurarLibroVarios(libroVariosDTO, periodo))
                .map(this.crearLibroVarios(libroVariosDTO))
                .orElse(Boolean.FALSE);
    }

    /**
     * Valida si el documento registrado cumple con los criterios grabación
     * @param libroVariosDTO libro de varios
     * @return verdadero si cumple con los criterios de grabación para el documento registrado
     */
    public boolean validarDocumentoRegistrado(LibroVariosDTO libroVariosDTO) {
        return !(!libroVariosDTO.getClaseDocumentoRegistrado().isEmpty() && 
                (libroVariosDTO.getNumeroDocumentoRegistrado().isEmpty() || 
                    libroVariosDTO.getOficinaDocumentoRegistrado().isEmpty() || 
                    libroVariosDTO.getFechaDocumentoRegistrado() == null));
    }

    /**
     * Valida si la clase del documento registrado cumple con los criterios grabación
     * @param libroVariosDTO
     * @return verdadero si cumple con los criterios de grabación para la clase de documento registrado
     */
    public boolean validarClaseDocumentoRegistrado(LibroVariosDTO libroVariosDTO) {
        return !(libroVariosDTO.getClaseDocumentoRegistrado().isEmpty() && 
                (!libroVariosDTO.getNumeroDocumentoRegistrado().isEmpty() || 
                    !libroVariosDTO.getOficinaDocumentoRegistrado().isEmpty() || 
                    libroVariosDTO.getFechaDocumentoRegistrado() != null));
    }

    /**
     * Actualiza el registro RCN a estado gradado, esto debe ser llamado despues de crear el registro del libro de varios
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Se cambia mensaje de actualización  para ser reutilizable.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @param libroVariosDTO datos del formulario de libro de varios.
     * @return Boolean verdadero si logra actualizar el registro.
     */
    public Boolean actualizarRcn(LibroVariosDTO libroVariosDTO) {
        //HU-85 Inicio.
        LOG.log(Level.INFO, "RCN -  actualizar registro libro varios inicio - ", new Date());
        //HU-85 Fin
        Boolean response = false;
        Rcn rcn = libroVariosDTO.getRegistroRcn();
        JpaGenericController<Rcn> jpaRcn = new JpaGenericController<>(Rcn.class);
                rcn.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_GRABADO")));
        try {
            response = jpaRcn.edit(rcn, rcn.getIdRCN());
        } catch (Exception ex) {
            Logger.getLogger(LibroVariosService.class.getName()).log(Level.SEVERE, null, ex);
        }
        //HU-85 Inicio.
        LOG.log(Level.INFO, "RCN -  actualizar registro libro varios fin - ", new Date());
        //HU-85 Fin
        return response;
    }
    
    /**
     * Actualiza el registro RCM ha estado gradado, esto debe ser 
     * llamado después  de crear el registro del libro de varios.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @param libroVariosDTO datos del formulario de libro de varios.
     * @return verdadero si logra actualizar el registro.
     */
    public Boolean actualizarRcm(LibroVariosDTO libroVariosDTO) {
        LOG.log(Level.INFO, "RCM -  actualizar registro libro varios inicio - ",  new Date());
        Boolean response = false;
        Rcm rcm = libroVariosDTO.getRegistroRcm();
        JpaGenericController<Rcm> jpaRcm = new JpaGenericController<>(Rcm.class);
                rcm.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_GRABADO")));
        try {
            response = jpaRcm.edit(rcm, rcm.getIdRCM());
        } catch (Exception ex) {
             LOG.log(Level.SEVERE, null, ex);
        }
        LOG.log(Level.INFO, "RCM -  actualizar registro libro varios fin -",  new Date());
        return response;
    }
    
     /**
     * Actualiza el registro RCD a estado gradado, esto debe ser
     * llamado después de crear el registro del libro de varios.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @param libroVariosDTO datos del formulario de libro de varios.
     * @return boolean verdadero si logra actualizar el registro.
     */
    public Boolean actualizarRcd(LibroVariosDTO libroVariosDTO) {
        LOG.log(Level.INFO, "RCD -  actualizar registro libro varios inicio -",  new Date());
        Boolean response = false;
        Rcd rcd = libroVariosDTO.getRegistroRcd();
        JpaGenericController<Rcd> jpaRcd = new JpaGenericController<>(Rcd.class);
                rcd.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_GRABADO")));
        try {
            response = jpaRcd.edit(rcd, rcd.getIdRCD());
        } catch (Exception ex) {
             LOG.log(Level.SEVERE, null, ex);
        }
        LOG.log(Level.INFO, "RCD -  actualizar registro libro varios fin - ",  new Date());
        return response;
    }
    
    /**
     * Método para validar la presentación del libro de varios a usuario de perfil funcionario RCX
     * @param usr objeto usuario del sistema
     * @return verdadero si el usuario tiene permiso para ver el libro de varios
     */
    public Boolean validarPermisoUsuario(SgrUsuario usr) {
        //Recupera los roles del usuario y valida si posee rol funcionario RCX
        return usr.getSgrRolesSistemaList()
                .stream()
                .filter(new Predicate<SgrRolesSistema>() {
                    @Override
                    public boolean test(SgrRolesSistema rol) {
                        return rol.getIdPerfil1() != null && rol.getIdOpcionMenu() != null;
                    }
                })
                .anyMatch(new Predicate<SgrRolesSistema>() {
                    @Override
                    public boolean test(SgrRolesSistema rol) {
                        return rol.getIdPerfil1().getCodigo().equals(TIPO_PERFIL_FUNCIONARIOS_RCX) 
                                && rol.getIdOpcionMenu().getId().compareTo(OPCION_MENU_EXPEDIR_RCN) == 0;
                    }
                });
    }

    /**
     * Método para truncar el texto del campo textArea con longitud de 500 caracteres
     * @param texto texto a modificar
     * @return texto modificado
     */
    private static String truncarTexto(String texto){
        return texto.length() > 500 ? texto.substring(0, 500) : texto;
    }

    /**
     * Método para cancelar la creación del librode varios
     * @param registroRCN Registro RCN
     * @return Verdadero si logra hacer la cancelación del libro de varios
     */
    public Boolean cancelar(Rcn registroRCN) {
        Boolean response = false;
        if (registroRCN != null) {
            List<Notas> listadoNotas = NotaParser.stringToNotas(registroRCN.getNotas());

            //Quitar la nota de libro de varios
            for (Notas nota : listadoNotas) {
                if (nota.getCodNota() == Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_LIBRO_VARIOS"))) {
                    listadoNotas.remove(nota);
                    break;
                }
            }

            try {
                JpaGenericController<Rcn> jpaRcn = new JpaGenericController<>(Rcn.class);
                registroRCN.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_GRABADO")));
                registroRCN.setNotas(NotaParser.notaToString(listadoNotas));
                registroRCN.setNotasIRG(NotaParser.notaToStringIRG(listadoNotas));
                response = jpaRcn.edit(registroRCN, registroRCN.getIdRCN());
            } catch (Exception e) {
                LOG.log(Level.SEVERE, "Error cancelando nota de libro de varios: {0}", e.getMessage());
            }
        }
        return response;
    }

    /**
     * Valida si el campo a validar cumple con las condiciones de string necesarias
     * @param texto texto del campo a validar
     * @return verdadero si el valor del campo es valido
     */
    public Boolean errorCampoDocumentoRegistrado(String texto) {
        Boolean response = false;

        if(!this.isTextoValido(texto)){
            response = true;
        }
        return response;
    }

    /**
     * Valida si un texto es valido para los propositos del formulario
     * @param texto texto a validar
     * @return verdadero si el texto es valido
     */
    private boolean isTextoValido(String texto) {
        return texto != null && !texto.isEmpty();
    }

    /**
     * Método para saber si se deben validar los campos del documento registrado
     * @param claseDoc clase de documento registrado
     * @param numeroDoc número del documento registrado
     * @param oficinaDoc oficina del documento registrado
     * @param fechaDoc fecha del documento registrado
     * @return verdadero si se deben validar los campos.
     */
    public Boolean validarDocumentoRegistrado(String claseDoc, String numeroDoc, String oficinaDoc, String fechaDoc) {
        Boolean response = false;
        if(this.isTextoValido(claseDoc) && this.isTextoValido(numeroDoc) && this.isTextoValido(oficinaDoc) && this.isTextoValido(fechaDoc)){
            response = false;
        }else if(!this.isTextoValido(claseDoc) && !this.isTextoValido(numeroDoc) && !this.isTextoValido(oficinaDoc) && !this.isTextoValido(fechaDoc)){
            response = false;
        }else if(!this.isTextoValido(claseDoc) 
                || !this.isTextoValido(numeroDoc) 
                || !this.isTextoValido(oficinaDoc) 
                || !this.isTextoValido(fechaDoc)){
            response = true;
        }
        return response;
    }
    
    /**
     * Método funcional que retorna un objeto para configurar el libro de varios
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Se ajusta método  para aceptar cualquier tipo RCX.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @param libroVariosDTO Datos del lbro de varios.
     * @param periodo periodo a asignar en el libro de varios.
     * @return Objeto configurador del libro de varios.
     */
    private Function<CodLibroVarios, LibroVarios> configurarLibroVarios(final LibroVariosDTO libroVariosDTO, final Integer periodo){
        
        return new Function<CodLibroVarios, LibroVarios>(){
            @Override
            public LibroVarios apply(CodLibroVarios codLibroVarios){
                LibroVarios libro = new LibroVarios();

                libro.setTipoRcx(libroVariosDTO.getTipoRegistro());
                libro.setDescBeneficiarios(
                        LibroVariosService.truncarTexto(libroVariosDTO.getInfoPersonasBeneficiadas()));
                libro.setFechaGrabacion(new Date());
                libro.setIdActo(libroVariosDTO.getActoSeleccionado());           
                libro.setObservaciones(
                        LibroVariosService.truncarTexto(libroVariosDTO.getInfoObservaciones()));           
                libro.setOficinaExpide(libroVariosDTO.getUsuario().getIdOficina());
                libro.setPeriodo(periodo);
                libro.setOrigenLibro("Emisión RCX");
                libro.setUsuario(libroVariosDTO.getUsuario().getLogin());              
                libro.setClaseDocReg(libroVariosDTO.getClaseDocumentoRegistrado());
                libro.setNumDocReg(libroVariosDTO.getNumeroDocumentoRegistrado());
                libro.setFecDocReg(libroVariosDTO.getFechaDocumentoRegistrado());
                libro.setOfiDocReg(libroVariosDTO.getOficinaDocumentoRegistrado());
                
                //HU-85 Inicio.
                if (libroVariosDTO.getRegistroRcn() != null) {
                    
                    libro.setIdRcx(libroVariosDTO.getRegistroRcn().getIdRCN());
                    libro.setOficinaRcx(libroVariosDTO.getRegistroRcn().getCodOficina()); //CtrlLibroVarios:376
                    libro.setClaseDocDeclarante(libroVariosDTO.getRegistroRcn().getClaseDocIdentidadDeclarante());
                    libro.setNumDocDeclarante(libroVariosDTO.getRegistroRcn().getNumDocIdentidadDeclarante());
                    libro.setNombre1Declarante(libroVariosDTO.getRegistroRcn().getPrimerNombreDeclarante());
                    libro.setNombre2Declarante(libroVariosDTO.getRegistroRcn().getSegundoNombreDeclarante());
                    libro.setApellido1Declarante(libroVariosDTO.getRegistroRcn().getPrimerApellidoDeclarante());
                    libro.setApellido2Declarante(libroVariosDTO.getRegistroRcn().getSegundoApellidoDeclarante());
                } else if (libroVariosDTO.getRegistroRcm() != null) {
                    
                    libro.setIdRcx(libroVariosDTO.getRegistroRcm().getIdRCM());
                    libro.setOficinaRcx(libroVariosDTO.getRegistroRcm().getCodOficinaRCM()); //CtrlLibroVarios:376
                    libro.setClaseDocDeclarante(libroVariosDTO.getRegistroRcm().getClaseDocDeclarante());
                    libro.setNumDocDeclarante(libroVariosDTO.getRegistroRcm().getNumDocDeclarante());
                    libro.setNombre1Declarante(libroVariosDTO.getRegistroRcm().getPrimerNombreDenunciante());
                    libro.setNombre2Declarante(libroVariosDTO.getRegistroRcm().getSegundoNombreDenunciante());
                    libro.setApellido1Declarante(libroVariosDTO.getRegistroRcm().getPrimerApellidoDenunciante());
                    libro.setApellido2Declarante(libroVariosDTO.getRegistroRcm().getSegundoApellidoDenunciante());
                } else if (libroVariosDTO.getRegistroRcd() != null) {
                    
                    libro.setIdRcx(libroVariosDTO.getRegistroRcd().getIdRCD());
                    libro.setOficinaRcx(libroVariosDTO.getRegistroRcd().getCodOficinaRCD()); //CtrlLibroVarios:376
                    libro.setClaseDocDeclarante(libroVariosDTO.getRegistroRcd().getClaseDocIdentidadDenunciante());
                    libro.setNumDocDeclarante(libroVariosDTO.getRegistroRcd().getNumDocIdentidadDenunciante());
                    libro.setNombre1Declarante(libroVariosDTO.getRegistroRcd().getNombre1Denunciante());
                    libro.setNombre2Declarante(libroVariosDTO.getRegistroRcd().getNombre2Denunciante());
                    libro.setApellido1Declarante(libroVariosDTO.getRegistroRcd().getApellido1Denunciante());
                    libro.setApellido2Declarante(libroVariosDTO.getRegistroRcd().getApellido2Denunciante());
                }
                //HU-85 Fin
                return libro;
                
            }
        };
    }
    
    /**
     * Método funcional que crea el libro de varios
     * @param libroVariosDTO datos del libro de varios a crear
     * @return objeto creador del libro de varios
     */
    private Function<LibroVarios, Boolean> crearLibroVarios(final LibroVariosDTO libroVariosDTO){

        return new Function<LibroVarios, Boolean>() {
            @Override
            public Boolean apply(LibroVarios libro) {
                Boolean response = false;
                try {
                    response = libroVariosCtrl.create(libro);
                    if(response){
                        libroVariosDTO.setLibroVarios(libro);
                    }
                } catch (Exception ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }

                return response;
            }
        };
    }
}