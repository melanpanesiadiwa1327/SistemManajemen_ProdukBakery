package com;

import java.io.Serializable;

public class Dapur implements Serializable {
    private String namaDapur;
    private int jumlahOven;

    public Dapur(String namaDapur, int jumlahOven) {
        this.namaDapur = namaDapur;
        this.jumlahOven = jumlahOven;
    }

    public void siapkanDapur() {
        System.out.println("-> [COMPOSITION] Dapur '" + namaDapur + "' aktif dengan " + jumlahOven + " oven penggorengan/pemanggang.");
    }
}