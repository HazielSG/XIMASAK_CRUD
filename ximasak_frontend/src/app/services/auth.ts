import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { EMPTY, Observable, catchError, exhaustMap, filter, interval, tap } from 'rxjs';
import { API_URL } from './api';

export type Rol = 'ADMIN' | 'TECNICO';

export interface Sesion {
  token: string;
  username: string;
  rol: Rol;
  idTecnico: number | null;
}

const CLAVE_SESION = 'ximasak_sesion';
const CLAVE_MENSAJE_SESION = 'ximasak_mensaje_sesion';

@Injectable({ providedIn: 'root' })
export class AuthService {

  private http = inject(HttpClient);
  private router = inject(Router);

  private sesion = signal<Sesion | null>(this.leerSesion());

  readonly usuario = this.sesion.asReadonly();
  readonly logueado = computed(() => this.sesion() !== null);
  readonly esAdmin = computed(() => this.sesion()?.rol === 'ADMIN');

  constructor() {
    this.iniciarComprobacionDeCuenta();
  }

  login(username: string, password: string): Observable<Sesion> {
    return this.http.post<Sesion>(`${API_URL}/auth/login`, { username, password }).pipe(
      tap((s) => {
        this.sesion.set(s);
        try {
          localStorage.setItem(CLAVE_SESION, JSON.stringify(s));
          sessionStorage.removeItem(CLAVE_MENSAJE_SESION);
        } catch { /* almacenamiento no disponible */ }
      })
    );
  }

  /** Cierra la sesión y opcionalmente deja un mensaje para la pantalla de login. */
  logout(mensaje?: string): void {
    this.sesion.set(null);
    try {
      localStorage.removeItem(CLAVE_SESION);
      if (mensaje) {
        sessionStorage.setItem(CLAVE_MENSAJE_SESION, mensaje);
      } else {
        sessionStorage.removeItem(CLAVE_MENSAJE_SESION);
      }
    } catch { /* almacenamiento no disponible */ }
    this.router.navigateByUrl('/login');
  }

  consumirMensajeSesion(): string {
    try {
      const mensaje = sessionStorage.getItem(CLAVE_MENSAJE_SESION) ?? '';
      sessionStorage.removeItem(CLAVE_MENSAJE_SESION);
      return mensaje;
    } catch {
      return '';
    }
  }

  token(): string | null {
    return this.sesion()?.token ?? null;
  }

  tieneRol(...roles: Rol[]): boolean {
    const s = this.sesion();
    return !!s && roles.includes(s.rol);
  }

  rutaInicio(): string {
    return this.esAdmin() ? '/dashboard' : '/citas';
  }

  /**
   * Consulta el estado cada 5 segundos mientras haya una sesión.
   * Si el administrador desactiva la cuenta, el backend responde 401;
   * el interceptor cierra la sesión y redirige al login.
   */
  private iniciarComprobacionDeCuenta(): void {
    interval(5000).pipe(
      filter(() => this.token() !== null),
      exhaustMap(() => this.http.get<{ activo: boolean }>(`${API_URL}/auth/estado`).pipe(
        catchError(() => EMPTY)
      ))
    ).subscribe();
  }

  private leerSesion(): Sesion | null {
    try {
      const texto = localStorage.getItem(CLAVE_SESION);
      if (!texto) return null;
      const s = JSON.parse(texto) as Sesion;
      if (this.expirado(s.token)) {
        localStorage.removeItem(CLAVE_SESION);
        return null;
      }
      return s;
    } catch {
      return null;
    }
  }

  private expirado(token: string): boolean {
    try {
      const payload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
      return typeof payload.exp === 'number' && payload.exp * 1000 < Date.now();
    } catch {
      return true;
    }
  }
}
