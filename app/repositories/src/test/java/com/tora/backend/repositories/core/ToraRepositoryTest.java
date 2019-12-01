package com.tora.backend.repositories.core;

import com.tora.backend.domain.model.ComparableImageData;
import org.junit.Before;
import org.junit.Test;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Created by SEGEVM on 10/6/2019.
 */
public class ToraRepositoryTest extends JPanel {
    ToraRepositoryImpl toraRepository;
    private static int IMAGE_WIDTH=100;
    private static int IMAGE_HEIGHT=100;
    private BufferedImage image;

    public static void main(String[] args) {
        JFrame frame = new JFrame();
        frame.getContentPane().add(new ToraRepositoryTest());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(IMAGE_WIDTH, IMAGE_HEIGHT+60);
        frame.setVisible(true);
    }

    public ToraRepositoryTest() {
        toraRepository=new ToraRepositoryImpl(null);
        testGetImages();
    }
    @Before
    public void setUp() throws Exception {
        toraRepository=new ToraRepositoryImpl(null);
        /*toraRepository=mock(ToraRepositoryImpl.class);
        Mockito.when(toraRepository.getTenant()).thenReturn("segev3");
        Mockito.when(toraRepository.getLetterImagesList(3)).thenCallRealMethod();*/
    }

    @Test
    public void testGetImages() {
        List<ComparableImageData> list=toraRepository.getUploadResponse(3).getListOfLetters();
        int count=0;
        for (ComparableImageData comparableImageData : list) {
            count++;
            if (count==480) {
                image=comparableImageData.getImage();
            }
        }

        JFrame frame = new JFrame();
        frame.getContentPane().add(this);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(IMAGE_WIDTH, IMAGE_HEIGHT+60);
        frame.setVisible(true);
    }


    public void paint(Graphics g) {
        g.drawImage(image, 0,0,this);
    }
}
