package com.example.skyskync_mobile.modelo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import java.util.ArrayList;

public class BilheteDBHelper extends SQLiteOpenHelper {

    // nome da base de dados
    private static final String BD_NAME = "bdskysync";
    // nome da tabela
    private static final String TABLE_BILHETES = "bilhetes";
    // nomes dos campos da tabela
    private static final String ID = "id", PRECO_TOTAL = "preco_total", CHECK_IN = "check_in",
            ORIGEM = "origem", DESTINO = "destino", NUMERO_VOO = "numero_voo",
            NUMERO_BILHETE = "numero_bilhete", DATA_PARTIDA = "data_partida",
            PORTA = "porta", ESTADO = "estado",
    // a mala do bilhete (cada bilhete tem uma mala)
    TIPO_BAGAGEM = "tipo_bagagem", PESO_BAGAGEM = "peso_bagagem", PRECO_BAGAGEM = "preco_bagagem";

    private final SQLiteDatabase db;

    public BilheteDBHelper(@Nullable Context context) {
        super(context, BD_NAME, null, 1);
        db = getWritableDatabase();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // criar a estrutura da bd => tabela bilhetes
        // o id NÃO é AUTOINCREMENT: é o id que vem da API
        String createTableBilhetes = "CREATE TABLE " + TABLE_BILHETES + "("
                + ID + " INTEGER PRIMARY KEY, "
                + PRECO_TOTAL + " REAL NOT NULL, "
                + CHECK_IN + " INTEGER NOT NULL, "      // 0 ou 1 (o SQLite não tem boolean)
                + ORIGEM + " TEXT, "
                + DESTINO + " TEXT, "
                + NUMERO_VOO + " TEXT, "
                + NUMERO_BILHETE + " TEXT NOT NULL, "
                + DATA_PARTIDA + " TEXT, "
                + PORTA + " TEXT, "                     // pode ser null (voo sem porta)
                + ESTADO + " TEXT NOT NULL, "
                + TIPO_BAGAGEM + " TEXT, "              // null se o bilhete não tiver mala
                + PESO_BAGAGEM + " REAL, "
                + PRECO_BAGAGEM + " REAL);";
        db.execSQL(createTableBilhetes);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // atualizar a bd => apagar e recriar
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILHETES);
        onCreate(db);
    }

    //region CRUD
    public Bilhete adicionarBilheteBD(Bilhete b) {
        ContentValues values = new ContentValues();
        values.put(ID, b.getId());
        values.put(PRECO_TOTAL, b.getPreco());
        values.put(CHECK_IN, b.isCheck_in() ? 1 : 0);   // boolean → 1 ou 0
        values.put(ORIGEM, b.getAeroportoOrigem());
        values.put(DESTINO, b.getAeroportoDestino());
        values.put(NUMERO_VOO, b.getNumero_voo());
        values.put(NUMERO_BILHETE, b.getNumero_bilhete());
        values.put(DATA_PARTIDA, b.getData_partida());
        values.put(PORTA, b.getPorta_embarque());
        values.put(ESTADO, b.getEstado());

        // a mala: se o bilhete tiver, guarda a primeira
        if (!b.getBagagens().isEmpty()) {
            Bagagem bagagem = b.getBagagens().get(0);
            values.put(TIPO_BAGAGEM, bagagem.getTipo());
            values.put(PESO_BAGAGEM, bagagem.getPeso());
            values.put(PRECO_BAGAGEM, bagagem.getPreco());
        }

        // caso tenha havido erro, devolve -1
        long id = db.insert(TABLE_BILHETES, null, values);

        if (id > -1)
            return b;
        return null;
    }

    public boolean editarBilheteBD(Bilhete b) {
        ContentValues values = new ContentValues();
        values.put(CHECK_IN, b.isCheck_in() ? 1 : 0);
        values.put(ESTADO, b.getEstado());

        //update devolve o nº de linhas atualizadas => int
        int numLinhas = db.update(TABLE_BILHETES, values, ID + "=?", new String[]{b.getId() + ""});
        return numLinhas > 0;
    }

    public void removerTodosBilhetesBD() {
        db.delete(TABLE_BILHETES, null, null);
    }

    public ArrayList<Bilhete> getTodosBilhetesBD() {
        ArrayList<Bilhete> bilhetes = new ArrayList<>();
        // as 10 primeiras TÊM DE SER NA ORDEM DO CONSTRUTOR do Bilhete =>
        // id, preco_total, check_in, origem, destino, numero_voo, numero_bilhete, data_partida, porta, estado
        // e depois as 3 da mala
        Cursor cursor = db.query(TABLE_BILHETES,
                new String[]{ID, PRECO_TOTAL, CHECK_IN, ORIGEM, DESTINO, NUMERO_VOO,
                        NUMERO_BILHETE, DATA_PARTIDA, PORTA, ESTADO,
                        TIPO_BAGAGEM, PESO_BAGAGEM, PRECO_BAGAGEM},
                null, null, null, null, null);

        // o Cursor serve para ler o objeto da base de dados
        if (cursor.moveToFirst()) {
            do {
                Bilhete bilheteAux = new Bilhete(
                        cursor.getInt(0),           // id
                        cursor.getDouble(1),        // preco_total
                        cursor.getInt(2) == 1,      // check_in: 1 → true
                        cursor.getString(3),        // origem
                        cursor.getString(4),        // destino
                        cursor.getString(5),        // numero_voo
                        cursor.getString(6),        // numero_bilhete
                        cursor.getString(7),        // data_partida
                        cursor.getString(8),        // porta
                        cursor.getString(9));       // estado

                // se tiver mala guardada, volta a criar o objeto Bagagem
                if (!cursor.isNull(10)) {
                    Bagagem bagagem = new Bagagem(0, bilheteAux.getId(), 0,
                            cursor.getString(10),   // tipo
                            cursor.getDouble(11),   // peso
                            cursor.getDouble(12));  // preco
                    bilheteAux.getBagagens().add(bagagem);
                }

                bilhetes.add(bilheteAux);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return bilhetes;
    }

    /*OBS: como visualizar a BD
     se for no emulador - View -> Tool Window -> App Inspection (Database Inspector)
     */
    //endregion
}