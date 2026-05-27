const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

async function parseResponse(response) {
  if (response.status === 204) {
    return null;
  }

  const contentType = response.headers.get('content-type') || '';
  const body = contentType.includes('application/json') ? await response.json() : await response.text();

  if (!response.ok) {
    const message =
      typeof body === 'string'
        ? body
        : body?.message || body?.error || 'Request failed';
    throw new Error(message);
  }

  return body;
}

export async function fetchPackages() {
  const response = await fetch(`${API_BASE_URL}/api/packages`);
  return parseResponse(response);
}

export async function registerCustomer({ email, password }) {
  const response = await fetch(`${API_BASE_URL}/api/customers/register`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({ email, password }),
  });
  return parseResponse(response);
}

export async function loginCustomer({ email, password }) {
  const response = await fetch(`${API_BASE_URL}/api/customers/login`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({ email, password }),
  });
  return parseResponse(response);
}

export async function checkZone(zone) {
  const response = await fetch(`${API_BASE_URL}/api/ads/check-zone/${zone}`);
  return parseResponse(response);
}

export async function uploadAd({ file, email, packageId, zone }) {
  const formData = new FormData();
  formData.append('file', file);
  formData.append('email', email);
  formData.append('packageId', packageId);
  formData.append('zone', zone);

  const response = await fetch(`${API_BASE_URL}/api/ads/upload`, {
    method: 'POST',
    body: formData,
  });
  return parseResponse(response);
}

export { API_BASE_URL };
