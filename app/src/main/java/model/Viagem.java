package br.com.uemg.prog3.diarioviagens.model;

import java.io.Serializable;

public class Viagem implements Serializable {

    private long id;
    private String titulo;
    private String data;
    private String observacoes;
    private String fotoPath;
    private double latitude;
    private double longitude;

    public Viagem() {
    }

    public Viagem(long id, String titulo, String data, String observacoes, String fotoPath, double latitude, double longitude) {
        this.id = id;
        this.titulo = titulo;
        this.data = data;
        this.observacoes = observacoes;
        this.fotoPath = fotoPath;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public String getFotoPath() {
        return fotoPath;
    }

    public void setFotoPath(String fotoPath) {
        this.fotoPath = fotoPath;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    @Override
    public String toString() {
        return titulo + "  (" + data + ")";
    }
}