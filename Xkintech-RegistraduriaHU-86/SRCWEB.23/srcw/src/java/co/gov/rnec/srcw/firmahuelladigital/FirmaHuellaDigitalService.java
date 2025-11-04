/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.firmahuelladigital;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.FirmaHuellaDigitalDao;
import co.gov.rnec.srcw.dataaccess.dao.IFirmaHuellaDigitalDao;
import co.gov.rnec.srcw.model.Firmahuelladigital;
import co.gov.rnec.srcw.model.Oficina;
import java.util.Date;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;


/**
 * Clase que se encarga de realizar operaciones sobre Firma de huella digital
 * @author cesar.cañas
 */
public class FirmaHuellaDigitalService {
    
    /**
     * Instancia del DAO para operaciones sobre huellaDirmaDigital
     */
    IFirmaHuellaDigitalDao firmaHuellaDao = new FirmaHuellaDigitalDao();
    private boolean firmasOficinainhabilitadas;

    /**
     * Cambia la firma activa de un funcionario con firma activa, en caso de existir.
     * <p>Si ocurre el cambio, las firmas de la oficina se inactivan y se configura
     * la nueva firma  como activa.</p>
     * @param numeroDocumento
     * Documento de identidad del funcionario al que se le cambiará la oficina de la firma activa
     * @param idOficina
     * Oficina a la que se asociará la firma y huella digital del funcionario
     * @return 
     * Verdadero si se actualizo la oficina en el registro de firmaHuellaActiva
     */
    public Boolean cambiarOficina(String numeroDocumento, Oficina idOficina) {
        Boolean registroModificado = false;

        //Verificamos la existencia de la firma activa
        List<Firmahuelladigital> firmas= this.firmaHuellaDao.getFirmasPorDocumento(numeroDocumento);
        Firmahuelladigital firma = this.obtenerFirmaValida(firmas);

        //Si se recupera una firma activa y si se logran deshabilitar las demaás firmas de la oficina
        if(firma != null && this.inhabilitarFirmasOficina(idOficina)){
            String opcionSi = PropertyGetter.getConfigProperty("OPCION_SI");
            
            //Actualización de datos
            firma.setFirmaActiva(opcionSi);
            firma.setCodOficina(idOficina);
            firma.setFechaHoraFinal(null);
            registroModificado = this.firmaHuellaDao.actualizar(firma);
        }

        return registroModificado;
    }

    /**
     * Inhabilita las firmas asociadas a una oficina
     * @param idOficina 
     * Oficina a la que se inactivarán las firmas
     * @return 
     * Verdadero si se inactivan las firmas de la oficina
     */
    private Boolean inhabilitarFirmasOficina(Oficina idOficina) {

        //Listado de firmas asociadas a la oficina
        List<Firmahuelladigital> registrosOficina = this.firmaHuellaDao.getRegistrosOficina(idOficina);

        this.firmasOficinainhabilitadas = idOficina != null && idOficina.getCodOficina() != null && !idOficina.getCodOficina().isEmpty();
        //Inactivamos las firmas recuperadas de la oficina
        registrosOficina.forEach(new Consumer<Firmahuelladigital>(){
            @Override
            public void accept(Firmahuelladigital registro){
                if(firmasOficinainhabilitadas){
                    firmasOficinainhabilitadas = false;
                    String opcionNo = PropertyGetter.getConfigProperty("OPCION_NO");
                    registro.setFirmaActiva(opcionNo);
                    registro.setFechaHoraFinal(new Date());
                    firmasOficinainhabilitadas = firmaHuellaDao.actualizar(registro);
                }
            }
        });

        return firmasOficinainhabilitadas;
    }

    private Firmahuelladigital obtenerFirmaValida(List<Firmahuelladigital> firmas) {
        Firmahuelladigital response = null;
        if(!firmas.isEmpty()){
            response = firmas.get(0);
        }

        firmas.stream()
                .filter(new Predicate<Firmahuelladigital>() {
                    @Override
                    public boolean test(Firmahuelladigital firma) {
                        return firma.getFirmaActiva().equals(PropertyGetter.getConfigProperty("OPCION_SI"));
                    }
                })
                .forEach(new Consumer<Firmahuelladigital>(){
                    @Override
                    public void accept(Firmahuelladigital firma){
                        String opcionNo = PropertyGetter.getConfigProperty("OPCION_NO");
                        firma.setFirmaActiva(opcionNo);
                        firma.setFechaHoraFinal(new Date());
                        firmaHuellaDao.actualizar(firma);
                    }
                })
                ;

        return response;
    }
}
