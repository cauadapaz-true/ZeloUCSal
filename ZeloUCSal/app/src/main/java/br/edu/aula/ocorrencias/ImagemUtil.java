package br.edu.aula.ocorrencias;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;

import java.io.IOException;

public class ImagemUtil {

    public static Bitmap carregar(String caminho, int tamanhoAlvo) {
        BitmapFactory.Options opcoes = new BitmapFactory.Options();
        opcoes.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(caminho, opcoes);
        if (opcoes.outWidth <= 0 || opcoes.outHeight <= 0) return null;

        int fator = 1;
        while (opcoes.outWidth / (fator * 2) >= tamanhoAlvo
                && opcoes.outHeight / (fator * 2) >= tamanhoAlvo) {
            fator *= 2;
        }

        opcoes.inJustDecodeBounds = false;
        opcoes.inSampleSize = fator;
        Bitmap bitmap = BitmapFactory.decodeFile(caminho, opcoes);
        if (bitmap == null) return null;
        return corrigirRotacao(bitmap, caminho);
    }

    private static Bitmap corrigirRotacao(Bitmap bitmap, String caminho) {
        int graus;
        try {
            ExifInterface exif = new ExifInterface(caminho);
            int orientacao = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL);
            switch (orientacao) {
                case ExifInterface.ORIENTATION_ROTATE_90:
                    graus = 90;
                    break;
                case ExifInterface.ORIENTATION_ROTATE_180:
                    graus = 180;
                    break;
                case ExifInterface.ORIENTATION_ROTATE_270:
                    graus = 270;
                    break;
                default:
                    graus = 0;
            }
        } catch (IOException e) {
            return bitmap;
        }
        if (graus == 0) return bitmap;

        Matrix matriz = new Matrix();
        matriz.postRotate(graus);
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(),
                matriz, true);
    }
}
