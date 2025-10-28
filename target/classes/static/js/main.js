// ==================== CINETAMICA - ГЛАВНЫЙ JAVASCRIPT ==================== //

// Инициализация при загрузке страницы
document.addEventListener('DOMContentLoaded', function() {
    console.log('🎬 Cinetamica загружен!');
    
    // Инициализация всех функций
    initScrollAnimations();
    initImageLazyLoading();
    initSmoothScroll();
    initNavbarScroll();
    initCardHoverEffects();
    initFormValidation();
    initTooltips();
    initSearchEnhancements();
    
    // Показать приветственное сообщение
    showWelcomeAnimation();
});

// ==================== АНИМАЦИИ ПРИ СКРОЛЛЕ ==================== //
function initScrollAnimations() {
    const observerOptions = {
        threshold: 0.1,
        rootMargin: '0px 0px -100px 0px'
    };
    
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.style.opacity = '1';
                entry.target.style.transform = 'translateY(0)';
                observer.unobserve(entry.target);
            }
        });
    }, observerOptions);
    
    // Применяем анимации к карточкам фильмов
    document.querySelectorAll('.movie-card').forEach((card, index) => {
        card.style.opacity = '0';
        card.style.transform = 'translateY(50px)';
        card.style.transition = `all 0.6s ease ${index * 0.1}s`;
        observer.observe(card);
    });
    
    // Анимации для секций
    document.querySelectorAll('.fade-in-up').forEach((element, index) => {
        element.style.opacity = '0';
        element.style.transform = 'translateY(30px)';
        element.style.transition = `all 0.8s ease ${index * 0.2}s`;
        observer.observe(element);
    });
}

// ==================== ЛЕНИВАЯ ЗАГРУЗКА ИЗОБРАЖЕНИЙ ==================== //
function initImageLazyLoading() {
    const imageObserver = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                const img = entry.target;
                img.src = img.dataset.src || img.src;
                img.classList.add('loaded');
                imageObserver.unobserve(img);
            }
        });
    });
    
    document.querySelectorAll('.card-img-top').forEach(img => {
        img.style.transition = 'opacity 0.5s ease';
        imageObserver.observe(img);
    });
}

// ==================== ПЛАВНАЯ ПРОКРУТКА ==================== //
function initSmoothScroll() {
    document.querySelectorAll('a[href^="#"]').forEach(anchor => {
        anchor.addEventListener('click', function(e) {
            const href = this.getAttribute('href');
            if (href !== '#' && href !== '#!') {
                e.preventDefault();
                const target = document.querySelector(href);
                if (target) {
                    target.scrollIntoView({
                        behavior: 'smooth',
                        block: 'start'
                    });
                }
            }
        });
    });
}

// ==================== НАВБАР ПРИ СКРОЛЛЕ ==================== //
function initNavbarScroll() {
    const navbar = document.querySelector('.navbar');
    let lastScroll = 0;
    
    window.addEventListener('scroll', () => {
        const currentScroll = window.pageYOffset;
        
        if (currentScroll > 100) {
            navbar.style.boxShadow = '0 4px 30px rgba(0, 0, 0, 0.5)';
            navbar.style.background = 'rgba(26, 22, 37, 0.98)';
        } else {
            navbar.style.boxShadow = '0 4px 30px rgba(0, 0, 0, 0.3)';
            navbar.style.background = 'rgba(26, 22, 37, 0.95)';
        }
        
        lastScroll = currentScroll;
    });
}

// ==================== ЭФФЕКТЫ ПРИ НАВЕДЕНИИ НА КАРТОЧКИ ==================== //
function initCardHoverEffects() {
    document.querySelectorAll('.movie-card').forEach(card => {
        card.addEventListener('mouseenter', function() {
            this.style.zIndex = '10';
            
            // Добавляем свечение
            this.style.boxShadow = '0 20px 60px rgba(102, 126, 234, 0.4)';
        });
        
        card.addEventListener('mouseleave', function() {
            this.style.zIndex = '1';
            this.style.boxShadow = '';
        });
    });
    
    // Эффект для feature-icon
    document.querySelectorAll('.feature-icon').forEach(icon => {
        icon.addEventListener('mouseenter', function() {
            this.style.transform = 'translateY(-10px) scale(1.1) rotate(5deg)';
        });
        
        icon.addEventListener('mouseleave', function() {
            this.style.transform = '';
        });
    });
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
    const searchInput = document.querySelector('input[name="query"]');
    
    if (searchInput) {
        let searchTimeout;
        
        searchInput.addEventListener('input', function() {
            clearTimeout(searchTimeout);
            
            // Добавляем индикатор загрузки
            this.style.background = 'rgba(102, 126, 234, 0.1)';
            
            searchTimeout = setTimeout(() => {
                this.style.background = '';
            }, 300);
        });
        
        // Автофокус на поиск при нажатии Ctrl+K
        document.addEventListener('keydown', (e) => {
            if (e.ctrlKey && e.key === 'k') {
                e.preventDefault();
                searchInput.focus();
                searchInput.select();
            }
        });
    }
}

// ==================== ПРИВЕТСТВЕННАЯ АНИМАЦИЯ ==================== //
function showWelcomeAnimation() {
    const heroSection = document.querySelector('.hero-section');
    
    if (heroSection) {
        heroSection.style.animation = 'fadeInUp 1s ease-out';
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
    const scrollBtn = document.createElement('button');
    scrollBtn.innerHTML = '<i class="fas fa-arrow-up"></i>';
    scrollBtn.className = 'btn btn-primary position-fixed bottom-0 end-0 m-4 rounded-circle';
    scrollBtn.style.width = '50px';
    scrollBtn.style.height = '50px';
    scrollBtn.style.display = 'none';
    scrollBtn.style.zIndex = '1000';
    scrollBtn.style.opacity = '0';
    scrollBtn.style.transition = 'all 0.3s ease';
    
    document.body.appendChild(scrollBtn);
    
    window.addEventListener('scroll', () => {
        if (window.pageYOffset > 300) {
            scrollBtn.style.display = 'block';
            setTimeout(() => scrollBtn.style.opacity = '1', 10);
        } else {
            scrollBtn.style.opacity = '0';
            setTimeout(() => scrollBtn.style.display = 'none', 300);
        }
    });
    
    scrollBtn.addEventListener('click', () => {
        window.scrollTo({
            top: 0,
            behavior: 'smooth'
        });
    });
}

// Инициализируем кнопку "вверх"
initScrollToTop();

// ==================== LOADING SCREEN ==================== //
window.addEventListener('load', function() {
    const loadingScreen = document.querySelector('.loading-screen');
    if (loadingScreen) {
        loadingScreen.style.opacity = '0';
        setTimeout(() => loadingScreen.remove(), 500);
    }
});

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

// ==================== ЭКСПОРТ ФУНКЦИЙ ==================== //
window.CinetamicaApp = {
    showNotification,
    liveSearch
};

console.log('✅ Cinetamica полностью загружен и готов к работе!');
