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

public class DetalhesConsultaActivity extends AppCompatActivity {

    private FirebaseFirestore bancoDados;
    private FirebaseAuth autenticacao;

    private String consultaId;
    private String uid;

    private TextView detalheMedico;
    private TextView detalheEspecialidade;
    private TextView detalheData;
    private TextView detalheHorario;
    private TextView detalheLocal;
    private TextView detalheObservacoes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalhes_consulta);

        bancoDados = FirebaseFirestore.getInstance();
        autenticacao = FirebaseAuth.getInstance();

        if (autenticacao.getCurrentUser() == null) {
            finish();
            return;
        }

        uid = autenticacao.getCurrentUser().getUid();
        consultaId = getIntent().getStringExtra("consultaId");

        if (consultaId == null || consultaId.isEmpty()) {
            Toast.makeText(this, "Consulta não encontrada.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        detalheMedico = findViewById(R.id.detalheMedico);
        detalheEspecialidade = findViewById(R.id.detalheEspecialidade);
        detalheData = findViewById(R.id.detalheData);
        detalheHorario = findViewById(R.id.detalheHorario);
        detalheLocal = findViewById(R.id.detalheLocal);
        detalheObservacoes = findViewById(R.id.detalheObservacoes);

        Button voltar = findViewById(R.id.botaoVoltarDetalhesConsulta);
        Button editar = findViewById(R.id.botaoEditarDetalhesConsulta);
        Button excluir = findViewById(R.id.botaoExcluirDetalhesConsulta);

        voltar.setOnClickListener(v -> finish());

        editar.setOnClickListener(v -> {
            Intent intent = new Intent(
                    this,
                    AdicionarConsultaActivity.class
            );
            intent.putExtra("consultaId", consultaId);
            startActivity(intent);
        });

        excluir.setOnClickListener(v -> confirmarExclusao());

        carregarConsulta();
    }

    private void carregarConsulta() {

        bancoDados.collection("usuarios")
                .document(uid)
                .collection("consultas")
                .document(consultaId)
                .get()
                .addOnSuccessListener(documento -> {

                    if (!documento.exists()) {
                        Toast.makeText(this, "Esta consulta não existe mais.",
                                Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }

                    detalheMedico.setText(valor(documento.getString("medico")));
                    detalheEspecialidade.setText(valor(documento.getString("especialidade")));
                    detalheData.setText(valor(documento.getString("data")));
                    detalheHorario.setText(valor(documento.getString("horario")));
                    detalheLocal.setText(valor(documento.getString("local")));
                    detalheObservacoes.setText(valor(documento.getString("observacoes")));
                })
                .addOnFailureListener(erro ->
                        Toast.makeText(this,
                                "Erro ao carregar consulta: " + erro.getMessage(),
                                Toast.LENGTH_LONG).show()
                );
    }

    private String valor(String texto) {
        return (texto == null || texto.trim().isEmpty())
                ? "Não informado" : texto;
    }

    private void confirmarExclusao() {

        new AlertDialog.Builder(this)
                .setTitle("Excluir consulta")
                .setMessage("Tem certeza de que deseja excluir esta consulta?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Excluir", (dialog, which) -> excluirConsulta())
                .show();
    }

    private void excluirConsulta() {

        bancoDados.collection("usuarios")
                .document(uid)
                .collection("consultas")
                .document(consultaId)
                .delete()
                .addOnSuccessListener(v -> {
                    Toast.makeText(this, "Consulta excluída.",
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

        if (uid != null && consultaId != null) {
            carregarConsulta();
        }
    }
}