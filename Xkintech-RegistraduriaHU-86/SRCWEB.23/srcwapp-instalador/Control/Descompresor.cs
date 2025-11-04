using System;
using System.IO;
using System.Threading;

//Autor Santiago Polo
//Fecha:  2019-10-19

namespace InstaladorSRCW.Control
{
    /// <summary>
    /// Clase encargada de descomprimir los archivos zip.
    /// </summary>
    public class Descompresor
    {

        /// <summary>
        /// Metodo que descomprime un archivo zip.
        /// </summary>
        /// <param name="zipFile">File to unzip</param>
        /// <param name="folderPath">Folder to put the unzipped files</param>
        public void Unzip(string zipFile, string folderPath)
        {
            if (!File.Exists(zipFile))
                throw new FileNotFoundException();

            if (!Directory.Exists(folderPath))
                Directory.CreateDirectory(folderPath);

            var shellAppType = Type.GetTypeFromProgID("Shell.Application");
            var oShell = Activator.CreateInstance(shellAppType);
            var destinationFolder = (Shell32.Folder)shellAppType.InvokeMember("NameSpace", System.Reflection.BindingFlags.InvokeMethod, null, oShell, new object[] { folderPath });
            var sourceFile = (Shell32.Folder)shellAppType.InvokeMember("NameSpace", System.Reflection.BindingFlags.InvokeMethod, null, oShell, new object[] { zipFile });

            foreach (var file in sourceFile.Items())
            {
                destinationFolder.CopyHere(file, 4 | 16);
            }
        }
    }
}
