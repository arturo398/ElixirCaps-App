package com.art.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.art.elixircaps.CarritoItem;
import com.art.elixircaps.Product;
import com.art.elixircaps.R;

import java.util.ArrayList;


public class DBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "Elixir-Database.db";
    private static final int DATABASE_VERSION = 2;
    private static final String TABLE_PRODUCTS = "productos";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE usuarios(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "email TEXT NOT NULL," +
                "password TEXT NOT NULL" +
                ");");
        db.execSQL("INSERT INTO usuarios (email, password) VALUES ('admin@mail.com', '1234');");

        //Tabla productos
        db.execSQL("CREATE TABLE " + TABLE_PRODUCTS + "(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nombre TEXT NOT NULL," +
                "descripcion TEXT," +
                "precio TEXT NOT NULL," +
                "imagen INTEGER," +
                "categoria TEXT" +
                ");");

        insertarProducto(db, "Negroni (10 caps)", "$15.000", R.mipmap.negroni, "clasico");
        insertarProducto(db, "Gin Tonic (10 caps)", "$15.000", R.mipmap.gin_tonic, "clasico");
        insertarProducto(db, "Mojito (10 caps)", "$15.000", R.mipmap.mojito, "clasico");
        insertarProducto(db, "Golden Mule (10 caps)", "$15.000", R.mipmap.golden_mule, "autor");
        insertarProducto(db, "Mystic Berry (10 caps)", "$15.000", R.mipmap.mystic_berry, "autor");

        //Tabla Carrito
        db.execSQL("CREATE TABLE carrito("+
                "id INTEGER PRIMARY KEY AUTOINCREMENT,"+
                "producto_id INTEGER,"+
                "cantidad INTEGER,"+
                "precio TEXT,"+
                "FOREIGN KEY(producto_id) REFERENCES "+ TABLE_PRODUCTS +"(id)"+
                ");");
    }

    private void insertarProducto(SQLiteDatabase db, String nombre, String precio, int imagenRes, String categoria) {
        ContentValues values = new ContentValues();
        values.put("nombre", nombre);
        values.put("precio", precio);
        values.put("imagen", imagenRes);
        values.put("categoria", categoria);
        db.insert(TABLE_PRODUCTS, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS usuarios");
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        onCreate(db);
    }
    //Validar usuario
    public boolean validarUsuario(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM usuarios WHERE email = ? AND password = ?",
                new String[]{email, password}
        );

        boolean existe = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return existe;
    }

    //Productos
    public ArrayList<Product> obtenerClasicos() {
        ArrayList<Product> lista = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PRODUCTS + " WHERE categoria='clasico'", null);

        if (cursor.moveToFirst()) {
            do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                    String nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre"));
                    String precio = cursor.getString(cursor.getColumnIndexOrThrow("precio"));
                    int imagen = cursor.getInt(cursor.getColumnIndexOrThrow("imagen"));

                    lista.add(new Product(id, nombre, precio, imagen));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lista;
    }

    public ArrayList<Product> obtenerAutor() {
        ArrayList<Product> lista = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PRODUCTS + " WHERE categoria='autor'", null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre"));
                String precio = cursor.getString(cursor.getColumnIndexOrThrow("precio"));
                int imagen = cursor.getInt(cursor.getColumnIndexOrThrow("imagen"));

                lista.add(new Product(id, nombre, precio, imagen));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lista;

    }

    // -------------------------
    // CARRITO (CRUD)
    // -------------------------

    public void agregarAlCarrito(Product product) {
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT cantidad FROM carrito WHERE producto_id=?",
                new String[]{String.valueOf(product.getId())}
        );

        if (cursor.moveToFirst()) {
            int cant = cursor.getInt(0);

            ContentValues values = new ContentValues();
            values.put("cantidad", cant + 1);

            db.update("carrito", values, "producto_id=?", new String[]{String.valueOf(product.getId())});
        } else {
            ContentValues values = new ContentValues();
            values.put("producto_id", product.getId());
            values.put("cantidad", 1);
            values.put("precio", product.getPrice());
            db.insert("carrito", null, values);
        }
        cursor.close();
    }

    public ArrayList<CarritoItem> obtenerCarrito() {
        ArrayList<CarritoItem> lista = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT c.id, p.nombre, p.imagen, c.precio, c.cantidad " +
                        "FROM carrito c JOIN " + TABLE_PRODUCTS + " p ON c.producto_id = p.id",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                int idCarrito = cursor.getInt(0);
                String nombre = cursor.getString(1);
                int imagen = cursor.getInt(2);
                String precio = cursor.getString(3);
                int cantidad = cursor.getInt(4);

                lista.add(new CarritoItem(idCarrito, nombre, imagen, precio, cantidad));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lista;
    }


    public void actualizarCantidad(int idCarrito, int nuevaCantidad) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("cantidad", nuevaCantidad);
        db.update("carrito", v, "id=?", new String[]{String.valueOf(idCarrito)});
    }

    public void eliminarItem(int idCarrito) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("carrito", "id=?", new String[]{String.valueOf(idCarrito)});
    }

    public void vaciarCarrito() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("carrito", null, null);
    }

    // Obtener cantidad total de productos en el carrito
    public int getCarritoCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(cantidad) FROM carrito", null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        return count;
    }

}

























