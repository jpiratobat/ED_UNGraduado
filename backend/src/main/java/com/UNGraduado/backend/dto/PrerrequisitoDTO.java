package com.UNGraduado.backend.dto;

public class PrerrequisitoDTO {
    private final Integer idMateria;
    private final String nomMateria;
    private final Integer idPrerrequisito;
    private final String nomPrerrequisito;

    public PrerrequisitoDTO(Integer idMateria, String nomMateria, Integer idPrerequisito, String nomPrerequisito) {
        this.idMateria = idMateria;
        this.nomMateria = nomMateria;
        this.idPrerrequisito = idPrerequisito;
        this.nomPrerrequisito = nomPrerequisito;
    }

    public Integer getIdMateria() {
        return idMateria;
    }

    public String getNomMateria() {
        return nomMateria;
    }

    public Integer getIdPrerequisito() {
        return idPrerrequisito;
    }

    public String getNomPrerequisito() {
        return nomPrerrequisito;
    }
}