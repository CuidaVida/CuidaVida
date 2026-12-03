package com.example.cuidavida;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class PerfilActivity extends AppCompatActivity {

    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_perfil);

        firebaseAuth = FirebaseAuth.getInstance();

        // Componentes da tela
        Button botaoVoltar = findViewById(R.id.botaoVoltarPerfil);

        TextView textoNome = findViewById(R.id.textoNomePerfil);
        TextView textoEmail = findViewById(R.id.textoEmailPerfil);

        Button botaoEditarPerfil =
                findViewById(R.id.botaoEditarPerfil);

        LinearLayout opcaoMeusDados =
                findViewById(R.id.opcaoMeusDados);

        LinearLayout opcaoSeguranca =
                findViewById(R.id.opcaoSeguranca);

        LinearLayout opcaoNotificacoes =
                findViewById(R.id.opcaoNotificacoes);

        LinearLayout opcaoAcessibilidade =
                findViewById(R.id.opcaoAcessibilidade);

        LinearLayout opcaoModoUso =
                findViewById(R.id.opcaoModoUso);

        LinearLayout opcaoSair =
                findViewById(R.id.opcaoSair);

        // Obtém o usuário atualmente conectado
        FirebaseUser usuario = firebaseAuth.getCurrentUser();

        if (usuario != null) {

            // Mostra o e-mail real do usuário
            String email = usuario.getEmail();

            if (email != null) {
                textoEmail.setText(email);
            }

            // Verifica se o Firebase possui nome cadastrado
            String nome = usuario.getDisplayName();

            if (nome != null && !nome.trim().isEmpty()) {

                textoNome.setText(nome);

            } else {

                textoNome.setText("Usuário CuidaVida");
            }

        } else {

            // Se não houver usuário conectado,
            // volta para a tela de login
            abrirLogin();
        }

        // Botão voltar
        botaoVoltar.setOnClickListener(v -> finish());

        // Meus dados
        opcaoMeusDados.setOnClickListener(v -> {

            Toast.makeText(this,
                    "Área Meus Dados em desenvolvimento",
                    Toast.LENGTH_SHORT).show();
        });

        // Segurança e senha
        opcaoSeguranca.setOnClickListener(v -> {

            Toast.makeText(this,
                    "Área Segurança e Senha em desenvolvimento",
                    Toast.LENGTH_SHORT).show();
        });

        // Notificações
        opcaoNotificacoes.setOnClickListener(v -> {

            Toast.makeText(this,
                    "Configurações de notificações em desenvolvimento",
                    Toast.LENGTH_SHORT).show();
        });

        // Acessibilidade
        opcaoAcessibilidade.setOnClickListener(v -> {

            Toast.makeText(this,
                    "Configurações de acessibilidade em desenvolvimento",
                    Toast.LENGTH_SHORT).show();
        });

        // Modo de uso
        opcaoModoUso.setOnClickListener(v -> {

            Toast.makeText(this,
                    "Modo de uso em desenvolvimento",
                    Toast.LENGTH_SHORT).show();
        });

        // Sair da conta
        opcaoSair.setOnClickListener(v -> confirmarSaida());

        // Editar perfil
        botaoEditarPerfil.setOnClickListener(v -> {

            Intent intent = new Intent(
                    PerfilActivity.this,
                    EditarPerfilActivity.class
            );

            startActivity(intent);
        });
    }

    private void confirmarSaida() {

        new AlertDialog.Builder(this)

                .setTitle("Sair da conta")

                .setMessage("Tem certeza de que deseja sair do CuidaVida?")

                .setPositiveButton("Sair", (dialog, which) -> {

                    // Encerra a sessão Firebase
                    firebaseAuth.signOut();

                    // Abre a tela de login
                    abrirLogin();
                })

                .setNegativeButton("Cancelar", null)

                .show();
    }

    private void abrirLogin() {

        Intent intent = new Intent(
                PerfilActivity.this,
                BoasVindasActivity.class
        );

        // Limpa as telas anteriores
        // para impedir que o usuário volte
        // para a conta que acabou de sair
        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);

        finish();
    }
}