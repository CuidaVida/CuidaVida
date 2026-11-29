package com.example.cuidavida;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_login);

        firebaseAuth = FirebaseAuth.getInstance();

        EditText campoEmail = findViewById(R.id.campoEmail);
        EditText campoSenha = findViewById(R.id.campoSenha);

        Button botaoEntrar = findViewById(R.id.botaoEntrar);
        Button botaoMostrarSenha = findViewById(R.id.botaoMostrarSenha);
        Button botaoIrCadastro = findViewById(R.id.botaoIrCadastro);

        // Mostrar ou esconder a senha
        botaoMostrarSenha.setOnClickListener(v -> {

            if (campoSenha.getTransformationMethod()
                    instanceof android.text.method.PasswordTransformationMethod) {

                // Mostrar senha
                campoSenha.setTransformationMethod(
                        android.text.method.HideReturnsTransformationMethod
                                .getInstance()
                );

                botaoMostrarSenha.setText("🙈");

            } else {

                // Esconder senha
                campoSenha.setTransformationMethod(
                        android.text.method.PasswordTransformationMethod
                                .getInstance()
                );

                botaoMostrarSenha.setText("👁");
            }

            // Mantém o cursor no final
            campoSenha.setSelection(
                    campoSenha.getText().length()
            );
        });

        // Ir para a tela de cadastro
        botaoIrCadastro.setOnClickListener(v -> {

            Intent intent = new Intent(
                    LoginActivity.this,
                    CadastroActivity.class
            );

            startActivity(intent);
        });

        // Fazer login
        botaoEntrar.setOnClickListener(v -> {

            String email = campoEmail.getText()
                    .toString()
                    .trim();

            String senha = campoSenha.getText()
                    .toString();

            // Verifica campos vazios
            if (email.isEmpty() || senha.isEmpty()) {

                Toast.makeText(
                        this,
                        "Preencha todos os campos!",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // Verifica formato do e-mail
            if (!Patterns.EMAIL_ADDRESS
                    .matcher(email)
                    .matches()) {

                Toast.makeText(
                        this,
                        "Digite um e-mail válido!",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // Desativa botão enquanto verifica
            botaoEntrar.setEnabled(false);

            firebaseAuth.signInWithEmailAndPassword(
                    email,
                    senha
            ).addOnCompleteListener(this, task -> {

                botaoEntrar.setEnabled(true);

                if (task.isSuccessful()) {

                    FirebaseUser usuario =
                            firebaseAuth.getCurrentUser();

                    if (usuario != null) {

                        // Verifica se o e-mail foi confirmado
                        if (usuario.isEmailVerified()) {

                            // Login confirmado
                            Intent intent = new Intent(
                                    LoginActivity.this,
                                    InicioActivity.class
                            );

                            intent.setFlags(
                                    Intent.FLAG_ACTIVITY_NEW_TASK |
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                            );

                            startActivity(intent);

                            finish();

                        } else {

                            // E-mail não verificado
                            usuario.sendEmailVerification()
                                    .addOnCompleteListener(
                                            verificacao -> {

                                                firebaseAuth.signOut();

                                                if (verificacao.isSuccessful()) {

                                                    Toast.makeText(
                                                            LoginActivity.this,
                                                            "Seu e-mail ainda não foi " +
                                                            "verificado. Enviamos um " +
                                                            "novo link para você.",
                                                            Toast.LENGTH_LONG
                                                    ).show();

                                                } else {

                                                    Toast.makeText(
                                                            LoginActivity.this,
                                                            "Seu e-mail ainda não foi " +
                                                            "verificado. Não foi possível " +
                                                            "reenviar o link agora.",
                                                            Toast.LENGTH_LONG
                                                    ).show();
                                                }
                                            });
                        }

                    } else {

                        Toast.makeText(
                                this,
                                "Não foi possível obter os dados da conta.",
                                Toast.LENGTH_LONG
                        ).show();
                    }

                } else {

                    // Identifica o erro do Firebase
                    String codigoErro = "";

                    if (task.getException()
                            instanceof FirebaseAuthException) {

                        FirebaseAuthException erro =
                                (FirebaseAuthException)
                                        task.getException();

                        codigoErro = erro.getErrorCode();
                    }

                    String mensagem;

                    switch (codigoErro) {

                        case "ERROR_INVALID_EMAIL":

                            mensagem = "O e-mail informado é inválido.";
                            break;

                        case "ERROR_USER_NOT_FOUND":
                        case "ERROR_WRONG_PASSWORD":
                        case "ERROR_INVALID_CREDENTIAL":

                            mensagem = "E-mail ou senha incorretos.";
                            break;

                        case "ERROR_TOO_MANY_REQUESTS":

                            mensagem = "Muitas tentativas. Tente novamente mais tarde.";
                            break;

                        case "ERROR_USER_DISABLED":

                            mensagem = "Esta conta está desativada.";
                            break;

                        default:

                            mensagem = "Não foi possível fazer login. " +
                                    "Verifique seu e-mail e senha.";
                            break;
                    }

                    Toast.makeText(
                            this,
                            mensagem,
                            Toast.LENGTH_LONG
                    ).show();
                }
            });
        });
    }
}