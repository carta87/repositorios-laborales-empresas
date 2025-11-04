using System;
using System.Collections.Generic;
using System.IO;
using System.Security.Principal;
using Microsoft.Win32;

//Autor Santiago Polo
//Fecha:  2019-10-19

namespace InstaladorSRCW.Control
{
    /// <summary>
    /// Clase utilitaria de la aplicación.
    /// </summary>
    public class Utilidades
    {
        /// <summary>
        /// Crea una carpeta.
        /// </summary>
        /// <param name="rutaFolder">La ruta completa de la carpeta a crear</param>
        public static void CrearFolder(string rutaFolder) {
            if (!Directory.Exists(rutaFolder)) {
                Directory.CreateDirectory(rutaFolder);
            }
        }

        /*/// <summary>
        /// Obtiene el nombre del instalador.
        /// </summary>
        /// <param name="nombrePrograma">El nombre del programa.</param>
        /// <returns>El nombre del instalador.</returns>
        public static string GetNombreInstalador(string nombrePrograma)
        {
            var nombre = "";
            var so64 = Environment.Is64BitOperatingSystem;

            switch (nombrePrograma)
            {
                case "JAVA":
                    nombre = so64 ? Properties.Settings.Default.INSTALADOR_JAVA_X64 : Properties.Settings.Default.INSTALADOR_JAVA_X86;
                    break;
                case "FTR":
                    nombre = Properties.Settings.Default.INSTALADOR_FTR_DRIVER;
                    break;
                case "VISUALC":
                    nombre = so64 ? Properties.Settings.Default.INSTALADOR_VISUALC_X64 : Properties.Settings.Default.INSTALADOR_VISUALC_X86;
                    break;
                case "WACON_DRIVER":
                    nombre = Properties.Settings.Default.INSTALADOR_WACON_DRIVER;
                    break;
                case "WACON_SDK":
                    nombre = Properties.Settings.Default.INSTALADOR_WACON_SDK;
                    break;
            }

            return nombre;
        }*/

        /// <summary>
        /// Obtiene el nombre con el que se instala el programa en Windows.
        /// </summary>
        /// <param name="nombrePrograma">El nombre del programa a consultar.</param>
        /// <returns>El nombre con el que se instala el programa en Windows.</returns>
        public static string GetNombreProgramaInstalado(string nombrePrograma)
        {
            var nombre = "";

            switch (nombrePrograma)
            {
                case "JAVA":
                    nombre = "Java 8 Update";
                    break;
                case "FTR":
                    nombre = "Futronic Fingerprint Scanner";
                    break;
                case "VISUALC":
                    nombre = "Visual C++ 2005";
                    break;
                case "WACON_DRIVER":
                    nombre = "Wacom STU Driver";
                    break;
                case "WACON_SDK":
                    nombre = "Wacom STU SDK";
                    break;
            }

            return nombre;
        }

        /// <summary>
        /// Verifica si el usuario que lanza la aplicación tiene permisos de administrador.
        /// </summary>
        /// <returns>Un booleano inicando si el usuario es administrador o no.</returns>
        public static Boolean EsAdministrador()
        {
            bool esAdmin;
            using (WindowsIdentity identity = WindowsIdentity.GetCurrent())
            {
                WindowsPrincipal principal = new WindowsPrincipal(identity);
                esAdmin = principal.IsInRole(WindowsBuiltInRole.Administrator);
            }
            return esAdmin;
        }

        /// <summary>
        /// Obtiene la lista de las rutas a las carpetas appdata de todos los usuarios del sistema
        /// </summary>
        /// <returns>La lista de las rutas a las carpetas appdata de todos los usuarios del sistema</returns>
        /// <exception cref="System.Security.SecurityException"/>
        /// <exception cref="System.UnauthorizedAccessException"/>
        public static List<string> GetAppFolders()
        {
            const string regValueLocalAppData = @"Local AppData";
            const string regKeyShellFolders = @"HKEY_USERS\$SID$\Software\Microsoft\Windows\" +
                                              @"CurrentVersion\Explorer\Shell Folders";

            var sidKeys = Registry.Users.GetSubKeyNames();
            var appDataPathsForAllUsers = new List<String>();

            foreach (var sidKey in sidKeys)
            {
                var localAppDataPath = Registry.GetValue(regKeyShellFolders.Replace("$SID$", sidKey),
                                                         regValueLocalAppData, null) as string;
                if (!string.IsNullOrWhiteSpace(localAppDataPath))
                {
                    localAppDataPath = localAppDataPath.Substring(0, localAppDataPath.IndexOf("AppData") + 7);

                    appDataPathsForAllUsers.Add(localAppDataPath);
                }
            }

            return appDataPathsForAllUsers;
        }

    }
}
