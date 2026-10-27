const BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8082';

export interface RequestOptions extends RequestInit {
  params?: Record<string, string>;
}

let isRefreshing = false;
let refreshSubscribers: ((token: string) => void)[] = [];

function subscribeTokenRefresh(cb: (token: string) => void) {
  refreshSubscribers.push(cb);
}

function onRefreshed(token: string) {
  refreshSubscribers.map(cb => cb(token));
  refreshSubscribers = [];
}

export async function apiFetch<T>(endpoint: string, options: RequestOptions = {}): Promise<T> {
  const url = new URL(`${BASE_URL}${endpoint}`);
  
  if (options.params) {
    Object.keys(options.params).forEach(key => url.searchParams.append(key, options.params![key]));
  }

  let token = localStorage.getItem('token');
  const headers = new Headers(options.headers);
  
  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }
  
  if (!(options.body instanceof FormData) && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }

  let response = await fetch(url.toString(), {
    ...options,
    headers,
  });

  // Handle Token Renewal on 401 Unauthorized
  if (response.status === 401 && !endpoint.includes('/auth/login') && !endpoint.includes('/v1/auth/refresh')) {
    const refreshToken = localStorage.getItem('refreshToken');
    if (!refreshToken) {
      localStorage.clear();
      window.location.href = '/login';
      throw new Error('Session expired');
    }

    if (!isRefreshing) {
      isRefreshing = true;
      try {
        const refreshResponse = await fetch(`${BASE_URL}/api/v1/auth/refresh`, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ refreshToken }),
        });

        if (refreshResponse.ok) {
          const resPayload = await refreshResponse.json();
          const newAccessToken = resPayload.data.accessToken;
          localStorage.setItem('token', newAccessToken);
          isRefreshing = false;
          onRefreshed(newAccessToken);
        } else {
          isRefreshing = false;
          localStorage.clear();
          window.location.href = '/login';
          throw new Error('Session expired');
        }
      } catch (err) {
        isRefreshing = false;
        localStorage.clear();
        window.location.href = '/login';
        throw err;
      }
    }

    return new Promise<T>((resolve, reject) => {
      subscribeTokenRefresh(newToken => {
        headers.set('Authorization', `Bearer ${newToken}`);
        fetch(url.toString(), { ...options, headers })
          .then(res => {
            if (!res.ok) throw new Error('Retry request failed');
            return res.json();
          })
          .then(resPayload => resolve(resPayload.data as T))
          .catch(err => reject(err));
      });
    });
  }

  if (!response.ok) {
    let errorMessage = 'An error occurred';
    try {
      const errorData = await response.json();
      errorMessage = errorData.message || errorMessage;
    } catch {
      errorMessage = response.statusText || errorMessage;
    }
    throw new Error(errorMessage);
  }

  if (response.status === 204) {
    return {} as T;
  }

  const result = await response.json();
  return result.data as T;
}
