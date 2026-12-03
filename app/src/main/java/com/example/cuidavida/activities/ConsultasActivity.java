package com.example.cuidavida;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class ConsultasActivity extends AppCompatActivity {

    private FirebaseAuth autenticacao;
    private FirebaseFirestore bancoDados;

    private LinearLayout listaConsultas;
    private TextView textoListaVazia;
    private TextView tituloListaConsultas;

    private Button botaoAdicionarConsulta;
    private Button botaoVoltarConsultas;
    private Button botaoNavInicioConsultas;
    private Button botaoNavPerfilConsultas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consultas);

        autenticacao = FirebaseAuth.getInstance();
        bancoDados = FirebaseFirestore.getInstance();

        listaConsultas = findViewById(R.id.listaConsultas);
        textoListaVazia = findViewById(R.id.textoListaVazia);
        tituloListaConsultas = findViewById(R.id.tituloListaConsultas);

        botaoAdicionarConsulta = findViewById(R.id.botaoAdicionarConsulta);
        botaoVoltarConsultas = findViewById(R.id.botaoVoltarConsultas);

        botaoVoltarConsultas.setOnClickListener(v -> finish());

        // Botão Início do rodapé
        botaoNavInicioConsultas =
                findViewById(R.id.botaoNavInicioConsultas);

        botaoNavInicioConsultas.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ConsultasActivity.this,
                    InicioActivity.class
            );

            startActivity(intent);
            finish();
        });


        // Botão Perfil do rodapé
        botaoNavPerfilConsultas =
                findViewById(R.id.botaoNavPerfilConsultas);

        botaoNavPerfilConsultas.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ConsultasActivity.this,
                    PerfilActivity.class
            );

            startActivity(intent);
            finish();
        });

        botaoAdicionarConsulta.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ConsultasActivity.this,
                    AdicionarConsultaActivity.class
            );

            startActivity(intent);
        });
    }

    private void carregarConsultas() {

        if (autenticacao.getCurrentUser() == null) {
            Toast.makeText(this,
                    "Faça login para visualizar suas consultas.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String uid = autenticacao.getCurrentUser().getUid();

        bancoDados.collection("usuarios")
                .document(uid)
                .collection("consultas")
                .get()
                .addOnSuccessListener(resultado -> {

                    listaConsultas.removeAllViews();

                    int quantidade = resultado.size();

                    tituloListaConsultas.setText(
                            "Suas consultas (" + quantidade + ")"
                    );

                    if (quantidade == 0) {
                        textoListaVazia.setVisibility(TextView.VISIBLE);
                        return;
                    }

                    textoListaVazia.setVisibility(TextView.GONE);

                    for (QueryDocumentSnapshot documento : resultado) {

                        LinearLayout cartao = new LinearLayout(this);
                        cartao.setOrientation(LinearLayout.VERTICAL);
                        cartao.setPadding(24, 24, 24, 24);
                        cartao.setBackgroundColor(0xFFFFFFFF);

                        LinearLayout.LayoutParams parametros =
                                new LinearLayout.LayoutParams(
                                        LinearLayout.LayoutParams.MATCH_PARENT,
                                        LinearLayout.LayoutParams.WRAP_CONTENT
                                );

                        parametros.setMargins(0, 0, 0, 20);
                        cartao.setLayoutParams(parametros);

                        TextView nome = new TextView(this);
                        nome.setText(documento.getString("medico"));
                        nome.setTextSize(21);
                        nome.setTextColor(0xFFA83248);
                        nome.setTypeface(null, android.graphics.Typeface.BOLD);

                        TextView especialidade = new TextView(this);
                        especialidade.setText(
                                "Especialidade: " +
                                        documento.getString("especialidade")
                        );
                        especialidade.setTextSize(17);
                        especialidade.setTextColor(0xFF59413F);

                        TextView data = new TextView(this);
                        data.setText(
                                "Data: " + documento.getString("data")
                        );
                        data.setTextSize(17);
                        data.setTextColor(0xFF59413F);

                        TextView horario = new TextView(this);
                        horario.setText(
                                "Horário: " + documento.getString("horario")
                        );
                        horario.setTextSize(17);
                        horario.setTextColor(0xFF59413F);

                        TextView local = new TextView(this);
                        local.setText(
                                "Local: " + documento.getString("local")
                        );
                        local.setTextSize(17);
                        local.setTextColor(0xFF59413F);

                        cartao.addView(nome);
                        cartao.addView(especialidade);
                        cartao.addView(data);
                        cartao.addView(horario);
                        cartao.addView(local);

                        cartao.setOnClickListener(v -> {
                            Intent intent = new Intent(
                                    ConsultasActivity.this,
                                    DetalhesConsultaActivity.class
                            );

                            intent.putExtra("consultaId", documento.getId());
                            startActivity(intent);
                        });

                        listaConsultas.addView(cartao);
                    }
                })
                .addOnFailureListener(erro -> {
                    Toast.makeText(this,
                            "Erro ao carregar consultas: " + erro.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (listaConsultas != null) {
            carregarConsultas();
        }
    }
}