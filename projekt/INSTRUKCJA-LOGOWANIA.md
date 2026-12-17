# Rejestracja i logowanie w Angularze

Zrobisz trzy widoki w istniejącym projekcie `messenger-frontend` (Angular 21.2).

| Adres | Co zobaczysz |
| --- | --- |
| `/login` | Formularz logowania z linkiem do rejestracji |
| `/register` | Formularz rejestracji z linkiem do logowania |
| `/home` | Napis „Strona główna” i przycisk „Wyloguj” |

Oba formularze po sukcesie prowadzą do `/home`, bo backend otwiera sesję już podczas rejestracji. Wejście na `/` też kieruje do `/home`. Router sprawdzi wtedy sesję i w razie potrzeby pokaże logowanie. Późniejsze popupy, np. ustawienia, możesz otwierać wewnątrz strony głównej bez dodawania tras.

## 1. Sprawdź, co wysyłasz do backendu

| Żądanie | Co wysyłasz | Odpowiedź przy sukcesie |
| --- | --- | --- |
| `POST /api/auth/register` | JSON z polami `username` i `password` | `201` i obiekt `{ token, user }` |
| `POST /api/auth/login` | Ten sam kształt JSON | `200` i obiekt `{ token, user }` |
| `GET /api/users/me` | Nagłówek `Authorization: Bearer <token>` | `200` i dane użytkownika |
| `POST /api/auth/logout` | Ten sam nagłówek | `204`, bez treści |

Możesz porównać tabelę z kontrolerami i serwisem Spring Boot. [AuthController.java](demo/src/main/java/com/securemessenger/controller/AuthController.java), [UserController.java](demo/src/main/java/com/securemessenger/controller/UserController.java), [AuthService.java](demo/src/main/java/com/securemessenger/service/AuthService.java)

Backend sprowadza nazwę użytkownika do małych liter i usuwa białe znaki z jej brzegów. Przy rejestracji dopuszcza od 3 do 32 znaków z zakresu `a–z`, cyfr lub podkreśleń oraz hasło od 12 do 256 znaków. Formularz rejestracji poniżej przyjmuje też wielkie litery, które backend sprowadzi do małych, i wymaga wpisania nazwy bez spacji. Hasło wysyłasz dokładnie takie, jakie podał użytkownik.

Serwer zwraca losowy token, z którym wiąże sesję ważną 30 dni. Na potrzeby tego projektu zapiszemy w `localStorage` jeden element, czyli token. Dzięki temu przetrwa odświeżenie i zwykłe zamknięcie przeglądarki. Serwer ocenia ważność tokena przy `GET /api/users/me`. Token z `localStorage` jest dostępny dla JavaScriptu tej samej witryny. Przeniesienie go do ciasteczka z flagą `HttpOnly` wymagałoby zmian w backendzie. [TokenService.java](demo/src/main/java/com/securemessenger/security/TokenService.java)

## 2. Połącz Angulara ze Spring Boot przez proxy

Ścieżki w kolejnych krokach są podane względem `messenger-frontend`. Utwórz plik **`src/proxy.conf.json`**.

```json
{
  "/api/**": {
    "target": "http://localhost:8080"
  }
}
```

W **`angular.json`** dodaj pole `options` wewnątrz `projects.messenger-frontend.architect.serve`, obok `builder`, `configurations` i `defaultConfiguration`.

```json
"options": {
  "proxyConfig": "src/proxy.conf.json"
}
```

Przeglądarka wysyła żądanie pod `http://localhost:4200/api/...`. Serwer deweloperski Angulara przekazuje je do Spring Boot pod portem `8080`, zachowując ścieżkę. Przeglądarka widzi ten sam adres i port, z których pobrała stronę, więc na potrzeby lokalnej pracy nie musisz konfigurować CORS w Javie. Po zmianie proxy uruchom ponownie `ng serve`. [Dokumentacja proxy Angular CLI](https://angular.dev/tools/cli/serve#proxying-to-a-backend-server)

## 3. Przygotuj główny komponent i usługi Angulara

Zastąp **`src/app/app.html`**.

```html
<router-outlet></router-outlet>
```

Zastąp **`src/app/app.ts`**.

```typescript
import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  templateUrl: './app.html',
})
export class App {}
```

`App` to komponent, który Angular uruchamia w znaczniku `<app-root>` z `src/index.html`. `<router-outlet>` wskazuje, gdzie router ma wstawić komponent dopasowany do adresu. W `imports` udostępniasz elementy używane przez szablon. W Angularze 21 te komponenty są domyślnie samodzielne, czyli `standalone`.

Zastąp **`src/app/app.config.ts`**.

```typescript
import { provideHttpClient } from '@angular/common/http';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';

import { routes } from './app.routes';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    provideHttpClient(),
  ],
};
```

`providers` rejestruje usługi dostępne przez wstrzykiwanie zależności. `provideRouter(routes)` podłącza Twoją tablicę tras. Dzięki `provideHttpClient()` serwis będzie mógł pobrać gotowego klienta HTTP przez `inject(HttpClient)`. Plik `src/main.ts` już uruchamia `App` z `appConfig`.

## 4. Opisz dane i napisz serwis sesji

Utwórz **`src/app/auth/auth.types.ts`**.

```typescript
export interface Credentials {
  username: string;
  password: string;
}

export interface UserResponse {
  id: string;
  username: string;
  displayName: string;
  avatarId: string | null;
  bio: string;
  createdAt: number;
}

export interface AuthResponse {
  token: string;
  user: UserResponse;
}
```

Interfejsy opisują kształt danych w TypeScripcie. Dzięki nim edytor podpowie np. `response.token` i wykryje literówkę w nazwie pola. `HttpClient.post<AuthResponse>()` informuje kompilator, jakiej odpowiedzi oczekujesz. Zgodność faktycznego JSON-u z tym opisem wynika z kontraktu z backendem.

Utwórz **`src/app/auth/auth.service.ts`**.

```typescript
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import type { AuthResponse, Credentials, UserResponse } from './auth.types';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly tokenKey = 'messenger.sessionToken';

  login(credentials: Credentials): Promise<void> {
    return this.authenticate('/api/auth/login', credentials);
  }

  register(credentials: Credentials): Promise<void> {
    return this.authenticate('/api/auth/register', credentials);
  }

  async verifySession(): Promise<boolean> {
    const token = localStorage.getItem(this.tokenKey);
    if (!token) {
      return false;
    }

    try {
      await firstValueFrom(this.http.get<UserResponse>('/api/users/me', {
        headers: { Authorization: 'Bearer ' + token },
      }));
      return true;
    } catch (error) {
      if (error instanceof HttpErrorResponse && error.status === 401) {
        this.removeToken(token);
        return false;
      }
      throw error;
    }
  }

  async logout(): Promise<void> {
    const token = localStorage.getItem(this.tokenKey);
    if (!token) {
      return;
    }

    try {
      await firstValueFrom(this.http.post<void>('/api/auth/logout', null, {
        headers: { Authorization: 'Bearer ' + token },
      }));
    } catch (error) {
      if (!(error instanceof HttpErrorResponse && error.status === 401)) {
        throw error;
      }
    }

    this.removeToken(token);
  }

  private async authenticate(url: string, credentials: Credentials): Promise<void> {
    const response = await firstValueFrom(this.http.post<AuthResponse>(url, credentials));
    localStorage.setItem(this.tokenKey, response.token);
  }

  private removeToken(token: string): void {
    if (localStorage.getItem(this.tokenKey) === token) {
      localStorage.removeItem(this.tokenKey);
    }
  }
}
```

- `@Injectable({ providedIn: 'root' })` sprawia, że Angular udostępnia jedną instancję serwisu w aplikacji. Komponenty i strażnik trasy mogą używać tych samych metod.
- `HttpClient` zwraca `Observable`. Żądanie rusza po zasubskrybowaniu. `firstValueFrom` robi to za Ciebie i zwraca `Promise`. Przy pojedynczej odpowiedzi HTTP możesz dzięki temu napisać `await` i użyć zwykłego `try/catch`. [Wysyłanie żądań w Angularze](https://angular.dev/guide/http/making-requests)
- `authenticate()` zapisuje token dopiero po otrzymaniu pomyślnej odpowiedzi. Guard może potem odczytać go również po ponownym uruchomieniu aplikacji.
- `verifySession()` daje `false`, gdy tokena brakuje lub serwer zwróci `401`. Przy awarii połączenia przekazuje błąd dalej i zachowuje token, żeby można było ponowić próbę.
- `logout()` najpierw prosi serwer o usunięcie sesji. Czyści token po sukcesie albo `401`, bo wtedy sesja jest już nieważna. Przy błędzie połączenia pozostawia możliwość ponowienia operacji. `removeToken()` sprawdza jeszcze, czy podczas żądania inna karta nie zapisała nowego tokena pod tym samym kluczem.

# TU SKOŃCZYŁEM!!!

## 5. Zbuduj oba formularze z jednym komponentem

Utwórz **`src/app/auth/auth-page.ts`**.

```typescript
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import { AuthService } from './auth.service';

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './auth-page.html',
})
export class AuthPage {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly auth = inject(AuthService);
  private readonly formBuilder = inject(FormBuilder).nonNullable;

  protected readonly isRegistration = this.route.snapshot.data['mode'] === 'register';
  protected readonly queryParams = toSignal(this.route.queryParamMap, {
    initialValue: this.route.snapshot.queryParamMap,
  });

  protected readonly busy = signal(false);
  protected readonly errorMessage = signal('');

  protected readonly form = this.formBuilder.group({
    username: ['', this.isRegistration
      ? [Validators.required, Validators.pattern(/^[a-zA-Z0-9_]{3,32}$/)]
      : [Validators.required]],
    password: ['', this.isRegistration
      ? [Validators.required, Validators.minLength(12), Validators.maxLength(256)]
      : [Validators.required]],
  });

  protected async submit(): Promise<void> {
    if (this.busy()) {
      return;
    }

    this.errorMessage.set('');
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.busy.set(true);
    try {
      const credentials = this.form.getRawValue();
      if (this.isRegistration) {
        await this.auth.register(credentials);
      } else {
        await this.auth.login(credentials);
      }
      await this.router.navigateByUrl('/home', { replaceUrl: true });
    } catch (error) {
      this.errorMessage.set(this.describeError(error));
    } finally {
      this.busy.set(false);
    }
  }

  private describeError(error: unknown): string {
    if (error instanceof HttpErrorResponse) {
      switch (error.status) {
        case 401:
          return 'Nieprawidłowa nazwa użytkownika lub hasło.';
        case 409:
          return 'Ta nazwa użytkownika jest już zajęta.';
        case 400:
          return 'Serwer odrzucił dane. Sprawdź nazwę użytkownika i hasło.';
        case 0:
        case 502:
        case 503:
        case 504:
          return 'Brak połączenia z serwerem. Spróbuj ponownie.';
      }
    }

    return 'Nie udało się wysłać formularza. Spróbuj ponownie.';
  }
}
```

Utwórz **`src/app/auth/auth-page.html`**.

```html
<main class="panel">
  <h1>{{ isRegistration ? 'Rejestracja' : 'Logowanie' }}</h1>

  @if (!isRegistration && queryParams().has('retrySession')) {
    <p role="alert">
      Nie udało się sprawdzić zapisanej sesji.
      <a routerLink="/home">Spróbuj ponownie</a>.
    </p>
  }

  <form [formGroup]="form" (ngSubmit)="submit()">
    <div>
      <label for="username">Nazwa użytkownika</label>
      <input id="username" formControlName="username" autocomplete="username" required>

      @if (form.controls.username.touched) {
        @if (form.controls.username.hasError('required')) {
          <p class="error">Wpisz nazwę użytkownika.</p>
        } @else if (form.controls.username.hasError('pattern')) {
          <p class="error">Użyj od 3 do 32 liter A–Z, cyfr lub podkreśleń.</p>
        }
      }
    </div>

    <div>
      <label for="password">Hasło</label>
      <input
        id="password"
        type="password"
        formControlName="password"
        [attr.autocomplete]="isRegistration ? 'new-password' : 'current-password'"
        required
      >

      @if (form.controls.password.touched && form.controls.password.invalid) {
        @if (form.controls.password.hasError('required')) {
          <p class="error">Wpisz hasło.</p>
        } @else {
          <p class="error">Hasło musi mieć od 12 do 256 znaków.</p>
        }
      }
    </div>

    @if (errorMessage()) {
      <p class="error" role="alert">{{ errorMessage() }}</p>
    }

    <button type="submit" [disabled]="busy()">
      {{ busy() ? 'Wysyłanie…' : (isRegistration ? 'Zarejestruj się' : 'Zaloguj się') }}
    </button>
  </form>

  @if (isRegistration) {
    <p>Masz konto? <a routerLink="/login">Zaloguj się</a>.</p>
  } @else {
    <p>Nie masz konta? <a routerLink="/register">Zarejestruj się</a>.</p>
  }
</main>
```

- `ActivatedRoute` daje dostęp do bieżącej trasy. W następnym kroku ustawisz dla `/register` dane `{ mode: 'register' }`. Na ich podstawie ten sam komponent dobiera nagłówek, walidatory i metodę serwisu.
- W formularzu reaktywnym obiekt `form` w TypeScripcie przechowuje wartości i błędy. `[formGroup]="form"` łączy go z HTML-em, a `formControlName` przypina pojedyncze pole. `nonNullable` pozwala pracować z tekstem, czyli `string`, także po zresetowaniu pola. [Formularze reaktywne w Angularze](https://angular.dev/guide/forms/reactive-forms)
- `(ngSubmit)` wywołuje `submit()` również przy zatwierdzeniu Enterem. `touched` pozwala pokazać komunikat po opuszczeniu pola, a `markAllAsTouched()` ujawnia błędy po próbie wysłania pustego formularza. Backend samodzielnie sprawdza otrzymane dane.
- `signal()` trzyma wartość, której zmianę Angular może śledzić. Odczytujesz ją np. przez `busy()`, a ustawiasz przez `busy.set(true)`. Przycisk pozostaje wyłączony do zakończenia żądania. `toSignal()` przekształca obserwowalne parametry adresu w wartość odczytywaną tak samo w szablonie.
- `routerLink` zmienia widok w działającej aplikacji. Po sukcesie `navigateByUrl()` robi to w TypeScripcie, a `replaceUrl` zastępuje bieżący wpis formularza w historii.

## 6. Dodaj stronę główną, strażnik i trasy

Utwórz **`src/app/home/home-page.ts`**.

```typescript
import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';

import { AuthService } from '../auth/auth.service';

@Component({
  template: `
    <main class="panel">
      <h1>Strona główna</h1>
      <button type="button" (click)="logout()" [disabled]="busy()">
        {{ busy() ? 'Wylogowywanie…' : 'Wyloguj' }}
      </button>

      @if (errorMessage()) {
        <p class="error" role="alert">{{ errorMessage() }}</p>
      }
    </main>
  `,
})
export class HomePage {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly busy = signal(false);
  protected readonly errorMessage = signal('');

  protected async logout(): Promise<void> {
    if (this.busy()) {
      return;
    }

    this.errorMessage.set('');
    this.busy.set(true);
    try {
      await this.auth.logout();
      await this.router.navigateByUrl('/login', { replaceUrl: true });
    } catch {
      this.errorMessage.set('Nie udało się wylogować. Spróbuj ponownie.');
    } finally {
      this.busy.set(false);
    }
  }
}
```

Ten widok ma krótki szablon, więc możesz zapisać go bezpośrednio w `template`. Kliknięcie uruchamia żądanie wylogowania. Przejście do logowania nastąpi po zakończeniu `auth.logout()`.

Utwórz **`src/app/auth/auth.guard.ts`**.

```typescript
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import type { CanActivateFn } from '@angular/router';

import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = async () => {
  const auth = inject(AuthService);
  const router = inject(Router);

  try {
    if (await auth.verifySession()) {
      return true;
    }
    return router.createUrlTree(['/login']);
  } catch {
    return router.createUrlTree(['/login'], {
      queryParams: { retrySession: '1' },
    });
  }
};
```

`CanActivateFn` to funkcja wywoływana przed otwarciem trasy. Router czeka na wynik `await auth.verifySession()`. `true` pozwala pokazać stronę główną, a `UrlTree` poleca routerowi przekierowanie. Przy błędzie połączenia parametr `retrySession` pokazuje na ekranie logowania link do ponownego sprawdzenia sesji. Router steruje dostępem do widoku, a uprawnienie do danych sprawdza backend w każdym chronionym żądaniu. [Strażnicy tras w Angularze](https://angular.dev/guide/routing/route-guards)

Zastąp **`src/app/app.routes.ts`**.

```typescript
import type { Routes } from '@angular/router';

import { authGuard } from './auth/auth.guard';
import { AuthPage } from './auth/auth-page';
import { HomePage } from './home/home-page';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'home' },
  { path: 'login', component: AuthPage },
  { path: 'register', component: AuthPage, data: { mode: 'register' } },
  { path: 'home', component: HomePage, canActivate: [authGuard] },
  { path: '**', redirectTo: 'home' },
];
```

Router sprawdza wpisy od góry. `pathMatch: 'full'` dopasowuje pierwszy wpis tylko do pustej ścieżki, czyli `/`. Ścieżki w tabeli zapisujesz bez początkowego ukośnika, a linki takie jak `/home` wskazują adres od początku aplikacji. `**` na końcu obsługuje nieznane adresy.

## 7. Dodaj prosty CSS

Zastąp **`src/styles.css`**.

```css
* {
  box-sizing: border-box;
}

body {
  margin: 0;
  background: #f3f4f6;
  color: #18212f;
  font: 1rem/1.5 system-ui, sans-serif;
}

.panel {
  width: min(28rem, calc(100% - 2rem));
  margin: 3rem auto;
  padding: 1.5rem;
  background: white;
  border: 1px solid #d5dae2;
  border-radius: 0.5rem;
}

h1 {
  margin-top: 0;
}

form {
  display: grid;
  gap: 1rem;
}

label {
  display: block;
  margin-bottom: 0.25rem;
}

input,
button {
  padding: 0.5rem 0.75rem;
  border: 1px solid #737d8c;
  border-radius: 0.25rem;
  font: inherit;
}

input {
  width: 100%;
}

button {
  justify-self: start;
  background: #1745a6;
  color: white;
  cursor: pointer;
}

button:disabled {
  opacity: 0.65;
  cursor: wait;
}

.error {
  margin: 0.25rem 0 0;
  color: #9f1c1c;
}
```

`src/styles.css` jest ładowany dla całej aplikacji, więc ta sama klasa `.panel` działa na wszystkich trzech ekranach. W `src/index.html` możesz zmienić `lang="en"` na `lang="pl"` i zawartość `<title>` na `Komunikator`, aby język dokumentu i tytuł karty pasowały do aplikacji.

## 8. Uruchom i sprawdź przepływ

W pierwszym terminalu PowerShell, startując z katalogu głównego projektu, uruchom backend. Gradle używa Javy 21. Uruchomienie z `demo` ma znaczenie, bo ścieżka do bazy to względne `data/server.db`. [DatabaseConfig.java](demo/src/main/java/com/securemessenger/config/DatabaseConfig.java)

```powershell
cd demo
.\gradlew.bat bootRun
```

W drugim terminalu, również z katalogu głównego, uruchom frontend. `npm ci` wykonaj, jeśli zależności nie są jeszcze zainstalowane. Angular 21 działa np. z Node.js 22 od wersji 22.12. [Zgodność wersji Angulara](https://angular.dev/reference/versions)

```powershell
cd messenger-frontend
npm ci
npm start
```

Otwórz `http://localhost:4200` i przejdź przez poniższe przypadki. W narzędziach deweloperskich w zakładce **Network** możesz podglądać metody, ścieżki i statusy żądań.

1. Wejdź na `/home` bez zapisanej sesji. Powinien pokazać się `/login`.
2. Przejdź do rejestracji. Użyj nowej nazwy i hasła o długości co najmniej 12 znaków. Spodziewaj się `POST /api/auth/register` z `201`, potem `GET /api/users/me` z `200` i strony głównej.
3. Odśwież `/home`. Powinno pojawić się ponowne `GET /api/users/me` z `200` i ten sam widok.
4. Kliknij **Wyloguj**. Po `POST /api/auth/logout` z `204` wrócisz do logowania. Ponowne wejście na `/home` też powinno skończyć się na `/login`.
5. Spróbuj zalogować się ze złym hasłem. Spodziewaj się `401` i komunikatu w formularzu. Z poprawnymi danymi powinno pojawić się `200`, a potem strona główna. Ponowna rejestracja tej samej nazwy powinna zwrócić `409`.
6. Z aktywną sesją zatrzymaj Spring Boot i odśwież `/home`. Powinien pojawić się komunikat o problemie ze sprawdzeniem sesji. Gdy Spring Boot znów działa, kliknij **Spróbuj ponownie**.
7. Żeby zasymulować nieważny token, po zalogowaniu możesz podmienić wartość `messenger.sessionToken` w **Application → Local Storage** na `test`. Po odświeżeniu `GET /api/users/me` zwróci `401`, a aplikacja usunie tę wartość i pokaże logowanie.

Jeśli żądanie do `/api/…` zwraca HTML zamiast JSON-u, sprawdź, czy proxy jest zapisane w `serve.options` i czy po zmianach został uruchomiony ponownie frontend. Przy błędzie połączenia sprawdź też port podany w logach Spring Boot.

Na koniec możesz wykonać `npm run build` w `messenger-frontend`, aby sprawdzić kompilację. Jeśli uruchamiasz też `npm test`, dostosuj wygenerowany **`src/app/app.spec.ts`**, bo startowy test sprawdza napis powitalny z szablonu Angulara. Poniższy test tworzy komponent główny z routerem i sprawdza miejsce, w którym router osadza strony.

```typescript
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { App } from './app';

describe('App', () => {
  it('creates a router outlet', () => {
    TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([])],
    });

    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();

    const root: HTMLElement = fixture.nativeElement;
    expect(root.querySelector('router-outlet')).not.toBeNull();
  });
});
```
