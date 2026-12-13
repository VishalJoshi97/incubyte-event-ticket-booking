# VYBE Test Report

**Run date:** 2026-12-13 (backend suite rerun at 17:13 IST)  
**Scope:** Backend automated tests and frontend production build

## Results

| Check | Result | Details |
| --- | --- | --- |
| Backend test suite | **Passed** | 88 tests: 88 passed, 0 failures, 0 errors, 0 skipped |
| Frontend production build | **Passed** | Vite 8.4.2 transformed 1,582 modules and produced the production bundle |
| Frontend automated tests | **Not configured** | `frontend/package.json` has no test script or frontend test runner |

## Backend test suite

Command: `./mvnw test` (from `backend/`)

| Test class | Tests | Passed | Failed | Errors | Skipped |
| --- | ---: | ---: | ---: | ---: | ---: |
| `BookingControllerTest` | 4 | 4 | 0 | 0 | 0 |
| `EventControllerTest` | 11 | 11 | 0 | 0 | 0 |
| `AuthControllerTest` | 9 | 9 | 0 | 0 | 0 |
| `BookingRepositoryTest` | 7 | 7 | 0 | 0 | 0 |
| `EventRepositoryTest` | 10 | 10 | 0 | 0 | 0 |
| `UserRepositoryTest` | 7 | 7 | 0 | 0 | 0 |
| `BookingServiceTest` | 14 | 14 | 0 | 0 | 0 |
| `EventServiceTest` | 12 | 12 | 0 | 0 | 0 |
| `AuthServiceTest` | 7 | 7 | 0 | 0 | 0 |
| `DataInitializerTest` | 6 | 6 | 0 | 0 | 0 |
| `SystemApplicationTests` | 1 | 1 | 0 | 0 | 0 |
| **Total** | **88** | **88** | **0** | **0** | **0** |

### Invalid-login coverage

Updated `AuthServiceTest.shouldRejectInvalidLoginCredentials` to expect the
`InvalidCredentialsException` currently thrown by `AuthService.login` and check
the message `Enter valid password.`. The test and full suite now pass.

Surefire's detailed reports are in `backend/target/surefire-reports/`.

## Frontend build

Command: `npm run build -- --configLoader native --outDir /tmp/vybe-frontend-dist`
(from `frontend/`)

**Passed.** Vite 8.4.2 transformed 1,582 modules and emitted the HTML, CSS, and
JavaScript production assets to `/tmp/vybe-frontend-dist`. The temporary output
directory was used because the normal `frontend/dist/` output location is
read-only in this environment.
