# API HTTP con Sockets y Base de Datos — Library Server

API REST para gestión de una biblioteca, construida en **Java puro** usando sockets de red (`ServerSocket`) sin frameworks web. Se conecta a una base de datos MySQL para realizar operaciones CRUD sobre libros.

---

## Tecnologías

- **Java 25**
- **Maven** (gestión de dependencias y build)
- **MySQL** (base de datos relacional)
- **MySQL Connector/J 8.0.33**
- **org.json 20230227** (serialización/deserialización JSON)
- Sockets Java nativos (`ServerSocket`) con HTTP/1.1 manual

---

## Estructura del proyecto

```
src/main/java/com/example/
├── HttpServer.java   # Servidor principal, parseo HTTP y enrutamiento
├── Book.java         # Modelo de datos (entidad Libro)
└── BookDAO.java      # Acceso a datos (operaciones CRUD en MySQL)
```

---

## Requisitos previos

- Java 25 o superior
- Maven instalado
- MySQL corriendo en `localhost:3306`

---

## Configuración de la base de datos

Ejecutar en MySQL antes de iniciar el servidor:

```sql
CREATE DATABASE library_db;
USE library_db;

CREATE TABLE books (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    title  VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    year   INT NOT NULL
);
```

> **Credenciales por defecto:** usuario `root`, contraseña vacía. Se pueden cambiar en `BookDAO.java`.

---

## Cómo ejecutar

```bash
# Compilar
mvn clean compile

# Iniciar el servidor
mvn exec:java -Dexec.mainClass="com.example.HttpServer"
```

El servidor queda escuchando en `http://localhost:8080`.

---

## Endpoints

| Método   | Ruta          | Descripción             |
|----------|---------------|-------------------------|
| GET      | `/books`      | Obtener todos los libros |
| GET      | `/books/{id}` | Obtener un libro por ID  |
| POST     | `/books`      | Crear un nuevo libro     |
| PUT      | `/books/{id}` | Actualizar un libro      |
| DELETE   | `/books/{id}` | Eliminar un libro        |

### Ejemplos de uso

**Obtener todos los libros**
```bash
curl http://localhost:8080/books
```

**Obtener un libro por ID**
```bash
curl http://localhost:8080/books/1
```

**Crear un libro**
```bash
curl -X POST http://localhost:8080/books \
  -H "Content-Type: application/json" \
  -d '{"title": "Clean Code", "author": "Robert C. Martin", "year": 2008}'
```

**Actualizar un libro**
```bash
curl -X PUT http://localhost:8080/books/1 \
  -H "Content-Type: application/json" \
  -d '{"title": "Clean Code", "author": "Robert C. Martin", "year": 2009}'
```

**Eliminar un libro**
```bash
curl -X DELETE http://localhost:8080/books/1
```

### Formato de respuesta

```json
{
  "id": 1,
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "year": 2008
}
```

Los errores devuelven el código HTTP correspondiente (`404`, `500`) con un mensaje JSON:

```json
{ "error": "Book not found" }
```

---

## Modelo de datos

| Campo    | Tipo    | Descripción               |
|----------|---------|---------------------------|
| `id`     | int     | Clave primaria (auto-incremental) |
| `title`  | String  | Título del libro          |
| `author` | String  | Autor del libro           |
| `year`   | int     | Año de publicación        |
