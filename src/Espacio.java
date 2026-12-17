/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author User
 */
public class Espacio {
    String nombre, clase;
    int capacidad, turnos;
    boolean activo = true;
    char tipo = 'O';
    Espacio(String nombre, String clase, int capacidad, int turnos) {
        this.nombre = nombre;
        this.clase = clase;
        this.capacidad = capacidad;
        this.turnos = turnos;
    }
    String horario(int turno) {
        if (clase.equals("Auditorio")) return turno == 0 ? "10:00" : "15:00";
        if (clase.equals("Cubiculo")) return (9 + turno) + ":00";
        if (clase.equals("Ping-pong") || clase.equals("Billar"))
            return (9 + turno / 2) + (turno % 2 == 0 ? ":00" : ":30");
        return "Sin turno fijo";
    }
}