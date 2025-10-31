package np.com.indrakumarmehta.suitcaseapp.Activity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import np.com.indrakumarmehta.suitcaseapp.SQLiteDatabaseConnection.SQLiteDatabaseClassHelper;

import np.com.indrakumarmehta.suitcaseapp.R;

public class SignInActivity extends AppCompatActivity {

    //declare variable
    EditText UserEmail, UserPassword;
    Button SignInButton;
    TextView gotoSignUpButton;
    String email, password;
    CheckBox RememberUserMail, ShowUserPassword;
    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_in);
        //database class object
        SQLiteDatabaseClassHelper getDatabase = new SQLiteDatabaseClassHelper(this);

        // initialize variable
        UserEmail = findViewById(R.id.txtEmail1);
        UserPassword = findViewById(R.id.txtPassword);
        SignInButton = findViewById(R.id.btnSignIn);
        gotoSignUpButton = findViewById(R.id.txtGotoCreateAccount);
        RememberUserMail = findViewById(R.id.ckbRememberMe);
        ShowUserPassword = findViewById(R.id.ckbShowPassword);
        sharedPreferences = getSharedPreferences("loginPrefs", Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();


        //remember user mail if rememberMe checkbox is checked
        if (sharedPreferences.getBoolean("rememberMe", false)) {
            UserEmail.setText(sharedPreferences.getString("email", ""));
            RememberUserMail.setChecked(true);
        }

        //show user password if showPassword checkbox is checked
        ShowUserPassword.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    UserPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                }else{
                    UserPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                }

            }
        });

        //click listener for login button
        SignInButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //Converted edittext to string
                email = UserEmail.getText().toString();
                password = UserPassword.getText().toString();

                //if condition for null value in edittext
                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(SignInActivity.this, "Please Enter Email and Password",
                            Toast.LENGTH_SHORT).show();
                }
                //Email pattern and password length checked
                else if (Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

                    //created boolean variable for pop up message when login success or not
                    boolean i = getDatabase.checkUserEmailAndPassword(email, password);
                    if (i) {
                        // Save email if Remember Me is checked
                        if (RememberUserMail.isChecked()) {
                            editor.putString("email", email);
                            editor.putBoolean("rememberMe", true);
                        } else {
                            editor.remove("email");
                            editor.putBoolean("rememberMe", false);
                        }
                        editor.apply();

                        SharedPreferences sharedPreferences = getSharedPreferences(
                                "login_pref",
                                Context.MODE_PRIVATE
                        );
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("email_data", email);
                        editor.putString("password_data", password);
                        editor.putBoolean("is_logged_in", true);
                        editor.apply();
                        Toast.makeText(SignInActivity.this, "Login Success",
                                Toast.LENGTH_SHORT).show();
                        Intent userLogin = new Intent(SignInActivity.this,
                                DashboardActivity.class);

                        // login.putExtra("Email", email);
                        getEmail();
                        startActivity(userLogin);
                        finish();

                    } else {
                        Toast.makeText(SignInActivity.this, "Invalid Credential",
                                Toast.LENGTH_SHORT).show();
                    }
                }
                //if email pattern is wrong show this message
                else {
                    Toast.makeText(SignInActivity.this, "Please check your Email and re-enter ",
                            Toast.LENGTH_LONG).show();
                    UserEmail.setError(" Valid Email is required");
                }
            }
        });

        //click listener for goto signup button
        gotoSignUpButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(SignInActivity.this, SignUpActivity.class));
            }
        });
    }
    //SharedPreferences
    public void getEmail() {
        SharedPreferences sp=getSharedPreferences("Login", MODE_PRIVATE);
        SharedPreferences.Editor Ed=sp.edit();
        Ed.putString("email",email );
        Ed.apply();
    }
}