/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.administrator;

import co.gov.rnec.srcw.model.sgr.SgrOpcionMenu;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;

/**
 * 
 * Clase encargada de la creacion del menu principal del sistema..
 * 
 * <p>Fecha de Creación: 17/12/2012
 * </p>
 *
 * <p>Modificacion</p>
 * <ul>
 * <li>Se actualiza la descripcion de la clase</li>
 * <li>Se añade el metodo {@link #ordenarMenu(java.util.List) ordenarMenu}</li>
 * <li>Se añade el atributo {@link #PARAMETROS_BUNDLE PARAMETROS_BUNDLE}</li>
 * <li>Se añade el atributo {@link #OPCION_MENU_ACTIVA OPCION_MENU_ACTIVA}</li>
 * </ul>
 * 
 * <p>Jose Polo - 22/10/2018</p>
 * 
 * <p>Modificacion</p>
 * <p>Se añade el metodo {@link #getOpcionesSubMenu(co.gov.rnec.srcw.model.sgr.SgrOpcionMenu, java.util.List) getOpcionesSubMenu}</p>
 * <p>Jose Polo - 24/01/2019</p>
 * 
 * @author Leonardo Reyes - IDSYSTEM
 */
public class Menu {

    /**
     * Objeto ResourceBundle usado para obtener el valor de los parametros desde el
     * archivo de propiedades {@code co.gov.rnec.srcw.config.SrcwConfig}
     */
    private static final ResourceBundle PARAMETROS_BUNDLE = ResourceBundle.getBundle("co.gov.rnec.srcw.config.SrcwConfig");
    /**
     * Código del estado opcion_menu activa en la tabla SGR_CATALOGO
     */
    private static final String OPCION_MENU_ACTIVA = PARAMETROS_BUNDLE.getString("OPCION_MENU_ACTIVA");

    /**
     * Mensaje generado al realizar una operación sobre los menus del sistema.
     */
    private String msgResultado;

    /**
     * Url del aplicativo.
     */
    private String url;

    /**
     * Crea un objeto {@code Menu} vacio.
     *
     * @param url url del sistema.
     */
    public Menu(String url) {
        super();

        this.url = url;
    }

    /**
     * Retorna el mensaje generado al realizar una operación sobre los menus del
     * sistema.
     *
     * @return {@link #msgResultado}.
     */
    public String getMensajeResultado() {
        return msgResultado;
    }

    /**
     * Ordena un listado de opciones de menu usando el campo orden.
     * 
     * <p>Jose Polo - 22/10/2018</p>
     * @param menu Lista de objetos {@see co.gov.rnec.srcw.model.sgr.SgrOpcionMenu SgrOpcionMenu}
     * @return una lista de objetos {@see co.gov.rnec.srcw.model.sgr.SgrOpcionMenu SgrOpcionMenu}
     * ordenada por el campo orden.
     * 
     */
    public List<SgrOpcionMenu> ordenarMenu(List<SgrOpcionMenu> menu) {
        Collections.sort(menu, new Comparator<SgrOpcionMenu>() {
            @Override
            public int compare(SgrOpcionMenu o1, SgrOpcionMenu o2) {
                return o1.getOrden().compareTo(o2.getOrden());
            }
        });
        return menu;
    }

    /**
     * 
     * Metodo que genera el menu de la aplicacion con las opciones a las que tiene
     * acceso el usuario y que estan activas.
     *
     * <p>Modificacion</p>
     * <ul>
     * <li>Se modifica el metodo para que utilice el listado de opciones de
     * menu del usuario en lugar de realizar consultas a la base de datos</li>
     * <li>Se modifica la firma del metodo</li>
     * <li>Se actualiza la descripcion del metodo</li>
     * </ul>
     * <p>Jose Polo - 22/10/2018</p>
     * 
     * @param opcionesMenuUsuario Lista de objetos {@see co.gov.rnec.srcw.model.sgr.SgrOpcionMenu SgrOpcionMenu}
     * con las opciones de menu a las que tiene acceso el usuario.
     * @return <i>sHtmlModulo</i> variable de tipo StringBuffer que contiene el
     * HTML del menu.
     */
    public String getHtmlMenu(List<SgrOpcionMenu> opcionesMenuUsuario) {
        List<SgrOpcionMenu> menu = new ArrayList<>();
        List<SgrOpcionMenu> subMenu = new ArrayList<>();
        for (SgrOpcionMenu opcion : opcionesMenuUsuario) {
            SgrOpcionMenu padre = opcion.getIdPadre();
            while (padre.getIdPadre() != null) {
                padre = padre.getIdPadre();
            }
            if (!menu.contains(padre)) {
                menu.add(padre);
            }
        }
        
        for (SgrOpcionMenu opcion : opcionesMenuUsuario) {
            SgrOpcionMenu padre = opcion.getIdPadre();
            if (padre.getIdPadre() != null && padre.getUrl() == null && !subMenu.contains(padre)) {
                subMenu.add(padre);
            }
        }
        
        menu = ordenarMenu(menu);
        subMenu = ordenarMenu(subMenu);
        StringBuilder sHtmlMenu = new StringBuilder();
        sHtmlMenu.append("<div class=\"menu\">\n<ul class=\"menu\">\n");
        int i = 0;
        for (SgrOpcionMenu opcion : menu) {
            if (opcion.getIdPadre() == null && opcion.getIdEstado().getCodigo().equals(OPCION_MENU_ACTIVA)) {
                sHtmlMenu.append("<li>");
                sHtmlMenu.append("<b><a class=\"linkMenu\" href=\"#\" onclick=\"showSubMenu('divsubmenu").append(++i).append("')\" ");
                sHtmlMenu.append("target=\"_self\">");
                sHtmlMenu.append(opcion.getNombre().trim().toUpperCase());
                sHtmlMenu.append("</a></b></li>\n");
            }
        }
        sHtmlMenu.append("</ul>\n</div>\n<br class=\"clearfloat\">\n");

        i = 0;
        for (SgrOpcionMenu opcion : menu) {
            if (opcion.getIdEstado().getCodigo().equals(OPCION_MENU_ACTIVA)) {
                sHtmlMenu.append("<div id=\"divsubmenu").append(++i).append("\" style=\"display:none\">\n");
                sHtmlMenu.append("<table class=\"table100\">\n<tr>\n<td class=\"tdsubmenu\">\n");
                sHtmlMenu.append("<table>\n<tr>\n<td class=\"tdsubmenu\"><b>").append(opcion.getNombre()).append("</b></td>\n");
                sHtmlMenu.append("<td class=\"tdsubmenu\">\n");
                sHtmlMenu.append("<ul class=\"drop\">\n");
                sHtmlMenu.append(getHtmlSubModulo(opcion, subMenu, opcionesMenuUsuario));
                sHtmlMenu.append("</ul>\n</td>\n</tr>\n</table>\n");
                sHtmlMenu.append("</td>\n</tr>\n</table>\n</div>\n");
            }
        }

        sHtmlMenu.append("");

        return sHtmlMenu.toString();
    }

    /**
     * Metodo que genera el codigo html correspondiente a los submenus.
     *
     * <p>Modificacion</p>
     * <ul>
     * <li>Se modifica el metodo para que utilice el listado de opciones de
     * menu asociados a un objeto {@see co.gov.rnec.srcw.model.sgr.SgrOpcionMenu SgrOpcionMenu}</li>
     * <li>Se modifica la firma del metodo</li>
     * <li>Se actualiza la descripcion del metodo</li>
     * </ul>
     * <p>Jose Polo - 22/10/2018</p>
     *
     * @param opcion Objeto de tipo {@see co.gov.rnec.srcw.model.sgr.SgrOpcionMenu SgrOpcionMenu}
     * que contiene la lista de opciones que conforman el submenu.
     * @param opcionesSubMenuUsuario un listado de todos los submodulos a los que
     * tiene acceso un usuario.
     * @param opcionesMenuUsuario lsitado de items a los que tiene acceso el usuario
     * @return <i>sHtmlSubModulo</i> variable de tipo StringBuffer que contiene
     * el submenu generado.
     */
    public String getHtmlSubModulo(SgrOpcionMenu opcion, List<SgrOpcionMenu> opcionesSubMenuUsuario, List<SgrOpcionMenu> opcionesMenuUsuario) {
        StringBuilder sHtmlSubModulo = new StringBuilder();
        if (opcion.getSgrOpcionMenuList() != null && !opcion.getSgrOpcionMenuList().isEmpty()) {
            List<SgrOpcionMenu> subMenu = getOpcionesSubMenu(opcion, opcionesSubMenuUsuario);
            for (SgrOpcionMenu subM : subMenu) {
                if (subM.getIdEstado().getCodigo().equals(OPCION_MENU_ACTIVA)) {
                    sHtmlSubModulo.append("<li>").append(subM.getNombre()).append("\n");
                    /*Traemos el Html de Items*/
                    sHtmlSubModulo.append(getHtmlItems(subM, opcionesMenuUsuario));
                    sHtmlSubModulo.append("</li>\n");
                }
            } 
        }
        return sHtmlSubModulo.toString();
    }

    /**
     * Obtiene los submodulos a los que tiene acceso un usuario a partir del modulo.
     * 
     * @param modulo El modulo del que se desean obtener los submodulos.
     * @param opcionesSubMenuUsuario un listado de todos los submodulos a los que
     * tiene acceso un usuario.
     * @return El listado de submodulos del modulo enviado.
     * 
     * <p>Jose Polo - 24-01-2019</p>
     */
    public List<SgrOpcionMenu> getOpcionesSubMenu(SgrOpcionMenu modulo, List<SgrOpcionMenu> opcionesSubMenuUsuario){
        List<SgrOpcionMenu> subMenu = new ArrayList<>();
        for(SgrOpcionMenu o: modulo.getSgrOpcionMenuList()){
            if(opcionesSubMenuUsuario.contains(o) && !subMenu.contains(o)){
                subMenu.add(o);
            }
        }
        return ordenarMenu(subMenu);
    }
    
    /**
     * Metodo que genera el codigo html con los items de cada submenu.
     *
     * <p>Modificacion</p>
     * <ul>
     * <li>Se modifica el metodo para que utilice el listado de opciones de
     * menu asociados a un objeto {@see co.gov.rnec.srcw.model.sgr.SgrOpcionMenu SgrOpcionMenu}</li>
     * <li>Se modifica la firma del metodo</li>
     * <li>Se actualiza la descripcion del metodo</li>
     * </ul>
     * <p>Jose Polo - 22/10/2018</p>
     *
     * @param subMenu Objeto de tipo {@see co.gov.rnec.srcw.model.sgr.SgrOpcionMenu SgrOpcionMenu}
     * que contiene la lista de opciones(items) de cada submenu
     * @param opcionesMenuUsuario lsitado de items a los que tiene acceso el usuario
     * @return <i>sHtmlItem</i> variable de tipo StringBuffer que contiene el
     * HTML de los ítems.
     */
    public String getHtmlItems(SgrOpcionMenu subMenu, List<SgrOpcionMenu> opcionesMenuUsuario) {
        StringBuilder sHtmlItems = new StringBuilder();
        if (subMenu.getSgrOpcionMenuList() != null && !subMenu.getSgrOpcionMenuList().isEmpty()) {
            List<SgrOpcionMenu> items = ordenarMenu(new ArrayList<>(subMenu.getSgrOpcionMenuList()));

            sHtmlItems.append("<ul>\n");
            for (SgrOpcionMenu item : items) {
                if (item.getIdEstado().getCodigo().equals(OPCION_MENU_ACTIVA)
                        && opcionesMenuUsuario.contains(item)) {
                    sHtmlItems.append("<li><a href=\"").append(url).append(item.getUrl());
                    sHtmlItems.append("?modulo=").append(item.getIdPadre().getIdPadre().getId()).append("&amp;item=").append(item.getId()).append("\">");
                    sHtmlItems.append(item.getNombre()).append("</a></li>\n");
                }
            }

            sHtmlItems.append("</ul>\n");
        }
        return sHtmlItems.toString();
    }

}
