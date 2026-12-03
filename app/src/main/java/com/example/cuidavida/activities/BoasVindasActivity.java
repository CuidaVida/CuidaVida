package com.example.cuidavida;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class BoasVindasActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Verifica se existe uma sessão de usuário
        FirebaseAuth autenticacao = FirebaseAuth.getInstance();
        FirebaseUser usuarioAtual = autenticacao.getCurrentUser();

        // Se existe usuário e ele verificou o e-mail,
        // abre diretamente a tela principal
        if (usuarioAtual != null && usuarioAtual.isEmailVerified()) {

            Intent intent = new Intent(
                    BoasVindasActivity.this,
                    InicioActivity.class
            );

            startActivity(intent);

            // Impede que a tela de boas-vindas fique aberta
            finish();

            return;
        }

        // Se não há usuário autenticado,
        // mostra a tela de boas-vindas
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