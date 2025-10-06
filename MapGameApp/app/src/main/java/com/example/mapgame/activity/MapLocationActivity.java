package com.example.mapgame.activity;

import android.Manifest;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.amap.api.location.AMapLocation;
import com.amap.api.location.AMapLocationClient;
import com.amap.api.location.AMapLocationClientOption;
import com.amap.api.location.AMapLocationListener;
import com.amap.api.maps.AMap;
import com.amap.api.maps.CameraUpdateFactory;
import com.amap.api.maps.MapView;
import com.amap.api.maps.model.BitmapDescriptorFactory;
import com.amap.api.maps.model.LatLng;
import com.amap.api.maps.model.Marker;
import com.amap.api.maps.model.MarkerOptions;
import com.amap.api.maps.model.MyLocationStyle;
import com.example.mapgame.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public class MapLocationActivity extends AppCompatActivity {

    // 定义一个常量，用于标识定位权限请求
    private static final int MY_PERMISSIONS_REQUEST_LOCATION = 1;
    private MapView mMapView;
    private AMap aMap;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maplocation);
        initMapView(savedInstanceState);
        initPermission();

    }

    @Override
    protected void onStart() {
        super.onStart();
        // 启动定位（需在权限通过后调用）
        if (mLocationClient != null) {
            mLocationClient.startLocation();
        }
    }

    private void initPermission() {
        //申请定位权限
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            // 定位权限未被授予，需要向用户申请
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    MY_PERMISSIONS_REQUEST_LOCATION);
        } else {
            // 定位权限已经被授予，可以直接使用定位服务
            // 在这里可以初始化定位相关的代码
            initLocation();
        }
    }

    // 处理权限请求结果
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case MY_PERMISSIONS_REQUEST_LOCATION: {
                // 如果请求被取消，则结果数组为空
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // 权限被授予，可以使用定位服务
                    // 在这里可以初始化定位相关的代码
                    initLocation(); // 权限授予，初始化定位
                } else {
                    // 权限被拒绝，可能需要向用户解释原因或提供其他操作
                    Toast.makeText(this, "定位权限被拒绝，无法使用定位功能", Toast.LENGTH_SHORT).show();
                }
                return;
            }
        }
    }


    private void initMapView(Bundle savedInstanceState) {
        mMapView = (MapView) findViewById(R.id.map);
         mMapView.getMap().moveCamera(CameraUpdateFactory.zoomTo(14));
        mMapView.onCreate(savedInstanceState);
        // 启用地图内置定位
        aMap = mMapView.getMap();
        mMapView.getMap().setMyLocationEnabled(true);
        mMapView.getMap().setMyLocationStyle(
                new MyLocationStyle()
                        .interval(2000)
                        .myLocationType(MyLocationStyle.LOCATION_TYPE_FOLLOW)
        );



        aMap.setOnMarkerClickListener(new AMap.OnMarkerClickListener() {
            @Override
            public boolean onMarkerClick(Marker marker) {
                // 获取 Marker 关联的数据（若创建时通过 marker.setObject() 设置）
                Object data = marker.getObject();

                // 显示 Marker 坐标信息
                LatLng position = marker.getPosition();
//                String info = String.format("点击了Marker：纬度=%.6f，经度=%.6f",
//                        position.latitude, position.longitude);
//                Toast.makeText(MapLocationActivity.this, info, Toast.LENGTH_SHORT).show();

                String type = (String) marker.getObject();
                if (type.equals("可领取")){
                    new AlertDialog.Builder(MapLocationActivity.this)
                            .setTitle("提示")
                            .setMessage("确定要领取奖励吗？")
                            .setPositiveButton("确定", (dialog, which) -> {
                                // 点击了确定按钮，执行领取奖励的操作
                                Toast.makeText(MapLocationActivity.this, "奖励已领取", Toast.LENGTH_SHORT).show();
                                // 这里可以添加领取奖励的逻辑，例如更新奖励状态、增加奖励值等
                                // 领取奖励后，更新 Marker 标题为已领取
                                marker.setObject("已领取");
                                marker.setIcon(BitmapDescriptorFactory.fromResource(R.drawable.start3));
                            })
                            .setNegativeButton("取消", null) // 点击取消按钮不执行任何操作
                            .show();


                }

//                if (data instanceof String) {
//                    String title = (String) data;
//                    Toast.makeText(MapLocationActivity.this, "点击了" + title, Toast.LENGTH_SHORT).show();
//                }




                return true;
            }
        });
    }

    // 新增：高德定位客户端及配置
    private AMapLocationClient mLocationClient = null;
    private AMapLocationClientOption mLocationOption = null;

    // 新增：初始化高德定位
    private void initLocation() {
        // 初始化定位客户端
        try {
            mLocationClient = new AMapLocationClient(getApplicationContext());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        // 设置定位回调监听
        mLocationClient.setLocationListener(mLocationListener);

        // 初始化定位参数
        mLocationOption = new AMapLocationClientOption();
        // 设置定位模式：高精度模式（同时使用GPS和网络定位）
        mLocationOption.setLocationMode(AMapLocationClientOption.AMapLocationMode.Hight_Accuracy);
        // 设置定位间隔（毫秒），默认2000ms，此处设为1000ms（按需调整）
        mLocationOption.setInterval(5000);
        // 设置是否返回地址信息（默认false，按需开启）
        mLocationOption.setNeedAddress(false);

        // 将定位参数设置给定位客户端
        mLocationClient.setLocationOption(mLocationOption);
    }

    private AMapLocationListener mLocationListener = new AMapLocationListener() {
        @Override
        public void onLocationChanged(AMapLocation aMapLocation) {
            if (aMapLocation != null) {
                if (aMapLocation.getErrorCode() == 0) {
                    // 定位成功，获取经纬度
                    double latitude = aMapLocation.getLatitude();  // 纬度
                    double longitude = aMapLocation.getLongitude(); // 经度
                    // 处理经纬度（示例：打印日志）
                    Log.d("AmapLocation", "定位成功：纬度=" + latitude + ", 经度=" + longitude);
                    // 可在此处更新UI或保存坐标
                    createMarkers(latitude, longitude);
                    updateMarkers(latitude, longitude);

                } else {
                    // 定位失败，打印错误信息
                    Log.e("AmapLocation", "定位失败：错误码=" + aMapLocation.getErrorCode() +
                            ", 错误信息=" + aMapLocation.getErrorInfo());
                }
            }
        }
    };

    private void updateMarkers(double latitude, double longitude) {
        for (Marker marker : markerList) {
            Object type = marker.getObject();
            LatLng position = marker.getPosition();
            LatLng target = new LatLng(latitude, longitude);
            double v = calculateDistance(position, target);
            if (v < 200) {
                if (!type.equals("已领取")) {
                    marker.setIcon(BitmapDescriptorFactory.fromResource(R.drawable.start2));
                    marker.setObject("可领取");
                }
            }else {

                if (type.equals("礼物")&&!type.equals("已领取")){
                    marker.setIcon(BitmapDescriptorFactory.fromResource(R.drawable.start1));
                    marker.setObject("礼物");
                }
            }

            if (type.equals("已领取")){
                marker.setIcon(BitmapDescriptorFactory.fromResource(R.drawable.start3));
            }
            Log.e("title",type.toString());

        }

    }

    private boolean firstLocation = true;
    private List<Marker> markerList = new ArrayList<>();
    private void createMarkers(double latitude, double longitude) {
        if (firstLocation) {
            firstLocation = false;
            List<LatLng> nearbyPoints = randomLocation(latitude, longitude);
            for (int i = 0; i < 10; i++) {
                LatLng randomLocation = nearbyPoints.get(i);
                MarkerOptions position = new MarkerOptions()
                        .icon(BitmapDescriptorFactory.fromResource(R.drawable.start1))
                        .position(randomLocation);

                position.title("礼物"+1)
                        .snippet("");


                Marker marker = aMap.addMarker(position);
                marker.setObject("礼物");
                markerList.add(marker);
                marker.setClickable(true);
            }
        }




    }

    private List<LatLng> randomLocation(double centerLat, double centerLng) {
        List<LatLng> nearbyPoints = new ArrayList<>();
        Random random = new Random();
        int targetCount = 10; // 生成10个点
        double maxRadius = 1000; // 最大距离：1000米（1公里，可根据需求调整）
        final double EARTH_RADIUS = 6371000; // 地球半径（米）

        // 将中心点经纬度转为弧度（用于坐标计算）
        double centerLatRad = Math.toRadians(centerLat);
        double centerLngRad = Math.toRadians(centerLng);

        for (int i = 0; i < targetCount; i++) {
            // 1. 生成随机极坐标
            double r = random.nextDouble() * maxRadius; // 随机距离中心点的距离
            double theta = random.nextDouble() * 2 * Math.PI; // 随机方向角

            // 2. 极坐标转笛卡尔坐标系偏移量（米）
            double dx = r * Math.cos(theta); // 东西方向偏移（米）
            double dy = r * Math.sin(theta); // 南北方向偏移（米）

            // 3. 米偏移量转经纬度偏移量（度）
            double latOffset = dy / EARTH_RADIUS * (180 / Math.PI); // 纬度偏移（1米≈1/111319度）
            double lngOffset = dx / (EARTH_RADIUS * Math.cos(centerLatRad)) * (180 / Math.PI); // 经度偏移（需考虑纬度余弦修正）

            // 4. 计算最终坐标并添加到列表
            double newLat = centerLat + latOffset;
            double newLng = centerLng + lngOffset;
            nearbyPoints.add(new LatLng(newLat, newLng));
        }

        return nearbyPoints;
    }


    //计算两点之间的距离
    private double calculateDistance(LatLng a, LatLng b) {
        double lat1 = Math.toRadians(a.latitude);
        double lon1 = Math.toRadians(a.longitude);
        double lat2 = Math.toRadians(b.latitude);
        double lon2 = Math.toRadians(b.longitude);

        double dLat = lat2 - lat1;
        double dLon = lon2 - lon1;

        double aHaversine = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(lat1) * Math.cos(lat2) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(aHaversine), Math.sqrt(1 - aHaversine));

        return 6371000 * c; // 距离（米）
    }

    @Override
    protected void onStop() {
        super.onStop();
        // 停止定位（节省资源）
        if (mLocationClient != null) {
            mLocationClient.stopLocation();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 销毁定位客户端（避免内存泄漏）
        if (mLocationClient != null) {
            mLocationClient.onDestroy();
            mLocationClient = null;
            mLocationOption = null;
        }
    }

}
