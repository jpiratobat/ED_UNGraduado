package com.UNGraduado.backend.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.UNGraduado.backend.models.Materia;
import com.UNGraduado.backend.repositories.MateriaRepository;

//Clase que implementa la interfaz MateriaService
@Service
public class MateriaServiceImpl implements MateriaService {

    private final MateriaRepository materiaRepository;


    public MateriaServiceImpl(MateriaRepository materiaRepository){
        this.materiaRepository = materiaRepository;
    }

    @Override
    public List<Materia> obtenerTodos() { 
        return materiaRepository.findAll();
    }

    @Override
    public Materia guardar(Materia materia) {
        if (materia == null) {
            throw new IllegalArgumentException("Los datos de la materia son obligatorios.");
        }
        if (materia.getNomMateria() == null || materia.getNomMateria().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la materia es obligatorio.");
        }
        if (materia.getNumCreditos() == null || materia.getNumCreditos() <= 0) {
            throw new IllegalArgumentException("Los creditos deben ser mayores que cero.");
        }
        materia.setNomMateria(materia.getNomMateria().trim());
        materia.setIdMateria(null);
        return materiaRepository.save(materia);
    }

    @Override
    public Materia obtenerPorId(Integer idMateria){
        return materiaRepository.findById(idMateria).orElse(null);
    }

    @Override
    public Materia eliminarPorId(Integer idMateria){
        Materia materia = materiaRepository.findById(idMateria).orElse(null);

        if(materia != null){
            materiaRepository.delete(materia);
        }

        return materia;

    }
}