const API = import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1';

export async function request(path, { token, ...options } = {}) {
    const response = await fetch(`${API}${path}`, {
        ...options,
        headers: {
            'Content-Type': 'application/json',
            ...(token ? { Authorization: `Bearer ${token}` } : {}),
            ...options?.headers,
        },
    });

    if (!response.ok) {
        let message = 'Something went wrong. Please try again.';
        try {
            const data = await response.json();
            message = data.message || data.error || (typeof data === 'string' ? data : message);
        } catch { /* The response may be empty. */ }
        throw new Error(message);
    }

    if (response.status === 204) return null;
    const text = await response.text();
    return text ? JSON.parse(text) : null;
}