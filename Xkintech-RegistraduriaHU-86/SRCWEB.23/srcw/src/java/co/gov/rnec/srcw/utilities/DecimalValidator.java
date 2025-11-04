/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.utilities;

import co.gov.rnec.srcw.config.PropertyGetter;
import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;

/**
 * <p>Fecha de creación: 2016-07-12.</p>
 * @author Leonardo Reyes.
 */
@FacesValidator("decimalValidator")
public class DecimalValidator implements Validator {
    /** */
    private final int MAX_FRACTION_DIGITS = 2;
    /** */
    private final String DECIMAL_SEPARATOR = ".";
    /** */
    public static final String DECIMAL_PATTERN = "^[0-9]+\\.?[0-9]{0,2}+$";
    
    @Override
    public void validate(FacesContext context, UIComponent component, Object value) throws ValidatorException {
        String number = value.toString();
        
        if (!number.matches(DECIMAL_PATTERN)) {
            FacesMessage msg =  new FacesMessage(PropertyGetter.getLanguegeProperty("error.num.decimal.invalido"));
            msg.setSeverity(FacesMessage.SEVERITY_ERROR);
            throw new ValidatorException(msg);
        } else if (number.contains(DECIMAL_SEPARATOR)) {
            String [] str = number.split("\\" + DECIMAL_SEPARATOR);
            
            if (str[1].length() > MAX_FRACTION_DIGITS) {
                FacesMessage msg =  new FacesMessage(PropertyGetter.getLanguegeProperty("error.num.decimal.max.fraccion"));
                msg.setSeverity(FacesMessage.SEVERITY_ERROR);
                throw new ValidatorException(msg);
            }
        }
    }
}
