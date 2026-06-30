package com.arkliener.financeku;

public class Tabungan {
    public int id;
    public String nama;
    public int target;
    public int terkumpul;

    public Tabungan(int id, String nama, int target, int terkumpul) {
        this.id = id;
        this.nama = nama;
        this.target = target;
        this.terkumpul = terkumpul;
    }
}
