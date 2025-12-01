# Fakturownia – sync wydatków i klientów

## Co działa
- Wydatki: incremental job co 5 minut (`ExpenseJobs`) pobiera wydatki z API Fakturowni i upsertuje do `expenses` po `ext_id`.
- Klienci: job co 30 minut (`ClientJobs`) robi przyrostową synchronizację klientów, filtrując rekordy z `updated_at` > kursor `clients` w tabeli `sync_cursor`.
- Połączenie: `expenses.client_ext_id` przechowuje `client_id` z fakturowni (to samo co `clients.ext_id`), można łączyć `expenses.client_ext_id = clients.ext_id`.

## Endpointy
- `/api/fakturownia/clients` – lista z Fakturowni (stronicowana).
- `/api/fakturownia/clients/searchByName?name=ACME&page=0&size=10` – wyszukiwanie klientów w lokalnej tabeli `clients` (case-insensitive). Gdy `name` krótsze niż 2 znaki zwraca zwykłą paginowaną listę wszystkich klientów. `size` domyślnie 10 (max 50); parametr `limit` wspierany wstecznie.
- `/api/fakturownia/clients/{extId}/expenses?page=0&size=20&sort=issueDate,desc` – paginowana lista wydatków przypisanych do klienta (`clients.ext_id = expenses.client_ext_id`). Sort dozwolony: `issueDate|sellDate|createdAtApi|priceGross|number` z kierunkiem `asc|desc`, domyślnie `issueDate,desc`.
- `/api/fakturownia/clients/sync?perPage=100` – ręczny trigger sync klientów (przyrostowy, używa kursora).
- `/api/fakturownia/expense` – lista wydatków z opcjonalnym `from/to`.
- `/api/fakturownia/expense/sync?perPage=50` – ręczny trigger sync wydatków (2 mies. wstecz).
- Crony: `ExpenseJobs` co 5 min, `ClientJobs` co 30 min.

## Schemat / migracje
- `V2__clients_and_link.sql`: kolumna `client_ext_id` w `expenses`, tabela `clients` (ext_id unikalne).
- `V3__clients_ts_and_cursor.sql`: kolumny dat w `clients` jako `timestamptz`, indeks po `updated_at_api`, seed kursora `clients`.
- Kursor `sync_cursor.name='clients'` trzyma max `updated_at_api` z ostatniego runu. Jeśli API brak `updated_at`, rekord jest pomijany.

## Daty
- Do kursora używamy `clients.updated_at_api` (z polu `updated_at` z API). Jeśli NULL, nie rusza kursora; fallback do `created_at_raw` można dodać, ale kursora na razie nie rusza.
- `clients.updated_at` (bez `_api`) to lokalny trigger w DB, ignorować przy integracji.

## Notatki techniczne
- `ClientEntity` przechowuje daty jako `OffsetDateTime`; mapper parsuje string z API.
- Maven offline w środowisku: wrapper potrzebuje pobrania zależności; budowa zawiedzie bez sieci.

## Co ewentualnie dodać
- Jeśli API wspiera filtr po dacie modyfikacji, można dodać query param i zakończyć paginację wcześniej.
- Opcjonalny fallback: jeśli `updated_at` brak, używać `created_at` do kursora (na razie ostrożnie pominięte). 
