package com.example.mapgame;

import android.app.Application;

import com.amap.api.location.AMapLocationClient;
import com.amap.apis.utils.core.api.AMapUtilCoreApi;
import com.example.mapgame.utils.SpUtil;
public class App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        //初始化sp
        SpUtil.init(getApplicationContext(),"cache");
        AMapLocationClient.updatePrivacyShow(getApplicationContext(),true,true);
        AMapLocationClient.updatePrivacyAgree(getApplicationContext(),true);
        AMapUtilCoreApi.setCollectInfoEnable(true);
    }

}
