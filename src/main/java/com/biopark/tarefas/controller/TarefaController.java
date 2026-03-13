package com.biopark.tarefas.controller;

import com.biopark.tarefas.model.Tarefa;
import com.biopark.tarefas.service.TarefaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tarefas")
public class TarefaController {

    private final TarefaService tarefaService;

    public TarefaController(TarefaService tarefaService) {
        this.tarefaService = tarefaService;
    }

    // Lista todas as tarefas (página inicial)
    @GetMapping
    public String listar(Model model) {
        var todas = tarefaService.listarTodas();

        long concluidas = todas.stream().filter(Tarefa::getConcluida).count();
        long pendentes = todas.size() - concluidas;

        model.addAttribute("tarefas", todas);
        model.addAttribute("listarTodas", todas.size());
        model.addAttribute("concluidas", concluidas);
        model.addAttribute("pendentes", pendentes);
        model.addAttribute("filtro", "todas"); // botão ativo

        return "tarefas/lista";
    }

    // Filtra tarefas por status: "pendentes", "concluidas" ou "todas"
    @GetMapping("/filtro/{status}")
    public String filtrarPorStatus(@PathVariable String status, Model model) {
        var todas = tarefaService.listarTodas();

        var filtradas = switch (status.toLowerCase()) {
            case "concluidas" -> todas.stream()
                    .filter(Tarefa::getConcluida)
                    .toList();
            case "pendentes" -> todas.stream()
                    .filter(t -> !t.getConcluida())
                    .toList();
            default -> todas;
        };

        long concluidas = todas.stream().filter(Tarefa::getConcluida).count();
        long pendentes = todas.size() - concluidas;

        model.addAttribute("tarefas", filtradas);
        model.addAttribute("listarTodas", todas.size());
        model.addAttribute("concluidas", concluidas);
        model.addAttribute("pendentes", pendentes);
        model.addAttribute("filtro", status);

        return "tarefas/lista";
    }

    @GetMapping("/novo")
    public String novoFormulario(Model model) {
        model.addAttribute("tarefa", new Tarefa());
        return "tarefas/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editarFormulario(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return tarefaService.buscarPorId(id)
                .map(tarefa -> {
                    model.addAttribute("tarefa", tarefa);
                    return "tarefas/formulario";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("mensagemErro", "Tarefa não encontrada!");
                    return "redirect:/tarefas";
                });
    }

    @PostMapping("/salvar")
    public String salvar(@Valid Tarefa tarefa, BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "tarefas/formulario";
        }

        boolean isNova = tarefa.getId() == null;

        if (!isNova) {
            tarefaService.buscarPorId(tarefa.getId())
                    .ifPresent(existente -> tarefa.setDataCriacao(existente.getDataCriacao()));
        }

        tarefaService.salvar(tarefa);

        redirectAttributes.addFlashAttribute("mensagem", isNova ? "Tarefa criada!" : "Tarefa atualizada!");
        return "redirect:/tarefas";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        tarefaService.excluir(id);
        redirectAttributes.addFlashAttribute("mensagem", "Tarefa excluída!");
        return "redirect:/tarefas";
    }

    @GetMapping("/status/{id}")
    public String alternarStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        tarefaService.alterarStatus(id);
        redirectAttributes.addFlashAttribute("mensagem", "Status da tarefa alterado!");
        return "redirect:/tarefas";
    }
}