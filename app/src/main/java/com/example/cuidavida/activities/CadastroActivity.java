package com.example.cuidavida;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class CadastroActivity extends AppCompatActivity {

    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro);

        firebaseAuth = FirebaseAuth.getInstance();

        EditText campoNome = findViewById(R.id.campoNome);
        EditText campoEmail = findViewById(R.id.campoEmailCadastro);
        EditText campoSenha = findViewById(R.id.campoSenhaCadastro);
        EditText campoConfirmarSenha = findViewById(R.id.campoConfirmarSenha);

        Button botaoCadastrar = findViewById(R.id.botaoCadastrar);

        TextView botaoMostrarSenha =
                findViewById(R.id.botaoMostrarSenhaCadastro);

        TextView botaoMostrarConfirmarSenha =
                findViewById(R.id.botaoMostrarConfirmarSenha);

        // Controle independente da senha
        final boolean[] senhaVisivel = {false};

        // Controle independente da confirmação de senha
        final boolean[] confirmarSenhaVisivel = {false};

        // Mostrar ou esconder a senha principal
        botaoMostrarSenha.setOnClickListener(v -> {

            if (!senhaVisivel[0]) {

                campoSenha.setTransformationMethod(
                        android.text.method.HideReturnsTransformationMethod
                                .getInstance()
                );

                botaoMostrarSenha.setText("◎");
                botaoMostrarSenha.setContentDescription("Ocultar senha");

                senhaVisivel[0] = true;

            } else {

                campoSenha.setTransformationMethod(
                        android.text.method.PasswordTransformationMethod
                                .getInstance()
                );

                botaoMostrarSenha.setText("◉");
                botaoMostrarSenha.setContentDescription("Mostrar senha");

                senhaVisivel[0] = false;
            }

            campoSenha.setSelection(campoSenha.getText().length());
        });

        // Mostrar ou esconder a confirmação da senha
        botaoMostrarConfirmarSenha.setOnClickListener(v -> {

            if (!confirmarSenhaVisivel[0]) {

                campoConfirmarSenha.setTransformationMethod(
                        android.text.method.HideReturnsTransformationMethod
                                .getInstance()
                );

                botaoMostrarConfirmarSenha.setText("◎");
                botaoMostrarConfirmarSenha.setContentDescription(
                        "Ocultar confirmação de senha"
                );

                confirmarSenhaVisivel[0] = true;

            } else {

                campoConfirmarSenha.setTransformationMethod(
                        android.text.method.PasswordTransformationMethod
                                .getInstance()
                );

                botaoMostrarConfirmarSenha.setText("◉");
                botaoMostrarConfirmarSenha.setContentDescription(
                        "Mostrar confirmação de senha"
                );

                confirmarSenhaVisivel[0] = false;
            }

            campoConfirmarSenha.setSelection(
                    campoConfirmarSenha.getText().length()
            );
        });

        // Botão de cadastro
        botaoCadastrar.setOnClickListener(v -> {

            String nome = campoNome.getText().toString().trim();
            String email = campoEmail.getText().toString().trim();
            String senha = campoSenha.getText().toString();
            String confirmarSenha =
                    campoConfirmarSenha.getText().toString();

            // Verifica campos vazios
            if (nome.isEmpty() || email.isEmpty()
                    || senha.isEmpty() || confirmarSenha.isEmpty()) {

                Toast.makeText(this,
                        "Preencha todos os campos!",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            // Verifica formato do e-mail
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

                Toast.makeText(this,
                        "Digite um e-mail válido!",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            // Verifica se as senhas são iguais
            if (!senha.equals(confirmarSenha)) {

                Toast.makeText(this,
                        "As senhas não coincidem!",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            // Verifica tamanho mínimo da senha
            if (senha.length() < 6) {

                Toast.makeText(this,
                        "A senha precisa ter pelo menos 6 caracteres!",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            botaoCadastrar.setEnabled(false);

            // Cria a conta no Firebase
            firebaseAuth.createUserWithEmailAndPassword(email, senha)
                    .addOnCompleteListener(this, task -> {

                        if (task.isSuccessful()) {

                            FirebaseUser usuario =
                                    firebaseAuth.getCurrentUser();

                            if (usuario != null) {

                                // Envia e-mail de verificação
                                usuario.sendEmailVerification()
                                        .addOnCompleteListener(verificacao -> {

                                            // Encerra a sessão criada
                                            // automaticamente pelo cadastro
                                            firebaseAuth.signOut();

                                            botaoCadastrar.setEnabled(true);

                                            if (verificacao.isSuccessful()) {

                                                Toast.makeText(this,
                                                        "Conta criada com sucesso! " +
                                                        "Verifique seu e-mail e depois " +
                                                        "faça login.",
                                                        Toast.LENGTH_LONG).show();

                                                finish();

                                            } else {

                                                Toast.makeText(this,
                                                        "Conta criada, mas não foi " +
                                                        "possível enviar o e-mail. " +
                                                        "Tente fazer login para " +
                                                        "reenviar a verificação.",
                                                        Toast.LENGTH_LONG).show();

                                                finish();
                                            }
                                        });

                            } else {

                                botaoCadastrar.setEnabled(true);

                                Toast.makeText(this,
                                        "Conta criada, mas não conseguimos " +
                                        "obter os dados do usuário.",
                                        Toast.LENGTH_LONG).show();
                            }

                        } else {

                            botaoCadastrar.setEnabled(true);

                            Toast.makeText(this,
                                    "Não foi possível criar a conta. " +
                                    "Verifique os dados ou tente outro e-mail.",
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }
}