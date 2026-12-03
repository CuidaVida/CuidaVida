package com.example.cuidavida;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AdicionarContatoActivity extends AppCompatActivity {

    private FirebaseAuth autenticacao;
    private FirebaseFirestore bancoDados;

    private EditText campoNome;
    private EditText campoParentesco;
    private EditText campoTelefone;
    private EditText campoTipo;

    private Button botaoSalvar;
    private Button botaoCancelar;

    private String contatoId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_adicionar_contato);

        autenticacao = FirebaseAuth.getInstance();
        bancoDados = FirebaseFirestore.getInstance();

        campoNome = findViewById(R.id.campoNomeContato);
        campoParentesco = findViewById(R.id.campoParentescoContato);
        campoTelefone = findViewById(R.id.campoTelefoneContato);
        campoTipo = findViewById(R.id.campoTipoContato);

        botaoSalvar = findViewById(R.id.botaoSalvarContato);
        botaoCancelar = findViewById(R.id.botaoCancelarContato);

        botaoCancelar.setOnClickListener(v -> finish());

        botaoSalvar.setOnClickListener(v -> salvarContato());

        // Verifica se estamos editando um contato
        contatoId = getIntent().getStringExtra("contatoId");

        if (contatoId != null) {
            botaoSalvar.setText("Salvar alterações");
            carregarContatoParaEdicao();
        }
    }

    private void carregarContatoParaEdicao() {

        if (autenticacao.getCurrentUser() == null) {
            finish();
            return;
        }

        String uid = autenticacao.getCurrentUser().getUid();

        bancoDados.collection("usuarios")
                .document(uid)
                .collection("contatos")
                .document(contatoId)
                .get()
                .addOnSuccessListener(documento -> {

                    if (!documento.exists()) {
                        Toast.makeText(this, "Contato não encontrado.",
                                Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }

                    campoNome.setText(documento.getString("nome"));
                    campoParentesco.setText(documento.getString("parentesco"));
                    campoTelefone.setText(documento.getString("telefone"));
                    campoTipo.setText(documento.getString("tipo"));
                })
                .addOnFailureListener(erro ->
                        Toast.makeText(this,
                                "Erro ao carregar contato: " + erro.getMessage(),
                                Toast.LENGTH_LONG).show()
                );
    }

    private void salvarContato() {

        String nome = campoNome.getText().toString().trim();
        String parentesco = campoParentesco.getText().toString().trim();
        String telefone = campoTelefone.getText().toString().trim();
        String tipo = campoTipo.getText().toString().trim();

        if (nome.isEmpty() || telefone.isEmpty() || tipo.isEmpty()) {

            Toast.makeText(this,
                    "Preencha o nome, telefone e tipo de contato.",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        if (autenticacao.getCurrentUser() == null) {

            Toast.makeText(this,
                    "Faça login novamente.",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        String uid = autenticacao.getCurrentUser().getUid();

        Map<String, Object> contato = new HashMap<>();

        contato.put("nome", nome);
        contato.put("parentesco", parentesco);
        contato.put("telefone", telefone);
        contato.put("tipo", tipo);

        botaoSalvar.setEnabled(false);

        if (contatoId != null) {

            // Atualizar contato existente
            bancoDados.collection("usuarios")
                    .document(uid)
                    .collection("contatos")
                    .document(contatoId)
                    .update(contato)
                    .addOnSuccessListener(v -> {

                        Toast.makeText(this,
                                "Contato atualizado com sucesso!",
                                Toast.LENGTH_LONG).show();

                        finish();
                    })
                    .addOnFailureListener(erro -> {

                        botaoSalvar.setEnabled(true);

                        Toast.makeText(this,
                                "Erro ao atualizar: " + erro.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });

        } else {

            // Cadastrar novo contato
            contato.put("ownerUid", uid);
            contato.put("createdByUid", uid);
            contato.put("criadoEm", FieldValue.serverTimestamp());

            bancoDados.collection("usuarios")
                    .document(uid)
                    .collection("contatos")
                    .add(contato)
                    .addOnSuccessListener(documento -> {

                        Toast.makeText(this,
                                "Contato cadastrado com sucesso!",
                                Toast.LENGTH_LONG).show();

                        finish();
                    })
                    .addOnFailureListener(erro -> {

                        botaoSalvar.setEnabled(true);

                        Toast.makeText(this,
                                "Erro ao cadastrar contato: " + erro.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });
        }
    }
}