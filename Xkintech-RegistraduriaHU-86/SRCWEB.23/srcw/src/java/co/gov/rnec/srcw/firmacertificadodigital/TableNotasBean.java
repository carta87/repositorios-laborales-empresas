package co.gov.rnec.srcw.firmacertificadodigital;

import java.io.InputStream;

/**
 * TableNotasBean.java
 * Clase que agrupa la nota y la firma de un RCX para el reporte
 *
 * Fecha Creacion: 31/01/2017
 * 
 * @author Jaime Aguilar
 */
public class TableNotasBean {
    
    private String name;
    
    private InputStream firmaFuncionario;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

  

    public InputStream getFirmaFuncionario() {
        return firmaFuncionario;
    }

    public void setFirmaFuncionario(InputStream firmaFuncionario) {
        this.firmaFuncionario = firmaFuncionario;
    }
    
    

}
