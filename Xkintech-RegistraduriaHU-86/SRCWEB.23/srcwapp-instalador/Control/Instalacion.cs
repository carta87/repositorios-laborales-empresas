using InstaladorSRCW.Exceptions;
using InstaladorSRCW.Vista;
using IWshRuntimeLibrary;
using Microsoft.Win32;
using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.IO;
using System.Management;
using System.Management.Automation;
using System.Threading.Tasks;
using System.Windows.Forms;

//Autor Santiago Polo
//Fecha:  2019-10-19

namespace InstaladorSRCW.Control
{
    /// <summary>
    /// Clase que contiene los métodos relacionados con la instalación de los programas, drivers y
    /// librerias usadas por el aplicativo.
    /// </summary>
    class Instalacion
    {
        /// <summary>
        /// Verifica si Visual C++ 2005 ya esta instalado, en caso contrario muestra 
        /// un mensaje al usuario e inicia el proceso de instalación del mismo.
        /// </summary>
        public void VerificarVisualC()
        {
            FrmProgreso frm = new FrmProgreso();

            frm.Show();
            bool instalar = CheckProgramaInstalado("Visual C++ 2005", frm.progressBar1);
            frm.Dispose();

            if (!instalar)
            {
                MessageBox.Show("Microsoft Visual C++ 2005 es un programa  requerido, a continuación se iniciara su instalación.");
                DescargarInstalar("VISUALC");
            }
        }

        /// <summary>
        /// Verifica si un programa esta instalado y muestra la barra de carga.
        /// </summary>
        /// <param name="nombrePrograma">El nombre, o fragmento del nombre, del programa.</param>
        /// <param name="barraProgreso">Una instancia de System.Windows.Forms.ProgressBar.</param>
        /// <returns>Un booleano indicando si el programa esta instalado o no.</returns>
        public Boolean CheckProgramaInstalado(string nombrePrograma, System.Windows.Forms.ProgressBar barraProgreso) {
            var instalado = false;
            string registry_key = @"SOFTWARE\Microsoft\Windows\CurrentVersion\Uninstall";
            using (Microsoft.Win32.RegistryKey key = Registry.LocalMachine.OpenSubKey(registry_key))
            {
                barraProgreso.Value = 0;
                var i = 0;
                var numeroProgramas = key.GetSubKeyNames().Length;

                foreach (string subkey_name in key.GetSubKeyNames())
                {
                    i++;
                    var step = (i * 100) / numeroProgramas;
                    if (step < 100)
                    {
                        barraProgreso.Value = step;
                        barraProgreso.PerformStep();
                        barraProgreso.Refresh();
                    }
                    
                    using (RegistryKey subkey = key.OpenSubKey(subkey_name))
                    {
                        if (subkey.GetValue("DisplayName") != null 
                            && subkey.GetValue("DisplayName").ToString().Contains(nombrePrograma))
                        {
                            instalado = true;
                            barraProgreso.Value = 100;
                            barraProgreso.PerformStep();
                            barraProgreso.Refresh();
                            break;
                        }
                    }

                }
            }
            return instalado;
        }

        public bool DescargarInstalar(dynamic objeto)
        {
            var hecho = false;
            FrmEspera frmEsperando = new FrmEspera();
            Task taskCargando = Task.Factory.StartNew(frmEsperando.ShowDialog);

            try
            {
                Descargas descargas = new Descargas();
                var so64 = Environment.Is64BitOperatingSystem;
                string nombreInstalador = so64 ? objeto.nombre64 : objeto.nombre32;

                var rutaLocalInstaladores = System.IO.Path.Combine(Properties.Settings.Default.RUTA_LOCAL,
                    Properties.Settings.Default.RUTA_LOCAL_INSTALADORES);
                Console.WriteLine(rutaLocalInstaladores + " " + nombreInstalador);
                Task<Boolean> taskDescargando = Task.Factory.StartNew(() => descargas.DownloadSFTPFile(rutaLocalInstaladores, nombreInstalador));
                taskDescargando.Wait();
                hecho = taskDescargando.Result;
                if (hecho)
                {
                    frmEsperando.Invoke(new MethodInvoker(() => frmEsperando.SetLblTitulo("Ejecutando instalador")));
                    frmEsperando.Invoke(new MethodInvoker(() => frmEsperando.SetTitulo("Instalando")));
                    Instalacion instalacion = new Instalacion();
                    Task<Boolean> taskInstalando = Task.Factory.StartNew(() => instalacion.InstalarPrograma(nombreInstalador));
                    taskInstalando.Wait();
                    if (taskInstalando.Result)
                    {
                        frmEsperando.Invoke(new MethodInvoker(() => frmEsperando.SetLblTitulo("Verificando instalación")));
                        string nombreInstalado = objeto.nombreInstalado;
                        Task<Boolean> taskConfirmando = Task.Factory.StartNew(() => CheckProgramaInstalado(nombreInstalado));
                        taskConfirmando.Wait();
                        hecho = taskConfirmando.Result;
                        taskConfirmando.Dispose();
                    }

                }

                taskDescargando.Dispose();

                frmEsperando.Invoke(new MethodInvoker(frmEsperando.Dispose));
                return hecho;
            }
            catch (Exception e)
            {
                MessageBox.Show(e.Message + " " + e.StackTrace, "Error al Instalar", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                frmEsperando.Dispose();
                hecho = false;
            }
            return hecho;
        }

        /// <summary>
        /// Verifica si un programa esta instalado.
        /// </summary>
        /// <param name="nombrePrograma">El nombre, o fragmento del nombre, del programa.</param>
        /// <returns>Un booleano indicando si el programa esta instalado o no.</returns>
        public Boolean CheckProgramaInstalado(string nombrePrograma)
        {
            var instalado = false;
            /*ManagementObjectSearcher mos = new ManagementObjectSearcher("SELECT * FROM Win32_Product where name LIKE '%"+nombrePrograma+"%'");
            foreach (ManagementObject mo in mos.Get())
            {
                instalado = true;
            }*/
            using (PowerShell ps = PowerShell.Create())
            {
                ps.AddScript("Get-Package | Where-Object {$_.Name -match '"+nombrePrograma+"'}");
                var results = ps.Invoke();
                foreach (var result in results)
                {
                    instalado = true;
                }
            }
            return instalado;
        }

        /// <summary>
        /// Ejecuta un programa.
        /// </summary>
        /// <param name="nombreInstalador">El nombre del programa a ejecutar.</param>
        public Boolean InstalarPrograma(string nombreInstalador)
        {
            //var nombreInstalador = Utilidades.GetNombreInstalador(nombrePrograma);
            var process = new Process();
            var rutaPrograma = System.IO.Path.Combine(Properties.Settings.Default.RUTA_LOCAL,
                 Properties.Settings.Default.RUTA_LOCAL_INSTALADORES,
                nombreInstalador);
            var extension = Path.GetExtension(rutaPrograma);
            process.StartInfo.UseShellExecute = false;
            process.StartInfo.CreateNoWindow = false;
            process.StartInfo.RedirectStandardOutput = true;
            process.StartInfo.RedirectStandardError = true;

            if (extension.Equals(".msi", StringComparison.InvariantCultureIgnoreCase))
            {
                process.StartInfo.FileName = "msiexec";
                process.StartInfo.Arguments = "/i " + rutaPrograma;
            }
            else
            {
                process.StartInfo.FileName = rutaPrograma;
            } 
            
            try
            {
                process.Start();
                process.WaitForExit();
                process.Dispose();
            }
            catch (System.ComponentModel.Win32Exception e)
            {
                MessageBox.Show(e.Message + " "+ e.StackTrace, "Error al Instalar", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                return false;
            }
            
            return true;
        }

        /*/// <summary>
        /// Realiza la descarga e instalación de un programa.
        /// </summary>
        /// <param name="nombrePrograma">El nombre del programa a instalar.</param>
        /// See <see cref="Utilidades.GetNombreInstalador(string)"/>.
        /// <returns>Un booleano indicando si se instalo o no el programa.</returns>
        public Boolean DescargarInstalar(string nombrePrograma)
        {
            var hecho = false;
            FrmEspera frmEsperando = new FrmEspera();
            Task taskCargando = Task.Factory.StartNew(frmEsperando.ShowDialog);
            
            try
            {
                Descargas descargas = new Descargas();

                var nombreInstalador = Utilidades.GetNombreInstalador(nombrePrograma);

                var rutaLocalInstaladores = System.IO.Path.Combine(Properties.Settings.Default.RUTA_LOCAL,
                    Properties.Settings.Default.RUTA_LOCAL_INSTALADORES);
                Console.WriteLine(rutaLocalInstaladores + " " + nombreInstalador);
                Task<Boolean> taskDescargando = Task.Factory.StartNew(() => descargas.DownloadSFTPFile(rutaLocalInstaladores, nombreInstalador));
                taskDescargando.Wait();
                hecho = taskDescargando.Result;
                if (hecho)
                {
                    frmEsperando.Invoke(new MethodInvoker(() => frmEsperando.SetLblTitulo("Ejecutando instalador")));
                    frmEsperando.Invoke(new MethodInvoker(() => frmEsperando.SetTitulo("Instalando")));
                    Instalacion instalacion = new Instalacion();
                    Task<Boolean> taskInstalando = Task.Factory.StartNew(() => instalacion.InstalarPrograma(nombrePrograma));
                    taskInstalando.Wait();
                    if (taskInstalando.Result)
                    {
                        frmEsperando.Invoke(new MethodInvoker(() => frmEsperando.SetLblTitulo("Verificando instalación")));
                        Task<Boolean> taskConfirmando = Task.Factory.StartNew(() => CheckProgramaInstalado(Utilidades.GetNombreProgramaInstalado(nombrePrograma)));
                        taskConfirmando.Wait();
                        hecho = taskConfirmando.Result;
                        taskConfirmando.Dispose();
                    }

                }

                taskDescargando.Dispose();

                frmEsperando.Invoke(new MethodInvoker(frmEsperando.Dispose));
                return hecho;
            }
            catch (Exception e)
            {
                MessageBox.Show(e.Message + " "+e.StackTrace, "Error al Instalar", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                frmEsperando.Dispose();
                hecho = false;
            }
            return hecho;
        }*/

        /// <summary>
        /// Crea un acceso directo en el escritorio.
        /// </summary>
        /// <param name="nombreAccesoDirecto">El nombre que tendra el acceso directo.</param>
        /// <param name="rutaArchivoDestino">La ruta al archivo al que se le hara el acceso directo.</param>
        /// <param name="descripcion">La descripción del acceso directo.</param>
        /// <returns>Un booleano indicando si se creo o no el acceso directo.</returns>
        public Boolean CrearAccesoDirectoEscritorio(string nombreAccesoDirecto, string rutaArchivoDestino, string descripcion)
        {
            string rutaEscritorio = Environment.GetFolderPath(Environment.SpecialFolder.CommonDesktopDirectory);
            string rutaAccesoDirecto = System.IO.Path.Combine(rutaEscritorio, nombreAccesoDirecto);
            WshShell shell = new WshShell();
            IWshShortcut shortcut = (IWshShortcut)shell.CreateShortcut(rutaAccesoDirecto);

            shortcut.Description = descripcion;
            shortcut.TargetPath = rutaArchivoDestino;
            shortcut.Save();

            var app = new FileInfo(rutaAccesoDirecto);
            return app.Exists;
        }

        /// <summary>
        /// Verifica si la aplicación ya esta instalada.
        /// </summary>
        /// <returns>Un booleano indicando si la aplicación ya esta instalada o no.</returns>
        public Boolean ExisteApp()
        {
            var app = new FileInfo(System.IO.Path.Combine(Properties.Settings.Default.RUTA_LOCAL,
                Properties.Settings.Default.SRCW_APP));
            return app.Exists;
        }

        /// <summary>
        /// Verifica si se cumplen los requisitos necesarios para instalar la app.
        /// </summary>
        /// <returns>Un booleano indicando si se puede o no instalar la app.</returns>
        public Boolean PuedeInstalarApp()
        {
            var puedeInstalarApp = !ExisteApp()
                && CheckProgramaInstalado(Utilidades.GetNombreProgramaInstalado("JAVA"))
                && CheckProgramaInstalado(Utilidades.GetNombreProgramaInstalado("FTR"))
                && CheckProgramaInstalado(Utilidades.GetNombreProgramaInstalado("VISUALC"))
                && CheckProgramaInstalado(Utilidades.GetNombreProgramaInstalado("WACON_DRIVER"))
                && CheckProgramaInstalado(Utilidades.GetNombreProgramaInstalado("WACON_SDK"));

            return puedeInstalarApp;
        }

        /// <summary>
        /// Si ya existe la apppregunta al usuario si desea
        /// eliminarla y en caso afirmativo la borra.
        /// </summary>
        /// <returns>Un boleano indicando si se ha borrado o no la app.</returns>
        public Boolean BorrarApp()
        {
            var app = new FileInfo(System.IO.Path.Combine(Properties.Settings.Default.RUTA_LOCAL,
                Properties.Settings.Default.SRCW_APP));
            var appConfig = new FileInfo(System.IO.Path.Combine(Properties.Settings.Default.RUTA_LOCAL,
                Properties.Settings.Default.SRCW_APP_CONFIG));
            var appJnlp = new FileInfo(System.IO.Path.Combine(Properties.Settings.Default.RUTA_LOCAL,
                Properties.Settings.Default.SRCW_APP_JNLP));
            string rutaEscritorio = Environment.GetFolderPath(Environment.SpecialFolder.CommonDesktopDirectory);
            var accesoDirecto = new FileInfo(System.IO.Path.Combine(rutaEscritorio, Properties.Settings.Default.SRCW_APP_ACCESO_DIRECTO));
            bool borrada = false;

            if (app.Exists)
            {
                var respuesta = MessageBox.Show("¿Desea desinstalar el aplicativo cliente de Registro Civil?"
                    , "Aplicativo instalado", MessageBoxButtons.YesNo, MessageBoxIcon.Question);
                if (respuesta == System.Windows.Forms.DialogResult.Yes)
                {
                    app.Delete();
                    if (accesoDirecto.Exists)
                    {
                        accesoDirecto.Delete();   
                    }
                    if(appConfig.Exists)
                    {
                        appConfig.Delete();
                    }
                    if (appJnlp.Exists)
                    {
                        appJnlp.Delete();
                    }
                    borrada = true;
                }
            }
            return borrada;
        }

        /// <summary>
        /// Elimina la app anterior.
        /// </summary>
        public void BorrarAppAnterior()
        {
            var appAnterior = new FileInfo(System.IO.Path.Combine(Properties.Settings.Default.RUTA_LOCAL,
                Properties.Settings.Default.SRCW_APP_ANTERIOR));
            string rutaEscritorio = Environment.GetFolderPath(Environment.SpecialFolder.Desktop);
            var accesoDirecto = new FileInfo(System.IO.Path.Combine(rutaEscritorio, Properties.Settings.Default.SRCW_APP_ACCESO_DIRECTO));
            if (appAnterior.Exists)
            {
                appAnterior.Delete();
                if (accesoDirecto.Exists)
                {
                    accesoDirecto.Delete();
                }
            }
        }

        /// <summary>
        /// Verifica si ya existe el acceso directo a la app.
        /// </summary>
        /// <returns>Un booleano indicando si exsite o no el acceso directo.</returns>
        public Boolean ExisteAccesoDirecto()
        {             
            string rutaEscritorio = Environment.GetFolderPath(Environment.SpecialFolder.Desktop);
            var accesoDirecto = new FileInfo(System.IO.Path.Combine(rutaEscritorio, Properties.Settings.Default.SRCW_APP_ACCESO_DIRECTO));
            return accesoDirecto.Exists;
        }

        /// <summary>
        /// Instala la app y los archivos necesarios para su funcionamiento.
        /// </summary>
        /// <returns>Un booleano indicando si el proceso fue o no exitoso.</returns>
        public Boolean InstalarApp()
        {
            Descargas descargasFTP = new Descargas();
            FrmEspera frmEsperando = new FrmEspera();
            frmEsperando.SetLblTitulo("Instalando aplicación");
            frmEsperando.SetTitulo("Instalando");
            bool hecho;
            BorrarAppAnterior();
            try
            {
                Task taskCargando = Task.Factory.StartNew(frmEsperando.ShowDialog);

                var so64 = Environment.Is64BitOperatingSystem;

                var rutaInstaladores = System.IO.Path.Combine(Properties.Settings.Default.RUTA_LOCAL,
                    Properties.Settings.Default.RUTA_LOCAL_INSTALADORES);

                var dllZip = so64 ? Properties.Settings.Default.DLL_X64 : Properties.Settings.Default.DLL_X86;
                
                Task taskDescargando = Task.Factory.StartNew(()=> descargasFTP.DownloadSFTPFile(Properties.Settings.Default.RUTA_LOCAL,
                    Properties.Settings.Default.SRCW_APP));
                taskDescargando.Wait();

                taskDescargando = Task.Factory.StartNew(() => descargasFTP.DownloadSFTPFile(Properties.Settings.Default.RUTA_LOCAL,
                    Properties.Settings.Default.SRCW_APP_CONFIG));
                taskDescargando.Wait();

                taskDescargando = Task.Factory.StartNew(() => descargasFTP.DownloadSFTPFile(Properties.Settings.Default.RUTA_LOCAL,
                    Properties.Settings.Default.SRCW_APP_JNLP));
                taskDescargando.Wait();

                taskDescargando = Task.Factory.StartNew(() => descargasFTP.DownloadSFTPFile(rutaInstaladores, dllZip));
                taskDescargando.Wait();

                taskDescargando = Task.Factory.StartNew(() => descargasFTP.DownloadSFTPFile(rutaInstaladores,
                    Properties.Settings.Default.IMAGE_ZIP));
                taskDescargando.Wait();

                taskDescargando = Task.Factory.StartNew(() => descargasFTP.DownloadSFTPFile(rutaInstaladores,
                    Properties.Settings.Default.ICEDTEA_CONFIG));
                taskDescargando.Wait();

                taskDescargando = Task.Factory.StartNew(() => descargasFTP.DownloadSFTPFile(rutaInstaladores,
                    Properties.Settings.Default.SECURITY_JAVA));
                taskDescargando.Wait();

                
                Descompresor descompresor = new Descompresor();

                var rutaDllZip = System.IO.Path.Combine(rutaInstaladores, dllZip);
                var rutaImageZip = System.IO.Path.Combine(rutaInstaladores, Properties.Settings.Default.IMAGE_ZIP);
                var rutaSecurityzip = System.IO.Path.Combine(rutaInstaladores, Properties.Settings.Default.SECURITY_JAVA);
                var rutaIcedteaConfig = System.IO.Path.Combine(rutaInstaladores, Properties.Settings.Default.ICEDTEA_CONFIG);
                var rutaUserProfile = Environment.GetFolderPath(Environment.SpecialFolder.UserProfile);
                var rutaCarpetaIcedTeaConfig = System.IO.Path.Combine(rutaUserProfile,
                    Properties.Settings.Default.RUTA_LOCAL_ICEDTEA_CONFIG);

                descompresor.Unzip(rutaDllZip, Environment.GetEnvironmentVariable("windir"));

                descompresor.Unzip(rutaImageZip, Properties.Settings.Default.RUTA_LOCAL);

                descompresor.Unzip(rutaIcedteaConfig, rutaCarpetaIcedTeaConfig);

                List<String> rutasAppData = Utilidades.GetAppFolders();
                foreach(string rutaAppData in rutasAppData)
                {
                    var rutaCarpetaSecurity = System.IO.Path.Combine(rutaAppData,
                    Properties.Settings.Default.RUTA_LOCAL_SECURITY);
                    descompresor.Unzip(rutaSecurityzip, rutaCarpetaSecurity);
                }

                var app = new FileInfo(System.IO.Path.Combine(Properties.Settings.Default.RUTA_LOCAL,
                    Properties.Settings.Default.SRCW_APP));

                hecho = app.Exists;
                frmEsperando.Invoke(new MethodInvoker(frmEsperando.Dispose));
            }
            catch (DirectoryNotFoundException e)
            {
                Console.WriteLine(e);
                MessageBox.Show("No encontro la carpeta local", "Error al descargar", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                frmEsperando.Dispose();
                hecho = false;
            }
            catch (System.Net.Sockets.SocketException)
            {
                MessageBox.Show("Error al conectar con el servidor", "Error al descargar", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                frmEsperando.Dispose();
                hecho = false;
            }
            catch (Renci.SshNet.Common.SftpPathNotFoundException)
            {
                MessageBox.Show("No se encuentra la ruta remota", "Error al descargar", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                frmEsperando.Dispose();
                hecho = false;
            }
            catch (Renci.SshNet.Common.SshConnectionException)
            {
                MessageBox.Show("Error al conectar con el servidor", "Error al descargar", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                frmEsperando.Dispose();
                hecho = false;
            }
            return hecho;
        }

        /// <summary>
        /// Crea la variable de entorno JRE_HOME
        /// </summary>
        public void CrearVariableEntornoJRE(dynamic objeto)
        {
            
            string registry_key = @"SOFTWARE\Microsoft\Windows\CurrentVersion\Uninstall";
            using (Microsoft.Win32.RegistryKey key = Registry.LocalMachine.OpenSubKey(registry_key))
            {
                string nombreJreInstalado = objeto.nombreInstalado;
                foreach (string subkey_name in key.GetSubKeyNames())
                {
                    using (RegistryKey subkey = key.OpenSubKey(subkey_name))
                    {
                        if (subkey.GetValue("DisplayName") != null
                            && subkey.GetValue("DisplayName").ToString().Contains(nombreJreInstalado))
                        {
                            Environment.SetEnvironmentVariable("JRE_HOME", subkey.GetValue("InstallLocation").ToString(), EnvironmentVariableTarget.Machine);
                            break;
                        }
                    }

                }
            }

            
            
        }
    }
}
