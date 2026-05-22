package com.example.ac2_ana_e_isa;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PainelFilmes extends AppCompatActivity {

    private FirebaseFirestore db;
    private EditText nome, anoLancamento, notaPessoal;
    private Spinner tipo, genero, filtroTipo, ordenar;
    private CheckBox jaAssistiu;
    private Button salvar, filtrar;
    private RecyclerView recyclerFilmes;
    private List<Filme> listaFilmes = new ArrayList<>();
    private FilmeAdapter adapter;
    private Filme filmeEditando = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_painel_filmes);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();

        nome = findViewById(R.id.Nome);

        tipo = findViewById(R.id.Tipo);
        ArrayAdapter<CharSequence> adapterTipo = ArrayAdapter.createFromResource(this, R.array.tipo, android.R.layout.simple_spinner_item);
        tipo.setAdapter(adapterTipo);

        genero = findViewById(R.id.Genero);
        ArrayAdapter<CharSequence> adapterGenero = ArrayAdapter.createFromResource(this, R.array.genero, android.R.layout.simple_spinner_item);
        genero.setAdapter(adapterGenero);

        anoLancamento = findViewById(R.id.Ano_lancamento);
        notaPessoal = findViewById(R.id.Nota_pessoal);
        jaAssistiu = findViewById(R.id.Ja_assistiu);
        salvar = findViewById(R.id.Salvar);

        filtroTipo = findViewById(R.id.Filtro_tipo);
        ArrayAdapter<CharSequence> adapterFiltroTipo = ArrayAdapter.createFromResource(this, R.array.filtroTipo, android.R.layout.simple_spinner_item);
        filtroTipo.setAdapter(adapterFiltroTipo);

        ordenar = findViewById(R.id.Ordenar);
        ArrayAdapter<CharSequence> adapterOrdenar = ArrayAdapter.createFromResource(this, R.array.ordenar, android.R.layout.simple_spinner_item);
        ordenar.setAdapter(adapterOrdenar);

        filtrar = findViewById(R.id.Filtrar);
        filtrar.setOnClickListener(v -> carregarFilmes());


        recyclerFilmes = findViewById(R.id.recyclerFilmes);
        recyclerFilmes.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FilmeAdapter(listaFilmes);
        recyclerFilmes.setAdapter(adapter);
        findViewById(R.id.Salvar).setOnClickListener(v -> salvarFilme());
        carregarFilmes();
    }

    private void carregarFilmes() {

        String filtroSelecionado = filtroTipo.getSelectedItem().toString();
        String ordenarSelecionado = ordenar.getSelectedItem().toString();
        String ordenarConsulta;

        if(ordenarSelecionado.equals("Nota Pessoal")) {
            ordenarConsulta = "notaPessoal";
        } else {
            ordenarConsulta = "anoLancamento";
        }


        if(filtroSelecionado.equals("Todos")) {
            db.collection("filmes")
                    .get()
                    .addOnSuccessListener(query -> {
                        listaFilmes.clear();
                        for(QueryDocumentSnapshot doc: query) {
                            Filme f = doc.toObject(Filme.class);
                            f.setId(doc.getId());
                            listaFilmes.add(f);
                        }

                        if (ordenarSelecionado.equals("Nota Pessoal")) {
                            Collections.sort(listaFilmes, (f1, f2) ->
                                    f2.getNotaPessoal() - f1.getNotaPessoal());
                        } else {
                            Collections.sort(listaFilmes, (f1, f2) ->
                                    f2.getAnoLancamento() - f1.getAnoLancamento());
                        }
                        adapter.notifyDataSetChanged();
                    });
        } else {
            db.collection("filmes")
                    .whereEqualTo("tipo", filtroSelecionado)
                    .get()
                    .addOnSuccessListener(query -> {
                        listaFilmes.clear();
                        for(QueryDocumentSnapshot doc: query) {
                            Filme f = doc.toObject(Filme.class);
                            f.setId(doc.getId());
                            listaFilmes.add(f);
                        }

                        if (ordenarSelecionado.equals("Nota Pessoal")) {
                            Collections.sort(listaFilmes, (f1, f2) ->
                                    f2.getNotaPessoal() - f1.getNotaPessoal());
                        } else {
                            Collections.sort(listaFilmes, (f1, f2) ->
                                    f2.getAnoLancamento() - f1.getAnoLancamento());
                        }
                        adapter.notifyDataSetChanged();
                    });
        }

        adapter.setOnItemClickListener(filme -> {
            nome.setText(filme.getNome());
            tipo.setSelection(((ArrayAdapter) tipo.getAdapter()).getPosition(filme.getTipo()));
            genero.setSelection(((ArrayAdapter) genero.getAdapter()).getPosition(filme.getGenero()));
            anoLancamento.setText(String.valueOf(filme.getAnoLancamento()));
            notaPessoal.setText(String.valueOf(filme.getNotaPessoal()));
            jaAssistiu.setChecked(filme.getJaAssistiu());

            filmeEditando = filme;

            salvar.setText("Atualizar Filme");


            filmeEditando = filme;
            ((Button) findViewById(R.id.Salvar)).setText("Atualizar Filme");
        });
    }

    private void limparCampos() {
        nome.setText("");
        tipo.setSelection(0);
        genero.setSelection(0);
        anoLancamento.setText("");
        notaPessoal.setText("");
        jaAssistiu.setChecked(false);

        filmeEditando = null;

        salvar.setText("Salvar Filme");

        filmeEditando = null;
        ((Button) findViewById(R.id.Salvar)).setText("Salvar Filme");
    }

    private void salvarFilme() {
        String nomeFilme = nome.getText().toString();
        String tipoFilme = tipo.getSelectedItem().toString();
        String generoFilme = genero.getSelectedItem().toString();
        String anoTexto = anoLancamento.getText().toString();
        String notaTexto = notaPessoal.getText().toString();
        if(nomeFilme.isEmpty() || anoTexto.isEmpty() || notaTexto.isEmpty()) {
            Toast.makeText(this,
                    "Preencha todos os campos",
                    Toast.LENGTH_LONG).show();
            return;
        }

        int ano = Integer.parseInt(anoTexto);
        int nota = Integer.parseInt(notaTexto);
        boolean assistiu = jaAssistiu.isChecked();

        if(filmeEditando == null) {
            Filme filme = new Filme(null, nomeFilme, tipoFilme, generoFilme, ano, nota, assistiu);
            db.collection("filmes")
                    .add(filme)
                    .addOnSuccessListener(doc -> {
                        filme.setId(doc.getId());
                        Toast.makeText(this, "Filme salvo!", Toast.LENGTH_LONG).show();
                        limparCampos();
                        carregarFilmes();
                    });
        }else{
            filmeEditando.setNome(nomeFilme);
            filmeEditando.setTipo(tipoFilme);
            filmeEditando.setGenero(generoFilme);
            filmeEditando.setAnoLancamento(ano);
            filmeEditando.setNotaPessoal(nota);
            filmeEditando.setJaAssistiu(assistiu);

            db.collection("filmes")
                    .document(filmeEditando.getId())
                    .set(filmeEditando)
                    .addOnSuccessListener(aVoid -> {Toast.makeText(this, "Filme atualizado!", Toast.LENGTH_LONG).show();
                        limparCampos();
                        carregarFilmes();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Erro ao atualizar filme", Toast.LENGTH_LONG).show();
                    });
        }
    }
}