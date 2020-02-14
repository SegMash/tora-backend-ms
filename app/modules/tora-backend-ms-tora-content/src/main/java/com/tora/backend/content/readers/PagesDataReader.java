package com.tora.backend.content.readers;

import com.tora.backend.domain.model.Page;
import com.tora.backend.domain.model.PageData;
import com.tora.backend.domain.model.ToraData;
import com.tora.backend.domain.model.enums.HumashType;
import com.tora.backend.domain.model.enums.NosachType;
import com.tora.backend.domain.model.enums.PasukType;
import com.tora.backend.domain.model.enums.PerekType;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by SEGEVM on 7/7/2019.
 */

@Component
public class PagesDataReader {
    public Map<Integer,Page> parse(BufferedReader reader, NosachType nosachType, ToraData toraData)  {
        JSONParser parser = new JSONParser();
        Object obj = null;
        try {
            obj = parser.parse(reader);
        } catch (IOException | ParseException e) {
            throw new RuntimeException(e);
        }
        JSONObject jsonObject = (JSONObject) obj;
        int numOfLines = ((Long)jsonObject.get("numOfLines")).intValue();
        toraData.setNumOfLines(numOfLines);
        JSONArray companyList = (JSONArray) jsonObject.get("pages");
        Map<Integer,Page> toraPagesMap=new HashMap<>();
        for (Object json : companyList) {
            int numOfLinesInPage=numOfLines;
            JSONObject jsonPage = (JSONObject) json;
            int pageIdx=Integer.parseInt((String)jsonPage.get("page"));
            JSONObject pageJsonObj = (JSONObject) jsonPage.get("data");
            String humash=(String)pageJsonObj.get("humash");
            String perek=(String)pageJsonObj.get("perek");
            String pasuk=(String)pageJsonObj.get("pasuk");
            if (pageJsonObj.get("numOfLines")!=null) {
                numOfLinesInPage=((Long) pageJsonObj.get("numOfLines")).intValue();
            }
            int wordIdx=pageJsonObj.get("word")!=null?Integer.parseInt((String)pageJsonObj.get("word")):-1;
            PageData pageData=new PageData(
                    humash!=null?HumashType.forHebrewName(humash):null,
                    perek!=null?PerekType.forHebrewName(perek):null,
                    pasuk!=null?PasukType.forHebrewName(pasuk):null,
                    wordIdx,
                    numOfLinesInPage
            ,0);
            Page page=new Page(pageIdx,pageData);
            toraPagesMap.put(pageIdx,page);
        }
        return toraPagesMap;
    }
}
