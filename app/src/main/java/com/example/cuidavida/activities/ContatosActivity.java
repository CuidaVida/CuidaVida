package com.example.cuidavida;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class ContatosActivity extends AppCompatActivity {

    private FirebaseAuth autenticacao;
    private FirebaseFirestore bancoDados;

    private LinearLayout listaContatos;
    private TextView textoListaVazia;
    private TextView tituloListaContatos;

    private Button botaoAdicionarContato;
    private Button botaoVoltarContatos;
    private Button botaoNavInicioContatos;
    private Button botaoNavPerfilContatos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contatos);

        autenticacao = FirebaseAuth.getInstance();
        bancoDados = FirebaseFirestore.getInstance();

        listaContatos = findViewById(R.id.listaContatos);
        textoListaVazia = findViewById(R.id.textoListaVaziaContatos);
        tituloListaContatos = findViewById(R.id.tituloListaContatos);

        botaoAdicionarContato = findViewById(R.id.botaoAdicionarContato);
        botaoVoltarContatos = findViewById(R.id.botaoVoltarContatos);

        botaoVoltarContatos.setOnClickListener(v -> finish());

        // Botão Início do rodapé
        botaoNavInicioContatos =
                findViewById(R.id.botaoNavInicioContatos);

        botaoNavInicioContatos.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ContatosActivity.this,
                    InicioActivity.class
            );

            startActivity(intent);
            finish();
        });


        // Botão Perfil do rodapé
        botaoNavPerfilContatos =
                findViewById(R.id.botaoNavPerfilContatos);

        botaoNavPerfilContatos.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ContatosActivity.this,
                    PerfilActivity.class
            );

            startActivity(intent);
            finish();
        });

        botaoAdicionarContato.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ContatosActivity.this,
                    AdicionarContatoActivity.class
            );

            startActivity(intent);
        });
    }

    private void carregarContatos() {

        if (autenticacao.getCurrentUser() == null) {
            Toast.makeText(this, "Faça login novamente.", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = autenticacao.getCurrentUser().getUid();

        bancoDados.collection("usuarios")
                .document(uid)
                .collection("contatos")
                .get()
                .addOnSuccessListener(resultado -> {

                    listaContatos.removeAllViews();

                    int quantidade = resultado.size();

                    tituloListaContatos.setText(
                            "Seus contatos (" + quantidade + ")"
                    );

                    if (quantidade == 0) {
                        textoListaVazia.setVisibility(TextView.VISIBLE);
                    } else {
                        textoListaVazia.setVisibility(TextView.GONE);
                    }

                    for (QueryDocumentSnapshot documento : resultado) {

                        String nome = documento.getString("nome");
                        String parentesco = documento.getString("parentesco");
                        String telefone = documento.getString("telefone");
                        String tipo = documento.getString("tipo");

                        LinearLayout cartao = new LinearLayout(this);
                        cartao.setOrientation(LinearLayout.VERTICAL);
                        cartao.setPadding(24, 20, 24, 20);
                        cartao.setBackgroundColor(0xFFFFFFFF);

                        LinearLayout.LayoutParams parametros =
                                new LinearLayout.LayoutParams(
                                        LinearLayout.LayoutParams.MATCH_PARENT,
                                        LinearLayout.LayoutParams.WRAP_CONTENT
                                );

                        parametros.setMargins(0, 0, 0, 20);
                        cartao.setLayoutParams(parametros);

                        TextView textoNome = new TextView(this);
                        textoNome.setText(nome != null ? nome : "Sem nome");
                        textoNome.setTextSize(21);
                        textoNome.setTextColor(0xFF59413F);
                        textoNome.setTypeface(null, android.graphics.Typeface.BOLD);

                        TextView textoParentesco = new TextView(this);
                        textoParentesco.setText(
                                "Parentesco: " +
                                        (parentesco != null ? parentesco : "Não informado")
                        );
                        textoParentesco.setTextSize(17);
                        textoParentesco.setTextColor(0xFF59413F);

                        TextView textoTelefone = new TextView(this);
                        textoTelefone.setText(
                                "Telefone: " +
                                        (telefone != null ? telefone : "Não informado")
                        );
                        textoTelefone.setTextSize(17);
                        textoTelefone.setTextColor(0xFF59413F);

                        TextView textoTipo = new TextView(this);
                        textoTipo.setText(
                                "Tipo: " + (tipo != null ? tipo : "Não informado")
                        );
                        textoTipo.setTextSize(17);
                        textoTipo.setTextColor(0xFF59413F);

                        cartao.addView(textoNome);
                        cartao.addView(textoParentesco);
                        cartao.addView(textoTelefone);
                        cartao.addView(textoTipo);

                        cartao.setOnClickListener(v -> {

                            Intent intent = new Intent(
                                    ContatosActivity.this,
                                    DetalhesContatoActivity.class
                            );

                            intent.putExtra("contatoId", documento.getId());

                            startActivity(intent);
                        });

                        listaContatos.addView(cartao);
                    }
                })
                .addOnFailureListener(erro -> {

                    Toast.makeText(
                            this,
                            "Erro ao carregar contatos: " + erro.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (listaContatos != null) {
            carregarContatos();
        }
    }
}