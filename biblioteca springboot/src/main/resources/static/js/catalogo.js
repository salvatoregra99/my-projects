/*
 * Pagina del catalogo: GET api/pubblicazioni con i filtri e la pagina.
 * Risposta: PaginaDto<PubblicazioneSinteticaDto> (CONTRATTO-API.md 3.1).
 */

const RIGHE_PER_PAGINA = 20;

// elementi della pagina
const formRicerca = document.getElementById('formRicerca');
const messaggio = document.getElementById('messaggio');
const infoPagina = document.getElementById('infoPagina');
const bottonePrecedente = document.getElementById('precedente');
const bottoneSuccessiva = document.getElementById('successiva');
const corpoTabella = document.querySelector('#tabella tbody');

// numero della pagina mostrata (da 0, come sul server)
let paginaCorrente = 0;

/*
 * submit del form: nuova ricerca dalla prima pagina.
 * preventDefault: senza, il browser ricaricherebbe la pagina.
 */
formRicerca.addEventListener('submit', function (evento) {
    evento.preventDefault();
    cerca(0);
});

bottonePrecedente.addEventListener('click', function () {
    cerca(paginaCorrente - 1);
});

bottoneSuccessiva.addEventListener('click', function () {
    cerca(paginaCorrente + 1);
});

async function cerca(numeroPagina) {
    nascondiMessaggio(messaggio);

    /*
     * URLSearchParams compone la query string e codifica i caratteri
     * speciali (spazi, apostrofi, ...). Si aggiungono solo i filtri
     * compilati.
     */
    const parametri = new URLSearchParams();
    aggiungiFiltro(parametri, 'titolo');
    aggiungiFiltro(parametri, 'editore');
    aggiungiFiltro(parametri, 'anno');
    aggiungiFiltro(parametri, 'lingua');
    parametri.append('page', numeroPagina);
    parametri.append('size', RIGHE_PER_PAGINA);

    try {
        const pagina = await chiamaApi('GET', 'api/pubblicazioni?' + parametri.toString());
        paginaCorrente = pagina.pagina;
        mostraRisultati(pagina);
    } catch (errore) {
        mostraMessaggio(messaggio, errore.message, true);
    }
}

// aggiunge il parametro solo se il campo del form non e' vuoto
function aggiungiFiltro(parametri, idCampo) {
    const valore = document.getElementById(idCampo).value.trim();
    if (valore !== '') {
        parametri.append(idCampo, valore);
    }
}

function mostraRisultati(pagina) {
    corpoTabella.replaceChildren();             // svuota la tabella

    for (const p of pagina.contenuto) {
        const riga = document.createElement('tr');
        aggiungiCella(riga, p.id);

        // il titolo e' un link al dettaglio: pubblicazione.html?id=...
        const cellaTitolo = aggiungiCella(riga, null);
        const link = document.createElement('a');
        link.href = 'pubblicazione.html?id=' + p.id;
        link.textContent = p.titolo;
        cellaTitolo.appendChild(link);

        aggiungiCella(riga, p.editore);
        aggiungiCella(riga, p.anno);
        aggiungiCella(riga, p.lingua);
        corpoTabella.appendChild(riga);
    }

    // stato dei bottoni: niente "precedente" sulla prima pagina,
    // niente "successiva" sull'ultima
    infoPagina.textContent = descriviPagina(pagina);
    bottonePrecedente.disabled = pagina.pagina === 0;
    bottoneSuccessiva.disabled = pagina.pagina >= pagina.totalePagine - 1;
}
