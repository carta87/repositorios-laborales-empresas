package co.gov.rnec.srcw.business.beans;

import java.io.Serializable;
import java.util.List;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;
import javax.faces.bean.SessionScoped;
import co.gov.rnec.srcw.dataaccess.dao.ISexoDao;
import co.gov.rnec.srcw.dataaccess.dao.SexoDao;
import co.gov.rnec.srcw.model.Sexo;

@ManagedBean(name = "SexoBeans")
@RequestScoped
@SessionScoped

public class SexoBeans implements Serializable {

    private static final long serialVersionUID = 11000007L;
    private Sexo sexo;
    private List<Sexo> listSexo;

    public SexoBeans() {
        sexo = new Sexo();
    }

    public Sexo getSexo() {
        return sexo;
    }

    public void setSexo(Sexo sexo) {
        this.sexo = sexo;
    }

    public List<Sexo> getListSexo() {
        ISexoDao sexoDao = new SexoDao();
        listSexo = sexoDao.buscarTodos();
        return listSexo;
    }

    public void setListSexo(List<Sexo> listSexo) {
        this.listSexo = listSexo;
    }
}
