package com.tora.backend.common;

import org.apache.tomcat.util.codec.binary.Base64;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Created by SEGEVM on 7/17/2019.
 */
public class CommonMethods {
    private final static String EMPTY_STRING="";
    public static boolean isEmpty(String string) {
        if (null==string || string.trim().length()==0) {
            return true;
        }
        return false;
    }

    public static boolean isEmpty(List list) {
        if (list!=null && list.size()>0) {
            return false;
        }
        return true;
    }

    public static boolean isEmpty(Map map) {
        if (map!=null && map.size()>0) {
            return false;
        }
        return true;
    }

    public static BufferedImage getBufferedImage(byte[] imageBytes) {
        ByteArrayInputStream bais = new ByteArrayInputStream(imageBytes);
        try {
            return ImageIO.read(bais);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static byte[] getImageBytes(BufferedImage bufferedImage) {
        ByteArrayOutputStream bos=new ByteArrayOutputStream();
        try {
            ImageIO.write(bufferedImage, "png", bos);
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
        return bos.toByteArray();
    }

    public static String getEmptyString() {
        return EMPTY_STRING;
    }

    public static String getEncodedBytesAsString(byte[] bytes) {
        return new String(Base64.encodeBase64(bytes));
    }

}
