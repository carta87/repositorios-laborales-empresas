package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.automotor.jpa.repository.AutomotorRepository;
import co.gov.runt.rna.carga.automotor.jpa.repository.RaCercumvehFinalRepository;
import co.gov.runt.rna.carga.automotor.jpa.repository.SmRaCercumreqRepository;
import co.gov.runt.rna.carga.automotor.jpa.repository.SmRaCercumvehRepository;
import co.gov.runt.rna.carga.entidades.jpa.entity.*;
import co.gov.runt.rna.carga.pmvc.dto.*;
import co.gov.runt.rna.carga.pmvc.enums.TecnologiasLimpiasEnum;
import co.gov.runt.rna.carga.pmvc.jpa.repository.*;
import co.gov.runt.rna.carga.pmvc.library.dto.SolicitudModernizacionCargaDTO;
import co.gov.runt.rna.carga.pmvc.library.dto.SubTipoProcesoDTO;
import co.gov.runt.rna.carga.pmvc.library.dto.TramiteCiudadanoPmvcDTO;
import co.gov.runt.rna.carga.pmvc.library.jpa.repository.SolicitudModernizacionRepository;
import co.gov.runt.rna.carga.pmvc.service.ITramiteCiudadanoService;
import co.gov.runt.rna.carga.pmvc.utilities.ConstantesPmvc;
import co.gov.runt.rna.carga.utilidades.jpa.repository.LiquidacionCiudadanoRepository;
import co.gov.runt.rna.carga.utilidades.jpa.repository.SolicitudReconocimientoRepository;
import co.gov.runt.rna.carga.utilidades.service.IComConstanteService;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.utilities.FechaUtilidad;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Clase que implementa las funcionalidades de la interfaz ITramiteCiudadanoService
 *
 * @author David Pinillos
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TramiteCiudadanoService implements ITramiteCiudadanoService {

  private final AutomotorRepository automotorRepository;
  private final IComConstanteService comConstanteService;
  private final SmRaCercumvehRepository smRaCercumvehRepository;
  private final SmRaCercumreqRepository smRaCercumreqRepository;
  private final PostulacionCreiRepository postulacionCreiRepository;
  private final RaCercumvehFinalRepository raCercumvehFinalRepository;
  private final TarifaTipoProcesoRepository tarifaTipoProcesoRepository;
  private final LiquidacionProcesoRepository liquidacionProcesoRepository;
  private final LiquidacionCiudadanoRepository liquidacionCiudadanoRepository;
  private final SolicitudModernizacionRepository solicitudModernizacionRepository;
  private final SolicitudReconocimientoRepository solicitudReconocimientoRepository;

  @Override
  public List<TramiteCiudadanoPmvcDTO> obtenerSolicitudesModernizacion(
      Long idPersona, FiltroTramitesDTO filtroTramites) {
    List<TramiteCiudadanoPmvcDTO> listadoTramites = new ArrayList<>();
    List<SolicitudModernizacionEntity> listaSolicitudModernizacion;
    AutomotorEntity automotorHQ = null;
    boolean validarRegistroIncentivo = false;

    listaSolicitudModernizacion =
        solicitudModernizacionRepository.consultarSolicitud(
            idPersona,
            filtroTramites.getIdSolicitud(),
            filtroTramites.getPlaca() != null ?filtroTramites.getPlaca().trim() : null,
            filtroTramites.getTipoProceso(),
            filtroTramites.getSubTipoProceso());

    List<SolicitudModernizacionEntity> listaSolPMVCAux =
        validarListaSolPMVCRegIni(listaSolicitudModernizacion);

    if (!listaSolPMVCAux.isEmpty()) {
      listaSolicitudModernizacion = listaSolPMVCAux;
    }
    if (listaSolicitudModernizacion != null && !listaSolicitudModernizacion.isEmpty()) {
      for (SolicitudModernizacionEntity solicitudProcesoCiudadano : listaSolicitudModernizacion) {
        boolean verRegistroInicial = false;
        validarRegistroIncentivo = false;
        // Se agregan los datos de la solicitud al tramite
        TramiteCiudadanoPmvcDTO solicitud =
            poblarDatosTramiteDTO(solicitudProcesoCiudadano.getSolicitudProcesoCiudadano());
        solicitud.setSolicitudModernizacion(convertirSolicitudCarga(solicitudProcesoCiudadano));
        solicitud.setVerRegistroIncentivo(false);

        Long tipoTramite = solicitud.getSolicitudModernizacion().getIdTipoModernizacion();
        Long tipoProceso = solicitud.getIdTipoProceso();
        Integer estado = solicitud.getSolicitudModernizacion().getIdEstado();

        List<SmRaCercumreqEntity> certCumpReqList =
            smRaCercumreqRepository.getByIdModernizacion(
                String.valueOf(solicitudProcesoCiudadano.getSmodercargId()));
        for (SmRaCercumreqEntity certificado : certCumpReqList) {
          automotorHQ = automotorRepository.buscarPorIdAutomotor(certificado.getVehAutomotor());
        }
        verRegistroInicial =
            isVerRegistroInicial(
                solicitudProcesoCiudadano, tipoProceso, estado, tipoTramite, verRegistroInicial);

        validarRegistroIncentivo =
            isValidarRegistroIncentivo(
                solicitudProcesoCiudadano,
                tipoProceso,
                tipoTramite,
                estado,
                validarRegistroIncentivo,
                automotorHQ);

        if (validarRegistroIncentivo) {
          // Cuando un ciudadano ya haya realizado el registro de incentivo satisfactoriamente para
          // esa solicitud, no le debe volver aparecer esta opción.
          Integer registros = solicitudReconocimientoRepository.consultarRegistro(
                  solicitudProcesoCiudadano.getSolicitudProcesoCiudadano().getId());
          solicitud.setVerRegistroIncentivo(registros == 0);
        }

        solicitud.setVerRegistroIncial(verRegistroInicial);
        // Raùl Triviño: Asignación de bandera para tecnologías limpias
        solicitud.setTecnologiasLimpias(
            solicitudProcesoCiudadano.getTecnologiasLimpias() != null
                && solicitudProcesoCiudadano
                    .getTecnologiasLimpias()
                    .equals(TecnologiasLimpiasEnum.TIENE_TECNOLOGIAS_LIMPIAS.getValor()));
        // End Raùl Triviño
        listadoTramites.add(solicitud);
      }
    }
    return listadoTramites;
  }

  private boolean isVerRegistroInicial(
      // Solamente aplica para solicitudes de modernización (tipoProceso = 10) que se encuentren
      // en estado APROBADA (estado = 12)
      // de tipo Desintegración física total con fines de reposición y reconocimiento económico
      // (TipoTramite = 2)
      // Desintegración física total con fines de reposición  (TipoTramite = 4)
      // Desintegración física por destrucción total o pérdida total  accidente transito fines de
      // reposición  (TipoTramite = 5)
      // Desintegración física destrucción total o perdida caso fortuito o fuerza mayor fines de
      // reposición   (TipoTramite = 6)
      // y siempre y cuando la placa asociada a la solicitud tenga la matrícula inicial cancelada.
      // (Estado vehiculo = cancelado)

      SolicitudModernizacionEntity solicitudProcesoCiudadano,
      Long tipoProceso,
      Integer estado,
      Long tipoTramite,
      boolean verRegistroInicial) {
    if (tipoProceso == 10L
        && ("CANCELADO".equals(solicitudProcesoCiudadano.getAutomotor().getEstado()))) {
      if (estado == 12
          && (tipoTramite == 2L
              || tipoTramite == 4L
              || tipoTramite == 5L
              || tipoTramite == 6
              || tipoTramite == 10)) {
        verRegistroInicial =
            !tieneRegistroInicial(solicitudProcesoCiudadano.getAutomotor().getNroRegistro());
      } else if (estado == 4 && tipoTramite == 2L) {
        verRegistroInicial = isVerRegistroInicial(solicitudProcesoCiudadano);
      }
    }
    return verRegistroInicial;
  }

  private boolean isVerRegistroInicial(SolicitudModernizacionEntity solicitudProcesoCiudadano) {
    //validar si es registro inicial
    boolean verRegistroInicial;
    verRegistroInicial =
        !tieneRegistroInicial(solicitudProcesoCiudadano.getAutomotor().getNroRegistro());
    return verRegistroInicial;
  }

  private static boolean isValidarRegistroIncentivo(
      SolicitudModernizacionEntity solicitudProcesoCiudadano,
      Long tipoProceso,
      Long tipoTramite,
      Integer estado,
      boolean validarRegistroIncentivo,
      AutomotorEntity automotorHQ) {

    // Raùl Triviño: Mantis 826: Se ajusta para que el incentivo se evalue si tiene aplica
    // cuando el tipo de modernización (tipoProceso == 10)
    //              es Reconocimiento económico con RTM y SOAT o Reconocimiento económico sin
    // RTM y SOAT (TipoTremite 1 o 3)
    //              y su estado es APROBADA (Estado = 12)
    //              o cuando el tipo de modernización es Desintegración física total
    // (TipoTramite = 2)
    //              fines de reposición y reconocimiento económico y su estado es REGISTRO
    // INICIAL (Estado = 10)
    // Ajustes min Fase II: y cuando la placa asociada a la solicitud tenga la matrícula inicial
    // cancelada, (Estado vehiculo = cancelado)
    //                      y cuando la placa del vehículo nuevo asociada a la solicitud de
    // modernización ya se encuentre matriculada,
    //                      es decir en estado ACTIVO. (Buscar en   RUNTPROD.RA_CERCUNREQ y
    // obtener el vehiculo asociado, el estado debe ser Activo)

    if (tipoProceso == 10L) {
      if ((tipoTramite == 1L || tipoTramite == 3L) && estado == 12) {
        validarRegistroIncentivo = true;
      } else {
        validarRegistroIncentivo =
            validarTramiteTipo2(
                solicitudProcesoCiudadano,
                tipoTramite,
                estado,
                validarRegistroIncentivo,
                automotorHQ);
      }
    }
    return validarRegistroIncentivo;
  }

  private static boolean validarTramiteTipo2(
      SolicitudModernizacionEntity solicitudProcesoCiudadano,
      Long tipoTramite,
      Integer estado,
      boolean validarRegistroIncentivo,
      AutomotorEntity automotorHQ) {

    if (tipoTramite == 2L
        && estado == 10
        && "CANCELADO".equals(solicitudProcesoCiudadano.getAutomotor().getEstado())
        && automotorHQ != null
        && automotorHQ.getEstado() != null
        && "ACTIVO".equals(automotorHQ.getEstado())) {
      validarRegistroIncentivo = true;
    }

    return validarRegistroIncentivo;
  }

  private List<SolicitudModernizacionEntity> validarListaSolPMVCRegIni(
      List<SolicitudModernizacionEntity> listaSolicitudModernizacion) {
    //validar si una de las solicitudes ya posee un registro en la tabla SM_RA_CERCUMREQ
    //para que quede al inicio de la lista, esto debido al ajuste realizado para el
    // cambio de estado de una solicitud de ASOCIADO a REGISTRO INICIAL.
    List<SolicitudModernizacionEntity> listaSolPMVCAux = new ArrayList<>();
    if (listaSolicitudModernizacion != null && !listaSolicitudModernizacion.isEmpty()) {
      for (SolicitudModernizacionEntity solicitudPMVC : listaSolicitudModernizacion) {
        List<SmRaCercumreqEntity> certCumpReqList =
            smRaCercumreqRepository.getByIdModernizacion(
                solicitudPMVC.getSmodercargId().toString());
        if (certCumpReqList != null && !certCumpReqList.isEmpty()) {
          listaSolPMVCAux.add(0, solicitudPMVC);
        } else {
          listaSolPMVCAux.add(solicitudPMVC);
        }
      }
    }
    return listaSolPMVCAux;
  }

  private TramiteCiudadanoPmvcDTO poblarDatosTramiteDTO(
      final SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano) {
    //ermite poblar los datos del tramite con los datos de la información
    // de la solicitud del Ciudadano

    PostulacionCreiEntity postulacionCrei;
    LiquidacionCiudadanoEntity liquidacionCiudadano;
    // Se agregan los datos de la solicitud, al trámite
    TramiteCiudadanoPmvcDTO tramiteCiudadanoDTO = getTramiteCiudadanoDTO(solicitudProcesoCiudadano);

    // si es una solicitud crei, se valida que exista una solicitud CREI, si existe, se valida que
    // no tenga un vehiculo nuevo asociado
    if (solicitudProcesoCiudadano.getTipoProceso() != null
        && "SC".equals(solicitudProcesoCiudadano.getTipoProceso().getCodigo())) {
      postulacionCrei =
          postulacionCreiRepository.findByPostucreiIdentific(solicitudProcesoCiudadano.getId());
      if (postulacionCrei != null
          && postulacionCrei.getAutomotorNuevo() == null
          && ("AP".equals(postulacionCrei.getPostucreiEstsolcreiId().getEstsolcreiCodigo()))) {
        tramiteCiudadanoDTO.setProcesoCrei(true);
      }
    }
    // Bandera depago
    Integer bandera = solicitudProcesoCiudadano.getTipoProceso().getRequierePago();
    // solicitudProcesoCiudadano.getSolprociudReqPago()
    liquidacionCiudadano =
        liquidacionCiudadanoRepository.buscarPorIdSolicitudProcesoCiudadano(
            solicitudProcesoCiudadano.getId());
    // Se solicitud requiere pago y bandera abajo, se anula el pago
    if (solicitudProcesoCiudadano.getRequierePago() == 1) {
      if (liquidacionCiudadano != null) {
        // Si la solicitud requiere pago y bandera arriba
        TramiteCiudadanoPmvcDTO tramiteCiudadanoDTOAuxDos =
            laSolicitudRequierePagoYBanderaArriba(
                bandera, liquidacionCiudadano, solicitudProcesoCiudadano);
        tramiteCiudadanoDTOAuxDos.setReqpago(tramiteCiudadanoDTOAuxDos.isReqpago());
        tramiteCiudadanoDTOAuxDos.setPagado(tramiteCiudadanoDTOAuxDos.isPagado());
        tramiteCiudadanoDTOAuxDos.setEstadoPago(tramiteCiudadanoDTOAuxDos.getEstadoPago());
      } else {
        tramiteCiudadanoDTO.setReqpago(true);
        tramiteCiudadanoDTO.setEstadoPago("NO REGISTRA");
        tramiteCiudadanoDTO.setNumlq(ConstantesPmvc.NOAPLICA);
        tramiteCiudadanoDTO.setPagado(true);
      }
    } else if (solicitudProcesoCiudadano.getTipoProceso().getId() != 4L
        && solicitudProcesoCiudadano.getTipoProceso().getId() != 10L
        && solicitudProcesoCiudadano.getTipoProceso().getId() != 12L
        && solicitudProcesoCiudadano.getTipoProceso().getId() != 13L
        && solicitudProcesoCiudadano.getTipoProceso().getId() != 14L
        && solicitudProcesoCiudadano.getTipoProceso().getId() != 15L) {
      // Si la solicitud se creo con la bandera abajo, no se valida pago
      tramiteCiudadanoDTO.setReqpago(false);
      tramiteCiudadanoDTO.setEstadoPago(ConstantesPmvc.NOAPLICA);
      tramiteCiudadanoDTO.setNumlq(ConstantesPmvc.NOAPLICA);
      tramiteCiudadanoDTO.setPagado(true);
      anularLiquidacionEnCasoDeTener(liquidacionCiudadano);
    }
    if (null != solicitudProcesoCiudadano.getSubTipoProceso()) {
      SubTipoProcesoDTO tipoModernizacion = getSubTipoProcesoDTO(solicitudProcesoCiudadano);
      tramiteCiudadanoDTO.setTipoModernizacion(tipoModernizacion);
    }
    // Se retorna la información del trámite
    return tramiteCiudadanoDTO;
  }

  private SolicitudModernizacionCargaDTO convertirSolicitudCarga(
      SolicitudModernizacionEntity solicitud) {
    SolicitudModernizacionCargaDTO solicitudDTO = new SolicitudModernizacionCargaDTO();
    solicitudDTO.setIdSolicitud(solicitud.getSolicitudProcesoCiudadano().getId());
    solicitudDTO.setIdEstado(solicitud.getEstadoModernizacion().getEstadoId());
    if (solicitud
            .getEstadoModernizacion()
            .getEstadoId()
            .compareTo(ConstantesPmvc.CODIGO_DISPONIBILIDAD_EXISTENTE)
        == 0) {
      solicitudDTO.setDisponibilidadExistente(true);
    }

    solicitudDTO.setFecha(FechaUtilidad.convertirDateToString(solicitud.getSmodercargFecha()));
    if (null != solicitud.getSolicitudProcesoCiudadano().getSubTipoProceso()) {
      solicitudDTO.setIdTipoModernizacion(
          solicitud.getSolicitudProcesoCiudadano().getSubTipoProceso().getId());
      solicitudDTO.setNombreTipoModernizacion(
          solicitud.getSolicitudProcesoCiudadano().getSubTipoProceso().getNombre());
    }
    solicitudDTO.setNombreEstado(solicitud.getEstadoModernizacion().getEstadoNombre());
    return solicitudDTO;
  }

  private TramiteCiudadanoPmvcDTO laSolicitudRequierePagoYBanderaArriba(
      Integer bandera,
      LiquidacionCiudadanoEntity liquidacionCiudadano,
      SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano) {
    // Si la solicitud requiere pago y bandera arriba
    TramiteCiudadanoPmvcDTO tramiteCiudadanoAuxInternoDos = new TramiteCiudadanoPmvcDTO();
    if (bandera == 1) {
      tramiteCiudadanoAuxInternoDos.setReqpago(true);
      boolean pagadoPse = false;
      // valida que el pago se halla realizado por PSE
      if (!liquidacionCiudadano.getTransaccionesPse().isEmpty()) {
        tramiteCiudadanoAuxInternoDos.setPagado(true);
        tramiteCiudadanoAuxInternoDos.setEstadoPago("PAGADO");
        pagadoPse = true;
      }
      if (!pagadoPse) {
        TramiteCiudadanoPmvcDTO tramiteCiudadanoDTOAux =
            validarLiquidacionAnulada(liquidacionCiudadano, solicitudProcesoCiudadano);
        tramiteCiudadanoAuxInternoDos.setNumlq(tramiteCiudadanoDTOAux.getNumlq());
        tramiteCiudadanoAuxInternoDos.setEstadoPago(tramiteCiudadanoDTOAux.getEstadoPago());
        tramiteCiudadanoAuxInternoDos.setPagado(tramiteCiudadanoDTOAux.isPagado());
      }
    } else {
      // Si la solicitud requiere pago y bandera abajo se anula liquidación
      tramiteCiudadanoAuxInternoDos.setReqpago(false);
      if (liquidacionCiudadano.getLiquidacionProcesoHQ() != null
          && liquidacionCiudadano
              .getLiquidacionProcesoHQ()
              .getEstado()
              .equals(ConstantesPmvc.EMITIDO)) {
        liquidacionCiudadano.getLiquidacionProcesoHQ().setEstado(ConstantesPmvc.ANULADO);
        liquidacionProcesoRepository.save(liquidacionCiudadano.getLiquidacionProcesoHQ());
        tramiteCiudadanoAuxInternoDos.setPagado(true);
      }
    }
    return tramiteCiudadanoAuxInternoDos;
  }

  private TramiteCiudadanoPmvcDTO validarLiquidacionAnulada(
      LiquidacionCiudadanoEntity liquidacionCiudadano,
      SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano) {
    // Se valida que la liquidación no ese anulada
    TramiteCiudadanoPmvcDTO tramiteCiudadanoAuxInterno = new TramiteCiudadanoPmvcDTO();
    if (liquidacionCiudadano.getLiquidacionProcesoHQ() != null
        && liquidacionCiudadano.getLiquidacionProcesoHQ().getEstado().equals("PAGADO")) {
      tramiteCiudadanoAuxInterno.setNumlq(
          String.valueOf(liquidacionCiudadano.getLiquidacionProcesoHQ().getId()));
      tramiteCiudadanoAuxInterno.setEstadoPago(
          liquidacionCiudadano.getLiquidacionProcesoHQ().getEstado());
      tramiteCiudadanoAuxInterno.setPagado(true);
    } else {
      // Si Solcitud requiere pago y bandera pago arriba, se valida el pago, si esta
      // anulado, se crea una nueva liquidación
      if (liquidacionCiudadano.getLiquidacionProcesoHQ() != null
          && liquidacionCiudadano
              .getLiquidacionProcesoHQ()
              .getEstado()
              .equals(ConstantesPmvc.ANULADO)) {

        Date fechaVigenciaPago;
        ComConstanteEntity constante = new ComConstanteEntity();
        Date fechaSistema = new Date();
        BigDecimal valorTipoProceso;

        tramiteCiudadanoAuxInterno.setPagado(false);
        // Se crea una nueva liquidación
        try {
          constante =
              comConstanteService.consultarConstante(
                  ConstantesPmvc.GRUPO_CIUDADANO, ConstantesPmvc.CONSTANTE_VIGENCIA_PAGO);
          // Resto del código aquí
        } catch (ElementoNoEncontradoException e) {
          // Manejar la excepción según tus necesidades
          e.printStackTrace();
        }
        fechaVigenciaPago =
            FechaUtilidad.sumarDiasAFecha(fechaSistema, Integer.parseInt(constante.getValor()));
        valorTipoProceso =
            tarifaTipoProcesoRepository.consultarTarifaTipoProceso(
                solicitudProcesoCiudadano.getTipoProceso().getTipoProcesoHQ().getId());

        // Se crea la liquidacion
        LiquidacionProcesoHQEntity liquidacionProcesoHQ = new LiquidacionProcesoHQEntity();
        liquidacionProcesoHQ.setEstado(ConstantesPmvc.EMITIDO);
        liquidacionProcesoHQ.setFechaRegistro(fechaSistema);
        liquidacionProcesoHQ.setFechaVigenciaPago(fechaVigenciaPago);
        liquidacionProcesoHQ.setTipoProcesoHQ(
            solicitudProcesoCiudadano.getTipoProceso().getTipoProcesoHQ().getId());
        liquidacionProcesoHQ.setCantidad(1);
        liquidacionProcesoHQ.setValor(valorTipoProceso);

        liquidacionProcesoHQ.setTipoDocSolcitante(
            solicitudProcesoCiudadano.getPersonaCrei().getTipoDoc());
        liquidacionProcesoHQ.setNumDocSolicitante(
            solicitudProcesoCiudadano.getPersonaCrei().getNumeroDoc());
        liquidacionProcesoRepository.save(liquidacionProcesoHQ);
        liquidacionProcesoHQ.setCodigoBarras("Por generar");

        // Se guarda el registro de la liquidacin en la tabla del sistema
        liquidacionCiudadano = new LiquidacionCiudadanoEntity();
        liquidacionCiudadano.setLiquidacionProcesoHQ(liquidacionProcesoHQ);
        liquidacionCiudadano.setLqprocesosEstado(ConstantesPmvc.PAGO_PENDIENTE);
        liquidacionCiudadano.setLqprocesosVigenpago(fechaVigenciaPago);
        liquidacionCiudadano.setLqprocesosFechreg(fechaSistema);
        liquidacionCiudadano.setLqprocesosValorunt(valorTipoProceso);
        liquidacionCiudadano.setSolicitudProcesoCiudadano(solicitudProcesoCiudadano);
        liquidacionCiudadanoRepository.save(liquidacionCiudadano);

        // Creacion de los codigos de barras

        if (liquidacionCiudadano.getLiquidacionProcesoHQ() != null) {
          String codigobarras = "Codigo de Prueba";
          liquidacionCiudadano.getLiquidacionProcesoHQ().setCodigoBarras(codigobarras);
          liquidacionProcesoRepository.save(liquidacionCiudadano.getLiquidacionProcesoHQ());
        }
        tramiteCiudadanoAuxInterno.setNumlq(
            String.valueOf(liquidacionCiudadano.getLiquidacionProcesoHQ().getId()));
        tramiteCiudadanoAuxInterno.setEstadoPago(
            liquidacionCiudadano.getLiquidacionProcesoHQ().getEstado());
      } else {
        tramiteCiudadanoAuxInterno.setPagado(false);
        tramiteCiudadanoAuxInterno.setEstadoPago(
            liquidacionCiudadano.getLiquidacionProcesoHQ().getEstado());
        tramiteCiudadanoAuxInterno.setNumlq(
            String.valueOf(liquidacionCiudadano.getLiquidacionProcesoHQ().getId()));
      }
    }
    return tramiteCiudadanoAuxInterno;
  }

  private void anularLiquidacionEnCasoDeTener(LiquidacionCiudadanoEntity liquidacionCiudadano) {
    // Se anula la liquidación actual en caso de tenerla
    if (liquidacionCiudadano != null
        && (liquidacionCiudadano.getLiquidacionProcesoHQ() != null
            && liquidacionCiudadano
                .getLiquidacionProcesoHQ()
                .getEstado()
                .equals(ConstantesPmvc.EMITIDO))) {
      liquidacionCiudadano.getLiquidacionProcesoHQ().setEstado(ConstantesPmvc.ANULADO);
      liquidacionProcesoRepository.save(liquidacionCiudadano.getLiquidacionProcesoHQ());
    }
  }

  private boolean tieneRegistroInicial(Long idvehiculo) {
    // Validar si una solicitud ya tiene registro inicial
    boolean validoCer = false;
    boolean validoCerFinal = false;

    List<SmRaCercumvehEntity> listaTieneCer = smRaCercumvehRepository.buscarCertificado(idvehiculo);
    List<RaCercumvehFinalEntity> listaTieneCerFinal =
        raCercumvehFinalRepository.buscarCertificado(idvehiculo);

    if (listaTieneCer != null && !listaTieneCer.isEmpty()) {
      validoCer = true;
    }

    if (listaTieneCerFinal != null && !listaTieneCerFinal.isEmpty()) {
      validoCerFinal = true;
    }

    return validoCer || validoCerFinal;
  }

  private static TramiteCiudadanoPmvcDTO getTramiteCiudadanoDTO(
      SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano) {
    //retorna un TramiteCiudadanoDTO a partir de la solicitudProcesoCiudadano
    String fechaSolicitud;
    TramiteCiudadanoPmvcDTO tramiteCiudadanoDTO = new TramiteCiudadanoPmvcDTO();
    fechaSolicitud =
        FechaUtilidad.convertirDateToString(solicitudProcesoCiudadano.getFechaRegistro());
    tramiteCiudadanoDTO.setEstadoSolicitud(solicitudProcesoCiudadano.getEstado());
    tramiteCiudadanoDTO.setFechaSolicitud(fechaSolicitud);
    tramiteCiudadanoDTO.setIdTipoProceso(solicitudProcesoCiudadano.getTipoProceso().getId());
    tramiteCiudadanoDTO.setCodTipoProceso(solicitudProcesoCiudadano.getTipoProceso().getCodigo());
    tramiteCiudadanoDTO.setTipoProceso(solicitudProcesoCiudadano.getTipoProceso().getNombre());
    tramiteCiudadanoDTO.setIdSolicitud(solicitudProcesoCiudadano.getId());
    tramiteCiudadanoDTO.setPlaca(solicitudProcesoCiudadano.getPlaca());
    return tramiteCiudadanoDTO;
  }

  private static SubTipoProcesoDTO getSubTipoProcesoDTO(
      SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano) {
    //retorna un SubTipoProcesoDTO a partir de la solicitudProcesoCiudadano
    SubTipoProcesoDTO tipoModernizacion = new SubTipoProcesoDTO();
    tipoModernizacion.setId(
        solicitudProcesoCiudadano.getSubTipoProceso().getId() == null
            ? null
            : solicitudProcesoCiudadano.getSubTipoProceso().getId().intValue());
    tipoModernizacion.setCodigo(
        solicitudProcesoCiudadano.getSubTipoProceso().getCodigo() == null
            ? null
            : solicitudProcesoCiudadano.getSubTipoProceso().getCodigo());
    tipoModernizacion.setNombre(
        solicitudProcesoCiudadano.getSubTipoProceso().getNombre() == null
            ? null
            : solicitudProcesoCiudadano.getSubTipoProceso().getNombre());
    return tipoModernizacion;
  }
}
