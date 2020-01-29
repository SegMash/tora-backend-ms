package com.tora.backend.domain.local;

import com.tora.backend.domain.model.enums.NosachType;
import org.springframework.stereotype.Service;

import java.util.LinkedList;
import java.util.List;

/**
 * Created by SEGEVM on 7/21/2019.
 */
@Service
public class UserProfileHolder {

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

    /*public void setDoClassify(boolean doClassify) {
        UserProfile userProfile = userThreadLocal.get();
        if (userProfile == null) {
            userProfile = new UserProfile();
        }
        userProfile.setDoClassify(doClassify);
        userThreadLocal.set(userProfile);
    }
*/
    public void setMinCorrectChance(float minCorrectChance) {
        UserProfile userProfile = userThreadLocal.get();
        if (userProfile == null) {
            userProfile = new UserProfile();
        }
        userProfile.setMinCorrectChance(minCorrectChance);
        userThreadLocal.set(userProfile);
    }

    public UserProfile getUserProfile() {
        return userThreadLocal.get();
    }

    public void setUserProfile(UserProfile userProfile) {
        userThreadLocal.set(userProfile);
    }


}
