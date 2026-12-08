let usuarioAtual = null;
let categoriasCache = [];
let meiosPagamentoCache = [];
let tagsCache = [];
let transacoesCache = [];
let transacoesFiltradasCache = [];
let resumoCategoriasCache = [];
let modoAnaliseModal = 'CATEGORIA';
let ordenacaoAtual = {coluna: 'dataTransacao', direcao: 'desc'};
let ordenacaoResumoCat = {coluna: 'total', direcao: 'desc'};
let chartEntradasSaidasInstance = null;
let chartGastosCategoriaInstance = null;

document.addEventListener('DOMContentLoaded', async () => {
    const hoje = new Date();
    const mesAtualIso = hoje.toISOString().slice(0, 7);
    const dataAtual = hoje.toISOString().slice(0, 10);

    document.getElementById('filtroMes').value = mesAtualIso;
    document.getElementById('dataTransacao').value = dataAtual;
    document.getElementById('mesReferencia').value = mesAtualIso;

    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape') {
            fecharModalCategorias();
            fecharModalImportacao();
        }
    });

    await carregarPerfil();
    await Promise.all([carregarCategorias(), carregarMeiosPagamento(), carregarTags()]);
    await carregarResumoETransacoes();
});

function mostrarToast(msg, tipo = 'ok') {
    const el = document.getElementById('toast');
    el.textContent = msg;
    el.className = `toast ${tipo}`;
    setTimeout(() => {
        el.className = 'toast';
    }, 4000);
}

function trocarAba(idAba, btn) {
    document.querySelectorAll('.tab-panel').forEach(p => p.classList.remove('active'));
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
    document.getElementById(idAba).classList.add('active');
    btn.classList.add('active');
}

function formatarMoeda(valor) {
    return Number(valor || 0).toLocaleString('pt-BR', {style: 'currency', currency: 'BRL'});
}

function formatarData(dataIso) {
    if (!dataIso) return '-';
    const [ano, mes, dia] = dataIso.split('-');
    return `${dia}/${mes}/${ano}`;
}

function formatarMesBr(mesIso) {
    if (!mesIso || !mesIso.includes('-')) return mesIso || '';
    const [ano, mes] = mesIso.split('-');
    return `${mes}/${ano}`;
}

function normalizarTexto(texto) {
    return String(texto || '')
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .toLowerCase()
        .trim();
}

function escapeHtml(texto) {
    return String(texto || '')
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

function sincronizarMesReferencia() {
    const dataVal = document.getElementById('dataTransacao').value;
    if (dataVal && dataVal.length >= 7) {
        document.getElementById('mesReferencia').value = dataVal.slice(0, 7);
    }
}

async function extrairErro(resposta) {
    try {
        const dados = await resposta.json();
        return dados.mensagem || dados.message || `Erro HTTP ${resposta.status}`;
    } catch {
        return `Erro HTTP ${resposta.status}`;
    }
}

// 1. PERFIL DO USUÁRIO LOGADO
async function carregarPerfil() {
    const resp = await fetch('/api/usuarios/me');
    if (!resp.ok) {
        window.location.href = '/index.html';
        return;
    }
    usuarioAtual = await resp.json();
    document.getElementById('userInfo').textContent = `${usuarioAtual.nome} (${usuarioAtual.email})`;
    const badge = document.getElementById('userRoleBadge');
    badge.textContent = usuarioAtual.perfil;

    if (usuarioAtual.perfil === 'ADMIN') {
        badge.classList.add('admin');
        document.getElementById('btnTabAdmin').classList.remove('hidden');
        document.getElementById('btnSwagger').classList.remove('hidden');
        carregarUsuariosAdmin();
    }
}

// 2. CATÁLOGOS E TAGS
async function carregarCategorias() {
    const resp = await fetch('/api/categorias');
    if (!resp.ok) return;
    categoriasCache = await resp.json();
    filtrarCategoriasPorTipo();
    renderizarAdminCategorias();

    const selectFiltroCat = document.getElementById('buscaCategoria');
    if (selectFiltroCat) {
        const atual = selectFiltroCat.value;
        selectFiltroCat.innerHTML = '<option value="">Todas</option>' +
            categoriasCache.map(c => `<option value="${c.id}">${c.nome}</option>`).join('');
        selectFiltroCat.value = atual;
    }
}

function filtrarCategoriasPorTipo() {
    const tipoSelecionado = document.getElementById('tipo').value;
    const select = document.getElementById('categoriaId');
    const filtradas = categoriasCache.filter(c => c.tipo === tipoSelecionado);
    const lista = filtradas.length > 0 ? filtradas : categoriasCache;

    select.innerHTML = lista.length === 0
        ? '<option value="">Nenhuma categoria cadastrada</option>'
        : lista.map(c => `<option value="${c.id}">${c.nome}</option>`).join('');
}

async function carregarMeiosPagamento() {
    const resp = await fetch('/api/meios-pagamento');
    if (!resp.ok) return;
    meiosPagamentoCache = await resp.json();
    const select = document.getElementById('meioPagamentoId');
    select.innerHTML = meiosPagamentoCache.length === 0
        ? '<option value="">Nenhum meio cadastrado</option>'
        : meiosPagamentoCache.map(m => `<option value="${m.id}">${m.nome}</option>`).join('');
    renderizarAdminMeios();

    const selectFiltroMeio = document.getElementById('buscaMeioPagamento');
    if (selectFiltroMeio) {
        const atual = selectFiltroMeio.value;
        selectFiltroMeio.innerHTML = '<option value="">Todos</option>' +
            meiosPagamentoCache.map(m => `<option value="${m.id}">${m.nome}</option>`).join('');
        selectFiltroMeio.value = atual;
    }
}

async function carregarTags() {
    const resp = await fetch('/api/tags');
    if (!resp.ok) return;
    tagsCache = await resp.json();

    const container = document.getElementById('listaTagsCheckboxes');
    container.innerHTML = tagsCache.length === 0
        ? '<span style="color:var(--muted); font-size:0.85rem;">Nenhuma tag criada ainda.</span>'
        : tagsCache.map(t => `
            <label class="tag-chip">
                <input type="checkbox" name="tagIds" value="${t.id}"> ${t.nome}
            </label>
        `).join('');

    const selectFiltroTag = document.getElementById('buscaTag');
    if (selectFiltroTag) {
        const atual = selectFiltroTag.value;
        selectFiltroTag.innerHTML = '<option value="">Todas</option>' +
            tagsCache.map(t => `<option value="${t.id}">${t.nome}</option>`).join('');
        selectFiltroTag.value = atual;
    }

    const tbody = document.getElementById('tbodyTags');
    tbody.innerHTML = tagsCache.map(t => `
        <tr>
            <td>${t.id}</td>
            <td>${t.nome}</td>
            <td><button class="danger-sm" onclick="excluirTag(${t.id})">Excluir</button></td>
        </tr>
    `).join('');
}

async function criarTag(e) {
    e.preventDefault();
    const input = document.getElementById('novaTagNome');
    const resp = await fetch('/api/tags', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({nome: input.value.trim()})
    });
    if (resp.ok) {
        input.value = '';
        mostrarToast('Tag criada com sucesso!');
        await carregarTags();
    } else {
        mostrarToast(await extrairErro(resp), 'erro');
    }
}

async function excluirTag(id) {
    const resp = await fetch(`/api/tags/${id}`, {method: 'DELETE'});
    if (resp.ok) {
        mostrarToast('Tag removida.');
        await carregarTags();
    } else {
        mostrarToast(await extrairErro(resp), 'erro');
    }
}

// 3. RESUMO MENSAL, FILTROS, ORDENAÇÃO E TRANSAÇÕES
async function carregarResumoETransacoes() {
    const mes = document.getElementById('filtroMes').value;
    if (!mes) {
        await listarTodasTransacoes();
        return;
    }

    const tituloResumo = document.querySelector('.summary-header h2');
    if (tituloResumo) tituloResumo.textContent = 'Resumo Mensal';

    const [respResumo, respTransacoes] = await Promise.all([
        fetch(`/api/transacoes/resumo?mesReferencia=${mes}`),
        fetch(`/api/transacoes?mesReferencia=${mes}`)
    ]);

    if (respResumo.ok) {
        const resumo = await respResumo.json();
        document.getElementById('cardEntradas').textContent = formatarMoeda(resumo.totalEntradas);
        document.getElementById('cardSaidas').textContent = formatarMoeda(resumo.totalSaidas);
        document.getElementById('cardSaldo').textContent = formatarMoeda(resumo.saldoMensal);
    }

    if (respTransacoes.ok) {
        transacoesCache = await respTransacoes.json();
        aplicarFiltros();
    }
}

async function listarTodasTransacoes() {
    document.getElementById('filtroMes').value = '';
    const campoMesTabela = document.getElementById('buscaMesCompetencia');
    if (campoMesTabela) campoMesTabela.value = '';

    const tituloResumo = document.querySelector('.summary-header h2');
    if (tituloResumo) tituloResumo.textContent = 'Resumo Geral (Todas)';

    const resp = await fetch('/api/transacoes');
    if (resp.ok) {
        transacoesCache = await resp.json();

        const totalEntradas = transacoesCache
            .filter(t => t.tipo === 'ENTRADA')
            .reduce((acc, t) => acc + Number(t.valor || 0), 0);
        const totalSaidas = transacoesCache
            .filter(t => t.tipo === 'SAIDA')
            .reduce((acc, t) => acc + Number(t.valor || 0), 0);

        document.getElementById('cardEntradas').textContent = formatarMoeda(totalEntradas);
        document.getElementById('cardSaidas').textContent = formatarMoeda(totalSaidas);
        document.getElementById('cardSaldo').textContent = formatarMoeda(totalEntradas - totalSaidas);

        aplicarFiltros();
    }
}

async function aoMudarFiltroMesCompetencia() {
    const mesComp = document.getElementById('buscaMesCompetencia')?.value || '';
    const filtroMesTopo = document.getElementById('filtroMes')?.value || '';

    if (mesComp && filtroMesTopo && filtroMesTopo !== mesComp) {
        document.getElementById('filtroMes').value = '';
        const resp = await fetch('/api/transacoes');
        if (resp.ok) {
            transacoesCache = await resp.json();
        }
    }
    aplicarFiltros();
}

async function voltarMesAtual() {
    const mesAtualIso = new Date().toISOString().slice(0, 7);
    document.getElementById('filtroMes').value = mesAtualIso;
    document.getElementById('buscaMesCompetencia').value = '';
    await carregarResumoETransacoes();
}

function limparFiltros() {
    document.getElementById('buscaDescricao').value = '';
    document.getElementById('buscaData').value = '';
    document.getElementById('buscaMesCompetencia').value = '';
    document.getElementById('buscaValor').value = '';
    document.getElementById('filtroTipo').value = '';
    document.getElementById('buscaCategoria').value = '';
    document.getElementById('buscaTag').value = '';
    document.getElementById('buscaMeioPagamento').value = '';
    document.getElementById('buscaBandeira').value = '';
    document.getElementById('buscaParcelamento').value = '';
    aplicarFiltros();
}

function ordenarTransacoes(coluna) {
    if (ordenacaoAtual.coluna === coluna) {
        ordenacaoAtual.direcao = ordenacaoAtual.direcao === 'asc' ? 'desc' : 'asc';
    } else {
        ordenacaoAtual.coluna = coluna;
        ordenacaoAtual.direcao = 'asc';
    }
    aplicarFiltros();
}

function obterValorOrdenacao(t, coluna) {
    switch (coluna) {
        case 'dataTransacao':
            return t.dataTransacao || '';
        case 'valor':
            return Number(t.valor || 0);
        case 'tipo':
            return t.tipo || '';
        case 'categoria':
            return t.categoria ? t.categoria.nome.toLowerCase() : '';
        case 'descricao':
            return (t.descricao || '').toLowerCase();
        case 'tags':
            return (t.tags || []).map(tag => tag.nome.toLowerCase()).sort().join(', ');
        case 'meioPagamento':
            return t.meioPagamento ? t.meioPagamento.nome.toLowerCase() : '';
        case 'bandeira':
            return (t.bandeira || '').toLowerCase();
        case 'mesReferencia':
            return t.mesReferencia || '';
        case 'parcela':
            return t.parcelaAtual ? (t.parcelaAtual * 1000 + (t.totalParcelas || 0)) : 0;
        default:
            return '';
    }
}

function atualizarIconesOrdenacao() {
    document.querySelectorAll('th.sortable[data-col]').forEach(th => {
        const icon = th.querySelector('.sort-icon');
        if (!icon) return;
        if (th.dataset.col === ordenacaoAtual.coluna) {
            icon.textContent = ordenacaoAtual.direcao === 'asc' ? '▲' : '▼';
        } else {
            icon.textContent = '';
        }
    });
}

function atualizarResumoFiltro(lista) {
    const el = document.getElementById('resumoFiltroInfo');
    if (!el) return;

    const totalEntradas = lista
        .filter(t => t.tipo === 'ENTRADA')
        .reduce((acc, t) => acc + Number(t.valor || 0), 0);
    const totalSaidas = lista
        .filter(t => t.tipo === 'SAIDA')
        .reduce((acc, t) => acc + Number(t.valor || 0), 0);

    const partes = [`${lista.length} lançamento(s)`];
    if (totalEntradas > 0) partes.push(`Entradas: ${formatarMoeda(totalEntradas)}`);
    if (totalSaidas > 0) partes.push(`Saídas: ${formatarMoeda(totalSaidas)}`);

    el.textContent = partes.join(' • ');
}

function aplicarFiltros() {
    const termoDesc = normalizarTexto(document.getElementById('buscaDescricao')?.value);
    const dataFiltro = document.getElementById('buscaData')?.value || '';
    const mesCompetencia = document.getElementById('buscaMesCompetencia')?.value || '';
    const valorRaw = (document.getElementById('buscaValor')?.value || '').trim();
    const filtroTipo = document.getElementById('filtroTipo')?.value || '';
    const categoriaId = document.getElementById('buscaCategoria')?.value || '';
    const tagId = document.getElementById('buscaTag')?.value || '';
    const meioId = document.getElementById('buscaMeioPagamento')?.value || '';
    const bandeira = document.getElementById('buscaBandeira')?.value || '';
    const parcelamento = document.getElementById('buscaParcelamento')?.value || '';

    const lista = transacoesCache.filter(t => {
        if (termoDesc && !normalizarTexto(t.descricao).includes(termoDesc)) {
            return false;
        }
        if (dataFiltro && t.dataTransacao !== dataFiltro) {
            return false;
        }
        if (mesCompetencia && (t.mesReferencia || '') !== mesCompetencia) {
            return false;
        }
        if (valorRaw !== '') {
            const valorNum = Number(valorRaw);
            const tValor = Number(t.valor || 0);
            const bateExato = !Number.isNaN(valorNum) && Math.abs(tValor - valorNum) < 0.01;
            const bateTexto = tValor.toFixed(2).includes(valorRaw.replace(',', '.'));
            if (!bateExato && !bateTexto) {
                return false;
            }
        }
        if (filtroTipo && t.tipo !== filtroTipo) {
            return false;
        }
        if (categoriaId && (!t.categoria || String(t.categoria.id) !== categoriaId)) {
            return false;
        }
        if (tagId && !(t.tags || []).some(tag => String(tag.id) === tagId)) {
            return false;
        }
        if (meioId && (!t.meioPagamento || String(t.meioPagamento.id) !== meioId)) {
            return false;
        }
        if (bandeira && (t.bandeira || '') !== bandeira) {
            return false;
        }
        if (parcelamento === 'PARCELADO' && !(t.totalParcelas && t.totalParcelas > 1)) {
            return false;
        }
        if (parcelamento === 'AVISTA' && (t.totalParcelas && t.totalParcelas > 1)) {
            return false;
        }
        return true;
    });

    const {coluna, direcao} = ordenacaoAtual;
    const fator = direcao === 'asc' ? 1 : -1;

    lista.sort((a, b) => {
        const valA = obterValorOrdenacao(a, coluna);
        const valB = obterValorOrdenacao(b, coluna);

        if (typeof valA === 'number' && typeof valB === 'number') {
            return (valA - valB) * fator;
        }
        return String(valA).localeCompare(String(valB), 'pt-BR') * fator;
    });

    transacoesFiltradasCache = [...lista];
    atualizarResumoFiltro(lista);
    atualizarIconesOrdenacao();
    renderizarTabelaTransacoes(lista);
}

function renderizarTabelaTransacoes(lista) {
    const tbody = document.getElementById('tbodyTransacoes');
    if (lista.length === 0) {
        tbody.innerHTML = '<tr><td colspan="11" style="text-align:center; color:var(--muted);">Nenhuma transação encontrada para o filtro selecionado.</td></tr>';
        return;
    }

    tbody.innerHTML = lista.map(t => {
        const classeValor = t.tipo === 'ENTRADA' ? 'entrada' : 'saida';
        const sinal = t.tipo === 'ENTRADA' ? '+' : '-';
        const tipoTexto = t.tipo === 'ENTRADA' ? 'Entrada' : 'Saída';
        const tagsHtml = (t.tags || []).map(tag => `<span class="pill-tag">${tag.nome}</span>`).join('');
        const parcelaTexto = (t.parcelaAtual && t.totalParcelas)
            ? `${t.parcelaAtual}/${t.totalParcelas}`
            : (t.parcelaAtual ? `${t.parcelaAtual}` : '-');

        return `
            <tr>
                <td class="nowrap">${formatarData(t.dataTransacao)}</td>
                <td class="${classeValor} nowrap" style="font-weight:700;">${sinal} ${formatarMoeda(t.valor)}</td>
                <td>${tipoTexto}</td>
                <td>${t.categoria ? t.categoria.nome : '-'}</td>
                <td>${t.descricao || '-'}</td>
                <td>${tagsHtml || '-'}</td>
                <td>${t.meioPagamento ? t.meioPagamento.nome : '-'}</td>
                <td>${t.bandeira || '-'}</td>
                <td class="nowrap">${formatarMesBr(t.mesReferencia)}</td>
                <td class="nowrap">${parcelaTexto}</td>
                <td class="nowrap">
                    <button class="edit-sm" onclick="prepararEdicaoTransacao(${t.id})">Editar</button>
                    <button class="danger-sm" onclick="excluirTransacao(${t.id})">Excluir</button>
                </td>
            </tr>
        `;
    }).join('');
}

// 4. MODAL GRÁFICO: TOTAIS E ANÁLISE POR CATEGORIA OU TAG
function abrirModalCategorias() {
    const modal = document.getElementById('modalCategorias');
    if (!modal) return;

    modoAnaliseModal = 'CATEGORIA';

    const subtitulo = document.getElementById('modalCategoriasSubtitulo');
    if (subtitulo) {
        subtitulo.textContent = `${transacoesFiltradasCache.length} lançamento(s) filtrado(s)`;
    }

    atualizarInterfaceModoAnalise();
    resumoCategoriasCache = calcularResumoConsolidado();
    ordenacaoResumoCat = {coluna: 'total', direcao: 'desc'};

    modal.classList.remove('hidden');
    document.body.style.overflow = 'hidden';

    renderizarTabelaResumoCategorias();
    renderizarGraficosCategorias();
}

function alternarModoAnalise(modo) {
    if (modoAnaliseModal === modo) return;
    modoAnaliseModal = modo;

    atualizarInterfaceModoAnalise();
    resumoCategoriasCache = calcularResumoConsolidado();
    ordenacaoResumoCat = {coluna: 'total', direcao: 'desc'};

    renderizarTabelaResumoCategorias();
    renderizarGraficosCategorias();
}

function atualizarInterfaceModoAnalise() {
    const porTag = modoAnaliseModal === 'TAG';

    document.getElementById('btnModoCategoria')?.classList.toggle('active', !porTag);
    document.getElementById('btnModoTag')?.classList.toggle('active', porTag);

    const tituloModal = document.getElementById('modalAnaliseTitulo');
    if (tituloModal) {
        tituloModal.textContent = porTag
            ? '📊 Totais e Análise por Tag'
            : '📊 Totais e Análise por Categoria';
    }

    const tituloRosca = document.getElementById('tituloGraficoRosca');
    if (tituloRosca) {
        tituloRosca.textContent = porTag
            ? '🍩 Gastos por Tag (Saídas)'
            : '🍩 Gastos por Categoria (Saídas)';
    }

    const thColuna = document.getElementById('thColunaAgrupamento');
    if (thColuna) {
        thColuna.textContent = porTag ? 'Tag' : 'Categoria';
    }

    const notaTags = document.getElementById('notaMultiplasTags');
    if (notaTags) {
        notaTags.classList.toggle('hidden', !porTag);
    }
}

function calcularResumoConsolidado() {
    const mapaConsolidado = new Map();

    transacoesFiltradasCache.forEach(t => {
        const valor = Number(t.valor || 0);

        if (modoAnaliseModal === 'TAG') {
            const listaTags = (t.tags && t.tags.length > 0)
                ? t.tags
                : [{nome: 'Sem Tag'}];

            listaTags.forEach(tag => {
                const nomeTag = tag.nome || 'Sem Tag';
                const chave = `${nomeTag}__${t.tipo}`;
                if (!mapaConsolidado.has(chave)) {
                    mapaConsolidado.set(chave, {
                        nome: nomeTag,
                        tipo: t.tipo,
                        total: 0
                    });
                }
                mapaConsolidado.get(chave).total += valor;
            });
        } else {
            const nomeCat = t.categoria ? t.categoria.nome : 'Não Identificado';
            const chave = `${nomeCat}__${t.tipo}`;
            if (!mapaConsolidado.has(chave)) {
                mapaConsolidado.set(chave, {
                    nome: nomeCat,
                    tipo: t.tipo,
                    total: 0
                });
            }
            mapaConsolidado.get(chave).total += valor;
        }
    });

    return Array.from(mapaConsolidado.values());
}

function fecharModalCategorias() {
    const modal = document.getElementById('modalCategorias');
    if (!modal) return;
    modal.classList.add('hidden');
    document.body.style.overflow = '';
}

function ordenarResumoCategorias(coluna) {
    if (ordenacaoResumoCat.coluna === coluna) {
        ordenacaoResumoCat.direcao = ordenacaoResumoCat.direcao === 'asc' ? 'desc' : 'asc';
    } else {
        ordenacaoResumoCat.coluna = coluna;
        ordenacaoResumoCat.direcao = coluna === 'total' ? 'desc' : 'asc';
    }
    renderizarTabelaResumoCategorias();
}

function renderizarTabelaResumoCategorias() {
    const tbody = document.getElementById('tbodyResumoCategorias');
    if (!tbody) return;

    const {coluna, direcao} = ordenacaoResumoCat;
    const fator = direcao === 'asc' ? 1 : -1;

    const listaOrdenada = [...resumoCategoriasCache].sort((a, b) => {
        if (coluna === 'total') {
            return (a.total - b.total) * fator;
        }
        return String(a[coluna]).localeCompare(String(b[coluna]), 'pt-BR') * fator;
    });

    document.querySelectorAll('th.sortable[data-col-modal]').forEach(th => {
        const icon = th.querySelector('.sort-icon-modal');
        if (!icon) return;
        if (th.dataset.colModal === coluna) {
            icon.textContent = direcao === 'asc' ? '▲' : '▼';
        } else {
            icon.textContent = '';
        }
    });

    if (listaOrdenada.length === 0) {
        tbody.innerHTML = '<tr><td colspan="3" style="text-align:center; color:var(--muted);">Nenhum lançamento encontrado para os filtros aplicados.</td></tr>';
        return;
    }

    tbody.innerHTML = listaOrdenada.map(item => {
        const isEntrada = item.tipo === 'ENTRADA';
        const pillClass = isEntrada ? 'entrada' : 'saida';
        const tipoLabel = isEntrada ? 'Entrada' : 'Saída';

        let nomeHtml = item.nome;
        if (modoAnaliseModal === 'TAG') {
            nomeHtml = item.nome === 'Sem Tag'
                ? '<span style="color:var(--muted); font-style:italic;">Sem Tag</span>'
                : `<span class="pill-tag" style="font-size:0.82rem;">${item.nome}</span>`;
        }

        return `
            <tr>
                <td style="font-weight:600;">${nomeHtml}</td>
                <td><span class="tipo-pill ${pillClass}">${tipoLabel}</span></td>
                <td class="text-right nowrap" style="font-weight:700;">${formatarMoeda(item.total)}</td>
            </tr>
        `;
    }).join('');
}

function renderizarGraficosCategorias() {
    if (typeof Chart === 'undefined') return;

    if (chartEntradasSaidasInstance) {
        chartEntradasSaidasInstance.destroy();
        chartEntradasSaidasInstance = null;
    }
    if (chartGastosCategoriaInstance) {
        chartGastosCategoriaInstance.destroy();
        chartGastosCategoriaInstance = null;
    }

    const totalEntradas = transacoesFiltradasCache
        .filter(t => t.tipo === 'ENTRADA')
        .reduce((acc, t) => acc + Number(t.valor || 0), 0);

    const totalSaidas = transacoesFiltradasCache
        .filter(t => t.tipo === 'SAIDA')
        .reduce((acc, t) => acc + Number(t.valor || 0), 0);

    // 1. Gráfico de Barras: Entradas vs. Saídas
    const ctxBarras = document.getElementById('chartEntradasSaidas');
    if (ctxBarras) {
        chartEntradasSaidasInstance = new Chart(ctxBarras, {
            type: 'bar',
            data: {
                labels: ['Entradas', 'Saídas'],
                datasets: [{
                    data: [totalEntradas, totalSaidas],
                    backgroundColor: ['rgba(74, 222, 128, 0.85)', 'rgba(249, 115, 22, 0.9)'],
                    borderColor: ['#4ade80', '#f97316'],
                    borderWidth: 1,
                    borderRadius: 6,
                    maxBarThickness: 120
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: {display: false},
                    tooltip: {
                        backgroundColor: '#1e293b',
                        titleColor: '#f8fafc',
                        bodyColor: '#f8fafc',
                        borderColor: '#334155',
                        borderWidth: 1,
                        callbacks: {
                            label: (ctx) => ` ${formatarMoeda(ctx.raw)}`
                        }
                    }
                },
                scales: {
                    x: {
                        ticks: {color: '#cbd5e1', font: {weight: '600'}},
                        grid: {color: 'rgba(51, 65, 85, 0.45)'}
                    },
                    y: {
                        beginAtZero: true,
                        ticks: {
                            color: '#94a3b8',
                            callback: (val) => Number(val).toLocaleString('pt-BR')
                        },
                        grid: {color: 'rgba(51, 65, 85, 0.45)'}
                    }
                }
            }
        });
    }

    // 2. Gráfico de Rosca: Gastos por Categoria ou Tag (Saídas)
    const saidasAgrupadas = resumoCategoriasCache
        .filter(item => item.tipo === 'SAIDA' && item.total > 0)
        .sort((a, b) => b.total - a.total);

    const ctxRosca = document.getElementById('chartGastosCategoria');
    const msgSemSaidas = document.getElementById('msgSemSaidasChart');

    if (saidasAgrupadas.length === 0) {
        if (ctxRosca) ctxRosca.classList.add('hidden');
        if (msgSemSaidas) msgSemSaidas.classList.remove('hidden');
        return;
    }

    if (ctxRosca) ctxRosca.classList.remove('hidden');
    if (msgSemSaidas) msgSemSaidas.classList.add('hidden');

    const somaFatias = saidasAgrupadas.reduce((acc, s) => acc + s.total, 0);

    const paletaCores = [
        '#fb7185', '#38bdf8', '#c084fc', '#fbbf24', '#2dd4bf',
        '#818cf8', '#fb923c', '#34d399', '#f472b6', '#60a5fa',
        '#a78bfa', '#facc15'
    ];

    chartGastosCategoriaInstance = new Chart(ctxRosca, {
        type: 'doughnut',
        data: {
            labels: saidasAgrupadas.map(s => s.nome),
            datasets: [{
                data: saidasAgrupadas.map(s => s.total),
                backgroundColor: saidasAgrupadas.map((_, idx) => paletaCores[idx % paletaCores.length]),
                borderColor: '#0f172a',
                borderWidth: 2
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            cutout: '56%',
            plugins: {
                legend: {
                    position: 'right',
                    labels: {
                        color: '#cbd5e1',
                        boxWidth: 14,
                        padding: 12,
                        font: {size: 12}
                    }
                },
                tooltip: {
                    backgroundColor: '#1e293b',
                    titleColor: '#f8fafc',
                    bodyColor: '#f8fafc',
                    borderColor: '#334155',
                    borderWidth: 1,
                    callbacks: {
                        label: (ctx) => {
                            const valor = Number(ctx.raw || 0);
                            const perc = somaFatias > 0 ? ((valor / somaFatias) * 100).toFixed(1) : '0.0';
                            return ` ${ctx.label}: ${formatarMoeda(valor)} (${perc}%)`;
                        }
                    }
                }
            }
        }
    });
}

async function salvarTransacao(e) {
    e.preventDefault();
    const id = document.getElementById('transacaoId').value;
    const tagIds = Array.from(document.querySelectorAll('input[name="tagIds"]:checked'))
        .map(cb => Number(cb.value));

    const parcelaAtualVal = document.getElementById('parcelaAtual').value;
    const totalParcelasVal = document.getElementById('totalParcelas').value;

    const payload = {
        dataTransacao: document.getElementById('dataTransacao').value,
        descricao: document.getElementById('descricao').value.trim() || null,
        valor: Number(document.getElementById('valor').value),
        tipo: document.getElementById('tipo').value,
        mesReferencia: document.getElementById('mesReferencia').value,
        bandeira: document.getElementById('bandeira').value.trim() || null,
        parcelaAtual: parcelaAtualVal ? Number(parcelaAtualVal) : null,
        totalParcelas: totalParcelasVal ? Number(totalParcelasVal) : null,
        categoriaId: Number(document.getElementById('categoriaId').value),
        meioPagamentoId: Number(document.getElementById('meioPagamentoId').value),
        tagIds: tagIds
    };

    const url = id ? `/api/transacoes/${id}` : '/api/transacoes';
    const method = id ? 'PUT' : 'POST';

    const resp = await fetch(url, {
        method,
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(payload)
    });

    if (resp.ok) {
        mostrarToast(id ? 'Transação atualizada!' : 'Transação registrada com sucesso!');
        limparFormularioTransacao();
        if (!document.getElementById('filtroMes').value) {
            document.getElementById('filtroMes').value = payload.mesReferencia;
        }
        await carregarResumoETransacoes();
    } else {
        mostrarToast(await extrairErro(resp), 'erro');
    }
}

function prepararEdicaoTransacao(id) {
    const t = transacoesCache.find(item => item.id === id);
    if (!t) return;

    document.getElementById('transacaoId').value = t.id;
    document.getElementById('tipo').value = t.tipo;
    filtrarCategoriasPorTipo();

    document.getElementById('dataTransacao').value = t.dataTransacao;
    document.getElementById('mesReferencia').value = t.mesReferencia || '';
    document.getElementById('valor').value = t.valor;
    if (t.categoria) document.getElementById('categoriaId').value = t.categoria.id;
    if (t.meioPagamento) document.getElementById('meioPagamentoId').value = t.meioPagamento.id;
    document.getElementById('descricao').value = t.descricao || '';
    document.getElementById('bandeira').value = t.bandeira || '';
    document.getElementById('parcelaAtual').value = t.parcelaAtual || '';
    document.getElementById('totalParcelas').value = t.totalParcelas || '';

    const idsMarcados = new Set((t.tags || []).map(tag => tag.id));
    document.querySelectorAll('input[name="tagIds"]').forEach(cb => {
        cb.checked = idsMarcados.has(Number(cb.value));
    });

    document.getElementById('formTitulo').textContent = `Editando Transação #${t.id}`;
    document.getElementById('btnSalvarTransacao').textContent = 'Salvar Alterações';
    document.getElementById('btnCancelarEdicao').classList.remove('hidden');
    window.scrollTo({top: 0, behavior: 'smooth'});
}

function limparFormularioTransacao() {
    document.getElementById('transacaoId').value = '';
    document.getElementById('descricao').value = '';
    document.getElementById('valor').value = '';
    document.getElementById('bandeira').value = '';
    document.getElementById('parcelaAtual').value = '';
    document.getElementById('totalParcelas').value = '';
    document.querySelectorAll('input[name="tagIds"]').forEach(cb => cb.checked = false);

    document.getElementById('formTitulo').textContent = 'Nova Transação';
    document.getElementById('btnSalvarTransacao').textContent = 'Registrar Transação';
    document.getElementById('btnCancelarEdicao').classList.add('hidden');
}

async function excluirTransacao(id) {
    if (!confirm('Deseja realmente excluir esta transação?')) return;
    const resp = await fetch(`/api/transacoes/${id}`, {method: 'DELETE'});
    if (resp.ok) {
        mostrarToast('Transação excluída.');
        await carregarResumoETransacoes();
    } else {
        mostrarToast(await extrairErro(resp), 'erro');
    }
}

// 5. ÁREA ADMINISTRATIVA (CATEGORIAS, MEIOS E USUÁRIOS)
function renderizarAdminCategorias() {
    const tbody = document.getElementById('tbodyAdminCategorias');
    if (!tbody) return;
    tbody.innerHTML = categoriasCache.map(c => `
        <tr>
            <td>${c.nome}</td>
            <td>${c.tipo}</td>
            <td><button class="danger-sm" onclick="excluirCategoria(${c.id})">Excluir</button></td>
        </tr>
    `).join('');
}

async function criarCategoria(e) {
    e.preventDefault();
    const nome = document.getElementById('novaCatNome').value.trim();
    const tipo = document.getElementById('novaCatTipo').value;
    const resp = await fetch('/api/categorias', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({nome, tipo})
    });
    if (resp.ok) {
        document.getElementById('novaCatNome').value = '';
        mostrarToast('Categoria cadastrada!');
        await carregarCategorias();
    } else {
        mostrarToast(await extrairErro(resp), 'erro');
    }
}

async function excluirCategoria(id) {
    const resp = await fetch(`/api/categorias/${id}`, {method: 'DELETE'});
    if (resp.ok) {
        mostrarToast('Categoria excluída.');
        await carregarCategorias();
    } else {
        mostrarToast(await extrairErro(resp), 'erro');
    }
}

function renderizarAdminMeios() {
    const tbody = document.getElementById('tbodyAdminMeios');
    if (!tbody) return;
    tbody.innerHTML = meiosPagamentoCache.map(m => `
        <tr>
            <td>${m.nome}</td>
            <td><button class="danger-sm" onclick="excluirMeioPagamento(${m.id})">Excluir</button></td>
        </tr>
    `).join('');
}

async function criarMeioPagamento(e) {
    e.preventDefault();
    const nome = document.getElementById('novoMeioNome').value.trim();
    const resp = await fetch('/api/meios-pagamento', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({nome})
    });
    if (resp.ok) {
        document.getElementById('novoMeioNome').value = '';
        mostrarToast('Meio de pagamento cadastrado!');
        await carregarMeiosPagamento();
    } else {
        mostrarToast(await extrairErro(resp), 'erro');
    }
}

async function excluirMeioPagamento(id) {
    const resp = await fetch(`/api/meios-pagamento/${id}`, {method: 'DELETE'});
    if (resp.ok) {
        mostrarToast('Meio de pagamento excluído.');
        await carregarMeiosPagamento();
    } else {
        mostrarToast(await extrairErro(resp), 'erro');
    }
}

async function carregarUsuariosAdmin() {
    const resp = await fetch('/api/usuarios');
    if (!resp.ok) return;
    const usuarios = await resp.json();
    const tbody = document.getElementById('tbodyAdminUsuarios');
    tbody.innerHTML = usuarios.map(u => {
        const proximoPerfil = u.perfil === 'ADMIN' ? 'CLIENTE' : 'ADMIN';
        return `
            <tr>
                <td>${u.id}</td>
                <td>${u.nome}</td>
                <td>${u.email}</td>
                <td><span class="badge ${u.perfil === 'ADMIN' ? 'admin' : ''}">${u.perfil}</span></td>
                <td>
                    <button class="edit-sm" onclick="alterarPerfilUsuario(${u.id}, '${proximoPerfil}')">
                        Tornar ${proximoPerfil}
                    </button>
                </td>
            </tr>
        `;
    }).join('');
}

async function alterarPerfilUsuario(id, novoPerfil) {
    const resp = await fetch(`/api/usuarios/${id}/perfil?perfil=${novoPerfil}`, {method: 'PATCH'});
    if (resp.ok) {
        mostrarToast(`Perfil atualizado para ${novoPerfil}!`);
        await carregarUsuariosAdmin();
        if (usuarioAtual && usuarioAtual.id === id) {
            await carregarPerfil();
        }
    } else {
        mostrarToast(await extrairErro(resp), 'erro');
    }
}

// 6. INTEGRAÇÃO COM PLANILHAS EXCEL (.XLSX)
function abrirModalImportacao() {
    const modal = document.getElementById('modalImportacao');
    if (!modal) return;

    const input = document.getElementById('inputPlanilhaExcel');
    if (input) input.value = '';

    const resultado = document.getElementById('resultadoImportacao');
    if (resultado) {
        resultado.className = 'import-result hidden';
        resultado.innerHTML = '';
    }

    modal.classList.remove('hidden');
    document.body.style.overflow = 'hidden';
}

function fecharModalImportacao() {
    const modal = document.getElementById('modalImportacao');
    if (!modal) return;
    modal.classList.add('hidden');
    document.body.style.overflow = '';
}

async function baixarArquivoExcel(url, nomePadrao) {
    try {
        const resp = await fetch(url);
        if (!resp.ok) {
            mostrarToast(await extrairErro(resp), 'erro');
            return;
        }

        const blob = await resp.blob();
        const disposition = resp.headers.get('Content-Disposition') || '';
        const match = disposition.match(/filename\*?=(?:UTF-8'')?"?([^";\n]+)"?/i);
        const nomeArquivo = match ? decodeURIComponent(match[1]) : nomePadrao;

        const linkUrl = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = linkUrl;
        a.download = nomeArquivo;
        document.body.appendChild(a);
        a.click();
        a.remove();
        window.URL.revokeObjectURL(linkUrl);

        mostrarToast(`Arquivo "${nomeArquivo}" baixado com sucesso!`);
    } catch {
        mostrarToast('Erro ao gerar o arquivo Excel.', 'erro');
    }
}

async function baixarPlanilhaModelo() {
    await baixarArquivoExcel('/api/transacoes/planilha/modelo', 'modelo_importacao_transacoes.xlsx');
}

async function exportarPlanilhaExcel() {
    const params = new URLSearchParams();
    const mes = document.getElementById('buscaMesCompetencia')?.value || document.getElementById('filtroMes')?.value || '';
    const tipo = document.getElementById('filtroTipo')?.value || '';
    const categoriaId = document.getElementById('buscaCategoria')?.value || '';
    const tagId = document.getElementById('buscaTag')?.value || '';

    if (mes) params.append('mesReferencia', mes);
    if (tipo) params.append('tipo', tipo);
    if (categoriaId) params.append('categoriaId', categoriaId);
    if (tagId) params.append('tagId', tagId);

    const queryString = params.toString();
    const url = queryString
        ? `/api/transacoes/planilha/exportar?${queryString}`
        : '/api/transacoes/planilha/exportar';

    await baixarArquivoExcel(url, 'movimentacoes.xlsx');
}

async function importarPlanilhaExcel() {
    const input = document.getElementById('inputPlanilhaExcel');
    const btn = document.getElementById('btnExecutarImportacao');
    const resultadoEl = document.getElementById('resultadoImportacao');

    if (!input || !input.files || input.files.length === 0) {
        mostrarToast('Selecione um arquivo Excel (.xlsx) antes de importar.', 'erro');
        return;
    }

    const arquivo = input.files[0];
    if (!arquivo.name.toLowerCase().endsWith('.xlsx')) {
        mostrarToast('Formato inválido. Selecione uma planilha .xlsx.', 'erro');
        return;
    }

    const formData = new FormData();
    formData.append('arquivo', arquivo);

    btn.disabled = true;
    const textoOriginal = btn.textContent;
    btn.textContent = 'Importando...';

    try {
        const resp = await fetch('/api/transacoes/planilha/importar', {
            method: 'POST',
            body: formData
        });

        if (!resp.ok) {
            const msgErro = await extrairErro(resp);
            resultadoEl.className = 'import-result erro';
            resultadoEl.innerHTML = `<strong>Falha na importação:</strong> ${escapeHtml(msgErro)}`;
            mostrarToast(msgErro, 'erro');
            return;
        }

        const dados = await resp.json();
        const temErros = dados.erros && dados.erros.length > 0;

        if (dados.totalImportadas > 0 && !temErros) {
            resultadoEl.className = 'import-result ok';
        } else if (dados.totalImportadas > 0) {
            resultadoEl.className = 'import-result parcial';
        } else {
            resultadoEl.className = 'import-result erro';
        }

        let html = `<strong>${escapeHtml(dados.mensagem)}</strong>`;
        html += `<div style="margin-top:0.35rem; font-size:0.82rem; opacity:0.9;">Linhas processadas: ${dados.totalLinhasLidas} • Importadas: ${dados.totalImportadas}</div>`;

        if (temErros) {
            const itensErro = dados.erros.map(err => `<li>${escapeHtml(err)}</li>`).join('');
            html += `<ul class="import-errors-list">${itensErro}</ul>`;
        }

        resultadoEl.innerHTML = html;

        if (dados.totalImportadas > 0) {
            mostrarToast(`${dados.totalImportadas} lançamento(s) importado(s)!`);
            await carregarTags();
            if (document.getElementById('filtroMes').value) {
                await carregarResumoETransacoes();
            } else {
                await listarTodasTransacoes();
            }
        }
    } catch {
        mostrarToast('Erro de comunicação ao enviar a planilha.', 'erro');
    } finally {
        btn.disabled = false;
        btn.textContent = textoOriginal;
    }
}