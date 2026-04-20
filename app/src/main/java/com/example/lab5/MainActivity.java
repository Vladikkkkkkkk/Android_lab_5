package com.example.lab5;

import android.animation.ObjectAnimator;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer, magnetometer;

    private float[] gravity = new float[3];
    private float[] geomagnetic = new float[3];
    private boolean hasGravity = false, hasMagnetic = false;

    private ImageView ivNeedle;
    private TextView tvDegrees, tvDirection, tvAccuracy;

    private float currentDegree = 0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ivNeedle = findViewById(R.id.ivNeedle);
        tvDegrees = findViewById(R.id.tvDegrees);
        tvDirection = findViewById(R.id.tvDirection);
        tvAccuracy = findViewById(R.id.tvAccuracy);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
    }

    @Override
    protected void onResume() {
        super.onResume();
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
        sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_GAME);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            System.arraycopy(event.values, 0, gravity, 0, 3);
            hasGravity = true;
        } else if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            System.arraycopy(event.values, 0, geomagnetic, 0, 3);
            hasMagnetic = true;
        }

        if (!hasGravity || !hasMagnetic) return;

        float[] R = new float[9];
        float[] I = new float[9];

        if (!SensorManager.getRotationMatrix(R, I, gravity, geomagnetic)) return;

        float[] orientation = new float[3];
        SensorManager.getOrientation(R, orientation);

        float azimuthRad = orientation[0];
        float degrees = (float) Math.toDegrees(azimuthRad);
        degrees = (degrees + 360) % 360;

        float rotation = -degrees;

        ObjectAnimator animator = ObjectAnimator.ofFloat(ivNeedle, "rotation", currentDegree, rotation);
        animator.setDuration(150);
        animator.setInterpolator(new LinearInterpolator());
        animator.start();

        currentDegree = rotation;

        tvDegrees.setText(String.format("%.0f°", degrees));
        tvDirection.setText(getDirection(degrees));
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        if (sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            String[] labels = {"Ненадійно", "Низька", "Середня", "Висока"};
        }
    }

    private String getDirection(float deg) {
        if (deg < 22.5 || deg >= 337.5) return "Північ (N)";
        if (deg < 67.5) return "ПнСх (NE)";
        if (deg < 112.5) return "Схід (E)";
        if (deg < 157.5) return "ПдСх (SE)";
        if (deg < 202.5) return "Південь (S)";
        if (deg < 247.5) return "ПдЗх (SW)";
        if (deg < 292.5) return "Захід (W)";
        return "ПнЗх (NW)";
    }
}