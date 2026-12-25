# SCP-001 Il Guardiano del Cancello — v2 (Forge 1.20.1)

Mod con boss fight a tre fasi, riscritta seguendo le specifiche delle tre fasi.
Il modello, le texture e gli effetti sono generati dal codice: non servono file esterni.

## Cosa contiene

- **Fase I — Dormiente**: immobile, sei ali lente, spada visibile, osserva i giocatori.
  Non attacca finché non viene colpito.
- **Fase II — Divine Judgment**: ali spiegate, energia dorata, occhi e lama luminosi.
  Abilità: onde di energia divina su area larga.
- **Fase III — Wrath of Eden**: ali in fiamme dorate, attacchi più rapidi.
  Abilità finale: anelli d'urto, raggi rotanti e distruzione dell'ambiente.

Dietro le fasi c'è una macchina a stati vera, sul server: le transizioni hanno animazione e suoni,
la fase è sincronizzata su tutti i client, ogni abilità ha il suo tempo di ricarica, e la fase
si salva e si ripristina quando il mondo viene ricaricato.

## Valori regolabili

Dopo il primo avvio trovi `config/gateguardian-common.toml` nella cartella di gioco:

- soglia di vita della Fase II e della Fase III
- vita massima e danno dei colpi
- secondi di ricarica di Divine Judgment e Wrath of Eden
- distanza entro cui il Guardiano si sveglia

## Ottenere il .jar

1. Carica il contenuto di questa cartella nella radice di un repository **pubblico** su GitHub
   (i file devono stare tutti allo stesso livello: niente cartelle che li contengono).
2. La scheda **Actions** compila da sola. La prima volta scarica Forge e ci mette qualche minuto.
3. A compilazione finita, scarica l'allegato **gateguardian-jar** e estrailo: dentro c'è il `.jar`.

## Installazione

1. Forge 1.20.1: scarica l'**Installer** dal canale **Recommended** e scegli "Install client".
2. Apri `.minecraft` (su Windows: `Win + R`, poi `%appdata%\.minecraft`) e copia il `.jar` in `mods`.
   Se usi un profilo CurseForge, la cartella `mods` è quella del profilo.
3. Avvia il profilo Forge 1.20.1.

## Evocare il boss

```
/summon gateguardian:gate_guardian
```

Serve la modalità Sopravvivenza: in Creativa il Guardiano non ti considera.
Per vederlo sveglio, colpiscilo: la Fase I diventa ostile.

## Se vuoi modificare

- **Vita, danni, soglie, ricariche**: `GuardianConfig.java` (o il file toml generato).
- **Comportamento delle fasi**: `GateGuardianEntity.java`, i metodi `tickDormant`,
  `tickJudgment`, `tickWrath`.
- **Quante ali e come si aprono**: `HolyLayer.java` (disegno) e `WingAnim.java` (apertura).
- **Forma del corpo**: `GateGuardianModel.java`. Ogni parte dichiara il proprio genitore
  e la propria posizione: è quella gerarchia che tiene le braccia ai lati e l'aureola in alto.
- **Colori delle fasi**: `GateGuardianEntity.phaseColor()`.
- **Texture e icone**: `gen_assets.py` non è incluso qui; le immagini sono già in
  `src/main/resources/assets/gateguardian/textures`.
