const API = "/api";

let paginaAtual = 0;
let totalPaginas = 0;
let graficos = {};
let versaoConsulta = 0;

const moeda = new Intl.NumberFormat("pt-BR", {
    style: "currency",
    currency: "BRL"
});

const numero = new Intl.NumberFormat("pt-BR");


// ==========================================
// FORMATAÇÃO DE VALORES
// ==========================================

function moedaAbreviada(valor) {

    if (Math.abs(valor) >= 1000000000) {
        return "R$ " +
            numero.format(valor / 1000000000) + " bi";
    }

    if (Math.abs(valor) >= 1000000) {
        return "R$ " +
            numero.format(valor / 1000000) + " mi";
    }

    if (Math.abs(valor) >= 1000) {
        return "R$ " +
            numero.format(valor / 1000) + " mil";
    }

    return moeda.format(valor);
}


// ==========================================
// INICIALIZAÇÃO
// ==========================================

document.addEventListener("DOMContentLoaded", () => {

    document.getElementById("formFiltros")
        .addEventListener("submit", evento => {

            evento.preventDefault();
            paginaAtual = 0;
            carregarCompras();
        });

    document.getElementById("formCompra")
        .addEventListener("submit", salvarCompra);

    document.getElementById("formImportacao")
        .addEventListener("submit", importarArquivo);

    mostrarTela("dashboard");
});


// ==========================================
// COMUNICAÇÃO COM A API
// ==========================================

async function requisicao(url, opcoes = {}) {

    const resposta = await fetch(url, opcoes);

    const texto = await resposta.text();

    let dados;

    try {
        dados = JSON.parse(texto);
    } catch {
        dados = texto;
    }

    if (!resposta.ok) {

        const mensagem =
            dados?.mensagem ||
            dados?.message ||
            dados?.detail ||
            dados?.erro ||
            (typeof dados === "string" ? dados : "");

        if (resposta.status === 400) {

            throw new Error(
                mensagem ||
                "Solicitação inválida. Verifique os dados informados ou se o arquivo CSV corresponde ao tipo selecionado."
            );

        }

        if (resposta.status === 404) {

            throw new Error(
                mensagem ||
                "Registro não encontrado."
            );

        }

        if (resposta.status === 409) {

            throw new Error(
                mensagem ||
                "Já existe uma compra cadastrada com esse número PNCP."
            );

        }

        throw new Error(
            mensagem ||
            `Erro na solicitação (${resposta.status}).`
        );

    }

    return dados;
}


// ==========================================
// MENSAGENS
// ==========================================

function mostrarMensagem(texto, tipo = "sucesso") {

    const mensagem = document.getElementById("mensagem");

    mensagem.textContent = texto;
    mensagem.className = tipo;

}

function limparMensagem() {

    const mensagem = document.getElementById("mensagem");

    mensagem.textContent = "";
    mensagem.className = "";

}

function mostrarErroFormulario(texto) {

    const formulario = document.getElementById("formCompra");

    let elemento = formulario.querySelector(".erro-formulario");

    if (!elemento) {

        elemento = document.createElement("p");
        elemento.className = "erro-formulario";

        formulario.prepend(elemento);
    }

    elemento.textContent = texto;
}


// ==========================================
// NAVEGAÇÃO
// ==========================================

function mostrarTela(tela) {

    document.querySelectorAll(".tela").forEach(secao => {

        secao.hidden = secao.id !== tela;

    });

    const telas = ["dashboard", "compras", "importacao"];

    document.querySelectorAll("nav button")
        .forEach((botao, indice) => {

            botao.classList.toggle(
                "ativo",
                telas[indice] === tela
            );

        });

    limparMensagem();

    if (tela === "dashboard") {
        carregarDashboard();
    }

    if (tela === "compras") {

        carregarModalidades();
        carregarCompras();

    }

    window.scrollTo({
        top: 0,
        behavior: "smooth"
    });
}


// ==========================================
// DASHBOARD
// ==========================================

async function carregarDashboard() {

    try {

        const [
            compras,
            orgaos,
            modalidades,
            mensal
        ] = await Promise.all([

            requisicao(`${API}/compras?tamanho=1`),

            requisicao(`${API}/graficos/orgaos`),

            requisicao(`${API}/graficos/modalidades`),

            requisicao(`${API}/graficos/evolucao-mensal`)

        ]);

        document.getElementById("totalCompras")
            .textContent = numero.format(compras.totalElements);

        const valorTotal = mensal.reduce(
            (total, item) => total + Number(item.valor),
            0
        );

        document.getElementById("totalValor")
            .textContent = moeda.format(valorTotal);

        document.getElementById("totalModalidades")
            .textContent = modalidades.length;

        if (typeof Chart === "undefined") {

            throw new Error(
                "Não foi possível carregar a biblioteca de gráficos."
            );

        }

        criarGraficoOrgaos(orgaos);
        criarGraficoModalidades(modalidades);
        criarGraficoMensal(mensal);

    } catch (erro) {

        mostrarMensagem(erro.message, "erro");

    }

}


// ==========================================
// GRÁFICO 1 - ÓRGÃOS
// ==========================================

function criarGraficoOrgaos(dados) {

    const maiores = [...dados]
        .sort((a, b) => Number(b.valor) - Number(a.valor))
        .slice(0, 10);

    substituirGrafico("graficoOrgaos", {

        type: "bar",

        data: {

            labels: maiores.map(item => item.rotulo),

            datasets: [{

                label: "Valor homologado",

                data: maiores.map(item => Number(item.valor)),

                backgroundColor: "#2563eb",

                borderRadius: 5

            }]

        },

        options: {

            responsive: true,

            indexAxis: "y",

            plugins: {

                legend: {
                    display: false
                },

                subtitle: {
                    display: true,
                    text: "10 órgãos com maiores valores"
                },

                tooltip: {

                    callbacks: {

                        label: contexto =>
                            moeda.format(contexto.parsed.x)

                    }

                }

            },

            scales: {

                x: {

                    beginAtZero: true,

                    ticks: {

                        callback: valor =>
                            moedaAbreviada(valor),

                        maxTicksLimit: 7

                    }

                }

            }

        }

    });

}


// ==========================================
// GRÁFICO 2 - MODALIDADES
// ==========================================

function criarGraficoModalidades(dados) {

    substituirGrafico("graficoModalidades", {

        type: "doughnut",

        data: {

            labels: dados.map(item => item.rotulo),

            datasets: [{

                data: dados.map(item => Number(item.valor)),

                backgroundColor: [
                    "#1d4ed8",
                    "#0d9488",
                    "#f59e0b",
                    "#7c3aed",
                    "#dc2626",
                    "#0891b2",
                    "#65a30d",
                    "#db2777",
                    "#475569",
                    "#ea580c",
                    "#6366f1",
                    "#84cc16"
                ],

                borderWidth: 2,

                borderColor: "#ffffff"

            }]

        },

        options: {

            responsive: true,

            plugins: {

                legend: {

                    position: "bottom"

                },

                tooltip: {

                    callbacks: {

                        label: contexto =>
                            `${contexto.label}: ` +
                            numero.format(contexto.parsed)

                    }

                }

            }

        }

    });

}


// ==========================================
// GRÁFICO 3 - EVOLUÇÃO MENSAL
// ==========================================

function criarGraficoMensal(dados) {

    const ordenados = [...dados].sort(
        (a, b) => a.rotulo.localeCompare(b.rotulo)
    );

    substituirGrafico("graficoMensal", {

        type: "line",

        data: {

            labels: ordenados.map(item => {

                const [ano, mes] = item.rotulo.split("-");

                return `${mes}/${ano}`;

            }),

            datasets: [{

                label: "Valor homologado",

                data: ordenados.map(item => Number(item.valor)),

                borderColor: "#1d4ed8",

                backgroundColor: "rgba(37, 99, 235, 0.12)",

                fill: true,

                tension: 0,

                pointRadius: 5,

                pointBackgroundColor: "#1d4ed8"

            }]

        },

        options: {

            responsive: true,

            scales: {

                y: {

                    beginAtZero: true,

                    ticks: {

                        callback: valor =>
                            moedaAbreviada(valor),

                        maxTicksLimit: 7

                    }

                }

            },

            plugins: {

                tooltip: {

                    callbacks: {

                        label: contexto =>
                            moeda.format(contexto.parsed.y)

                    }

                }

            }

        }

    });

}


// ==========================================
// ATUALIZAR GRÁFICOS
// ==========================================

function substituirGrafico(id, configuracao) {

    if (graficos[id]) {

        graficos[id].destroy();

    }

    const canvas = document.getElementById(id);

    graficos[id] = new Chart(canvas, configuracao);

}


// ==========================================
// CARREGAR MODALIDADES DO BANCO
// ==========================================

async function carregarModalidades() {

    try {

        const dados = await requisicao(
            `${API}/graficos/modalidades`
        );

        const select = document.getElementById(
            "filtroModalidade"
        );

        const selecionado = select.value;

        select.replaceChildren();

        const opcaoTodas = new Option("Todas", "");

        select.add(opcaoTodas);

        dados.forEach(item => {

            select.add(
                new Option(item.rotulo, item.rotulo)
            );

        });

        select.value = selecionado;

    } catch (erro) {

        mostrarMensagem(erro.message, "erro");

    }

}


// ==========================================
// LISTAR COMPRAS E APLICAR FILTROS
// ==========================================

async function carregarCompras() {

    const consultaAtual = ++versaoConsulta;

    try {

        const formulario = document.getElementById(
            "formFiltros"
        );

        const dados = new FormData(formulario);

        const parametros = new URLSearchParams();

        parametros.set("pagina", paginaAtual);

        parametros.set("tamanho", 20);

        dados.forEach((valor, campo) => {

            if (String(valor).trim() !== "") {

                parametros.set(campo, valor);

            }

        });

        const resultado = await requisicao(
            `${API}/compras?${parametros.toString()}`
        );

        if (consultaAtual !== versaoConsulta) {
            return;
        }

        totalPaginas = resultado.totalPages;

        paginaAtual = resultado.number;

        if (totalPaginas > 0 && paginaAtual >= totalPaginas) {

            paginaAtual = totalPaginas - 1;

            return carregarCompras();

        }

        if (totalPaginas === 0) {

            paginaAtual = 0;

        }

        renderizarTabela(resultado.content);

        const quantidade = resultado.totalElements;

        document.getElementById("resultadoPesquisa")
            .textContent = quantidade === 1
                ? "1 compra encontrada."
                : `${numero.format(quantidade)} compras encontradas.`;

        atualizarPaginacao();

    } catch (erro) {

        if (consultaAtual === versaoConsulta) {

            mostrarMensagem(erro.message, "erro");

        }

    }

}


// ==========================================
// MONTAR TABELA
// ==========================================

function renderizarTabela(compras) {

    const tabela = document.getElementById("corpoTabela");

    tabela.replaceChildren();

    if (compras.length === 0) {

        const linha = tabela.insertRow();

        const celula = linha.insertCell();

        celula.colSpan = 7;

        celula.textContent = "Nenhuma compra encontrada.";

        return;

    }

    compras.forEach(compra => {

        const linha = tabela.insertRow();

        adicionarCelula(linha, compra.id);

        adicionarCelula(linha, compra.numeroControlePncp);

        adicionarCelula(linha, compra.orgaoPublico);

        adicionarCelula(linha, compra.modalidade);

        adicionarCelula(
            linha,
            formatarData(compra.dataPublicacao)
        );

        adicionarCelula(
            linha,
            compra.valorHomologado == null
                ? "Não homologado"
                : moeda.format(compra.valorHomologado)
        );

        const acoes = linha.insertCell();

        const grupo = document.createElement("div");

        grupo.className = "acoes";

        grupo.append(

            criarBotao(
                "Editar",
                "editar",
                () => editarCompra(compra.id)
            ),

            criarBotao(
                "Fornecedores",
                "secundario",
                () => consultarFornecedores(compra.id)
            ),

            criarBotao(
                "Excluir",
                "excluir",
                () => excluirCompra(
                    compra.id,
                    compra.numeroControlePncp
                )
            )

        );

        acoes.append(grupo);

    });

}

function adicionarCelula(linha, valor) {

    const celula = linha.insertCell();

    celula.textContent = valor ?? "-";

}

function criarBotao(texto, classe, acao) {

    const botao = document.createElement("button");

    botao.textContent = texto;

    botao.className = classe;

    botao.type = "button";

    botao.addEventListener("click", acao);

    return botao;

}

function formatarData(data) {

    if (!data) return "-";

    const [ano, mes, dia] = data.substring(0, 10).split("-");

    return `${dia}/${mes}/${ano}`;

}


// ==========================================
// PAGINAÇÃO
// ==========================================

function atualizarPaginacao() {

    document.getElementById("numeroPagina")
        .textContent = totalPaginas === 0
            ? "Página 0 de 0"
            : `Página ${paginaAtual + 1} de ${totalPaginas}`;

    const botoes = document.querySelectorAll(
        ".paginacao button"
    );

    botoes[0].disabled = paginaAtual <= 0;

    botoes[1].disabled =
        paginaAtual >= totalPaginas - 1;

}

function mudarPagina(direcao) {

    const novaPagina = paginaAtual + direcao;

    if (
        novaPagina >= 0 &&
        novaPagina < totalPaginas
    ) {

        paginaAtual = novaPagina;

        carregarCompras();

    }

}

function limparFiltros() {

    document.getElementById("formFiltros").reset();

    paginaAtual = 0;

    limparMensagem();

    carregarCompras();

}


// ==========================================
// CADASTRAR COMPRA
// ==========================================

function novaCompra() {

    const formulario = document.getElementById("formCompra");

    formulario.reset();

    formulario.querySelector(".erro-formulario")?.remove();

    formulario.elements.namedItem("id").value = "";

    document.getElementById("tituloModal")
        .textContent = "Nova compra";

    document.getElementById("modalCompra").showModal();

}


// ==========================================
// EDITAR COMPRA
// ==========================================

async function editarCompra(id) {

    try {

        const compra = await requisicao(
            `${API}/compras/${id}`
        );

        const formulario = document.getElementById(
            "formCompra"
        );

        formulario.reset();

        formulario.querySelector(".erro-formulario")?.remove();

        Object.entries(compra).forEach(([campo, valor]) => {

            const elemento = formulario.elements.namedItem(
                campo
            );

            if (!elemento) return;

            if (elemento.type === "checkbox") {

                elemento.checked = Boolean(valor);

            } else if (elemento.type === "datetime-local") {

                elemento.value = valor
                    ? valor.substring(0, 19)
                    : "";

            } else {

                elemento.value = valor ?? "";

            }

        });

        document.getElementById("tituloModal")
            .textContent = "Editar compra";

        document.getElementById("modalCompra").showModal();

    } catch (erro) {

        mostrarMensagem(erro.message, "erro");

    }

}


// ==========================================
// SALVAR COMPRA - CREATE / UPDATE
// ==========================================

async function salvarCompra(evento) {

    evento.preventDefault();

    const formulario = evento.target;

    const botao = formulario.querySelector(
        'button[type="submit"]'
    );

    const dados = Object.fromEntries(
        new FormData(formulario).entries()
    );

    const id = dados.id;

    delete dados.id;

    dados.excluida = formulario.elements
        .namedItem("excluida").checked;

    dados.valorEstimado =
        dados.valorEstimado === ""
            ? null
            : dados.valorEstimado;

    dados.valorHomologado =
        dados.valorHomologado === ""
            ? null
            : dados.valorHomologado;

    botao.disabled = true;

    formulario.querySelector(".erro-formulario")?.remove();

    try {

        await requisicao(

            id
                ? `${API}/compras/${id}`
                : `${API}/compras`,

            {

                method: id ? "PUT" : "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(dados)

            }

        );

        fecharModal();

        mostrarMensagem(

            id
                ? "Compra atualizada com sucesso!"
                : "Compra cadastrada com sucesso!"

        );

        await carregarCompras();

    } catch (erro) {

        mostrarErroFormulario(erro.message);

    } finally {

        botao.disabled = false;

    }

}

function fecharModal() {

    document.getElementById("modalCompra").close();

}


// ==========================================
// EXCLUIR COMPRA
// ==========================================

async function excluirCompra(id, pncp) {

    const confirmado = confirm(

        `Deseja realmente excluir a compra ${pncp}?\n\n` +

        "Os resultados de itens vinculados também serão " +

        "excluídos. Esta ação não pode ser desfeita."

    );

    if (!confirmado) return;

    try {

        const resultado = await requisicao(

            `${API}/compras/${id}`,

            {
                method: "DELETE"
            }

        );

        mostrarMensagem(

            resultado.mensagem ||
            "Compra excluída com sucesso!"

        );

        await carregarCompras();

    } catch (erro) {

        mostrarMensagem(erro.message, "erro");

    }

}


// ==========================================
// CONSULTAR FORNECEDORES
// ==========================================

async function consultarFornecedores(id) {

    try {

        const fornecedores = await requisicao(
            `${API}/compras/${id}/fornecedores`
        );

        const lista = document.getElementById(
            "listaFornecedores"
        );

        lista.replaceChildren();

        if (fornecedores.length === 0) {

            lista.textContent =
                "Nenhum fornecedor associado a esta compra.";

        } else {

            fornecedores.forEach(item => {

                const div = document.createElement("div");

                div.className = "fornecedor-item";

                const nome = document.createElement("strong");

                nome.textContent =
                    item.fornecedor || "Fornecedor não informado";

                const detalhes = document.createElement("p");

                detalhes.textContent =

                    `Item: ${item.numeroItem ?? "-"} | Valor: ` +

                    (item.valorTotal == null
                        ? "Não informado"
                        : moeda.format(item.valorTotal));

                div.append(nome, detalhes);

                lista.append(div);

            });

        }

        document.getElementById(
            "modalFornecedores"
        ).showModal();

    } catch (erro) {

        mostrarMensagem(erro.message, "erro");

    }

}


// ==========================================
// IMPORTAR ARQUIVOS CSV
// ==========================================

async function importarArquivo(evento) {

    evento.preventDefault();

    const formulario = evento.target;

    const tipo = document.getElementById(
        "tipoImportacao"
    ).value;

    const arquivo = document.getElementById(
        "arquivo"
    ).files[0];

    const resultado = document.getElementById(
        "resultadoImportacao"
    );

    const botao = formulario.querySelector(
        'button[type="submit"]'
    );

    limparMensagem();

    resultado.textContent = "";

    if (!arquivo) {

        mostrarMensagem(
            "Selecione um arquivo CSV.",
            "erro"
        );

        return;

    }

    if (!arquivo.name.toLowerCase().endsWith(".csv")) {

        mostrarMensagem(
            "Formato inválido. Selecione um arquivo CSV.",
            "erro"
        );

        return;

    }

    if (arquivo.size === 0) {

        mostrarMensagem(
            "O arquivo selecionado está vazio.",
            "erro"
        );

        return;

    }

    const dados = new FormData();

    dados.append("arquivo", arquivo);

    try {

        botao.disabled = true;

        mostrarMensagem(

            "Importando arquivo. Aguarde a conclusão do processamento.",

            "info"

        );

        const resposta = await requisicao(

            `${API}/importacao/${tipo}`,

            {

                method: "POST",

                body: dados

            }

        );

        resultado.textContent = [

            "RESULTADO DA IMPORTAÇÃO",

            "",

            `Registros lidos: ${numero.format(resposta.registrosLidos)}`,

            `Registros importados: ${numero.format(resposta.registrosImportados)}`,

            `Registros rejeitados: ${numero.format(resposta.registrosRejeitados)}`,

            `Registros duplicados: ${numero.format(resposta.registrosDuplicados)}`,

            "",

            "Ocorrências:",

            ...(resposta.erros?.length
                ? resposta.erros
                : resposta.registrosDuplicados > 0
                    ? ["Os registros duplicados não foram inseridos."]
                    : ["Nenhuma ocorrência informada."])

        ].join("\n");

        if (resposta.registrosRejeitados > 0) {

            mostrarMensagem(

                "Processamento concluído. Verifique os registros rejeitados e duplicados no resultado da importação.",

                "info"

            );

        } else {

            mostrarMensagem(

                "Arquivo importado com sucesso!",

                "sucesso"

            );

        }

    } catch (erro) {

        resultado.textContent = erro.message;

        mostrarMensagem(erro.message, "erro");

    } finally {

        botao.disabled = false;

    }

}
