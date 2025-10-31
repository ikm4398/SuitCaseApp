package np.com.indrakumarmehta.suitcaseapp.Activity;

import android.content.Intent;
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

public class SignUpActivity extends AppCompatActivity {
    //variable declaration
    EditText userFirstName,UserLastName, UserEmail, Password1, ConfirmPassword;
    Button SignInButton;
    TextView GotoSignInPage;
    CheckBox ShowPasswordUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        //databaseClass object creation
        SQLiteDatabaseClassHelper getDatabase = new SQLiteDatabaseClassHelper(this);

        //For input value
        userFirstName = findViewById(R.id.txtFirstName);
        UserLastName = findViewById(R.id.txtLastName);
        UserEmail = findViewById(R.id.txtEmail);
        Password1 = findViewById(R.id.txtPassword1);
        ConfirmPassword = findViewById(R.id.txtPassword2);
        ShowPasswordUser = findViewById(R.id.ckbShowPassword);


        //For Registration and Login redirection Button
        SignInButton = findViewById(R.id.btnSignUp);
        GotoSignInPage = findViewById(R.id.txtGotoLogin);

        // show password and confirm password
        ShowPasswordUser.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if(isChecked){
                    Password1.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    ConfirmPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                } else {
                    Password1.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    ConfirmPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                }
            }
        });

        //Click listener add for signup button
        SignInButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                //define string for input
                String fname = userFirstName.getText().toString();
                String lname = UserLastName.getText().toString();
                String email = UserEmail.getText().toString();
                String password = Password1.getText().toString();
                String cpassword = ConfirmPassword.getText().toString();


                //Empty value checked
                if (fname.isEmpty() || lname.isEmpty() || email.isEmpty() || password.isEmpty() || cpassword.isEmpty()) {
                    Toast.makeText(SignUpActivity.this, "Enter all data", Toast.LENGTH_SHORT).show();

                } else {

                    if (Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

                        //password length checked
                        if (password.length() >= 8) {

                            //password and confirm password checked
                            if (password.equals(cpassword)) {

                                //email already exist or not checked
                                boolean checkuser = getDatabase.checkUserEmail(email);

                                if (!checkuser) {
                                    Toast.makeText(SignUpActivity.this, "user already exist", Toast.LENGTH_SHORT).show();
                                } else {
                                    //insert data in database
                                    boolean i = getDatabase.insertUserData(fname, lname, email, password);
                                    // after successfully inserted
                                    if (i) {
                                        Toast.makeText(SignUpActivity.this, "successfully update", Toast.LENGTH_SHORT).show();
                                        startActivity(new Intent(SignUpActivity.this, SignInActivity.class));
                                    }

                                    // if failed to update
                                    else {
                                        Toast.makeText(SignUpActivity.this, "Failed to update", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            }
                            // if confirm password doesn't match
                            else {
                                ConfirmPassword.setError("confirm password doesn't match");
                                Toast.makeText(SignUpActivity.this, "confirm password doesn't match", Toast.LENGTH_SHORT).show();
                            }
                        }

                        //if password length doesn't match
                        else {
                            Password1.setError("minimum 8 length");
                            Toast.makeText(SignUpActivity.this, "Enter 8 digit password", Toast.LENGTH_SHORT).show();
                        }
                    }

                    //if email pattern doesn't match
                    else {
                        UserEmail.setError("enter valid email");
                        Toast.makeText(SignUpActivity.this, "Enter valid email", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        //Click listener add for login redirection
        GotoSignInPage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(SignUpActivity.this, "Redirecting to Login", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(SignUpActivity.this, SignInActivity.class));
            }
        });
    }
}