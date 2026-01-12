package com.example;

import org.json.JSONObject;

public class Book {
    private int id;
    private String title;
    private String author;
    private int year;

    // Constructores
    public Book() {}

    public Book(int id, String title, String author, int year) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.year = year;
    }

    public Book(String title, String author, int year) {
        this(0, title, author, year);
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    // Convierte a JSON
    public JSONObject toJSON() {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("title", title);
        json.put("author", author);
        json.put("year", year);
        return json;
    }

    // Crear un Book desde JSON
    public static Book fromJSON(JSONObject json) {
        String title = json.getString("title");
        String author = json.getString("author");
        int year = json.getInt("year");
        return new Book(title, author, year);
    }
}
