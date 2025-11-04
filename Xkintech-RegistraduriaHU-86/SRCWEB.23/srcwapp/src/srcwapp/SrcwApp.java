/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package srcwapp;

import control.Proceso;
import vista.Login;

/**
 *
 * @author LEONARDO HERRERA
 */
public class SrcwApp {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        Proceso proceso = new Proceso();
        Login login = new Login();
        login.setVisible(true);
        login.setProceso(proceso);
    }
    
}
