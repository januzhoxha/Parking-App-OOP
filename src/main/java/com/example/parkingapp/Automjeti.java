package com.example.parkingapp;

public class Automjeti {
    private int id;
    private String targa;
    private String lloji;
    private String hyrja;
    private String dalja;
    private double cmimi;

    public Automjeti(int id, String targa, String lloji, String hyrja, String dalja, double cmimi) {
        this.id = id;
        this.targa = targa;
        this.lloji = lloji;
        this.hyrja = hyrja;
        this.dalja = dalja;
        this.cmimi = cmimi;
    }

    public int getId() { return id; }
    public String getTarga() { return targa; }
    public String getLloji() { return lloji; }
    public String getHyrja() { return hyrja; }
    public String getDalja() { return dalja; }
    public double getCmimi() { return cmimi; }
}
