# Java Order Book (client + server)

## 0 - About

Ho realizzato questo progetto per l'esame di Laboratorio di Reti nel 2025. La specifica si trova nel file `progetto.pdf`. In breve, si compone in due programmi Java:

- Un server che implementa un exchange di bitcoin;

- Un client che permette di piazzare ordini sul server e ricevere notifiche.

## 1 - Istruzioni

Per compilare CROSS:

```bash
javac -cp "src;lib/*" -d bin src/cross/*.java src/*.java
```

Per eseguire Server e Client:

```bash
java -cp "bin;lib/*" ServerMain
java -cp "bin;lib/*" ClientMain
```

Entrambi i Main sono pensati per essere eseguiti dalla cartella `cross`, altrimenti non troveranno il file `storicoOrdini.json`.

Una volta avviato il client è possibile usare il comando `help` per avere una descrizione completa dei comandi disponibili (in inglese).

Nella directory `lib` si trovano le librerie Gson (per la serializzazione) e Guava (per la cifratura delle password).

## 2 - Principali scelte implementative

### 2.1 - Gestione delle connessioni

Il server gestisce le connessioni attraverso un `FixedThreadpool`: quando c'è una connessione in entrata, viene creato un `ConnectionWorker` dedicato e viene inviato alla coda del Threadpool.

Questo approccio è chiaramente limitato in fatto di scalabilità, ma ha il vantaggio di essere semplice da implementare ed è sufficiente per il numero di connessioni in questo progetto.

### 2.2 - File di configurazione e persistenza

I programmi accedono ai seguenti file:

- `server-database.json`: contiene lo stato interno del server che vi viene salvato periodicamente. La frequenza dei salvataggi automatici è impostata di default a 60 secondi.

- `server-config.json`, `client-config.json`: permettono di modificare le impostazioni del server e del client, rispettivamente. Se eliminati, vengono rigenerati con valori di default.

- `storicoOrdini.json`: fornito in allegato con le specifiche del progetto, contiene le transazioni più vecchie. Questo file non viene modificato, soltanto caricato dal server.

### 2.3 - Scambio di dati storici (`getPriceHistory`)

Il client può richiedere i dati storici della borsa per un certo mese con il comando `history`, per esempio `history 10-2024` restituisce i prezzi di apertura, chiusura, massimo e minimo per ciascuna giornata di Ottobre 2024.

Il formato dei messaggi inviati dal server, in risposta a queste richieste, è il seguente:

```json
{
    "OK": BOOL, // dice se la risposta è valida o c'è stato un errore
    "month": STRING, // es. "2024-10"
    "days": [
        {
            "date": STRING, // es. "2024-10-03"
            "open": INT,
            "close": INT,
            "max": INT,
            "min": INT
        },
        ...
    ]
} 
```

### 2.4 - Notifiche asincrone nel client

Il client ha una coda di notifiche (`List<String>`) e due thread demoni di tipo `NotificationListener`. Questi thread restano in ascolto e, se ricevono un pacchetto UDP, lo decodificano e lo mettono nella coda.

I messaggi nella coda verranno mostrati la prossima volta che l'utente preme "invio".

### 2.5 - Aggiornamenti di prezzo multicast

Il client può richiedere di essere notificato quando il prezzo di scambio supera o scende al di sotto di una certa soglia. Questo avviene tramite il comando `alert`, per esempio `alert bid under 157230` comunica al server l'interesse a ricevere una notifica quando il miglior prezzo di vendita nell'order book scende al di sotto di `$157.23/BTC`.

Di seguito do una spiegazione a grandi linee del processo:

- Quando un utente usa il comando `alert`, sia il client che il server memorizzano questa richiesta in una struttura chiamata `PriceAlertSet`.

- Ogni volta che un ordine viene processato, il server controlla che il prezzo di mercato attuale non abbia raggiunto un livello a cui qualche utente è interessato, interrogando la struttura.

- Se sì, un aggiornamento di prezzo viene mandato al gruppo multicast.

- Il client riceve l'aggiornamento tramite un `MulticastNotificationListener`. Questi interroga il `PriceAlertSet` del client: se l'aggiornamento è interessante viene inviato alla coda di notifiche, altrimenti viene scartato.

La struttura di un messaggio di notifica di prezzo è la seguente:

```json
{
    "notification": "priceLevel",
    "side": "bid"/"ask",
    "over": BOOL, // indica che il prezzo corrente è >= o <= alla soglia
    "price": INT // soglia di prezzo attraversata
}
```

Sarebbe possibile semplificare questi messaggi e la logica del `PriceAlertSet` facendo sì che il server invii solo il prezzo dell'ultimo scambio effettuato.

## 3 - Thread attivati

Il client attiva i seguenti thread:

- Il main thread attende i comandi dell'utente, li interpreta, invia le richieste, riceve le risposte e mostra le notifiche arrivate.

- Due thread demoni:  `UnicastNotificationListener` per ricevere le notifiche degli scambi effettuati e `MulticastNotificationListener` per ricevere gli aggiornamenti di prezzo.

I thread attivati dal server sono invece i seguenti:

- Il main thread rimane in attesa di nuove connessioni.

- `PersistenceWorker`: viene attivato a intervalli regolari per salvare su file lo stato del server.

- `NotificationWorker`: viene attivato a intervalli regolari per notificare gli utenti degli scambi effettuati. Una soluzione alternativa poteva essere metterlo in attesa su di un monitor per risvegliarlo a ogni scambio finalizzato, ma ho pensato che non fosse necessario che le notifiche venissero inviate immediatamente e che fosse meglio attivare di rado un thread che svolge tanto lavoro tutto insieme, piuttosto che attivarlo dopo ogni scambio per inviare una sola notifica.

- `PriceAlertWorker`: appena creato, si pone in attesa sul monitor della struttura `PriceAlertSet` del server. Ogni volta che viene piazzato un ordine, questo thread viene risvegliato ed invia aggiornamenti al gruppo multicast, se necessario.

- Un `FixedThreadPool` di 10 thread (valore default) che esegue i `ConnectionWorker`.

## 4 - Strutture dati e sincronizzazione

La struttura più complessa che ho definito è la classe `OrderBook`. Essa contiene:

- Una struttura `TradeHistory` (di fatto una sottoclasse di `NavigableSet<Trade>`) per ordinare le transazioni effettuate;

- Liste di ordini evasi di recente o non riusciti;

- Una mappa `Map<Integer,Order>` che permette di ritrovare un *resting order* a partire dal suo ID;

- Le strutture `LimitOrderBook` e `StopOrderBook`.

Queste ultime contengono ciascuna due `TreeMap<Integer,LimitLevel>` che, per ogni livello di prezzo, permettono di accedere alla **coda di priorità** degli ordini a quel prezzo. Queste strutture, lavorando insieme, permettono di implementare l'algoritmo di *time-price priority* in maniera efficiente.

Le altre strutture sono piuttosto semplici:

- Uno `UserBook` è una semplice mappa da username a oggetti `User`, che contengono password cifrata, data di iscrizione e l'indirizzo IP necessario a inviare notifiche.

- I messaggi scambiati sono rappresentati da oggetti di tipo `Request` o `Reply`. Ciascuna sottoclasse di questi tipi implementa un diverso tipo di messaggio.

Tutte le strutture e i relativi metodi sono documentate con commenti JavaDoc.

Infine, per quanto riguarda la sincronizzazione, ho cercato di usare il più possibile collezioni concorrenti e, dove non fosse possibile usare operazioni atomiche, ho usato blocchi `synchronized`.
