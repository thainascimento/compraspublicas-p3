package br.com.fatec.compraspublicas.dto;

import java.util.List;

public record ImportacaoResponse(int registrosLidos, int registrosImportados,
        int registrosRejeitados, int registrosDuplicados, List<String> erros) {}
