document.addEventListener('DOMContentLoaded', () => {
    const guardedForms = document.querySelectorAll('[data-prevent-double-submit]');

    guardedForms.forEach((form) => {
        form.addEventListener('submit', () => {
            const submitButtons = form.querySelectorAll('button[type="submit"], input[type="submit"]');
            submitButtons.forEach((button) => {
                button.dataset.originalText = button.innerHTML;
                button.disabled = true;
                if (button.tagName === 'BUTTON') {
                    button.innerHTML = 'Обработка...';
                }
            });
        });
    });

    const confirmForms = document.querySelectorAll('form[data-confirm]');
    confirmForms.forEach((form) => {
        form.addEventListener('submit', (event) => {
            const message = form.dataset.confirm || 'Подтвердите действие';
            if (!window.confirm(message)) {
                event.preventDefault();
            }
        });
    });

    const colorFields = document.querySelectorAll('.color-field');
    colorFields.forEach((wrapper) => {
        const colorInput = wrapper.querySelector('input[type="color"]');
        const textInput = wrapper.querySelector('input[type="text"]');

        if (!colorInput || !textInput) {
            return;
        }

        colorInput.addEventListener('input', () => {
            textInput.value = colorInput.value;
        });

        textInput.addEventListener('input', () => {
            const value = textInput.value.trim();
            if (/^#[0-9A-Fa-f]{6}$/.test(value)) {
                colorInput.value = value;
            }
        });
    });
});
