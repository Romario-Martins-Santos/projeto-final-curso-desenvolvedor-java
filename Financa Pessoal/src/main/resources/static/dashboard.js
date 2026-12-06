let usuarioAtual = null;
let categoriasCache = [];
let meiosPagamentoCache = [];
let tagsCache = [];
let transacoesCache = [];
let ordenacaoAtual = { coluna: 'dataTransacao', direcao: 'desc' };

document.addEventListener('DOMContentLoaded', async () => {
    const hoje = new Date();
    const mesAtualIso = hoje.toISOString().slice(0, 7);
    const dataAtual = hoje.toISOString().slice(0, 10);

    document.getElementById('filtroMes').value = mesAtualIso;
    document.getElementById('dataTransacao').value = dataAtual;
    document.getElementById('mesReferencia').value = mesAtualIso;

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
    return Number(valor || 0).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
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
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ nome: input.value.trim() })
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
    const resp = await fetch(`/api/tags/${id}`, { method: 'DELETE' });
    if (resp.ok) {
        mostrarToast('Tag removida.');
        await carregarTags();
    } else {
        mostrarToast(await extrairErro(resp), 'erro');
    }
}

// 3. RESUMO MENSAL, ORDENAÇÃO E TRANSAÇÕES
async function carregarResumoETransacoes() {
    const mes = document.getElementById('filtroMes').value;
    if (!mes) return;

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
        aplicarFiltroTipo();
    }
}

async function listarTodasTransacoes() {
    document.getElementById('filtroMes').value = '';
    const resp = await fetch('/api/transacoes');
    if (resp.ok) {
        transacoesCache = await resp.json();
        aplicarFiltroTipo();
    }
}

function ordenarTransacoes(coluna) {
    if (ordenacaoAtual.coluna === coluna) {
        ordenacaoAtual.direcao = ordenacaoAtual.direcao === 'asc' ? 'desc' : 'asc';
    } else {
        ordenacaoAtual.coluna = coluna;
        ordenacaoAtual.direcao = 'asc';
    }
    aplicarFiltroTipo();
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
    document.querySelectorAll('th.sortable').forEach(th => {
        const icon = th.querySelector('.sort-icon');
        if (!icon) return;
        if (th.dataset.col === ordenacaoAtual.coluna) {
            icon.textContent = ordenacaoAtual.direcao === 'asc' ? '▲' : '▼';
        } else {
            icon.textContent = '';
        }
    });
}

function aplicarFiltroTipo() {
    const filtroTipo = document.getElementById('filtroTipo').value;
    const lista = filtroTipo
        ? transacoesCache.filter(t => t.tipo === filtroTipo)
        : [...transacoesCache];

    const { coluna, direcao } = ordenacaoAtual;
    const fator = direcao === 'asc' ? 1 : -1;

    lista.sort((a, b) => {
        const valA = obterValorOrdenacao(a, coluna);
        const valB = obterValorOrdenacao(b, coluna);

        if (typeof valA === 'number' && typeof valB === 'number') {
            return (valA - valB) * fator;
        }
        return String(valA).localeCompare(String(valB), 'pt-BR') * fator;
    });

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
        headers: { 'Content-Type': 'application/json' },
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
    window.scrollTo({ top: 0, behavior: 'smooth' });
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
    const resp = await fetch(`/api/transacoes/${id}`, { method: 'DELETE' });
    if (resp.ok) {
        mostrarToast('Transação excluída.');
        await carregarResumoETransacoes();
    } else {
        mostrarToast(await extrairErro(resp), 'erro');
    }
}

// 4. ÁREA ADMINISTRATIVA (CATEGORIAS, MEIOS E USUÁRIOS)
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
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ nome, tipo })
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
    const resp = await fetch(`/api/categorias/${id}`, { method: 'DELETE' });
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
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ nome })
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
    const resp = await fetch(`/api/meios-pagamento/${id}`, { method: 'DELETE' });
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
    const resp = await fetch(`/api/usuarios/${id}/perfil?perfil=${novoPerfil}`, { method: 'PATCH' });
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