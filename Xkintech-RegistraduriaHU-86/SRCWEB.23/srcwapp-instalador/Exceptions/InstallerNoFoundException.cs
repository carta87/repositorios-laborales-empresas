

using System;
//Autor: Santiago Polo
namespace InstaladorSRCW.Exceptions
{
    //<sumary>
    //Se crea para mostrar la excepxion cunado no se encuentra el instalador.
    //<sumary>
    class InstallerNoFoundException : Exception
    {
        public InstallerNoFoundException(string nombrePrograma)
        : base(String.Format("No se encuentra el instalador: {0}", nombrePrograma))
        {

        }
    }
}
