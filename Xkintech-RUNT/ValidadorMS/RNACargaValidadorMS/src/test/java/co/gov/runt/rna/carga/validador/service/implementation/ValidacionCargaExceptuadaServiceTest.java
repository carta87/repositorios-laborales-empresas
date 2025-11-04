package co.gov.runt.rna.carga.validador.service.implementation;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

import co.gov.runt.rna.carga.automotor.dto.api.Automotor;
import co.gov.runt.rna.carga.automotor.dto.fth.ConsultarFTHIContemsOut;
import co.gov.runt.rna.carga.automotor.dto.fth.ConsultarFTHOut;
import co.gov.runt.rna.carga.automotor.dto.fth.FTH;
import co.gov.runt.rna.carga.automotor.dto.fth.ItemFTH;
import co.gov.runt.rna.carga.automotor.dto.infotecnica.ConsultarInfoTecnicaOut;
import co.gov.runt.rna.carga.automotor.jpa.repository.AutomotorRepository;
import co.gov.runt.rna.carga.automotor.service.IAutomotorService;
import co.gov.runt.rna.carga.automotor.service.implementation.FthService;
import co.gov.runt.rna.carga.automotor.service.implementation.InfoTecnicaAutomService;
import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.ParametroClaveEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudProcesoCiudadanoEntity;
import co.gov.runt.rna.carga.utilidades.jpa.repository.ParametroClaveRepository;
import co.gov.runt.rna.carga.utilidades.service.ICertificadoDesintFisicaService;
import co.gov.runt.rna.carga.utilidades.service.IComConstanteService;
import co.gov.runt.rna.carga.utilidades.service.ILogValidacionService;
import co.gov.runt.rna.carga.utilidades.service.ISolicitudCiudadanoService;
import co.gov.runt.rna.carga.validador.jpa.repository.AutomotorNativoRepository;
import co.gov.runt.rna.carga.validador.jpa.repository.ValCargaExceptuadaRepository;
import co.gov.runt.rna.carga.validador.utilities.ConstantesValidador;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import co.gov.runt.utilidades.utilities.UtilidadesJson;
import com.fasterxml.jackson.core.type.TypeReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@Slf4j
@ExtendWith(MockitoExtension.class)
class ValidacionCargaExceptuadaServiceTest {

  @InjectMocks private ValidacionCargaExceptuadaService validacionCargaExceptuadaService;
  @Mock private ISolicitudCiudadanoService iSolicitudCiudadanoService;
  @Mock private ValCargaExceptuadaRepository valCargaExceptuadaRepository;
  @Mock private ILogValidacionService iLogValidacionService;
  @Mock private IAutomotorService iAutomotorService;
  @Mock private ParametroClaveRepository parametroSistemaRepository;
  @Mock private IComConstanteService comConstanteService;
  @Mock private FthService fthService;
  @Mock private InfoTecnicaAutomService infoTecnicaAutomService;
  @Mock private ICertificadoDesintFisicaService certificadoDesintFisicaService;
  @Mock private AutomotorRepository automotorRepository;
  @Mock private AutomotorNativoRepository automotorNativoRepository;
  private List<Automotor> atomotorList;
  private List<SolicitudProcesoCiudadanoEntity> solicitudes;
  private List<FTH> fthList;

  @BeforeEach
  void setUp() throws ErrorGeneralException {
    solicitudes =
        UtilidadesJson.cargarJsonDesdeArchivo(
            "solicitudesCiudadano.json", new TypeReference<>() {});

    atomotorList =
        UtilidadesJson.cargarJsonDesdeArchivo("automotor.json", new TypeReference<>() {});
    fthList = UtilidadesJson.cargarJsonDesdeArchivo("fth.json", new TypeReference<>() {});
  }

  @ParameterizedTest
  @CsvSource({"492159"})
  @DisplayName("Validacion service CUR01362 - OK")
  void validarOtrasSolicitudesCargExcOK(Long solicitud) throws ErrorGeneralException {
    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        solicitudes.stream().filter(x -> solicitud.equals(x.getId())).findFirst().orElse(null);

    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(solicitudCiudadano);
    Mockito.when(valCargaExceptuadaRepository.validaOtrasSolicitudes(any(), any())).thenReturn("0");
    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOK());

    MensajeCargaOUT resp = validacionCargaExceptuadaService.validarOtrasSolicitudesCargExc(1L);

    Assertions.assertNotNull(resp);
    Assertions.assertTrue(resp.isExitoso());
    Assertions.assertNotNull(resp.getCodigoResultado());
    Assertions.assertEquals(
        ConstantesValidador.CodigoRespuesta.EXITOSO.toString(), resp.getCodigoResultado());
  }

  @ParameterizedTest
  @CsvSource({"546022"})
  @DisplayName("Validacion service CUR01362 - Tiene una solicitud en trámite")
  void validarOtrasSolicitudesCargExcFail(Long solicitud) throws ErrorGeneralException {
    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        solicitudes.stream().filter(x -> solicitud.equals(x.getId())).findFirst().orElse(null);

    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(solicitudCiudadano);
    Mockito.when(valCargaExceptuadaRepository.validaOtrasSolicitudes(any(), any())).thenReturn("1");
    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOK());

    MensajeCargaOUT resp = validacionCargaExceptuadaService.validarOtrasSolicitudesCargExc(1L);

    Assertions.assertNotNull(resp);
    Assertions.assertFalse(resp.isExitoso());
    Assertions.assertNotNull(resp.getCodigoResultado());
    Assertions.assertEquals(
        ConstantesValidador.CodigoRespuesta.FALLIDO.toString(), resp.getCodigoResultado());
  }

  @ParameterizedTest
  @CsvSource({"492159"})
  @DisplayName("Validacion service CUR01355 - OK")
  void validarClaseCarroceriaOK(Long solicitud) throws ErrorGeneralException {
    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        solicitudes.stream().filter(x -> solicitud.equals(x.getId())).findFirst().orElse(null);

    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(solicitudCiudadano);

    Mockito.when(iAutomotorService.getByPlaca(any())).thenReturn(getAutomotor("VAG261"));

    Mockito.when(valCargaExceptuadaRepository.validarCarroceria(any())).thenReturn("1");

    Mockito.when(valCargaExceptuadaRepository.extraeClase(any())).thenReturn("8");

    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOK());

    MensajeCargaOUT resp = validacionCargaExceptuadaService.validarClaseCarroceria(1L);

    Assertions.assertNotNull(resp);
    Assertions.assertTrue(resp.isExitoso());
  }

  @Test
  @DisplayName("CUR01353-Validar estado vehículo carga exceptuada-ok")
  void validarEstadoCargExc() throws ErrorGeneralException, ElementoNoEncontradoException {
    ParametroClaveEntity ruParametrosSistemaEntity = new ParametroClaveEntity();
    boolean validaError = true;
    MensajeCargaOUT desintegradora = new MensajeCargaOUT();
    desintegradora.setExitoso(false);
    ruParametrosSistemaEntity.setValor(ConstantesValidador.ESTADO_IVA_CREI_CARGA_EXCEPTUADA);
    SolicitudProcesoCiudadanoEntity solicitudCiudadano = new SolicitudProcesoCiudadanoEntity();
    solicitudCiudadano.setId(1L);
    solicitudCiudadano.setPlaca("VAG261");
    Automotor automotor = new Automotor();
    automotor.setEstado(ConstantesValidador.ESTADO_IVA_CREI_CARGA_EXCEPTUADA);
    automotor.setPlaca("VAG261");
    automotor.setEstaRepuesto("A");
    automotor.setNroRegistro(1234L);
    automotor.setPesoBrutoVehicular(1235);
    ConsultarFTHOut consultarFTHOut = new ConsultarFTHOut();
    FTH fth = new FTH();
    fth.setNumero("1234");
    List<FTH> fths = new ArrayList<>();
    fths.add(fth);
    consultarFTHOut.setFichas(fths);
    ConsultarInfoTecnicaOut consultarInfoTecnicaOut = new ConsultarInfoTecnicaOut();
    consultarInfoTecnicaOut.setPeso(123);
    consultarInfoTecnicaOut.setCapacidadCarga(123L);
    ConsultarFTHIContemsOut consultarFTHIContemsOut = new ConsultarFTHIContemsOut();
    String peso = "10";
    ItemFTH itemFTH = new ItemFTH();
    itemFTH.setValor("14");
    consultarFTHIContemsOut.setItemsFTH(Arrays.asList(itemFTH));
    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(solicitudCiudadano);
    Mockito.when(iAutomotorService.getByPlaca(any())).thenReturn(automotor);
    Mockito.when(
            parametroSistemaRepository.findByClave(
                ConstantesValidador.ESTADO_IVA_CREI_CARGA_EXCEPTUADA))
        .thenReturn(ruParametrosSistemaEntity);
    Mockito.when(comConstanteService.consultarConstanteValor(any(), any())).thenReturn(peso);
    doReturn(consultarFTHOut).when(fthService).consultarFTHVehiculoXTipoFth(anyLong(), anyString());
    when(fthService.consultarFTHConItems(any())).thenReturn(consultarFTHIContemsOut);

    when(certificadoDesintFisicaService.tieneCertificDesintegFisica(anyString()))
        .thenReturn(desintegradora);
    Mockito.when(automotorNativoRepository.validaServicioCargExcepT(any()))
        .thenReturn(ConstantesValidador.VAR_VALIDACION_EXITOSA);
    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOK());

    MensajeCargaOUT resp = validacionCargaExceptuadaService.validarEstadoCargExc(1L);

    Assertions.assertNotNull(resp);
    Assertions.assertTrue(resp.isExitoso());
  }

  @Test
  @DisplayName("CUR01353-Validar estado vehículo carga exceptuada-Fallido")
  void validarEstadoCargExcFail() throws ErrorGeneralException, ElementoNoEncontradoException {
    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong())).thenReturn(null);
    MensajeCargaOUT resp = validacionCargaExceptuadaService.validarEstadoCargExc(1L);
    Assertions.assertNotNull(resp);
    Assertions.assertFalse(resp.isExitoso());
  }

  @Test
  @DisplayName("CUR01354-Validar modalidad de transporte-ok")
  void validarModalidadCargExc() throws ErrorGeneralException, ElementoNoEncontradoException {
    SolicitudProcesoCiudadanoEntity solicitudCiudadano = new SolicitudProcesoCiudadanoEntity();
    solicitudCiudadano.setId(1L);
    solicitudCiudadano.setPlaca("VAG261");
    ParametroClaveEntity ruParametrosSistemaEntity = new ParametroClaveEntity();
    ruParametrosSistemaEntity.setClave(ConstantesValidador.MODALIDAD_IVA_CREI_CARGA_EXCEPTUADA);
    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(solicitudCiudadano);
    Mockito.when(parametroSistemaRepository.findByClave(any()))
        .thenReturn(ruParametrosSistemaEntity);
    Mockito.when(automotorNativoRepository.validaModalidad(any(), any()))
        .thenReturn(ConstantesValidador.VAR_VALIDACION_EXITOSA);
    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOK());
    MensajeCargaOUT resp = validacionCargaExceptuadaService.validarModalidadCargExc(1L);
    Assertions.assertNotNull(resp);
    Assertions.assertTrue(resp.isExitoso());
  }

  @Test
  @DisplayName("CUR01354-Validar modalidad de transporte-Fallido")
  void validarModalidadCargExcFalse() throws ErrorGeneralException, ElementoNoEncontradoException {
    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong())).thenReturn(null);
    MensajeCargaOUT resp = validacionCargaExceptuadaService.validarModalidadCargExc(1L);
    Assertions.assertNotNull(resp);
    Assertions.assertFalse(resp.isExitoso());
  }

  private ConsultarFTHOut getConsultarFTHOut() {
    ConsultarFTHOut consultarFTHOut = new ConsultarFTHOut();
    consultarFTHOut.setFichas(fthList);
    return consultarFTHOut;
  }

  private ConsultarInfoTecnicaOut getConsultarFTHOutInfoTecnica() {
    ConsultarInfoTecnicaOut consultarInfoTecnicaOut = new ConsultarInfoTecnicaOut();
    consultarInfoTecnicaOut.setPeso(10);
    return consultarInfoTecnicaOut;
  }

  private ConsultarFTHIContemsOut getConsultarFTHOut2() {
    ConsultarFTHIContemsOut consultarFTHIContemsOut = new ConsultarFTHIContemsOut();
    ItemFTH itemFTH = new ItemFTH();
    itemFTH.setValor("14");
    consultarFTHIContemsOut.setItemsFTH(Arrays.asList(itemFTH));
    return consultarFTHIContemsOut;
  }

  private MensajeCargaOUT getMensajeCargaOK() {
    MensajeCargaOUT msj = new MensajeCargaOUT();
    msj.setExitoso(true);
    return msj;
  }

  private Automotor getAutomotor(String placa) {
    return atomotorList.stream()
        .filter(automotor -> automotor.getPlaca().equals(placa))
        .findAny()
        .orElse(null);
  }
}
