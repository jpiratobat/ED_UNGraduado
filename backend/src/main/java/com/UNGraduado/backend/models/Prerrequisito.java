package com.UNGraduado.backend.models;

import jakarta.persistence.*;

@Entity
@Table(name = "prerrequisito") //Nombre de la tabla en la base de datos
public class Prerrequisito {

    @EmbeddedId
    private PrerrequisitoId id = new PrerrequisitoId();

    // Materia que tiene el prerrequisito (la materia objetivo)
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idMateria")
    @JoinColumn(name = "idMateria", nullable = false)
    private Materia materia;

    // Materia que actúa como prerrequisito (la materia requerida)
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idPrerrequisito")
    @JoinColumn(name = "idPrerrequisito", nullable = false)
    private Materia prerrequisito;

    //Construtores
    public Prerrequisito() {
    }

    public Prerrequisito(Materia materia, Materia prerrequisito) {
        this.materia = materia;
        this.prerrequisito = prerrequisito;
        this.id = new PrerrequisitoId(materia.getIdMateria(), prerrequisito.getIdMateria());
    }

    // getters y setters
    public PrerrequisitoId getId() { 
        return id; 
    }

    public void setId(PrerrequisitoId id) { 
        this.id = id; 
    }

    public Materia getMateria() { 
        return materia; 
    }

    public void setMateria(Materia materia) { 
        this.materia = materia; 
    }

    public Materia getPrerrequisito() { 
        return prerrequisito; 
    }

    public void setPrerrequisito(Materia prerrequisito) { 
        this.prerrequisito = prerrequisito; 
    }
}

