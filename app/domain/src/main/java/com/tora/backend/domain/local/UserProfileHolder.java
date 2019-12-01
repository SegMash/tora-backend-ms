package com.tora.backend.domain.local;

import com.tora.backend.domain.model.enums.NosachType;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.util.LinkedList;
import java.util.List;

/**
 * Created by SEGEVM on 7/21/2019.
 */
@Service
public class UserProfileHolder {

    public class UserProfile implements Cloneable{
        BufferedImage grayImage;
        NosachType nosachType;
        long numOfLines;
        int minSpaceBetweenWords;
        int extraWrittenOnSpaceSize;
        int imageThreshold;
        List<Float> angleOfImageList;
        int averageOfLetterWidth=0;
        int maxOfLetterHeight;
        int tagWidth;
        float commonFactor;
        int spaceBetweenLines;
        int maxHeightSubLetter=63;
        boolean toRemoveTags=false;
        boolean debug=false;
        boolean doClassify=false;
        int dirtySize=100;

        public UserProfile() {
        }

        @Override
        public Object clone() throws CloneNotSupportedException {
            return super.clone();
        }

        @Override
        public String toString() {
            return "UserProfile{" +
                    "grayImage=" + grayImage +
                    ", nosachType=" + nosachType +
                    ", numOfLines=" + numOfLines +
                    ", minSpaceBetweenWords=" + minSpaceBetweenWords +
                    ", extraWrittenOnSpaceSize=" + extraWrittenOnSpaceSize +
                    ", imageThreshold=" + imageThreshold +
                    ", angleOfImageList=" + angleOfImageList +
                    ", averageOfLetterWidth=" + averageOfLetterWidth +
                    ", maxOfLetterHeight=" + maxOfLetterHeight +
                    ", tagWidth=" + tagWidth +
                    ", commonFactor=" + commonFactor +
                    ", spaceBetweenLines=" + spaceBetweenLines +
                    ", maxHeightSubLetter=" + maxHeightSubLetter +
                    ", toRemoveTags=" + toRemoveTags +
                    ", debug=" + debug +
                    ", doClassify=" + doClassify +
                    '}';
        }

        public long getNumOfLines() {
            return numOfLines;
        }

        public NosachType getNosachType() {
            return nosachType;
        }

        public void setNosachType(NosachType nosachType) {
            this.nosachType = nosachType;
        }

        public int getMinSpaceBetweenWords() {
            return minSpaceBetweenWords;
        }

        public void setMinSpaceBetweenWords(int minSpaceBetweenWords) {
            this.minSpaceBetweenWords = minSpaceBetweenWords;
        }

        public int getExtraWrittenOnSpaceSize() {
            return extraWrittenOnSpaceSize;
        }

        public void setExtraWrittenOnSpaceSize(int extraWrittenOnSpaceSize) {
            this.extraWrittenOnSpaceSize = extraWrittenOnSpaceSize;
        }

        public BufferedImage getGrayImage() {
            return grayImage;
        }

        public void setGrayImage(BufferedImage grayImage) {
            this.grayImage = grayImage;
        }

        public void setNumOfLines(long numOfLines) {
            this.numOfLines = numOfLines;
        }

        public int getImageThreshold() {
            return imageThreshold;
        }

        public void setImageThreshold(int imageThreshold) {
            this.imageThreshold = imageThreshold;
        }

        public List<Float> getAngleOfImageList() {
            return angleOfImageList;
        }

        public void setAngleOfImageList(List<Float> angleOfImageList) {
            this.angleOfImageList = angleOfImageList;
        }

        public boolean isDebug() {
            return debug;
        }

        public void setDebug(boolean debug) {
            this.debug = debug;
        }

        public int getAverageOfLetterWidth() {
            return averageOfLetterWidth;
        }

        public void setAverageOfLetterWidth(int averageOfLetterWidth) {
            this.averageOfLetterWidth = averageOfLetterWidth;
        }

        public int getMaxOfLetterHeight() {
            return maxOfLetterHeight;
        }

        public void setMaxOfLetterHeight(int maxOfLetterHeight) {
            this.maxOfLetterHeight = maxOfLetterHeight;
        }

        public int getTagWidth() {
            return tagWidth;
        }

        public void setTagWidth(int tagWidth) {
            this.tagWidth=tagWidth;
        }

        public float getCommonFactor() {
            return commonFactor;
        }

        public void setCommonFactor(float commonFactor) {
            this.commonFactor = commonFactor;
        }

        public int getSpaceBetweenLines() {
            return spaceBetweenLines;
        }

        public void setSpaceBetweenLines(int spaceBetweenLines) {
            this.spaceBetweenLines = spaceBetweenLines;
        }

        public boolean isToRemoveTags() {
            return toRemoveTags;
        }

        public void setToRemoveTags(boolean toRemoveTags) {
            this.toRemoveTags = toRemoveTags;
        }

        public int getMaxHeightSubLetter() {
            return maxHeightSubLetter;
        }

        public void setMaxHeightSubLetter(int maxHeightSubLetter) {
            this.maxHeightSubLetter = maxHeightSubLetter;
        }

        public boolean isDoClassify() {
            return doClassify;
        }

        public void setDoClassify(boolean doClassify) {
            this.doClassify = doClassify;
        }

        public int getDirtySize() {
            return dirtySize;
        }

        public void setDirtySize(int dirtySize) {
            this.dirtySize = dirtySize;
        }
    }

    public final ThreadLocal<UserProfile> userThreadLocal = new ThreadLocal<>();

    public void setNumOfLines(long numOfLines) {
        UserProfile userProfile=userThreadLocal.get();
        if (userProfile==null) {
            userProfile=new UserProfile();
        }
        userProfile.setNumOfLines((int)numOfLines);
        userThreadLocal.set(userProfile);
    }

    public void setNosachType(NosachType nosachType) {
        UserProfile userProfile=userThreadLocal.get();
        if (userProfile==null) {
            userProfile=new UserProfile();
        }
        userProfile.setNosachType(nosachType);
        userThreadLocal.set(userProfile);
    }

    public void setExtraWrittenOnSpaceSize(int extraWrittenOnSpaceSize) {
        UserProfile userProfile=userThreadLocal.get();
        if (userProfile==null) {
            userProfile=new UserProfile();
        }
        userProfile.setExtraWrittenOnSpaceSize(extraWrittenOnSpaceSize);
        userThreadLocal.set(userProfile);
    }

    public void setMinSpaceBetweenWords(int minSpaceBetweenWords) {
        UserProfile userProfile=userThreadLocal.get();
        if (userProfile==null) {
            userProfile=new UserProfile();
        }
        userProfile.setMinSpaceBetweenWords(minSpaceBetweenWords);
        userThreadLocal.set(userProfile);
    }

    public void resetAngleOfImageList() {
        UserProfile userProfile=userThreadLocal.get();
        if (userProfile==null) {
            userProfile=new UserProfile();
        }
        userProfile.setAngleOfImageList(new LinkedList<Float>());
        userThreadLocal.set(userProfile);
    }
    public void addAngleOfImageList(float angleOfImage) {
        UserProfile userProfile=userThreadLocal.get();
        if (userProfile==null) {
            userProfile=new UserProfile();
        }
        List<Float> list=userProfile.getAngleOfImageList();
        if (list==null) {
            list=new LinkedList<Float>();
        }
        list.add(angleOfImage);
        userProfile.setAngleOfImageList(list);
        userThreadLocal.set(userProfile);
    }

    public void setGrayImage(BufferedImage grayImage) {
        UserProfile userProfile = userThreadLocal.get();
        if (userProfile == null) {
            userProfile = new UserProfile();
        }
        userProfile.setGrayImage(grayImage);
        userThreadLocal.set(userProfile);
    }

    public void setImageThreshold(int imageThreshold) {
        UserProfile userProfile = userThreadLocal.get();
        if (userProfile == null) {
            userProfile = new UserProfile();
        }
        userProfile.setImageThreshold(imageThreshold);
        userThreadLocal.set(userProfile);
    }

    public void setSpaceBetweenLines(int spaceBetweenLines) {
        UserProfile userProfile = userThreadLocal.get();
        if (userProfile == null) {
            userProfile = new UserProfile();
        }
        userProfile.setSpaceBetweenLines(spaceBetweenLines);
        userThreadLocal.set(userProfile);
    }

    public void setDebug(boolean debug) {
        UserProfile userProfile = userThreadLocal.get();
        if (userProfile == null) {
            userProfile = new UserProfile();
        }
        userProfile.setDebug(debug);
        userThreadLocal.set(userProfile);
    }

    public void setAverageOfLetterWidth(int averageOfLetterWidth) {
        UserProfile userProfile = userThreadLocal.get();
        if (userProfile == null) {
            userProfile = new UserProfile();
        }
        userProfile.setAverageOfLetterWidth(averageOfLetterWidth);
        userThreadLocal.set(userProfile);
    }

    public void setMaxOfLetterHeight(int maxOfLetterHeight) {
        UserProfile userProfile = userThreadLocal.get();
        if (userProfile == null) {
            userProfile = new UserProfile();
        }
        userProfile.setMaxOfLetterHeight(maxOfLetterHeight);
        userThreadLocal.set(userProfile);
    }

    public void setTagWidth(int tagWidth) {
        UserProfile userProfile = userThreadLocal.get();
        if (userProfile == null) {
            userProfile = new UserProfile();
        }
        userProfile.setTagWidth(tagWidth);
        userThreadLocal.set(userProfile);
    }

    public void setCommonFactor(float commonFactor) {
        UserProfile userProfile = userThreadLocal.get();
        if (userProfile == null) {
            userProfile = new UserProfile();
        }
        userProfile.setCommonFactor(commonFactor);
        userThreadLocal.set(userProfile);
    }

    public void setToRemoveTags(boolean toRemoveTags) {
        UserProfile userProfile = userThreadLocal.get();
        if (userProfile == null) {
            userProfile = new UserProfile();
        }
        userProfile.setToRemoveTags(toRemoveTags);
        userThreadLocal.set(userProfile);
    }

    public void setMaxHeightSubLetter(int maxHeightSubLetter) {
        UserProfile userProfile = userThreadLocal.get();
        if (userProfile == null) {
            userProfile = new UserProfile();
        }
        userProfile.setMaxHeightSubLetter(maxHeightSubLetter);
        userThreadLocal.set(userProfile);
    }

    public void setDirtySize(int dirtySize) {
        UserProfile userProfile = userThreadLocal.get();
        if (userProfile == null) {
            userProfile = new UserProfile();
        }
        userProfile.setDirtySize(dirtySize);
        userThreadLocal.set(userProfile);
    }

    public void setDoClassify(boolean doClassify) {
        UserProfile userProfile = userThreadLocal.get();
        if (userProfile == null) {
            userProfile = new UserProfile();
        }
        userProfile.setDoClassify(doClassify);
        userThreadLocal.set(userProfile);
    }
    public UserProfile getUserProfile() {
        return userThreadLocal.get();
    }

    public void setUserProfile(UserProfile userProfile) {
        userThreadLocal.set(userProfile);
    }


}
