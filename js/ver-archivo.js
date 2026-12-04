(async function () {
    const site = new URL('./', location.href);
    const params = new URLSearchParams(location.search);
    const heading = document.getElementById('nombre-archivo');
    const status = document.getElementById('estado');
    const preview = document.getElementById('texto');
    const copy = document.getElementById('copiar');
    const download = document.getElementById('descargar');
    const back = document.getElementById('volver');

    function resolveLocal(path) {
        if (!path) return null;
        const url = new URL(path, site);
        return url.origin === site.origin && url.pathname.startsWith(site.pathname) ? url : null;
    }

    try {
        const from = resolveLocal(params.get('volver'));
        if (from) {
            back.href = from.href;
            back.textContent = '← Volver a la guía';
        }

        const file = resolveLocal(params.get('archivo'));
        if (!file || !/\.(?:arb|dart|gradle|java|json|kt|kts|md|properties|toml|txt|xml|ya?ml)$/i.test(file.pathname)) {
            status.textContent = 'No se ha indicado un archivo de texto válido.';
            return;
        }

        const name = decodeURIComponent(file.pathname.split('/').pop());
        heading.textContent = name;
        document.title = `${name} | David Valdivia Vico`;
        download.href = file.href;
        download.download = name;
        download.hidden = false;

        const response = await fetch(file, { redirect: 'error' });
        if (!response.ok) throw new Error('No se pudo cargar el archivo.');
        const content = await response.text();
        preview.textContent = content;
        preview.hidden = false;
        copy.hidden = false;
        status.textContent = '';

        copy.addEventListener('click', async () => {
            try {
                await navigator.clipboard.writeText(content);
                status.textContent = 'Archivo copiado.';
            } catch {
                const range = document.createRange();
                range.selectNodeContents(preview);
                const selection = window.getSelection();
                preview.focus();
                selection.removeAllRanges();
                selection.addRange(range);
                status.textContent = 'El texto está seleccionado para que puedas copiarlo.';
            }
        });
    } catch {
        status.textContent = 'No se ha podido cargar el archivo.';
    }
})();
