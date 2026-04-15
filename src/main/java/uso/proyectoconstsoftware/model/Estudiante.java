/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package uso.proyectoconstsoftware.model;

/**
 *
 * @author juan
 */
public class Estudiante {
    private String matricula, plantel;
    private NombreEstudiante nombre;
    private int materiasInscritas;
    private Correo correo;
    
    public Estudiante(NombreEstudiante nombre, String matricula, String plantel, int materiasInscritas, Correo correo) {
        this.nombre = nombre;
        this.matricula = matricula;
        this.plantel = plantel;
        this.materiasInscritas = materiasInscritas;
        this.correo = correo;
    }

    public void setCorreo(Correo correo) {
        this.correo = correo;
    }

    public void setNombre(NombreEstudiante nombre) {
        this.nombre = nombre;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public void setPlantel(String plantel) {
        this.plantel = plantel;
    }

    public void setMateriasInscritas(int materiasInscritas) {
        this.materiasInscritas = materiasInscritas;
    }

    public NombreEstudiante getNombre() {
        return nombre;
    }

    public String getMatricula() {
        return matricula;
    }

    public String getPlantel() {
        return plantel;
    }

    public int getMateriasInscritas() {
        return materiasInscritas;
    }

    public Correo getCorreo() {
        return correo;
    }
    
}
