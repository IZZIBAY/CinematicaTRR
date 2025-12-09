// ==================== CINETAMICA - ГЛАВНЫЙ JAVASCRIPT ==================== //

// Инициализация при загрузке страницы
document.addEventListener('DOMContentLoaded', function() {
    console.log('🎬 Cinetamica загружен!');
    
    initFormValidation();
    initTooltips();
    showWelcomeAnimation();
});

// ==================== АНИМАЦИИ ПРИ СКРОЛЛЕ ==================== //
function initScrollAnimations() {
    // Эффекты при скролле отключены для повышения производительности
}

// ==================== ЛЕНИВАЯ ЗАГРУЗКА ИЗОБРАЖЕНИЙ ==================== //
function initImageLazyLoading() {
    // Браузерная ленивая загрузка через атрибут loading="lazy"
}

// ==================== ПЛАВНАЯ ПРОКРУТКА ==================== //
function initSmoothScroll() {
    // Плавный скролл отключен
}

// ==================== НАВБАР ПРИ СКРОЛЛЕ ==================== //
function initNavbarScroll() {
    // Фиксированный navbar без динамических эффектов
}

// ==================== ЭФФЕКТЫ ПРИ НАВЕДЕНИИ НА КАРТОЧКИ ==================== //
function initCardHoverEffects() {
    // Отключаем эффекты наведения
}

// ==================== ВАЛИДАЦИЯ ФОРМ ==================== //
function initFormValidation() {
    const forms = document.querySelectorAll('form');
    
    forms.forEach(form => {
        form.addEventListener('submit', function(e) {
            if (!form.checkValidity()) {
                e.preventDefault();
                e.stopPropagation();
                
                // Показываем ошибки с анимацией
                const invalidFields = form.querySelectorAll(':invalid');
                invalidFields.forEach(field => {
                    field.style.animation = 'shake 0.5s';
                    setTimeout(() => {
                        field.style.animation = '';
                    }, 500);
                });
            }
            
            form.classList.add('was-validated');
        });
    });
}

// ==================== TOOLTIPS ==================== //
function initTooltips() {
    // Bootstrap tooltips
    const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    tooltipTriggerList.map(function(tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });
}

// ==================== УЛУЧШЕНИЯ ПОИСКА ==================== //
function initSearchEnhancements() {
    // Улучшения поиска отключены
}

// ==================== ПРИВЕТСТВЕННАЯ АНИМАЦИЯ ==================== //
function showWelcomeAnimation() {
    const heroSection = document.querySelector('.hero-section');
    
    if (heroSection) {
        heroSection.style.animation = '';
    }
    
    // Создаем конфетти для первого посещения
    if (!sessionStorage.getItem('visited')) {
        sessionStorage.setItem('visited', 'true');
        // createConfetti();
    }
}

// ==================== УВЕДОМЛЕНИЯ ==================== //
function showNotification(message, type = 'success') {
    const notification = document.createElement('div');
    notification.className = `alert alert-${type} position-fixed top-0 start-50 translate-middle-x mt-3`;
    notification.style.zIndex = '9999';
    notification.style.minWidth = '300px';
    notification.style.animation = 'slideDown 0.5s ease';
    notification.innerHTML = `
        <i class="fas fa-${type === 'success' ? 'check-circle' : 'exclamation-circle'} me-2"></i>
        ${message}
    `;
    
    document.body.appendChild(notification);
    
    setTimeout(() => {
        notification.style.animation = 'slideUp 0.5s ease';
        setTimeout(() => notification.remove(), 500);
    }, 3000);
}

// ==================== КНОПКА "ВВЕРХ" ==================== //
function initScrollToTop() {
    // Кнопка прокрутки вверх отключена
}

// Инициализация экрана загрузки отключена

// ==================== ДИНАМИЧЕСКИЙ ПОИСК ==================== //
function liveSearch(query) {
    // Реализация живого поиска (можно добавить AJAX)
    const movieCards = document.querySelectorAll('.movie-card');
    const lowerQuery = query.toLowerCase();
    
    movieCards.forEach(card => {
        const title = card.querySelector('.card-title').textContent.toLowerCase();
        const description = card.querySelector('.card-text').textContent.toLowerCase();
        
        if (title.includes(lowerQuery) || description.includes(lowerQuery)) {
            card.style.display = 'block';
            card.style.animation = 'fadeInUp 0.5s ease';
        } else {
            card.style.display = 'none';
        }
    });
}

// ==================== АНИМАЦИЯ SHAKE ==================== //
const style = document.createElement('style');
style.textContent = `
    @keyframes shake {
        0%, 100% { transform: translateX(0); }
        10%, 30%, 50%, 70%, 90% { transform: translateX(-5px); }
        20%, 40%, 60%, 80% { transform: translateX(5px); }
    }
    
    @keyframes slideDown {
        from {
            opacity: 0;
            transform: translate(-50%, -100%);
        }
        to {
            opacity: 1;
            transform: translate(-50%, 0);
        }
    }
    
    @keyframes slideUp {
        from {
            opacity: 1;
            transform: translate(-50%, 0);
        }
        to {
            opacity: 0;
            transform: translate(-50%, -100%);
        }
    }
`;
document.head.appendChild(style);

// ==================== УЛУЧШЕННЫЕ ЭФФЕКТЫ ДЛЯ КАРТОЧЕК ==================== //
function initEnhancedCardEffects() {
    // Дополнительные эффекты карточек отключены
}

// ==================== УЛУЧШЕННЫЕ ЭФФЕКТЫ ДЛЯ КНОПОК ==================== //
function initEnhancedButtonEffects() {
    // Убираем ripple-эффект клика
}

// Добавляем стиль для ripple эффекта
// Ripple-эффект отключен

// ==================== УЛУЧШЕННЫЙ ПОИСК С ПОДСВЕТКОЙ ==================== //
function initEnhancedSearch() {
    // Расширенный поиск отключен
}

// ==================== LAZY LOADING С PLACEHOLDER ==================== //
function initAdvancedLazyLoading() {
    // Дополнительная ленивая загрузка отключена
}

// ==================== SMOOTH SCROLL С OFFSET ==================== //
function initSmoothScrollWithOffset() {
    // Плавный скролл с отступом отключен
}

// ==================== УЛУЧШЕННЫЕ АНИМАЦИИ ПРИ СКРОЛЛЕ ==================== //
function initEnhancedScrollAnimations() {
    // Отключаем дополнительные анимации при скролле
}

// Инициализация всех улучшенных функций
// Дополнительные визуальные эффекты отключены

// ==================== ЭКСПОРТ ФУНКЦИЙ ==================== //
window.CinetamicaApp = {
    showNotification,
    liveSearch,
    initEnhancedCardEffects,
    initEnhancedButtonEffects
};

console.log('✅ Cinetamica полностью загружен и готов к работе!');
