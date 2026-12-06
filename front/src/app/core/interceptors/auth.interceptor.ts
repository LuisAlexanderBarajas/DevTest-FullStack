import { inject } from '@angular/core';
import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { environment } from '../../../environments/environment';

const apiBaseUrl = new URL(environment.apiUrl);
const apiBasePath = apiBaseUrl.pathname.replace(/\/+$/, '');

const isApiRequest = (url: string): boolean => {
  try {
    const requestUrl = new URL(url, apiBaseUrl);
    return requestUrl.origin === apiBaseUrl.origin
      && requestUrl.pathname.startsWith(`${apiBasePath}/`);
  } catch {
    return false;
  }
};

const createTraceId = (): string => {
  if (typeof globalThis.crypto?.randomUUID === 'function') {
    return globalThis.crypto.randomUUID();
  }

  return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, (character) => {
    const randomValue = Math.floor(Math.random() * 16);
    const value = character === 'x' ? randomValue : (randomValue & 0x3) | 0x8;
    return value.toString(16);
  });
};

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const router = inject(Router);
  const token = localStorage.getItem('token');
  const isApi = isApiRequest(req.url);

  const headers: Record<string, string> = {};
  if (isApi) {
    headers['X-Trace-Id'] = createTraceId();
  }
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }
  const authReq = Object.keys(headers).length > 0 ? req.clone({ setHeaders: headers }) : req;

  return next(authReq).pipe(
    catchError((error: HttpErrorResponse) => {
      if (isApi) {
        const traceId = error.error?.traceId ?? error.headers?.get('X-Trace-Id') ?? 'unavailable';
        console.error(`HTTP ${error.status} ${req.url} traceId=${traceId}`);
      }
      const isLoginRequest = /\/auth\/login\/?(?:[?#]|$)/.test(req.url);
      if ((error.status === 401 || error.status === 403) && !isLoginRequest) {
        console.warn('Brecha de seguridad detectada. Limpiando sesión...');
        localStorage.clear();
        router.navigate(['/login']);
      }
      return throwError(() => error);
    })
  );
};