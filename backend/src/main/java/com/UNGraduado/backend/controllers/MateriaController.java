package com.UNGraduado.backend.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.UNGraduado.backend.models.Materia;
import com.UNGraduado.backend.services.MateriaService;


@RestController
@RequestMapping("/api/materias")
public class MateriaController {
    private final MateriaService materiaService;

    public MateriaController(MateriaService materiaService){
        this.materiaService = materiaService;
    }

    @GetMapping
    public List<Materia> obtenerTodasLasMaterias() {
        return materiaService.obtenerTodos();
    }

    @GetMapping("/{id}")
    public Materia obtenerMateriaPorId(@PathVariable Integer id) {
        return materiaService.obtenerPorId(id);
    }

    @PostMapping
    public Materia crearMateria(@RequestBody Materia materia) {
        return materiaService.guardar(materia);
    }

    @DeleteMapping("/{id}")
    public Materia eliminarMateria(@PathVariable Integer id) {
        return materiaService.eliminarPorId(id);
    }

}