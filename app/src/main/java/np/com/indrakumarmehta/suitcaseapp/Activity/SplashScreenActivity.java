package np.com.indrakumarmehta.suitcaseapp.Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import np.com.indrakumarmehta.suitcaseapp.R;

public class SplashScreenActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                checkUserLogin();
            }
        }, 2500);
    }
    private void checkUserLogin() {
        SharedPreferences sharedPreferences = getSharedPreferences("login_pref", MODE_PRIVATE);
        boolean defaultValue = false;
        boolean isLoggedAlready = sharedPreferences.getBoolean("is_logged_in", defaultValue);

        Intent intent;
        if (isLoggedAlready) {
            intent = new Intent(SplashScreenActivity.this, DashboardActivity.class);
        } else {
            intent = new Intent(SplashScreenActivity.this, HomePageActivity.class);
        }
        startActivity(intent);
        finish();

    }
}