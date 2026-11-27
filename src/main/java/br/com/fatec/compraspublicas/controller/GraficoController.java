package br.com.fatec.compraspublicas.controller;

import br.com.fatec.compraspublicas.dto.GraficoResponse;
import br.com.fatec.compraspublicas.service.GraficoService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/graficos")
public class GraficoController {

    private final GraficoService graficoService;

    public GraficoController(GraficoService graficoService) {
        this.graficoService = graficoService;
    }

    @GetMapping("/orgaos")
    public List<GraficoResponse> valorPorOrgao() {

        return graficoService.valorPorOrgao();
    }

    @GetMapping("/modalidades")
    public List<GraficoResponse> quantidadePorModalidade() {

        return graficoService.quantidadePorModalidade();
    }

    @GetMapping("/evolucao-mensal")
    public List<GraficoResponse> evolucaoMensal() {

        return graficoService.evolucaoMensal();
    }
}
