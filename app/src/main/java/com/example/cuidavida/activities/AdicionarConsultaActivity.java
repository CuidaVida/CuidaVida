package com.example.cuidavida;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AdicionarConsultaActivity extends AppCompatActivity {

    private FirebaseAuth autenticacao;
    private FirebaseFirestore bancoDados;

    private EditText campoMedico;
    private EditText campoEspecialidade;
    private EditText campoData;
    private EditText campoHorario;
    private EditText campoLocal;
    private EditText campoObservacoes;

    private Button botaoSalvar;
    private Button botaoCancelar;

    private String dataSelecionada = "";
    private String horarioSelecionado = "";
    private String consultaId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_adicionar_consulta);

        autenticacao = FirebaseAuth.getInstance();
        bancoDados = FirebaseFirestore.getInstance();

        // Campos do formulário
        campoMedico = findViewById(R.id.campoMedico);
        campoEspecialidade = findViewById(R.id.campoEspecialidade);
        campoData = findViewById(R.id.campoData);
        campoHorario = findViewById(R.id.campoHorario);
        campoLocal = findViewById(R.id.campoLocal);
        campoObservacoes = findViewById(R.id.campoObservacoes);

        // Botões
        botaoSalvar = findViewById(R.id.botaoSalvarConsulta);
        botaoCancelar = findViewById(R.id.botaoCancelarConsulta);

        // Configuração dos campos de data e horário
        campoData.setFocusable(false);
        campoData.setClickable(true);

        campoHorario.setFocusable(false);
        campoHorario.setClickable(true);

        campoData.setOnClickListener(v -> selecionarData());

        campoHorario.setOnClickListener(v -> selecionarHorario());

        // Botão cancelar
        botaoCancelar.setOnClickListener(v -> finish());

        // Botão salvar
        botaoSalvar.setOnClickListener(v -> salvarConsulta());

        consultaId = getIntent().getStringExtra("consultaId");

        if (consultaId != null) {
            botaoSalvar.setText("Salvar alterações");
            carregarConsultaParaEdicao();
        }
        
    }

private void carregarConsultaParaEdicao() {

    if (autenticacao.getCurrentUser() == null) {
        finish();
        return;
    }

    String uid = autenticacao.getCurrentUser().getUid();

    bancoDados.collection("usuarios")
            .document(uid)
            .collection("consultas")
            .document(consultaId)
            .get()
            .addOnSuccessListener(documento -> {

                if (!documento.exists()) {
                    Toast.makeText(this, "Consulta não encontrada.",
                            Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                campoMedico.setText(documento.getString("medico"));
                campoEspecialidade.setText(documento.getString("especialidade"));

                dataSelecionada = documento.getString("data");
                campoData.setText(dataSelecionada);

                horarioSelecionado = documento.getString("horario");
                campoHorario.setText(horarioSelecionado);

                campoLocal.setText(documento.getString("local"));
                campoObservacoes.setText(documento.getString("observacoes"));
            })
            .addOnFailureListener(erro ->
                    Toast.makeText(this,
                            "Erro ao carregar consulta: " + erro.getMessage(),
                            Toast.LENGTH_LONG).show()
            );
}

    // Selecionar data
    private void selecionarData() {

        Calendar calendario = Calendar.getInstance();

        DatePickerDialog seletor = new DatePickerDialog(
                this,
                (view, ano, mes, dia) -> {

                    dataSelecionada = String.format(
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

        seletor.getDatePicker().setMinDate(
                System.currentTimeMillis() - 1000
        );

        seletor.show();
    }

    // Selecionar horário
    private void selecionarHorario() {

        Calendar calendario = Calendar.getInstance();

        TimePickerDialog seletor = new TimePickerDialog(
                this,
                (view, hora, minuto) -> {

                    horarioSelecionado = String.format(
                            Locale.getDefault(),
                            "%02d:%02d",
                            hora,
                            minuto
                    );

                    campoHorario.setText(horarioSelecionado);
                },
                calendario.get(Calendar.HOUR_OF_DAY),
                calendario.get(Calendar.MINUTE),
                true
        );

        seletor.show();
    }

    // Salvar consulta no Firestore
    private void salvarConsulta() {

        String medico = campoMedico.getText().toString().trim();
        String especialidade = campoEspecialidade.getText().toString().trim();
        String local = campoLocal.getText().toString().trim();
        String observacoes = campoObservacoes.getText().toString().trim();

        // Validar campos obrigatórios
        if (medico.isEmpty()
                || especialidade.isEmpty()
                || dataSelecionada.isEmpty()
                || horarioSelecionado.isEmpty()
                || local.isEmpty()) {

            Toast.makeText(
                    this,
                    "Preencha todos os campos obrigatórios.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Verificar autenticação
        if (autenticacao.getCurrentUser() == null) {

            Toast.makeText(
                    this,
                    "Faça login para cadastrar uma consulta.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String uid = autenticacao.getCurrentUser().getUid();

        // Organizar informações
        Map<String, Object> consulta = new HashMap<>();

        consulta.put("medico", medico);
        consulta.put("especialidade", especialidade);
        consulta.put("data", dataSelecionada);
        consulta.put("horario", horarioSelecionado);
        consulta.put("local", local);
        consulta.put("observacoes", observacoes);

        consulta.put("ownerUid", uid);
        consulta.put("createdByUid", uid);
        consulta.put("criadoEm", FieldValue.serverTimestamp());

        // Desativar botão durante o salvamento
        botaoSalvar.setEnabled(false);

        if (consultaId != null) {

            // Atualizar consulta existente
            bancoDados.collection("usuarios")
                    .document(uid)
                    .collection("consultas")
                    .document(consultaId)
                    .update(consulta)
                    .addOnSuccessListener(v -> {

                        Toast.makeText(this,
                                "Consulta atualizada com sucesso!",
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

            // Cadastrar uma nova consulta
            consulta.put("criadoEm", FieldValue.serverTimestamp());

            bancoDados.collection("usuarios")
                    .document(uid)
                    .collection("consultas")
                    .add(consulta)
                    .addOnSuccessListener(documento -> {

                        Toast.makeText(this,
                                "Consulta cadastrada com sucesso!",
                                Toast.LENGTH_LONG).show();

                        finish();
                    })
                    .addOnFailureListener(erro -> {

                        botaoSalvar.setEnabled(true);

                        Toast.makeText(this,
                                "Erro ao salvar consulta: " + erro.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });
        }
    }
}