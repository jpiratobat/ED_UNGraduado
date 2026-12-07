package com.UNGraduado.backend.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.UNGraduado.backend.datastructures.KahnSemesterCalculator;
import com.UNGraduado.backend.dto.MateriaDTO;
import com.UNGraduado.backend.dto.PlanCreditosDTO;
import com.UNGraduado.backend.models.Materia;
import com.UNGraduado.backend.models.PlanEstudio;
import com.UNGraduado.backend.models.Prerrequisito;
import com.UNGraduado.backend.repositories.MateriaRepository;
import com.UNGraduado.backend.repositories.PlanEstudioRepository;
import com.UNGraduado.backend.repositories.PrerrequisitoRepository;
// Implementacion para la interfaz PlanEstudioService

@Service
public class PlanEstudioServiceImpl implements PlanEstudioService {

    private final PlanEstudioRepository planEstudioRepository;
    private final MateriaRepository materiaRepository;
    private final PrerrequisitoRepository prerequisitoRepository;
    private final KahnSemesterCalculator semesterCalculator = new KahnSemesterCalculator();

    public PlanEstudioServiceImpl(PlanEstudioRepository planEstudioRepository,
                                  MateriaRepository materiaRepository,
                                  PrerrequisitoRepository prerequisitoRepository) {
        this.planEstudioRepository = planEstudioRepository;
        this.materiaRepository = materiaRepository;
        this.prerequisitoRepository = prerequisitoRepository;
    }

    @Override
    public List<PlanEstudio> obtenerTodos() {
        return planEstudioRepository.findAll();
    }

    @Override
    public PlanEstudio guardar(PlanEstudio planEstudio) {
        return planEstudioRepository.save(planEstudio);
    }

    @Override
    public List<PlanCreditosDTO> obtenerCreditosTotalesPorPlan() {
        return planEstudioRepository.obtenerCreditosTotalesPorPlan();
    }

    @Override
    public PlanEstudio obtenerPorId(Integer idPlanEstudio){
        return planEstudioRepository.findById(idPlanEstudio).orElse(null);
    }

    @Override
    public PlanEstudio eliminarPorId(Integer idPlanEstudio) {
        PlanEstudio planEstudio = planEstudioRepository.findById(idPlanEstudio).orElse(null);
        if (planEstudio != null) {
            planEstudioRepository.delete(planEstudio);
        }
        return planEstudio;
    }

    @Override
    public List<MateriaDTO> obtenerMateriasDePlanEstudio(Integer idPlanEstudio) {
        return planEstudioRepository.obtenerMateriasDePlanEstudio(idPlanEstudio);
    }

    @Override
    @Transactional(readOnly = true)
    public KahnSemesterCalculator.SemesterPlan calcularSemestres(Integer idPlanEstudio, int maxMateriasPorSemestre) {
        List<Materia> materias = materiaRepository.findByPlan(idPlanEstudio);
        List<Prerrequisito> prerequisitos = prerequisitoRepository.findWithinPlan(idPlanEstudio);
        return semesterCalculator.calcularSemestresMinimos(materias, prerequisitos, maxMateriasPorSemestre);
    }
}