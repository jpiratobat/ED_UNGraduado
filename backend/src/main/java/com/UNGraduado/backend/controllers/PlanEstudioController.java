package com.UNGraduado.backend.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.UNGraduado.backend.dto.MateriaDTO;
import com.UNGraduado.backend.dto.PlanCreditosDTO;
import com.UNGraduado.backend.models.PlanEstudio;
import com.UNGraduado.backend.services.PlanEstudioService;



@RestController
@RequestMapping("/api/planes")
public class PlanEstudioController {

    private final PlanEstudioService planEstudioService;

    public PlanEstudioController(PlanEstudioService planEstudioService) {
        this.planEstudioService = planEstudioService;
    }

    @GetMapping
    public List<PlanEstudio> obtenerTodosLosPlanes() {
        return planEstudioService.obtenerTodos();
    }

    @GetMapping("/{id}")
    public PlanEstudio obtenerPlanPorId(@PathVariable Integer id) {
        return planEstudioService.obtenerPorId(id);
    }

    @GetMapping("/creditos")
    public List<PlanCreditosDTO> obtenerCreditosTotalesPorPlan() {
        return planEstudioService.obtenerCreditosTotalesPorPlan();
    }
    
    @GetMapping("/materias")
    public List<MateriaDTO> obtenerMateriasDePlanEstudio(@RequestParam Integer idPlanEstudio) {
        return planEstudioService.obtenerMateriasDePlanEstudio(idPlanEstudio);
    }
    
    @PostMapping
    public PlanEstudio crearPlanEstudio(@RequestBody PlanEstudio planEstudio) {
        return planEstudioService.guardar(planEstudio);
    }
    
    @DeleteMapping("/{id}")
    public PlanEstudio eliminarPlanEstudio(@PathVariable Integer id) {
        return planEstudioService.eliminarPorId(id);
    }
}