package com.example.skyskync_mobile.modelo;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class BilheteDBHelper extends SQLiteOpenHelper {


    //final para constante
    //nome da base de dados
    private static final String DB_NAME="dbBilhetes";
    //nome da tabela
    private static final String TABLE_BILHETES="bilhetes";
    //nomes dos campos da tabela
    private static final String ID = "id", DESTINO = "destino", CHEGADA = "chegada",
            NUMERO = "numero", ESTADO = "estado", DATA_VOO = "data_voo",
            HORA_VOO = "hora_voo", PORTA = "porta";

    //objeto para aceder à base de dados
    private final SQLiteDatabase db;
    public BilheteDBHelper(@Nullable Context context) {
        super(context, DB_NAME, null, 1);
        db = getWritableDatabase();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        //criar a estrutura da base de dados => uma tabela por entidade que queremos guardar no telemóvel
        String createTable = "CREATE TABLE " + TABLE_BILHETES + "("
                + ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + DESTINO + " TEXT NOT NULL, "
                + CHEGADA + " TEXT NOT NULL, "
                + NUMERO + " TEXT NOT NULL, "
                + ESTADO + " TEXT NOT NULL, "
                + DATA_VOO + " DATETIME NOT NULL, "
                + HORA_VOO + " DATETIME NOT NULL, "
                + PORTA + " TEXT);";   // sem NOT NULL: há voos sem porta atribuída (porta = null)
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        //atualizar a base de dados => para atualizar: primeiro apagar e depois recriar
        String delTableBilhetes="DROP TABLE IF EXISTS "+TABLE_BILHETES;
        db.execSQL(delTableBilhetes);
        onCreate(db);
    }


}
