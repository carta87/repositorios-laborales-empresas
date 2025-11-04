/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.vinculacion;

import co.gov.rnec.srcw.business.dto.vinculacion.ANIRCNVinculacionDTO;
import co.gov.rnec.srcw.business.dto.vinculacion.AniVinculacionDTO;
import co.gov.rnec.srcw.business.dto.vinculacion.RcnVincularDTO;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceVinculacion;
import co.gov.rnec.srcw.clientesrcw.VinculacionWebService;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.IVniprcnDao;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.VniprcnDao;
import co.gov.rnec.srcw.dataaccess.dao.exceptions.NonexistentEntityException;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.Vigencia;
import co.gov.rnec.srcw.model.Vinculacion;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.model.sgr.SgrCatalogo;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import co.gov.rnec.srcw.utilities.Utilidades;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Clase control de la lógica de vinculación.
 * <p>
 * Fecha de creación: 2021-04-09</p>
 *
 * @author ljreyes
 */
public class CtrlVinculacionRCN {
    private static final Logger LOG = Logger.getLogger(CtrlVinculacionRCN.class.getName());

    /**
     * Listado de vigencias validas para vinculación.
     */
    private final List<String> VINCULACION_VIGENCIAS_VALIDAS = Arrays.asList(PropertyGetter.getConfigProperty("VINCULACION_VIGENCIAS_VALIDAS").split(","));
    /**
     * Mensaje de alerta de presencia de partícula.
     */
    private final int PARTICULA_SIN = Integer.parseInt(PropertyGetter.getConfigProperty("PARTICULA_SIN_PARTICULA"));
    /**
     * Estado Valido en SIRC.
     */
    private final String SIRC_ESTADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO");
    /**
     * Estado Anomalo Valido en SIRC.
     */
    private final String SIRC_ESTADO_ANOMALO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO");
    /**
     * Longitud de los seriales el sistema SIRC.
     */
    private final int LONGITUD_SERIAL_SIRC = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_SERIAL_SIRC"));
    /**
     * Estado a usar cuando se presenta un error al consumir el web service. La petición debe ser reenviada.
     */
    private final String VINCULACION_ESTADO_ERROR_ENVIO = PropertyGetter.getConfigProperty("WS_PET_ESTADO_PROCESO");
    /**
     * Estado a usar cuando la petición es enviada y se obtuvo NUT.
     */
    private final String VINCULACION_ESTADO_ENVIADA = PropertyGetter.getConfigProperty("WS_PET_ESTADO_ENVIADA");
    /**
     * Estado a usar cuando la petición de vinculación fue enviada pero el webs ervice retorno error.
     */
    private final String VINCULACION_ESTADO_ENVIADA_ERROR = PropertyGetter.getConfigProperty("WS_PET_ESTADO_ENVIADA_ERROR");
    
    /**
     * Mensaje de error de cédula no encontrado.
     */
    private final String ERROR_NUIP_NO_ENCONTRADO = PropertyGetter.getLanguegeProperty("vinculacion.error.nuip.no.existe");
    /**
     * Mensaje de error de vigencia no valida para vinculación.
     */
    private final String ERROR_NUIP_VIGENCIA_NO_VALIDA = PropertyGetter.getLanguegeProperty("vinculacion.error.nuip.vigencia.no.valida");
    /**
     * Mensaje de error cuando no se tiene información de sexo en ANI.
     */
    private final String ERROR_SIN_DATOS_SEXO = PropertyGetter.getLanguegeProperty("vinculacion.error.sin.informacion.sexo");
    /**
     * Mensaje de error cuando no se tiene información de fecha de nacimiento en
     * ANI.
     */
    private final String ERROR_SIN_DATOS_FECHA_NACIMIENTO = PropertyGetter.getLanguegeProperty("vinculacion.error.sin.informacion.fecha.nacimiento");
    /**
     * Mensaje de error cuando no se encontró RCN con los NAFS del nuip.
     */
    private final String ERROR_RCN_NO_ENCONTRADO = PropertyGetter.getLanguegeProperty("vinculacion.error.sin.rcn");
    /**
     * Mensaje de error cuando se encontró más de un RCN valido con los NAFS del
     * nuip.
     */
    private final String ERROR_RCN_MULTIPLES_REGISTROS = PropertyGetter.getLanguegeProperty("vinculacion.error.rcn.multiples.nafs");
    /**
     * Mensaje de error cuando se encontró más de un RCN valido con los NAFS del
     * nuip.
     */
    private final String ERROR_RCN_VINCULADO_SIN_DATOS = PropertyGetter.getLanguegeProperty("vinculacion.error.rcn.vinculado.sin.datos");

    /**
     * Mensaje de alerta de presencia de partícula.
     */
    private final String MSG_NUIP_PARTICULA = PropertyGetter.getLanguegeProperty("vinculacion.msg.nuip.particula");
    /**
     * Mensaje de alerta cuando el nuip ya tiene rcn vinculado
     */
    private final String MSG_NUIP_VINCULADO = PropertyGetter.getLanguegeProperty("vinculacion.msg.nuip.vinculado");

    /**
     * Indica si se tiene alerta en la partícula de la cédula en ani.
     */
    private boolean alertaParticula;
    /**
     * Mensaje presentado en el proceso.
     */
    private String mensaje;
    /**
     * Información de rcn asociado a cédula o rcm para vincular.
     */
    private RcnVincularDTO datosRCN;

    /**
     * Login del usuario que realizara la vinculación.
     */
    private final SgrUsuario usuario;
    /**
     * Oficina a la cual esta asociado el usuario que realizara la vinculación.
     */
    private final Oficina oficinaUsuario;

    /**
     * Constructor que recibe el login del usuario y la oficina a la que
     * pertenece.
     *
     * @param usuario datos del usuario que realizara la vincalacion.
     * @param oficinaUsuario oficina a la cual pertenece el usuario.
     */
    public CtrlVinculacionRCN(SgrUsuario usuario, Oficina oficinaUsuario) {
        this.usuario = usuario;
        this.oficinaUsuario = oficinaUsuario;
    }

    /**
     * Realiza la consulta y validación de una cédula de ciudadania para usar en
     * vinculación.
     *
     * @param nuip Nuip a consultar.
     * @return objeto {@code AniVinculacionDTO} con la información encontrada.
     * @throws
     * co.gov.rnec.srcw.dataaccess.dao.exceptions.NonexistentEntityException
     */
    public AniVinculacionDTO consultarNuipVIncular(Long nuip) throws NonexistentEntityException {
        AniVinculacionDTO dto = null;
        JpaGenericController<Ani> daoAni;
        JpaGenericController<Vigencia> daoVigencia;
        ANIGenericController<Particula> daoParticula;

        Ani ani;
        Vigencia vigencia;
        Particula particula;

        Object[] argumentosMensaje;

        try {
            dto = new AniVinculacionDTO();

            daoAni = new JpaGenericController<>(Ani.class);
            ani = daoAni.findKey(nuip);

            if (ani == null) {
                argumentosMensaje = new Object[]{String.valueOf(nuip)};
                throw new NonexistentEntityException(PropertyGetter.getMensajeConParametros(ERROR_NUIP_NO_ENCONTRADO, argumentosMensaje));
            } else {
                if (!VINCULACION_VIGENCIAS_VALIDAS.contains(String.valueOf(ani.getVIGId()))) {
                    daoVigencia = new JpaGenericController<>(Vigencia.class);
                    vigencia = daoVigencia.findKey(ani.getVIGId());

                    argumentosMensaje = new Object[]{vigencia.getVIGDescr()};

                    throw new NonexistentEntityException(PropertyGetter.getMensajeConParametros(ERROR_NUIP_VIGENCIA_NO_VALIDA, argumentosMensaje));
                }

                if (PARTICULA_SIN != ani.getPARId()) {
                    alertaParticula = true;

                    daoParticula = new ANIGenericController<>(Particula.class);
                    particula = daoParticula.find(ani.getPARId());

                    argumentosMensaje = new Object[]{particula.getPARDescr()};
                    mensaje = PropertyGetter.getMensajeConParametros(MSG_NUIP_PARTICULA, argumentosMensaje);
                }

                dto.setAni(ani);

                cargarDatosANI(dto);

                if (dto.getAni().getANISexo() == null || dto.getAni().getANISexo().trim().isEmpty()) {
                    throw new NonexistentEntityException(ERROR_SIN_DATOS_SEXO);
                } else if (dto.getAni().getANIFchNacimiento() == null) {
                    throw new NonexistentEntityException(ERROR_SIN_DATOS_FECHA_NACIMIENTO);
                }
            }
        } finally {
            argumentosMensaje = null;
            particula = null;
            vigencia = null;
            ani = null;
            daoParticula = null;
            daoVigencia = null;
            daoAni = null;
        }

        return dto;
    }

    /**
     * Carga los datos del sexo y lugar de nacimiento registrado en el parametro
     * DTO.
     *
     * @param dto objeto con la información de ani.
     */
    private void cargarDatosANI(AniVinculacionDTO dto) {
        StringBuilder lugarNacimiento = new StringBuilder();

        try {
            dto.setSexo(getSexoDescripcion(dto.getAni().getANISexo()));
            dto.setPais(dto.getAni().getPais() != null ? getPais(dto.getAni().getPais().intValue(), true) : null);
            dto.setDepto(dto.getAni().getDepto() != null ? getDepartamento(dto.getAni().getDepto()) : null);
            dto.setMpio(
                    getMunicipio(
                            dto.getPais() != null ? dto.getPais().getCodPais() : null,
                            dto.getDepto() != null ? dto.getDepto().getCodDepto() : (short) 0,
                            dto.getAni().getMpio() != null ? dto.getAni().getMpio().intValue() : null
                    )
            );
            dto.setCorreg(
                    getCorregimiento(
                            dto.getDepto() != null ? dto.getDepto().getCodDepto() : (short) 0,
                            dto.getMpio() != null ? dto.getMpio().getMpio() : null,
                            dto.getAni().getCorreg() != null ? dto.getAni().getCorreg().intValue() : null,
                            true
                    )
            );

            if (dto.getPais() != null) {
                lugarNacimiento.append(dto.getPais().getDescripcion());
            }

            if (dto.getDepto() != null) {
                lugarNacimiento.append(lugarNacimiento.length() > 0 ? " - " : "").append(dto.getDepto().getDescripcion());
            }

            if (dto.getMpio() != null) {
                lugarNacimiento.append(lugarNacimiento.length() > 0 ? " - " : "").append(dto.getMpio().getDescripcion());
            }

            if (dto.getCorreg() != null) {
                lugarNacimiento.append(lugarNacimiento.length() > 0 ? " - " : "").append(dto.getCorreg().getDescripcion());
            }

            dto.setLugarNacimiento(lugarNacimiento.toString());
        } finally {
            lugarNacimiento = null;
        }
    }

    /**
     * Realiza las siguientes validaciones:
     * <ul>
     * <li>Valida si la cédula ya presenta vinculación con un RCN.</li>
     * <li>Si la cédula no esta vinculada con un RCN, busca un RCN con los NASF
     * de la cédula:
     * <ul>
     * <li>Si no se encuentran registros se retorna no valido para vincular y se
     * prepara mensaje informando de la causa.</li>
     * <li>Si se encuentran registros pero no ninguno tiene estado
     * valido/anomalo valido, se retorna no valido para vincular y se prepara
     * mensaje informando de la causa.</li>
     * <li>Si se encuentran varios registros con estado valido/anomalo valido,
     * se retorna no valido para vincular y se prepara mensaje informando de la
     * causa.</li>
     * <li>Si solo se encuentra un registro con estado valido/anomalo valido, se
     * retorna valido para vincular y se prepara para retornar registro civil
     * encontrado.
     * </ul>
     * </li>
     * </ul>
     *
     * @param dto información de la cédula que se quiere vincular.
     * @return
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public boolean validarVinculacion(AniVinculacionDTO dto) throws WebServiceInvocationException {
        IVniprcnDao vniprcnDao;
        List<SircRCNNip> listaSircRCNNip;
        Object[] argumentosMensaje;
        
        ANIRCNVinculacionDTO dtoVinculado;

        try {
            datosRCN = null;
            vniprcnDao = new VniprcnDao(oficinaUsuario, usuario.getLogin());
            
            dtoVinculado = ConsultarWebServiceVinculacion.consultarVinculacionNuip(dto.getAni().getANINuip());

            //Sebe validar si ya la cédula tiene vinculado un rcn o no.
            //Debe tener datos de serial y fecha de inscripción al consultar la cédula.
            if (dtoVinculado != null 
                    && dtoVinculado.getSerial() != null && !dtoVinculado.getSerial().trim().isEmpty() 
                    && dtoVinculado.getFechaInscripcion() != null ) {
                //Consultar 
                
                listaSircRCNNip = vniprcnDao.validarRegistroExpedidoPorConsultaSeriales(
                        Utilidades.lpad(dtoVinculado.getSerial(), LONGITUD_SERIAL_SIRC, "0"), dtoVinculado.getFechaInscripcion(), null
                );
                
                if (listaSircRCNNip != null) {
                    datosRCN = rcnParser(listaSircRCNNip.get(0));
                    argumentosMensaje = new Object[]{dto.getAni().getANINuip()};
                    mensaje = PropertyGetter.getMensajeConParametros(MSG_NUIP_VINCULADO, argumentosMensaje);
                } else {
                    argumentosMensaje = new Object[]{dto.getAni().getANINuip(), dtoVinculado.getSerial(), dtoVinculado.getFechaInscripcion()};
                    mensaje = PropertyGetter.getMensajeConParametros(ERROR_RCN_VINCULADO_SIN_DATOS, argumentosMensaje);
                }

                return false;
            }

            listaSircRCNNip = vniprcnDao.buscarPorNAFSConsultaSeriales(
                    dto.getAni().getANIApellido1().toUpperCase(),
                    dto.getAni().getANIApellido2() != null ? dto.getAni().getANIApellido2().toUpperCase() : null,
                    dto.getAni().getANINombre1().toUpperCase(),
                    dto.getAni().getANINombre2() != null ? dto.getAni().getANINombre2().toUpperCase() : null,
                    dto.getAni().getANIFchNacimiento(),
                    dto.getAni().getANISexo(),
                    null
            );

            int totalRegistros = 0;

            if (listaSircRCNNip != null && !listaSircRCNNip.isEmpty()) {
                for (SircRCNNip s : listaSircRCNNip) {
                    if (s.getEstado().equalsIgnoreCase(SIRC_ESTADO_VALIDO)
                            || s.getEstado().equalsIgnoreCase(SIRC_ESTADO_ANOMALO_VALIDO)) {
                        ++totalRegistros;

                        if (totalRegistros > 1) {
                            datosRCN = null;
                            break;
                        }

                        datosRCN = rcnParser(s);
                    }
                }
            }

            if (totalRegistros == 0) {
                mensaje = ERROR_RCN_NO_ENCONTRADO;
                return false;
            } else if (totalRegistros > 1) {
                mensaje = ERROR_RCN_MULTIPLES_REGISTROS;
                return false;
            }

            return true;
        } finally {
            dtoVinculado = null;
            argumentosMensaje = null;
            listaSircRCNNip = null;
            vniprcnDao = null;
        }
    }
    
    /**
     * Realiza el envio de la petición de vinculación.
     * 
     * @param ani
     *        información de ani a vincular con el rcn.
     * 
     * @param rcn
     *        información del rcn a vincular con la cédula de ani.
     * 
     * @throws Exception 
     */
    public void vincular(AniVinculacionDTO ani, RcnVincularDTO rcn) throws Exception {
        JpaGenericController<Vinculacion> daoVinculacion;
        JpaGenericController<SgrCatalogo> daoCatalogo;
        
        Vinculacion vinculacion;
        
        long nut = -1;
        boolean reenviar = false;
        String mensaje = null;
        String catalogo = null;
        
        try {
            daoVinculacion = new JpaGenericController<>(Vinculacion.class);
            daoCatalogo = new JpaGenericController<>(SgrCatalogo.class);
            
            vinculacion = new Vinculacion();
            vinculacion.setIdOficina(oficinaUsuario);
            vinculacion.setCiudNuip(ani.getAni().getANINuip());
            vinculacion.setCiudApellido1(ani.getAni().getANIApellido1());
            vinculacion.setCiudApellido2(ani.getAni().getANIApellido2());
            vinculacion.setCiudNombre1(ani.getAni().getANINombre1());
            vinculacion.setCiudNombre2(ani.getAni().getANINombre2());
            vinculacion.setCiudFechaNacimiento(ani.getAni().getANIFchNacimiento());
            vinculacion.setCiudSexo(ani.getAni().getANISexo());
            vinculacion.setCiudPais(ani.getPais() != null ? ani.getPais().getCodPais() : null);
            vinculacion.setCiudDepartamento(ani.getDepto() != null ? ani.getDepto().getCodDepto() : null);
            vinculacion.setCiudMunicipio(ani.getMpio() != null ? ani.getMpio().getMpio() : null);
            vinculacion.setCiudCorregimiento(ani.getCorreg() != null ? ani.getCorreg().getCodCorreg() : null);
            vinculacion.setCiudMunicipioExterior(ani.getMpio().getCodMpio());
            vinculacion.setRcnSerial(rcn.getSerial());
            vinculacion.setRcnFechaInscripcion(rcn.getFechaInscripcion());
            vinculacion.setRcnNIP(rcn.getNip());
            vinculacion.setRcnApellido1(rcn.getApellido1());
            vinculacion.setRcnApellido2(rcn.getApellido2());
            vinculacion.setRcnNombre1(rcn.getNombre1());
            vinculacion.setRcnNombre2(rcn.getNombre2());
            vinculacion.setRcnSexo(rcn.getSexo() != null ? rcn.getSexo() : null);
            vinculacion.setRcnFechaNacimiento(rcn.getFechaNacimiento());
            
            
            try {
                nut = VinculacionWebService.vincularNuip(vinculacion);
                mensaje = "";
            } catch (WebServiceInvocationException ex) {
                mensaje = ex.getMessage();
                LOG.log(Level.SEVERE, null, ex);
            }  catch (Exception ex) {
                mensaje = ex.getMessage();
                LOG.log(Level.SEVERE, null, ex);
                reenviar = true;
            }
            
            if (nut > 0) {
                vinculacion.setNUT(nut);
                catalogo = VINCULACION_ESTADO_ENVIADA;
            } else if (reenviar) {
                catalogo = VINCULACION_ESTADO_ERROR_ENVIO;
            } else {
                catalogo = VINCULACION_ESTADO_ENVIADA_ERROR;
            }
            
            vinculacion.setIdEstado(daoCatalogo.findEntity("SgrCatalogo.findByCodigo", new String[] {"codigo"}, catalogo));
            vinculacion.setEstadoPeticionWS(mensaje);
            vinculacion.setFechaCreacion(new Date());
            vinculacion.setIdUsuarioCreacion(usuario.getId());
            
            daoVinculacion.create(vinculacion);
        } finally {
            catalogo = null;
            mensaje = null;
            vinculacion = null;
            daoCatalogo = null;
            daoVinculacion = null;
        }
    }
    
    /**
     * Busca la descripción del sexo a partir del código suministrado.
     *
     * @param sexo código del sexo a consultar.
     *
     * @return descripción del sexo encontrado, vacio en caso de no existir el
     * código en la tabla de referencia.
     */
    private String getSexoDescripcion(String sexo) {
        if (sexo != null && !sexo.trim().isEmpty()) {
            JpaGenericController<Sexo> daoSexo;
            Sexo s;

            try {
                daoSexo = new JpaGenericController<>(Sexo.class);
                s = daoSexo.find(sexo);
                
                return s != null ? s.getDescripcion().trim() : "";
            } finally {
                daoSexo = null;
            }
        }

        return "";
    }

    /**
     * Crea un objeto {@code RcnVincularDTO} con la información registrada en
     * el parámetro.
     *
     * @param sircRCNNip información registrada en el sistema sirc.
     *
     * @return objeto {@code RcnVincularDTO} con la información registrada en
     * el sistema sirc.
     */
    private RcnVincularDTO rcnParser(SircRCNNip sircRCNNip) {
        datosRCN = new RcnVincularDTO();
        datosRCN.setSerial(sircRCNNip.getSerial());
        datosRCN.setFechaInscripcion(sircRCNNip.getFechaInscripcion());
        datosRCN.setNip(sircRCNNip.getNip());
        datosRCN.setApellido1(sircRCNNip.getApellido1());
        datosRCN.setApellido2(sircRCNNip.getApellido2());
        datosRCN.setNombre1(sircRCNNip.getNombre1());
        datosRCN.setNombre2(sircRCNNip.getNombre2());
        datosRCN.setFechaNacimiento(sircRCNNip.getFechaNacimiento());
        datosRCN.setSexo(getSexoDescripcion(sircRCNNip.getSexo()));
        datosRCN.setLugarNacimiento(
                getLugarNacimiento(
                        sircRCNNip.getPaisNacimiento(),
                        sircRCNNip.getDeptoNacimiento(),
                        sircRCNNip.getMpioNacimiento(),
                        sircRCNNip.getCorregNacimiento()
                )
        );
        
        return datosRCN;
    }

    /**
     * Construye la descripción del lugar de nacimiento.
     *
     * @param paisNacimiento código del país a consultar.
     *
     * @param deptoNacimiento código del departamento a consultar.
     *
     * @param mpioNacimiento código del municipio a consultar.
     *
     * @param corregNacimiento código del corregimiento a consultar.
     *
     * @return descripción del lugar de nacimiento.
     */
    private String getLugarNacimiento(Integer paisNacimiento, Short deptoNacimiento, Integer mpioNacimiento, Integer corregNacimiento) {
        StringBuilder lugarNacimiento = new StringBuilder();

        Pais pais;
        Depto depto;
        Mpio mpio;
        Correg correg;

        try {
            pais = getPais(paisNacimiento, false);

            if (pais != null) {
                lugarNacimiento.append(pais.getDescripcion());
            }

            depto = getDepartamento(deptoNacimiento);

            if (depto != null) {
                lugarNacimiento.append(lugarNacimiento.length() > 0 ? " - " : "").append(depto.getDescripcion());
            }

            mpio = getMunicipio(paisNacimiento, deptoNacimiento, mpioNacimiento);

            if (mpio != null) {
                lugarNacimiento.append(lugarNacimiento.length() > 0 ? " - " : "").append(mpio.getDescripcion());
            }

            correg = getCorregimiento(
                    deptoNacimiento != null ? deptoNacimiento : (short) 0,
                    mpioNacimiento,
                    corregNacimiento,
                    false
            );

            if (correg != null) {
                lugarNacimiento.append(lugarNacimiento.length() > 0 ? " - " : "").append(correg.getDescripcion());
            }

            return lugarNacimiento.toString();
        } finally {
            pais = null;
            depto = null;
            mpio = null;
            correg = null;
        }
    }

    /**
     * Busca el la información del país asociado al código suministrado.
     *
     * @param pais código del páis a consultar.
     *
     * @param datosAni indica si la consulta se realiza con información de ani.
     *
     * @return ojbeto {@code Pais} con la información encontrada.
     */
    private Pais getPais(Integer pais, boolean datosAni) {
        if (pais != null & pais > 0) {
            JpaGenericController<Pais> dao = new JpaGenericController<>(Pais.class);
            try {
                if (datosAni) {
                    return dao.findEntity("Pais.findByCodAni", new String[] {"codAni"}, pais);
                } else {
                    return dao.find(pais);
                }
            } finally {
                dao = null;
            }
        }
        return null;
    }

    /**
     * Busca el la información del departamento asociado al código suministrado.
     *
     * @param departamento código del departamento a consultar.
     *
     * @return ojbeto {@code Depto} con la información encontrada.
     */
    private Depto getDepartamento(Short departamento) {
        if (departamento != null & departamento > 0) {
            JpaGenericController<Depto> dao = new JpaGenericController<>(Depto.class);
            try {
                return dao.find(departamento);
            } finally {
                dao = null;
            }
        }
        return null;
    }

    /**
     * Busca el la información del municipio asociado a los códigos
     * suministrados.
     *
     * @param pais código del páis a consultar.
     *
     * @param departamento código del departamento a consultar.
     *
     * @param municipio código del municipio a consultar.
     *
     * @return ojbeto {@code Mpio} con la información encontrada.
     */
    private Mpio getMunicipio(Integer pais, Short departamento, Integer municipio) {
        if (pais != null && municipio != null & municipio > 0) {
            JpaGenericController<Mpio> dao = new JpaGenericController<>(Mpio.class);

            try {
                if (String.valueOf(municipio).length() > 3) {
                    return dao.find(municipio);
                } else {
                    return dao.find(
                            "Mpio.findByPaisMpioDepto",
                            new String[]{"pais", "depto", "mpio"},
                            pais,
                            departamento != null ? departamento : (short) 0,
                            municipio
                    );
                }
            } finally {
                dao = null;
            }
        }
        return null;
    }

    /**
     * Busca el la información del corregimiento asociado a los códigos
     * suministrados.
     *
     * @param departamento código del departamento a consultar.
     *
     * @param municipio código del municipio a consultar.
     *
     * @param corregimiento código del corregimiento a consultar.
     *
     * @param datosAni indica si la consulta se realiza con información de ani.
     *
     * @return ojbeto {@code Mpio} con la información encontrada.
     */
    private Correg getCorregimiento(Short departamento, Integer municipio, Integer corregimiento, boolean datosAni) {
        if (departamento != null && municipio != null && corregimiento != null && corregimiento > 0) {
            JpaGenericController<Correg> dao = new JpaGenericController<>(Correg.class);
            String codCorreg;

            try {
                if (datosAni) {
                    codCorreg = Utilidades.lpad(String.valueOf(municipio), 3, "0");

                    return dao.findEntity(
                            "Correg.findByIdDeptoMpioAni",
                            new String[]{"depto", "mpio", "codCorregAni"},
                            departamento,
                            municipio,
                            codCorreg
                    );
                } else {
                    return dao.findEntity(
                            "Correg.findByIdDeptoMpioCorreg",
                            new String[]{"depto", "mpio", "codCorreg"},
                            departamento,
                            municipio,
                            corregimiento
                    );
                }
            } finally {
                codCorreg = null;
                dao = null;
            }
        }
        return null;
    }

    public boolean isAlertaParticula() {
        return alertaParticula;
    }

    public String getMensaje() {
        return mensaje;
    }

    public RcnVincularDTO getDatosRCN() {
        return datosRCN;
    }
}
