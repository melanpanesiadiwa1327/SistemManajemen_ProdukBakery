package com;

import java.io.Serializable;

public class Pelanggan implements Serializable {
    private static final long serialVersionUID = 1L;

    private String idPelanggan;
    private String namaPelanggan;
    private String email;

    public Pelanggan(String idPelanggan, String namaPelanggan) {
        this(idPelanggan, namaPelanggan, "-");
    }

    public Pelanggan(String idPelanggan, String namaPelanggan, String email) {
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
        this.email = email;
    }

    public String getIdPelanggan() {
        return idPelanggan;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public String getEmail() {
        return (email == null || email.isBlank()) ? "-" : email;
    }

    public void tampilkanInfo() {
        System.out.println("ID: " + idPelanggan + " | Nama: " + namaPelanggan + " | Email: " + getEmail());
    }
}