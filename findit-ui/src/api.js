const rawBaseUrl = (import.meta.env.VITE_API_BASE_URL || '').trim().replace(/\/+$/, '');

if (!rawBaseUrl && import.meta.env.PROD) {
  console.warn(
    'VITE_API_BASE_URL is not configured. Set it in your Vercel Environment Variables to connect to the live backend.'
  );
}

const resolvedBase = rawBaseUrl || 'http://localhost:8080';
const API_BASE_URL = resolvedBase.endsWith('/api') ? resolvedBase : `${resolvedBase}/api`;

async function request(endpoint, options = {}) {
  const url = `${API_BASE_URL}${endpoint}`;
  const config = {
    headers: {
      'Content-Type': 'application/json',
      ...options.headers,
    },
    ...options,
  };

  try {
    const res = await fetch(url, config);
    if (!res.ok) {
      let errorMsg = `Request failed (${res.status})`;
      try {
        const errorJson = await res.json();
        if (errorJson.message) errorMsg = errorJson.message;
        else if (errorJson.errors) errorMsg = Object.values(errorJson.errors).join(', ');
      } catch (e) {
        // Fallback to text
      }
      throw new Error(errorMsg);
    }
    // Return empty on 204
    if (res.status === 204) return null;
    return await res.json();
  } catch (err) {
    console.error(`API Error on ${endpoint}:`, err);
    throw err;
  }
}

export const api = {
  // Auth
  register: (data) => request('/users/register', { method: 'POST', body: JSON.stringify(data) }),
  login: (data) => request('/users/login', { method: 'POST', body: JSON.stringify(data) }),
  getUser: (id) => request(`/users/${id}`),
  getAllUsers: () => request('/users'),

  // Items
  searchLost: (params = {}) => {
    const q = new URLSearchParams(params).toString();
    return request(`/items/lost${q ? `?${q}` : ''}`);
  },
  searchFound: (params = {}) => {
    const q = new URLSearchParams(params).toString();
    return request(`/items/found${q ? `?${q}` : ''}`);
  },
  reportLost: (userId, data) => request(`/items/lost?userId=${userId}`, { method: 'POST', body: JSON.stringify(data) }),
  reportFound: (userId, data) => request(`/items/found?userId=${userId}`, { method: 'POST', body: JSON.stringify(data) }),
  getMyLost: (userId) => request(`/items/lost/user/${userId}`),
  getMyFound: (userId) => request(`/items/found/user/${userId}`),
  deleteLost: (id, userId) => request(`/items/lost/${id}?userId=${userId}`, { method: 'DELETE' }),
  deleteFound: (id, userId) => request(`/items/found/${id}?userId=${userId}`, { method: 'DELETE' }),

  // Claims
  submitClaim: (claimantId, data) => request(`/claims?claimantId=${claimantId}`, { method: 'POST', body: JSON.stringify(data) }),
  getMyClaims: (claimantId) => request(`/claims/user/${claimantId}`),
  getClaimsForMyItems: (finderId) => request(`/claims/for-my-items/${finderId}`),
  getAllClaims: () => request('/claims/all'),
  approveClaim: (claimId, reviewerId) => request(`/claims/${claimId}/approve?reviewerId=${reviewerId}`, { method: 'PUT' }),
  rejectClaim: (claimId, reviewerId) => request(`/claims/${claimId}/reject?reviewerId=${reviewerId}`, { method: 'PUT' }),

  // Notifications
  getNotifications: (userId) => request(`/notifications/user/${userId}`),
  getUnreadCount: (userId) => request(`/notifications/user/${userId}/unread-count`),
  markAsRead: (id, userId) => request(`/notifications/${id}/read?userId=${userId}`, { method: 'PUT' }),
  markAllAsRead: (userId) => request(`/notifications/user/${userId}/read-all`, { method: 'PUT' }),

  // Dashboard Stats
  getStats: () => request('/dashboard/stats'),
};
