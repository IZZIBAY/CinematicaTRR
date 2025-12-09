// Звуковые эффекты для CINEMATICA TRIO
class SoundManager {
    constructor() {
        this.sounds = {
            purchase: new Audio('https://assets.mixkit.co/active_storage/sfx/2000/2000-preview.mp3'), // Звук покупки
            success: new Audio('https://assets.mixkit.co/active_storage/sfx/2018/2018-preview.mp3'), // Успех
            error: new Audio('https://assets.mixkit.co/active_storage/sfx/2955/2955-preview.mp3'), // Ошибка
            click: new Audio('https://assets.mixkit.co/active_storage/sfx/2568/2568-preview.mp3'), // Клик
            hover: new Audio('https://assets.mixkit.co/active_storage/sfx/2571/2571-preview.mp3'), // Наведение
            notification: new Audio('https://assets.mixkit.co/active_storage/sfx/2354/2354-preview.mp3') // Уведомление
        };
        
        // Фоновая музыка отключена, но инфраструктура оставлена для будущего использования
        this.musicTracks = [];
        this.currentTrackIndex = 0;
        this.bgMusic = null;
        
        this.musicEnabled = false;
        this.musicVolume = 0.0;
        
        // Устанавливаем громкость для эффектов
        Object.values(this.sounds).forEach(sound => {
            sound.volume = 0.3;
        });
        
        this.musicStarted = true;
    }
    
    initAutoPlay() {
        if (!this.bgMusic) {
            return;
        }
        const startMusic = () => {
            if (!this.musicStarted && this.musicEnabled) {
                this.bgMusic.play().catch(e => console.log('Autoplay prevented:', e));
                this.musicStarted = true;
                localStorage.setItem('musicStarted', 'true');
            }
            // Удаляем слушатели после первого запуска
            document.removeEventListener('click', startMusic);
            document.removeEventListener('keydown', startMusic);
        };
        
        document.addEventListener('click', startMusic);
        document.addEventListener('keydown', startMusic);
    }
    
    play(soundName) {
        if (this.sounds[soundName]) {
            // Останавливаем звук если он уже играет
            this.sounds[soundName].currentTime = 0;
            this.sounds[soundName].play().catch(e => console.log('Sound play error:', e));
        }
    }
    
    playPurchase() {
        this.play('purchase');
    }
    
    playSuccess() {
        this.play('success');
    }
    
    playError() {
        this.play('error');
    }
    
    playClick() {
        this.play('click');
    }
    
    playHover() {
        this.play('hover');
    }
    
    playNotification() {
        this.play('notification');
    }
    
    // Управление фоновой музыкой
    toggleMusic() {
        if (!this.bgMusic) {
            this.musicEnabled = false;
            return false;
        }
        if (this.bgMusic.paused) {
            this.bgMusic.play().catch(e => console.log('Play error:', e));
            this.musicEnabled = true;
            this.musicStarted = true;
            localStorage.setItem('musicStarted', 'true');
        } else {
            this.bgMusic.pause();
            this.musicEnabled = false;
        }
        localStorage.setItem('bgMusicEnabled', this.musicEnabled);
        return this.musicEnabled;
    }
    
    setMusicVolume(volume) {
        if (!this.bgMusic) {
            this.musicVolume = 0.0;
            return;
        }
        this.musicVolume = Math.max(0, Math.min(1, volume));
        this.bgMusic.volume = this.musicVolume;
        localStorage.setItem('bgMusicVolume', this.musicVolume);
    }
    
    isMusicPlaying() {
        if (!this.bgMusic) {
            return false;
        }
        return !this.bgMusic.paused;
    }
    
    nextTrack() {
        if (!this.bgMusic || this.musicTracks.length === 0) {
            return;
        }
        this.currentTrackIndex = (this.currentTrackIndex + 1) % this.musicTracks.length;
        const wasPlaying = !this.bgMusic.paused;
        const currentVolume = this.bgMusic.volume;
        
        this.bgMusic.src = this.musicTracks[this.currentTrackIndex];
        this.bgMusic.volume = currentVolume;
        
        localStorage.setItem('currentTrackIndex', this.currentTrackIndex);
        localStorage.setItem('currentMusicTime', '0');
        
        if (wasPlaying) {
            this.bgMusic.play().catch(e => console.log('Play error:', e));
        }
    }
    
    previousTrack() {
        if (!this.bgMusic || this.musicTracks.length === 0) {
            return;
        }
        this.currentTrackIndex = (this.currentTrackIndex - 1 + this.musicTracks.length) % this.musicTracks.length;
        const wasPlaying = !this.bgMusic.paused;
        const currentVolume = this.bgMusic.volume;
        
        this.bgMusic.src = this.musicTracks[this.currentTrackIndex];
        this.bgMusic.volume = currentVolume;
        
        localStorage.setItem('currentTrackIndex', this.currentTrackIndex);
        localStorage.setItem('currentMusicTime', '0');
        
        if (wasPlaying) {
            this.bgMusic.play().catch(e => console.log('Play error:', e));
        }
    }
}

// Создаем глобальный экземпляр
const soundManager = new SoundManager();

// Экспортируем для использования в других скриптах
window.soundManager = soundManager;

