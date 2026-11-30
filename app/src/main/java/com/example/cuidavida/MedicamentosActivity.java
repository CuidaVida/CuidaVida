package com.example.cuidavida;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class MedicamentosActivity extends AppCompatActivity {

    private FirebaseAuth autenticacao;
    private FirebaseFirestore bancoDados;

    private LinearLayout listaMedicamentos;
    private TextView textoListaVazia;
    private TextView tituloListaMedicamentos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_medicamentos);

        autenticacao = FirebaseAuth.getInstance();
        bancoDados = FirebaseFirestore.getInstance();

        listaMedicamentos = findViewById(R.id.listaMedicamentos);
        textoListaVazia = findViewById(R.id.textoListaVazia);
        tituloListaMedicamentos =
                findViewById(R.id.tituloListaMedicamentos);

        // Botão voltar
        Button botaoVoltar =
                findViewById(R.id.botaoVoltarMedicamentos);

        botaoVoltar.setOnClickListener(v -> finish());

        // Botão Início
        Button botaoNavInicio =
                findViewById(R.id.botaoNavInicioMedicamentos);

        botaoNavInicio.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MedicamentosActivity.this,
                    InicioActivity.class
            );

            startActivity(intent);
            finish();
        });

        // Botão Perfil
        Button botaoNavPerfil =
                findViewById(R.id.botaoNavPerfilMedicamentos);

        botaoNavPerfil.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MedicamentosActivity.this,
                    PerfilActivity.class
            );

            startActivity(intent);
        });

        // Botão adicionar medicamento
        Button botaoAdicionar =
                findViewById(R.id.botaoAdicionarMedicamento);

        botaoAdicionar.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MedicamentosActivity.this,
                    AdicionarMedicamentoActivity.class
            );

            startActivity(intent);
        });
    }

    // Executa quando a tela aparece novamente
    @Override
    protected void onResume() {
        super.onResume();

        carregarMedicamentos();
    }

    // Busca os medicamentos no Firestore
    private void carregarMedicamentos() {

        if (autenticacao.getCurrentUser() == null) {

            Toast.makeText(
                    this,
                    "Você precisa estar conectado.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        String uid = autenticacao.getCurrentUser().getUid();

        bancoDados
                .collection("usuarios")
                .document(uid)
                .collection("medicamentos")
                .get()

                .addOnSuccessListener(resultado -> {

                    listaMedicamentos.removeAllViews();

                    int quantidadeMedicamentos = resultado.size();

                    tituloListaMedicamentos.setText(
                            "Seus medicamentos ("
                                    + quantidadeMedicamentos
                                    + ")"
                    );

                    if (quantidadeMedicamentos == 0) {

                        textoListaVazia.setVisibility(
                                TextView.VISIBLE
                        );

                        return;
                    }

                    textoListaVazia.setVisibility(
                            TextView.GONE
                    );

                    for (QueryDocumentSnapshot documento
                            : resultado) {

                        criarCardMedicamento(documento);
                    }
                })

                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Não foi possível carregar os medicamentos.",
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // Cria visualmente um card de medicamento
    private void criarCardMedicamento(
            QueryDocumentSnapshot documento
    ) {

        String nome = documento.getString("nome");
        String dosagem = documento.getString("dosagem");
        String quantidade = documento.getString("quantidade");
        String frequencia = documento.getString("frequencia");

        String tipoAgendamento =
                documento.getString("tipoAgendamento");

        String horarioFixo =
                documento.getString("horarioFixo");

        String horarioInicial =
                documento.getString("horarioInicial");

        Long intervaloHoras =
                documento.getLong("intervaloHoras");

        Boolean ativo =
                documento.getBoolean("ativo");

        // Card principal
        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);

        card.setPadding(
                25,
                25,
                25,
                25
        );

        GradientDrawable fundoCard =
                new GradientDrawable();

        fundoCard.setColor(Color.WHITE);
        fundoCard.setCornerRadius(35);

        card.setBackground(fundoCard);

        LinearLayout.LayoutParams parametrosCard =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        parametrosCard.setMargins(
                0,
                0,
                0,
                20
        );

        card.setLayoutParams(parametrosCard);

        // Nome
        TextView textoNome = new TextView(this);

        textoNome.setText(
                nome == null ? "Medicamento" : nome
        );

        textoNome.setTextSize(22);
        textoNome.setTextColor(Color.rgb(32, 33, 42));
        textoNome.setTypeface(null, android.graphics.Typeface.BOLD);

        card.addView(textoNome);

        // Dosagem e quantidade
        TextView textoDetalhes = new TextView(this);

        textoDetalhes.setText(
                (dosagem == null ? "" : dosagem)
                        + " · "
                        + (quantidade == null ? "" : quantidade)
        );

        textoDetalhes.setTextSize(17);
        textoDetalhes.setTextColor(
                Color.rgb(119, 119, 128)
        );

        textoDetalhes.setPadding(
                0,
                8,
                0,
                15
        );

        card.addView(textoDetalhes);

        // Horários
        TextView textoHorario = new TextView(this);

        String horarioTexto;

        if ("fixo".equals(tipoAgendamento)) {

            horarioTexto = horarioFixo == null
                    ? "Horário não informado"
                    : horarioFixo;

        } else {

            horarioTexto = "A cada "
                    + (intervaloHoras == null
                    ? "?"
                    : intervaloHoras)
                    + " horas, a partir de "
                    + (horarioInicial == null
                    ? "?"
                    : horarioInicial);
        }

        textoHorario.setText(
                "◷  " + horarioTexto
        );

        textoHorario.setTextSize(17);
        textoHorario.setTextColor(
                Color.rgb(201, 54, 85)
        );

        card.addView(textoHorario);

        // Frequência
        TextView textoFrequencia = new TextView(this);

        textoFrequencia.setText(
                "▣  "
                        + (frequencia == null
                        ? "Frequência não informada"
                        : frequencia)
        );

        textoFrequencia.setTextSize(16);
        textoFrequencia.setTextColor(
                Color.rgb(119, 119, 128)
        );

        textoFrequencia.setPadding(
                0,
                10,
                0,
                10
        );

        card.addView(textoFrequencia);

        // Status
        TextView textoStatus = new TextView(this);

        textoStatus.setText(
                Boolean.TRUE.equals(ativo)
                        ? "✓  Ativo"
                        : "Medicamento inativo"
        );

        textoStatus.setTextSize(16);

        textoStatus.setTextColor(
                Boolean.TRUE.equals(ativo)
                        ? Color.rgb(20, 120, 75)
                        : Color.GRAY
        );

        card.addView(textoStatus);

        // Observações, se existirem
        String observacoes =
                documento.getString("observacoes");

        if (observacoes != null
                && !observacoes.trim().isEmpty()) {

            TextView textoObservacoes =
                    new TextView(this);

            textoObservacoes.setText(
                    "Observações: " + observacoes
            );

            textoObservacoes.setTextSize(15);
            textoObservacoes.setTextColor(
                    Color.rgb(100, 100, 100)
            );

            textoObservacoes.setPadding(
                    0,
                    12,
                    0,
                    0
            );

            card.addView(textoObservacoes);
        }

        // Adiciona o card à lista
        listaMedicamentos.addView(card);
    }
}