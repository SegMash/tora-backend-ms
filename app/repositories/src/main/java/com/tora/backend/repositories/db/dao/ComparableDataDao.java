package com.tora.backend.repositories.db.dao;

import amten.ml.NeuralNetwork;
import com.tora.backend.common.CommonMethods;
import com.tora.backend.domain.messaging.StatusUpdateRequest;
import com.tora.backend.domain.messaging.TrainResults;
import com.tora.backend.domain.model.ComparableImageData;
import com.tora.backend.domain.model.LetterIndication;
import com.tora.backend.domain.model.enums.*;
import com.tora.backend.domain.response.ClassifyResponse;
import com.tora.backend.domain.response.LetterPlaceResponse;
import com.tora.backend.domain.response.LetterResponse;
import com.tora.backend.repositories.db.ConnectionFactory;
import com.tora.backend.security.api.SecurityManagerInt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.SerializationUtils;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.util.*;

import static com.tora.backend.common.CommonMethods.EMPTY_STRING;

/**
 * Created by SEGEVM on 12/13/2019.
 */
@Component
public class ComparableDataDao {
    private final ConnectionFactory connectionFactory;
    private final SecurityManagerInt securityManager;

    private final static String SET_DELIMITER=",";
    private final static String ENTRY_DELIMITER="#";

    @Autowired
    public ComparableDataDao(final ConnectionFactory connectionFactory,final SecurityManagerInt securityManager) {
        this.connectionFactory=connectionFactory;
        this.securityManager=securityManager;

    }

    public void deletePsnData(int psn) {
        try {
            String sql = "delete from letter_indication where letterindicationgroupref in (select letterIndicationsRef from comparable_data where xuserid=? and psn=?)";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setInt(2,psn);
            pst.executeUpdate();
            sql = "delete from comparable_data where xuserid=? and psn=?";
            pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setInt(2,psn);
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void insertComparableData(String comparableDataGroupRef, ComparableImageData comparableImageData) {
        try {
            String sql="Insert INTO comparable_data (uuid,xuserid,charType,xLeft,yTop,width,height,gridLeft,gridRight,gridTop,gridBottom,itemIdxInPage,psn,lineNum,letterIndicationsRef,comparableDataGroupRef,imageBytes) values(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
            PreparedStatement pst=connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,comparableImageData.getUuid());
            pst.setString(2,getXUserUID());
            pst.setInt(3,getCharInt(comparableImageData.getRepresentCharacter()));
            pst.setInt(4,comparableImageData.getxLeft());
            pst.setInt(5,comparableImageData.getyTop());
            pst.setInt(6,comparableImageData.getWidth());
            pst.setInt(7,comparableImageData.getHeight());
            pst.setInt(8,comparableImageData.getGridLeft());
            pst.setInt(9,comparableImageData.getGridRight());
            pst.setInt(10,comparableImageData.getGridTop());
            pst.setInt(11,comparableImageData.getGridBottom());
            pst.setInt(12,comparableImageData.getItemIdxInPage());
            pst.setInt(13,comparableImageData.getPsn());
            pst.setInt(14,comparableImageData.getLineNum());
            if (!CommonMethods.isEmpty(comparableImageData.getLetterIndications())) {
                String letterIndicationGroupRef=UUID.randomUUID().toString();
                pst.setString(15, letterIndicationGroupRef);
                for (LetterIndication letterIndication : comparableImageData.getLetterIndications()) {
                    insertLetterIndication(comparableImageData.getPsn(),letterIndicationGroupRef,letterIndication);
                }
            } else {
                pst.setString(15,CommonMethods.getEmptyString());
            }
            pst.setString(16,comparableDataGroupRef);
            pst.setBytes(17,comparableImageData.getImageBytes());
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void insertLetterIndication(int psn, String letterIndicationGroupRef, LetterIndication letterIndication) {
        try {
            String sql = "Insert INTO letter_indication (uuid,xuserid,psn,reasonenum,letterlist,startx,endx,starty,endy,commonpercent,mindistanceofletters,hidebydefault,letterindicationgroupref,comparabledatagroupref) values(?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1, letterIndication.getUuid());
            pst.setString(2, getXUserUID());
            pst.setInt(3, psn);
            pst.setString(4, letterIndication.getReasonEnum().name());
            pst.setString(5,getListAsString(letterIndication.getLetters()));
            pst.setInt(6,letterIndication.getStartX());
            pst.setInt(7,letterIndication.getEndX());
            pst.setInt(8,letterIndication.getStartY());
            pst.setInt(9,letterIndication.getEndY());
            pst.setFloat(10,letterIndication.getCommonPercent());
            pst.setInt(11,letterIndication.getMinDistanceOfLetters());
            pst.setBoolean(12,letterIndication.isHideByDefault());
            pst.setString(13,letterIndicationGroupRef);
            if (!CommonMethods.isEmpty(letterIndication.getComparableImageDataList())) {
                String comparableDataGroupref=UUID.randomUUID().toString();
                pst.setString(14,comparableDataGroupref);
                for (ComparableImageData comparableImageData : letterIndication.getComparableImageDataList()) {
                    insertComparableData(comparableDataGroupref,comparableImageData);
                }
            } else {
                pst.setString(14,CommonMethods.getEmptyString());
            }
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<ComparableImageData> getComparableImageDataList(int psn, String comparableDataGroupRef,Set<ToraCharacterType> filterLetters ) {
        List<ComparableImageData> comparableImageDataList=new ArrayList();
        try {
            String sql = "Select * from comparable_data where xuserid=? and psn=? and comparableDataGroupRef=?";
            //sql=String.format(sql,psn);
            if (!CommonMethods.isEmpty(filterLetters)) {
                sql=String.format("%s and charType in (%s)",sql,convertSetToString(convertSetOfCharToSetOfInteger(filterLetters)));
            }
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1, getXUserUID());
            pst.setInt(2, psn);
            pst.setString(3, comparableDataGroupRef);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                ComparableImageData comparableImageData=new ComparableImageData();
                comparableImageData.setUuid(rs.getString("uuid"));
                comparableImageData.setRepresentCharacter(ToraCharacterType.forindexNumber(rs.getInt("charType")));
                comparableImageData.setxLeft(rs.getInt("xLeft"));
                comparableImageData.setyTop(rs.getInt("yTop"));
                comparableImageData.setWidth(rs.getInt("width"));
                comparableImageData.setHeight(rs.getInt("height"));
                comparableImageData.setGridLeft(rs.getInt("gridLeft"));
                comparableImageData.setGridRight(rs.getInt("gridRight"));
                comparableImageData.setGridTop(rs.getInt("gridTop"));
                comparableImageData.setGridBottom(rs.getInt("gridBottom"));
                comparableImageData.setItemIdxInPage(rs.getInt("itemIdxInPage"));
                comparableImageData.setPsn(psn);
                comparableImageData.setLineNum(rs.getInt("lineNum"));
                String letterIndicationGroupRef=rs.getString("letterIndicationsRef");
                if (!CommonMethods.getEmptyString().equals("letterIndicationRef") && CommonMethods.isEmpty(filterLetters)) { //לא רלוונטי להחזיר אינדיקציות כששולפים אותיות ספציפיות
                    comparableImageData.setLetterIndications(this.getLetterIndicationList(psn, letterIndicationGroupRef));
                }
                comparableImageData.setImageBytes(rs.getBytes("imageBytes"));
                comparableImageDataList.add(comparableImageData);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return comparableImageDataList;
    }


    private List<LetterIndication> getLetterIndicationList(int psn, String letterIndicationGroupRef) {
        List<LetterIndication> letterIndicationList=new ArrayList();
        try {
            String sql = "Select * from letter_indication_%d where xuserid=? and letterindicationgroupref=?";
            sql=String.format(sql,psn);
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1, getXUserUID());
            pst.setString(2, letterIndicationGroupRef);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                LetterIndication letterIndication=new LetterIndication();
                letterIndication.setUuid(rs.getString("uuid"));
                letterIndication.setReasonEnum(ResponseLetterReasonEnum.valueOf(rs.getString("reasonenum")));
                letterIndication.setLetters(getIntArrayFromString(rs.getString("letterlist")));
                letterIndication.setStartX(rs.getInt("startx"));
                letterIndication.setEndX(rs.getInt("endx"));
                letterIndication.setStartY(rs.getInt("starty"));
                letterIndication.setEndY(rs.getInt("endy"));
                letterIndication.setCommonPercent(rs.getFloat("commonpercent"));
                letterIndication.setMinDistanceOfLetters(rs.getInt("mindistanceofletters"));
                letterIndication.setHideByDefault(rs.getBoolean("hidebydefault"));
                String comparableDataGroupRef=rs.getString("comparabledatagroupref");
                if (!CommonMethods.getEmptyString().equals(comparableDataGroupRef)) {
                    letterIndication.setComparableImageDataList(this.getComparableImageDataList(psn,comparableDataGroupRef,null));
                }
                letterIndicationList.add(letterIndication);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return letterIndicationList;

    }

    public void insertClassifyResponse(ClassifyResponse classifyResponse) {
        try {
            String sql = "Insert INTO classify_response (xuserid,psn,pagePrefix) values(?,?,?)";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setInt(2,classifyResponse.getPsn());
            pst.setString(3,classifyResponse.getPagePrefix());
            pst.executeUpdate();
            for (LetterResponse letterResponse : classifyResponse.getLetterResponses()) {
                this.insertLetterResponse(letterResponse);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public void insertNeuralNetwork(NeuralNetworkEnum neuralNetworkEnum, NeuralNetwork nn, Set<ToraCharacterType> filterLetters) {
        try {
            String sql = "Insert INTO neural_network (uuid,xuserid,nnType,nnBytes,filterLetters) values(?,?,?,?,?)";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1, UUID.randomUUID().toString());
            pst.setString(2, getXUserUID());
            pst.setString(3, neuralNetworkEnum.name());
            byte[] data = SerializationUtils.serialize(nn);
            pst.setBytes(4,data);
            pst.setString(5,convertSetToString(filterLetters));
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteNeuralNetwork(NeuralNetworkEnum neuralNetworkEnum, Set<ToraCharacterType> filterLetters) {
        try {
            String sql = "delete from neural_network where xuserid=? and nnType=? and filterLetters=?";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setString(2,neuralNetworkEnum.name());
            pst.setString(3,convertSetToString(filterLetters));
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Map<String,NeuralNetwork> getNeuralNetworks(NeuralNetworkEnum neuralNetworkEnum) {
        try {
            String sql="Select nnBytes,filterLetters from neural_network where xuserid=? and nnType=?";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setString(2,neuralNetworkEnum.name());
            ResultSet rs = pst.executeQuery();
            Map<String,NeuralNetwork> neuralNetworkMap=new HashMap<>();
            while (rs.next()) {
                byte[] data=rs.getBytes("nnBytes");
                String toraCharacterTypes=rs.getString("filterLetters");
                NeuralNetwork nn=(NeuralNetwork) SerializationUtils.deserialize(data);
                neuralNetworkMap.put(toraCharacterTypes,nn);
            }
            return neuralNetworkMap;
        }catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void insertLetterResponse(LetterResponse letterResponse) {
        try {
            String sql="Insert INTO letter_response " +
                    "(xuserid,psn,linenum,imageuuid,trained,classified,correctchance,letterimagebytes,wordbytes,letterindex,letteridxinpage,letteridxinpasuk,letteridxinword,countletters,humashtype,perektype,pasuktype,linetext,responselettertext) " +
                    "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setInt(2,letterResponse.getPsn());
            pst.setInt(3,letterResponse.getLineNum());
            pst.setString(4,letterResponse.getImageUUID());
            pst.setInt(5,letterResponse.getTrained().getLetterIndex());
            pst.setInt(6,letterResponse.getClassified().getLetterIndex());
            pst.setDouble(7,letterResponse.getCorrectChance());
            pst.setBytes(8,letterResponse.getLetterImage());
            pst.setBytes(9,letterResponse.getWordImage());
            pst.setInt(10,letterResponse.getLetterIndex());
            pst.setInt(11,letterResponse.getLetterPlaceResponse().getLetterIdxInPage());
            pst.setInt(12,letterResponse.getLetterPlaceResponse().getLetterIdxInPasuk());
            pst.setInt(13,letterResponse.getLetterPlaceResponse().getLetterIdxInWord());
            pst.setInt(14,letterResponse.getLetterPlaceResponse().getCountLetters());
            pst.setString(15,letterResponse.getLetterPlaceResponse().getHumashType().name());
            pst.setString(16,letterResponse.getLetterPlaceResponse().getPerekType().name());
            pst.setString(17,letterResponse.getLetterPlaceResponse().getPasukType().name());
            pst.setString(18,letterResponse.getLetterPlaceResponse().getText());
            pst.setString(19,letterResponse.getResponseLetterReasonText());
            pst.executeUpdate();
        }catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void insertStatusUpdateRequest(StatusUpdateRequest statusUpdateRequest) {
        try {
            String sql = "Insert INTO upload_status " +
                    "(xUserId,transactionId,nosachType,psn,avgLetterWidth,maxLetterHeight,imageStatusEnum,threshold,numOfExpectedLetters,numOfFetchLetters,updateTime) " +
                    "VALUES (?,?,?,?,?,?,?,?,?,?,?)";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setString(2,getTransactionId());
            pst.setString(3,statusUpdateRequest.getNosachType().name());
            pst.setInt(4,statusUpdateRequest.getPsn());
            pst.setInt(5,statusUpdateRequest.getAvgLetterWidth());
            pst.setInt(6,statusUpdateRequest.getMaxLetterHeight());
            pst.setString(7,statusUpdateRequest.getImageStatusEnum().name());
            pst.setInt(8,statusUpdateRequest.getThreshold());
            pst.setInt(9,statusUpdateRequest.getNumOfExpectedLetters());
            pst.setInt(10,statusUpdateRequest.getNumOfFetchLetters());
            pst.setTimestamp(11,Timestamp.from(OffsetDateTime.now().toInstant()));
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void insertTrainResult(TrainResults trainResults) {

        try {
            String sql = "Insert INTO train_result " +
                    "(xUserId,transactionId,goodPages,badPages,trainStatusEnum,crossValidationResult,countLettersMap,updateTime) " +
                    "VALUES (?,?,?,?,?,?,?,?)";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setString(2,getTransactionId());
            pst.setString(3,convertSetToString(trainResults.getGoodPages()));
            pst.setString(4,convertSetToString(trainResults.getBadPages()));
            pst.setString(5,trainResults.getTrainStatusEnum().name());
            pst.setDouble(6,trainResults.getCrossValidationResult());
            pst.setString(7,convertMapToString(trainResults.getCountLettersMap()));
            pst.setTimestamp(8,Timestamp.from(OffsetDateTime.now().toInstant()));
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteStatusUpdateRequest() {
        //TODO
    }
    public void deleteTrainResult() {
        try {
            String sql = "delete from train_result where xuserid=?";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<StatusUpdateRequest> getStatusUpdateRequests() {
        List<StatusUpdateRequest> statusUpdateRequests=new ArrayList<>();
        try {
            //String sql = "Select * from upload_status where xuserid=? and transactionId=? and updatetime in (select max(updatetime) from upload_status where xuserid=? and transactionId=?)";
            String sql = "select * from upload_status where (psn,updateTime) in (select psn,max(updateTime) from upload_status where xuserid=? and transactionId=? GROUP BY psn)";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1, getXUserUID());
            pst.setString(2, getTransactionId());
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                StatusUpdateRequest statusUpdateRequest=new StatusUpdateRequest(
                        NosachType.valueOf(rs.getString("nosachType")),
                        rs.getInt("psn"),
                        rs.getInt("avgLetterWidth"),
                        rs.getInt("maxLetterHeight"),
                        ImageStatusEnum.valueOf(rs.getString("imageStatusEnum")),
                        rs.getInt("threshold"),
                        rs.getInt("numOfExpectedLetters"),
                        rs.getInt("numOfFetchLetters")
                );
                statusUpdateRequests.add(statusUpdateRequest);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return statusUpdateRequests;
    }
    public TrainResults getTrainResult() {
        TrainResults trainResults=new TrainResults();
        try {
            String sql = "select * from train_result where (updateTime) in (select max(updateTime) from train_result where xuserid=? and transactionId=?)";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setString(2,getTransactionId());
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                trainResults.setGoodPages(convertStringToSetOfTypeX(rs.getString("goodPages"),Integer.class));
                trainResults.setBadPages(convertStringToSetOfTypeX(rs.getString("badPages"),Integer.class));
                trainResults.setTrainStatusEnum(TrainStatusEnum.valueOf(rs.getString("trainStatusEnum")));
                trainResults.setCrossValidationResult(rs.getDouble("crossValidationResult"));
                trainResults.setCountLettersMap(convertStringToMap(rs.getString("countLettersMap")));
            } else {
                return null;
            }
            return trainResults;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteClassifyResponse(int psn) {
        try {
            String sql = "delete from classify_response where xuserid=? and psn=?";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setInt(2,psn);
            pst.executeUpdate();
            this.deleteLetterResponses(psn);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void deleteLetterResponses(int psn) {
        try {
            String sql = "delete from letter_response where xuserid=? and psn=?";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setInt(2,psn);
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public ClassifyResponse getClassifyResponse(int psn) {
        ClassifyResponse classifyResponse=new ClassifyResponse(psn);
        try {
            String sql = "Select * from classify_response where xuserid=? and psn=?";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setInt(2,psn);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                classifyResponse.setPagePrefix(rs.getString("pagePrefix"));
            } else {
                return null;
            }
            classifyResponse.setLetterResponses(this.getLetterResponses(psn));
            return classifyResponse;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private List<LetterResponse> getLetterResponses(int psn) {
        List<LetterResponse> letterResponseList=new ArrayList<>();
        try {
            String sql = "select * from letter_response where xuserid=? and psn=?";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1, getXUserUID());
            pst.setInt(2, psn);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                LetterPlaceResponse letterPlaceResponse=new LetterPlaceResponse(
                        rs.getInt("letteridxinpage"),
                        rs.getInt("letteridxinpasuk"),
                        rs.getInt("letteridxinword"),
                        HumashType.valueOf(rs.getString("humashtype")),
                        PerekType.valueOf(rs.getString("perektype")),
                        PasukType.valueOf(rs.getString("pasuktype")),
                        rs.getString("linetext")
                );
                letterPlaceResponse.setCountLetters(rs.getInt("countletters"));

                LetterResponse.LetterResponseBuilder builder=new LetterResponse.LetterResponseBuilder();
                LetterResponse letterResponse=
                        builder.psn(psn)
                        .lineNum(rs.getInt("linenum"))
                        .imageUUID(rs.getString("imageuuid"))
                        .trained(ToraCharacterType.forindexNumber(rs.getInt("trained")))
                        .classified(ToraCharacterType.forindexNumber(rs.getInt("classified")))
                        .correctChance(rs.getDouble("correctchance"))
                        .letterImage(rs.getBytes("letterimagebytes"))
                        .wordImage(rs.getBytes("wordbytes"))
                        .letterIndex(rs.getInt("letterindex"))
                        .letterPlaceResponse(letterPlaceResponse)
                        .responseLetterReasonText(rs.getString("responselettertext"))
                        .build();

                letterResponseList.add(letterResponse);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return letterResponseList;
    }

    private String getListAsString(int[] list) {
        StringBuilder sb=new StringBuilder();
        for (int n : list) {
            sb.append(n).append(",");
        }
        String str=sb.toString();
        str = str.substring(0, str.length() - 1);
        return str;
    }

    private int[] getIntArrayFromString(String intStringList) {
        String[] stringArray=intStringList.split(",");
        int[] letterList=new int[stringArray.length];
        int i=0;
        for (String l : stringArray) {
            letterList[i++]=Integer.parseInt(l);
        }
        return letterList;
    }


    private String getXUserUID() {
        return securityManager.getUserName();
    }

    private String getTransactionId() {
        return securityManager.getTransactionId();
    }

    private int getCharInt(ToraCharacterType toraCharacterType) {
        if (toraCharacterType==null) {
            return 0;
        } else {
            return toraCharacterType.getLetterIndex();
        }
    }

    private <T> String convertSetToString(Set<T> set) {
        if (CommonMethods.isEmpty(set)) {
            return EMPTY_STRING;
        }
        StringBuilder sb=new StringBuilder();
        for (T i : set) {
            sb.append(i).append(SET_DELIMITER);
        }
        String ret=sb.toString();
        if (ret.endsWith(SET_DELIMITER)) {
            ret=ret.substring(0,ret.length()-1);
        }
        return ret;
    }

    private Set<Integer> convertSetOfCharToSetOfInteger(Set<ToraCharacterType> toraCharacterTypeSet) {
        Set<Integer> integerSet=new HashSet<>();
        for (ToraCharacterType toraCharacterType : toraCharacterTypeSet) {
            integerSet.add(toraCharacterType.getLetterIndex());
        }
        return integerSet;
    }

    private String convertMapToString(Map<ToraCharacterType, Integer> map) {
        if (CommonMethods.isEmpty(map)) {
            return EMPTY_STRING;
        }
        StringBuilder sb=new StringBuilder();
        for (Map.Entry<ToraCharacterType,Integer> entry : map.entrySet()) {
            sb.append(entry.getKey().getLetterIndex()).append(ENTRY_DELIMITER).append(entry.getValue()).append(SET_DELIMITER);
        }
        String ret=sb.toString();
        if (ret.endsWith(SET_DELIMITER)) {
            ret=ret.substring(0,ret.length()-1);
        }
        return ret;
    }

    private <T> Set<T> convertStringToSetOfTypeX(String setString, Class<T> type) {
        if (CommonMethods.isEmpty(setString)) {
            return null;
        }
        Set<T> set=new HashSet<>();

        for (String s : setString.split(SET_DELIMITER)) {
            if (type.equals(Integer.class)) {
                set.add((T)Integer.valueOf(s));
            } else {
                set.add((T)ToraCharacterType.valueOf(s));
            }

        }
        return set;
    }

    private Map<ToraCharacterType, Integer> convertStringToMap(String mapString) {
        if (CommonMethods.isEmpty(mapString)) {
            return null;
        }
        Map<ToraCharacterType,Integer> map=new LinkedHashMap<>();
        for (String entryStr : mapString.split(SET_DELIMITER)) {
            String key=entryStr.split(ENTRY_DELIMITER)[0];
            String val=entryStr.split(ENTRY_DELIMITER)[1];
            map.put(ToraCharacterType.forindexNumber(Integer.parseInt(key)),Integer.parseInt(val));
        }
        return map;
    }


}
