package br.edu.aula.ocorrencias;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String NOME_BANCO = "ocorrencias.db";
    private static final int VERSAO_BANCO = 1;

    public static final String TABELA = "ocorrencias";
    public static final String COL_ID = "id";
    public static final String COL_TITULO = "titulo";
    public static final String COL_CATEGORIA = "categoria";
    public static final String COL_DESCRICAO = "descricao";
    public static final String COL_LOCALIZACAO = "localizacao";
    public static final String COL_CEP = "cep";
    public static final String COL_ENDERECO = "endereco";
    public static final String COL_FOTO = "caminho_foto";
    public static final String COL_STATUS = "status";
    public static final String COL_DATA = "data_criacao";

    private static final String SQL_CRIAR_TABELA =
            "CREATE TABLE " + TABELA + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_TITULO + " TEXT NOT NULL, " +
                    COL_CATEGORIA + " TEXT NOT NULL, " +
                    COL_DESCRICAO + " TEXT, " +
                    COL_LOCALIZACAO + " TEXT NOT NULL, " +
                    COL_CEP + " TEXT, " +
                    COL_ENDERECO + " TEXT, " +
                    COL_FOTO + " TEXT, " +
                    COL_STATUS + " TEXT NOT NULL, " +
                    COL_DATA + " TEXT NOT NULL)";

    public DatabaseHelper(Context context) {
        super(context, NOME_BANCO, null, VERSAO_BANCO);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CRIAR_TABELA);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int versaoAntiga, int versaoNova) {
        db.execSQL("DROP TABLE IF EXISTS " + TABELA);
        onCreate(db);
    }

    private ContentValues paraValores(Ocorrencia o) {
        ContentValues valores = new ContentValues();
        valores.put(COL_TITULO, o.getTitulo());
        valores.put(COL_CATEGORIA, o.getCategoria());
        valores.put(COL_DESCRICAO, o.getDescricao());
        valores.put(COL_LOCALIZACAO, o.getLocalizacao());
        valores.put(COL_CEP, o.getCep());
        valores.put(COL_ENDERECO, o.getEndereco());
        valores.put(COL_FOTO, o.getCaminhoFoto());
        valores.put(COL_STATUS, o.getStatus());
        valores.put(COL_DATA, o.getDataCriacao());
        return valores;
    }

    private Ocorrencia deCursor(Cursor c) {
        return new Ocorrencia(
                c.getLong(c.getColumnIndexOrThrow(COL_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_TITULO)),
                c.getString(c.getColumnIndexOrThrow(COL_CATEGORIA)),
                c.getString(c.getColumnIndexOrThrow(COL_DESCRICAO)),
                c.getString(c.getColumnIndexOrThrow(COL_LOCALIZACAO)),
                c.getString(c.getColumnIndexOrThrow(COL_CEP)),
                c.getString(c.getColumnIndexOrThrow(COL_ENDERECO)),
                c.getString(c.getColumnIndexOrThrow(COL_FOTO)),
                c.getString(c.getColumnIndexOrThrow(COL_STATUS)),
                c.getString(c.getColumnIndexOrThrow(COL_DATA)));
    }

    public long inserir(Ocorrencia ocorrencia) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABELA, null, paraValores(ocorrencia));
    }

    public List<Ocorrencia> listarTodas() {
        List<Ocorrencia> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABELA, null, null, null, null, null, COL_ID + " DESC");
        try {
            while (cursor.moveToNext()) {
                lista.add(deCursor(cursor));
            }
        } finally {
            cursor.close();
        }
        return lista;
    }

    public Ocorrencia buscarPorId(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABELA, null, COL_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        try {
            if (cursor.moveToFirst()) {
                return deCursor(cursor);
            }
        } finally {
            cursor.close();
        }
        return null;
    }

    public int atualizar(Ocorrencia ocorrencia) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update(TABELA, paraValores(ocorrencia), COL_ID + " = ?",
                new String[]{String.valueOf(ocorrencia.getId())});
    }

    public int atualizarStatus(long id, String novoStatus) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put(COL_STATUS, novoStatus);
        return db.update(TABELA, valores, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public int excluir(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABELA, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }
}
