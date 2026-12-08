const api = '/api/v1';

export async function request(path, options = {}, emptyOn404 = false) {
    const response = await fetch(api + path, options);
    if (emptyOn404 && response.status === 404) return [];
    if (!response.ok) {
        if (response.status === 409) throw new Error('A developer with that email or phone already exists.');
        throw new Error(`Request failed (${response.status}). Please check your input and try again.`);
    }
    return response.json();
}