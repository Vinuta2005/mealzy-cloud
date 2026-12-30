(() => {
    const file = document.querySelector('#photo');
    if (!file) return;
    const preview = document.querySelector('#photoPreview');
    const clear = document.querySelector('#clearPhoto');
    const url = document.querySelector('#imageUrl');
    const status = document.querySelector('#photoStatus');
    let blob;
    function reset(message) {
        if (blob) URL.revokeObjectURL(blob);
        preview.hidden = clear.hidden = true;
        preview.removeAttribute('src');
        file.value = '';
        url.readOnly = false;
        status.textContent = message;
    }
    clear.onclick = () => reset('Selection cancelled. The URL below will be used.');
    file.onchange = () => {
        const photo = file.files[0];
        if (!photo) return reset('');
        if (!['image/jpeg','image/png'].includes(photo.type) || photo.size > 5242880)
            return reset('Choose a JPEG or PNG up to 5 MB.');
        if (blob) URL.revokeObjectURL(blob);
        blob = URL.createObjectURL(photo);
        preview.onerror = () => reset('This photo could not be opened.');
        preview.onload = () => {
            const w = preview.naturalWidth, h = preview.naturalHeight;
            if (w*h > 24000000 || Math.max(w,h)>10000)
                return reset('Choose a smaller photo, up to 24 megapixels and 10,000 pixels per side.');
            preview.hidden = false;
        };
        preview.src = blob;
        clear.hidden = false;
        url.readOnly = true;
        status.textContent = 'Ready to upload when you save.';
    };
})();
