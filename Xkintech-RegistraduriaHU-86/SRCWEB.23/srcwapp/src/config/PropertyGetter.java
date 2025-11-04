/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package config;

import java.util.ResourceBundle;

/**
 *
 * @author LEONARDO HERRERA ROJAS
 */
public class PropertyGetter {
    public static String getConfigProperty(String property){
        ResourceBundle properties = ResourceBundle.getBundle("config.parametros");
        return properties.getString(property);
    }
}
