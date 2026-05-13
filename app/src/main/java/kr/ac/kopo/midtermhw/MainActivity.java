package kr.ac.kopo.midtermhw;

import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import java.util.Locale;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private ConstraintLayout mainLayout;
    private TextView statusText, timerText, countText;
    private ProgressBar progressBar;

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private CountDownTimer timer;
    private DbHelper dbHelper;
    private boolean isRunning = false;

    private long timeLeftInMillis = 1500000;
    //private long timeLeftInMillis = 5000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mainLayout = findViewById(R.id.mainLayout);
        statusText = findViewById(R.id.statusTextView);
        timerText = findViewById(R.id.timerTextView);
        countText = findViewById(R.id.todayCountTextView);
        progressBar = findViewById(R.id.timerProgressBar);

        dbHelper = new DbHelper(this);
        countText.setText(dbHelper.getTodayCount() + "회");

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float z = event.values[2];

        if (z < -8.0 && !isRunning) {
            isRunning = true;
            statusText.setText("집중 모드 작동 중!");
            mainLayout.setBackgroundColor(Color.parseColor("#1B5E20"));
            startTimer();
        } else if (z > 8.0 && isRunning) {
            isRunning = false;
            statusText.setText("일시 정지됨. 다시 뒤집으면 재개합니다.");
            mainLayout.setBackgroundColor(Color.parseColor("#1A237E"));
            if (timer != null) {
                timer.cancel();
            }
        }
    }

    private void startTimer() {
        timer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long ms) {
                timeLeftInMillis = ms;
                updateInterface();
            }

            @Override
            public void onFinish() {
                dbHelper.addCount();
                countText.setText(dbHelper.getTodayCount() + "회");
                isRunning = false;
                timeLeftInMillis = 1500000;
                statusText.setText("수고하셨습니다! 한 세트 완료!");
                updateInterface();
            }
        }.start();
    }

    private void updateInterface() {
        int min = (int) (timeLeftInMillis / 60000);
        int sec = (int) (timeLeftInMillis % 60000 / 1000);
        timerText.setText(String.format(Locale.getDefault(), "%02d:%02d", min, sec));
        progressBar.setProgress((int) (timeLeftInMillis / 1000));
    }

    @Override
    protected void onResume() {
        super.onResume();
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}