const API_CATEGORIE = '/api/categorie';
const API_SPESE = '/api/spese';

const listaCategorieEl = document.getElementById('lista-categorie');
const formCategoriaEl = document.getElementById('form-categoria');
const nomeEl = document.getElementById('nome');
const messaggioEl = document.getElementById('messaggio');

const listaSpeseEl = document.getElementById('lista-spese');
const formSpesaEl = document.getElementById('form-spesa');
const descrizioneEl = document.getElementById('descrizione');
const importoEl = document.getElementById('importo');
const dataEl = document.getElementById('data');
const categoriaSpesaEl = document.getElementById('categoria-spesa');
const messaggioSpesaEl = document.getElementById('messaggio-spesa');
const totaleSpeseEl = document.getElementById('totale-spese');

// ------------------------------------------------------------------
// Sicurezza (CSRF)
// ------------------------------------------------------------------

// Restituisce il valore di un cookie, oppure stringa vuota
function leggiCookie(nome) {
    const riga = document.cookie.split('; ').find(c => c.startsWith(nome + '='));
    return riga ? decodeURIComponent(riga.substring(nome.length + 1)) : '';
}

// Come fetch, ma aggiunge l'header con il CSRF token.
// Va usata per le richieste che modificano dati (POST, DELETE)
function fetchConCsrf(url, opzioni = {}) {
    return fetch(url, {
        ...opzioni,
        headers: {
            ...opzioni.headers, // mantiene per esempio Content-Type
            'X-XSRF-TOKEN': leggiCookie('XSRF-TOKEN')
        }
    });
}
// ------------------------------------------------------------------
// Logout
// ------------------------------------------------------------------
async function logout() {
    try {
        // Deve essere una POST + CSRF token
        await fetchConCsrf('/logout', {
            method: 'POST'
        });
    } catch (err) {
        console.error('Errore durante il logout', err);
    } finally {
        // Forziamo il ritorno alla home (Spring farà il redirect al login)
        window.location.href = '/';
    }
}
// Carica categorie e spese all'avvio
document.addEventListener('DOMContentLoaded', async () => {
    // la data di oggi come valore iniziale del campo data
    dataEl.value = new Date().toISOString().slice(0, 10);
    await caricaCategorie();
    await caricaSpese();
});

// ------------------------------------------------------------------
// Spese
// ------------------------------------------------------------------

formSpesaEl.addEventListener('submit', async (e) => {
    e.preventDefault();

    const descrizione = descrizioneEl.value.trim();
    const importo = importoEl.value;
    const data = dataEl.value;
    const categoriaId = categoriaSpesaEl.value;

    if (!importo || !data || !categoriaId) {
        mostraMessaggioSpesa('Compila importo, data e categoria', true);
        return;
    }

    try {
        const res = await fetchConCsrf(API_SPESE, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                descrizione: descrizione || null,
                importo: Number(importo),
                data,
                categoriaId: Number(categoriaId)
            })
        });

        if (!res.ok) {
            const err = await res.json();
            mostraMessaggioSpesa(err.message || 'Errore durante la creazione', true);
            return;
        }

        descrizioneEl.value = '';
        importoEl.value = '';
        mostraMessaggioSpesa('Spesa aggiunta', false);
        await caricaSpese();
    } catch (err) {
        mostraMessaggioSpesa('Errore di rete', true);
    }
});

async function caricaSpese() {
    try {
        const res = await fetch(API_SPESE);
        const spese = await res.json();
        renderSpese(spese);
    } catch (err) {
        listaSpeseEl.innerHTML = '<li class="vuoto">Impossibile caricare le spese</li>';
        totaleSpeseEl.textContent = '';
    }
}

function renderSpese(spese) {
    if (!spese || spese.length === 0) {
        listaSpeseEl.innerHTML = '<li class="vuoto">Nessuna spesa presente</li>';
        totaleSpeseEl.textContent = '';
        return;
    }

    // totale di tutte le spese, formattato in euro
    const totale = spese.reduce((somma, s) => somma + Number(s.importo), 0);
    totaleSpeseEl.textContent = 'Totale: ' + formattaEuro(totale);

    listaSpeseEl.innerHTML = spese
        .map(s => `
            <li>
                <span class="dettagli">
                    <span class="riga-alta">
                        <strong>${escapeHtml(s.descrizione || 'Senza descrizione')}</strong>
                        <span class="importo">${formattaEuro(s.importo)}</span>
                    </span>
                    <span class="riga-bassa">
                        ${formattaData(s.data)} · ${escapeHtml(s.categoria ? s.categoria.nome : 'Senza categoria')}
                    </span>
                </span>
                <button class="elimina" onclick="eliminaSpesa(${s.id})">Elimina</button>
            </li>
        `)
        .join('');
}

async function eliminaSpesa(id) {
    if (!confirm('Eliminare questa spesa?')) return;

    try {
        const res = await fetchConCsrf(`${API_SPESE}/${id}`, { method: 'DELETE' });
        if (!res.ok) {
            mostraMessaggioSpesa('Errore durante l\'eliminazione', true);
            return;
        }
        mostraMessaggioSpesa('Spesa eliminata', false);
        await caricaSpese();
    } catch (err) {
        mostraMessaggioSpesa('Errore di rete', true);
    }
}

function formattaEuro(valore) {
    return new Intl.NumberFormat('it-IT', { style: 'currency', currency: 'EUR' })
        .format(Number(valore));
}

// la data arriva come "2026-12-20": la mostriamo come "20/12/2026"
function formattaData(dataIso) {
    if (!dataIso) return '';
    const [anno, mese, giorno] = dataIso.split('-');
    return `${giorno}/${mese}/${anno}`;
}

function escapeHtml(testo) {
    return String(testo)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;');
}

function mostraMessaggioSpesa(testo, isErrore) {
    mostraTesto(messaggioSpesaEl, testo, isErrore);
}

// ------------------------------------------------------------------
// Categorie
// ------------------------------------------------------------------

formCategoriaEl.addEventListener('submit', async (e) => {
    e.preventDefault();
    const nome = nomeEl.value.trim();
    if (!nome) return;

    try {
        const res = await fetchConCsrf(API_CATEGORIE, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ nome })
        });

        if (!res.ok) {
            const err = await res.json();
            mostraTesto(messaggioEl, err.message || 'Errore durante la creazione', true);
            return;
        }

        nomeEl.value = '';
        mostraTesto(messaggioEl, 'Categoria aggiunta', false);
        await caricaCategorie();
    } catch (err) {
        mostraTesto(messaggioEl, 'Errore di rete', true);
    }
});

async function caricaCategorie() {
    try {
        const res = await fetch(API_CATEGORIE);
        const categorie = await res.json();
        renderCategorie(categorie);
        renderOpzioniCategorie(categorie);
    } catch (err) {
        listaCategorieEl.innerHTML = '<li class="vuoto">Impossibile caricare le categorie</li>';
    }
}

function renderCategorie(categorie) {
    if (!categorie || categorie.length === 0) {
        listaCategorieEl.innerHTML = '<li class="vuoto">Nessuna categoria presente</li>';
        return;
    }

    listaCategorieEl.innerHTML = categorie
        .map(c => `
            <li>
                <span><span class="id">#${c.id}</span>${escapeHtml(c.nome)}</span>
                <button class="elimina" onclick="eliminaCategoria(${c.id})">Elimina</button>
            </li>
        `)
        .join('');
}

// Riempie la tendina del form spesa, tenendo scelta la categoria già selezionata
function renderOpzioniCategorie(categorie) {
    const scelta = categoriaSpesaEl.value;
    const opzioni = (categorie || [])
        .map(c => `<option value="${c.id}">${escapeHtml(c.nome)}</option>`)
        .join('');

    categoriaSpesaEl.innerHTML = '<option value="">Scegli una categoria</option>' + opzioni;

    if (scelta && (categorie || []).some(c => String(c.id) === scelta)) {
        categoriaSpesaEl.value = scelta;
    }
}

async function eliminaCategoria(id) {
    if (!confirm('Eliminare questa categoria?')) return;

    try {
        const res = await fetchConCsrf(`${API_CATEGORIE}/${id}`, { method: 'DELETE' });
        if (!res.ok) {
            let testo = 'Errore durante l\'eliminazione';
            try {
                const err = await res.json();
                if (err.message) testo = err.message;
            } catch (e) {
                // risposta senza body JSON: usiamo il messaggio generico
            }
            mostraTesto(messaggioEl, testo, true);
            return;
        }
        mostraTesto(messaggioEl, 'Categoria eliminata', false);
        await caricaCategorie();
        await caricaSpese();
    } catch (err) {
        mostraTesto(messaggioEl, 'Errore di rete', true);
    }
}

// ------------------------------------------------------------------
// Helper messaggi
// ------------------------------------------------------------------

function mostraTesto(elemento, testo, isErrore) {
    elemento.textContent = testo;
    elemento.className = 'messaggio ' + (isErrore ? 'errore' : 'ok');
    setTimeout(() => {
        elemento.textContent = '';
        elemento.className = 'messaggio';
    }, 3000);
}