/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author User
 */
public class Reserva {

    int empleado, espacio, turno, cantidad;
    String nombreEmpleado;
    boolean activa = true;
    Reserva(int empleado, int espacio, int turno, int cantidad) {
        this.empleado = empleado;
        this.espacio = espacio;
        this.turno = turno;
        this.cantidad = cantidad;
    }
}