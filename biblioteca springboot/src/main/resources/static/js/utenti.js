/*
 * Pagina degli utenti.
 *   POST api/utenti                      iscrizione (3.3)
 *   GET  api/utenti/{id}                 scheda (3.4)
 *   PUT  api/utenti/{id}                 modifica (3.4)
 *   GET  api/utenti/{id}/prestiti        prestiti dell'utente (3.5)
 *   POST api/prestiti/{id}/restituzione  restituzione (3.7)
 */

const messaggio = document.getElementById('messaggio');
const formCerca = document.getElementById('formCerca');
const formIscrizione = document.getElementById('formIscrizione');
const formModifica = document.getElementById('formModifica');
const scheda = document.getElementById('scheda');
const soloAperti = document.getElementById('soloAperti');
const corpoPrestiti = document.querySelector('#tabellaPrestiti tbody');

// id dell'utente mostrato nella scheda (null = nessuno)
let idUtenteCorrente = null;

formCerca.addEventListener('submit', function (evento) {
    evento.preventDefault();
    nascondiMessaggio(messaggio);
    caricaUtente(document.getElementById('idCercato').value);
});

formIscrizione.addEventListener('submit', function (evento) {
    evento.preventDefault();
    iscrivi();
});

formModifica.addEventListener('submit', function (evento) {
    evento.preventDefault();
    modifica();
});

// cambiando la casella si ricaricano i prestiti
soloAperti.addEventListener('change', function () {
    caricaPrestiti();
});

/*
 * Legge i quattro campi di un form e compone l'UtenteRichiestaDto.
 * form.elements.nome e' il campo con name="nome" di quel form: i due
 * form hanno campi con lo stesso nome, e cosi' non si confondono.
 */
function leggiForm(form) {
    return {
        nome: form.elements.nome.value.trim(),
        cognome: form.elements.cognome.value.trim(),
        email: form.elements.email.value.trim(),
        tipo: form.elements.tipo.value
    };
}

async function iscrivi() {
    try {
        const utente = await chiamaApi('POST', 'api/utenti', leggiForm(formIscrizione));
        mostraMessaggio(messaggio, 'Iscritto ' + utente.nome + ' ' + utente.cognome
            + ' con id ' + utente.id, false);
        formIscrizione.reset();
        caricaUtente(utente.id);                // mostra subito la scheda
    } catch (errore) {
        mostraMessaggio(messaggio, errore.message, true);
    }
}

async function caricaUtente(id) {
    try {
        const utente = await chiamaApi('GET', 'api/utenti/' + id);
        idUtenteCorrente = utente.id;
        mostraScheda(utente);
        caricaPrestiti();
    } catch (errore) {
        scheda.classList.add('nascosto');
        mostraMessaggio(messaggio, errore.message, true);
    }
}

function mostraScheda(utente) {
    document.getElementById('titoloScheda').textContent =
        'Utente ' + utente.id + ': ' + utente.nome + ' ' + utente.cognome;
    document.getElementById('dataIscrizione').textContent = formattaData(utente.dataIscrizione);
    document.getElementById('scadenzaTessera').textContent = formattaData(utente.scadenzaTessera);

    // il form di modifica parte con i valori attuali
    formModifica.elements.nome.value = utente.nome;
    formModifica.elements.cognome.value = utente.cognome;
    formModifica.elements.email.value = utente.email;
    formModifica.elements.tipo.value = utente.tipo;

    scheda.classList.remove('nascosto');
}

async function modifica() {
    try {
        const utente = await chiamaApi('PUT', 'api/utenti/' + idUtenteCorrente, leggiForm(formModifica));
        mostraScheda(utente);
        mostraMessaggio(messaggio, 'Modifiche salvate', false);
    } catch (errore) {
        mostraMessaggio(messaggio, errore.message, true);
    }
}

async function caricaPrestiti() {
    let url = 'api/utenti/' + idUtenteCorrente + '/prestiti';
    if (soloAperti.checked) {
        url += '?aperti=true';
    }
    try {
        const prestiti = await chiamaApi('GET', url);   // lista semplice
        corpoPrestiti.replaceChildren();
        for (const p of prestiti) {
            const riga = document.createElement('tr');
            aggiungiCella(riga, p.id);
            aggiungiCella(riga, p.titolo);
            aggiungiCella(riga, p.codiceInventario);
            aggiungiCella(riga, formattaData(p.dataPrestito));
            aggiungiCella(riga, formattaData(p.dataScadenza));
            aggiungiCella(riga, formattaData(p.dataRestituzione));
            // il bottone solo sui prestiti aperti
            if (p.dataRestituzione === null) {
                aggiungiBottone(riga, 'Restituisci', function () {
                    restituisci(p.id);
                });
            } else {
                aggiungiCella(riga, null);
            }
            corpoPrestiti.appendChild(riga);
        }
    } catch (errore) {
        mostraMessaggio(messaggio, errore.message, true);
    }
}

async function restituisci(idPrestito) {
    try {
        const p = await chiamaApi('POST', 'api/prestiti/' + idPrestito + '/restituzione');
        mostraMessaggio(messaggio, 'Restituito: ' + p.titolo + ' (' + p.codiceInventario + ')', false);
        caricaPrestiti();
    } catch (errore) {
        mostraMessaggio(messaggio, errore.message, true);
    }
}
