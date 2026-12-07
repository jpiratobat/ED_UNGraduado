package com.UNGraduado.backend.services;

import java.util.List;

import com.UNGraduado.backend.models.Prerrequisito;

public interface PrerrequisitoService{
    Prerrequisito crear(Integer idMateria, Integer idPrerequisito);
    void eliminar(Integer idMateria, Integer idPrerequisito);
    List<Prerrequisito> listarPorPlan(Integer idPlan);
    List<Prerrequisito> listarEntrantesPorMateria(Integer idMateria);
    List<Prerrequisito> listarSalientesPorMateria(Integer idMateria);
}
