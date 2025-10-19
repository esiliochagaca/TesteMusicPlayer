package com.example.esilioleitor.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "songs")
public class Song {

    @PrimaryKey
    private long id; // ID do MediaStore, não auto-gerado

    private String title;
    private String artist;
    private String path; // Caminho do arquivo
    private int duration;
    private String uriString; // URI para reprodução

    // Construtor obrigatório para Room (pode ser usado para outras coisas também)
    public Song(long id, String title, String artist, String path, int duration, String uriString) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.path = path;
        this.duration = duration;
        this.uriString = uriString;
    }

    // Getters
    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public String getPath() { return path; }
    public int getDuration() { return duration; }
    public String getUriString() { return uriString; }

    // Setters podem ser adicionados se necessário
}
