package com.example.cuidavida;

import android.app.TimePickerDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;
import java.text.ParseException;
import java.text.SimpleDateFormat;

public class AdicionarMedicamentoActivity extends AppCompatActivity {

    private EditText campoNome;
    private EditText campoDosagem;
    private EditText campoQuantidade;
    private EditText campoDataInicio;
    private EditText campoDataTermino;
    private EditText campoObservacoes;
    private EditText campoFinalidade;
    private EditText campoPrescritoPor;

    private RadioGroup grupoAgendamento;

    private LinearLayout areaHorariosFixos;
    private LinearLayout areaIntervaloAutomatico;

    private Button botaoHorarioFixo;
    private Button botaoHorarioInicial;

    private Spinner campoIntervalo;
    private Spinner campoFrequencia;

    private String horarioFixoSelecionado = "";
    private String horarioInicialSelecionado = "";

    // Firebase
    private FirebaseAuth autenticacao;
    private FirebaseFirestore bancoDados;

    // Controle do modo de edição
    private String medicamentoId;
    private boolean modoEdicao = false;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_adicionar_medicamento);

        // Inicializa o Firebase
        autenticacao = FirebaseAuth.getInstance();
        bancoDados = FirebaseFirestore.getInstance();

        // Verifica se a tela recebeu um medicamento para editar
        medicamentoId = getIntent().getStringExtra("medicamentoId");

        modoEdicao = medicamentoId != null
                && !medicamentoId.isEmpty();

        // Campos do medicamento
        campoNome = findViewById(R.id.campoNomeMedicamento);
        campoDosagem = findViewById(R.id.campoDosagem);
        campoQuantidade = findViewById(R.id.campoQuantidadeDose);

        campoDataInicio = findViewById(R.id.campoDataInicio);
        campoDataTermino = findViewById(R.id.campoDataTermino);
        campoObservacoes = findViewById(R.id.campoObservacoes);
        campoFinalidade = findViewById(R.id.campoFinalidade);
        campoPrescritoPor = findViewById(R.id.campoPrescritoPor);

        // Abrir calendário ao tocar na data de início
        campoDataInicio.setOnClickListener(v -> {
        selecionarDataInicio();
        });

        // Abrir calendário ao tocar na data de término
        campoDataTermino.setOnClickListener(v -> {
        selecionarDataTermino();
        });

        // Grupo de agendamento
        grupoAgendamento = findViewById(R.id.grupoAgendamento);

        areaHorariosFixos = findViewById(R.id.areaHorariosFixos);
        areaIntervaloAutomatico = findViewById(R.id.areaIntervaloAutomatico);

        botaoHorarioFixo =
                findViewById(R.id.botaoSelecionarHorarioFixo);

        botaoHorarioInicial =
                findViewById(R.id.botaoSelecionarHorarioInicial);

        campoIntervalo = findViewById(R.id.campoIntervalo);
        campoFrequencia = findViewById(R.id.campoFrequencia);

        Button botaoVoltar =
                findViewById(R.id.botaoVoltarAdicionar);

        Button botaoCancelar =
                findViewById(R.id.botaoCancelarMedicamento);

        Button botaoSalvar =
                findViewById(R.id.botaoSalvarMedicamento);

        // Configura os Spinners
        configurarIntervalos();
        configurarFrequencias();

        // Começa mostrando horários fixos
        mostrarHorariosFixos();

        // Detecta quando o usuário muda o tipo de agendamento
        grupoAgendamento.setOnCheckedChangeListener(
                (group, checkedId) -> {

                    if (checkedId == R.id.opcaoHorariosFixos) {
                        mostrarHorariosFixos();

                    } else if (checkedId ==
                            R.id.opcaoIntervaloAutomatico) {

                        mostrarIntervaloAutomatico();
                    }
                }
        );

        // Botão para selecionar horário fixo
        botaoHorarioFixo.setOnClickListener(v -> {
            abrirSeletorHorario(true);
        });

        // Botão para selecionar horário inicial
        botaoHorarioInicial.setOnClickListener(v -> {
            abrirSeletorHorario(false);
        });

        // Voltar
        botaoVoltar.setOnClickListener(v -> finish());

        // Cancelar
        botaoCancelar.setOnClickListener(v -> finish());

        // Salvar
        botaoSalvar.setOnClickListener(v -> validarFormulario());

        // Se a tela foi aberta para editar,
        // carrega os dados do medicamento
        if (modoEdicao) {
        carregarMedicamentoParaEditar();
        }
    }

        // Carrega os dados existentes para edição
        private void carregarMedicamentoParaEditar() {

        if (!modoEdicao) {
                return;
        }

        if (autenticacao.getCurrentUser() == null) {
                Toast.makeText(
                        this,
                        "Você precisa estar conectado.",
                        Toast.LENGTH_LONG
                ).show();

                finish();
                return;
        }

        String uid = autenticacao.getCurrentUser().getUid();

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
                                "Medicamento não encontrado.",
                                Toast.LENGTH_LONG
                        ).show();

                        finish();
                        return;
                        }

                        // Nome
                        campoNome.setText(
                                documento.getString("nome")
                        );

                        // Dosagem
                        campoDosagem.setText(
                                documento.getString("dosagem")
                        );

                        // Quantidade
                        campoQuantidade.setText(
                                documento.getString("quantidade")
                        );

                        // Data de início
                        campoDataInicio.setText(
                                documento.getString("dataInicio")
                        );

                        // Data de término
                        campoDataTermino.setText(
                                documento.getString("dataTermino")
                        );

                        // Observações
                        campoObservacoes.setText(
                                documento.getString("observacoes")
                        );

                        // Finalidade
                        campoFinalidade.setText(
                                documento.getString("finalidade")
                        );

                        // Profissional que prescreveu
                        campoPrescritoPor.setText(
                                documento.getString("prescritoPor")
                        );

                        // Tipo de agendamento
                        String tipoAgendamento =
                                documento.getString("tipoAgendamento");

                        if ("fixo".equals(tipoAgendamento)) {

                        grupoAgendamento.check(
                                R.id.opcaoHorariosFixos
                        );

                        mostrarHorariosFixos();

                        // Horário fixo
                        horarioFixoSelecionado =
                                documento.getString("horarioFixo");

                        if (horarioFixoSelecionado != null
                                && !horarioFixoSelecionado.isEmpty()) {

                                botaoHorarioFixo.setText(
                                        horarioFixoSelecionado
                                );
                        }

                        // Frequência
                        String frequencia =
                                documento.getString("frequencia");

                        if (frequencia != null) {

                                if (frequencia.equals("Diariamente")) {
                                campoFrequencia.setSelection(1);

                                } else if (frequencia.equals("Semanalmente")) {
                                campoFrequencia.setSelection(2);

                                } else if (frequencia.equals("Mensalmente")) {
                                campoFrequencia.setSelection(3);
                                }
                        }

                        } else {

                        grupoAgendamento.check(
                                R.id.opcaoIntervaloAutomatico
                        );

                        mostrarIntervaloAutomatico();

                        // Horário inicial
                        horarioInicialSelecionado =
                                documento.getString("horarioInicial");

                        if (horarioInicialSelecionado != null
                                && !horarioInicialSelecionado.isEmpty()) {

                                botaoHorarioInicial.setText(
                                        horarioInicialSelecionado
                                );
                        }

                        // Intervalo
                        Long intervaloHoras =
                                documento.getLong("intervaloHoras");

                        if (intervaloHoras != null) {

                                if (intervaloHoras == 24) {
                                campoIntervalo.setSelection(0);

                                } else if (intervaloHoras == 12) {
                                campoIntervalo.setSelection(1);

                                } else if (intervaloHoras == 8) {
                                campoIntervalo.setSelection(2);

                                } else if (intervaloHoras == 6) {
                                campoIntervalo.setSelection(3);
                                }
                        }
                        }

                        Toast.makeText(
                                this,
                                "Medicamento carregado para edição.",
                                Toast.LENGTH_SHORT
                        ).show();
                })

                .addOnFailureListener(e -> {

                        Toast.makeText(
                                this,
                                "Erro ao carregar medicamento: "
                                        + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                });
        }

    // Mostra a área de horários fixos
    private void mostrarHorariosFixos() {

        areaHorariosFixos.setVisibility(View.VISIBLE);
        areaIntervaloAutomatico.setVisibility(View.GONE);
    }

    // Mostra a área de intervalo automático
    private void mostrarIntervaloAutomatico() {

        areaHorariosFixos.setVisibility(View.GONE);
        areaIntervaloAutomatico.setVisibility(View.VISIBLE);
    }

    // Configura as opções de intervalo
    private void configurarIntervalos() {

        String[] intervalos = {
                "A cada 24 horas (24 em 24h)",
                "A cada 12 horas (12 em 12h)",
                "A cada 8 horas (8 em 8h)",
                "A cada 6 horas (6 em 6h)"
        };

        ArrayAdapter<String> adaptadorIntervalos =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        intervalos
                );

        adaptadorIntervalos.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        campoIntervalo.setAdapter(adaptadorIntervalos);
    }

    // Configura as opções de frequência
    private void configurarFrequencias() {

        String[] frequencias = {
                "Selecione a frequência",
                "Diariamente",
                "Semanalmente",
                "Mensalmente"
        };

        ArrayAdapter<String> adaptadorFrequencias =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        frequencias
                );

        adaptadorFrequencias.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        campoFrequencia.setAdapter(adaptadorFrequencias);
    }

    // Abre o seletor de horário no formato 24 horas
    private void abrirSeletorHorario(boolean horarioFixo) {

        int hora;
        int minuto;

        // Se já existe um horário escolhido, reutiliza esse horário
        String horarioAnterior = horarioFixo
                ? horarioFixoSelecionado
                : horarioInicialSelecionado;

        if (!horarioAnterior.isEmpty()) {

            String[] partes = horarioAnterior.split(":");

            hora = Integer.parseInt(partes[0]);
            minuto = Integer.parseInt(partes[1]);

        } else {

            // Caso contrário, usa o horário atual
            Calendar calendario = Calendar.getInstance();

            hora = calendario.get(Calendar.HOUR_OF_DAY);
            minuto = calendario.get(Calendar.MINUTE);
        }

        TimePickerDialog seletorHorario =
                new TimePickerDialog(
                        this,
                        (view, hourOfDay, minute) -> {

                            String horarioFormatado =
                                    String.format(
                                            Locale.getDefault(),
                                            "%02d:%02d",
                                            hourOfDay,
                                            minute
                                    );

                            if (horarioFixo) {

                                horarioFixoSelecionado =
                                        horarioFormatado;

                                botaoHorarioFixo.setText(
                                        horarioFixoSelecionado
                                );

                            } else {

                                horarioInicialSelecionado =
                                        horarioFormatado;

                                botaoHorarioInicial.setText(
                                        horarioInicialSelecionado
                                );
                            }
                        },
                        hora,
                        minuto,
                        true
                );

        seletorHorario.show();
    }

    // Valida o formulário
    private void validarFormulario() {

        String nome = campoNome.getText().toString().trim();
        String dosagem = campoDosagem.getText().toString().trim();
        String quantidade =
                campoQuantidade.getText().toString().trim();

        boolean horarioFixo =
                grupoAgendamento.getCheckedRadioButtonId()
                        == R.id.opcaoHorariosFixos;

        // Verifica o nome
        if (nome.isEmpty()) {
            campoNome.setError("Informe o nome do medicamento");
            campoNome.requestFocus();
            return;
        }

        // Verifica a dosagem
        if (dosagem.isEmpty()) {
            campoDosagem.setError("Informe a dosagem");
            campoDosagem.requestFocus();
            return;
        }

        // Verifica a quantidade por dose
        if (quantidade.isEmpty()) {
            campoQuantidade.setError(
                    "Informe a quantidade por dose"
            );
            campoQuantidade.requestFocus();
            return;
        }

        // Verifica o horário fixo
        if (horarioFixo) {

            if (horarioFixoSelecionado.isEmpty()) {

                Toast.makeText(
                        this,
                        "Selecione o horário do medicamento",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

        } else {

            // Verifica o horário inicial automático
            if (horarioInicialSelecionado.isEmpty()) {

                Toast.makeText(
                        this,
                        "Selecione o horário inicial",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }
        }

        // Verifica o tipo de agendamento
        if (horarioFixo) {

            // Horários fixos
            if (horarioFixoSelecionado.isEmpty()) {

                Toast.makeText(
                        this,
                        "Selecione o horário do medicamento",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // Frequência é obrigatória somente para horários fixos
            if (campoFrequencia.getSelectedItemPosition() == 0) {

                Toast.makeText(
                        this,
                        "Selecione a frequência",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

        } else {

            // Intervalo automático
            if (horarioInicialSelecionado.isEmpty()) {

                Toast.makeText(
                        this,
                        "Selecione o horário inicial",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }
        }

        // Calcula e mostra os próximos horários
        calcularProximosHorarios();
    }


        // Calcula os horários respeitando as datas do medicamento
        private void calcularProximosHorarios() {

        boolean horarioFixo =
                grupoAgendamento.getCheckedRadioButtonId()
                        == R.id.opcaoHorariosFixos;

        String dataInicioTexto =
                campoDataInicio.getText().toString().trim();

        String dataTerminoTexto =
                campoDataTermino.getText().toString().trim();

        // Verifica se as duas datas foram preenchidas
        if (dataInicioTexto.isEmpty() || dataTerminoTexto.isEmpty()) {

                Toast.makeText(
                        this,
                        "Informe a data de início e término.",
                        Toast.LENGTH_LONG
                ).show();

                return;
        }

        try {

                // Converte o texto em datas
                SimpleDateFormat formato =
                        new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

                formato.setLenient(false);

                Calendar inicio = Calendar.getInstance();
                inicio.setTime(formato.parse(dataInicioTexto));

                Calendar termino = Calendar.getInstance();
                termino.setTime(formato.parse(dataTerminoTexto));

                // Coloca as datas no início do dia
                inicio.set(Calendar.HOUR_OF_DAY, 0);
                inicio.set(Calendar.MINUTE, 0);
                inicio.set(Calendar.SECOND, 0);
                inicio.set(Calendar.MILLISECOND, 0);

                termino.set(Calendar.HOUR_OF_DAY, 23);
                termino.set(Calendar.MINUTE, 59);
                termino.set(Calendar.SECOND, 59);
                termino.set(Calendar.MILLISECOND, 999);

                // Verifica se o período é válido
                if (termino.before(inicio)) {

                Toast.makeText(
                        this,
                        "A data de término não pode ser anterior à data de início.",
                        Toast.LENGTH_LONG
                ).show();

                return;
                }

                // Prepara o calendário da programação
                Calendar calendario = (Calendar) inicio.clone();

                StringBuilder resultado = new StringBuilder();
                resultado.append("Programação do medicamento:\n\n");

                int quantidadeHorarios = 0;

                if (horarioFixo) {

                String[] partes = horarioFixoSelecionado.split(":");

                int hora = Integer.parseInt(partes[0]);
                int minuto = Integer.parseInt(partes[1]);

                calendario.set(Calendar.HOUR_OF_DAY, hora);
                calendario.set(Calendar.MINUTE, minuto);
                calendario.set(Calendar.SECOND, 0);
                calendario.set(Calendar.MILLISECOND, 0);

                int frequencia =
                        campoFrequencia.getSelectedItemPosition();

                // Percorre as datas até o término
                while (!calendario.after(termino)) {

                        resultado.append(
                                String.format(
                                        Locale.getDefault(),
                                        "%02d/%02d/%04d - %02d:%02d",
                                        calendario.get(Calendar.DAY_OF_MONTH),
                                        calendario.get(Calendar.MONTH) + 1,
                                        calendario.get(Calendar.YEAR),
                                        calendario.get(Calendar.HOUR_OF_DAY),
                                        calendario.get(Calendar.MINUTE)
                                )
                        );

                        resultado.append("\n");
                        quantidadeHorarios++;

                        if (frequencia == 1) {
                        calendario.add(Calendar.DAY_OF_MONTH, 1);

                        } else if (frequencia == 2) {
                        calendario.add(Calendar.DAY_OF_MONTH, 7);

                        } else if (frequencia == 3) {
                        calendario.add(Calendar.MONTH, 1);
                        }
                }

                } else {

                String[] partes =
                        horarioInicialSelecionado.split(":");

                int hora = Integer.parseInt(partes[0]);
                int minuto = Integer.parseInt(partes[1]);

                calendario.set(Calendar.HOUR_OF_DAY, hora);
                calendario.set(Calendar.MINUTE, minuto);
                calendario.set(Calendar.SECOND, 0);
                calendario.set(Calendar.MILLISECOND, 0);

                int posicaoIntervalo =
                        campoIntervalo.getSelectedItemPosition();

                int horasIntervalo =
                        posicaoIntervalo == 0 ? 24 :
                        posicaoIntervalo == 1 ? 12 :
                        posicaoIntervalo == 2 ? 8 : 6;

                // Percorre os horários até a data de término
                while (!calendario.after(termino)) {

                        resultado.append(
                                String.format(
                                        Locale.getDefault(),
                                        "%02d/%02d/%04d - %02d:%02d",
                                        calendario.get(Calendar.DAY_OF_MONTH),
                                        calendario.get(Calendar.MONTH) + 1,
                                        calendario.get(Calendar.YEAR),
                                        calendario.get(Calendar.HOUR_OF_DAY),
                                        calendario.get(Calendar.MINUTE)
                                )
                        );

                        resultado.append("\n");
                        quantidadeHorarios++;

                        calendario.add(
                                Calendar.HOUR_OF_DAY,
                                horasIntervalo
                        );
                }
                }

                // Verifica se existe pelo menos um horário
                if (quantidadeHorarios == 0) {

                Toast.makeText(
                        this,
                        "Não existem horários dentro do período selecionado.",
                        Toast.LENGTH_LONG
                ).show();

                return;
                }

                // Mostra a programação
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("Programação do medicamento")
                        .setMessage(resultado.toString())
                        .setPositiveButton("Salvar medicamento", (dialog, which) -> {
                        salvarMedicamento();
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();

        } catch (ParseException e) {

                Toast.makeText(
                        this,
                        "Verifique se as datas estão no formato correto.",
                        Toast.LENGTH_LONG
                ).show();
        }
        }

    // Salva ou atualiza o medicamento no Firebase
    private void salvarMedicamento() {

        if (autenticacao.getCurrentUser() == null) {
            Toast.makeText(
                    this,
                    "Você precisa estar conectado para salvar.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        String uid = autenticacao.getCurrentUser().getUid();

        String nome = campoNome.getText().toString().trim();
        String dosagem = campoDosagem.getText().toString().trim();
        String quantidade = campoQuantidade.getText().toString().trim();
        String dataInicio = campoDataInicio.getText().toString().trim();
        String dataTermino = campoDataTermino.getText().toString().trim();
        String observacoes = campoObservacoes.getText().toString().trim();
        String finalidade = campoFinalidade.getText().toString().trim();
        String prescritoPor = campoPrescritoPor.getText().toString().trim();

        boolean horarioFixo =
                grupoAgendamento.getCheckedRadioButtonId()
                        == R.id.opcaoHorariosFixos;

        Map<String, Object> medicamento = new HashMap<>();

        medicamento.put("nome", nome);
        medicamento.put("dosagem", dosagem);
        medicamento.put("quantidade", quantidade);
        medicamento.put("tipoAgendamento", horarioFixo ? "fixo" : "intervalo");
        medicamento.put("horarioFixo", horarioFixo ? horarioFixoSelecionado : "");
        medicamento.put("horarioInicial", horarioFixo ? "" : horarioInicialSelecionado);

        int posicaoIntervalo = campoIntervalo.getSelectedItemPosition();
        int horasIntervalo = posicaoIntervalo == 0 ? 24
                : posicaoIntervalo == 1 ? 12
                : posicaoIntervalo == 2 ? 8 : 6;

        medicamento.put("intervaloHoras", horarioFixo ? 0 : horasIntervalo);
        medicamento.put(
                "frequencia",
                horarioFixo
                        ? campoFrequencia.getSelectedItem().toString()
                        : "Definida pelo intervalo"
        );

        medicamento.put("dataInicio", dataInicio);
        medicamento.put("dataTermino", dataTermino);
        medicamento.put("observacoes", observacoes);
        medicamento.put("finalidade", finalidade);
        medicamento.put("prescritoPor", prescritoPor);

        medicamento.put("ownerUid", uid);
        medicamento.put("createdByUid", uid);
        medicamento.put("targetPersonUid", uid);
        medicamento.put("ativo", true);

        if (!modoEdicao) {
            medicamento.put(
                    "criadoEm",
                    com.google.firebase.firestore.FieldValue.serverTimestamp()
            );
        }

        // Referência à coleção de medicamentos do usuário
        com.google.firebase.firestore.CollectionReference colecaoMedicamentos =
                bancoDados.collection("usuarios")
                        .document(uid)
                        .collection("medicamentos");

        if (modoEdicao) {
            // Atualiza o documento que já existe
            colecaoMedicamentos
                    .document(medicamentoId)
                    .update(medicamento)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(
                                this,
                                "Medicamento atualizado com sucesso!",
                                Toast.LENGTH_LONG
                        ).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(
                                this,
                                "Erro ao atualizar medicamento: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    });

        } else {
            // Cria um documento novo
            colecaoMedicamentos
                    .add(medicamento)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(
                                this,
                                "Medicamento salvo com sucesso!",
                                Toast.LENGTH_LONG
                        ).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(
                                this,
                                "Erro ao salvar medicamento: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    });
        }
    }


    // Abre o calendário para selecionar a data de início.
    private void selecionarDataInicio() {

        abrirSeletorData(campoDataInicio);
    }

    // Abre o calendário para selecionar a data de término.
    private void selecionarDataTermino() {

        abrirSeletorData(campoDataTermino);
    }

    // Abre o calendário e devolve a data escolhida no formato dd/MM/yyyy.
    private void abrirSeletorData(EditText campoData) {

        Calendar calendario = Calendar.getInstance();

        // Se já existe uma data preenchida, abre o calendário nela.
        String dataAtual = campoData.getText().toString().trim();

        if (!dataAtual.isEmpty()) {

            try {
                java.text.SimpleDateFormat formato =
                        new java.text.SimpleDateFormat(
                                "dd/MM/yyyy",
                                Locale.getDefault()
                        );

                formato.setLenient(false);

                java.util.Date data = formato.parse(dataAtual);

                if (data != null) {
                    calendario.setTime(data);
                }

            } catch (Exception e) {
                // Se a data estiver inválida, utiliza a data atual.
            }
        }

        DatePickerDialog seletor = new DatePickerDialog(
                this,
                (view, ano, mes, dia) -> {

                    String dataSelecionada = String.format(
                            Locale.getDefault(),
                            "%02d/%02d/%04d",
                            dia,
                            mes + 1,
                            ano
                    );

                    campoData.setText(dataSelecionada);
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
        );

        seletor.show();
    }


}