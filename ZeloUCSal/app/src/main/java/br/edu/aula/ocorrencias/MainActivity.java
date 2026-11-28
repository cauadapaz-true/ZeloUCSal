package br.edu.aula.ocorrencias;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private OcorrenciaAdapter adapter;
    private TextView txtTitulo;
    private final List<Ocorrencia> listaOcorrencias = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom);
            return insets;
        });

        db = new DatabaseHelper(this);

        txtTitulo = findViewById(R.id.txtTitulo);
        ListView listView = findViewById(R.id.listaOcorrencias);
        TextView txtVazio = findViewById(R.id.txtVazio);
        Button btnNova = findViewById(R.id.btnNova);

        adapter = new OcorrenciaAdapter(this, listaOcorrencias);
        listView.setAdapter(adapter);
        listView.setEmptyView(txtVazio);

        btnNova.setOnClickListener(v ->
                startActivity(new Intent(this, CadastroActivity.class)));

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, CadastroActivity.class);
            intent.putExtra(CadastroActivity.EXTRA_ID, listaOcorrencias.get(position).getId());
            startActivity(intent);
        });

        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            mostrarOpcoes(listaOcorrencias.get(position));
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarLista();
    }

    private void carregarLista() {
        listaOcorrencias.clear();
        listaOcorrencias.addAll(db.listarTodas());
        adapter.notifyDataSetChanged();
        txtTitulo.setText(getString(R.string.titulo_lista) + " (" + listaOcorrencias.size() + ")");
    }

    private void mostrarOpcoes(Ocorrencia ocorrencia) {
        String[] opcoes = {getString(R.string.opcao_status), getString(R.string.opcao_excluir)};
        new AlertDialog.Builder(this)
                .setTitle(R.string.opcoes_titulo)
                .setItems(opcoes, (dialogo, qual) -> {
                    if (qual == 0) {
                        alterarStatus(ocorrencia);
                    } else {
                        confirmarExclusao(ocorrencia);
                    }
                })
                .show();
    }

    private void alterarStatus(Ocorrencia ocorrencia) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.status_titulo)
                .setItems(Ocorrencia.STATUS, (dialogo, qual) -> {
                    db.atualizarStatus(ocorrencia.getId(), Ocorrencia.STATUS[qual]);
                    carregarLista();
                })
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }

    private void confirmarExclusao(Ocorrencia ocorrencia) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.excluir_titulo)
                .setMessage(R.string.excluir_msg)
                .setPositiveButton(R.string.opcao_excluir, (dialogo, botao) -> {
                    db.excluir(ocorrencia.getId());
                    if (ocorrencia.temFoto()) {
                        File foto = new File(ocorrencia.getCaminhoFoto());
                        if (foto.exists()) foto.delete();
                    }
                    carregarLista();
                })
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }
}
