package np.com.indrakumarmehta.suitcaseapp.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import np.com.indrakumarmehta.suitcaseapp.R;

public class HomePageActivity extends AppCompatActivity {
    Button btnSignInLanding, btnSignUpLanding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_page);
        btnSignInLanding = findViewById(R.id.btnSignInLanding);
        btnSignUpLanding = findViewById(R.id.btnSignUpLanding);

        //goto Sign in page
        btnSignInLanding.setOnClickListener(v -> {
            Intent intent = new Intent(HomePageActivity.this, SignInActivity.class);
            startActivity(intent);
        });

        //goto Sign up page
        btnSignUpLanding.setOnClickListener(v -> {
            Intent intent = new Intent(HomePageActivity.this, SignUpActivity.class);
            startActivity(intent);
        });

    }
}