package com.tora.backend.common;

import org.apache.tomcat.util.codec.binary.Base64;
import org.slf4j.Logger;

import javax.imageio.ImageIO;
import javax.management.JMException;
import javax.management.MBeanServer;
import javax.management.ObjectName;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.util.Collection;
import java.util.Map;

/**
 * Created by SEGEVM on 7/17/2019.
 */
public class CommonMethods {
    public final static String EMPTY_STRING="";
    public static boolean isEmpty(String string) {
        if (null==string || string.trim().length()==0) {
            return true;
        }
        return false;
    }

    public static boolean isEmpty(Collection collection) {
        if (collection!=null && collection.size()>0) {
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

    public static void logProgress(Logger logger, int step, int jump, int numOfSteps) {
        if (step % jump ==0 || step>=numOfSteps-1) {
            String msg="%d of %d have done.";
            logger.info(String.format(msg,step,numOfSteps));
        }

    }

    public static String formatMessage(String format, Collection<String> msgParams) {
        if (msgParams==null) {
            return format;
        }
        return String.format(format,msgParams.toArray());
    }


    public static String getMachineName() {
        MBeanServer mbeanServer = ManagementFactory.getPlatformMBeanServer();
        String pName;
        try {
            pName = (String) mbeanServer.getAttribute(new ObjectName("java.lang:type=Runtime"), "Name");
        } catch (JMException var4) {
            pName = "UNKNOWN";
        }
        pName = pName != null ? pName.split("@")[1] : "UNKNOWN";
        return pName;
    }
}
