package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.repository.JugadorRepository;
import com.example.demo.repository.PartidaRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class QuizController {

    private final JugadorRepository jugadorRepo;
    private final PartidaRepository partidaRepo;

    public QuizController(JugadorRepository jugadorRepo, PartidaRepository partidaRepo) {
        this.jugadorRepo = jugadorRepo;
        this.partidaRepo = partidaRepo;
    }

    @GetMapping("/quiz/inicio")
    public String inicio() {
        return "form_nombre";
    }

    @PostMapping("/quiz/pregunta1")
    public String procesarNombre(@RequestParam(value="nombre") String nombre, Model model) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return "form_nombre";
        }
        model.addAttribute("nombre", nombre);
        model.addAttribute("puntuacionActual", 0); 
        return "form_pregunta1"; 
    }


    @PostMapping("/quiz/pregunta2")
    public String procesarPregunta1(@RequestParam(value="nombre") String nombre,
                                    @RequestParam(value="respuesta1") String r1,
                                    @RequestParam(value="puntuacionActual") int puntos,
                                    Model model) {

        if ("PulpFiction".equalsIgnoreCase(r1)) puntos += 5;

        model.addAttribute("nombre", nombre);
        model.addAttribute("puntuacionActual", puntos);
        return "form_pregunta2"; 
    }

  
    @PostMapping("/quiz/resultado")
    public String finalizarQuiz(@RequestParam("nombre") String nombre,
                                @RequestParam("respuesta2") String r2,
                                @RequestParam("puntuacionActual") int puntos,
                                Model model) {
        if ("Apocalypse".equalsIgnoreCase(r2)) puntos += 5;

        Jugador jugador = jugadorRepo.findByNombre(nombre);
        if (jugador == null) {
            jugador = new Jugador(nombre);
            jugadorRepo.save(jugador);
        }

        Categoria cat = Categoria.PRINCIPIANTE;
        if (puntos >= 10) cat = Categoria.EXPERTO;
        else if (puntos >= 5) cat = Categoria.INTERMEDIO;

        Partida partida = new Partida(puntos, LocalDateTime.now(), cat, jugador);
        partidaRepo.save(partida);

        model.addAttribute("nombre", nombre);
        model.addAttribute("puntuacionFinal", puntos);
        model.addAttribute("categoria", cat);
        
        return "form_resultado";
    }

    @GetMapping("/quiz/informe")
    public String verInforme(@RequestParam(value = "minPuntos", required = false) Integer minPuntos, Model model) {
        List<Partida> partidas;
        
        if (minPuntos != null) {
            partidas = partidaRepo.findByPuntuacionGreaterThanEqual(minPuntos);
        } else {
            partidas = partidaRepo.findByOrderByPuntuacionDesc(); 
        }
        
        model.addAttribute("partidas", partidas);
        return "informe_partidas";
    }

    @GetMapping("/quiz/borrar/{id}")
    public String borrarPartida(@PathVariable("id") Long id) {
        partidaRepo.deleteById(id);
        return "redirect:/quiz/informe";
    }
}