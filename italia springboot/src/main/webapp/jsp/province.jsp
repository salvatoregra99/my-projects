<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.example.model.Provincia" %>
<%@ page import="static com.example.controllers.ProvinceJspController.*" %>
<%--
Elenco delle province. La vista e' resa da ProvinceJspController
(/jprovince), che mette la lista nell'attributo PARM_PROVINCE_LIST e fa
forward qui. Chiamata diretta (/jsp/province.jsp): l'attributo manca, si
rimanda al controller con un redirect.
Nota: commenti Java solo a blocco, che reggono l'unione delle righe
fatta da un formatter; un commento // la' renderebbe codice il resto.
--%>
<%
    List<Provincia> province = (List<Provincia>) request.getAttribute(PARM_PROVINCE_LIST);
    if (province == null) {
        /* nessun controller a monte: lo si chiama, e il browser mostra /jprovince */
        response.sendRedirect(request.getContextPath() + "/jprovince");
        return;     /* interrompe la JSP: niente HTML dopo il redirect */
    }
%>
<!DOCTYPE html>
<html lang="it">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <%-- percorso assoluto con il context path: regge qualunque URL della pagina --%>
        <link rel="stylesheet" type="text/css" href="<%= request.getContextPath() %>/css/table.css">
        <title>Province</title>
    </head>
    <body>
        <h1>Elenco delle Province</h1>
        <p>Numero di province trovate: <%= province.size() %></p>

        <table>
            <caption>Elenco delle province</caption>
            <tr>
                <th>Id</th>
                <th>Provincia</th>
                <th>Sigla</th>
                <th>Id Regione</th>
                <th>Città metropolitana</th>
                <th>Latitudine</th>
                <th>Longitudine</th>
            </tr>
            <%-- una riga della tabella per ogni provincia della lista --%>
            <% for (Provincia provincia : province) { %>
            <tr>
                <td><%= provincia.getId() %></td>
                <td><%= provincia.getNome() %></td>
                <td><%= provincia.getSiglaAutomobilistica() %></td>
                <td><%= provincia.getIdRegione() %></td>
                <%-- colonna che ammette NULL: cella vuota invece di "null" --%>
                <td><%= provincia.getCodiceCittaMetropolitana() == null ? "" : provincia.getCodiceCittaMetropolitana() %></td>
                <td><%= provincia.getLatitudine() %></td>
                <td><%= provincia.getLongitudine() %></td>
            </tr>
            <% } %>
        </table>
    </body>
</html>
