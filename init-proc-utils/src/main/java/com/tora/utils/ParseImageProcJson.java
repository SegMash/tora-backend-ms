package com.tora.utils;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

/**
 * Created by SEGEVM on 1/8/2020.
 */
public class ParseImageProcJson {
    private static final String INPUT_FILE = "/imageProc.json";
    public static void main(String[] args) throws Exception{
        System.out.println(String.format("%.3g",99.94));
        //new ParseImageProcJson().parse();
    }

    private void parse() throws Exception{
        InputStream inputStreamJson=this.getClass().getResourceAsStream(INPUT_FILE);
        BufferedReader bufferedReaderJson=new BufferedReader(new InputStreamReader(inputStreamJson));
        JSONParser parser = new JSONParser();
        Object obj = null;
        try {
            obj = parser.parse(bufferedReaderJson);
        } catch (IOException | ParseException e) {
            throw new RuntimeException(e);
        }
        JSONObject jsonObject = (JSONObject) obj;
        JSONArray uploads = (JSONArray)jsonObject.get("uploads");
        for (Object json : uploads) {
            JSONObject uploadObject = (JSONObject) json;
            long psn=(Long)uploadObject.get("psn");
            String status=(String)uploadObject.get("pageStatusCode");
            if (status.equals("PAGE_PROCESSED_READY_FOR_TRAIN")) {
                System.out.println(psn);
            }
        }

    }
}
