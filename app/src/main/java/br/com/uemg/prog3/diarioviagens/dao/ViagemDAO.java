package br.com.uemg.prog3.diarioviagens.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import br.com.uemg.prog3.diarioviagens.model.Viagem;

public class ViagemDAO {

    private final DBHelper dbHelper;

    public ViagemDAO(Context context) {
        this.dbHelper = new DBHelper(context);
    }

    public long inserir(Viagem viagem) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DBHelper.COL_TITULO, viagem.getTitulo());
        values.put(DBHelper.COL_DATA, viagem.getData());
        values.put(DBHelper.COL_OBSERVACOES, viagem.getObservacoes());
        values.put(DBHelper.COL_FOTO_PATH, viagem.getFotoPath());
        values.put(DBHelper.COL_LATITUDE, viagem.getLatitude());
        values.put(DBHelper.COL_LONGITUDE, viagem.getLongitude());

        long id = db.insert(DBHelper.TABLE_VIAGENS, null, values);
        db.close();
        return id;
    }

    public int atualizar(Viagem viagem) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DBHelper.COL_TITULO, viagem.getTitulo());
        values.put(DBHelper.COL_DATA, viagem.getData());
        values.put(DBHelper.COL_OBSERVACOES, viagem.getObservacoes());
        values.put(DBHelper.COL_FOTO_PATH, viagem.getFotoPath());
        values.put(DBHelper.COL_LATITUDE, viagem.getLatitude());
        values.put(DBHelper.COL_LONGITUDE, viagem.getLongitude());

        int linhasAfetadas = db.update(
                DBHelper.TABLE_VIAGENS,
                values,
                DBHelper.COL_ID + " = ?",
                new String[]{String.valueOf(viagem.getId())}
        );
        db.close();
        return linhasAfetadas;
    }

    public int excluir(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int linhasAfetadas = db.delete(
                DBHelper.TABLE_VIAGENS,
                DBHelper.COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
        db.close();
        return linhasAfetadas;
    }

    public List<Viagem> listarTodos() {
        List<Viagem> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                DBHelper.TABLE_VIAGENS,
                null,
                null,
                null,
                null,
                null,
                DBHelper.COL_ID + " DESC"
        );

        if (cursor.moveToFirst()) {
            do {
                Viagem v = new Viagem();
                v.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DBHelper.COL_ID)));
                v.setTitulo(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_TITULO)));
                v.setData(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_DATA)));
                v.setObservacoes(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_OBSERVACOES)));
                v.setFotoPath(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_FOTO_PATH)));
                v.setLatitude(cursor.getDouble(cursor.getColumnIndexOrThrow(DBHelper.COL_LATITUDE)));
                v.setLongitude(cursor.getDouble(cursor.getColumnIndexOrThrow(DBHelper.COL_LONGITUDE)));
                lista.add(v);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return lista;
    }
}