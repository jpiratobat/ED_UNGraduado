package com.UNGraduado.backend.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.UNGraduado.backend.exceptions.ResourceNotFoundException;
import com.UNGraduado.backend.models.Materia;
import com.UNGraduado.backend.models.Prerrequisito;
import com.UNGraduado.backend.models.PrerrequisitoId;
import com.UNGraduado.backend.repositories.MateriaRepository;
import com.UNGraduado.backend.repositories.PrerrequisitoRepository;

@Service
public class PrerrequisitoServiceImpl implements PrerrequisitoService {

    private final PrerrequisitoRepository prerrequisitoRepository;
    private final MateriaRepository materiaRepository;

    public PrerrequisitoServiceImpl(PrerrequisitoRepository prerequisitoRepository,
                                   MateriaRepository materiaRepository) {
        this.prerrequisitoRepository = prerequisitoRepository;
        this.materiaRepository = materiaRepository;
    }

    @Override
    @Transactional
    public Prerrequisito crear(Integer idMateria, Integer idPrerequisito) {
        if (idMateria == null || idPrerequisito == null) {
            throw new IllegalArgumentException("Los ids de materia y prerequisito son obligatorios.");
        }
        if (idMateria.equals(idPrerequisito)) {
            throw new IllegalArgumentException("Una materia no puede ser prerequisito de si misma.");
        }

        Materia materia = materiaRepository.findById(idMateria)
                .orElseThrow(() -> new ResourceNotFoundException("Materia no encontrada con id " + idMateria));
        Materia prerequisito = materiaRepository.findById(idPrerequisito)
                .orElseThrow(() -> new ResourceNotFoundException("Materia prerequisito no encontrada con id " + idPrerequisito));

        PrerrequisitoId id = new PrerrequisitoId(idMateria, idPrerequisito);
        if (prerrequisitoRepository.existsById(id)) {
            throw new IllegalArgumentException("El prerequisito ya existe para la materia.");
        }

        Prerrequisito nuevoPrerequisito = new Prerrequisito(materia, prerequisito);
        return prerrequisitoRepository.save(nuevoPrerequisito);
    }

    @Override
    @Transactional
    public void eliminar(Integer idMateria, Integer idPrerequisito) {
        PrerrequisitoId id = new PrerrequisitoId(idMateria, idPrerequisito);
        if (!prerrequisitoRepository.existsById(id)) {
            throw new ResourceNotFoundException("No se encontro el prerequisito solicitado.");
        }
        prerrequisitoRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Prerrequisito> listarPorPlan(Integer idPlan) {
        return prerrequisitoRepository.findByPlan(idPlan);
    }

     @Override
    @Transactional(readOnly = true)
    public List<Prerrequisito> listarEntrantesPorMateria(Integer idMateria) {
        validarMateriaExiste(idMateria);
        return prerrequisitoRepository.findIncomingByMateria(idMateria);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Prerrequisito> listarSalientesPorMateria(Integer idMateria) {
        validarMateriaExiste(idMateria);
        return prerrequisitoRepository.findOutgoingByMateria(idMateria);
    }

    private void validarMateriaExiste(Integer idMateria) {
        if (!materiaRepository.existsById(idMateria)) {
            throw new ResourceNotFoundException("Materia no encontrada con id " + idMateria);
        }
    }
}
