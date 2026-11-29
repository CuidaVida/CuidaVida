package com.example.cuidavida;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class InicioActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inicio);

        // Busca o usuário que está autenticado no Firebase
        FirebaseUser usuario = FirebaseAuth.getInstance().getCurrentUser();

        // Referência ao texto da saudação
        TextView textoSaudacao = findViewById(R.id.textoSaudacao);

        // Por enquanto, usa o nome do e-mail como saudação
        if (usuario != null && usuario.getEmail() != null) {

            String email = usuario.getEmail();

            // Pega a parte do e-mail antes do @
            String nomeUsuario = email.substring(0, email.indexOf("@"));

            textoSaudacao.setText("Olá, " + nomeUsuario + "!");
        }

        // Botões da Home
        Button botaoMedicamentos =
                findViewById(R.id.botaoMedicamentos);

        Button botaoEmergencia =
                findViewById(R.id.botaoEmergencia);

        Button botaoPerfil =
                findViewById(R.id.botaoPerfil);

        Button botaoMarcarTomado =
                findViewById(R.id.botaoMarcarTomado);

        // Medicamentos - funcionalidade ainda em construção
        botaoMedicamentos.setOnClickListener(v -> {

            Toast.makeText(this,
                    "Área de medicamentos em desenvolvimento!",
                    Toast.LENGTH_SHORT).show();
        });

        // Botão de marcar medicamento como tomado
        botaoMarcarTomado.setOnClickListener(v -> {

            Toast.makeText(this,
                    "Funcionalidade de medicamentos será implementada em breve!",
                    Toast.LENGTH_SHORT).show();
        });

        // SOS - abre o discador com o número 192
        botaoEmergencia.setOnClickListener(v -> {

            Intent intent = new Intent(
                    Intent.ACTION_DIAL,
                    Uri.parse("tel:192")
            );

            startActivity(intent);
        });

        // Perfil - abre a tela Meu Perfil
        botaoPerfil.setOnClickListener(v -> {

            Intent intent = new Intent(
                    InicioActivity.this,
                    PerfilActivity.class
            );

            startActivity(intent);
        });
    }
}