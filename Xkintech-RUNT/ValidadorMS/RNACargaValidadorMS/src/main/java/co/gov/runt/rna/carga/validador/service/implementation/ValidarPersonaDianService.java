package co.gov.runt.rna.carga.validador.service.implementation;

import co.gov.runt.dian.dto.consultarut.ConsultaRutReturn;
import co.gov.runt.dian.dto.consultarut.RespuestaConsultaRutDTO;
import co.gov.runt.dian.service.IDianService;
import co.gov.runt.rna.carga.entidades.jpa.entity.TipoDocDianEntity;
import co.gov.runt.rna.carga.validador.dto.RespuestaValDIANDTO;
import co.gov.runt.rna.carga.validador.jpa.repository.TipoDocDianRepository;
import co.gov.runt.rna.carga.validador.service.IValidarPersonaDianService;
import co.gov.runt.rna.carga.validador.utilities.ConstantesValidador;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ValidarPersonaDianService implements IValidarPersonaDianService{

    private final TipoDocDianRepository tipoDocDianRepository;
    private final IDianService iDianService;
    

    @Override
    public RespuestaValDIANDTO validarPersonaAnteDian(String tipoDocum, String numeroDocum) throws ErrorGeneralException {
        RespuestaConsultaRutDTO respuestaConsultaRutDTO;
        TipoDocDianEntity tipoDocDian;
        RespuestaValDIANDTO respuestaValDIANDTO = new RespuestaValDIANDTO();
        respuestaValDIANDTO.setValido(false);

        log.info("<<<<<<<<<<<<<<<<<<<<Inicializando validación de contra la Dian>>>>>>>>>>>>>>>>>>");

        tipoDocDian = tipoDocDianRepository.buscarPorCodigoRunt(tipoDocum);

        if (tipoDocDian != null) {
            respuestaConsultaRutDTO = iDianService.consultarRutDian(tipoDocDian.getTdocdianCoddian(), numeroDocum);

            if (respuestaConsultaRutDTO != null ) {
                ConsultaRutReturn consultaRutReturn = respuestaConsultaRutDTO.getContenidoRespuesta();
                log.info("Respuesta Dian :", consultaRutReturn.getEst());

                //El usuario existe
                //"La persona tiene un RUT registrado en la DIAN."
                if (ConstantesValidador.ENCONTRADO.equals(consultaRutReturn.getEst())) {
                    respuestaValDIANDTO.setValido(true);
                    respuestaValDIANDTO.setErrorWs(false);
                    respuestaValDIANDTO.setMensaje(ConstantesValidador.ENCONTRADO);
                }

                //La persona o empresa no existe
                //"La persona no esta registrada en la DIAN."
                if (ConstantesValidador.NO_EXISTE.equals(consultaRutReturn.getEst())) {
                    respuestaValDIANDTO.setValido(false);
                    respuestaValDIANDTO.setErrorWs(false);
                    respuestaValDIANDTO.setMensaje(ConstantesValidador.NO_EXISTE);
                }

                //WS DIAN presenta error
                //"Los servicios de validación contra la DIAN estan presentando inconvenientes, intente nuevamente"
                if (ConstantesValidador.NO_VALIDO.equals(consultaRutReturn.getEst()) ||
                        ConstantesValidador.ERROR_WS.equals(consultaRutReturn.getEst()) ||
                        ConstantesValidador.ERROR_INT.equals(consultaRutReturn.getEst())) {
                    respuestaValDIANDTO.setValido(false);
                    respuestaValDIANDTO.setErrorWs(true);
                    respuestaValDIANDTO.setMensaje(ConstantesValidador.NO_VALIDO);
                }

            }else {
                respuestaValDIANDTO.setValido(false);
                respuestaValDIANDTO.setErrorWs(true);
                respuestaValDIANDTO.setMensaje(ConstantesValidador.NO_VALIDO);
            }
        }else {
            respuestaValDIANDTO.setValido(false);
            respuestaValDIANDTO.setErrorWs(true);
            respuestaValDIANDTO.setMensaje("El tipo de documento de la persona no coincide con los tipos de documento de la Dian, intente nuevamente");
        }

        return respuestaValDIANDTO;
    }
}
