// ==================== ЧАСТИЦЫ ДЛЯ ФОНА ==================== //

class ParticleSystem {
    constructor(canvasId, config = {}) {
        this.canvas = document.getElementById(canvasId);
        if (!this.canvas) return;
        
        this.ctx = this.canvas.getContext('2d');
        this.particles = [];
        // Автоматически уменьшаем количество частиц на маленьких экранах
        const isSmallScreen = window.matchMedia('(max-width: 768px)').matches;
        const prefersReducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
        const baseCount = prefersReducedMotion ? 0 : (isSmallScreen ? 16 : 32);
        this.config = {
            particleCount: config.particleCount || baseCount,
            particleColor: config.particleColor || 'rgba(102, 126, 234, 0.5)',
            particleSize: config.particleSize || 2,
            connectionDistance: config.connectionDistance || 150,
            speed: config.speed || (isSmallScreen ? 0.35 : 0.5),
            ...config
        };
        
        this.resize();
        this.init();
        this._isPaused = false;
        this.animate();
        
        window.addEventListener('resize', () => this.resize());
        // При сворачивании вкладки — пауза
        document.addEventListener('visibilitychange', () => {
            this._isPaused = document.hidden;
        });
    }
    
    resize() {
        this.canvas.width = this.canvas.offsetWidth;
        this.canvas.height = this.canvas.offsetHeight;
    }
    
    init() {
        this.particles = [];
        for (let i = 0; i < this.config.particleCount; i++) {
            this.particles.push({
                x: Math.random() * this.canvas.width,
                y: Math.random() * this.canvas.height,
                vx: (Math.random() - 0.5) * this.config.speed,
                vy: (Math.random() - 0.5) * this.config.speed,
                size: Math.random() * this.config.particleSize + 1
            });
        }
    }
    
    drawParticle(particle) {
        this.ctx.beginPath();
        this.ctx.arc(particle.x, particle.y, particle.size, 0, Math.PI * 2);
        this.ctx.fillStyle = this.config.particleColor;
        this.ctx.fill();
    }
    
    drawConnections(particle, index) {
        for (let j = index + 1; j < this.particles.length; j++) {
            const other = this.particles[j];
            const dx = particle.x - other.x;
            const dy = particle.y - other.y;
            const distance = Math.sqrt(dx * dx + dy * dy);
            
            if (distance < this.config.connectionDistance) {
                this.ctx.beginPath();
                this.ctx.strokeStyle = `rgba(102, 126, 234, ${0.2 * (1 - distance / this.config.connectionDistance)})`;
                this.ctx.lineWidth = 1;
                this.ctx.moveTo(particle.x, particle.y);
                this.ctx.lineTo(other.x, other.y);
                this.ctx.stroke();
            }
        }
    }
    
    updateParticle(particle) {
        particle.x += particle.vx;
        particle.y += particle.vy;
        
        // Отражение от границ
        if (particle.x < 0 || particle.x > this.canvas.width) {
            particle.vx *= -1;
        }
        if (particle.y < 0 || particle.y > this.canvas.height) {
            particle.vy *= -1;
        }
        
        // Держим частицы в пределах canvas
        particle.x = Math.max(0, Math.min(this.canvas.width, particle.x));
        particle.y = Math.max(0, Math.min(this.canvas.height, particle.y));
    }
    
    animate() {
        if (this._isPaused) {
            requestAnimationFrame(() => this.animate());
            return;
        }

        this.ctx.clearRect(0, 0, this.canvas.width, this.canvas.height);

        this.particles.forEach((particle, index) => {
            this.drawParticle(particle);
            this.drawConnections(particle, index);
            this.updateParticle(particle);
        });

        requestAnimationFrame(() => this.animate());
    }
}

// Инициализация при загрузке
document.addEventListener('DOMContentLoaded', function() {
    // Частицы для hero секции
    const heroCanvas = document.getElementById('hero-particles');
    if (heroCanvas) {
        new ParticleSystem('hero-particles', {
            particleCount: 24,
            particleColor: 'rgba(255, 255, 255, 0.6)',
            particleSize: 3,
            connectionDistance: 120,
            speed: 0.25
        });
    }
    
    // Частицы для секции фильмов
    const moviesCanvas = document.getElementById('movies-particles');
    if (moviesCanvas) {
        new ParticleSystem('movies-particles', {
            particleCount: 20,
            particleColor: 'rgba(102, 126, 234, 0.4)',
            particleSize: 2,
            connectionDistance: 100,
            speed: 0.3
        });
    }
});

// ==================== ЗВЕЗДНОЕ НЕБО ==================== //
class StarField {
    constructor(canvasId) {
        this.canvas = document.getElementById(canvasId);
        if (!this.canvas) return;
        
        this.ctx = this.canvas.getContext('2d');
        this.stars = [];
        this.starCount = 200;
        
        this.resize();
        this.init();
        this.animate();
        
        window.addEventListener('resize', () => this.resize());
    }
    
    resize() {
        this.canvas.width = this.canvas.offsetWidth;
        this.canvas.height = this.canvas.offsetHeight;
    }
    
    init() {
        this.stars = [];
        for (let i = 0; i < this.starCount; i++) {
            this.stars.push({
                x: Math.random() * this.canvas.width,
                y: Math.random() * this.canvas.height,
                size: Math.random() * 2,
                opacity: Math.random(),
                speed: Math.random() * 0.05 + 0.01
            });
        }
    }
    
    animate() {
        this.ctx.clearRect(0, 0, this.canvas.width, this.canvas.height);
        
        this.stars.forEach(star => {
            // Мерцание
            star.opacity += star.speed;
            if (star.opacity > 1 || star.opacity < 0) {
                star.speed *= -1;
            }
            
            // Рисуем звезду
            this.ctx.beginPath();
            this.ctx.arc(star.x, star.y, star.size, 0, Math.PI * 2);
            this.ctx.fillStyle = `rgba(255, 255, 255, ${Math.abs(star.opacity)})`;
            this.ctx.fill();
        });
        
        requestAnimationFrame(() => this.animate());
    }
}

// Инициализация звездного поля
document.addEventListener('DOMContentLoaded', function() {
    const starCanvas = document.getElementById('star-field');
    if (starCanvas) {
        new StarField('star-field');
    }
});

console.log('✨ Система частиц загружена!');




