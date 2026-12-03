package com.example.cuidavida;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MedicamentosActivity extends AppCompatActivity {

    private FirebaseAuth autenticacao;
    private FirebaseFirestore bancoDados;

    private LinearLayout listaMedicamentos;
    private TextView textoListaVazia;
    private TextView tituloListaMedicamentos;

    private final SimpleDateFormat formatoData =
            new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    private final SimpleDateFormat formatoHorario =
            new SimpleDateFormat("HH:mm", Locale.getDefault());

    private static final long TOLERANCIA_ATRASO =
            30 * 60 * 1000L;

    private static final int COR_TITULO =
            Color.rgb(32, 33, 42);

    private static final int COR_ROSA =
            Color.rgb(201, 54, 85);

    private static final int COR_VERDE =
            Color.rgb(20, 120, 75);

    private static final int COR_VERMELHO =
            Color.rgb(190, 45, 55);

    private static final int COR_CINZA =
            Color.rgb(119, 119, 128);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medicamentos);

        formatoData.setLenient(false);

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

    @Override
    protected void onResume() {
        super.onResume();
        carregarMedicamentos();
    }

    // Busca os medicamentos no Firestore.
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

        bancoDados.collection("usuarios")
                .document(uid)
                .collection("medicamentos")
                .get()
                .addOnSuccessListener(resultado -> {

                    listaMedicamentos.removeAllViews();

                    int quantidade = resultado.size();

                    tituloListaMedicamentos.setText(
                            "Seus medicamentos (" + quantidade + ")"
                    );

                    if (quantidade == 0) {
                        textoListaVazia.setVisibility(TextView.VISIBLE);
                        return;
                    }

                    textoListaVazia.setVisibility(TextView.GONE);

                    for (QueryDocumentSnapshot documento : resultado) {
                        criarCardMedicamento(documento);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Erro ao carregar medicamentos: "
                                        + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    // Cria o cartão visual do medicamento.
    private void criarCardMedicamento(
            QueryDocumentSnapshot documento
    ) {

        String nome = documento.getString("nome");
        String dosagem = documento.getString("dosagem");
        String quantidade = documento.getString("quantidade");
        String frequencia = documento.getString("frequencia");

        Boolean ativo = documento.getBoolean("ativo");

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(20, 20, 20, 20);

        GradientDrawable fundo = new GradientDrawable();
        fundo.setColor(Color.WHITE);
        fundo.setCornerRadius(30);
        fundo.setStroke(2, Color.rgb(245, 220, 225));

        card.setBackground(fundo);

        LinearLayout.LayoutParams parametros =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        parametros.setMargins(0, 0, 0, 20);
        card.setLayoutParams(parametros);

        // Cabeçalho do cartão.
        LinearLayout cabecalho = new LinearLayout(this);
        cabecalho.setOrientation(LinearLayout.HORIZONTAL);
        cabecalho.setGravity(Gravity.CENTER_VERTICAL);

        TextView icone = new TextView(this);
        icone.setText("💊");
        icone.setTextSize(32);
        icone.setGravity(Gravity.CENTER);
        icone.setBackgroundColor(Color.rgb(255, 229, 233));
        icone.setPadding(14, 14, 14, 14);

        cabecalho.addView(icone);

        LinearLayout informacoes = new LinearLayout(this);
        informacoes.setOrientation(LinearLayout.VERTICAL);
        informacoes.setPadding(15, 0, 8, 0);

        LinearLayout.LayoutParams parametrosInfo =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        informacoes.setLayoutParams(parametrosInfo);

        TextView textoNome = criarTexto(
                nome == null ? "Medicamento" : nome,
                21,
                COR_TITULO
        );

        textoNome.setTypeface(null, Typeface.BOLD);

        TextView textoDetalhes = criarTexto(
                (dosagem == null ? "" : dosagem)
                        + "  ·  "
                        + (quantidade == null ? "" : quantidade),
                15,
                COR_CINZA
        );

        informacoes.addView(textoNome);
        informacoes.addView(textoDetalhes);

        cabecalho.addView(informacoes);

        TextView seta = criarTexto("›", 32, COR_ROSA);
        cabecalho.addView(seta);

        card.addView(cabecalho);

        // Medicamentos inativos não recebem programação.
        if (!Boolean.TRUE.equals(ativo)) {

            TextView status = criarTexto(
                    "Medicamento inativo",
                    15,
                    COR_CINZA
            );

            status.setPadding(0, 15, 0, 0);
            card.addView(status);

            adicionarCliqueDetalhes(card, documento);

            listaMedicamentos.addView(card);
            return;
        }

        // Calcula e apresenta a próxima dose.
        calcularProximaDose(documento, card);

        adicionarCliqueDetalhes(card, documento);

        listaMedicamentos.addView(card);
    }

    // Calcula a ocorrência anterior e a próxima.
    private void calcularProximaDose(
            QueryDocumentSnapshot documento,
            LinearLayout card
    ) {

        Calendar inicio = obterDataInicio(documento);

        if (inicio == null) {
            card.addView(criarTexto(
                    "Confira a data e o horário cadastrados.",
                    14,
                    COR_VERMELHO
            ));
            return;
        }

        Calendar agora = Calendar.getInstance();

        Calendar[] ocorrencias = calcularOcorrencias(
                documento,
                inicio,
                agora
        );

        if (ocorrencias == null) {
            card.addView(criarTexto(
                    "Não foi possível calcular as doses.",
                    14,
                    COR_VERMELHO
            ));
            return;
        }

        Calendar anterior = ocorrencias[0];
        Calendar proxima = ocorrencias[1];

        // Se ainda não chegou a primeira dose, mostra a primeira.
        Calendar doseExibida =
                anterior == null ? proxima : anterior;

        if (doseExibida == null) {
            card.addView(criarTexto(
                    "Não há doses programadas.",
                    14,
                    COR_CINZA
            ));
            return;
        }

        // Confere a data de término.
        String dataTermino = documento.getString("dataTermino");

        if (dataTermino != null && !dataTermino.trim().isEmpty()) {
            try {
                Date termino = formatoData.parse(dataTermino);

                Calendar limite = Calendar.getInstance();
                limite.setTime(termino);
                limite.set(Calendar.HOUR_OF_DAY, 23);
                limite.set(Calendar.MINUTE, 59);
                limite.set(Calendar.SECOND, 59);
                limite.set(Calendar.MILLISECOND, 999);

                if (doseExibida.getTimeInMillis()
                        > limite.getTimeInMillis()) {

                    card.addView(criarTexto(
                            "Tratamento encerrado.",
                            14,
                            COR_CINZA
                    ));

                    return;
                }

            } catch (ParseException e) {
                card.addView(criarTexto(
                        "Confira a data de término.",
                        14,
                        COR_VERMELHO
                ));
                return;
            }
        }

        String uid = autenticacao.getCurrentUser().getUid();

        String medicamentoId = documento.getId();

        long horarioPrevisto =
                doseExibida.getTimeInMillis();

        DocumentReference registro =
                bancoDados.collection("usuarios")
                        .document(uid)
                        .collection("medicamentos")
                        .document(medicamentoId)
                        .collection("doses")
                        .document(String.valueOf(horarioPrevisto));

        registro.get().addOnSuccessListener(resultado -> {

            if (isFinishing() || isDestroyed()) {
                return;
            }

            // Se a ocorrência já foi tomada, mostra a próxima.
            if (resultado.exists()) {

                if (proxima == null) {
                    card.addView(criarTexto(
                            "Não há outra dose calculada.",
                            14,
                            COR_CINZA
                    ));
                    return;
                }

                mostrarDose(documento, card, proxima);
                return;
            }

            mostrarDose(documento, card, doseExibida);

        }).addOnFailureListener(e -> {

            if (isFinishing() || isDestroyed()) {
                return;
            }

            card.addView(criarTexto(
                    "Não foi possível consultar a dose.",
                    14,
                    COR_VERMELHO
            ));
        });
    }

    // Calcula as ocorrências do agendamento.
    // Retorna: posição 0 = anterior; posição 1 = próxima.
    private Calendar[] calcularOcorrencias(
            QueryDocumentSnapshot documento,
            Calendar inicio,
            Calendar agora
    ) {

        Calendar anterior = null;
        Calendar proxima = null;

        String tipo = documento.getString("tipoAgendamento");

        if (!"fixo".equals(tipo)) {

            Long intervalo = documento.getLong("intervaloHoras");

            if (intervalo == null || intervalo <= 0) {
                return null;
            }

            long intervaloMillis =
                    intervalo * 60L * 60L * 1000L;

            long diferenca =
                    agora.getTimeInMillis()
                            - inicio.getTimeInMillis();

            if (diferenca < 0) {
                proxima = (Calendar) inicio.clone();

            } else {
                long quantidade =
                        diferenca / intervaloMillis;

                anterior = (Calendar) inicio.clone();

                anterior.setTimeInMillis(
                        inicio.getTimeInMillis()
                                + quantidade * intervaloMillis
                );

                proxima = (Calendar) anterior.clone();
                proxima.add(
                        Calendar.HOUR_OF_DAY,
                        intervalo.intValue()
                );
            }

        } else {

            String frequencia =
                    documento.getString("frequencia");

            if (frequencia == null) {
                return null;
            }

            Calendar atual = (Calendar) inicio.clone();

            if (atual.after(agora)) {
                proxima = atual;

            } else {

                int tentativas = 0;

                while (!atual.after(agora)
                        && tentativas < 5000) {

                    anterior = (Calendar) atual.clone();

                    avancarFrequencia(atual, frequencia);

                    tentativas++;
                }

                if (tentativas >= 5000) {
                    return null;
                }

                proxima = atual;
            }
        }

        return new Calendar[]{anterior, proxima};
    }

    // Avança conforme a frequência cadastrada.
    private void avancarFrequencia(
            Calendar calendario,
            String frequencia
    ) {

        if ("Diariamente".equals(frequencia)) {

            calendario.add(Calendar.DAY_OF_MONTH, 1);

        } else if ("Semanalmente".equals(frequencia)) {

            calendario.add(Calendar.WEEK_OF_YEAR, 1);

        } else if ("Mensalmente".equals(frequencia)) {

            calendario.add(Calendar.MONTH, 1);
        }
    }

    // Obtém a data de início e o horário inicial.
    private Calendar obterDataInicio(
            QueryDocumentSnapshot documento
    ) {

        String dataInicio =
                documento.getString("dataInicio");

        if (dataInicio == null || dataInicio.trim().isEmpty()) {
            return null;
        }

        try {
            Date data = formatoData.parse(dataInicio);

            Calendar calendario = Calendar.getInstance();
            calendario.setTime(data);

            String tipo =
                    documento.getString("tipoAgendamento");

            String horario;

            if ("fixo".equals(tipo)) {
                horario = documento.getString("horarioFixo");
            } else {
                horario = documento.getString("horarioInicial");
            }

            if (horario == null || !horario.matches("\\d{2}:\\d{2}")) {
                return null;
            }

            String[] partes = horario.split(":");

            int hora = Integer.parseInt(partes[0]);
            int minuto = Integer.parseInt(partes[1]);

            if (hora > 23 || minuto > 59) {
                return null;
            }

            calendario.set(Calendar.HOUR_OF_DAY, hora);
            calendario.set(Calendar.MINUTE, minuto);
            calendario.set(Calendar.SECOND, 0);
            calendario.set(Calendar.MILLISECOND, 0);

            return calendario;

        } catch (Exception e) {
            return null;
        }
    }

    // Mostra a dose no cartão.
    private void mostrarDose(
            QueryDocumentSnapshot documento,
            LinearLayout card,
            Calendar dose
    ) {

        long previsto = dose.getTimeInMillis();

        long agora = System.currentTimeMillis();

        String horario = formatoHorario.format(dose.getTime());

        String data = formatoData.format(dose.getTime());

        TextView divisoria = criarTexto(
                "────────────────────────",
                12,
                Color.rgb(235, 220, 225)
        );

        divisoria.setPadding(0, 12, 0, 5);
        card.addView(divisoria);

        TextView textoHorario = criarTexto(
                "◷  " + horario + "  ·  " + data,
                17,
                COR_ROSA
        );

        textoHorario.setTypeface(null, Typeface.BOLD);
        card.addView(textoHorario);

        String frequencia =
                documento.getString("frequencia");

        Long intervalo =
                documento.getLong("intervaloHoras");

        String textoFrequencia;

        if ("fixo".equals(documento.getString("tipoAgendamento"))) {
            textoFrequencia = frequencia == null
                    ? "Frequência não informada"
                    : frequencia;
        } else {
            textoFrequencia = "A cada "
                    + (intervalo == null ? "?" : intervalo)
                    + " horas";
        }

        TextView textoFrequenciaView = criarTexto(
                "▣  " + textoFrequencia,
                14,
                COR_CINZA
        );

        textoFrequenciaView.setPadding(0, 6, 0, 10);
        card.addView(textoFrequenciaView);

        boolean atrasada =
                agora > previsto + TOLERANCIA_ATRASO;

        if (atrasada) {

            long minutosAtraso =
                    (agora - previsto - TOLERANCIA_ATRASO) / 60000;

            TextView status = criarTexto(
                    "⚠ Atrasada há " + minutosAtraso + " min",
                    15,
                    COR_VERMELHO
            );

            card.addView(status);

        } else if (agora >= previsto) {

            TextView status = criarTexto(
                    "Dose no período de confirmação",
                    14,
                    COR_ROSA
            );

            card.addView(status);

        } else {

            TextView status = criarTexto(
                    "Próxima dose",
                    15,
                    COR_VERDE
            );

            card.addView(status);
        }

        Button botaoTomado = new Button(this);

        botaoTomado.setText("✓  Marcar como tomado");
        botaoTomado.setTextColor(Color.WHITE);

        botaoTomado.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(COR_ROSA)
        );

        botaoTomado.setOnClickListener(v -> {

            botaoTomado.setEnabled(false);

            registrarDose(
                    documento,
                    previsto,
                    botaoTomado
            );
        });

        LinearLayout.LayoutParams parametrosBotao =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        parametrosBotao.setMargins(0, 10, 0, 0);

        botaoTomado.setLayoutParams(parametrosBotao);

        card.addView(botaoTomado);
    }

    // Registra individualmente a dose.
    private void registrarDose(
            QueryDocumentSnapshot documento,
            long horarioPrevisto,
            Button botao
    ) {

        if (autenticacao.getCurrentUser() == null) {
            botao.setEnabled(true);
            return;
        }

        String uid = autenticacao.getCurrentUser().getUid();

        String medicamentoId = documento.getId();

        DocumentReference registro =
                bancoDados.collection("usuarios")
                        .document(uid)
                        .collection("medicamentos")
                        .document(medicamentoId)
                        .collection("doses")
                        .document(String.valueOf(horarioPrevisto));

        Map<String, Object> dados = new HashMap<>();

        dados.put("medicamentoId", medicamentoId);
        dados.put("horarioPrevisto", horarioPrevisto);
        dados.put("tomadoEm", FieldValue.serverTimestamp());
        dados.put("status", "tomado");

        bancoDados.runTransaction(transacao -> {

            com.google.firebase.firestore.DocumentSnapshot existente =
                    transacao.get(registro);

            if (existente.exists()) {
                throw new IllegalStateException(
                        "Esta dose já foi registrada."
                );
            }

            transacao.set(registro, dados);

            return null;

        }).addOnSuccessListener(unused -> {

            Toast.makeText(
                    this,
                    "Dose registrada com sucesso!",
                    Toast.LENGTH_SHORT
            ).show();

            carregarMedicamentos();

        }).addOnFailureListener(e -> {

            botao.setEnabled(true);

            Toast.makeText(
                    this,
                    "Não foi possível registrar a dose: "
                            + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        });
    }

    // Cria um TextView padronizado.
    private TextView criarTexto(
            String texto,
            int tamanho,
            int cor
    ) {

        TextView view = new TextView(this);

        view.setText(texto);
        view.setTextSize(tamanho);
        view.setTextColor(cor);

        return view;
    }

    // Abre os detalhes do medicamento.
    private void adicionarCliqueDetalhes(
            LinearLayout card,
            QueryDocumentSnapshot documento
    ) {

        card.setClickable(true);
        card.setFocusable(true);

        card.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MedicamentosActivity.this,
                    MedicamentoDetalhesActivity.class
            );

            intent.putExtra(
                    "medicamentoId",
                    documento.getId()
            );

            startActivity(intent);
        });
    }
}