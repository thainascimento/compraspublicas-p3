package br.com.fatec.compraspublicas.controller;

import br.com.fatec.compraspublicas.dto.ImportacaoResponse;
import br.com.fatec.compraspublicas.service.ImportacaoService;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;

@RestController
@RequestMapping("/api/importacao")
public class ImportacaoController {
    private final ImportacaoService importacaoService;

    public ImportacaoController(ImportacaoService importacaoService) {
        this.importacaoService = importacaoService;
    }

    @PostMapping(value = "/compras", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> importarCompras(@RequestParam("arquivo") MultipartFile arquivo) {
        try {
            ImportacaoResponse resultado = importacaoService.importarCompras(arquivo);
            return ResponseEntity.ok(resultado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        } catch (IOException | UncheckedIOException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Nao foi possivel ler o arquivo CSV."));
        }
    }

    @PostMapping(value = "/resultados", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> importarResultados(@RequestParam("arquivo") MultipartFile arquivo) {
        try {
            return ResponseEntity.ok(importacaoService.importarResultados(arquivo));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        } catch (IOException | UncheckedIOException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Nao foi possivel ler o arquivo CSV."));
        }
    }

}
