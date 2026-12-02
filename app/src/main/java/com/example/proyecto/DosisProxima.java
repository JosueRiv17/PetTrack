package com.example.proyecto;

/** Una dosis cuya próxima aplicación está cerca (o ya venció). */
public class DosisProxima {
    private final int idMascota;
    private final String nombreMascota;
    private final String nombreVacuna;
    private final String fechaProxima;   // yyyy-MM-dd
    private final int diasRestantes;     // 0 = hoy, negativo = vencida

    public DosisProxima(int idMascota, String nombreMascota, String nombreVacuna,
                        String fechaProxima, int diasRestantes) {
        this.idMascota = idMascota;
        this.nombreMascota = nombreMascota;
        this.nombreVacuna = nombreVacuna;
        this.fechaProxima = fechaProxima;
        this.diasRestantes = diasRestantes;
    }

    public int getIdMascota() { return idMascota; }
    public String getNombreMascota() { return nombreMascota; }
    public String getNombreVacuna() { return nombreVacuna; }
    public String getFechaProxima() { return fechaProxima; }
    public int getDiasRestantes() { return diasRestantes; }

    /** Texto corto: "hoy", "mañana", "en 3 días" o "venció hace 2 días". */
    public String textoCuando() {
        if (diasRestantes == 0) return "hoy";
        if (diasRestantes == 1) return "mañana";
        if (diasRestantes > 1) return "en " + diasRestantes + " días";
        int atras = -diasRestantes;
        return "venció hace " + atras + (atras == 1 ? " día" : " días");
    }

    /** Línea lista para mostrar: "Rabia de Firulais · mañana (2026-12-01)". */
    public String descripcion() {
        return nombreVacuna + " de " + nombreMascota + " · " + textoCuando() + " (" + fechaProxima + ")";
    }
}
