//package com.crl.nms.websocket;
//
//import java.io.BufferedReader;
//import java.io.IOException;
//import java.io.InputStreamReader;
//
//import jakarta.websocket.EncodeException;
//import jakarta.websocket.Session;
//
//import com.crl.nms.vo.webSocketMsg;
//
//public class PingResponse {
//
//    boolean response = true;
//
//    public boolean isResponse() {
//        return response;
//    }
//
//    public void setResponse(boolean response) {
//        this.response = response;
//    }
//
//    public void pingResponse(String ip, Session session, String dialougeid) {
//
//        webSocketMsg websckmsh = new webSocketMsg();
//        try {
//            Process p = Runtime.getRuntime().exec("ping " + ip);
//            BufferedReader inputstream = new BufferedReader(new InputStreamReader(p.getInputStream()));
//            String s = "";
//            websckmsh.setMsg("ping Deviceresponse");
//            while ((s = inputstream.readLine()) != null) {
//                if (response == false) {
//                    break;
//                }
//
//                try {
//                    if (s.contains("PING")) {
//                        s = dialougeid + " " + s;
//                        websckmsh.setObj(s);
//                        session.getBasicRemote().sendObject(websckmsh);
//                    }
//                    String arr[] = s.split(" ");
//                    if (s.contains("time")) {
//                        s = arr[4] + " " + arr[6];
//                        websckmsh.setObj(s);
//                        session.getBasicRemote().sendObject(websckmsh);
//                    }
//
//                    System.out.println(s);
//                } catch (IOException | EncodeException e) {
//                    e.printStackTrace();
//                }
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//}
