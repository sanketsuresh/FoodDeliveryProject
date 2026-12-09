export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';
export const TOKEN_KEY = 'foodie.jwt';
export const USER_KEY = 'foodie.user';
const REQUEST_TIMEOUT_MS = 60_000;
const WAKE_NOTICE_DELAY_MS = 3_000;

export class ApiError extends Error {
  constructor(message: string, public status: number, public body?: unknown) {
    super(message);
    this.name = 'ApiError';
  }
}

type RequestOptions = Omit<RequestInit, 'body'> & { body?: unknown };

function announce(name: 'food-api-waking' | 'food-api-ready') {
  if (typeof window !== 'undefined') window.dispatchEvent(new Event(name));
}

function wait(ms: number) {
  return new Promise(resolve => window.setTimeout(resolve, ms));
}

export async function api<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const headers = new Headers(options.headers);
  headers.set('Accept', 'application/json');
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) headers.set('Authorization', `Bearer ${token}`);
  let body: BodyInit | undefined;
  if (options.body !== undefined) {
    headers.set('Content-Type', 'application/json');
    body = JSON.stringify(options.body);
  }

  let lastNetworkError: unknown;
  for (let attempt = 0; attempt < 2; attempt++) {
    const controller = new AbortController();
    const timeout = window.setTimeout(() => controller.abort(), REQUEST_TIMEOUT_MS);
    const wakeNotice = window.setTimeout(() => announce('food-api-waking'), WAKE_NOTICE_DELAY_MS);
    let response: Response;
    try {
      response = await fetch(`${API_BASE_URL}${path}`, { ...options, headers, body, signal: controller.signal });
    } catch (error) {
      lastNetworkError = error;
      window.clearTimeout(timeout);
      window.clearTimeout(wakeNotice);
      if (attempt === 0) {
        await wait(500);
        continue;
      }
      announce('food-api-ready');
      const reason = error instanceof DOMException && error.name === 'AbortError' ? 'timed out' : 'is unreachable';
      throw new ApiError(`The Food Delivery API ${reason} at ${API_BASE_URL}. Please try again shortly.`, 0);
    }
    window.clearTimeout(timeout);
    window.clearTimeout(wakeNotice);

    if ((response.status === 502 || response.status === 503) && attempt === 0) {
      await response.body?.cancel();
      await wait(500);
      continue;
    }
    announce('food-api-ready');
    if (response.status === 204) return undefined as T;
    const text = await response.text();
    let parsed: unknown;
    try { parsed = text ? JSON.parse(text) : undefined; } catch { parsed = text; }
    if (!response.ok) {
      if (response.status === 502 || response.status === 503) {
        throw new ApiError('The server is waking up. Please try again in a few seconds.', response.status, parsed);
      }
      const payload = parsed as { error?: string; message?: string } | undefined;
      throw new ApiError(payload?.error || payload?.message || `Request failed (${response.status})`, response.status, parsed);
    }
    return parsed as T;
  }
  throw new ApiError(`The Food Delivery API is unreachable at ${API_BASE_URL}.`, 0, lastNetworkError);
}

let healthWarmupStarted = false;
export function warmApi() {
  if (healthWarmupStarted) return;
  healthWarmupStarted = true;
  void api<{ status: string }>('/api/health').catch(() => undefined);
}

export const money = (value: number) => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(value);
