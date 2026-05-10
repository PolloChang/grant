/**
 * Theme Switcher Logic
 * Supports Light and Dark modes with Apple-style transitions.
 * Persists user preference in localStorage.
 */

(function() {
    const theme = localStorage.getItem('theme') || 'light';
    document.documentElement.setAttribute('data-theme', theme);

    window.addEventListener('DOMContentLoaded', () => {
        updateThemeIcons(theme);
    });
})();

function toggleTheme() {
    const currentTheme = document.documentElement.getAttribute('data-theme');
    const newTheme = currentTheme === 'light' ? 'dark' : 'light';
    
    document.documentElement.setAttribute('data-theme', newTheme);
    localStorage.setItem('theme', newTheme);
    
    updateThemeIcons(newTheme);
}

function updateThemeIcons(theme) {
    const toggles = document.querySelectorAll('.theme-toggle i');
    toggles.forEach(icon => {
        if (theme === 'dark') {
            icon.setAttribute('data-lucide', 'sun');
            icon.style.color = '#FFCC00'; // Apple Sun Yellow
        } else {
            icon.setAttribute('data-lucide', 'moon');
            icon.style.color = '#86868B';
        }
    });
    if (window.lucide) {
        lucide.createIcons();
    }
}
