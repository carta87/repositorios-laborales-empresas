using System;
using System.IO;
using System.Windows.Forms;
using InstaladorSRCW.Vista;
using Renci.SshNet;
using Renci.SshNet.Sftp;
//Autor Santiago Polo
//Fecha:  2019-10-19
namespace InstaladorSRCW.Control
{
    /// <summary>
    /// Clase encargada de realizar las descargas de los arcivos desde el ftp.
    /// </summary>
    public class Descargas
    {
        /// <summary>
        /// Metodo que realiza la descarga de un archivo desde el ftp.
        /// </summary>
        /// <param name="rutaLocal">La ruta donde se guardara el archivo descargado, si no existe se crea.</param>
        /// <param name="nombreArchivoRemoto">El nombre del archivo a descargar.</param>
        public Boolean DownloadSFTPFile(string rutaLocal, string nombreArchivoRemoto)
        {
            Descifrado descifrado = new Descifrado();
            string usuario =  descifrado.Descifrar(Properties.Settings.Default.RUTA_1);
            string password = descifrado.Descifrar(Properties.Settings.Default.RUTA_2);
            SftpClient sftp = null;
            try
            {
                sftp = new SftpClient(Properties.Settings.Default.URL_FTP, usuario, password);
                {
                    sftp.Connect();
                    Utilidades.CrearFolder(rutaLocal);
                    using (Stream fileStream = File.OpenWrite(rutaLocal + nombreArchivoRemoto))
                    {
                        string remote = Properties.Settings.Default.RUTA_REMOTA + nombreArchivoRemoto;
                        Console.WriteLine(Properties.Settings.Default.RUTA_REMOTA + nombreArchivoRemoto);
                        SftpFileAttributes atributos = sftp.GetAttributes(Properties.Settings.Default.RUTA_REMOTA + nombreArchivoRemoto);
                        sftp.DownloadFile(Properties.Settings.Default.RUTA_REMOTA + nombreArchivoRemoto, fileStream);
                    }
                    sftp.Disconnect();
                    return true;
                }
            }
            catch (Exception e)
            {
                MessageBox.Show(e.Message , "Error al descargar ("+sftp.ConnectionInfo.Host+")", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                return false;
            }
        }
    }
}