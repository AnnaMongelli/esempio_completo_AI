#!/usr/bin/env bash
# Verifica pre-commit del progetto Gestione Biblioteca: compilazione, test unitari
# e simulazione console end-to-end (vedi .claude/agents/biblioteca-qa.md).
# Uscita 0 = commit consentito, uscita diversa da 0 = commit bloccato.
set -uo pipefail

cleanup() {
    rm -rf out out-test data
}
trap cleanup EXIT

echo "1. Compilazione..."
if ! javac -d out src/biblioteca/*.java; then
    echo "BLOCCO: compilazione di src/biblioteca/*.java fallita."
    exit 1
fi
echo "Compilazione OK."

echo "2. Test unitari..."
if ! javac -d out-test src/biblioteca/*.java test/biblioteca/*.java; then
    echo "BLOCCO: compilazione dei test fallita."
    exit 1
fi
TEST_OUTPUT=$(java -cp out-test biblioteca.TestRunner)
echo "$TEST_OUTPUT"
if ! echo "$TEST_OUTPUT" | grep -qE "falliti: 0$"; then
    echo "BLOCCO: uno o piu' test unitari sono falliti."
    exit 1
fi
echo "Test unitari OK."

echo "3. Simulazione console end-to-end..."
SIM_OUTPUT=$(printf 'admin\nadmin123\n1\n9781234567897\nTitolo Prova\nAutore Prova\n2\n4\n9781234567897\nMario Rossi\n6\n5\n9781234567897\n0\n' | java -cp out biblioteca.Main)
echo "$SIM_OUTPUT"

check_contains() {
    if ! echo "$SIM_OUTPUT" | grep -qF "$1"; then
        echo "BLOCCO: messaggio atteso mancante nella simulazione console: $1"
        exit 1
    fi
}

check_contains "Accesso riuscito. Benvenuto/a, admin!"
check_contains "Libro aggiunto correttamente."
check_contains "prestato a Mario Rossi"
check_contains "restituito correttamente"

OCCORRENZE_TITOLO=$(echo "$SIM_OUTPUT" | grep -o "Titolo Prova" | wc -l)
if [ "$OCCORRENZE_TITOLO" -ne 3 ]; then
    echo "BLOCCO: il libro prestato compare $OCCORRENZE_TITOLO volte nell'output, atteso 3 (elenco completo, prestito, restituzione) - potrebbe comparire anche tra i disponibili mentre e' in prestito."
    exit 1
fi

echo "Simulazione console OK."
echo "Verifica biblioteca-qa completata con successo."
exit 0
