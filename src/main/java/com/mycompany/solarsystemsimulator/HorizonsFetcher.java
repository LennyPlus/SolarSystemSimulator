/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.solarsystemsimulator;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Scanner;
import javax.net.ssl.HttpsURLConnection;

/**
 *
 * @author 2551365
 */
public class HorizonsFetcher {
    public static InputStream response;
    
    public HorizonsFetcher() {
        this.response = fetchInfo();
    }
    
    public static InputStream fetchInfo() {
        try {
            URL url = new URL("https://ssd.jpl.nasa.gov/api/horizons.api?format=text&COMMAND='499'&OBJ_DATA='YES'&MAKE_EPHEM='YES'&EPHEM_TYPE='OBSERVER'&CENTER='500@399'&START_TIME='2006-01-01'&STOP_TIME='2006-01-20'&STEP_SIZE='1%20d'&QUANTITIES='1,9,20,23,24,29'");
            try {
                HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setDoOutput(true);
                
//                reponse = connection.getInputStream();
                return connection.getInputStream();
                
            } catch (IOException ex) {
                System.getLogger(HorizonsFetcher.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        } catch (MalformedURLException ex) {
            System.getLogger(HorizonsFetcher.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return null ;
    }

    public static void getInfo() {
    }
    
    public static String getResponse() {
        // Source - https://stackoverflow.com/a/35446009
        // Posted by Slava Vedenin, modified by community. See post 'Timeline' for change history
        // Retrieved 2026-12-02, License - CC BY-SA 4.0

        Scanner s = new Scanner(response).useDelimiter("\\A");
        String result = s.hasNext() ? s.next() : "";
        return result;
    }
    
}
