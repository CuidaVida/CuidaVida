package com.example.cuidavida;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class DetalhesContatoActivity extends AppCompatActivity {

    private FirebaseFirestore bancoDados;
    private FirebaseAuth autenticacao;

    private String contatoId;
    private String uid;

    private TextView detalheNome;
    private TextView detalheParentesco;
    private TextView detalheTelefone;
    private TextView detalheTipo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalhes_contato);

        bancoDados = FirebaseFirestore.getInstance();
        autenticacao = FirebaseAuth.getInstance();

        if (autenticacao.getCurrentUser() == null) {
            finish();
            return;
        }

        uid = autenticacao.getCurrentUser().getUid();
        contatoId = getIntent().getStringExtra("contatoId");

        if (contatoId == null || contatoId.isEmpty()) {
            Toast.makeText(this, "Contato não encontrado.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        detalheNome = findViewById(R.id.detalheNomeContato);
        detalheParentesco = findViewById(R.id.detalheParentescoContato);
        detalheTelefone = findViewById(R.id.detalheTelefoneContato);
        detalheTipo = findViewById(R.id.detalheTipoContato);

        Button voltar = findViewById(R.id.botaoVoltarDetalhesContato);
        Button editar = findViewById(R.id.botaoEditarDetalhesContato);
        Button excluir = findViewById(R.id.botaoExcluirDetalhesContato);

        voltar.setOnClickListener(v -> finish());

        editar.setOnClickListener(v -> {
            Intent intent = new Intent(
                    this,
                    AdicionarContatoActivity.class
            );

            intent.putExtra("contatoId", contatoId);
            startActivity(intent);
        });

        excluir.setOnClickListener(v -> confirmarExclusao());

        carregarContato();
    }

    private void carregarContato() {

        bancoDados.collection("usuarios")
                .document(uid)
                .collection("contatos")
                .document(contatoId)
                .get()
                .addOnSuccessListener(documento -> {

                    if (!documento.exists()) {
                        Toast.makeText(this, "Este contato não existe mais.",
                                Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }

                    detalheNome.setText(valor(documento.getString("nome")));
                    detalheParentesco.setText(valor(documento.getString("parentesco")));
                    detalheTelefone.setText(valor(documento.getString("telefone")));
                    detalheTipo.setText(valor(documento.getString("tipo")));
                })
                .addOnFailureListener(erro ->
                        Toast.makeText(this,
                                "Erro ao carregar contato: " + erro.getMessage(),
                                Toast.LENGTH_LONG).show()
                );
    }

    private String valor(String texto) {
        return (texto == null || texto.trim().isEmpty())
                ? "Não informado" : texto;
    }

    private void confirmarExclusao() {

        new AlertDialog.Builder(this)
                .setTitle("Excluir contato")
                .setMessage("Tem certeza de que deseja excluir este contato?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Excluir", (dialog, which) -> excluirContato())
                .show();
    }

    private void excluirContato() {

        bancoDados.collection("usuarios")
                .document(uid)
                .collection("contatos")
                .document(contatoId)
                .delete()
                .addOnSuccessListener(v -> {
                    Toast.makeText(this, "Contato excluído.",
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(erro ->
                        Toast.makeText(this,
                                "Erro ao excluir: " + erro.getMessage(),
                                Toast.LENGTH_LONG).show()
                );
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (uid != null && contatoId != null) {
            carregarContato();
        }
    }
}