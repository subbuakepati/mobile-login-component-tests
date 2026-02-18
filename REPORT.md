# Refactoring Report — Mobile Login Component Tests (Android + iOS)

## Goals
- Keep the solution **minimal** but **production-shaped** (clear boundaries, testability, deterministic async).
- Make tests **stable** (no real sleeps, no reliance on emulator/device).
- Ensure **dependency isolation** (network/auth/token storage are injected).

---

## What was refactored (Android)

### 1) Deterministic coroutines in unit tests
- Added `MainDispatcherRule` to override `Dispatchers.Main` with a test dispatcher.
- Introduced `DispatcherProvider` injected into `LoginViewModel` so `main/io` are controllable.

### 2) IO isolation
- Auth calls run via `withContext(dispatcherProvider.io)`.

### 3) Deterministic lockout countdown
- Injected `delayFn` into `LoginViewModel` (defaults to `delay`).
- Tests use virtual time (`advanceTimeBy`) with `kotlinx-coroutines-test`.

### 4) Small UX polish
- Email is trimmed on input.
- Explicit error messaging.

---

## What was refactored (iOS)

### 1) Deterministic async entrypoint
- Added `public func login() async` for tests to call directly.
- `loginTapped()` is a UI wrapper that calls `Task { await login() }`.

### 2) Deterministic lockout countdown
- Lockout uses an injected `sleep` closure; tests stub it (no real waiting).

---

## Mapping: Requirements → Tests

1. **Validation enables/disables button**
2. **Success → navigation event**
3. **Error increments failure count**
4. **Lockout after 3 failures**
5. **Offline → show message, no service call**
6. **Remember me persists token**
