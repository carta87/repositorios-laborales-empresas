/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.business.cucomunes;

import co.gov.rnec.srcw.dataaccess.dao.IMpioDao;
import co.gov.rnec.srcw.dataaccess.dao.MpioDao;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

/**
 *
 * @author Sergio
 */
@ManagedBean
@ViewScoped
public class LocalizacionBean {

    /**
     * DAO que realiza las consultas sobre la tabla Mpio
     */
    private IMpioDao municipioDao;
    /**
     * Creates a new instance of LocalizacionBean
     */
    public LocalizacionBean() {
    }
    
    @PostConstruct
    public void init(){
        municipioDao=new MpioDao();
    }
    
    public Mpio getMpioPorPaisDeptoYCodMpio(Integer pais, Short depto, int codMpio) {
        Mpio mpio=null;
        if (pais != null && depto != null) {
            List<Mpio> mList = municipioDao.traerMunicipiosPorCodPaisCodDeptoMpio(pais, depto, codMpio);
            if (mList != null && !mList.isEmpty()) {
                mpio = mList.get(0);
            }
            return mpio;
        }else{
            return new Mpio();
        }        
    }
    
}
