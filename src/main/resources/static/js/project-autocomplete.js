function initProjectAutocomplete(nameInputId, startInputId, endInputId, suggestionsId) {
    const nameInput = document.getElementById(nameInputId);
    const startInput = document.getElementById(startInputId);
    const endInput = document.getElementById(endInputId);
    const suggestions = document.getElementById(suggestionsId);

    if (startInput && endInput) {
        startInput.addEventListener('change', function () {
            endInput.min = this.value;
        });
    }

    if (!nameInput || !suggestions) return;

    nameInput.addEventListener('keydown', function (e) {
        if (e.key === 'Enter' && suggestions.style.display === 'block' && suggestions.children.length > 0) {
            e.preventDefault();
            suggestions.children[0].querySelector('button').click();
        }
    });

    nameInput.addEventListener('input', function () {
        const query = this.value.trim();
        if (query.length < 2) {
            suggestions.style.display = 'none';
            return;
        }

        fetch('/api/projects/autocomplete?q=' + encodeURIComponent(query))
            .then(response => response.json())
            .then(data => {
                suggestions.innerHTML = '';
                if (data.length > 0) {
                    data.forEach(item => {
                        const li = document.createElement('li');
                        li.style.borderBottom = '1px solid var(--line)';
                        li.innerHTML = `
                            <button type="button" class="dropdown-item">
                                <span style="font-weight: 600; color: var(--ink); display: block;">${item.name}</span>
                                <span style="font-size: 11px; color: var(--ink-3);">Prem Intro per autocompletar dates</span>
                            </button>
                        `;
                        li.querySelector('button').addEventListener('click', function () {
                            nameInput.value = item.name;
                            if (item.startDate) {
                                startInput.value = item.startDate;
                                endInput.min = item.startDate;
                            }
                            if (item.endDate) endInput.value = item.endDate;
                            suggestions.style.display = 'none';
                        });
                        suggestions.appendChild(li);
                    });
                    suggestions.style.display = 'block';
                } else {
                    suggestions.style.display = 'none';
                }
            });
    });

    document.addEventListener('click', function (e) {
        if (!nameInput.contains(e.target) && !suggestions.contains(e.target)) {
            suggestions.style.display = 'none';
        }
    });
}
