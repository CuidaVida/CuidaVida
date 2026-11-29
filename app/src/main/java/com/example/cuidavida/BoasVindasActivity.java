package com.example.cuidavida;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class BoasVindasActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_boas_vindas);

        // Botão Criar conta
        Button botaoCriarConta =
                findViewById(R.id.botaoCriarConta);

        // Botão Entrar na conta
        Button botaoEntrar =
                findViewById(R.id.botaoEntrar);

        // Abre a tela de cadastro
        botaoCriarConta.setOnClickListener(v -> {

            Intent intent = new Intent(
                    BoasVindasActivity.this,
                    CadastroActivity.class
            );

            startActivity(intent);
        });

        // Abre a tela de login
        botaoEntrar.setOnClickListener(v -> {

            Intent intent = new Intent(
                    BoasVindasActivity.this,
                    LoginActivity.class
            );

            startActivity(intent);
        });
    }
}