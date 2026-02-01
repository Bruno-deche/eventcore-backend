# Eventcore

**Backend Event Management Platform – Progetto Finale d’Esame**

## Introduzione

Eventcore è un’applicazione backend REST sviluppata con Spring Boot per la gestione di eventi, utenti e prenotazioni.
Il progetto è stato realizzato come progetto finale d’esame con l’obiettivo di dimostrare una comprensione completa dello sviluppo backend moderno, includendo architettura a livelli, sicurezza, regole di business, integrazione di API esterne e test end-to-end.

L’approccio adottato non è stato quello di implementare semplicemente endpoint funzionanti, ma di costruire un backend coerente, sicuro e realisticamente utilizzabile, rispettando le best practice e i requisiti richiesti dal corso.

---

## Stack tecnologico

Il progetto è sviluppato in Java 21 utilizzando Spring Boot come framework principale.
Sono stati impiegati Spring Web per l’esposizione delle API REST, Spring Data JPA e Hibernate per la persistenza dei dati su database PostgreSQL, e Spring Security con autenticazione JWT per la gestione della sicurezza.
Il build è gestito tramite Maven e l’intero backend è stato testato tramite Postman.

---

## Architettura dell’applicazione

Eventcore segue una classica architettura a livelli, con una separazione chiara delle responsabilità.
I controller si occupano esclusivamente di esporre le API REST e di validare gli input, delegando ogni decisione applicativa ai service.
Il service layer rappresenta il cuore del progetto: qui sono concentrate tutte le regole di business, i controlli di sicurezza applicativi e la gestione degli stati.
I repository si occupano unicamente dell’accesso ai dati tramite JPA, senza contenere alcuna logica applicativa.
L’uso dei DTO consente di separare il modello di dominio dalla rappresentazione esposta tramite API, evitando accoppiamenti inutili.

---

## Autenticazione e gestione dei ruoli

L’autenticazione è basata su JWT stateless. Gli utenti possono registrarsi e autenticarsi tramite endpoint dedicati, ricevendo un token JWT da utilizzare per l’accesso alle risorse protette.

Il sistema prevede tre ruoli distinti: USER, ORGANIZER e ADMIN.
L’autorizzazione non è gestita solo a livello di endpoint, ma anche a livello di logica applicativa. Le operazioni sensibili verificano sempre il ruolo e, quando necessario, l’ownership della risorsa.
In nessun punto del progetto viene fatto affidamento su dati forniti dal client per identificare l’utente: l’utente autenticato viene sempre ricavato dal token JWT.

---

## Funzionalità principali

Il backend consente la gestione completa degli utenti, includendo registrazione, login, recupero del profilo e delle prenotazioni personali, oltre all’aggiornamento dell’immagine profilo.

Gli eventi possono essere creati, modificati e cancellati esclusivamente da utenti con ruolo ORGANIZER. Ogni evento è associato al suo creatore e solo quest’ultimo può intervenire sulle operazioni di modifica o eliminazione. Gli eventi sono consultabili pubblicamente e supportano funzionalità di ricerca e statistiche sulle prenotazioni.

Categorie e location sono gestite separatamente e possono essere create o modificate solo da utenti ADMIN.
Il sistema di ticket consente di definire diverse tipologie di biglietti per evento, mentre le prenotazioni permettono agli utenti di acquistare biglietti e gestire il proprio storico.

Le recensioni possono essere create esclusivamente da utenti che hanno effettivamente prenotato l’evento, garantendo coerenza e realismo del sistema.

---

## Regole di business

Uno degli aspetti centrali del progetto è la gestione delle regole di business.
Tutte le regole applicative sono concentrate nel service layer, evitando duplicazioni e logica sparsa nei controller.

Tra le principali regole implementate vi sono il controllo dell’ownership degli eventi, la possibilità di recensire un evento solo in presenza di una prenotazione valida, e la gestione dello stato delle prenotazioni tramite enum dedicati.
Questo approccio rende il progetto solido, estendibile e facilmente spiegabile in sede d’esame.

---

## Integrazione di API esterne

Il progetto integra due API esterne come richiesto dal regolamento d’esame.
Una API di geocoding consente di ottenere coordinate geografiche a partire da un indirizzo, mentre una API meteo permette di recuperare le previsioni giornaliere associate a un evento.

Le integrazioni sono isolate, accessibili tramite endpoint dedicati e testate singolarmente.

---

## Sicurezza, validazione ed error handling

La sicurezza è basata su JWT stateless e password criptate tramite BCrypt.
Gli endpoint sono protetti in base al ruolo dell’utente e vengono restituiti correttamente gli status HTTP di Unauthorized e Forbidden quando appropriato.

La validazione degli input è effettuata tramite annotazioni sui DTO di request.
La gestione degli errori è centralizzata tramite un Global Exception Handler che restituisce messaggi chiari e coerenti, evitando stack trace inutili lato client.

---

## Persistenza e database

Il database utilizzato è PostgreSQL.
Le entità sono mappate tramite JPA e Hibernate, con relazioni correttamente modellate tra utenti, eventi, prenotazioni, ticket e recensioni.
Non è presente logica applicativa nei repository, che vengono utilizzati esclusivamente per l’accesso ai dati.

---

## Test e verifica

L’intero backend è stato testato tramite una Postman Collection completa, organizzata in ordine logico end-to-end.
I test coprono autenticazione, gestione dei ruoli, CRUD delle principali entità, controlli di sicurezza e integrazione delle API esterne.
Questo garantisce che il progetto sia non solo compilabile, ma realmente funzionante e verificabile.

---

## Avvio del progetto

Per avviare il progetto è sufficiente configurare il database PostgreSQL, impostare correttamente il file `application.yml` e avviare l’applicazione Spring Boot.
La Postman Collection può essere importata per eseguire i test delle API.

---

## Conclusione

Eventcore rappresenta un backend completo, strutturato e coerente, progettato per dimostrare competenze reali nello sviluppo backend con Spring Boot.
Il progetto rispetta i requisiti d’esame, applica correttamente le regole di sicurezza e di business e può essere spiegato e difeso all’orale in modo chiaro e consistente.



## Autore

**Bruno Checchi**




