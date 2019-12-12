package com.tora.backend.image.opencv;

import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.Size;
import org.opencv.highgui.HighGui;
import org.opencv.imgproc.Imgproc;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;

/**
 * Created by SEGEVM on 8/20/2019.
 */
public class OpenCVStaticMethods {
    public static BufferedImage mat2Img(Mat in)
    {
        BufferedImage out;
        int w=in.cols();
        int h=in.rows();
        byte[] data = new byte[w * h * (int)in.elemSize()];
        int type;
        in.get(0, 0, data);
        type = BufferedImage.TYPE_BYTE_BINARY;
        out = new BufferedImage(w, h, type);
        out.getRaster().setDataElements(0, 0, w, h, data);
        return out;
    }
    public static Mat convertBufferedImageToMat(BufferedImage image) {
        byte[] pixels = ((DataBufferByte) image.getRaster().getDataBuffer()).getData();
        Mat mat=new Mat(image.getHeight(),image.getWidth(),CvType.CV_8UC3);
        mat.put(0, 0, pixels);
        return mat;
    }
    public static Mat img2Mat(BufferedImage in)
    {
        Mat out;
        byte[] data;
        int r, g, b;
        int w=in.getWidth();
        int h=in.getHeight();
        out = new Mat(h,w, CvType.CV_8UC1);
        data = new byte[w * h * (int)out.elemSize()];
        int[] dataBuff = in.getRGB(0, 0, w, h, null, 0, w);
        for(int i = 0; i < dataBuff.length; i++)
        {
            if (dataBuff[i]==-16777216) {
                data[i]=0;
            } else {
                data[i]=-1;
            }
        }
        out.put(0, 0, data);
        return out;
    }

    public static Mat toBlackWhite(Mat source, int threshold) {
        Mat gray = new Mat();
        if (source.channels() == 3)
        {
            Imgproc.cvtColor(source, gray, Imgproc.COLOR_BGR2GRAY);
        }
        else
        {
            gray = source;
        }
        Mat bw = new Mat();
        Imgproc.threshold(gray,bw,threshold, 255, Imgproc.THRESH_BINARY);
        return bw;
    }

    public static Mat resizeMat(Mat source, float factor) {
        Mat target = new Mat();
        Size size=source.size();
        Size newSize=new Size((int)(size.width*factor),(int)(size.height*factor));
        Imgproc.resize(source,target,newSize);
        return target;
    }

    public static void showWaitDestroy(String winname, Mat img) {
        HighGui.imshow(winname, img);
        HighGui.moveWindow(winname, 100, 100);

        HighGui.waitKey(0);
        HighGui.destroyWindow(winname);
    }
}
