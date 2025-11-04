using System;
using System.IO;
using System.Security.Cryptography;
using System.Text;
using System.Windows.Forms;

//Autor Santiago Polo
//Fecha:  2019-10-19
namespace InstaladorSRCW.Control
{
    class Descifrado
    {

        public String Descifrar(String textoCifrado)
        {
            String result = "";
            try
            {
                RijndaelManaged rijn = new RijndaelManaged()
                {
                    Mode = CipherMode.ECB,
                    Padding = PaddingMode.Zeros
                };
                
                Encoding byteEncoder = Encoding.Default;
                byte[] llave = byteEncoder.GetBytes("c#urg0tsz-x^o*?k+0$*3%6ykcs^k4hl");
                byte[] vectorInicializacion = byteEncoder.GetBytes("jexse*moexrw=24d");


                using (MemoryStream msDecrypt = new MemoryStream(Convert.FromBase64String(textoCifrado)))
                {
                    using (ICryptoTransform decryptor = rijn.CreateDecryptor(llave, vectorInicializacion))
                    {
                        using (CryptoStream csDecrypt = new CryptoStream(msDecrypt, decryptor, CryptoStreamMode.Read))
                        {
                            using (StreamReader swDecrypt = new StreamReader(csDecrypt))
                            {
                                result = swDecrypt.ReadToEnd();
                            }
                        }
                    }
                }
                rijn.Clear();
            }
            catch (System.FormatException)
            {
                MessageBox.Show("Error al obtener los datos de conexión, comuniquese con soporte técnico.");
            }
            return result;
        }
    }
}
