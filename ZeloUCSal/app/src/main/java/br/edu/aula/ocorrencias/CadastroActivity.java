package br.edu.aula.ocorrencias;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONException;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CadastroActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "ocorrencia_id";

    private static final String ESTADO_ARQUIVO = "arquivoAtual";
    private static final String ESTADO_FOTO = "caminhoFoto";
    private static final String ESTADO_ORIGINAL = "caminhoOriginal";

    private TextView txtTituloTela;
    private EditText edtTitulo;
    private EditText edtLocalizacao;
    private EditText edtDescricao;
    private EditText edtCep;
    private EditText edtEndereco;
    private Spinner spnCategoria;
    private Spinner spnStatus;
    private LinearLayout layoutStatus;
    private Button btnFoto;
    private Button btnBuscarCep;
    private ImageView imgFoto;
    private ProgressBar progressoCep;

    private DatabaseHelper db;
    private Ocorrencia ocorrenciaAtual;
    private boolean editando;
    private boolean salvou;

    private File arquivoAtual;
    private String caminhoFoto;
    private String caminhoOriginal;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handlerTela = new Handler(Looper.getMainLooper());

    private final ActivityResultLauncher<String> pedirPermissaoLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedida -> {
                if (concedida) {
                    abrirCamera();
                } else if (!shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
                    mostrarDialogoConfiguracoes();
                } else {
                    Toast.makeText(this, R.string.msg_sem_permissao, Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<Uri> tirarFotoLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(),
                    sucesso -> tratarResultadoCaptura(Boolean.TRUE.equals(sucesso)));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_cadastro);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.ime());
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom);
            return insets;
        });

        db = new DatabaseHelper(this);

        txtTituloTela = findViewById(R.id.txtTituloTela);
        edtTitulo = findViewById(R.id.edtTitulo);
        edtLocalizacao = findViewById(R.id.edtLocalizacao);
        edtDescricao = findViewById(R.id.edtDescricao);
        edtCep = findViewById(R.id.edtCep);
        edtEndereco = findViewById(R.id.edtEndereco);
        spnCategoria = findViewById(R.id.spnCategoria);
        spnStatus = findViewById(R.id.spnStatus);
        layoutStatus = findViewById(R.id.layoutStatus);
        btnFoto = findViewById(R.id.btnFoto);
        btnBuscarCep = findViewById(R.id.btnBuscarCep);
        imgFoto = findViewById(R.id.imgFoto);
        progressoCep = findViewById(R.id.progressoCep);
        Button btnSalvar = findViewById(R.id.btnSalvar);
        Button btnCancelar = findViewById(R.id.btnCancelar);

        configurarSpinner(spnCategoria, Ocorrencia.CATEGORIAS);
        configurarSpinner(spnStatus, Ocorrencia.STATUS);

        long id = getIntent().getLongExtra(EXTRA_ID, -1);
        editando = id != -1;
        if (editando) {
            ocorrenciaAtual = db.buscarPorId(id);
            if (ocorrenciaAtual == null) {
                Toast.makeText(this, R.string.msg_nao_encontrada, Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            txtTituloTela.setText(R.string.titulo_edicao);
            layoutStatus.setVisibility(View.VISIBLE);
            caminhoOriginal = ocorrenciaAtual.getCaminhoFoto();
        }

        if (savedInstanceState != null) {
            String arquivo = savedInstanceState.getString(ESTADO_ARQUIVO);
            if (arquivo != null) arquivoAtual = new File(arquivo);
            caminhoFoto = savedInstanceState.getString(ESTADO_FOTO);
            caminhoOriginal = savedInstanceState.getString(ESTADO_ORIGINAL);
        } else if (editando) {
            preencherCampos();
        }
        mostrarFoto();

        btnBuscarCep.setOnClickListener(v -> buscarCep());
        btnFoto.setOnClickListener(v -> verificarPermissao());
        imgFoto.setOnClickListener(v -> abrirFotoNoVisualizador());
        btnSalvar.setOnClickListener(v -> salvar());
        btnCancelar.setOnClickListener(v -> finish());
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (arquivoAtual != null) {
            outState.putString(ESTADO_ARQUIVO, arquivoAtual.getAbsolutePath());
        }
        outState.putString(ESTADO_FOTO, caminhoFoto);
        outState.putString(ESTADO_ORIGINAL, caminhoOriginal);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
        if (isFinishing() && !salvou) {
            descartarFotoNova();
        }
    }

    private void configurarSpinner(Spinner spinner, String[] opcoes) {
        ArrayAdapter<String> adapterSpinner = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, opcoes);
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapterSpinner);
    }

    private int posicao(String[] valores, String valor) {
        for (int i = 0; i < valores.length; i++) {
            if (valores[i].equals(valor)) return i;
        }
        return 0;
    }

    private void preencherCampos() {
        edtTitulo.setText(ocorrenciaAtual.getTitulo());
        edtLocalizacao.setText(ocorrenciaAtual.getLocalizacao());
        edtDescricao.setText(ocorrenciaAtual.getDescricao());
        edtCep.setText(ocorrenciaAtual.getCep());
        edtEndereco.setText(ocorrenciaAtual.getEndereco());
        spnCategoria.setSelection(posicao(Ocorrencia.CATEGORIAS, ocorrenciaAtual.getCategoria()));
        spnStatus.setSelection(posicao(Ocorrencia.STATUS, ocorrenciaAtual.getStatus()));
        caminhoFoto = ocorrenciaAtual.getCaminhoFoto();
    }

    private String somenteDigitos(EditText campo) {
        return campo.getText().toString().replaceAll("[^0-9]", "");
    }

    private void salvar() {
        String titulo = edtTitulo.getText().toString().trim();
        String localizacao = edtLocalizacao.getText().toString().trim();
        String descricao = edtDescricao.getText().toString().trim();
        String categoria = (String) spnCategoria.getSelectedItem();
        String cep = somenteDigitos(edtCep);
        String endereco = edtEndereco.getText().toString().trim();

        if (titulo.length() < 3) {
            edtTitulo.setError(getString(R.string.erro_titulo));
            edtTitulo.requestFocus();
            return;
        }
        if (localizacao.isEmpty()) {
            edtLocalizacao.setError(getString(R.string.erro_localizacao));
            edtLocalizacao.requestFocus();
            return;
        }
        if (!cep.isEmpty() && cep.length() != 8) {
            edtCep.setError(getString(R.string.erro_cep));
            edtCep.requestFocus();
            return;
        }

        String cepFinal = cep.isEmpty() ? null : cep;
        String enderecoFinal = endereco.isEmpty() ? null : endereco;

        boolean sucesso;
        if (editando) {
            String status = (String) spnStatus.getSelectedItem();
            Ocorrencia atualizada = new Ocorrencia(ocorrenciaAtual.getId(), titulo, categoria,
                    descricao, localizacao, cepFinal, enderecoFinal, caminhoFoto, status,
                    ocorrenciaAtual.getDataCriacao());
            sucesso = db.atualizar(atualizada) > 0;
        } else {
            String data = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                    .format(new Date());
            Ocorrencia nova = new Ocorrencia(titulo, categoria, descricao, localizacao,
                    cepFinal, enderecoFinal, caminhoFoto, Ocorrencia.STATUS_ABERTA, data);
            sucesso = db.inserir(nova) != -1;
        }

        if (!sucesso) {
            Toast.makeText(this, R.string.msg_erro_salvar, Toast.LENGTH_LONG).show();
            return;
        }

        if (caminhoOriginal != null && !caminhoOriginal.equals(caminhoFoto)) {
            File antiga = new File(caminhoOriginal);
            if (antiga.exists()) antiga.delete();
        }

        salvou = true;
        Toast.makeText(this, editando ? R.string.msg_atualizada : R.string.msg_salva,
                Toast.LENGTH_SHORT).show();
        finish();
    }

    private void buscarCep() {
        String cep = somenteDigitos(edtCep);
        if (cep.length() != 8) {
            edtCep.setError(getString(R.string.erro_cep));
            edtCep.requestFocus();
            return;
        }

        mostrarCarregando(true);
        executor.execute(() -> {
            Endereco endereco = null;
            String erro = null;
            try {
                endereco = ViaCepService.buscarEndereco(cep);
            } catch (ViaCepService.CepException e) {
                erro = e.getMessage();
            } catch (IOException e) {
                erro = getString(R.string.erro_conexao);
            } catch (JSONException e) {
                erro = getString(R.string.erro_resposta);
            }

            Endereco resultado = endereco;
            String mensagemErro = erro;
            handlerTela.post(() -> {
                if (isFinishing() || isDestroyed()) return;
                mostrarCarregando(false);
                if (resultado != null) {
                    edtEndereco.setText(resultado.resumo());
                } else {
                    Toast.makeText(this, mensagemErro, Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private void mostrarCarregando(boolean carregando) {
        progressoCep.setVisibility(carregando ? View.VISIBLE : View.GONE);
        btnBuscarCep.setEnabled(!carregando);
    }

    private boolean temPermissao() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void verificarPermissao() {
        if (temPermissao()) {
            abrirCamera();
        } else if (shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
            mostrarExplicacao();
        } else {
            pedirPermissaoLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void mostrarExplicacao() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.explicacao_titulo)
                .setMessage(R.string.explicacao_msg)
                .setPositiveButton(R.string.continuar, (dialogo, botao) ->
                        pedirPermissaoLauncher.launch(Manifest.permission.CAMERA))
                .setNegativeButton(R.string.agora_nao, null)
                .show();
    }

    private void mostrarDialogoConfiguracoes() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.negada_titulo)
                .setMessage(R.string.negada_msg)
                .setPositiveButton(R.string.abrir_configuracoes, (dialogo, botao) -> {
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    intent.setData(Uri.fromParts("package", getPackageName(), null));
                    startActivity(intent);
                })
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }

    private void abrirCamera() {
        File pasta = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (pasta == null) {
            Toast.makeText(this, R.string.msg_sem_pasta, Toast.LENGTH_LONG).show();
            return;
        }
        String carimbo = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                .format(new Date());
        arquivoAtual = new File(pasta, "OCORRENCIA_" + carimbo + ".jpg");
        try {
            tirarFotoLauncher.launch(obterUri(arquivoAtual));
        } catch (ActivityNotFoundException e) {
            arquivoAtual = null;
            Toast.makeText(this, R.string.msg_sem_camera, Toast.LENGTH_LONG).show();
        }
    }

    private Uri obterUri(File arquivo) {
        return FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", arquivo);
    }

    private void tratarResultadoCaptura(boolean sucesso) {
        if (arquivoAtual == null) return;

        if (sucesso && arquivoAtual.exists() && arquivoAtual.length() > 0) {
            descartarFotoNova();
            caminhoFoto = arquivoAtual.getAbsolutePath();
            mostrarFoto();
        } else {
            if (arquivoAtual.exists()) arquivoAtual.delete();
            Toast.makeText(this, R.string.msg_captura_cancelada, Toast.LENGTH_SHORT).show();
        }
        arquivoAtual = null;
    }

    private void descartarFotoNova() {
        if (caminhoFoto != null && !caminhoFoto.equals(caminhoOriginal)) {
            File arquivo = new File(caminhoFoto);
            if (arquivo.exists()) arquivo.delete();
        }
    }

    private void mostrarFoto() {
        Bitmap bitmap = null;
        if (caminhoFoto != null) {
            bitmap = ImagemUtil.carregar(caminhoFoto, 800);
        }
        if (bitmap != null) {
            imgFoto.setImageBitmap(bitmap);
            imgFoto.setVisibility(View.VISIBLE);
            btnFoto.setText(R.string.tirar_outra_foto);
        } else {
            imgFoto.setVisibility(View.GONE);
            btnFoto.setText(R.string.tirar_foto);
        }
    }

    private void abrirFotoNoVisualizador() {
        if (caminhoFoto == null) return;
        File arquivo = new File(caminhoFoto);
        if (!arquivo.exists()) return;

        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(obterUri(arquivo), "image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.msg_sem_visualizador, Toast.LENGTH_SHORT).show();
        }
    }
}
