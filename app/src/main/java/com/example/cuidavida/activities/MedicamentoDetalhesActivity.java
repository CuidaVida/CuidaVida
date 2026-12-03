package com.example.cuidavida;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MedicamentoDetalhesActivity extends AppCompatActivity {

    private FirebaseAuth autenticacao;
    private FirebaseFirestore bancoDados;

    private String medicamentoId;
    private String uid;

    // Elementos da tela
    private TextView tituloDetalhes;
    private TextView textoNomeDetalhes;
    private TextView textoDosagemDetalhes;
    private TextView textoQuantidadeDetalhes;
    private TextView textoTipoAgendamentoDetalhes;
    private TextView textoHorarioDetalhes;
    private TextView textoFrequenciaDetalhes;
    private TextView textoDosePosologia;
    private TextView textoDuracaoResumo;
    private TextView textoAvisoDoses;
    private TextView textoHistoricoDoses;

    // Campos de informações adicionais
    private EditText campoFinalidadeDetalhes;
    private EditText campoDataInicioDetalhes;
    private EditText campoDataTerminoDetalhes;
    private EditText campoDuracaoDetalhes;
    private EditText campoPrescritoPorDetalhes;
    private EditText textoObservacoesDetalhes;

    private Button botaoMarcarTomado;

    // Programação e registros das doses
    private final List<DoseProgramada> horariosProgramados =
            new ArrayList<>();

    private final Set<Long> dosesTomadas = new HashSet<>();

    private Calendar dataInicio;
    private Calendar dataTermino;
    private Calendar dataExibida;

    private boolean carregandoProgramacao = false;

    // Representa uma dose programada
    private static class DoseProgramada {

        long horario;

        DoseProgramada(long horario) {
            this.horario = horario;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_medicamento_detalhes);

        autenticacao = FirebaseAuth.getInstance();
        bancoDados = FirebaseFirestore.getInstance();

        medicamentoId = getIntent().getStringExtra("medicamentoId");

        // Conecta os elementos do XML
        tituloDetalhes = findViewById(R.id.tituloDetalhes);
        textoNomeDetalhes = findViewById(R.id.textoNomeDetalhes);

        textoDosagemDetalhes = findViewById(R.id.textoDosagemDetalhes);
        textoQuantidadeDetalhes = findViewById(R.id.textoQuantidadeDetalhes);

        textoTipoAgendamentoDetalhes =
                findViewById(R.id.textoTipoAgendamentoDetalhes);

        textoHorarioDetalhes =
                findViewById(R.id.textoHorarioDetalhes);

        textoFrequenciaDetalhes =
                findViewById(R.id.textoFrequenciaDetalhes);

        textoDosePosologia =
                findViewById(R.id.textoDosePosologia);

        textoDuracaoResumo =
                findViewById(R.id.textoDuracaoResumo);

        textoAvisoDoses =
                findViewById(R.id.textoAvisoDoses);

        textoHistoricoDoses =
                findViewById(R.id.textoHistoricoDoses);

        campoFinalidadeDetalhes =
                findViewById(R.id.campoFinalidadeDetalhes);

        campoDataInicioDetalhes =
                findViewById(R.id.campoDataInicioDetalhes);

        campoDataTerminoDetalhes =
                findViewById(R.id.campoDataTerminoDetalhes);

        campoDuracaoDetalhes =
                findViewById(R.id.campoDuracaoDetalhes);

        campoPrescritoPorDetalhes =
                findViewById(R.id.campoPrescritoPorDetalhes);

        textoObservacoesDetalhes =
                findViewById(R.id.textoObservacoesDetalhes);

        // Botões
        Button botaoVoltar = findViewById(R.id.botaoVoltarDetalhes);

        Button botaoEditar =
                findViewById(R.id.botaoEditarMedicamento);

        Button botaoExcluir =
                findViewById(R.id.botaoExcluirMedicamento);

        botaoMarcarTomado =
                findViewById(R.id.botaoMarcarTomado);

        botaoVoltar.setOnClickListener(v -> finish());

        botaoEditar.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MedicamentoDetalhesActivity.this,
                    AdicionarMedicamentoActivity.class
            );

            intent.putExtra("medicamentoId", medicamentoId);

            startActivity(intent);
        });

        botaoExcluir.setOnClickListener(v -> confirmarExclusao());

        // Registra a próxima dose que já chegou ao horário
        botaoMarcarTomado.setOnClickListener(v -> marcarProximaDose());
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarDetalhesMedicamento();
    }

    // ---------------------------------------------------------
    // CARREGAR MEDICAMENTO
    // ---------------------------------------------------------

    private void carregarDetalhesMedicamento() {

        if (autenticacao.getCurrentUser() == null) {

            Toast.makeText(
                    this,
                    "Você precisa estar conectado.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        if (medicamentoId == null || medicamentoId.isEmpty()) {

            Toast.makeText(
                    this,
                    "Medicamento não encontrado.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        uid = autenticacao.getCurrentUser().getUid();

        bancoDados
                .collection("usuarios")
                .document(uid)
                .collection("medicamentos")
                .document(medicamentoId)
                .get()

                .addOnSuccessListener(documento -> {

                    if (!documento.exists()) {

                        Toast.makeText(
                                this,
                                "Este medicamento não existe.",
                                Toast.LENGTH_LONG
                        ).show();

                        finish();
                        return;
                    }

                    String nome = documento.getString("nome");

                    if (nome == null || nome.isEmpty()) {
                        nome = "Medicamento";
                    }

                    tituloDetalhes.setText("Medicamento");
                    textoNomeDetalhes.setText(nome);

                    String dosagem = documento.getString("dosagem");

                    textoDosagemDetalhes.setText(
                            dosagem == null ? "Dosagem não informada" : dosagem
                    );

                    String quantidade = documento.getString("quantidade");

                    textoQuantidadeDetalhes.setText(
                            quantidade == null
                                    ? "Quantidade não informada"
                                    : quantidade
                    );

                    textoDosePosologia.setText(
                            quantidade == null ? "Não informada" : quantidade
                    );

                    String finalidade = documento.getString("finalidade");

                    campoFinalidadeDetalhes.setText(
                            finalidade == null || finalidade.isEmpty()
                                    ? "Não informada"
                                    : finalidade
                    );

                    // Tipo de agendamento
                    String tipoAgendamento =
                            documento.getString("tipoAgendamento");

                    boolean horarioFixo = "fixo".equals(tipoAgendamento);

                    textoTipoAgendamentoDetalhes.setText(
                            horarioFixo
                                    ? "Horários fixos"
                                    : "Intervalo automático"
                    );

                    String horarioFixoSelecionado =
                            documento.getString("horarioFixo");

                    String horarioInicial =
                            documento.getString("horarioInicial");

                    Long intervaloHoras =
                            documento.getLong("intervaloHoras");

                    String frequencia =
                            documento.getString("frequencia");

                    if (horarioFixo) {

                        textoHorarioDetalhes.setText(
                                horarioFixoSelecionado == null
                                        ? "Não informado"
                                        : horarioFixoSelecionado
                        );

                        textoFrequenciaDetalhes.setText(
                                frequencia == null
                                        ? "Não informada"
                                        : frequencia
                        );

                        textoAvisoDoses.setText(
                                "Horário programado: "
                                        + (horarioFixoSelecionado == null
                                        ? "Não informado"
                                        : horarioFixoSelecionado)
                        );

                    } else {

                        textoHorarioDetalhes.setText(
                                horarioInicial == null
                                        ? "Não informado"
                                        : horarioInicial
                        );

                        textoFrequenciaDetalhes.setText(
                                "A cada "
                                        + (intervaloHoras == null
                                        ? "?"
                                        : intervaloHoras)
                                        + " horas"
                        );

                        textoAvisoDoses.setText(
                                "Horário inicial: "
                                        + (horarioInicial == null
                                        ? "Não informado"
                                        : horarioInicial)
                                        + " | Intervalo de "
                                        + (intervaloHoras == null
                                        ? "?"
                                        : intervaloHoras)
                                        + " horas"
                        );
                    }

                    // Datas
                    String dataInicioTexto =
                            documento.getString("dataInicio");

                    String dataTerminoTexto =
                            documento.getString("dataTermino");

                    campoDataInicioDetalhes.setText(
                            dataInicioTexto == null || dataInicioTexto.isEmpty()
                                    ? "Não informada"
                                    : dataInicioTexto
                    );

                    campoDataTerminoDetalhes.setText(
                            dataTerminoTexto == null || dataTerminoTexto.isEmpty()
                                    ? "Não informada"
                                    : dataTerminoTexto
                    );

                    if (dataTerminoTexto == null
                            || dataTerminoTexto.isEmpty()) {

                        textoDuracaoResumo.setText("Uso contínuo");
                        campoDuracaoDetalhes.setText("Uso contínuo");

                    } else {

                        textoDuracaoResumo.setText("Até " + dataTerminoTexto);
                        campoDuracaoDetalhes.setText("Até " + dataTerminoTexto);
                    }

                    String prescritoPor =
                            documento.getString("prescritoPor");

                    campoPrescritoPorDetalhes.setText(
                            prescritoPor == null || prescritoPor.isEmpty()
                                    ? "Não informado"
                                    : prescritoPor
                    );

                    String observacoes =
                            documento.getString("observacoes");

                    textoObservacoesDetalhes.setText(
                            observacoes == null || observacoes.isEmpty()
                                    ? "Nenhuma observação cadastrada."
                                    : observacoes
                    );

                    // Prepara os horários do medicamento
                    prepararProgramacao(
                            dataInicioTexto,
                            dataTerminoTexto,
                            horarioFixo,
                            horarioFixoSelecionado,
                            horarioInicial,
                            intervaloHoras,
                            frequencia
                    );
                })

                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Erro ao carregar detalhes: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // ---------------------------------------------------------
    // GERAR A PROGRAMAÇÃO
    // ---------------------------------------------------------

    private void prepararProgramacao(
            String inicioTexto,
            String terminoTexto,
            boolean horarioFixo,
            String horarioFixoTexto,
            String horarioInicialTexto,
            Long intervaloHoras,
            String frequencia
    ) {

        try {

            SimpleDateFormat formatoData =
                    new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

            formatoData.setLenient(false);

            Date inicioDate = formatoData.parse(inicioTexto);
            Date terminoDate = formatoData.parse(terminoTexto);

            if (inicioDate == null || terminoDate == null) {
                throw new ParseException("Data inválida", 0);
            }

            dataInicio = Calendar.getInstance();
            dataInicio.setTime(inicioDate);
            zerarHorario(dataInicio);

            dataTermino = Calendar.getInstance();
            dataTermino.setTime(terminoDate);
            dataTermino.set(Calendar.HOUR_OF_DAY, 23);
            dataTermino.set(Calendar.MINUTE, 59);
            dataTermino.set(Calendar.SECOND, 59);
            dataTermino.set(Calendar.MILLISECOND, 999);

            if (dataTermino.before(dataInicio)) {

                Toast.makeText(
                        this,
                        "O período do medicamento está inválido.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            horariosProgramados.clear();
            dosesTomadas.clear();

            Calendar calendario = (Calendar) dataInicio.clone();

            if (horarioFixo) {

                if (horarioFixoTexto == null
                        || !horarioFixoTexto.contains(":")) {
                    return;
                }

                String[] partes = horarioFixoTexto.split(":");

                int hora = Integer.parseInt(partes[0]);
                int minuto = Integer.parseInt(partes[1]);

                calendario.set(Calendar.HOUR_OF_DAY, hora);
                calendario.set(Calendar.MINUTE, minuto);
                calendario.set(Calendar.SECOND, 0);
                calendario.set(Calendar.MILLISECOND, 0);

                int posicaoFrequencia = 1;

                if ("Semanalmente".equals(frequencia)) {
                    posicaoFrequencia = 2;

                } else if ("Mensalmente".equals(frequencia)) {
                    posicaoFrequencia = 3;
                }

                while (!calendario.after(dataTermino)) {

                    adicionarHorario(calendario.getTimeInMillis());

                    if (posicaoFrequencia == 1) {
                        calendario.add(Calendar.DAY_OF_MONTH, 1);

                    } else if (posicaoFrequencia == 2) {
                        calendario.add(Calendar.DAY_OF_MONTH, 7);

                    } else {
                        calendario.add(Calendar.MONTH, 1);
                    }
                }

            } else {

                if (horarioInicialTexto == null
                        || !horarioInicialTexto.contains(":")) {
                    return;
                }

                String[] partes = horarioInicialTexto.split(":");

                int hora = Integer.parseInt(partes[0]);
                int minuto = Integer.parseInt(partes[1]);

                calendario.set(Calendar.HOUR_OF_DAY, hora);
                calendario.set(Calendar.MINUTE, minuto);
                calendario.set(Calendar.SECOND, 0);
                calendario.set(Calendar.MILLISECOND, 0);

                int horas = intervaloHoras == null
                        ? 24
                        : intervaloHoras.intValue();

                if (horas <= 0) {
                    horas = 24;
                }

                while (!calendario.after(dataTermino)) {

                    adicionarHorario(calendario.getTimeInMillis());

                    calendario.add(Calendar.HOUR_OF_DAY, horas);
                }
            }

            if (horariosProgramados.isEmpty()) {

                textoHistoricoDoses.setText(
                        "Não existem horários programados para este período."
                );

                botaoMarcarTomado.setEnabled(false);
                return;
            }

            // Busca os registros já feitos no Firebase
            carregarDosesRegistradas();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Não foi possível montar a programação: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void adicionarHorario(long horario) {

        horariosProgramados.add(new DoseProgramada(horario));
    }

    private void zerarHorario(Calendar calendario) {

        calendario.set(Calendar.HOUR_OF_DAY, 0);
        calendario.set(Calendar.MINUTE, 0);
        calendario.set(Calendar.SECOND, 0);
        calendario.set(Calendar.MILLISECOND, 0);
    }

    // ---------------------------------------------------------
    // CARREGAR REGISTROS DAS DOSES
    // ---------------------------------------------------------

    private void carregarDosesRegistradas() {

        carregandoProgramacao = true;

        bancoDados
                .collection("usuarios")
                .document(uid)
                .collection("medicamentos")
                .document(medicamentoId)
                .collection("doses")
                .get()

                .addOnSuccessListener(resultado -> {

                    dosesTomadas.clear();

                    for (com.google.firebase.firestore.DocumentSnapshot documento
                            : resultado.getDocuments()) {

                        Long horario = documento.getLong("horario");

                        if (horario != null) {
                            dosesTomadas.add(horario);
                        }
                    }

                    carregandoProgramacao = false;

                    atualizarProgramacaoNaTela();
                })

                .addOnFailureListener(e -> {

                    carregandoProgramacao = false;

                    Toast.makeText(
                            this,
                            "Erro ao carregar histórico: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // ---------------------------------------------------------
    // MOSTRAR O DIA E OS HORÁRIOS
    // ---------------------------------------------------------


        private void atualizarProgramacaoNaTela() {

        if (horariosProgramados.isEmpty()) {
                return;
        }

        Collections.sort(
                horariosProgramados,
                (a, b) -> Long.compare(a.horario, b.horario)
        );

        Calendar hoje = Calendar.getInstance();
        zerarHorario(hoje);

        Calendar dataEscolhida = (Calendar) hoje.clone();

        if (dataEscolhida.before(dataInicio)) {
                dataEscolhida = (Calendar) dataInicio.clone();

        } else if (dataEscolhida.after(dataTermino)) {
                dataEscolhida = (Calendar) dataTermino.clone();
        }

        // Se não há dose neste dia, procura o próximo dia programado
        if (!diaTemHorario(dataEscolhida)) {

                Calendar proximoDia =
                        encontrarProximoDiaComHorario(dataEscolhida);

                if (proximoDia != null) {
                dataEscolhida = proximoDia;
                }
        }

        // Se todas as doses do dia foram tomadas, avança
        if (diaEstaCompleto(dataEscolhida)) {

                Calendar proximoDia =
                        encontrarProximoDiaPendente(dataEscolhida);

                if (proximoDia != null) {
                dataEscolhida = proximoDia;
                }
        }

        dataExibida = dataEscolhida;

        mostrarHorariosDoDia(dataExibida);
        }

        private boolean diaTemHorario(Calendar dia) {

        for (DoseProgramada dose : horariosProgramados) {

                if (mesmoDia(dose.horario, dia)) {
                return true;
                }
        }

        return false;
        }

        private Calendar encontrarProximoDiaComHorario(Calendar diaAtual) {

        Calendar proximaData = null;

        for (DoseProgramada dose : horariosProgramados) {

                Calendar dataDose = Calendar.getInstance();
                dataDose.setTimeInMillis(dose.horario);
                zerarHorario(dataDose);

                if (!dataDose.before(diaAtual)) {

                if (proximaData == null
                        || dataDose.before(proximaData)) {

                        proximaData = dataDose;
                }
                }
        }

        return proximaData;
        }

    
    private boolean diaEstaCompleto(Calendar dia) {

        boolean encontrouHorario = false;

        for (DoseProgramada dose : horariosProgramados) {

            if (mesmoDia(dose.horario, dia)) {

                encontrouHorario = true;

                if (!dosesTomadas.contains(dose.horario)) {
                    return false;
                }
            }
        }

        return encontrouHorario;
    }

    private Calendar encontrarProximoDiaPendente(Calendar diaAtual) {

        Calendar proximaData = null;

        for (DoseProgramada dose : horariosProgramados) {

            Calendar dataDose = Calendar.getInstance();
            dataDose.setTimeInMillis(dose.horario);
            zerarHorario(dataDose);

            if (dataDose.after(diaAtual)
                    && !dosesTomadas.contains(dose.horario)) {

                if (proximaData == null
                        || dataDose.before(proximaData)) {

                    proximaData = dataDose;
                }
            }
        }

        return proximaData;
    }

    private boolean mesmoDia(long horario, Calendar dia) {

        Calendar dataDose = Calendar.getInstance();
        dataDose.setTimeInMillis(horario);

        return dataDose.get(Calendar.YEAR) == dia.get(Calendar.YEAR)
                && dataDose.get(Calendar.DAY_OF_YEAR)
                == dia.get(Calendar.DAY_OF_YEAR);
    }

    private void mostrarHorariosDoDia(Calendar dia) {

        SimpleDateFormat formatoDia =
                new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        SimpleDateFormat formatoHora =
                new SimpleDateFormat("HH:mm", Locale.getDefault());

        StringBuilder resultado = new StringBuilder();

        resultado.append("Programação de ")
                .append(formatoDia.format(dia.getTime()))
                .append("\n\n");

        int total = 0;
        int tomadas = 0;

        for (DoseProgramada dose : horariosProgramados) {

            if (!mesmoDia(dose.horario, dia)) {
                continue;
            }

            total++;

            String horario = formatoHora.format(new Date(dose.horario));

            if (dosesTomadas.contains(dose.horario)) {

                tomadas++;

                resultado.append("✓ ")
                        .append(horario)
                        .append(" - Tomado\n");

            } else {

                resultado.append("○ ")
                        .append(horario)
                        .append(" - Pendente\n");
            }
        }

        if (total == 0) {

            resultado.append("Nenhum horário programado para este dia.");

            botaoMarcarTomado.setEnabled(false);

        } else {

            resultado.append("\n")
                    .append("Doses registradas: ")
                    .append(tomadas)
                    .append(" de ")
                    .append(total);

            botaoMarcarTomado.setEnabled(true);
        }

        textoHistoricoDoses.setText(resultado.toString());

        if (total > 0 && tomadas == total) {

            botaoMarcarTomado.setText("Dia concluído");

        } else {

            botaoMarcarTomado.setText("Marcar como tomado");
        }
    }

    // ---------------------------------------------------------
    // MARCAR DOSE COMO TOMADA
    // ---------------------------------------------------------

    private void marcarProximaDose() {

        if (carregandoProgramacao || dataExibida == null) {
            return;
        }

        DoseProgramada proximaDose = null;

        // Procura a primeira dose pendente do dia exibido
        for (DoseProgramada dose : horariosProgramados) {

            if (mesmoDia(dose.horario, dataExibida)
                    && !dosesTomadas.contains(dose.horario)) {

                proximaDose = dose;
                break;
            }
        }

        if (proximaDose == null) {

            atualizarProgramacaoNaTela();

            Toast.makeText(
                    this,
                    "Todas as doses deste dia já foram registradas.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Não permite marcar doses futuras
        if (proximaDose.horario > System.currentTimeMillis()) {

            Toast.makeText(
                    this,
                    "Este horário ainda não chegou.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        salvarDoseTomada(proximaDose);
    }

    private void salvarDoseTomada(DoseProgramada dose) {

        botaoMarcarTomado.setEnabled(false);

        String idDose = String.valueOf(dose.horario);

        java.util.Map<String, Object> registro =
                new java.util.HashMap<>();

        registro.put("horario", dose.horario);

        registro.put(
                "marcadoEm",
                com.google.firebase.firestore.FieldValue.serverTimestamp()
        );

        registro.put("status", "tomado");

        bancoDados
                .collection("usuarios")
                .document(uid)
                .collection("medicamentos")
                .document(medicamentoId)
                .collection("doses")
                .document(idDose)
                .set(registro)

                .addOnSuccessListener(unused -> {

                    dosesTomadas.add(dose.horario);

                    Toast.makeText(
                            this,
                            "Dose registrada como tomada!",
                            Toast.LENGTH_SHORT
                    ).show();

                    // Atualiza a tela.
                    // Se todas as doses do dia foram concluídas,
                    // passa para o próximo dia programado.
                    atualizarProgramacaoNaTela();
                })

                .addOnFailureListener(e -> {

                    botaoMarcarTomado.setEnabled(true);

                    Toast.makeText(
                            this,
                            "Erro ao registrar dose: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // ---------------------------------------------------------
    // EXCLUIR MEDICAMENTO
    // ---------------------------------------------------------

    private void confirmarExclusao() {

        new AlertDialog.Builder(this)
                .setTitle("Excluir medicamento")
                .setMessage(
                        "Tem certeza de que deseja excluir este medicamento?"
                )
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Excluir", (dialog, which) -> {
                    excluirMedicamento();
                })
                .show();
    }

    private void excluirMedicamento() {

        if (autenticacao.getCurrentUser() == null) {
            return;
        }

        String usuarioId = autenticacao.getCurrentUser().getUid();

        bancoDados
                .collection("usuarios")
                .document(usuarioId)
                .collection("medicamentos")
                .document(medicamentoId)
                .delete()

                .addOnSuccessListener(unused -> {

                    Toast.makeText(
                            this,
                            "Medicamento excluído com sucesso.",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();
                })

                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Erro ao excluir: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}