/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.irg;

import com.icafe4j.image.ImageColorType;
import com.icafe4j.image.ImageParam;
import com.icafe4j.image.options.TIFFOptions;
import com.icafe4j.image.quant.DitherMatrix;
import com.icafe4j.image.quant.DitherMethod;
import com.icafe4j.image.tiff.TIFFTweaker;
import com.icafe4j.image.tiff.TiffFieldEnum;
import com.icafe4j.io.FileCacheRandomAccessOutputStream;
import com.icafe4j.io.RandomAccessOutputStream;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;

/**
 * Clase para generar la imegenes TIFF a patir de los PDF de registrop civil
 *
 * @author LEONARDO HERRERA ROJAS
 */
public class Proceso {

    public Proceso() {
    }

    /**
     * Generar la imagen en la ruta PDF seleccionada
     *
     * @param rutaPdf Ruta del PDF
     * @param rutaImagen Ruta de la imagen generada
     * @return resultado del proceso
     */
    public String generarImagen(String rutaPdf, String rutaImagen) {
        try {

            PDDocument pdf = PDDocument.load(new File(rutaPdf));
            BufferedImage[] images = new BufferedImage[pdf.getNumberOfPages()];
            PDFRenderer pdfRenderer = new PDFRenderer(pdf);

            for (int i = 0; i < images.length; i++) {
                PDPage page = (PDPage) pdf.getDocumentCatalog().getPages().get(i);
                BufferedImage image;

                try {
                    images[i] = pdfRenderer.renderImageWithDPI(i, 190, ImageType.GRAY);

                } catch (IOException e) {
                    Logger.getLogger(Proceso.class.getName()).log(Level.SEVERE, null, e);
                    return e.getMessage();
                }
            }

            FileOutputStream fos = new FileOutputStream(rutaImagen);
            RandomAccessOutputStream rout = new FileCacheRandomAccessOutputStream(fos);

            TIFFOptions tiffOptions = new TIFFOptions();
            tiffOptions.setTiffCompression(TiffFieldEnum.Compression.CCITTFAX4);
            tiffOptions.setResolutionUnit(TiffFieldEnum.ResolutionUnit.RESUNIT_INCH);
            tiffOptions.setXResolution(200);
            tiffOptions.setYResolution(200);

            ImageParam.ImageParamBuilder builder = ImageParam.getBuilder();

            builder.imageOptions(tiffOptions);
            builder.colorType(ImageColorType.BILEVEL).ditherMatrix(DitherMatrix.getBayer8x8Default()).applyDither(true).ditherMethod(DitherMethod.FLOYD_STEINBERG);

            ImageParam[] param = new ImageParam[1];
            param[0] = builder.build();
            TIFFTweaker.writeMultipageTIFF(rout, param, images);
            rout.close();
            fos.close();
            pdf.close();

            return "OK";

        } catch (IOException e) {

            Logger.getLogger(Proceso.class.getName()).log(Level.SEVERE, null, e);
            return e.getMessage();
        }

    }

}
