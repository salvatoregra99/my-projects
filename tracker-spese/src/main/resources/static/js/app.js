const API = '/api/categorie';

const listaEl = document.getElementById('lista-categorie');
const formEl = document.getElementById('form-categoria');
const nomeEl = document.getElementById('nome');
const messaggioEl = document.getElementById('messaggio');

// Carica le categorie all'avvio
document.addEventListener('DOMContentLoaded', caricaCategorie);

formEl.addEventListener('submit', async (e) => {
    e.preventDefault();
    const nome = nomeEl.value.trim();
    if (!nome) return;

    try {
        const res = await fetch(API, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ nome })
        });

        if (!res.ok) {
            const err = await res.json();
            mostraMessaggio(err.message || 'Errore durante la creazione', true);
            return;
        }

        nomeEl.value = '';
        mostraMessaggio('Categoria aggiunta', false);
        await caricaCategorie();
    } catch (err) {
        mostraMessaggio('Errore di rete', true);
    }
});

async function caricaCategorie() {
    try {
        const res = await fetch(API);
        const categorie = await res.json();
        renderLista(categorie);
    } catch (err) {
        listaEl.innerHTML = '<li class="vuoto">Impossibile caricare le categorie</li>';
    }
}

function renderLista(categorie) {
    if (!categorie || categorie.length === 0) {
        listaEl.innerHTML = '<li class="vuoto">Nessuna categoria presente</li>';
        return;
    }

    listaEl.innerHTML = categorie
        .map(c => `
            <li>
                <span><span class="id">#${c.id}</span>${c.nome}</span>
                <button class="elimina" onclick="eliminaCategoria(${c.id})">Elimina</button>
            </li>
        `)
        .join('');
}

async function eliminaCategoria(id) {
    if (!confirm('Eliminare questa categoria?')) return;

    try {
        const res = await fetch(`${API}/${id}`, { method: 'DELETE' });
        if (!res.ok) {
            mostraMessaggio('Errore durante l\'eliminazione', true);
            return;
        }
        mostraMessaggio('Categoria eliminata', false);
        await caricaCategorie();
    } catch (err) {
        mostraMessaggio('Errore di rete', true);
    }
}

function mostraMessaggio(testo, isErrore) {
    messaggioEl.textContent = testo;
    messaggioEl.className = 'messaggio ' + (isErrore ? 'errore' : 'ok');
    setTimeout(() => {
        messaggioEl.textContent = '';
        messaggioEl.className = 'messaggio';
    }, 3000);
}