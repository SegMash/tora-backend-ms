package com.tora.backend.repositories.db.dao;

import amten.ml.NeuralNetwork;
import com.tora.backend.common.CommonMethods;
import com.tora.backend.domain.messaging.*;
import com.tora.backend.domain.model.ComparableImageData;
import com.tora.backend.domain.model.LetterIndication;
import com.tora.backend.domain.model.PageData;
import com.tora.backend.domain.model.enums.*;
import com.tora.backend.domain.model.image.ImageHolder;
import com.tora.backend.domain.model.image.ImageMetadata;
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
            String sql="Insert INTO comparable_data (uuid,xuserid,xLeft,yTop,width,height,gridLeft,gridRight,gridTop,gridBottom,itemIdxInPage,psn,lineNum,letterIndicationsRef,comparableDataGroupRef,imageBytes) values(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
            PreparedStatement pst=connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,comparableImageData.getUuid());
            pst.setString(2,getXUserUID());
            pst.setInt(3,comparableImageData.getxLeft());
            pst.setInt(4,comparableImageData.getyTop());
            pst.setInt(5,comparableImageData.getWidth());
            pst.setInt(6,comparableImageData.getHeight());
            pst.setInt(7,comparableImageData.getGridLeft());
            pst.setInt(8,comparableImageData.getGridRight());
            pst.setInt(9,comparableImageData.getGridTop());
            pst.setInt(10,comparableImageData.getGridBottom());
            pst.setInt(11,comparableImageData.getItemIdxInPage());
            pst.setInt(12,comparableImageData.getPsn());
            pst.setInt(13,comparableImageData.getLineNum());
            if (!CommonMethods.isEmpty(comparableImageData.getLetterIndications())) {
                String letterIndicationGroupRef=UUID.randomUUID().toString();
                pst.setString(14, letterIndicationGroupRef);
                for (LetterIndication letterIndication : comparableImageData.getLetterIndications()) {
                    insertLetterIndication(comparableImageData.getPsn(),letterIndicationGroupRef,letterIndication);
                }
            } else {
                pst.setString(14,CommonMethods.getEmptyString());
            }
            pst.setString(15,comparableDataGroupRef);
            pst.setBytes(16,comparableImageData.getImageBytes());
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
        List<ComparableImageData> comparableImageDataList=new LinkedList<>();
        try {
            String sql = "Select * from comparable_data where xuserid=? and psn=? and comparableDataGroupRef=? order by itemIdxInPage";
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

    public void insertNeuralNetwork(PostTrainRequest postTrainRequest) {
        try {
            String sql = "Insert INTO neural_network (uuid,xuserid,nnType,nnBytes,filterLetters,crossValidationResult,nnPart) values(?,?,?,?,?,?,?)";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1, UUID.randomUUID().toString());
            pst.setString(2, getXUserUID());
            pst.setString(3, postTrainRequest.getNeuralNetworkEnum().name());
            pst.setBytes(4,postTrainRequest.getNnBytes());
            pst.setString(5,convertSetToString(postTrainRequest.getFilterLetters()));
            pst.setDouble(6,postTrainRequest.getCrossValidationResult());
            pst.setInt(7,postTrainRequest.getPart());
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void updateNeuralNetwork(PostTrainRequest postTrainRequest) {
        try {
            String sql = "Update neural_network set nnBytes=?, filterLetters=?, crossValidationResult=? where xuserid=? and nnType=? and nnPart=?";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setBytes(1,postTrainRequest.getNnBytes());
            pst.setString(2,convertSetToString(postTrainRequest.getFilterLetters()));
            pst.setDouble(3,postTrainRequest.getCrossValidationResult());
            pst.setString(4, getXUserUID());
            pst.setString(5, postTrainRequest.getNeuralNetworkEnum().name());
            pst.setInt(6,postTrainRequest.getPart());
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteNeuralNetwork(PostTrainRequest postTrainRequest) {
        try {
            String sql = "delete from neural_network where xuserid=? and nnType=? and filterLetters=? and nnPart=?";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setString(2,postTrainRequest.getNeuralNetworkEnum().name());
            pst.setString(3,convertSetToString(postTrainRequest.getFilterLetters()));
            pst.setInt(4,postTrainRequest.getPart());
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public double getMaxResultOfNeuralNetworks(PostTrainRequest postTrainRequest) {
        try {
            String sql="Select max(crossValidationResult) mcvr from neural_network where xuserid=? and nnType=? and nnPart=?";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setString(2,postTrainRequest.getNeuralNetworkEnum().name());
            pst.setInt(3,postTrainRequest.getPart());
            ResultSet rs = pst.executeQuery();
            Map<String,NeuralNetwork> neuralNetworkMap=new HashMap<>();
            if (rs.next()) {
                double maxCrossValidationResult=rs.getDouble("mcvr");
                return maxCrossValidationResult;
            }
            return 0;
        }catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Map<String,NeuralNetwork> getNeuralNetworks(NeuralNetworkEnum neuralNetworkEnum, int part) {
        try {
            String sql="Select nnBytes,filterLetters from neural_network where xuserid=? and nnType=? and nnPart=?";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setString(2,neuralNetworkEnum.name());
            pst.setInt(3,part);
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
        /*if (statusUpdateRequest.getImageMetadata().getNosachType()!=null) {
            deleteMetadata(statusUpdateRequest.getImageMetadata().getPsn());
            insertMetadata(statusUpdateRequest.getImageMetadata());
        }*/
        try {
            String sql = "Insert INTO action_status " +
                    "(xUserId,transactionId,psn,imageStatusEnum,updateTime) " +
                    "VALUES (?,?,?,?,?)";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setString(2,getTransactionId());
            pst.setInt(3,statusUpdateRequest.getPsn());
            pst.setString(4,statusUpdateRequest.getImageStatusEnum().name());
            pst.setTimestamp(5,Timestamp.from(OffsetDateTime.now().toInstant()));
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public void insertMetadata(ImageMetadata imageMetadata) {
        try {
            String uuid=UUID.randomUUID().toString();
            String sql = "Insert INTO image_metadata " +
                    "(xUserId,psn,nosachType,avgLetterWidth,maxLetterHeight,threshold,numOfExpectedLetters,numOfFetchLetters,humash,perek,pasuk,word,numOfLines,firstLineSize) " +
                    "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setInt(2,imageMetadata.getPsn());
            pst.setString(3,imageMetadata.getNosachType()!=null?imageMetadata.getNosachType().name():null);
            pst.setInt(4,imageMetadata.getAvgLetterWidth());
            pst.setInt(5,imageMetadata.getMaxLetterHeight());
            pst.setInt(6,imageMetadata.getThreshold());
            pst.setInt(8,imageMetadata.getNumOfFetchLetters());
            if (imageMetadata.getPageData()!=null) {
                pst.setInt(7,imageMetadata.getPageData().getNumOfLetters());
                pst.setString(9,imageMetadata.getPageData().getHumashType()!=null?imageMetadata.getPageData().getHumashType().name():null);
                pst.setString(10,imageMetadata.getPageData().getPerekType()!=null?imageMetadata.getPageData().getPerekType().name():null);
                pst.setString(11,imageMetadata.getPageData().getPasukType()!=null?imageMetadata.getPageData().getPasukType().name():null);
                pst.setInt(12,imageMetadata.getPageData().getWordIndex());
                pst.setInt(13,imageMetadata.getPageData().getNumOfLines());
                pst.setInt(14,imageMetadata.getPageData().getFirstLineSize());
            } else {
                pst.setInt(7,0);
                pst.setString(9,null);
                pst.setString(10,null);
                pst.setString(11,null);
                pst.setInt(12,-1);
                pst.setInt(13,-1);
                pst.setInt(14,0);
            }
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteMetadata(int psn) {
        try {
            String sql="delete from image_metadata where xUserId=? and psn=?";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setInt(2,psn);
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void insertTrainResults(TrainResults trainResults) {

        try {
            String sql = "Insert INTO train_result " +
                    "(xUserId,transactionId,goodPages,badPages,trainStatusEnum,trainStatusEnumParams,crossValidationResult,countLettersMap,updateTime,hostId) " +
                    "VALUES (?,?,?,?,?,?,?,?,?,?)";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setString(2,getTransactionId());
            pst.setString(3,convertSetToString(trainResults.getGoodPages()));
            pst.setString(4,convertSetToString(trainResults.getBadPages()));
            pst.setString(5,trainResults.getTrainStatusEnum().name());
            pst.setString(6,convertCollectionToString(trainResults.getTrainStatusEnumParams()));
            pst.setDouble(7,trainResults.getCrossValidationResult());
            pst.setString(8,convertMapToString(trainResults.getCountLettersMap()));
            pst.setTimestamp(9,Timestamp.from(OffsetDateTime.now().toInstant()));
            pst.setString(10,trainResults.getHostId());
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void insertTrainPageStatus(TrainPageStatus trainPageStatus) {

        try {
            String sql = "Insert INTO train_page_status " +
                    "(xUserId,transactionId,psn,pageTrainStatusEnum,pageTrainStatusEnumParams,pageCrossValidationResult,countLettersMap,updateTime) " +
                    "VALUES (?,?,?,?,?,?,?,?)";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setString(2,getTransactionId());
            pst.setInt(3,trainPageStatus.getPsn());
            pst.setString(4,trainPageStatus.getPageTrainStatusEnum().name());
            pst.setString(5,convertCollectionToString(trainPageStatus.getTrainStatusEnumParams()));
            pst.setDouble(6,trainPageStatus.getCrossValidationResult());
            pst.setString(7,convertMapToString(trainPageStatus.getCountLettersMap()));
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
            String sql = "select * from action_status where (psn,updateTime) in (select psn,max(updateTime) from action_status where xuserid=? and transactionId=? GROUP BY psn)";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1, getXUserUID());
            pst.setString(2, getTransactionId());
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                int psn=rs.getInt("psn");
                ImageStatusEnum imageStatusEnum=ImageStatusEnum.valueOf(rs.getString("imageStatusEnum"));
                StatusUpdateRequest statusUpdateRequest=new StatusUpdateRequest(psn,imageStatusEnum);
                statusUpdateRequests.add(statusUpdateRequest);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return statusUpdateRequests;
    }


    public ImageMetadata getImageMetadata(int psn) {
        List<StatusUpdateRequest> statusUpdateRequests=new ArrayList<>();
        try {
            String sql = "select * from image_metadata where xUserId=? and psn=?";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1, getXUserUID());
            pst.setInt(2, psn);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                ImageMetadata imageMetadata= new ImageMetadata(
                        psn,
                        rs.getString("nosachType")!=null?NosachType.valueOf(rs.getString("nosachType")):null,
                        rs.getInt("avgLetterWidth"),
                        rs.getInt("maxLetterHeight"),
                        rs.getInt("threshold"),
                        rs.getInt("numOfExpectedLetters"),
                        rs.getInt("numOfFetchLetters"));

                if (rs.getString("humash")!=null && rs.getString("perek")!=null && rs.getString("pasuk")!=null) {
                    PageData pageData=new PageData(
                            HumashType.valueOf(rs.getString("humash")),
                            PerekType.valueOf(rs.getString("perek")),
                            PasukType.valueOf(rs.getString("pasuk")),
                            rs.getInt("word"),
                            rs.getInt("numOfLines"),
                            rs.getInt("firstLineSize"));
                    pageData.setNumOfLetters(rs.getInt("numOfExpectedLetters"));
                    imageMetadata.setPageData(pageData);
                }

                return imageMetadata;

            } else {
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Map<String,TrainResults> getTrainResults() {
        try {
            Map<String,TrainResults> mapHostIdTrainResults=new HashMap<>();
            String sql = "select * from train_result where (updateTime) in (select max(updateTime) from train_result where xuserid=? and transactionId=? group by hostId)";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setString(2,getTransactionId());
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                TrainResults trainResults=new TrainResults();
                trainResults.setGoodPages(convertStringToSetOfTypeX(rs.getString("goodPages"),Integer.class));
                trainResults.setBadPages(convertStringToSetOfTypeX(rs.getString("badPages"),Integer.class));
                trainResults.setTrainStatusEnum(TrainStatusEnum.valueOf(rs.getString("trainStatusEnum")));
                trainResults.setTrainStatusEnumParams(convertStringToSetOfTypeX(rs.getString("trainStatusEnumParams"),String.class));
                trainResults.setCrossValidationResult(rs.getDouble("crossValidationResult"));
                trainResults.setCountLettersMap(convertStringToMap(rs.getString("countLettersMap")));
                mapHostIdTrainResults.put(rs.getString("hostId"),trainResults);
            }
            return mapHostIdTrainResults;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<TrainPageStatus> getTrainPagesStatus() {
        List<TrainPageStatus> trainPageStatuses = new LinkedList<>();
        try {
            String sql = "select * from train_page_status where (psn,updateTime) in (select psn,max(updateTime) from train_page_status where xuserid=? and transactionId=? GROUP BY psn)";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setString(2,getTransactionId());
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                TrainPageStatus trainPageStatus = new TrainPageStatus();
                trainPageStatus.setPsn(rs.getInt("psn"));
                trainPageStatus.setPageTrainStatusEnum(PageTrainStatusEnum.valueOf(rs.getString("pageTrainStatusEnum")));
                trainPageStatus.setTrainStatusEnumParams(convertStringToSetOfTypeX(rs.getString("pageTrainStatusEnumParams"),String.class));
                trainPageStatus.setCrossValidationResult(rs.getDouble("pageCrossValidationResult"));
                trainPageStatus.setCountLettersMap(convertStringToMap(rs.getString("countLettersMap")));
                trainPageStatuses.add(trainPageStatus);
            }
            return trainPageStatuses;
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

    public void insertImageHolder(int psn, ImageHolder imageHolder) {
        try {
            String sql="Insert INTO upload_images (xuserid,psn,scale,imageBytes,origImageBytes) values(?,?,?,?,?)";
            PreparedStatement pst=connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setInt(2,psn);
            pst.setInt(3,imageHolder.getScale());
            pst.setBytes(4,CommonMethods.getImageBytes(imageHolder.getImage()));
            pst.setBytes(5,CommonMethods.getImageBytes(imageHolder.getOrigImage()));
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteImageHolder(int psn) {
        try {
            String sql="Delete from upload_images where xuserid=? and psn=?";
            PreparedStatement pst=connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setInt(2,psn);
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public ImageHolder getImageHolder(int psn) {
        try {
            String sql="Select * from upload_images where xuserid=? and psn=?";
            PreparedStatement pst=connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setInt(2,psn);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                ImageHolder imageHolder=new ImageHolder(
                        CommonMethods.getBufferedImage(rs.getBytes("imageBytes")),
                        CommonMethods.getBufferedImage(rs.getBytes("origImageBytes")),
                        rs.getInt("scale"));
                return imageHolder;
            } else {
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public int countMatrixTrainRequest() {
        try {
            String sql = "Select count(psn) cnt from pre_train_matrix where xuserid=? and transactionId=?";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1, getXUserUID());
            pst.setString(2, getTransactionId());
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getInt("cnt");
            } else {
                return 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<byte[]> getAllMatrixTrainRequest() {
        try {
            String sql = "Select matrix from pre_train_matrix where xuserid=? and transactionId=?";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1, getXUserUID());
            pst.setString(2, getTransactionId());
            ResultSet rs = pst.executeQuery();
            List<byte[]> matrixesBytes=new LinkedList<>();
            while (rs.next()) {
                if (rs.getBytes("matrix")!=null) {
                    matrixesBytes.add(rs.getBytes("matrix"));
                }
            }
            return matrixesBytes;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void insertPreTrainMatrix(TrainRequest trainRequest) {
        try {
            String sql="Insert into pre_train_matrix (xuserid,transactionId,numOfRequests,psn,matrix) values(?,?,?,?,?)";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1,getXUserUID());
            pst.setString(2,getTransactionId());
            pst.setInt(3,trainRequest.getNumOfRequests());
            pst.setInt(4,trainRequest.getPsn());
            pst.setBytes(5,trainRequest.getMatrixBytes());
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Integer> getBadPages() {
        List<Integer> badPages=new LinkedList<>();
        try {
            String sql = "select psn from image_metadata where xuserid=? and numOfExpectedLetters<>image_metadata.numOfFetchLetters order by psn";
            PreparedStatement pst = connectionFactory.getConnection().prepareStatement(sql);
            pst.setString(1, getXUserUID());
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                badPages.add(rs.getInt("psn"));
            }
            return badPages;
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

    private String convertCollectionToString(Collection<String> collection) {
        if (CommonMethods.isEmpty(collection)) {
            return CommonMethods.EMPTY_STRING;
        }
        StringBuilder sb=new StringBuilder();
        for (String s : collection) {
            sb.append(s).append(SET_DELIMITER);
        }
        String ret=sb.toString();
        if (ret.endsWith(SET_DELIMITER)) {
            ret=ret.substring(0,ret.length()-1);
        }
        return ret;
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
            } else if (type.equals(ToraCharacterType.class)) {
                set.add((T)ToraCharacterType.valueOf(s));
            }
            else {
                set.add((T)String.valueOf(s));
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
