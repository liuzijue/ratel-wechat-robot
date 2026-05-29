package com.virjar.robot.wechat.sdk;

import com.virjar.sekiro.Constants;

public class Config {
    public static String SEKIRO_HOST = System.getProperty("sekiro.host", "sekiro.virjar.com");
    public static int SEKIRO_PORT = Constants.defaultNatServerPort;
    public static String SEKIRO_GROUP = System.getProperty("sekiro.group", "wx_robot");

    public static String TAG = "WX_ROBOT";

    public static String weChatVersionName = "7.0.7";
    public static int weChatVersionCode = 1800;
}
