export function notify(text) { document.querySelector('#message').textContent = text; }
export function values(form) { return Object.fromEntries(new FormData(form)); }
export function items(text) { return text.split(',').map(value => value.trim()).filter(Boolean); }

export function card(container, title, lines, action) {
    const element = document.createElement('article');
    element.className = 'card';
    const heading = document.createElement('h3');
    heading.textContent = title;
    element.append(heading);
    lines.forEach(line => {
        const paragraph = document.createElement('p');
        paragraph.textContent = line;
        element.append(paragraph);
    });
    if (action) {
        const button = document.createElement('button');
        button.textContent = 'Edit';
        button.addEventListener('click', action);
        element.append(button);
    }
    container.append(element);
}