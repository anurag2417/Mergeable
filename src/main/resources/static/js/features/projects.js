import { request } from '../api/client.js';
import { card, items, notify, values } from '../components/ui.js';

export function initProjects() {
    const projectForm = document.querySelector('#project-form');

    async function loadProjects(path = '/projects') {
        const container = document.querySelector('#projects');
        try {
            const projects = await request(path);
            container.replaceChildren();
            if (!projects.length) container.textContent = 'No projects found.';
            projects.forEach(p => card(container, p.projectTitle, [`ID: ${p.projectId} · Owner ID: ${p.ownerId}`, p.description || 'No description', `Skills: ${(p.skills || []).join(', ') || 'None'}`, `Members: ${(p.members || []).join(', ') || 'None'}`, p.githubUrl || ''], () => editProject(p)));
        } catch (error) { notify(error.message); }
    }

    function editProject(project) {
        for (const key of ['projectId', 'projectTitle', 'ownerId', 'description', 'githubUrl']) projectForm.elements[key].value = project[key] ?? '';
        projectForm.elements.skills.value = (project.skills || []).join(', ');
        projectForm.elements.members.value = (project.members || []).join(', ');
        document.querySelector('#project-submit').textContent = 'Save changes';
        document.querySelector('#project-details').open = true;
        projectForm.elements.projectTitle.focus();
    }

    function clearProject() {
        projectForm.reset();
        projectForm.elements.projectId.value = '';
        document.querySelector('#project-submit').textContent = 'Add project';
    }

    document.querySelector('#project-search').addEventListener('submit', event => {
        event.preventDefault();
        const { skill, developerId } = values(event.currentTarget);
        if (skill.trim() && developerId) { notify('Search projects by skill or developer ID, not both.'); return; }
        notify('');
        if (skill.trim()) loadProjects(`/projects/search?${new URLSearchParams({ skill: skill.trim() })}`);
        else if (developerId) loadProjects(`/projects/developers/${encodeURIComponent(developerId)}`);
        else loadProjects();
    });
    document.querySelector('#projects-all').addEventListener('click', () => { notify(''); loadProjects(); });
    document.querySelector('#project-cancel').addEventListener('click', clearProject);
    projectForm.addEventListener('submit', async event => {
        event.preventDefault();
        const data = values(projectForm);
        const id = data.projectId;
        delete data.projectId;
        const members = items(data.members);
        if (members.some(value => !/^[1-9]\d*$/.test(value) || !Number.isSafeInteger(Number(value)))) { notify('Member IDs must be positive whole numbers.'); return; }
        data.ownerId = Number(data.ownerId);
        if (!Number.isSafeInteger(data.ownerId) || data.ownerId < 1) { notify('Owner ID must be a positive whole number.'); return; }
        data.members = members.map(Number);
        data.skills = items(data.skills);
        try {
            await request(id ? `/projects/${encodeURIComponent(id)}` : '/projects', { method: id ? 'PUT' : 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(data) });
            clearProject(); notify(id ? 'Project updated.' : 'Project added.'); await loadProjects();
        } catch (error) { notify(error.message); }
    });
    loadProjects();
}