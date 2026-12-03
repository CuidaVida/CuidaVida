package com.example.cuidavida;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

public class EditarPerfilActivity extends AppCompatActivity {

    private FirebaseAuth firebaseAuth;

    private EditText campoNome;
    private TextView textoEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_editar_perfil);

        firebaseAuth = FirebaseAuth.getInstance();

        campoNome = findViewById(R.id.campoNomeEditarPerfil);
        textoEmail = findViewById(R.id.textoEmailEditarPerfil);

        Button botaoVoltar =
                findViewById(R.id.botaoVoltarEditarPerfil);

        Button botaoCancelar =
                findViewById(R.id.botaoCancelarEditarPerfil);

        Button botaoSalvar =
                findViewById(R.id.botaoSalvarPerfil);

        Button botaoAlterarFoto =
                findViewById(R.id.botaoAlterarFoto);

        FirebaseUser usuario = firebaseAuth.getCurrentUser();

        if (usuario == null) {
            finish();
            return;
        }

        // Carrega os dados atuais
        if (usuario.getDisplayName() != null) {
            campoNome.setText(usuario.getDisplayName());
        }

        if (usuario.getEmail() != null) {
            textoEmail.setText(usuario.getEmail());
        }

        // Voltar
        botaoVoltar.setOnClickListener(v -> finish());

        // Cancelar
        botaoCancelar.setOnClickListener(v -> finish());

        // Alterar foto (implementaremos depois)
        botaoAlterarFoto.setOnClickListener(v -> {

            Toast.makeText(this,
                    "A escolha da foto será implementada na próxima etapa.",
                    Toast.LENGTH_SHORT).show();
        });

        // Salvar alterações
        botaoSalvar.setOnClickListener(v -> salvarPerfil());
    }

    private void salvarPerfil() {

        FirebaseUser usuario = firebaseAuth.getCurrentUser();

        if (usuario == null) {
            return;
        }

        String nome = campoNome.getText().toString().trim();

        if (nome.isEmpty()) {

            campoNome.setError("Digite seu nome.");
            campoNome.requestFocus();
            return;
        }

        UserProfileChangeRequest atualizacao =
                new UserProfileChangeRequest.Builder()
                        .setDisplayName(nome)
                        .build();

        usuario.updateProfile(atualizacao)
                .addOnSuccessListener(unused -> {

                    Toast.makeText(this,
                            "Perfil atualizado com sucesso!",
                            Toast.LENGTH_SHORT).show();

                    finish();
                })
                .addOnFailureListener(erro -> {

                    Toast.makeText(this,
                            "Não foi possível atualizar o perfil.",
                            Toast.LENGTH_LONG).show();
                });
    }
}