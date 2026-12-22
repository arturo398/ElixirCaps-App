# Elixir Caps · App Android

App Android nativa en **Java** para la tienda de cápsulas de cócteles **Elixir Caps**, mi emprendimiento. Permite iniciar sesión, ver el catálogo y armar un carrito de compras. Proyecto de la materia Programación Móvil.

## Funcionalidades

- Inicio de sesión de usuarios contra una base de datos local.
- Catálogo de productos separado en cócteles clásicos y de autor, con `RecyclerView`.
- Carrito: agregar productos, cambiar cantidades y ver el total.
- Persistencia local con **SQLite** (`SQLiteOpenHelper`).

## Tecnologías

- Java · Android SDK (minSdk 24, targetSdk 36)
- SQLite
- RecyclerView y adaptadores propios
- Gradle

## Estructura

```
app/src/main/java/com/art/
├── database/DBHelper.java      tablas de usuarios, productos y carrito
└── elixircaps/
    ├── MainActivity.java       login
    ├── PrincipalActivity.java  catálogo
    ├── CarritoActivity.java    carrito
    └── ...                     modelos y adaptadores
```

## Cómo correrlo

1. Clonar el repo y abrirlo en **Android Studio**.
2. Esperar la sincronización de Gradle.
3. Ejecutar en un emulador o dispositivo con Android 7.0 o superior.

Usuario de prueba: `admin@mail.com` / `1234` (solo demo; en una versión real las contraseñas se guardarían con hash).

## Proyecto relacionado

- [Elixir Caps Web](https://github.com/arturo398/Elixir-Caps-Web): la tienda web con Supabase.

## Autor

**Arturo Gabriel Balbi Saldias** · [LinkedIn](https://linkedin.com/in/arturobalbi) · balbiarturo@gmail.com
