package br.com.fatec.compraspublicas.service;

import br.com.fatec.compraspublicas.dto.ImportacaoResponse;
import br.com.fatec.compraspublicas.repository.ImportacaoRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Locale;

@Service
public class ImportacaoService {
    private final ImportacaoRepository importacaoRepository;
    private static final int TAMANHO_LOTE = 500;

    public ImportacaoService(ImportacaoRepository importacaoRepository) {
        this.importacaoRepository = importacaoRepository;
    }

    @Transactional(rollbackFor = Exception.class)
    public ImportacaoResponse importarCompras(MultipartFile arquivo) throws IOException {
        validarArquivo(arquivo);
        int lidos = 0, importados = 0, rejeitados = 0, duplicados = 0;
        List<String> erros = new ArrayList<>();
        List<Object[]> lote = new ArrayList<>();
        CSVFormat formato = CSVFormat.DEFAULT.builder()
                .setDelimiter(';').setQuote('"').setHeader()
                .setSkipHeaderRecord(true).setIgnoreEmptyLines(true).get();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                arquivo.getInputStream(), StandardCharsets.UTF_8))) {
            reader.mark(1);
            if (reader.read() != '\uFEFF') reader.reset();
            try (CSVParser parser = formato.parse(reader)) {
                validarCabecalhoCompras(parser);
                for (CSVRecord registro : parser) {
                    lidos++;
                    try {
                        if (!registro.isConsistent()) {
                            throw new IllegalArgumentException("Quantidade de colunas invalida.");
                        }
                        lote.add(converterCompra(registro));
                    } catch (IllegalArgumentException e) {
                        rejeitados++;
                        if (erros.size() < 20) erros.add("Registro " + lidos + ": " + e.getMessage());
                        continue;
                    }
                    if (lote.size() >= TAMANHO_LOTE) {
                        int inseridos = importacaoRepository.inserirCompras(lote);
                        importados += inseridos;
                        duplicados += lote.size() - inseridos;
                        lote.clear();
                    }
                }
                if (!lote.isEmpty()) {
                    int inseridos = importacaoRepository.inserirCompras(lote);
                    importados += inseridos;
                    duplicados += lote.size() - inseridos;
                }
            }
        }
        return new ImportacaoResponse(lidos, importados, rejeitados + duplicados, duplicados, erros);
    }

    private Object[] converterCompra(CSVRecord r) {
        return new Object[] {
            obrigatorio(r, "numero_controle_PNCP", 80),
            obrigatorio(r, "orgao_entidade_razao_social", 500),
            opcional(r, "orgao_entidade_cnpj", 20),
            obrigatorio(r, "modalidade_nome", 150),
            opcional(r, "objeto_compra", Integer.MAX_VALUE),
            Timestamp.valueOf(converterData(obrigatorio(r, "data_publicacao_pncp", 100))),
            converterValor(r.get("valor_total_estimado")),
            converterValor(r.get("valor_total_homologado")),
            opcional(r, "unidade_orgao_uf_sigla", 2),
            opcional(r, "unidade_orgao_municipio_nome", 200),
            opcional(r, "situacao_compra_nome_pncp", 150),
            converterBooleano(r.get("contratacao_excluida"))
        };
    }

    private void validarArquivo(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty())
            throw new IllegalArgumentException("Nenhum arquivo foi selecionado.");
        String nome = arquivo.getOriginalFilename();
        if (nome == null || !nome.toLowerCase(Locale.ROOT).endsWith(".csv"))
            throw new IllegalArgumentException("Selecione um arquivo CSV valido.");
    }

    private void validarCabecalhoCompras(CSVParser parser) {
        List<String> colunas = List.of("numero_controle_PNCP", "orgao_entidade_razao_social",
            "orgao_entidade_cnpj", "modalidade_nome", "objeto_compra", "data_publicacao_pncp",
            "valor_total_estimado", "valor_total_homologado", "unidade_orgao_uf_sigla",
            "unidade_orgao_municipio_nome", "situacao_compra_nome_pncp", "contratacao_excluida");
        if (!parser.getHeaderNames().containsAll(colunas))
            throw new IllegalArgumentException("Arquivo invalido: cabecalho de compras incompativel.");
    }

    private String obrigatorio(CSVRecord r, String coluna, int tamanho) {
        String valor = opcional(r, coluna, tamanho);
        if (valor == null) throw new IllegalArgumentException("Campo obrigatorio vazio: " + coluna);
        return valor;
    }

    private String opcional(CSVRecord r, String coluna, int tamanho) {
        String valor = r.get(coluna).trim();
        if (valor.isEmpty()) return null;
        if (valor.indexOf('\0') >= 0 || valor.length() > tamanho)
            throw new IllegalArgumentException("Campo invalido: " + coluna);
        return valor;
    }

    private LocalDateTime converterData(String valor) {
        try {
            return LocalDateTime.parse(valor.trim().replace(' ', 'T'));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data invalida: " + valor);
        }
    }

    private BigDecimal converterValor(String valor) {
        if (valor == null || valor.isBlank()) return null;
        String texto = valor.trim();
        if (texto.contains(",") && texto.contains(".")) {
            if (texto.lastIndexOf(',') > texto.lastIndexOf('.')) {
                if (!texto.matches("[+-]?\\d{1,3}(\\.\\d{3})+,\\d+"))
                    throw new IllegalArgumentException("Valor monetario invalido: " + valor);
                texto = texto.replace(".", "").replace(",", ".");
            } else {
                if (!texto.matches("[+-]?\\d{1,3}(,\\d{3})+\\.\\d+"))
                    throw new IllegalArgumentException("Valor monetario invalido: " + valor);
                texto = texto.replace(",", "");
            }
        } else if (texto.contains(",")) texto = texto.replace(",", ".");
        try {
            BigDecimal numero = new BigDecimal(texto);
            if (numero.signum() < 0) throw new IllegalArgumentException("Valor monetario negativo.");
            if (numero.stripTrailingZeros().scale() > 8 || (long) numero.precision() - numero.scale() > 20)
                throw new IllegalArgumentException("Valor monetario fora do limite permitido.");
            return numero;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor monetario invalido: " + valor);
        }
    }

    private boolean converterBooleano(String valor) {
        if ("true".equalsIgnoreCase(valor.trim())) return true;
        if ("false".equalsIgnoreCase(valor.trim())) return false;
        throw new IllegalArgumentException("Valor booleano invalido: " + valor);
    }

    @Transactional(rollbackFor = Exception.class)
    public ImportacaoResponse importarResultados(MultipartFile arquivo) throws IOException {
        validarArquivo(arquivo);
        int lidos = 0, importados = 0, rejeitados = 0, duplicados = 0;
        List<String> erros = new ArrayList<>();
        List<Object[]> lote = new ArrayList<>();
        Map<String, Long> compras = importacaoRepository.buscarIdsCompras();
        if (compras.isEmpty()) throw new IllegalArgumentException("Importe as compras primeiro.");
        CSVFormat formato = CSVFormat.DEFAULT.builder()
                .setDelimiter(';').setQuote('"').setHeader()
                .setSkipHeaderRecord(true).setIgnoreEmptyLines(true).get();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                arquivo.getInputStream(), StandardCharsets.UTF_8))) {
            reader.mark(1);
            if (reader.read() != '\uFEFF') reader.reset();
            try (CSVParser parser = formato.parse(reader)) {
                validarCabecalhoResultados(parser);
                for (CSVRecord registro : parser) {
                    lidos++;
                    try {
                        if (!registro.isConsistent())
                            throw new IllegalArgumentException("Quantidade de colunas invalida.");
                        lote.add(converterResultado(registro, compras));
                    } catch (IllegalArgumentException e) {
                        rejeitados++;
                        if (erros.size() < 20) erros.add("Registro " + lidos + ": " + e.getMessage());
                        continue;
                    }
                    if (lote.size() >= TAMANHO_LOTE) {
                        int inseridos = importacaoRepository.inserirResultados(lote);
                        importados += inseridos;
                        duplicados += lote.size() - inseridos;
                        lote.clear();
                    }
                }
                if (!lote.isEmpty()) {
                    int inseridos = importacaoRepository.inserirResultados(lote);
                    importados += inseridos;
                    duplicados += lote.size() - inseridos;
                }
            }
        }
        return new ImportacaoResponse(lidos, importados, rejeitados + duplicados, duplicados, erros);
    }

    private void validarCabecalhoResultados(CSVParser parser) {
        List<String> colunas = List.of("COD_RESULTADO_ITEM", "numero_controle_PNCP_compra",
            "numero_item_pncp", "nome_razao_social_fornecedor", "ni_fornecedor",
            "quantidade_homologada", "valor_unitario_homologado", "valor_total_homologado",
            "data_resultado_pncp", "situacao_compra_item_resultado_nome");
        if (!parser.getHeaderNames().containsAll(colunas))
            throw new IllegalArgumentException("Arquivo invalido: cabecalho de resultados incompativel.");
    }

    private Object[] converterResultado(CSVRecord r, Map<String, Long> compras) {
        String codigo = obrigatorio(r, "COD_RESULTADO_ITEM", 80);
        String pncp = obrigatorio(r, "numero_controle_PNCP_compra", 80);
        Long compraId = compras.get(pncp);
        if (compraId == null)
            throw new IllegalArgumentException("Compra nao encontrada: " + pncp);
        String numero = opcional(r, "numero_item_pncp", 20);
        Integer item = numero == null ? null : Integer.valueOf(numero);
        if (item != null && item <= 0)
            throw new IllegalArgumentException("Numero de item invalido.");
        String data = opcional(r, "data_resultado_pncp", 100);
        return new Object[] {
            codigo, compraId, item,
            opcional(r, "nome_razao_social_fornecedor", 500),
            opcional(r, "ni_fornecedor", 50),
            converterValor(r.get("quantidade_homologada")),
            converterValor(r.get("valor_unitario_homologado")),
            converterValor(r.get("valor_total_homologado")),
            data == null ? null : Timestamp.valueOf(converterData(data)),
            opcional(r, "situacao_compra_item_resultado_nome", 150)
        };
    }

}
