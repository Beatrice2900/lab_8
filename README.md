Laborator 7 - Retea sociala cu interfata grafica (JavaFX)

Am pornit de la laboratorul 6 si am inlocuit consola cu o interfata grafica JavaFX. Am adaugat si cereri de prietenie.

Ce face aplicatia

Utilizatorii se vad intr-un tabel cu pagini ("Pagina x din y", butoane Previous si Next). Pot adauga un utilizator, il pot modifica sau sterge. Add si Edit deschid o fereastra separata, iar la Delete apare o confirmare. Dupa orice modificare, tabelul se actualizeaza singur.

Daca selectez un utilizator si apas Friends, se deschide o fereastra cu prietenii lui (si ei pe pagini) si cu cererile primite. Din aceeasi fereastra pot trimite o cerere altui utilizator, pot accepta sau respinge o cerere primita. Statusul unei cereri este PENDING, APPROVED sau REJECTED si se salveaza in baza de date.

Reguli la cereri

- nu poti trimite o cerere ta insuti
- nu poti trimite o cerere unui prieten
- nu poti trimite o cerere daca exista deja una in asteptare intre cei doi, in oricare sens
- doar cel care primeste cererea poate raspunde, si doar o data
- cand cererea este acceptata, se salveaza prietenia

Cum este facut

Aplicatia are straturi: interfata (fisiere FXML si controllere), servicii, repository-uri si baza de date PostgreSQL. Controllerele apeleaza doar servicii, nu au SQL.

StartApplication creeaza serviciile cu ajutorul factory-ului si le da controllerelor prin setter. Serviciile sunt Observable, iar controllerele sunt Observer, deci cand se schimba ceva, toate ferestrele deschise isi reincarca tabelele.

Erorile (ValidationException, RepositoryException etc.) sunt prinse in controllere si afisate cu MessageAlert, fara stack trace.

Fisierele FXML sunt in src/main/resources/views. Proiectul foloseste module (module-info.java) si JavaFX adus de Gradle.

Baza de date

Cererile se salveaza in tabelul friend_requests, creat cu scriptul src/main/resources/friend_requests.sql. Tabelele users si friendships sunt din laboratoarele anterioare. Cererile merg doar cu repository.type=DATABASE.

Cum se ruleaza

1. Copiez config.example.properties in config.properties si completez valorile (baza de date, parola, marimea paginii). Fisierul config.properties nu este pe Git pentru ca are parola.
2. Rulez scriptul friend_requests.sql pe baza de date.
3. Pornesc interfata grafica din clasa app.GuiMain. Varianta din consola este in app.Main.

Documentatia Javadoc (in engleza) este in folderul docs, deschid docs/index.html.