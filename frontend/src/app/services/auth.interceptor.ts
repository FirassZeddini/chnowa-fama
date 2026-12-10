import { HttpInterceptorFn } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { getStoredAccessToken } from './auth-token-storage';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const apiPrefix = `${environment.apiBaseUrl}/api/`;
  const accessToken = getStoredAccessToken();

  if (!accessToken || !request.url.startsWith(apiPrefix)) {
    return next(request);
  }

  return next(
    request.clone({
      setHeaders: { Authorization: `Bearer ${accessToken}` },
    }),
  );
};
