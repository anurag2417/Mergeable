import { request } from '../api/client.js';
import { card, items, notify, values } from '../components/ui.js';

export function initDevelopers() {
    const developerForm = document.querySelector('#developer-form');

    async function loadDevelopers(path = '/developers') {
        const container = document.querySelector('#developers');
        try {
            const developers = await request(path, {}, true);
            container.replaceChildren();
            if (!developers.length) container.textContent = 'No developers found.';
            developers.forEach(d => card(container, d.name, [`ID: ${d.developerId}`, d.bio, `Skills: ${(d.skills || []).join(', ') || 'None'}`, `Email: ${d.email}`, `Phone: ${d.phoneNumber}`]));
        } catch (error) { notify(error.message); }
    }

    document.querySelector('#developer-search').addEventListener('submit', event => {
        event.preventDefault();
        const { skill, name } = values(event.currentTarget);
        if (!skill.trim()) { notify('Enter a skill to search developers, or select Show all.'); return; }
        const params = new URLSearchParams({ skill: skill.trim() });
        if (name.trim()) params.set('name', name.trim());
        notify(''); loadDevelopers(`/developers/search?${params}`);
    });
    document.querySelector('#developers-all').addEventListener('click', () => { notify(''); loadDevelopers(); });
    developerForm.addEventListener('submit', async event => {
        event.preventDefault();
        const data = values(developerForm);
        data.skills = items(data.skills);
        try {
            await request('/developers', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(data) });
            developerForm.reset(); notify('Developer added.'); await loadDevelopers();
        } catch (error) { notify(error.message); }
    });
    loadDevelopers();
}