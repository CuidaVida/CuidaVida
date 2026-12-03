package com.example.cuidavida;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class InicioActivity extends AppCompatActivity {

    private FirebaseFirestore bancoDados;
    private String uid;

    private TextView textoNomeProximoRemedio;
    private TextView textoHorarioProximoRemedio;
    private TextView textoSemMedicamentos;

    private Button botaoMarcarTomado;
    private Button botaoCadastrarMedicamentoCard;

    private MedicamentoProximo medicamentoSelecionado;
    private boolean carregandoMedicamentos = false;
    private boolean marcandoDose = false;

    private static class MedicamentoProximo {
        String id;
        String nome;
        String dosagem;
        long horario;

        MedicamentoProximo(
                String id,
                String nome,
                String dosagem,
                long horario
        ) {
            this.id = id;
            this.nome = nome;
            this.dosagem = dosagem;
            this.horario = horario;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inicio);

        bancoDados = FirebaseFirestore.getInstance();

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        }

        configurarCabecalho();
        configurarCardMedicamento();
        configurarNavegacao();

        carregarProximoMedicamento();
    }

    private void configurarCabecalho() {

        FirebaseUser usuario =
                FirebaseAuth.getInstance().getCurrentUser();

        TextView textoSaudacao = findViewById(R.id.textoSaudacao);
        TextView textoDataInicio = findViewById(R.id.textoDataInicio);

        ImageView imagemPerfilInicio =
                findViewById(R.id.imagemPerfilInicio);

        ImageButton botaoAcessoPessoas =
                findViewById(R.id.botaoAcessoPessoas);

        String primeiroNome = "usuário";

        if (usuario != null) {

            String nomeCompleto = usuario.getDisplayName();

            if (nomeCompleto != null && !nomeCompleto.trim().isEmpty()) {

                primeiroNome = nomeCompleto.trim().split("\\s+")[0];

            } else if (usuario.getEmail() != null) {

                String email = usuario.getEmail();

                if (email.contains("@")) {
                    primeiroNome = email.substring(0, email.indexOf("@"));
                }
            }
        }

        textoSaudacao.setText("Olá, " + primeiroNome + "!");

        SimpleDateFormat formatoData = new SimpleDateFormat(
                "EEE, dd 'de' MMM 'de' yyyy",
                new Locale("pt", "BR")
        );

        textoDataInicio.setText(
                formatoData.format(new Date()).replace(".", "")
        );

        imagemPerfilInicio.setImageResource(R.drawable.ic_perfil_dados);

        botaoAcessoPessoas.setOnClickListener(v ->
                Toast.makeText(this,
                        "Acesso para pessoas será configurado em breve!",
                        Toast.LENGTH_SHORT).show()
        );
    }

    private void configurarCardMedicamento() {

        textoNomeProximoRemedio =
                findViewById(R.id.textoNomeProximoRemedio);

        textoHorarioProximoRemedio =
                findViewById(R.id.textoHorarioProximoRemedio);

        textoSemMedicamentos =
                findViewById(R.id.textoSemMedicamentos);

        botaoMarcarTomado =
                findViewById(R.id.botaoMarcarTomado);

        botaoCadastrarMedicamentoCard =
                findViewById(R.id.botaoCadastrarMedicamentoCard);

        botaoMarcarTomado.setOnClickListener(v ->
                marcarMedicamentoComoTomado()
        );

        botaoCadastrarMedicamentoCard.setOnClickListener(v ->
                abrirMedicamentos()
        );
    }

    private void configurarNavegacao() {

        Button botaoMedicamentos = findViewById(R.id.botaoMedicamentos);
        Button botaoConsultas = findViewById(R.id.botaoConsultas);
        Button botaoContatos = findViewById(R.id.botaoContatos);
        Button botaoEmergencia = findViewById(R.id.botaoEmergencia);
        Button botaoPerfil = findViewById(R.id.botaoPerfil);

        botaoMedicamentos.setOnClickListener(v -> abrirMedicamentos());

        botaoConsultas.setOnClickListener(v ->
                startActivity(new Intent(this, ConsultasActivity.class))
        );

        botaoContatos.setOnClickListener(v ->
                startActivity(new Intent(this, ContatosActivity.class))
        );

        botaoEmergencia.setOnClickListener(v ->
                startActivity(new Intent(
                        Intent.ACTION_DIAL,
                        Uri.parse("tel:192")
                ))
        );

        botaoPerfil.setOnClickListener(v ->
                startActivity(new Intent(this, PerfilActivity.class))
        );
    }

    private void abrirMedicamentos() {
        startActivity(new Intent(this, MedicamentosActivity.class));
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (textoNomeProximoRemedio != null) {
            carregarProximoMedicamento();
        }
    }

    // --------------------------------------------------
    // BUSCAR O PRÓXIMO MEDICAMENTO
    // --------------------------------------------------

    private void carregarProximoMedicamento() {

        if (uid == null) {
            mostrarSemMedicamento();
            return;
        }

        if (carregandoMedicamentos) {
            return;
        }

        carregandoMedicamentos = true;
        medicamentoSelecionado = null;

        textoNomeProximoRemedio.setText("Carregando...");
        textoHorarioProximoRemedio.setText("");
        botaoMarcarTomado.setVisibility(View.GONE);
        textoSemMedicamentos.setVisibility(View.GONE);
        botaoCadastrarMedicamentoCard.setVisibility(View.GONE);

        bancoDados.collection("usuarios")
                .document(uid)
                .collection("medicamentos")
                .get()
                .addOnSuccessListener(resultado -> {

                    if (resultado.isEmpty()) {
                        carregandoMedicamentos = false;
                        mostrarSemMedicamento();
                        return;
                    }

                    List<MedicamentoProximo> candidatos =
                            new ArrayList<>();

                    int quantidade = resultado.size();

                    int[] concluidos = {0};

                    for (QueryDocumentSnapshot documento : resultado) {

                        Boolean ativo = documento.getBoolean("ativo");

                        if (ativo != null && !ativo) {
                            concluidos[0]++;
                            verificarConclusao(
                                    concluidos[0],
                                    quantidade,
                                    candidatos
                            );
                            continue;
                        }

                        List<Long> horarios =
                                gerarHorarios(documento);

                        if (horarios.isEmpty()) {
                            concluidos[0]++;
                            verificarConclusao(
                                    concluidos[0],
                                    quantidade,
                                    candidatos
                            );
                            continue;
                        }

                        carregarDosesDoMedicamento(
                                documento,
                                horarios,
                                candidatos,
                                concluidos,
                                quantidade
                        );
                    }
                })
                .addOnFailureListener(erro -> {

                    carregandoMedicamentos = false;

                    Toast.makeText(this,
                            "Erro ao buscar medicamentos: "
                                    + erro.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void verificarConclusao(
            int concluidos,
            int quantidade,
            List<MedicamentoProximo> candidatos
    ) {

        if (concluidos == quantidade) {

            carregandoMedicamentos = false;

            if (candidatos.isEmpty()) {
                mostrarSemMedicamento();
            } else {
                escolherMaisProximo(candidatos);
            }
        }
    }

    // --------------------------------------------------
    // GERAR HORÁRIOS DE CADA MEDICAMENTO
    // --------------------------------------------------

    private List<Long> gerarHorarios(DocumentSnapshot documento) {

        List<Long> horarios = new ArrayList<>();

        try {

            String inicioTexto = documento.getString("dataInicio");
            String terminoTexto = documento.getString("dataTermino");

            String tipoAgendamento =
                    documento.getString("tipoAgendamento");

            if (inicioTexto == null || terminoTexto == null
                    || inicioTexto.isEmpty() || terminoTexto.isEmpty()) {
                return horarios;
            }

            SimpleDateFormat formato =
                    new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

            formato.setLenient(false);

            Date inicioDate = formato.parse(inicioTexto);
            Date terminoDate = formato.parse(terminoTexto);

            if (inicioDate == null || terminoDate == null) {
                return horarios;
            }

            Calendar inicio = Calendar.getInstance();
            inicio.setTime(inicioDate);
            zerarHorario(inicio);

            Calendar termino = Calendar.getInstance();
            termino.setTime(terminoDate);
            termino.set(Calendar.HOUR_OF_DAY, 23);
            termino.set(Calendar.MINUTE, 59);
            termino.set(Calendar.SECOND, 59);
            termino.set(Calendar.MILLISECOND, 999);

            if (termino.before(inicio)) {
                return horarios;
            }

            Calendar hoje = Calendar.getInstance();
            zerarHorario(hoje);

            if (termino.before(hoje)) {
                return horarios;
            }

            // Mantém a data original para respeitar a sequência
            // dos intervalos e as frequências semanais e mensais.
            Calendar calendario = (Calendar) inicio.clone();

            boolean horarioFixo = "fixo".equals(tipoAgendamento);

            if (horarioFixo) {

                String horario = documento.getString("horarioFixo");

                if (horario == null || !horario.contains(":")) {
                    return horarios;
                }

                String[] partes = horario.split(":");

                calendario.set(Calendar.HOUR_OF_DAY,
                        Integer.parseInt(partes[0]));

                calendario.set(Calendar.MINUTE,
                        Integer.parseInt(partes[1]));

                calendario.set(Calendar.SECOND, 0);
                calendario.set(Calendar.MILLISECOND, 0);

                String frequencia = documento.getString("frequencia");

                int dias = 1;

                if ("Semanalmente".equals(frequencia)) {
                    dias = 7;
                }

                while (!calendario.after(termino)
                        && horarios.size() < 200000) {

                        if (!calendario.before(hoje)) {
                        horarios.add(calendario.getTimeInMillis());
                        }

                    if ("Mensalmente".equals(frequencia)) {
                        calendario.add(Calendar.MONTH, 1);
                    } else {
                        calendario.add(Calendar.DAY_OF_MONTH, dias);
                    }
                }

            } else {

                String horario = documento.getString("horarioInicial");
                Long intervalo = documento.getLong("intervaloHoras");

                if (horario == null || !horario.contains(":")) {
                    return horarios;
                }

                String[] partes = horario.split(":");

                calendario.set(Calendar.HOUR_OF_DAY,
                        Integer.parseInt(partes[0]));

                calendario.set(Calendar.MINUTE,
                        Integer.parseInt(partes[1]));

                calendario.set(Calendar.SECOND, 0);
                calendario.set(Calendar.MILLISECOND, 0);

                int horas = intervalo == null ? 24 : intervalo.intValue();

                if (horas <= 0) {
                    return horarios;
                }

                while (!calendario.after(termino)
                        && horarios.size() < 200000) {

                        if (!calendario.before(hoje)) {
                        horarios.add(calendario.getTimeInMillis());
                        }

                    calendario.add(Calendar.HOUR_OF_DAY, horas);
                }
            }

        } catch (Exception erro) {
            // Um cadastro com dados inválidos não interrompe os demais.
        }

        return horarios;
    }

    private void zerarHorario(Calendar calendario) {
        calendario.set(Calendar.HOUR_OF_DAY, 0);
        calendario.set(Calendar.MINUTE, 0);
        calendario.set(Calendar.SECOND, 0);
        calendario.set(Calendar.MILLISECOND, 0);
    }

    // --------------------------------------------------
    // CONFERIR QUAIS DOSES JÁ FORAM TOMADAS
    // --------------------------------------------------

    private void carregarDosesDoMedicamento(
            DocumentSnapshot documento,
            List<Long> horarios,
            List<MedicamentoProximo> candidatos,
            int[] concluidos,
            int quantidade
    ) {

        bancoDados.collection("usuarios")
                .document(uid)
                .collection("medicamentos")
                .document(documento.getId())
                .collection("doses")
                .get()
                .addOnSuccessListener(resultado -> {

                    Set<Long> tomadas = new HashSet<>();

                    for (DocumentSnapshot dose : resultado.getDocuments()) {

                        Long horario = dose.getLong("horario");

                        if (horario != null) {
                            tomadas.add(horario);
                        }
                    }

                    for (Long horario : horarios) {

                        if (!tomadas.contains(horario)) {

                            String nome = documento.getString("nome");
                            String dosagem = documento.getString("dosagem");

                            if (nome == null || nome.trim().isEmpty()) {
                                nome = "Medicamento";
                            }

                            candidatos.add(new MedicamentoProximo(
                                    documento.getId(),
                                    nome,
                                    dosagem == null ? "" : dosagem,
                                    horario
                            ));

                            // Só precisamos da primeira dose pendente
                            // deste medicamento.
                            break;
                        }
                    }

                    concluidos[0]++;

                    verificarConclusao(
                            concluidos[0],
                            quantidade,
                            candidatos
                    );
                })
                .addOnFailureListener(erro -> {

                    concluidos[0]++;

                    verificarConclusao(
                            concluidos[0],
                            quantidade,
                            candidatos
                    );
                });
    }

    // --------------------------------------------------
    // ESCOLHER O HORÁRIO MAIS PRÓXIMO
    // --------------------------------------------------

    private void escolherMaisProximo(
            List<MedicamentoProximo> candidatos
    ) {

        MedicamentoProximo maisProximo = null;

        for (MedicamentoProximo candidato : candidatos) {

            if (maisProximo == null
                    || candidato.horario < maisProximo.horario) {

                maisProximo = candidato;
            }
        }

        if (maisProximo == null) {
            mostrarSemMedicamento();
            return;
        }

        medicamentoSelecionado = maisProximo;

        String nomeCompleto = maisProximo.nome;

        if (!maisProximo.dosagem.isEmpty()) {
            nomeCompleto += " " + maisProximo.dosagem;
        }

        textoNomeProximoRemedio.setText(nomeCompleto);

        Calendar horarioDose = Calendar.getInstance();
        horarioDose.setTimeInMillis(maisProximo.horario);

        Calendar hoje = Calendar.getInstance();

        SimpleDateFormat formatoHora =
                new SimpleDateFormat("HH:mm", Locale.getDefault());

        String textoHorario;

        if (mesmoDia(horarioDose, hoje)) {
            textoHorario = "◷  " + formatoHora.format(
                    new Date(maisProximo.horario)
            );
        } else {
            SimpleDateFormat formatoDataHora =
                    new SimpleDateFormat("dd/MM 'às' HH:mm",
                            Locale.getDefault());

            textoHorario = "◷  " + formatoDataHora.format(
                    new Date(maisProximo.horario)
            );
        }

        textoHorarioProximoRemedio.setText(textoHorario);

        textoSemMedicamentos.setVisibility(View.GONE);
        botaoCadastrarMedicamentoCard.setVisibility(View.GONE);
        botaoMarcarTomado.setVisibility(View.VISIBLE);
        botaoMarcarTomado.setEnabled(true);
    }

    private boolean mesmoDia(Calendar primeira, Calendar segunda) {
        return primeira.get(Calendar.YEAR) == segunda.get(Calendar.YEAR)
                && primeira.get(Calendar.DAY_OF_YEAR)
                == segunda.get(Calendar.DAY_OF_YEAR);
    }

    private void mostrarSemMedicamento() {

        medicamentoSelecionado = null;

        textoNomeProximoRemedio.setText("Sem remédios");
        textoHorarioProximoRemedio.setText("");

        textoSemMedicamentos.setVisibility(View.VISIBLE);
        botaoCadastrarMedicamentoCard.setVisibility(View.VISIBLE);
        botaoMarcarTomado.setVisibility(View.GONE);
    }

    // --------------------------------------------------
    // MARCAR A DOSE COMO TOMADA
    // --------------------------------------------------

    private void marcarMedicamentoComoTomado() {

        if (medicamentoSelecionado == null || marcandoDose) {
            return;
        }

        if (medicamentoSelecionado.horario > System.currentTimeMillis()) {

            Toast.makeText(this,
                    "Este horário ainda não chegou.",
                    Toast.LENGTH_LONG).show();

            return;
        }

        marcandoDose = true;
        botaoMarcarTomado.setEnabled(false);

        long horario = medicamentoSelecionado.horario;
        String medicamentoId = medicamentoSelecionado.id;

        String idDose = String.valueOf(horario);

        java.util.Map<String, Object> registro =
                new java.util.HashMap<>();

        registro.put("horario", horario);

        registro.put(
                "marcadoEm",
                com.google.firebase.firestore.FieldValue.serverTimestamp()
        );

        registro.put("status", "tomado");

        bancoDados.collection("usuarios")
                .document(uid)
                .collection("medicamentos")
                .document(medicamentoId)
                .collection("doses")
                .document(idDose)
                .set(registro)
                .addOnSuccessListener(unused -> {

                    marcandoDose = false;

                    Toast.makeText(this,
                            "Dose registrada como tomada!",
                            Toast.LENGTH_SHORT).show();

                    carregarProximoMedicamento();
                })
                .addOnFailureListener(erro -> {

                    marcandoDose = false;
                    botaoMarcarTomado.setEnabled(true);

                    Toast.makeText(this,
                            "Erro ao registrar dose: "
                                    + erro.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}