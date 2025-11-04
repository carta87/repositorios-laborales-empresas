/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web.converter;

import co.gov.rnec.srcw.config.PropertyGetter;
import javax.faces.convert.Converter;

/**
 *
 * @author Andrés
 */
public abstract class EntityAbstractConverter implements Converter {
    
    protected final String seleccione = PropertyGetter.getConfigProperty("seleccione");
    
}
