package co.gov.rnec.srcw.business.fachadas;

import co.gov.rnec.srcw.business.manejadores.IManejadorConsultaSeriales;
import co.gov.rnec.srcw.business.manejadores.IManejadorOficina;
import co.gov.rnec.srcw.business.manejadores.IManejadorPostGrabacionExpedicionRCN;
import co.gov.rnec.srcw.business.manejadores.IManejadorTipoOficina;
import co.gov.rnec.srcw.business.manejadores.IManejadorGestionEstadosRCX;


public interface IFachadaSRCW extends IManejadorOficina, IManejadorTipoOficina, IManejadorPostGrabacionExpedicionRCN, 
IManejadorConsultaSeriales, IManejadorGestionEstadosRCX{


}
