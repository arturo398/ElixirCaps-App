package com.art.elixircaps;

import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.ImageView;
import android.content.Intent;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.art.database.DBHelper;
import com.art.elixircaps.R;

public class MainActivity extends AppCompatActivity {

    DBHelper dbHelper;
    EditText editTextUser;
    EditText editTextPassword;
    Button buttonLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Ajuste para los bordes del sistema (status bar, navigation bar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 🔹 Vistas
        ImageView logo = findViewById(R.id.logo);
        CardView card = findViewById(R.id.cardLogin);
        Button buttonLogin = findViewById(R.id.buttonLogin);
        editTextUser = findViewById(R.id.editTextUser);
        editTextPassword = findViewById(R.id.editTextPassword);

        // 🔹 Carga de animaciones
        Animation animation = AnimationUtils.loadAnimation(this, R.anim.fade_in_up);

        // 🔹 Aplicación de animaciones
        logo.startAnimation(animation);
        card.startAnimation(animation);

        //Inicializar base de datos
        dbHelper = new DBHelper(this);

        //Accion del boton Ingresar

        buttonLogin.setOnClickListener(v -> {

            String email = editTextUser.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()){
                Toast.makeText(this, "Por favor, complete todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }


            //Validar usuario
            if(dbHelper.validarUsuario(email,password)){
                Toast.makeText(this, "Inicio de sesion exitoso", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MainActivity.this, PrincipalActivity.class);
                startActivity(intent);
                finish();
            }else{
                Toast.makeText(this, "Email o contraseña incorrectos", Toast.LENGTH_SHORT).show();
            }

            //overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }
}
