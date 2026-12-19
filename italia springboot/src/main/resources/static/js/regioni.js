const tabella = document.getElementById("tabella"); // metodo del DOM 
const uri = "http://localhost:8080/api/regioni";

function attiva() {
    tabella.replaceChildren();
    // <caption>Elenco delle regioni</caption>
    const caption = tabella.createCaption();
    caption.textContent = "Elenco delle regioni";

    const tr = document.createElement("tr");

    let td = document.createElement("td");
    td.textContent = "Id";
    tr.appendChild(td)

    td = document.createElement("td");
    td.textContent = "Regione";
    tr.appendChild(td)

    td = document.createElement("td");
    td.textContent = "Longitudine";
    tr.appendChild(td)

    td = document.createElement("td");
    td.textContent = "Latitudine";
    tr.appendChild(td)

    tabella.appendChild(tr);

    caricaRegioni(uri);
}

async function caricaRegioni(urlDaConsumare) { // metodo GET di http

    // legge la response proveniente dal server
    const response = await fetch(urlDaConsumare);

    // sapendo che nella response esiste un stream json
    // converto il json in un array (collection) di oggetti (equivalente JSON.parse(string))
    const regioni = await response.json();

    for (const regione of regioni) {
        aggiungiRiga(regione);
        console.log(regione);
    }
}

function aggiungiRiga(regione) {
    const tr = document.createElement("tr");

    let td = document.createElement("td");
    td.textContent = regione.id;
    tr.appendChild(td);

    td = document.createElement("td");
    td.textContent = regione.nome;
    tr.appendChild(td);

    td = document.createElement("td");
    td.textContent = regione.latitudine;
    tr.appendChild(td);

    td = document.createElement("td");
    td.textContent = regione.longitudine;
    tr.appendChild(td);

    tabella.appendChild(tr);
}
