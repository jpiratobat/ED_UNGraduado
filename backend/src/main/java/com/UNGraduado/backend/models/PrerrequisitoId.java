package com.UNGraduado.backend.models;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class PrerrequisitoId implements Serializable {

    @Column(name = "idMateria", nullable = false)
    private Integer idMateria;

    @Column(name = "idPrerrequisito", nullable = false)
    private Integer idPrerrequisito;

    //Construtores
    public PrerrequisitoId() {
    }

    public PrerrequisitoId(Integer idMateria, Integer idPrerrequisito) {
        this.idMateria = idMateria;
        this.idPrerrequisito = idPrerrequisito;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PrerrequisitoId)) return false;
        PrerrequisitoId that = (PrerrequisitoId) o;
        return Objects.equals(idMateria, that.idMateria) && Objects.equals(idPrerrequisito, that.idPrerrequisito);
    }

    @Override
    public int hashCode() { 
        return Objects.hash(idMateria, idPrerrequisito); 
    }

    // getters/setters
    public Integer getIdMateria() { 
        return idMateria; 
    }

    public void setIdMateria(Integer idMateria) { 
        this.idMateria = idMateria; 
    }

    public Integer getIdPrerrequisito() { 
        return idPrerrequisito; 
    }

    public void setIdPrerrequisito(Integer idPrerrequisito) { 
        this.idPrerrequisito = idPrerrequisito; 
    }
}
