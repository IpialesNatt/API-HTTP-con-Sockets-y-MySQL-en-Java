package com.example;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class HttpServer {

    private static final int PORT = 8080;
    private static final BookDAO bookDAO = new BookDAO();

    public static void main(String[] args) {
        System.out.println("Servidor iniciado en http://localhost:" + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket client = serverSocket.accept();
                handleRequest(client);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void handleRequest(Socket client) {
        try (
                BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                OutputStream out = client.getOutputStream()
        ) {
            String requestLine = in.readLine();
            if (requestLine == null || requestLine.isEmpty()) return;

            String[] parts = requestLine.split(" ");
            String method = parts[0];
            String path = parts[1];

            String responseBody;
            String statusLine;

            // ===== Rutas =====
            if (method.equals("GET") && path.equals("/books")) {
                JSONArray array = new JSONArray();
                for (Book b : bookDAO.getAllBooks()) array.put(b.toJSON());
                responseBody = array.toString();
                statusLine = "HTTP/1.1 200 OK\r\n";

            } else if (method.equals("GET") && path.matches("/books/\\d+")) {
                int id = Integer.parseInt(path.substring(path.lastIndexOf("/") + 1));
                Book book = bookDAO.getBookById(id);
                if (book != null) {
                    responseBody = book.toJSON().toString();
                    statusLine = "HTTP/1.1 200 OK\r\n";
                } else {
                    responseBody = "{\"error\":\"Libro no encontrado\"}";
                    statusLine = "HTTP/1.1 404 Not Found\r\n";
                }

            } else if (method.equals("POST") && path.equals("/books")) {
                int contentLength = getContentLength(in);
                char[] bodyChars = new char[contentLength];
                in.read(bodyChars, 0, contentLength);
                JSONObject jsonBody = new JSONObject(new String(bodyChars));
                Book book = Book.fromJSON(jsonBody);
                Book created = bookDAO.createBook(book);
                if (created != null) {
                    responseBody = created.toJSON().toString();
                    statusLine = "HTTP/1.1 201 Created\r\n";
                } else {
                    responseBody = "{\"error\":\"No se pudo crear el libro\"}";
                    statusLine = "HTTP/1.1 500 Internal Server Error\r\n";
                }

            } else if (method.equals("PUT") && path.matches("/books/\\d+")) {
                int id = Integer.parseInt(path.substring(path.lastIndexOf("/") + 1));
                int contentLength = getContentLength(in);
                char[] bodyChars = new char[contentLength];
                in.read(bodyChars, 0, contentLength);

                Book book = Book.fromJSON(new JSONObject(new String(bodyChars)));
                book.setId(id); // Asignamos el ID de la URL al objeto

                if (bookDAO.updateBook(id, book)) {
                    responseBody = book.toJSON().toString(); // Ahora el JSON tiene el ID correcto
                    statusLine = "HTTP/1.1 200 OK\r\n";
                } else {
                    responseBody = "{\"error\":\"Libro no encontrado\"}";
                    statusLine = "HTTP/1.1 404 Not Found\r\n";
                }
            }
            else if (method.equals("DELETE") && path.matches("/books/\\d+")) {
                int id = Integer.parseInt(path.substring(path.lastIndexOf("/") + 1));
                if (bookDAO.deleteBook(id)) {
                    responseBody = "{\"message\":\"Libro eliminado correctamente\"}";
                    statusLine = "HTTP/1.1 200 OK\r\n";
                } else {
                    responseBody = "{\"error\":\"Libro no encontrado\"}";
                    statusLine = "HTTP/1.1 404 Not Found\r\n";
                }

            } else {
                responseBody = "{\"error\":\"Endpoint no encontrado\"}";
                statusLine = "HTTP/1.1 404 Not Found\r\n";
            }

            // ===== Enviar respuesta =====
            String headers = "Content-Type: application/json\r\n" +
                    "Content-Length: " + responseBody.getBytes().length + "\r\n\r\n";
            out.write(statusLine.getBytes());
            out.write(headers.getBytes());
            out.write(responseBody.getBytes());
            out.flush();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { client.close(); } catch (IOException ignored) {}
        }
    }

    private static int getContentLength(BufferedReader in) throws IOException {
        int length = 0;
        String line;
        while (!(line = in.readLine()).isEmpty()) {
            if (line.startsWith("Content-Length:")) {
                length = Integer.parseInt(line.split(" ")[1]);
            }
        }
        return length;
    }
}
